package org.megamind.rdc_etat_civil_app.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.megamind.rdc_etat_civil_app.data.repositoryImp.AuthRepositoryImp
import org.megamind.rdc_etat_civil_app.data.repositoryImp.DataStoreRepositoryImp
import org.megamind.rdc_etat_civil_app.data.repositoryImp.StatRespositoryImp
import org.megamind.rdc_etat_civil_app.data.remote.service.AuthService
import org.megamind.rdc_etat_civil_app.data.remote.service.StatService
import org.megamind.rdc_etat_civil_app.domain.repository.AuthRepository
import org.megamind.rdc_etat_civil_app.domain.repository.DataStoreRepository
import org.megamind.rdc_etat_civil_app.domain.repository.StatRepository
import org.megamind.rdc_etat_civil_app.domain.use_case.GetCurrentUserInfoUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.LoginUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindCommuneStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindEntiteStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindGlobalStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindProvinceStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.StatUseCases
import org.megamind.rdc_etat_civil_app.ui.screen.auth.AuthViewModel
import org.megamind.rdc_etat_civil_app.ui.screen.dashBoard.DashBoardViewModel
import org.megamind.rdc_etat_civil_app.ui.screen.main.MainViewModel
import org.megamind.rdc_etat_civil_app.utilis.AppDataStore


val mainModule = module {

    //service
    single { AuthService(get()) }

    //Repo
    single<AuthRepository> { AuthRepositoryImp(get()) }
    single { StatService(get()) }
    single<StatRepository> { StatRespositoryImp(get()) }
    single<DataStoreRepository> { DataStoreRepositoryImp() }

    //useCases
    single { LoginUseCase(get()) }
    single { GetCurrentUserInfoUseCase(get()) }
    single {
        StatUseCases(
            findGlobalStat = FindGlobalStatUseCase(get()),
            findProvinceStat = FindProvinceStatUseCase(get()),
            findEntiteStat = FindEntiteStatUseCase(get()),
            findCommuneStat = FindCommuneStatUseCase(get())
        )
    }

    //viewModels
    viewModel { AuthViewModel(get(), get()) }
    viewModel { MainViewModel(get()) }
    viewModel {
        DashBoardViewModel(
            findGlobalStatUseCase = get(),
            findProvinceStatUseCase = get(),
            findEntiteStatUseCase = get(),
            findCommuneStatUseCase = get(),
            getCurrentUserInfoUseCase = get()
        )
    }

    //dataStore
    single<DataStore<Preferences>> { AppDataStore.dataStore }

}
