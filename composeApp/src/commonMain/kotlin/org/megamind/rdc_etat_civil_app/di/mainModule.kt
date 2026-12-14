package org.megamind.rdc_etat_civil_app.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.megamind.rdc_etat_civil_app.data.remote.service.AuthService
import org.megamind.rdc_etat_civil_app.data.remote.service.CertificatNaissanceService
import org.megamind.rdc_etat_civil_app.data.remote.service.EtablissementSanteService
import org.megamind.rdc_etat_civil_app.data.remote.service.ExcelReportService
import org.megamind.rdc_etat_civil_app.data.remote.service.PersonneService
import org.megamind.rdc_etat_civil_app.data.remote.service.StatService
import org.megamind.rdc_etat_civil_app.data.remote.service.TerritoireService
import org.megamind.rdc_etat_civil_app.data.remote.service.UtilisateurService
import org.megamind.rdc_etat_civil_app.data.repositoryImp.AuthRepositoryImp
import org.megamind.rdc_etat_civil_app.data.repositoryImp.CertificatNaissanceRepositoryImpl
import org.megamind.rdc_etat_civil_app.data.repositoryImp.DataStoreRepositoryImp
import org.megamind.rdc_etat_civil_app.data.repositoryImp.EtablissementSanteRepositoryImpl
import org.megamind.rdc_etat_civil_app.data.repositoryImp.ExcelReportRepositoryImp
import org.megamind.rdc_etat_civil_app.data.repositoryImp.PersonneRepositoryImpl
import org.megamind.rdc_etat_civil_app.data.repositoryImp.TerritoireRepositoryImpl
import org.megamind.rdc_etat_civil_app.data.repositoryImp.StatRespositoryImp
import org.megamind.rdc_etat_civil_app.data.repositoryImp.UtilisateurRepositoryImpl
import org.megamind.rdc_etat_civil_app.domain.repository.AuthRepository
import org.megamind.rdc_etat_civil_app.domain.repository.CertificatNaissanceRepository
import org.megamind.rdc_etat_civil_app.domain.repository.DataStoreRepository
import org.megamind.rdc_etat_civil_app.domain.repository.EtablissementSanteRepository
import org.megamind.rdc_etat_civil_app.domain.repository.ExcelReportRepository
import org.megamind.rdc_etat_civil_app.domain.repository.PersonneRepository
import org.megamind.rdc_etat_civil_app.domain.repository.TerritoireRepository
import org.megamind.rdc_etat_civil_app.domain.repository.StatRepository
import org.megamind.rdc_etat_civil_app.domain.repository.UtilisateurRepository
import org.megamind.rdc_etat_civil_app.domain.use_case.GetCurrentUserInfoUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.LoginUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.certificat.CreateCertificatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.certificat.DeleteCertificatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.certificat.DownloadCertificatPdfUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.certificat.GetCertificatByIdUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.certificat.GetCertificatsPageUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.certificat.GetCertificatsPagingUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.certificat.SearchCertificatsPagingUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.certificat.UpdateCertificatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.excel.GenerateDecesReportUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.excel.GenerateGlobalReportUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.excel.GenerateMariageReportUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.excel.GenerateNaissanceReportUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.etablissement.GetEtablissementSanteByIdUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.personne.RechercherParentUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.territoire.commune.GetAllCommuneAndInsertLocallyUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.territoire.commune.GetCommuneByIdFormLocal
import org.megamind.rdc_etat_civil_app.domain.use_case.territoire.entite.GetAllEntiteAndInsertLocallyUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.territoire.entite.GetEntiteByIdFromLocal
import org.megamind.rdc_etat_civil_app.domain.use_case.territoire.province.GetProvinceByIdUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.territoire.province.GetAllProvincesAndInsertIntoLocal
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindCertificatsStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindCommuneStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindEntiteStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindGlobalStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindProvinceStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.GetLastRecordsUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.ChangerStatutCompteUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.ChargerReferentielTerritorialUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.CreerCompteUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.ListerComptesUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.ListerEtablissementsParCommuneUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.ModifierCompteUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.ReinitialiserMotDePasseUseCase
import org.megamind.rdc_etat_civil_app.ui.screen.auth.AuthViewModel
import org.megamind.rdc_etat_civil_app.ui.screen.dashBoard.DashBoardViewModel
import org.megamind.rdc_etat_civil_app.ui.screen.main.MainViewModel
import org.megamind.rdc_etat_civil_app.ui.screen.naissance.NaissanceViewModel
import org.megamind.rdc_etat_civil_app.ui.screen.utilisateur.UtilisateursViewModel
import org.megamind.rdc_etat_civil_app.utilis.AppDataStore


