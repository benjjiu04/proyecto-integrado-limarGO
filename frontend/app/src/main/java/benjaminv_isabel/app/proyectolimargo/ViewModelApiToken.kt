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

class ViewModelApiToken : ViewModel() {
  var apiCargando by mutableStateOf(false)
    private set

  var resultadoApi by mutableStateOf<String?>(null)
    private set

  val clientePeticion = PeticionHttp("https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/api/auth/login", timeOutSegundos = 20)

  val credenciales = System.getenv("CREDENCIALES")

  fun getToken(){
    if (apiCargando) { return }

    viewModelScope.launch {
      apiCargando = true

      try {
        val respuesta = clientePeticion.post(credenciales)

        when (respuesta){
          is RespuestaHttp.Success -> Log.println(Log.INFO, "info_api", respuesta.respuestaBody)
          is RespuestaHttp.Failure -> Log.println(Log.INFO, "info_api", respuesta.respuestaBody)
            is RespuestaHttp.NoResponse -> Log.println(Log.INFO, "info_api", respuesta.respuestaBody)
        }
        Log.println(Log.INFO, "info_api", "resultado de la api: $resultadoApi")
      }

      catch (err: Exception){
        resultadoApi = err.message
      }

      finally {
        apiCargando = false
      }

    }

  }
}