package benjaminv_isabel.app.proyectolimargo

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import benjaminv_isabel.app.proyectolimargo.peticionhttp.RespuestaHttp
import benjaminv_isabel.app.proyectolimargo.serializador.Clientes
import benjaminv_isabel.app.proyectolimargo.serializador.Conductores
import benjaminv_isabel.app.proyectolimargo.serializador.Mantenciones
import benjaminv_isabel.app.proyectolimargo.serializador.Vehiculos
import benjaminv_isabel.app.proyectolimargo.vistas.ApiClient
import kotlinx.coroutines.launch
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/**
 * ruta: parte de la url despues de la base ("clientes", "vehiculos"...).
 * borrarPorQuery: Clientes y Conductores borran con "?id=5"; Vehiculos y Mantenciones con "/5".
 */
abstract class ViewModelCrud<T : Any>(
    private val ruta: String,
    private val serializador: KSerializer<T>,
    val idDe: (T) -> Int?,
    private val borrarPorQuery: Boolean = false
) : ViewModel() {

    private val json = Json { ignoreUnknownKeys = true }

    var items by mutableStateOf<List<T>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set

    init {
        cargar()
    }

    private fun textoError(respuesta: RespuestaHttp): String =
        respuesta.respuestaBody.ifBlank {
            return respuesta.estatusPeticion.mensaje ?: "La API rechazó la operación (puede que el registro esté en uso)."
        }

    fun cargar() {
        viewModelScope.launch {
            cargando = true
            try {
              Log.e("info_api", "1. Antes de llamar a peticion")
              val respuesta = ApiClient.peticion(ruta).get()

              if (respuesta is RespuestaHttp.Success) {
                    items = json.decodeFromString(ListSerializer(serializador), respuesta.respuestaBody)

              } else {
                    mensaje = textoError(respuesta)
                }

            } catch (err: Exception) {
                mensaje = err.message

            } finally {
                cargando = false
            }
        }
    }

    fun crear(nuevo: T, alExito: () -> Unit) {
        viewModelScope.launch {
            cargando = true
            mensaje = null
            try {
                val cuerpo = json.encodeToJsonElement(serializador, nuevo)
                val respuesta = ApiClient.peticion(ruta).post(cuerpo)

                if (respuesta is RespuestaHttp.Success) {
                  mensaje = "Guardado correctamente."
                  alExito()

                } else {
                    mensaje = textoError(respuesta)
                }
            } catch (err: Exception) {
                mensaje = err.message
            } finally {
                cargando = false
            }
            cargar()
        }
    }

    fun eliminar(item: T) {
        val id = idDe(item) ?: return

        viewModelScope.launch {
            cargando = true
            mensaje = null
            try {
                val respuesta = if (borrarPorQuery) {
                    ApiClient.peticion("$ruta?id=$id").delete()
                } else {
                    ApiClient.peticion(ruta).delete(id.toLong())
                }
                mensaje = if (respuesta is RespuestaHttp.Success) "Eliminado correctamente." else textoError(respuesta)
            } catch (err: Exception) {
                mensaje = err.message
            } finally {
                cargando = false
            }
            cargar()
        }
    }
}

class ViewModelClientes : ViewModelCrud<Clientes>("clientes", Clientes.serializer(), { it.id }, true)
class ViewModelConductores : ViewModelCrud<Conductores>("conductores", Conductores.serializer(), { it.id }, true)
class ViewModelVehiculos : ViewModelCrud<Vehiculos>("vehiculos", Vehiculos.serializer(), { it.id })
class ViewModelMantenciones : ViewModelCrud<Mantenciones>("mantenciones", Mantenciones.serializer(), { it.id })