val mainModule = module {

    //service
    single { AuthService(get()) }
    single { StatService(get()) }
    single { TerritoireService(get()) }
    single { ExcelReportService(get()) }
    single { CertificatNaissanceService(get()) }
    single { EtablissementSanteService(get()) }
    single { PersonneService(get()) }
    single { UtilisateurService(get()) }


    //Repo
    single<AuthRepository> { AuthRepositoryImp(get()) }

    single<StatRepository> { StatRespositoryImp(get()) }
    single<DataStoreRepository> { DataStoreRepositoryImp() }
    single<TerritoireRepository> { TerritoireRepositoryImpl(get(), get()) }
    single<ExcelReportRepository> { ExcelReportRepositoryImp(get()) }
    single<CertificatNaissanceRepository> { CertificatNaissanceRepositoryImpl(get()) }
    single<EtablissementSanteRepository> { EtablissementSanteRepositoryImpl(get(), get()) }
    single<PersonneRepository> { PersonneRepositoryImpl(get()) }
    single<UtilisateurRepository> { UtilisateurRepositoryImpl(get()) }


    //useCases
    single { LoginUseCase(get()) }
    single { GetCurrentUserInfoUseCase(get()) }
    single { FindGlobalStatUseCase(get()) }
    single { FindProvinceStatUseCase(get()) }
    single { FindEntiteStatUseCase(get()) }
    single { FindCommuneStatUseCase(get()) }
    single { FindCertificatsStatUseCase(get()) }
    single { GetAllProvincesAndInsertIntoLocal(get()) }
    single { GetProvinceByIdUseCase(get()) }
    single { GetAllEntiteAndInsertLocallyUseCase(get()) }
    single { GetEntiteByIdFromLocal(get()) }
    single { GetAllCommuneAndInsertLocallyUseCase(get()) }
    single { GetCommuneByIdFormLocal(get()) }
    single {  GetLastRecordsUseCase(get()) }
    single { GenerateNaissanceReportUseCase(get()) }
    single { GenerateMariageReportUseCase(get()) }
    single { GenerateDecesReportUseCase(get()) }
    single { GenerateGlobalReportUseCase(get()) }

    single { CreateCertificatUseCase(get()) }
    single { GetCertificatsPagingUseCase(get()) }
    single { GetCertificatsPageUseCase(get()) }
    single { SearchCertificatsPagingUseCase(get()) }
    single { GetCertificatByIdUseCase(get()) }
    single { UpdateCertificatUseCase(get()) }
    single { DeleteCertificatUseCase(get()) }
    single { DownloadCertificatPdfUseCase(get()) }
    single { GetEtablissementSanteByIdUseCase(get()) }
    single { RechercherParentUseCase(get()) }
    single { ListerComptesUseCase(get()) }
    single { CreerCompteUseCase(get()) }
    single { ModifierCompteUseCase(get()) }
    single { ReinitialiserMotDePasseUseCase(get()) }
    single { ChangerStatutCompteUseCase(get()) }
    single { ChargerReferentielTerritorialUseCase(get()) }
    single { ListerEtablissementsParCommuneUseCase(get()) }

    //viewModels
    viewModel { AuthViewModel(get(), get(), get(), get(), get()) }
    viewModel { MainViewModel(get(), get(), get(), get(), get()) }
    viewModel {
        DashBoardViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get())
    }
    viewModel { UtilisateursViewModel(get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { NaissanceViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }

    //dataStore
    single<DataStore<Preferences>> { AppDataStore.dataStore }

}
