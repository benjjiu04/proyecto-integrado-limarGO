package benjaminv_isabel.app.proyectolimargo

import android.util.Base64
import benjaminv_isabel.app.proyectolimargo.peticionhttp.PeticionHttp
import benjaminv_isabel.app.proyectolimargo.peticionhttp.RespuestaHttp
import benjaminv_isabel.app.proyectolimargo.serializador.CambioClave
import benjaminv_isabel.app.proyectolimargo.serializador.LoginCorreo
import benjaminv_isabel.app.proyectolimargo.serializador.RefreshRequest
import benjaminv_isabel.app.proyectolimargo.serializador.RespuestaLogin
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

object ApiClient {
  const val URL_BASE = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net"

  private val json = Json { ignoreUnknownKeys = true }

  /**
   * Peticion lista para usar. El Bearer lo pone solo el InterceptorSesion (con el token actual)
   * y, si la API responde 401, el AutenticadorSesion renueva el token y reintenta una vez.
   */
  fun peticion(ruta: String): PeticionHttp = PeticionHttp("$URL_BASE/$ruta", timeOutSegundos = 20)

  //por si la API no manda el rol en la respuesta, se lee de adentro del token.
  private fun rolDelToken(token: String): String? = try {
    val carga = token.split(".")[1]
    val bytes = Base64.decode(carga, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
    val datos = json.parseToJsonElement(String(bytes, Charsets.UTF_8)).jsonObject
    val rol = datos["role"]
      ?: datos["rol"]
      ?: datos["http://schemas.microsoft.com/ws/2008/06/identity/claims/role"]
    rol?.jsonPrimitive?.content
  } catch (err: Exception) {
    null
  }

  /** Devuelve null si el ingreso fue bien, o el mensaje de error para mostrar. */
  suspend fun iniciarSesion(correo: String, clave: String): String? {
    try {
      val respuesta = PeticionHttp("$URL_BASE/api/auth/login", timeOutSegundos = 20)
        .post(LoginCorreo(correo, clave))

      if (respuesta !is RespuestaHttp.Success) {
        return if (respuesta.estatusPeticion.valor == 401) {
          "Correo o contraseña incorrectos."
        } else {
          respuesta.respuestaBody.ifBlank { respuesta.estatusPeticion.mensaje ?: "No se pudo iniciar sesión." }
        }
      }

      val datos = json.decodeFromString<RespuestaLogin>(respuesta.respuestaBody)
      val token = datos.token ?: return "El servidor no entregó un token."
      val refresh = datos.refreshToken ?: return "El servidor no entregó el refresh token."
      val rol = datos.rol ?: rolDelToken(token) ?: return "No se pudo determinar el rol del usuario."

      //el nombre solo se muestra en la app; si la API no lo manda, se usa el correo.
      Sesion.iniciar(token, refresh, rol, datos.nombre ?: correo)
      return null
    } catch (err: Exception) {
      return err.message ?: "No se pudo conectar con el servidor."
    }
  }

  /**
   * Cierra la sesion: primero la borra del celular (asi la pantalla vuelve al login al instante)
   * y despues avisa a la API con /api/auth/logout para que anule el refresh token.
   * Si no hay internet, igual queda cerrada en el celular.
   */
  suspend fun cerrarSesion() {
    val refresh = Sesion.refreshToken
    Sesion.cerrar()

    if (refresh == null) return

    try {
      PeticionHttp("$URL_BASE/api/auth/logout", timeOutSegundos = 20)
        .post(RefreshRequest(refresh))
    } catch (err: Exception) {
      //el logout es "lo mejor posible": si falla, el refresh token vence solo.
    }
  }

  /** Devuelve null si se cambio bien, o el mensaje de error. */
  suspend fun cambiarClave(actual: String, nueva: String): String? {
    return try {
      val respuesta = peticion("api/auth/cambiar-contrasena").post(CambioClave(actual, nueva))

      if (respuesta is RespuestaHttp.Success) {
        null
      } else if (respuesta.estatusPeticion.valor == 401) {
        Sesion.cerrar()
        "Su sesión expiró. Inicie sesión nuevamente."
      } else {
        respuesta.respuestaBody.ifBlank { respuesta.estatusPeticion.mensaje ?: "No se pudo cambiar la contraseña." }
      }
    } catch (err: Exception) {
      err.message ?: "No se pudo conectar con el servidor."
    }
  }
}