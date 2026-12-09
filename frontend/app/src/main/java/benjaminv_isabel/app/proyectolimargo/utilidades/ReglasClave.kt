package benjaminv_isabel.app.proyectolimargo.utilidades

object ReglasClave {
    const val MIN_LARGO = 15
    const val MIN_ESPECIALES = 1
    const val MIN_NUMEROS = 1
    const val MIN_MAYUSCULAS = 1
    const val MIN_MINUSCULAS = 1

    // anti-claves débiles
    const val MAX_REPETIDOS = 2      // máx. caracteres iguales seguidos (aaa ✗, 111 ✗)
    const val MAX_SECUENCIA = 3      // máx. largo de secuencia (1234 ✗, abcd ✗)
    const val MIN_DISTINTOS = 6      // mínimo de caracteres distintos

    const val DESCRIPCION =
        "Mínimo $MIN_LARGO caracteres, con al menos $MIN_MAYUSCULAS mayúscula, " +
                "$MIN_MINUSCULAS minúscula, $MIN_NUMEROS número y $MIN_ESPECIALES carácter especial " +
                "(ej: ! @ # $ %). Sin repeticiones ni secuencias (aaa, 111, 1234)."

    private val COMUNES = listOf(
        "password", "contraseña", "contrasena", "clave", "admin",
        "qwerty", "limargo", "123456", "abc123"
    )

    /** Devuelve null si la contraseña cumple, o el mensaje de error. */
    fun validar(clave: String, correo: String = "", nombre: String = ""): String? {
        if (clave.length < MIN_LARGO)
            return "Debe tener al menos $MIN_LARGO caracteres."
        if (clave.any { it.isWhitespace() })
            return "No puede contener espacios."
        if (clave.count { it.isUpperCase() } < MIN_MAYUSCULAS)
            return "Debe tener al menos $MIN_MAYUSCULAS letra mayúscula."
        if (clave.count { it.isLowerCase() } < MIN_MINUSCULAS)
            return "Debe tener al menos $MIN_MINUSCULAS letra minúscula."
        if (clave.count { it.isDigit() } < MIN_NUMEROS)
            return "Debe tener al menos $MIN_NUMEROS número."
        if (clave.count { !it.isLetterOrDigit() } < MIN_ESPECIALES)
            return "Debe tener al menos $MIN_ESPECIALES carácter especial (ej: ! @ # $ %)."

        if (tieneRepetidos(clave))
            return "No repita el mismo carácter más de $MAX_REPETIDOS veces seguidas."
        if (clave.toSet().size < MIN_DISTINTOS)
            return "Use al menos $MIN_DISTINTOS caracteres distintos."
        if (tieneSecuencia(clave))
            return "No use secuencias como 1234 o abcd."

        val minus = clave.lowercase()
        if (COMUNES.any { minus.contains(it) })
            return "Es una contraseña demasiado común."

        val usuarioCorreo = correo.substringBefore("@").lowercase()
        if (usuarioCorreo.length >= 4 && minus.contains(usuarioCorreo))
            return "No puede contener su correo."
        val nombreLimpio = nombre.trim().lowercase()
        if (nombreLimpio.length >= 4 && minus.contains(nombreLimpio))
            return "No puede contener su nombre."

        return null
    }

    // "aaa", "1111"
    private fun tieneRepetidos(s: String): Boolean {
        var seguidos = 1
        for (i in 1 until s.length) {
            seguidos = if (s[i] == s[i - 1]) seguidos + 1 else 1
            if (seguidos > MAX_REPETIDOS) return true
        }
        return false
    }

    // "1234", "4321", "abcd", "dcba" (ascendente o descendente)
    private fun tieneSecuencia(s: String): Boolean {
        val t = s.lowercase()
        var asc = 1
        var desc = 1
        for (i in 1 until t.length) {
            val dif = t[i] - t[i - 1]
            asc = if (dif == 1) asc + 1 else 1
            desc = if (dif == -1) desc + 1 else 1
            if (asc > MAX_SECUENCIA || desc > MAX_SECUENCIA) return true
        }
        return false
    }
}