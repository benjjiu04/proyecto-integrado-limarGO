package benjaminv_isabel.app.proyectolimargo

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import benjaminv_isabel.app.proyectolimargo.peticionhttp.*
import benjaminv_isabel.app.proyectolimargo.serializador.Auth
import benjaminv_isabel.app.proyectolimargo.serializador.Credenciales
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

suspend fun getToken(clientePeticion: PeticionHttp): Auth {

  val credenciales = Json.decodeFromString<Credenciales>(BuildConfig.SECRETS)

  return withContext(Dispatchers.IO) {

    try {
      val respuesta = clientePeticion.post(credenciales)
      val token = Json.decodeFromString<Auth>(respuesta.respuestaBody)

      when (respuesta) {

        is RespuestaHttp.Success -> {
          Log.println(Log.DEBUG, "info_api", respuesta.respuestaBody)
          token
        }

        is RespuestaHttp.Failure -> {
          Log.println(Log.DEBUG, "info_api", respuesta.respuestaBody)
          Auth(null, null)
        }

        is RespuestaHttp.NoResponse -> {
          Log.println(Log.DEBUG, "info_api", respuesta.respuestaBody)
          Auth(null, null)
        }
      }
    } catch (err: Exception) {
      Log.println(Log.DEBUG, "info_api", err.message ?: "???")
      Auth(null, null)

    }

  }
}