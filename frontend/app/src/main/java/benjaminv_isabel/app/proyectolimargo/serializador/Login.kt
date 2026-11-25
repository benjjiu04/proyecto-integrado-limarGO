package benjaminv_isabel.app.proyectolimargo.serializador

import kotlinx.serialization.Serializable

@Serializable
data class LoginCorreo(val correo: String, val contraseña: String)

@Serializable
data class RespuestaLogin(
    val token: String? = null,
    val rol: String? = null,
    val nombre: String? = null
)

@Serializable
data class CambioClave(val contraseñaActual: String, val contraseñaNueva: String)