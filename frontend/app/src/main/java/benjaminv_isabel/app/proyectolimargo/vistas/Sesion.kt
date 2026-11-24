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
    val esAdmin: Boolean get() = rol?.startsWith("admin", ignoreCase = true) == true
    val rolVisible: String get() = if (esAdmin) "Administrador" else "Asistente (solo lectura)"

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

/** Devuelve el RUT como "12345678-9" si es valido (digito verificador correcto), o null si no. */
fun normalizarRut(entrada: String): String? {
    val limpio = entrada.uppercase().filter { it.isDigit() || it == 'K' }
    if (limpio.length < 2) return null

    val cuerpo = limpio.dropLast(1)
    val digito = limpio.last()
    if (!cuerpo.all { it.isDigit() }) return null

    var suma = 0
    var multiplicador = 2
    for (numero in cuerpo.reversed()) {
        suma += numero.digitToInt() * multiplicador
        multiplicador = if (multiplicador == 7) 2 else multiplicador + 1
    }

    val resto = 11 - (suma % 11)
    val esperado = when (resto) {
        11 -> '0'
        10 -> 'K'
        else -> resto.digitToChar()
    }

    return if (digito == esperado) "$cuerpo-$digito" else null
}