package com.etologic.pointscorer.di

import com.etologic.pointscorer.data.AppDatabase
import com.etologic.pointscorer.data.BackgroundPhotos
import com.etologic.pointscorer.data.GamesRepository
import com.etologic.pointscorer.ui.game.GameViewModel
import com.etologic.pointscorer.ui.history.HistoryViewModel
import com.etologic.pointscorer.ui.newgame.NewGameViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val sharedModule = module {
    single { get<AppDatabase>().gamesDao() }
    single { GamesRepository(get()) }
    single { BackgroundPhotos(get()) }
    viewModelOf(::HistoryViewModel)
    viewModelOf(::NewGameViewModel)
    viewModel { params -> GameViewModel(gameId = params.get(), repository = get(), photos = get()) }
}

/** Provides the [AppDatabase], which each platform builds in its own way. */
expect val platformModule: Module
