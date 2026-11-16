package benjaminv_isabel.app.proyectolimargo.serializador

import kotlinx.serialization.Serializable

@Serializable
data class Credenciales(
    val correo: String,
    val contraseña: String
)