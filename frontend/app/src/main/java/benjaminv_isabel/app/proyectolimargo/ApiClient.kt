package benjaminv_isabel.app.proyectolimargo

import benjaminv_isabel.app.proyectolimargo.peticionhttp.PeticionHttp
import benjaminv_isabel.app.proyectolimargo.peticionhttp.RespuestaHttp
import benjaminv_isabel.app.proyectolimargo.serializador.Auth
import benjaminv_isabel.app.proyectolimargo.serializador.Credenciales
import kotlinx.serialization.json.Json

object ApiClient {
  const val URL_BASE = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net"

  private val json = Json { ignoreUnknownKeys = true }
  private var token: String? = null
  private val peticionLogin = PeticionHttp("$URL_BASE/api/auth/login", timeOutSegundos = 20)

  /** Motivo por el que no se pudo iniciar sesion (null si todo va bien). */
  var errorLogin: String? = null
    private set

  /** Se llama cuando la API responde 401: la proxima peticion vuelve a iniciar sesion. */
  fun olvidarToken() {
    token = null
  }

  private suspend fun iniciarSesion() {
    errorLogin = null
    try {
      val credenciales = json.decodeFromString<Credenciales>(BuildConfig.SECRETS)

      when (val respuesta = peticionLogin.post(credenciales)) {
        is RespuestaHttp.Success -> {
          token = json.decodeFromString<Auth>(respuesta.respuestaBody).token
          if (token == null) errorLogin = "El login no devolvió un token."
        }
        else -> {
          val detalle = respuesta.respuestaBody.ifBlank { respuesta.estatusPeticion.mensaje ?: "sin detalle" }
          errorLogin = "El login falló: $detalle"
        }
      }
    } catch (err: Exception) {
      errorLogin = "La app no tiene credenciales. Revise secretos.json, haga Clean + Rebuild y vuelva a ejecutar. (${err.message})"
    }
  }

  suspend fun peticion(ruta: String): PeticionHttp {
    if (token == null) iniciarSesion()

    val headers = token?.let { listOf("Authorization" to "Bearer $it") }
    return PeticionHttp("$URL_BASE/$ruta", timeOutSegundos = 20, headers = headers)
  }
}