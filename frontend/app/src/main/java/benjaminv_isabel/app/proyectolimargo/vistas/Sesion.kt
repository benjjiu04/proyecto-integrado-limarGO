package benjaminv_isabel.app.proyectolimargo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Datos de la sesion actual. Vive solo en memoria: al cerrar la app hay que volver a ingresar. */
object Sesion {
    var token by mutableStateOf<String?>(null)
        private set
    var rol by mutableStateOf<String?>(null)
        private set
    var nombre by mutableStateOf("")
        private set

    val activa: Boolean get() = token != null

    private val rolNormal: String get() = rol?.trim()?.lowercase() ?: ""

    // Roles: lectura (solo ve), escritura (ve y agrega), admin (todo).
    // Si el rol no se reconoce, se trata como "lectura" (lo mas seguro).
    val esAdmin: Boolean get() = rolNormal.startsWith("admin")
    val puedeEscribir: Boolean get() = esAdmin || rolNormal == "escritura"
    val puedeEliminar: Boolean get() = esAdmin

    // Quien puede entrar a la pantalla Usuarios. Para cambiarlo, edite solo esta linea.
    val puedeVerUsuarios: Boolean get() = esAdmin

    val rolVisible: String
        get() = when {
            esAdmin -> "Administrador"
            rolNormal == "escritura" -> "Escritura (puede agregar)"
            else -> "Lectura (solo ver)"
        }

    fun iniciar(nuevoToken: String, nuevoRol: String, nuevoNombre: String) {
        token = nuevoToken
        rol = nuevoRol
        nombre = nuevoNombre
    }

    fun cerrar() {
        token = null
        rol = null
        nombre = ""
    }
}