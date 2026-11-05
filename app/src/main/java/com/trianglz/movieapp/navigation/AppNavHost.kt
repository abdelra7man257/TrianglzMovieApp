package com.trianglz.movieapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.trianglz.movieapp.feature.movielist.MovieListRoot
import com.trianglz.movieapp.feature.search.SearchRoot

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = MovieListRoute) {
        composable<MovieListRoute> {
            MovieListRoot(
                onMovieClick = {},
                onSearchClick = { navController.navigate(SearchRoute) },
            )
        }
        composable<SearchRoute> {
            SearchRoot(
                onBack = navController::popBackStack,
                onMovieClick = {},
            )
        }
    }
}
