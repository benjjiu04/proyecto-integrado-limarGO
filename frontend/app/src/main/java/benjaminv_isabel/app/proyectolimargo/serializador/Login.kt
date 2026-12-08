package benjaminv_isabel.app.proyectolimargo.serializador

import kotlinx.serialization.Serializable

@Serializable
data class LoginCorreo(val correo: String, val contraseña: String)

/**
 * Respuesta de /api/auth/login y de /api/auth/refresh.
 * rol y nombre ya no los manda la API: el rol se lee del token y el nombre se toma del correo.
 */
@Serializable
data class RespuestaLogin(
    val token: String? = null,
    val refreshToken: String? = null,
    val expiraEnSegundos: Int? = null,
    val refreshExpira: String? = null,
    val rol: String? = null,
    val nombre: String? = null
)

/** Cuerpo de /api/auth/refresh y de /api/auth/logout. */
@Serializable
data class RefreshRequest(val refreshToken: String)

@Serializable
data class CambioClave(val contraseñaActual: String, val contraseñaNueva: String)