package benjaminv_isabel.app.proyectolimargo.serializador

import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class Clientes(
    val nombre: String,
    val telefono: String,
    val direccion: String,
    val frecuencia: String,
    val fechaRegistro: String? = null,
    val id: Int? = null
)

//activo no tiene valor por defecto a proposito: si no se manda, C# lo toma como false.
@Serializable
data class Conductores(
    val nombre: String,
    val rut: String,
    val telefono: String,
    val activo: Boolean,
    val tipo: String,
    val id: Int? = null
)

//en C# la propiedad se llama "Año", y su JSON sale como "año".
@Serializable
data class Vehiculos(
    @SerialName("año") val anio: Int,
    val modelo: String,
    val marca: String,
    val patente: String,
    @Serializable(with = BigDecimalSerializer::class) val kmActual: BigDecimal,
    val estado: String,
    val id: Int? = null
)

@Serializable
data class Mantenciones(
    val observaciones: String,
    val piezasCambiadas: String,
    val fecha: LocalDate,
    @Serializable(with = BigDecimalSerializer::class) val kmMantencion: BigDecimal,
    val vehiculosId: Int,
    val id: Int? = null
)
@Serializable
data class Pagos(
    val fechaPago: LocalDate,
    val viajesId: Int,
    val metodo: String,
    @Serializable(with = BigDecimalSerializer::class) val monto: BigDecimal,
    val estado: String? = null,
    val id: Int? = null
)
//la contraseña solo se envia al CREAR un usuario; la API nunca la devuelve.
@Serializable
data class Usuarios(
    val nombre: String,
    val correo: String,
    val contraseña: String? = null,
    val rol: String,
    val activo: Boolean? = null,
    val id: Int? = null
)