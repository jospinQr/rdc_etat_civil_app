package org.megamind.rdc_etat_civil_app.data.service

import io.ktor.client.call.body

import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.megamind.rdc_etat_civil_app.utilis.Result

suspend inline fun <reified T> safeApiCall(
    crossinline block: suspend () -> HttpResponse
): Result<T> {
    return try {
        val response = block()

        if (response.status.isSuccess()) {
            Result.Success(response.body<T>())
        } else {
            val errorBody = response.bodyAsText()
            Result.Error(
                ApiException(
                    code = response.status.value,
                    message = extractMessageFromErrorBody(errorBody) ?: response.status.description,
                    errorBody = errorBody
                )
            )
        }
    } catch (e: IOException) {
        Result.Error(NetworkException("Vérifiez votre connexion Internet", e))
    } catch (e: ApiException) {
        Result.Error(e)
    } catch (e: Exception) {
        Result.Error(UnknownApiException(e))
    }
}

// L'API renvoie {"status", "error", "message"} : "message" porte le texte utile
// ("La commune … est hors de votre périmètre"), "error" seulement le libellé HTTP ("Forbidden").
fun extractMessageFromErrorBody(body: String): String? {
    return try {
        val json = Json.parseToJsonElement(body).jsonObject
        json["message"]?.jsonPrimitive?.content?.takeIf { it.isNotBlank() && it != "null" }
            ?: json["error"]?.jsonPrimitive?.content
    } catch (_: Exception) {
        null
    }
}


class NetworkException(
    override val message: String,
    override val cause: Throwable? = null
) : Exception(message, cause)


class ApiException(
    val code: Int,
    override val message: String,
    val errorBody: String? = null
) : Exception("Erreur API $message $errorBody $code")

class UnknownApiException(
    override val cause: Throwable? = null
) : Exception("Erreur inconnue lors de l'appel API $cause", cause)


sealed class AppError {
    data class NetworkError(val message: String) : AppError()
    data class ApiError(val message: String) : AppError()
    data class UnknownError(val message: String) : AppError()
}