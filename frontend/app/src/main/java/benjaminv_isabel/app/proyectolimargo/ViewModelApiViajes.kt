package benjaminv_isabel.app.proyectolimargo

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import benjaminv_isabel.app.proyectolimargo.peticionhttp.*
import benjaminv_isabel.app.proyectolimargo.serializador.Viajes
import kotlinx.coroutines.launch
import okhttp3.Headers

class ViewModelApiViajes : ViewModel() {
  var apiCargando by mutableStateOf(false)
    private set

  var resultadoApi by mutableStateOf<String?>(null)
    private set


  val peticionToken = PeticionHttp(
    "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/api/auth/login",
    timeOutSegundos = 20
  )

  fun enviarDataViajes(dataViajes: Viajes): RespuestaHttp {
    if (apiCargando) {
      return RespuestaHttp.NoResponse(EstatusHttp.Generic, "la api está cargando", Headers.EMPTY)
    }

    viewModelScope.launch {
      apiCargando = true

      try {

        val token = getToken(peticionToken)

        if (token.token == null && token.duracion == null) {
          RespuestaHttp.Failure(
            EstatusHttp.Generic,
            "sus credenciales son invalidas.",
            Headers.EMPTY
          )
        }

        val headers = listOf(
          "Authorization" to "Bearer $token"
        )
        val clientePeticion = PeticionHttp(
          "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/viajes",
          timeOutSegundos = 20,
          headers
        )

        val respuesta = clientePeticion.post(dataViajes)

        when (respuesta) {
          is RespuestaHttp.Success -> {
            Log.println(Log.DEBUG, "info_api", respuesta.respuestaBody)
          }

          is RespuestaHttp.Failure -> Log.println(Log.INFO, "info_api", respuesta.respuestaBody)
          is RespuestaHttp.NoResponse -> Log.println(Log.INFO, "info_api", respuesta.respuestaBody)
        }
        Log.println(Log.DEBUG, "info_api", "resultado de la api: $resultadoApi")

      } catch (err: Exception) {
        resultadoApi = err.message

      } finally {
        apiCargando = false
      }

    }

    return RespuestaHttp.Success(EstatusHttp.Generic, "la peticion fue exitosa", Headers.EMPTY)
  }
}