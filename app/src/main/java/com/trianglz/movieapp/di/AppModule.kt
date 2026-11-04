package com.trianglz.movieapp.di

import com.trianglz.movieapp.data.di.dataModule
import com.trianglz.movieapp.domain.di.domainModule

val appModules = listOf(configModule, domainModule, dataModule, uiModule)
