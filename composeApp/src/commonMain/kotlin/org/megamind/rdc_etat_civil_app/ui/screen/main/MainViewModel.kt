package org.megamind.rdc_etat_civil_app.ui.screen.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.auth0.jwt.JWT
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.megamind.rdc_etat_civil_app.di.TokenManager
import org.megamind.rdc_etat_civil_app.domain.model.Entite
import org.megamind.rdc_etat_civil_app.domain.model.Province
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.repository.DataStoreRepository

class MainViewModel(private val dataStoreRepository: DataStoreRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminMainUiState())
    val uiState = _uiState.asStateFlow()


    init {
         getUserInfo()
    }

    private fun getUserInfo() {

        viewModelScope.launch {
            dataStoreRepository.Token.collect { token ->
                val decodedJWT = JWT.decode(token)
                val userName = decodedJWT.getClaim("name").asString()

                val userRole = decodedJWT.getClaim("role")
                    .asString()
                    ?.let { Role.valueOf(it) } // conversion String → Role

                val provinceId = decodedJWT.getClaim("provinceId")
                    .asString()
                    ?.toLongOrNull()

                val entiteId = decodedJWT.getClaim("entiteId")
                    .asString()
                    ?.toLongOrNull()

                val communeId = decodedJWT.getClaim("communeId")
                    .asString()
                    ?.toLongOrNull()

                _uiState.update {
                    it.copy(
                        userName = userName,
                        userRole = userRole,
                        idProvince = provinceId,
                        idEntite = entiteId,
                        idCommune = communeId
                    )
                }

            }

        }


    }
}

data class AdminMainUiState(

    val userName: String? = null,
    val userRole: Role? = null,
    val idProvince: Long? = null,
    val idEntite: Long? = null,
    val idCommune: Long? = null,
)