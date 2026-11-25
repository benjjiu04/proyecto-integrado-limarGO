package benjaminv_isabel.app.proyectolimargo

import android.util.Log
import benjaminv_isabel.app.proyectolimargo.peticionhttp.PeticionHttp
import benjaminv_isabel.app.proyectolimargo.peticionhttp.RespuestaHttp
import benjaminv_isabel.app.proyectolimargo.serializador.Auth
import benjaminv_isabel.app.proyectolimargo.serializador.Credenciales
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

/** Devuelve el token, o null si el login falló. */
suspend fun getToken(clientePeticion: PeticionHttp): Auth? {
    val credenciales = json.decodeFromString<Credenciales>(BuildConfig.SECRETS)

    return when (val respuesta = clientePeticion.post(credenciales)) {
        is RespuestaHttp.Success -> try {

          Log.d("info_api", "raw json: ${respuesta.respuestaBody}\nmensaje de estatus: ${respuesta.estatusPeticion.valor} ${respuesta.estatusPeticion.mensaje}\n")
            json.decodeFromString<Auth>(respuesta.respuestaBody)


        }

        catch (err: Exception) {
            Log.e("info_api", "respuesta de login inesperada: ${err.message}", err)
            return null
        }

        is RespuestaHttp.Failure, is RespuestaHttp.NoResponse -> {

            Log.e("info_api", respuesta.respuestaBody)
            null
        }
    }
}