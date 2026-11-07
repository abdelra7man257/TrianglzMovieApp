# Architecture

This document records how the app is built and why. The README has the overview, the screenshots and the setup steps; this file has the reasoning behind each decision.

Each decision has the same shape: what was decided, why, what else was considered, and what it costs.

## Contents

1. [Module layout](#1-module-layout)
2. [Offline-first data with Room and RemoteMediator](#2-offline-first-data-with-room-and-remotemediator)
3. [Paging types in the domain layer](#3-paging-types-in-the-domain-layer)
4. [MVI contracts and Root/Screen split](#4-mvi-contracts-and-rootscreen-split)
5. [Error layer](#5-error-layer)
6. [Hybrid search](#6-hybrid-search)
7. [Detail screen: instant partial data](#7-detail-screen-instant-partial-data)
8. [Trending is derived from discover](#8-trending-is-derived-from-discover)
9. [Two data sources behind one API interface](#9-two-data-sources-behind-one-api-interface)
10. [Dependency injection](#10-dependency-injection)
11. [Settings, theme and language](#11-settings-theme-and-language)
12. [Push updates](#12-push-updates)
13. [Snackbars](#13-snackbars)
14. [Startup and permissions](#14-startup-and-permissions)
15. [Quality tooling](#15-quality-tooling)

---

## 1. Module layout

**Decision.** Three Gradle modules: `:domain`, `:data`, `:app`.

```
:app ──▶ :domain ◀── :data
  └───────────────────▲
   (`:app` also depends on `:data`, only to build the Koin graph)
```

- `:domain` is pure Kotlin plus `paging-common`. It holds models, repository interfaces, use cases and `AppException`.
- `:data` implements the repositories with Ktor, Room and DataStore.
- `:app` holds the UI layer (screens, ViewModels, navigation, design system), the DI wiring, FCM and WorkManager.

**Why.** The dependency rule (nothing depends on the UI or on a framework) is enforced by the build, not by discipline. A separate UI module would add build time and boilerplate without protecting anything extra, because only `:app` can see Android UI types.

**Alternatives.** One module with packages (no enforcement); four modules with a separate `:ui` (more ceremony for one app).

**Consequences.** Use cases are thin wrappers over repositories. They exist so ViewModels depend on a single-purpose class, and so the domain layer has one place for rules such as "a blank search query returns the main list".

---

## 2. Offline-first data with Room and RemoteMediator

**Decision.** Room is the single source of truth for the movie list. The UI observes the database through Paging 3. A `RemoteMediator` fetches TMDb pages and writes them into Room.

```
Pager ── PagingSource ──▶ Room (movies, remote_keys)
   └──── RemoteMediator ──▶ TMDb ──▶ writes into Room
```

How it behaves:

- `initialize()` returns `LAUNCH_INITIAL_REFRESH`. On every launch the cached rows show immediately and a refresh runs in the background.
- `REFRESH` fetches page 1 and **replaces** the table and the remote keys in one transaction (`clearAndReplacePage`). The user never sees a half-cleared list.
- `APPEND` reads the remote key of the last visible movie to find the next page, fetches it and appends in one transaction (`appendPage`).
- `PREPEND` is never needed, so it reports the end of pagination.
- A failed refresh leaves the old rows in place. The UI reads the failure from the load state and shows a snackbar.
- Page size is 20, placeholders are off.
- The database is `movies.db`, version 5, with five tables: `movies`, `remote_keys`, `movie_detail`, `trending`, `recent_search`. Schema changes drop and recreate the tables (`fallbackToDestructiveMigration`), which is acceptable because every table is a cache that refills from the network.

**Why.** "Show cached data first, refresh in the background, update when it arrives" is exactly what a `RemoteMediator` over Room does, and the same mechanism also gives offline use and pagination. The UI has one data source, so there are no "cache vs network" merge bugs.

**Alternatives.** A hand-written `PagingSource` that calls the network and a separate cache (two sources to reconcile); an in-memory cache only (no offline start).

**Consequences.** The list screen can show stale data until the refresh completes, which is why the UI has an explicit "Showing saved movies · Refreshing…" chip and an "Updated just now" confirmation.

---

## 3. Paging types in the domain layer

**Decision.** `MovieRepository.getMovies()` returns `Flow<PagingData<Movie>>`, with `Movie` being a domain model. The domain module depends on `androidx.paging:paging-common`.

**Why.** `paging-common` is pure Kotlin, with no Android imports. This keeps pagination out of the ViewModels' concerns and avoids inventing a parallel "page" abstraction. `paging-compose` is used only in `:app`.

**Alternatives.** A custom `Page<T>` type with manual load-more calls (more code, loses the load states and retry that Paging provides).

**Consequences.** The domain layer has a library dependency beyond the standard library. The mapping from Room entities to domain models happens in the repository (`data.map { it.toDomain() }`), so the UI never sees an entity.

---

## 4. MVI contracts and Root/Screen split

**Decision.** Every screen has three types and two composables.

| Type | Role |
|---|---|
| `UiState` | What the screen shows. Exposed as a `StateFlow`. |
| `UiAction` | UI to ViewModel, usually a user action. Sent with `onAction`. |
| `UiEvent` | ViewModel to UI, one-time (navigation). A `Flow` backed by a buffered `Channel`. |

| Composable | Role |
|---|---|
| `XxxRoot` | Owns the ViewModel, collects state and events, performs navigation. |
| `XxxScreen` | Stateless. Takes plain values and callbacks. |

Rules that follow from this:

- State is always changed with `MutableStateFlow.update { }`, never by assigning `.value`, so concurrent updates cannot overwrite each other.
- Composables inside a screen receive the individual values they need, not the whole `UiState`. A change to one field does not recompose unrelated parts.
- Paging data is a separate `Flow<PagingData>` exposed next to `UiState`, cached with `cachedIn(viewModelScope)`, because `PagingData` is not a value that belongs inside a state object.

**Why.** One direction of data flow makes each screen easy to reason about. Stateless screens render from fake values in previews and Compose tests, with no ViewModel or network.

**Alternatives.** MVVM with several `StateFlow`s per ViewModel (state scattered, harder to test as one unit); passing `UiState` into every composable (wider recomposition, harder previews).

**Note.** Google's guidance calls user actions "UI events". Here that role is `UiAction`, and `UiEvent` means a one-time ViewModel effect.

---

## 5. Error layer

**Decision.** All network and HTTP failures pass through `safeCall`, which returns `Result<T>` and converts every `Throwable` into an `AppException` (except `CancellationException`, which is always rethrown).

| Source | `AppException` |
|---|---|
| Timeouts (Ktor and `java.net`) | `Network.Timeout` |
| `UnresolvedAddressException`, `IOException` | `Network.NoConnection` |
| HTTP 401, 403, 404, other 4xx | `Http.Unauthorized`, `Http.Forbidden`, `Http.NotFound`, `Http.Client` |
| HTTP 5xx | `Http.Server` |
| Serialization and content conversion errors | `Serialization` |
| Anything else | `Unknown` |

The 4xx cases also parse TMDb's error body into an `ApiError` when there is one. At the UI edge, `Throwable.toErrorMessageRes()` maps an exception to a string resource and `toSnackbarType()` maps it to a snackbar style.

**Why.** The UI should handle states, not exception hierarchies. A single mapping point means a new failure type is handled in one place.

**Consequences.** Paging's `LoadState.Error` carries the `AppException`, so the list, search and footer all reuse the same mapping. ViewModels expose string resource ids and never build text, which keeps them locale-free and makes the Arabic translation automatic.

---

## 6. Hybrid search

**Decision.** Search asks the API first and falls back to the Room cache only when the device is offline.

- The query lives in `SearchUiState` (and in `SavedStateHandle`, so it survives process death).
- `movies` is built as: trimmed query → `debounce` 350 ms (0 ms for an empty query) → `distinctUntilChanged` → `flatMapLatest` into a new `Pager` over `SearchPagingSource`.
- `SearchPagingSource` calls `search/movie`. If **page 1** fails with a `Network` error, it runs a `LIKE` over cached movie titles (SQLite, so ASCII case-insensitive) (up to 100 rows, with `%`, `_` and `\` escaped). If nothing matches, it returns the network error, which the UI shows as the offline error screen.
- Any other error (401, 5xx, serialization) is not masked by the fallback.
- The result count and the "offline results" flag travel through a callback (`onSummary`) so the result list itself stays a plain `Flow<PagingData<Movie>>`.
- A blank query shows nothing (idle or recent searches), not the main list.
- Search is a `PagingSource` with no mediator, so Paging reports the end of the results on the append state and never on refresh. `toListContent` therefore reads the append state to tell "no results" (refresh finished, append ended, no items) from "still loading". Home and search share this one function.
- Search results are not filtered by certification. Only `include_adult=false` is sent. The certification limit applies to the discover list.

**Why.** API search finds any movie, not just the ones already cached. The fallback keeps search useful offline without pretending the cache is complete, hence the "You're offline. Showing saved results." hint.

**Alternatives.** Local-only search (misses most movies); API-only search (dead offline).

---

## 7. Detail screen: instant partial data

**Decision.** `observeMovieDetail(id)` is `combine(detail row, list row)` and prefers the full detail, falling back to a partial detail built from the list row.

- The screen opens with title, poster, rating and overview from the list row if the detail was never loaded.
- A refresh runs in the background (`refreshMovieDetail`), writes to the `movie_detail` table, and the screen updates.
- If the refresh fails and content is already shown, the user sees a snackbar. If nothing is cached, the user sees the full-screen error with **Try again**.
- Detail requests use `append_to_response=release_dates` to read the US certification in the same call.

**Why.** Opening a movie should never start from a blank screen when the app already knows its title and poster.

---

## 8. Trending is derived from discover

**Decision.** The "Trending today" carousel is not TMDb's trending endpoint. It is the same `discover/movie` request as the list, with `primary_release_date.gte` set to 60 days ago, sorted by popularity, keeping the first 10 results. Each gets a rank and its primary genre name from `genre/movie/list`.

**Why.** It keeps the same certification and adult-content filters as the main list, and it works with the custom API, which has no trending endpoint (there it returns the first 10 movies and no genre names).

**Consequences.** "Trending" means "popular among recent releases", and the name on screen is a product label, not an API term. The genre lookup is best effort: if it fails, the carousel still shows without genre text.

---

## 9. Two data sources behind one API interface

**Decision.** `MovieApi` is an interface with `KtorTmdbApi` and `KtorCustomTrianglzApi`. A Gradle product flavor (`tmdb`, `customTrianglzApi`) sets `BuildConfig.API_SOURCE`; `configModule` turns that into an `ApiConfig`, and `dataModule` instantiates the matching implementation.

The flavor also owns what differs around the API: the base URL, whether a bearer token is sent, cleartext HTTP, the `ACCESS_LOCAL_NETWORK` permission and the FCM topic subscription.

**Why.** The repositories, paging and UI do not care where movies come from. Pointing the app at your own server is a build choice, not a code fork.

**Consequences.** The custom flavor needs a server that returns the shape in `CustomTrianglzApiMovieDto`, and it allows plain HTTP, so use it for development networks only.

---

## 10. Dependency injection

**Decision.** Koin, with four modules assembled in `appModules`: `configModule`, `domainModule`, `dataModule`, `uiModule`. ViewModels use `viewModelOf` and are fetched with `koinViewModel()`.

**Why.** A runtime DI container with a small DSL fits a three-module app, and the same library works in `:domain`, `:data` and `:app`. Hilt would add annotation processing to modules that are otherwise plain Kotlin.

**Consequences.** A missing binding fails at runtime, not at compile time. `WorkManager` workers get their dependencies through `KoinComponent`.

---

## 11. Settings, theme and language

**Decision.** `AppSettings` (theme mode and language) is stored in DataStore and exposed by `SettingsRepository`. `AppViewModel` observes it.

- **Theme:** `ThemeMode` is `SYSTEM`, `LIGHT` or `DARK`. The toggle cycles through them. `MovieTheme` reads the resolved dark flag, and on Android 12+ `MainActivity` also sets the application night mode through `UiModeManager`.
- **Language:** English or Arabic. `ProvideLocale` wraps the Compose tree with a localized `Context`, `Configuration`, `Resources` and `LayoutDirection`, so strings and RTL change instantly with no activity restart.
- **Fonts:** Fraunces for display titles, Plus Jakarta Sans for text, IBM Plex Sans Arabic when the language is Arabic.
- Movie text from TMDb is not translated. No `language=` parameter is sent, so titles and overviews come back in TMDb's default language and the cache does not depend on the app language.

**Why.** A Compose-level locale switch is instant and avoids recreating the activity, which would also drop scroll position and animations.

**Consequences.** `ProvideLocale` only covers text rendered inside the Compose tree. To keep everything else in the same language, `AppViewModel` also calls `Context.applyApplicationLocale(language)` each time the settings flow emits, which updates the application context's resources. Anything that resolves strings through the application context (the update notification, once the app process is running) follows the in-app language. A notification posted by a cold process, before settings load, still uses the device language.

Composables that capture resources inside a long-running effect must read them through `rememberUpdatedState`. `CollectSnackbarMessages` does this, because the first composition can happen before the saved language loads and the captured resources would otherwise stay in the default language.

---

## 12. Push updates

**Decision.** FCM data message → `AppFirebaseMessagingService` → `UpdateCachedMovieWorker` (WorkManager) → `UpdateCachedMovieUseCase` → `MovieUpdateNotifier`.

- The service only parses the payload (`movie_id`, `title`, `overview`, `poster_path`, `release_year`, `vote_average`) and enqueues the worker. Invalid payloads (no valid id) are dropped.
- The worker updates the movie in all three caches (list, detail, trending). It retries up to 3 times on failure.
- A notification is posted only if the movie was cached somewhere. Updating a movie the user has never seen is silent.
- The notification opens `MainActivity` with `trianglz://movie/{id}`. `AppNavHost` declares the matching `navDeepLink`, and `AppRoot` forwards new intents to the navigation controller.
- The `customTrianglzApi` flavor subscribes the device to the `movie-updates` topic at start-up.

**Why.** Doing the cache write in WorkManager makes the update survive the service's short lifetime and gives retries for free. Skipping uncached movies avoids notifications about content the user cannot relate to.

**Consequences.** The deep link is delivered by an explicit intent. The manifest has no external `VIEW` intent filter, so other apps cannot open movie links.

---

## 13. Snackbars

**Decision.** One `SnackbarController` (a Koin singleton) receives `SnackbarMessage`s from ViewModels and screens. `AppRoot` hosts the single `SnackbarHost`. A message has a string resource, a type (`SUCCESS`, `OFFLINE`, `WARNING`, `ERROR`), an optional action and an auto-dismiss flag.

**Why.** Snackbars outlive the screen that raised them, so they are not screen events. A shared controller means one host, one position and one style, and ViewModels need no reference to the UI.

---

## 14. Startup and permissions

**Decision.**

- The splash screen is held until settings load, for at most 1.5 s, so the first frame uses the saved theme and language.
- `AppRoot` shows the navigation graph only once the required permissions are granted. `RequestAppPermissions` asks for them and shows `PermissionNeededScreen` when denied (with **Allow** or **Open settings**, and a re-check when the user returns from system settings).
- Optional permissions (`POST_NOTIFICATIONS`) are requested once, after the required ones.
- Required permissions are computed from the flavor and the OS version: only `customTrianglzApi` on API 37+ needs `ACCESS_LOCAL_NETWORK`. The `tmdb` flavor never shows a permission wall.

**Why.** The custom flavor cannot show anything without local network access, so it is gated. Notifications are a nice-to-have and never block the app.

---

## 15. Quality tooling

- **detekt** (rules in `config/detekt/detekt.yml`) and **Spotless with ktlint** run on every module.
- **Kover** aggregates JVM test coverage across `:app`, `:data` and `:domain`.
- Unit tests cover use cases, mappers, `safeCall`, the API clients (with Ktor `MockEngine`), the `RemoteMediator`, `SearchPagingSource`, repositories and ViewModels.
- Instrumented tests cover the Room DAOs and the `RemoteMediator` against an in-memory database, and the stateless Compose screens.
- Release builds enable R8 minification and resource shrinking, with keep rules in `app/proguard-rules.pro`.
- Branching follows Git Flow: `main`, `develop`, and `feature/*`, `bugfix/*`, `docs/*`, `chore/*` branches merged by pull request.
