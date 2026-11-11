package org.megamind.rdc_etat_civil_app.domain.use_case

import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.repository.DataStoreRepository

class GetCurrentUserInfoUseCase(
    private val dataStoreRepository: DataStoreRepository
) {

    operator fun invoke(): Flow<UserInfo> {

        return dataStoreRepository.Token.map { token ->
            token?.let(::decodeUserInfoFromToken) ?: UserInfo()
        }
    }

    @OptIn(ExperimentalEncodingApi::class)
    private fun decodeUserInfoFromToken(token: String): UserInfo {
        return runCatching {
            val payload = token.split(".").getOrNull(1) ?: return UserInfo()
            val paddedPayload = payload.padEnd(payload.length + (4 - payload.length % 4) % 4, '=')
            val decodedPayload = Base64.UrlSafe.decode(paddedPayload).decodeToString()
            val jsonObject =
                Json.parseToJsonElement(decodedPayload) as? JsonObject ?: return UserInfo()


            UserInfo(
                userName = jsonObject.stringClaim("name"),
                userRole = jsonObject.roleClaim("role"),
                idProvince = jsonObject.longClaim("provinceId"),
                idEntite = jsonObject.longClaim("entiteId"),
                idCommune = jsonObject.longClaim("communeId"),
                etablissementSanteId = jsonObject.longClaim("etablissementSanteId")
                    ?: jsonObject.longClaim("etablissementId")
            )


        }.getOrElse { UserInfo() }
    }
}

data class UserInfo(
    val userName: String? = null,
    val userRole: Role? = null,
    val idProvince: Long? = null,
    val idEntite: Long? = null,
    val idCommune: Long? = null,
    val etablissementSanteId: Long? = null
)

private fun JsonObject.stringClaim(key: String): String? {
    return this[key]?.jsonPrimitive?.contentOrNull
}

private fun JsonObject.roleClaim(key: String): Role? {
    val roleName = this[key]?.jsonPrimitive?.contentOrNull?.trim() ?: return null
    return runCatching { Role.valueOf(roleName.uppercase()) }.getOrNull()
}

private fun JsonObject.longClaim(key: String): Long? {
    val element = this[key] ?: return null

    return element.toLongOrNullFromPrimitive()
}

private fun JsonElement.toLongOrNullFromPrimitive(): Long? {
    val primitive = this.jsonPrimitive
    return primitive.longOrNull
        ?: primitive.contentOrNull?.toLongOrNull()
        ?: primitive.doubleOrNull?.toLong()
}
