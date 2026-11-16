package benjaminv_isabel.app.proyectolimargo.serializador

import kotlinx.serialization.Serializable

@Serializable
data class Auth(
    val token: String?,
    val duracion: String?
)