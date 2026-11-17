package benjaminv_isabel.app.proyectolimargo

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import benjaminv_isabel.app.proyectolimargo.getToken
import benjaminv_isabel.app.proyectolimargo.peticionhttp.PeticionHttp
import benjaminv_isabel.app.proyectolimargo.peticionhttp.RespuestaHttp
import benjaminv_isabel.app.proyectolimargo.serializador.Viajes

import kotlinx.coroutines.launch

class ViewModelApiViajes : ViewModel() {
    var apiCargando by mutableStateOf(false)
        private set

    /** Mensaje para mostrar en la UI (éxito o error). */
    var resultadoApi by mutableStateOf<String?>(null)
        private set

    private val urlBase = "https://mi-api-d3dnfyguahbjh2er.chilecentral-01.azurewebsites.net"
    private val peticionToken = PeticionHttp("$urlBase/api/auth/login", timeOutSegundos = 20)

    fun enviarDataViajes(dataViajes: Viajes) {
        if (apiCargando) return

        viewModelScope.launch {
            apiCargando = true
            resultadoApi = null

            try {
                val token = getToken(peticionToken)?.token
                if (token == null) {
                    resultadoApi = "Sus credenciales son inválidas o la API no respondió."
                    return@launch
                }

                val peticionViajes = PeticionHttp(
                    "$urlBase/viajes",
                    timeOutSegundos = 20,
                    headers = listOf("Authorization" to "Bearer $token")
                )

                val respuesta = peticionViajes.post(dataViajes)
                Log.d("info_api", respuesta.respuestaBody)

                resultadoApi = when (respuesta) {
                    is RespuestaHttp.Success -> "Viaje guardado correctamente."
                    is RespuestaHttp.Failure -> respuesta.respuestaBody.ifBlank { "Error ${respuesta.estatusPeticion.valor}" }
                    is RespuestaHttp.NoResponse -> respuesta.respuestaBody
                }
            } catch (err: Exception) {
                resultadoApi = err.message
            } finally {
                apiCargando = false
            }
        }
    }
}