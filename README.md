# TrianglZ Movie App

A native Android movie browser built with Jetpack Compose, Clean Architecture and MVI. It loads movies from [TMDb](https://www.themoviedb.org/) (or from your own server), stores everything in Room, and keeps working offline.

- **Offline-first:** the cached list shows immediately, then refreshes in the background.
- **Search:** live results as you type, with a fallback over cached movies when offline.
- **Detail:** backdrop, rating, genres, overview and facts, shown instantly from cached list data while the full detail loads.
- **Theme and language:** system, light and dark themes; English and Arabic with full RTL.
- **Push updates:** an FCM message refreshes a cached movie and posts a notification that opens it.

**Contents:** [App states](#app-states) · [Use cases](#use-cases) · [Architecture](#architecture) · [Configuration](#configuration) · [Testing](#testing) · [Troubleshooting](#troubleshooting) · [Architectural decisions](#architectural-decisions) · [Project structure](#project-structure)

---

## App states

Every screenshot is from a real run of the `tmdbDebug` build on a Pixel emulator (API 37).

### Launch and permissions

| Splash | Notification permission | Local network prompt* | Permission needed* |
|---|---|---|---|
| <img src="docs/screenshots/splash.png" width="170"> | <img src="docs/screenshots/permission-notifications.png" width="170"> | <img src="docs/screenshots/permission-local-network-prompt.png" width="170"> | <img src="docs/screenshots/permission-needed-open-settings.png" width="170"> |

- The splash is held until the saved theme and language load (at most 1.5 s), so the first frame already uses the right theme.
- The notification permission is optional. It is asked once, after the required permissions are granted.
- \*`ACCESS_LOCAL_NETWORK` is required only by the `customTrianglzApi` flavor on Android 17 (API 37). If it is denied, the app shows a blocking screen with **Allow**, or **Open settings** once the system stops asking.

### Home (Discover)

| Content (light) | Content (dark) | Scrolled grid |
|---|---|---|
| <img src="docs/screenshots/home-light.png" width="200"> | <img src="docs/screenshots/home-dark.png" width="200"> | <img src="docs/screenshots/home-grid-scrolled.png" width="200"> |

| Loading skeleton | Refreshing cached data | Offline, cached list |
|---|---|---|
| <img src="docs/screenshots/home-loading-skeleton.png" width="200"> | <img src="docs/screenshots/home-refreshing-cache-chip.png" width="200"> | <img src="docs/screenshots/home-offline-snackbar.png" width="200"> |

| Pagination error | Offline, nothing cached |
|---|---|
| <img src="docs/screenshots/home-paging-error-footer.png" width="200"> | <img src="docs/screenshots/home-error-offline-no-cache.png" width="200"> |

| State | When it appears | What the user can do |
|---|---|---|
| Content | Cached or fresh movies are available. Trending carousel on top, popular grid below. | Tap a movie, tap the search bar, scroll to load more, pull to refresh. |
| Loading skeleton | First launch with an empty cache, before the first page arrives. | Wait. |
| Refreshing | Cached movies are shown while a refresh runs: a "Showing saved movies · Refreshing…" chip. | Keep browsing. |
| Updated | The refresh finished: a green "Updated just now" snackbar. | Dismiss, or wait. |
| Offline with cache | The refresh failed but movies are cached: the list stays and an offline snackbar offers **Retry**. | Keep browsing, retry. |
| Pagination footer | Loading the next page shows a spinner. A failure shows an error row with **Retry**. | Retry the page. |
| Full-screen error | The first load failed and nothing is cached: "You're offline", **Try again**. | Try again. |

The grid loads 20 movies per page. The "Trending today" carousel shows the 10 most popular movies released in the last 60 days.

### Movie detail

| Light | Dark | Opened from a link |
|---|---|---|
| <img src="docs/screenshots/detail-light.png" width="200"> | <img src="docs/screenshots/detail-dark.png" width="200"> | <img src="docs/screenshots/detail-from-deeplink.png" width="200"> |

| Offline, list data only | Error: offline | Error: not found |
|---|---|---|
| <img src="docs/screenshots/detail-offline-list-data-only.png" width="200"> | <img src="docs/screenshots/detail-error-offline.png" width="200"> | <img src="docs/screenshots/detail-error-not-found.png" width="200"> |

| State | When it appears |
|---|---|
| Full detail | Backdrop, poster, year, runtime, certification, rating and votes, tagline, genres, overview, release date, language, status, budget. |
| Skeleton | The movie is not cached at all and the request is still running. |
| List data only | The movie is cached from the list but the detail has not loaded. The screen shows title, poster, rating and overview, and a snackbar reports the failed refresh. |
| Refresh error snackbar | The background refresh failed while content is already shown. The type depends on the error: offline, warning (timeout, server) or error. |
| Full-screen error | Nothing is cached and the request failed. Messages: offline, timeout, invalid API key, movie not found, server problem, unknown. **Try again** retries. |

### Search

| Idle | Recent searches | Loading | Results |
|---|---|---|---|
| <img src="docs/screenshots/search-idle.png" width="170"> | <img src="docs/screenshots/search-recent.png" width="170"> | <img src="docs/screenshots/search-loading.png" width="170"> | <img src="docs/screenshots/search-results.png" width="170"> |

| No results | Offline: saved results | Offline: no saved match |
|---|---|---|
| <img src="docs/screenshots/search-empty.png" width="200"> | <img src="docs/screenshots/offline-search-fallback.png" width="200"> | <img src="docs/screenshots/offline-search-error.png" width="200"> |

| State | When it appears |
|---|---|
| Idle | The query is empty and there are no recent searches: "Find a movie". |
| Recent searches | The query is empty and previous searches exist. Tap a chip to search again. |
| Loading | Skeleton rows while a query runs (350 ms after the last keystroke). |
| Results | "Results for …" with the total match count. Results are paged. |
| No results | The query ran and matched nothing: "No movies match …" with a hint to check the spelling. |
| Offline: saved results | The network failed on the first page, so the query ran over cached movies (up to 100). A hint says "You're offline. Showing saved results." |
| Offline: no saved match | The network failed and no cached title matches. The screen shows the offline error with **Try again**. |

A query is saved to recent searches when you submit it or open a result.

### Language and theme

The two buttons at the top right of every screen except search switch the language and the theme.

| Home, Arabic (RTL) | Detail, Arabic (RTL) |
|---|---|
| <img src="docs/screenshots/home-arabic.png" width="200"> | <img src="docs/screenshots/detail-arabic.png" width="200"> |

- **Theme** cycles system, light, dark. The icon shows the current mode.
- **Language** toggles English and Arabic. Arabic mirrors the whole layout and uses an Arabic font. Movie titles and overviews stay in TMDb's default language; only the app text is localized.
- Both choices are saved and restored on the next launch.

### Movie update notification

Not shown as a screenshot because it needs a real FCM push. The flow:

1. An FCM data message arrives with `movie_id`, `title`, `overview`, `poster_path`, `release_year`, `vote_average`.
2. `UpdateCachedMovieWorker` (WorkManager, up to 3 attempts) overwrites the cached copies of that movie.
3. If the movie was cached anywhere, the app posts a "Movie updated" notification.
4. Tapping it opens the detail screen through `trianglz://movie/{id}`.

---

## Use cases

| # | Use case | Steps | Outcome |
|---|---|---|---|
| 1 | Browse popular movies | Open the app, scroll the grid | Cached page shows at once, new pages append as you scroll |
| 2 | See what is trending | Swipe the carousel on the home screen | Ten recent popular movies with rating, genre and year |
| 3 | Refresh the list | Pull down on the home screen | Chip while refreshing, then an "Updated just now" snackbar |
| 4 | Read movie details | Tap a poster or a carousel card | Detail opens with list data, then fills in |
| 5 | Search by title | Tap the search bar, type | Live results with a match count |
| 6 | Repeat a search | Open search with an empty query, tap a chip | Query filled in, results shown |
| 7 | Use the app offline | Launch without a connection | Cached list, cached detail, search over cached titles |
| 8 | Recover from an error | Tap **Retry** or **Try again** | The failed request runs again |
| 9 | Switch theme | Tap the theme button | System, light, dark; remembered |
| 10 | Switch language | Tap the translate button | English or Arabic with RTL; remembered |
| 11 | Open an updated movie | Tap the update notification | Detail screen for that movie |

---

## Architecture

Three Gradle modules. The UI layer uses MVI. Dependencies point inward: `:app` and `:data` depend on `:domain`, and `:domain` depends on nothing Android.

```mermaid
flowchart LR
    subgraph app[":app (UI layer)"]
        Screen["Compose Screen"] --> Root["Root composable"]
        Root --> VM["ViewModel<br/>UiState / UiAction / UiEvent"]
    end
    subgraph domain[":domain"]
        UC["Use cases"] --> Repo["Repository interfaces"]
    end
    subgraph data[":data"]
        RepoImpl["Repository implementations"]
        Mediator["RemoteMediator<br/>SearchPagingSource"]
        Room[("Room<br/>movies.db")]
        Ktor["Ktor client + safeCall"]
        DS[("DataStore<br/>settings")]
    end
    VM --> UC
    RepoImpl -. implements .-> Repo
    RepoImpl --> Mediator
    Mediator --> Room
    Mediator --> Ktor
    RepoImpl --> Room
    RepoImpl --> DS
    Ktor --> API(["TMDb or custom API"])
```

| Module | Responsibility | Key types |
|---|---|---|
| `:domain` | Pure Kotlin. Models, repository contracts, use cases, error types. | `Movie`, `MovieDetail`, `MovieRepository`, `GetMoviesUseCase`, `AppException` |
| `:data` | Remote and local data sources, paging, mappers, repository implementations. | `MovieRemoteMediator`, `SearchPagingSource`, `AppDatabase`, `KtorTmdbApi`, `safeCall` |
| `:app` | Screens, ViewModels, navigation, design system, DI wiring, FCM, WorkManager. | `MovieListViewModel`, `AppRoot`, `AppNavHost`, `UpdateCachedMovieWorker` |

### Data flow: the movie list

```mermaid
sequenceDiagram
    participant UI as Home screen
    participant P as Pager (Paging 3)
    participant M as RemoteMediator
    participant DB as Room
    participant API as TMDb
    UI->>P: collect PagingData
    P->>DB: read cached movies
    DB-->>UI: cached page, shown immediately
    P->>M: initialize() → launch initial refresh
    M->>API: GET discover/movie?page=1
    API-->>M: page 1
    M->>DB: replace movies and remote keys
    DB-->>UI: list updates, "Updated just now"
    UI->>P: scroll to the end
    P->>M: append
    M->>DB: read next page key
    M->>API: GET discover/movie?page=N
    M->>DB: append page and keys
```

Room is the single source of truth: the UI never reads from the network directly. If a refresh fails, the cached rows stay on screen and the error is shown as a snackbar.

### MVI in the UI layer

Each feature has a contract with three types:

| Type | Direction | Carries |
|---|---|---|
| `UiState` | ViewModel → UI | What the screen shows, exposed as a `StateFlow` |
| `UiAction` | UI → ViewModel | User actions, sent with `onAction(action)` |
| `UiEvent` | ViewModel → UI | One-time effects such as navigation, via a buffered `Channel` |

Each feature also splits its UI into a `Root` composable, which owns the ViewModel, collects state and events, and a stateless `Screen` that only takes values and callbacks. Snackbars are not events: ViewModels send a `SnackbarMessage` to the shared `SnackbarController`, and `AppRoot` hosts the single snackbar.

### Error handling

```
Throwable ──safeCall──▶ AppException ──toErrorMessageRes()──▶ string resource ──▶ UI
```

| Failure | `AppException` | Message | Snackbar type |
|---|---|---|---|
| No network, DNS failure, I/O error | `Network.NoConnection` | You're offline | Offline |
| Connect, socket or request timeout | `Network.Timeout` | Taking too long, please retry | Warning |
| HTTP 401 or 403 | `Http.Unauthorized`, `Http.Forbidden` | Invalid API key | Error |
| HTTP 404 | `Http.NotFound` | Movie not found | Error |
| HTTP 5xx | `Http.Server` | Server problem, please retry | Warning |
| Malformed response | `Serialization` | Something went wrong | Error |
| Anything else | `Unknown` | Something went wrong | Error |

ViewModels never build display text. They expose string resource ids, which keeps them locale-free.

### Tech stack

| Area | Library |
|---|---|
| UI | Jetpack Compose, Material 3, Navigation Compose (type-safe routes), Coil 3 |
| Async | Kotlin Coroutines and Flow |
| Paging | Paging 3 with `RemoteMediator` |
| Local data | Room, DataStore Preferences |
| Network | Ktor client (OkHttp engine), kotlinx.serialization |
| DI | Koin |
| Background work | WorkManager, Firebase Cloud Messaging |
| Quality | detekt, Spotless with ktlint, Kover |
| Tests | JUnit, MockK, Turbine, Ktor `MockEngine`, Robolectric, AndroidX and Compose UI tests |

Versions are pinned in `gradle/libs.versions.toml`. The project targets API 37 (`minSdk` 26) and builds with JDK 17.

---

## Configuration

### Requirements

- Android Studio with the Android SDK for API 37
- JDK 17
- A device or emulator on API 26 or higher
- A TMDb account, and a Firebase project if you want push updates

### 1. TMDb API key

The default `tmdb` flavor authenticates with a TMDb **API Read Access Token** (the long v4 token, sent as `Authorization: Bearer <token>`).

1. Sign in at <https://www.themoviedb.org/settings/api> and copy the **API Read Access Token**.
2. Add it to `local.properties` in the project root. This file is git-ignored, so the key is never committed.

```properties
TMDB_ACCESS_TOKEN=eyJhbGciOi...
```

> [!WARNING]
> Without a token every TMDb call returns 401 and the app shows "Invalid API key". Debug builds also log `TMDB_ACCESS_TOKEN is empty` to Logcat (tag `TmdbHttp`).

### 2. Firebase (`google-services.json`)

The app uses FCM, and the Google Services plugin needs a Firebase config to build.

1. Create a Firebase project and add an Android app with the package `com.trianglz.movieapp`.
2. Download `google-services.json` and place it at `app/google-services.json`. It is git-ignored.

In debug builds the FCM token is written to Logcat (tag `AppFcmService`), which is useful for sending test pushes.

### 3. All `local.properties` keys

| Key | Used by | Default | Purpose |
|---|---|---|---|
| `TMDB_ACCESS_TOKEN` | `tmdb` flavor | empty | TMDb bearer token |
| `CUSTOM_TRIANGLZ_API_BASE_URL` | `customTrianglzApi` flavor | `http://10.0.2.2:8081/` | Base URL of your own server (`10.0.2.2` is the host machine from the emulator) |
| `SIGN_RELEASE_WITH_DEBUG_KEY` | release builds | unset | Set to `true` to sign a release build with the debug key so it can be installed locally. Never use this for a real release. |

### 4. Build and run

| Goal | Command |
|---|---|
| Install the TMDb debug build | `./gradlew :app:installTmdbDebug` |
| Install the custom API debug build | `./gradlew :app:installCustomTrianglzApiDebug` |
| Release build (R8 and resource shrinking on) | `./gradlew :app:assembleTmdbRelease` |
| Unit tests | `./gradlew test` |
| Instrumented tests (device needed) | `./gradlew connectedCheck` |
| Format check and lint | `./gradlew spotlessCheck detekt` |
| Coverage report | `./gradlew koverHtmlReport` |

Or pick the `tmdbDebug` build variant in Android Studio and press Run.

### Build flavors

| | `tmdb` (default) | `customTrianglzApi` |
|---|---|---|
| Data source | TMDb v3 API | Your own server |
| Base URL | `https://api.themoviedb.org/3/` | `CUSTOM_TRIANGLZ_API_BASE_URL` |
| Auth | Bearer token | None |
| Cleartext HTTP | No | Yes (debug and release) |
| Extra permission | None | `ACCESS_LOCAL_NETWORK` (API 37+) |
| FCM topic | Not subscribed | Subscribes to `movie-updates` |
| Endpoints | `discover/movie`, `search/movie`, `movie/{id}`, `genre/movie/list` | `api/movies`, `api/movies/search`, `api/movies/{id}` (`page`, `size`, `query`) |

The flavor sets `BuildConfig.API_SOURCE`, `API_BASE_URL` and `TMDB_ACCESS_TOKEN`. `configModule` reads them into an `ApiConfig`, and `dataModule` picks the matching `MovieApi` implementation.

### Requests the TMDb flavor sends

| Use | Request |
|---|---|
| Popular list | `discover/movie?include_adult=false&certification_country=US&certification.lte=PG-13&sort_by=popularity.desc&page=N` |
| Trending | The same discover request with `primary_release_date.gte` set to 60 days ago, first 10 results |
| Search | `search/movie?query=…&include_adult=false&page=N` (no certification filter) |
| Detail | `movie/{id}?append_to_response=release_dates` |
| Images | `https://image.tmdb.org/t/p/` plus a size and the poster or backdrop path |

Timeouts: 15 s to connect, 30 s for the socket and for the whole request.

### Permissions

| Permission | Required | Purpose |
|---|---|---|
| `INTERNET` | Yes | Network access |
| `POST_NOTIFICATIONS` | No (API 33+) | Movie update notifications |
| `ACCESS_LOCAL_NETWORK` | Only for `customTrianglzApi` on API 37+ | Reaching a server on your network |

### Release builds

Release builds enable R8 minification and resource shrinking. Keep rules live in `app/proguard-rules.pro`. Signing is not configured in the repo; provide your own signing config, or use `SIGN_RELEASE_WITH_DEBUG_KEY=true` for local testing only.

---

## Testing

| Kind | Where | Covers | Run |
|---|---|---|---|
| Unit (JVM) | `domain`, `data`, `app` (`src/test`) | Use cases, mappers, `safeCall`, API clients (Ktor `MockEngine`), `RemoteMediator`, `SearchPagingSource`, repositories, ViewModels, list-state mapping | `./gradlew test` |
| Instrumented | `data/src/androidTest` | Room DAOs and the `RemoteMediator` against an in-memory database | `./gradlew :data:connectedCheck` |
| Compose UI | `app/src/androidTest` | Stateless screens driven by fake state: list, search, detail | `./gradlew :app:connectedCheck` |

Screens take plain values and callbacks, so UI tests need no ViewModel, network or Koin. Coverage for the JVM tests is `./gradlew koverHtmlReport`. Static checks are `./gradlew spotlessCheck detekt`; run `./gradlew spotlessApply` to format.

---

## Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| Build fails with `File google-services.json is missing` | The Firebase config is git-ignored | Add `app/google-services.json` (see [Firebase](#2-firebase-google-servicesjson)) |
| Every screen shows "Invalid API key" | `TMDB_ACCESS_TOKEN` is empty or is the v3 API key | Use the **API Read Access Token** in `local.properties`, then rebuild |
| "You're offline" on an emulator with a working host connection | The emulator lost DNS | Toggle airplane mode on the emulator, or cold boot it |
| `customTrianglzApi` shows a permission screen | `ACCESS_LOCAL_NETWORK` was denied (API 37+) | Tap **Allow**, or **Open settings** and grant it |
| `customTrianglzApi` shows "You're offline" | The server is not reachable at `CUSTOM_TRIANGLZ_API_BASE_URL` | Start it, and use `10.0.2.2` instead of `localhost` on an emulator |
| Stale data after changing the database schema | Room drops and recreates the cache tables on a version change | Nothing to do; the cache refills from the network |
| Release build will not install | It is unsigned | Set `SIGN_RELEASE_WITH_DEBUG_KEY=true` for local testing only |

---

## Architectural decisions

Short version below. The reasoning, alternatives and consequences for each are in [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

| # | Decision | Why |
|---|---|---|
| 1 | Three modules: `:app`, `:domain`, `:data` | Enforces the dependency rule without a module per layer |
| 2 | Room is the single source of truth, filled by a `RemoteMediator` | Cache-first start and offline use come from one mechanism |
| 3 | `paging-common` inside `:domain` | Use cases return `Flow<PagingData>` and stay free of Android |
| 4 | MVI with `UiState`, `UiAction`, `UiEvent` | One predictable data flow per screen |
| 5 | Stateless screens behind a `Root` composable | Screens are previewable and testable without a ViewModel |
| 6 | `safeCall` maps every failure to `AppException` | The UI handles states, not exceptions |
| 7 | Hybrid search: API first, Room `LIKE` when offline | Live results online, usable results offline |
| 8 | Detail is `combine(detail, list row)` | A screen shows data on the first frame, then fills in |
| 9 | "Trending" is derived from discover, not TMDb's trending endpoint | It keeps the certification filter and works on the custom API |
| 10 | `MovieApi` interface with two implementations, picked by flavor | The same app runs on TMDb or your own server |
| 11 | Koin for DI | Light setup, works in all three modules |
| 12 | Settings in DataStore, applied through a Compose locale provider | Theme and language change instantly, with no activity restart |
| 13 | FCM → WorkManager → use case → notification | A push updates the cache reliably, even when the app is closed |
| 14 | Snackbars go through one shared controller | One snackbar host, no duplicated UI events |

---

## Project structure

```
app/src/main/java/com/trianglz/movieapp/
├── App.kt, MainActivity.kt        Koin start-up, splash, edge-to-edge
├── root/                          AppRoot, AppViewModel, permission screens
├── navigation/                    AppNavHost, routes, deep link
├── feature/
│   ├── movielist/                 contract, mapper, viewmodel, ui
│   ├── moviedetail/               contract, display, viewmodel, ui
│   └── search/                    contract, viewmodel, ui
├── designsystem/                  theme, components (movie, detail, search, feedback, common)
├── common/                        events, snackbar, paging helpers, extensions, permissions
├── fcm/, work/, notification/     push updates
└── di/                            Koin modules

domain/src/main/kotlin/…/domain/   model, repository, usecase, error
data/src/main/kotlin/…/data/       remote (api, client, dto), local (dao, entity, datasource),
                                   paging, mapper, repository, di
docs/                              ARCHITECTURE.md, screenshots/
config/detekt/                     detekt rules
```

Code conventions (comments, MVI naming, state updates) are in `.claude/docs/conventions.md`.

---

## Acknowledgements

This product uses the TMDB API but is not endorsed or certified by TMDB. Movie data and images are provided by [The Movie Database](https://www.themoviedb.org/).
