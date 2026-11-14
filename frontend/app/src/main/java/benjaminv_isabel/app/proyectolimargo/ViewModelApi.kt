package benjaminv_isabel.app.proyectolimargo

import PeticionHttp
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import benjaminv_isabel.app.proyectolimargo.serializador.Viajes
import kotlinx.coroutines.launch

class ViewModelApi : ViewModel() {
  var apiCargando by mutableStateOf(false)
    private set

  var resultadoApi by mutableStateOf<String?>(null)
    private set


  fun enviarDataViajes(dataViajes: Viajes){
    if (apiCargando) { return }

    viewModelScope.launch {
      apiCargando = true

      val url = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net/viajes"

      try {
        val respuesta = PeticionHttp(url, timeOutSegundos = 20).post(dataViajes)

        resultadoApi = respuesta.respuestaBody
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