package benjaminv_isabel.app.proyectolimargo.serializador
import android.icu.math.BigDecimal
import kotlinx.serialization.Serializable
import kotlinx.datetime.LocalDate

//data class para serializar la tabla de viajes para hacer POST y GET a la api.
@Serializable
data class Viajes(

  //TODO: terminar la serializacion con las columnas
  val kmIda: BigDecimal,
  val kmVuelta: BigDecimal,
  val fechaViaje: LocalDate,

)
