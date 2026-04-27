package org.megamind.rdc_etat_civil_app.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.megamind.rdc_etat_civil_app.data.repositoryImp.AuthRepositoryImp
import org.megamind.rdc_etat_civil_app.data.repositoryImp.DataStoreRepositoryImp
import org.megamind.rdc_etat_civil_app.data.service.AuthService
import org.megamind.rdc_etat_civil_app.domain.repository.AuthRepository
import org.megamind.rdc_etat_civil_app.domain.repository.DataStoreRepository
import org.megamind.rdc_etat_civil_app.domain.use_case.LoginUseCase
import org.megamind.rdc_etat_civil_app.ui.screen.main.MainViewModel
import org.megamind.rdc_etat_civil_app.ui.screen.auth.AuthViewModel
import org.megamind.rdc_etat_civil_app.utilis.AppDataStore


val mainModule = module {

    single {
        AuthService(get())
    }

    single<AuthRepository> {
        AuthRepositoryImp(get())
    }

    single {
        LoginUseCase(get())
    }


    viewModel {
        AuthViewModel(get(), get())
    }

    viewModel {
        MainViewModel(get())
    }


    single<DataStore<Preferences>> { AppDataStore.dataStore }
    single<DataStoreRepository> { DataStoreRepositoryImp() }

}