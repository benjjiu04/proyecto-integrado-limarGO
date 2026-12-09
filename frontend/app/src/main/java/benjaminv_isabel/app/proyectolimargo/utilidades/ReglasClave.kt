package benjaminv_isabel.app.proyectolimargo.utilidades

object ReglasClave {
    const val MIN_LARGO = 15
    const val MIN_ESPECIALES = 1
    const val MIN_NUMEROS = 1
    const val MIN_MAYUSCULAS = 1

    const val DESCRIPCION =
        "Mínimo $MIN_LARGO caracteres, con al menos $MIN_MAYUSCULAS mayúscula, " +
                "$MIN_NUMEROS número y $MIN_ESPECIALES carácter especial (ej: ! @ # $ %)."

    /** Devuelve null si la contraseña cumple, o el mensaje de error. */
    fun validar(clave: String): String? {
        if (clave.length < MIN_LARGO)
            return "Debe tener al menos $MIN_LARGO caracteres."
        if (clave.count { it.isUpperCase() } < MIN_MAYUSCULAS)
            return "Debe tener al menos $MIN_MAYUSCULAS letra mayúscula."
        if (clave.count { it.isDigit() } < MIN_NUMEROS)
            return "Debe tener al menos $MIN_NUMEROS número."
        if (clave.count { !it.isLetterOrDigit() && !it.isWhitespace() } < MIN_ESPECIALES)
            return "Debe tener al menos $MIN_ESPECIALES carácter especial (ej: ! @ # $ %)."
        return null
    }
}