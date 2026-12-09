package com.etologic.pointscorer.injection

import com.etologic.pointscorer.app.main.activity.MainActivityViewModel
import com.etologic.pointscorer.app.main.fragments.player.PlayerFragmentViewModel
import com.etologic.pointscorer.data.repositories.players.PlayersMemoryDataSource
import com.etologic.pointscorer.data.repositories.players.PlayersRepository
import com.etologic.pointscorer.data.repositories.players.PlayersSharedPrefsDataSource
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { PlayersMemoryDataSource() }
    single { PlayersSharedPrefsDataSource(androidContext()) }
    single { PlayersRepository(androidContext(), get(), get()) }
    viewModel { MainActivityViewModel(get()) }
    viewModel { PlayerFragmentViewModel(get()) }
}
