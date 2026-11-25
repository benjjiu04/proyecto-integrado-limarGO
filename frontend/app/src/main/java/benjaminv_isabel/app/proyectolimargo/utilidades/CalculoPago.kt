package benjaminv_isabel.app.proyectolimargo.utilidades

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

object CalculoPago {
    val TARIFA_POR_KM: BigDecimal = BigDecimal(900)

    /** (km de ida + km de vuelta) * $900, redondeado a peso entero. */
    fun calcular(kmIda: BigDecimal, kmVuelta: BigDecimal): BigDecimal =
        (kmIda + kmVuelta).multiply(TARIFA_POR_KM).setScale(0, RoundingMode.HALF_UP)

    fun formatear(monto: BigDecimal): String =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")).format(monto)
}