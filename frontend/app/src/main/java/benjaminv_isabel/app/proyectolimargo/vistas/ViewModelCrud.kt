package benjaminv_isabel.app.proyectolimargo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import benjaminv_isabel.app.proyectolimargo.peticionhttp.RespuestaHttp
import benjaminv_isabel.app.proyectolimargo.serializador.Clientes
import benjaminv_isabel.app.proyectolimargo.serializador.Conductores
import benjaminv_isabel.app.proyectolimargo.serializador.Mantenciones
import benjaminv_isabel.app.proyectolimargo.serializador.Pagos
import benjaminv_isabel.app.proyectolimargo.serializador.Usuarios
import benjaminv_isabel.app.proyectolimargo.serializador.Vehiculos
import benjaminv_isabel.app.proyectolimargo.serializador.Viajes
import kotlinx.coroutines.launch
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * ruta: parte de la url despues de la base ("clientes", "vehiculos"...).
 * borrarPorQuery: forma de borrar que se prueba primero. false = "/5", true = "?id=5".
 * Si la API no acepta esa forma (405 o 404), se prueba automaticamente la otra.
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

    fun limpiarMensaje() {
        mensaje = null
    }

    /** La API puede devolver una lista simple "[...]" o un objeto {"data": [...]}. */
    private fun listaDe(cuerpo: String): List<T> {
        val lista = when (val elemento = json.parseToJsonElement(cuerpo)) {
            is JsonArray -> elemento
            is JsonObject -> elemento["data"] as? JsonArray
                ?: error("La respuesta no trae la lista en el campo \"data\".")
            else -> error("La API devolvió un formato de lista que la app no reconoce.")
        }
        return json.decodeFromJsonElement(ListSerializer(serializador), lista)
    }

    /** Saca un mensaje legible de los errores de la API (detail, errors o title). */
    private fun detalleDe(cuerpo: String): String? = try {
        val datos = json.parseToJsonElement(cuerpo).jsonObject
        val detalle = datos["detail"]?.jsonPrimitive?.contentOrNull
        val errores = datos["errors"]?.jsonObject

        when {
            detalle != null -> detalle
            errores != null -> errores.entries.joinToString("\n") { (campo, mensajes) ->
                val texto = (mensajes as? JsonArray)?.joinToString(" ") { it.jsonPrimitive.content } ?: mensajes.toString()
                "$campo: $texto"
            }
            else -> datos["title"]?.jsonPrimitive?.contentOrNull
        }
    } catch (err: Exception) {
        null //no era JSON (por ejemplo, un texto simple): se muestra tal cual.
    }

    private fun textoError(respuesta: RespuestaHttp): String {
        return when (respuesta.estatusPeticion.valor) {
            401 -> {
                Sesion.cerrar()
                "Su sesión expiró. Inicie sesión nuevamente."
            }
            403 -> "Su rol no tiene permiso para realizar esta acción."
            else -> detalleDe(respuesta.respuestaBody)
                ?: respuesta.respuestaBody.ifBlank {
                    respuesta.estatusPeticion.mensaje ?: "La API rechazó la operación."
                }
        }
    }

    //la API no tiene esa ruta o no acepta ese metodo.
    private fun rutaNoAceptada(respuesta: RespuestaHttp): Boolean {
        val codigo = respuesta.estatusPeticion.valor
        val cuerpo = respuesta.respuestaBody
        return codigo == 404 || codigo == 405 ||
                cuerpo.contains("Method Not Allowed", ignoreCase = true) ||
                cuerpo.contains("\"status\":405") ||
                cuerpo.contains("\"status\":404")
    }

    private suspend fun borrar(id: Int, porQuery: Boolean): RespuestaHttp =
        if (porQuery) {
            ApiClient.peticion("$ruta?id=$id").delete()
        } else {
            ApiClient.peticion(ruta).delete(id.toLong())
        }

    //las pantallas llaman a cargar() cada vez que se abren (LaunchedEffect).
    fun cargar() {
        viewModelScope.launch {
            cargando = true
            try {
                val respuesta = ApiClient.peticion(ruta).get()

                if (respuesta is RespuestaHttp.Success) {
                    items = listaDe(respuesta.respuestaBody)
                } else {
                    mensaje = textoError(respuesta)
                }
            } catch (err: Exception) {
                mensaje = "No se pudo leer la respuesta de /$ruta: ${err.message}"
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
                //primero la forma normal; si la API no la acepta, se prueba la otra.
                val primera = borrar(id, borrarPorQuery)
                var respuesta = primera

                if (primera !is RespuestaHttp.Success && rutaNoAceptada(primera)) {
                    val segunda = borrar(id, !borrarPorQuery)
                    respuesta = if (segunda is RespuestaHttp.Success || !rutaNoAceptada(segunda)) segunda else primera
                }

                mensaje = when {
                    respuesta is RespuestaHttp.Success -> "Eliminado correctamente."
                    // AHORA MOSTRAMOS EL ERROR REAL EN LUGAR DE ASUMIR DEPENDENCIAS
                    else -> textoError(respuesta)
                }
            } catch (err: Exception) {
                mensaje = "Error de red o de código: ${err.message}"
            } finally {
                cargando = false
            }
            cargar()
        }
    }
}

class ViewModelClientes : ViewModelCrud<Clientes>("clientes", Clientes.serializer(), { it.id })
class ViewModelConductores : ViewModelCrud<Conductores>("conductores", Conductores.serializer(), { it.id })
class ViewModelVehiculos : ViewModelCrud<Vehiculos>("vehiculos", Vehiculos.serializer(), { it.id })
class ViewModelMantenciones : ViewModelCrud<Mantenciones>("mantenciones", Mantenciones.serializer(), { it.id })
class ViewModelViajes : ViewModelCrud<Viajes>("viajes", Viajes.serializer(), { it.id })
class ViewModelPagos : ViewModelCrud<Pagos>("pagos", Pagos.serializer(), { it.id })
class ViewModelUsuarios : ViewModelCrud<Usuarios>("usuarios", Usuarios.serializer(), { it.id })