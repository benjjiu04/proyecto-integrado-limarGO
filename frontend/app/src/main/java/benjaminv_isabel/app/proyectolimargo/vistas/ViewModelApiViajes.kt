package benjaminv_isabel.app.proyectolimargo

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import benjaminv_isabel.app.proyectolimargo.peticionhttp.RespuestaHttp
import benjaminv_isabel.app.proyectolimargo.serializador.Viajes
import kotlinx.coroutines.launch

class ViewModelApiViajes : ViewModel() {
    var apiCargando by mutableStateOf(false)
        private set

    /** Mensaje para mostrar en la UI (éxito o error). */
    var resultadoApi by mutableStateOf<String?>(null)
        private set

    fun enviarDataViajes(dataViajes: Viajes) {
        if (apiCargando) return

        viewModelScope.launch {
            apiCargando = true
            resultadoApi = null

            try {
                val respuesta = ApiClient.peticion("viajes").post(dataViajes)
                Log.d("info_api", respuesta.respuestaBody)

                resultadoApi = when (respuesta) {
                    is RespuestaHttp.Success -> "Viaje guardado correctamente."
                    else -> {
                        var texto = respuesta.respuestaBody.ifBlank {
                            respuesta.estatusPeticion.mensaje ?: "La API rechazó el viaje."
                        }
                        if (respuesta.estatusPeticion.valor == 401) {
                            ApiClient.olvidarToken()
                            ApiClient.errorLogin?.let { texto += "\n$it" }
                        }
                        texto
                    }
                }
            } catch (err: Exception) {
                resultadoApi = err.message
            } finally {
                apiCargando = false
            }
        }
    }
}