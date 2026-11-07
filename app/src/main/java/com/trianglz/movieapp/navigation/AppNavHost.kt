package com.trianglz.movieapp.navigation

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.trianglz.movieapp.designsystem.modifier.LocalNavAnimatedVisibilityScope
import com.trianglz.movieapp.designsystem.modifier.LocalSharedTransitionScope
import com.trianglz.movieapp.feature.moviedetail.ui.MovieDetailRoot
import com.trianglz.movieapp.feature.movielist.ui.MovieListRoot
import com.trianglz.movieapp.feature.search.ui.SearchRoot
import com.trianglz.movieapp.navigation.route.MovieDetailRoute
import com.trianglz.movieapp.navigation.route.MovieListRoute
import com.trianglz.movieapp.navigation.route.SearchRoute

@Composable
fun AppNavHost(navController: NavHostController) {
    SharedTransitionLayout {
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
            NavHost(navController = navController, startDestination = MovieListRoute) {
                composable<MovieListRoute> {
                    CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                        MovieListRoot(
                            onMovieClick = { navController.navigate(MovieDetailRoute(it)) },
                            onSearchClick = { navController.navigate(SearchRoute) },
                        )
                    }
                }
                composable<SearchRoute> {
                    CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                        SearchRoot(
                            onBack = navController::popBackStack,
                            onMovieClick = { navController.navigate(MovieDetailRoute(it)) },
                        )
                    }
                }
                composable<MovieDetailRoute>(
                    deepLinks = listOf(navDeepLink<MovieDetailRoute>(basePath = MOVIE_DEEP_LINK)),
                ) {
                    CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                        MovieDetailRoot(onBack = navController::popBackStack)
                    }
                }
            }
        }
    }
}
