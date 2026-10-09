package com.apols.shopapp.app.di

// Aggregates all Koin modules for the app. Add new feature modules here
// (e.g. authModule, syncModule, staffModule) as they are implemented.
val appModules = listOf(
    databaseModule,
    repositoryModule,
    viewModelModule
)
