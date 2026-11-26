package benjaminv_isabel.app.proyectolimargo.vistas

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import benjaminv_isabel.app.proyectolimargo.ApiClient
import benjaminv_isabel.app.proyectolimargo.Sesion
import benjaminv_isabel.app.proyectolimargo.peticionhttp.RespuestaHttp
import benjaminv_isabel.app.proyectolimargo.serializador.Clientes
import benjaminv_isabel.app.proyectolimargo.serializador.Conductores
import benjaminv_isabel.app.proyectolimargo.serializador.Mantenciones
import benjaminv_isabel.app.proyectolimargo.serializador.Pagos
import benjaminv_isabel.app.proyectolimargo.serializador.Vehiculos
import benjaminv_isabel.app.proyectolimargo.serializador.Viajes
import benjaminv_isabel.app.proyectolimargo.serializador.Usuarios
import kotlinx.coroutines.launch
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * ruta: parte de la url despues de la base ("clientes", "vehiculos"...).
 * borrarPorQuery: Clientes y Conductores borran con "?id=5"; el resto con "/5".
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

    private fun textoError(respuesta: RespuestaHttp): String {
        return when (respuesta.estatusPeticion.valor) {
            401 -> {
                Sesion.cerrar()
                "Su sesión expiró. Inicie sesión nuevamente."
            }
            403 -> "Su rol no tiene permiso para realizar esta acción."
            else -> respuesta.respuestaBody.ifBlank {
                respuesta.estatusPeticion.mensaje ?: "La API rechazó la operación (código ${respuesta.estatusPeticion.valor}; puede que el registro esté en uso)."
            }
        }
    }

    //las pantallas llaman a cargar() cada vez que se abren (LaunchedEffect).
    fun cargar() {
        viewModelScope.launch {
            cargando = true
            try {
                val respuesta = ApiClient.peticion(ruta).get()

                if (respuesta is RespuestaHttp.Success) {
                  val raiz = json.parseToJsonElement(respuesta.respuestaBody)
                      // si la API envuelve la lista en {"data": [...]}, se usa esa parte
                  val lista = if (raiz is JsonObject) raiz["data"] ?: raiz else raiz
                  items = json.decodeFromJsonElement(ListSerializer(serializador), lista)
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
class ViewModelViajes : ViewModelCrud<Viajes>("viajes", Viajes.serializer(), { it.id })
class ViewModelPagos : ViewModelCrud<Pagos>("pagos", Pagos.serializer(), { it.id })

class ViewModelUsuarios : ViewModelCrud<Usuarios>("usuarios", Usuarios.serializer(), { it.id })