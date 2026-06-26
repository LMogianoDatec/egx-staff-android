package com.datec.egx.staff.core.networking.failure

import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

sealed class Failure(
    message: String,
    val statusCode: Int? = null
) : Exception(message) {
    data class Unauthorized(val msg: String = "No autorizado") : Failure(msg, 401)
    data class Forbidden(val msg: String = "Acceso denegado") : Failure(msg, 403)
    data class NotFound(val msg: String = "Recurso no encontrado") : Failure(msg, 404)
    data class Server(val msg: String = "Error en el servidor", val code: Int = 500) : Failure(msg, code)
    data class Decoding(val msg: String = "Error al procesar la respuesta") : Failure(msg)
    data class Network(val msg: String = "Sin conexión a internet") : Failure(msg)
    data class Timeout(val msg: String = "Tiempo de espera agotado") : Failure(msg)
    data class Unknown(val msg: String = "Error desconocido") : Failure(msg)

    companion object {
        fun from(error: Throwable): Failure = when (error) {
            is Failure -> error
            is HttpException -> {
                val serverMsg = parseMessage(error.response()?.errorBody()?.string())
                when (error.code()) {
                    401 -> Unauthorized(serverMsg ?: "No autorizado")
                    403 -> Forbidden(serverMsg ?: "Acceso denegado")
                    404 -> NotFound(serverMsg ?: "Recurso no encontrado")
                    else -> Server(serverMsg ?: "Error en el servidor", error.code())
                }
            }
            is SocketTimeoutException -> Timeout()
            is IOException -> Network()
            else -> Unknown(error.message ?: "Error desconocido")
        }

        private fun parseMessage(body: String?): String? {
            if (body.isNullOrBlank()) return null
            return runCatching {
                val json = JSONObject(body)
                when {
                    json.has("message") -> json.getString("message")
                    json.has("error") -> json.getString("error")
                    json.has("detail") -> json.getString("detail")
                    else -> null
                }
            }.getOrNull()
        }
    }
}
