package benjaminv_isabel.app.proyectolimargo

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Datos de la sesion actual.
 * Viven en memoria y ademas se guardan cifrados (AlmacenSeguro), para que al abrir la app
 * no haya que ingresar otra vez mientras el refresh token siga vigente.
 */
object Sesion {
    //token: es estado de Compose, asi la interfaz cambia sola al login cuando pasa a null.
    var token by mutableStateOf<String?>(null)
        private set

    //el refresh token no se muestra en pantalla, no necesita ser estado.
    @Volatile
    var refreshToken: String? = null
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

    private const val K_TOKEN = "token"
    private const val K_REFRESH = "refresh"
    private const val K_ROL = "rol"
    private const val K_NOMBRE = "nombre"

    /** Se llama al abrir la app: si quedo una sesion guardada, se vuelve a dejar activa. */
    fun restaurar(contexto: Context) {
        AlmacenSeguro.iniciar(contexto)

        val t = AlmacenSeguro.leer(K_TOKEN)
        val r = AlmacenSeguro.leer(K_REFRESH)
        val rolGuardado = AlmacenSeguro.leer(K_ROL)

        if (t != null && r != null && rolGuardado != null) {
            token = t
            refreshToken = r
            rol = rolGuardado
            nombre = AlmacenSeguro.leer(K_NOMBRE) ?: ""
        }
    }

    /** Despues de un login correcto. */
    fun iniciar(nuevoToken: String, nuevoRefresh: String, nuevoRol: String, nuevoNombre: String) {
        token = nuevoToken
        refreshToken = nuevoRefresh
        rol = nuevoRol
        nombre = nuevoNombre

        AlmacenSeguro.guardar(K_TOKEN, nuevoToken)
        AlmacenSeguro.guardar(K_REFRESH, nuevoRefresh)
        AlmacenSeguro.guardar(K_ROL, nuevoRol)
        AlmacenSeguro.guardar(K_NOMBRE, nuevoNombre)
    }

    /** Despues de cada refresh: se reemplazan los dos tokens (el refresh anterior ya no sirve). */
    fun actualizarTokens(nuevoToken: String, nuevoRefresh: String) {
        token = nuevoToken
        refreshToken = nuevoRefresh

        AlmacenSeguro.guardar(K_TOKEN, nuevoToken)
        AlmacenSeguro.guardar(K_REFRESH, nuevoRefresh)
    }

    /** Borra la sesion de memoria y del almacenamiento. La pantalla vuelve sola al login. */
    fun cerrar() {
        //LOG TEMPORAL: muestra quien cerro la sesion. Se puede borrar cuando todo funcione.
        android.util.Log.w("LIMARGO", "Sesion.cerrar() llamado desde:", Exception())

        token = null
        refreshToken = null
        rol = null
        nombre = ""
        AlmacenSeguro.borrarTodo()
    }
}