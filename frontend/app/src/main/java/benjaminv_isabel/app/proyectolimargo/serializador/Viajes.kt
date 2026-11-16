package benjaminv_isabel.app.proyectolimargo.serializador

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonUnquotedLiteral
import kotlinx.serialization.json.jsonPrimitive
import java.math.BigDecimal

/** BigDecimal <-> número JSON (C# lo lee como decimal; un string "12.5" no lo acepta). */
@OptIn(ExperimentalSerializationApi::class)
object BigDecimalSerializer : KSerializer<BigDecimal> {
  override val descriptor = PrimitiveSerialDescriptor("BigDecimal", PrimitiveKind.DOUBLE)

  override fun serialize(encoder: Encoder, value: BigDecimal) {
    val json = encoder as? JsonEncoder ?: error("BigDecimalSerializer solo funciona con JSON")
    json.encodeJsonElement(JsonUnquotedLiteral(value.toPlainString()))
  }

  override fun deserialize(decoder: Decoder): BigDecimal {
    val json = decoder as? JsonDecoder ?: error("BigDecimalSerializer solo funciona con JSON")
    return json.decodeJsonElement().jsonPrimitive.content.toBigDecimal()
  }
}

/** kotlinx-datetime omite los segundos cuando son 0 ("12:00"); TimeOnly de C# espera "12:00:00". */
object HoraSerializer : KSerializer<LocalTime> {
  override val descriptor = PrimitiveSerialDescriptor("Hora", PrimitiveKind.STRING)

  override fun serialize(encoder: Encoder, value: LocalTime) =
    encoder.encodeString("%02d:%02d:%02d".format(value.hour, value.minute, value.second))

  override fun deserialize(decoder: Decoder): LocalTime = LocalTime.parse(decoder.decodeString())
}

/**
 * Los nombres deben ser idénticos a los del JSON de la API (C# usa camelCase):
 * costo, destino, estado, fecha, hora, kmIda, kmVuelta, clientesId, conductoresId, vehiculosId, id.
 */
@Serializable
data class Viajes(
  @Serializable(with = BigDecimalSerializer::class) val costo: BigDecimal,
  val destino: String,
  @Serializable(with = BigDecimalSerializer::class) val kmIda: BigDecimal,
  @Serializable(with = BigDecimalSerializer::class) val kmVuelta: BigDecimal,
  val fecha: LocalDate,
  @Serializable(with = HoraSerializer::class) val hora: LocalTime,
  val clientesId: Int,
  val conductoresId: Int,
  val vehiculosId: Int,
  val estado: String? = null,
  val id: Int? = null
)