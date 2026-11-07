package benjaminv_isabel.app.proyectolimargo.serializador
import android.icu.math.BigDecimal
import kotlinx.serialization.Serializable
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

//data class para serializar la tabla de viajes para hacer POST y GET a la api.
@Serializable
data class Viajes(

  //TODO: terminar la serializacion con las columnas

  val costo: BigDecimal, //BigDecimal para mayor precision al hacer calculos.
  val kmIda: BigDecimal,
  val kmVuelta: BigDecimal,
  val fecha: LocalDate,
  val hora: LocalTime,
  val estado: String?,
  val clientesId: Int?,
  val conductoresId: Int?,
  val id: Int?

)
