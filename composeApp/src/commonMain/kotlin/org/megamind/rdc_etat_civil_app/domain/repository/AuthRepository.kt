package org.megamind.rdc_etat_civil_app.domain.repository

import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.utils.Token
import org.megamind.rdc_etat_civil_app.utilis.Result


interface AuthRepository {

    suspend fun login(userName: String, passWord: String): Result<Token>

    suspend fun register(
        username: String,
        password: String,
        role: Role,
        provinceId: Long? = null,
        entiteId: Long? = null,
        communeId: Long? = null,
        etablissementSanteId: Long? = null
    ): Result<Token>


}
