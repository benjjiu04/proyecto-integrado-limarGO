package benjaminv_isabel.app.proyectolimargo.vistas

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import benjaminv_isabel.app.proyectolimargo.ViewModelMantenciones
import benjaminv_isabel.app.proyectolimargo.ViewModelPagos
import benjaminv_isabel.app.proyectolimargo.ViewModelViajes
import benjaminv_isabel.app.proyectolimargo.serializador.Mantenciones
import benjaminv_isabel.app.proyectolimargo.serializador.Pagos
import benjaminv_isabel.app.proyectolimargo.serializador.Viajes
import benjaminv_isabel.app.proyectolimargo.utilidades.CalculoPago
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import java.math.BigDecimal
import java.math.RoundingMode

private val MESES = listOf(
    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
    "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
)

private val ALTO_FILA = 56.dp
private val ANCHO_PERIODO = 128.dp

/** Acumulador de totales (se usa para cada periodo y para el total general). */
private class Totales {
    var cantViajes = 0
    var km: BigDecimal = BigDecimal.ZERO
    var ingresos: BigDecimal = BigDecimal.ZERO
    var cobrado: Long = 0
    var pendiente: Long = 0
    var cantMantenciones = 0
}

/** Una columna de la tabla: su titulo, su ancho y como sacar el valor de unos totales. */
private class Columna(val titulo: String, val ancho: Dp, val valor: (Totales) -> String)

private val COLUMNAS = listOf(
    Columna("Viajes", 70.dp) { it.cantViajes.toString() },
    Columna("Kilómetros", 100.dp) { "${it.km.setScale(1, RoundingMode.HALF_UP)} km" },
    Columna("Ingresos por viajes", 125.dp) { CalculoPago.formatear(it.ingresos) },
    Columna("Pagos cobrados", 120.dp) { CalculoPago.formatear(BigDecimal(it.cobrado)) },
    Columna("Pagos pendientes", 125.dp) { CalculoPago.formatear(BigDecimal(it.pendiente)) },
    Columna("Mantenciones", 115.dp) { it.cantMantenciones.toString() }
)

/** Primer dia del periodo al que pertenece la fecha: el lunes de la semana o el dia 1 del mes. */
private fun inicioDe(fecha: LocalDate, semanal: Boolean): LocalDate =
    if (semanal) fecha.minus(fecha.dayOfWeek.ordinal, DateTimeUnit.DAY)
    else LocalDate(fecha.year, fecha.month.ordinal + 1, 1)

private fun calcular(
    viajes: List<Viajes>,
    pagos: List<Pagos>,
    mantenciones: List<Mantenciones>,
    semanal: Boolean
): Pair<Totales, List<Pair<LocalDate, Totales>>> {
    val total = Totales()
    val porPeriodo = mutableMapOf<LocalDate, Totales>()

    fun delPeriodo(fecha: LocalDate): Totales =
        porPeriodo.getOrPut(inicioDe(fecha, semanal)) { Totales() }

    for (viaje in viajes) {
        val km = viaje.kmIda + viaje.kmVuelta
        for (t in listOf(total, delPeriodo(viaje.fecha))) {
            t.cantViajes++
            t.km = t.km + km
            t.ingresos = t.ingresos + viaje.costo
        }
    }

    for (pago in pagos) {
        val monto = pago.monto.toLong()
        val pagado = pago.estado.equals("Pagado", ignoreCase = true)
        for (t in listOf(total, delPeriodo(pago.fechaPago))) {
            if (pagado) t.cobrado += monto else t.pendiente += monto
        }
    }

    for (mantencion in mantenciones) {
        for (t in listOf(total, delPeriodo(mantencion.fecha))) {
            t.cantMantenciones++
        }
    }

    //lo mas reciente primero; se muestran como maximo 24 periodos.
    val ordenados = porPeriodo.toList().sortedByDescending { it.first }.take(24)
    return total to ordenados
}

/** Texto de la primera columna. Un punto (●) marca el periodo actual. */
private fun tituloPeriodo(inicio: LocalDate, semanal: Boolean, hoy: LocalDate): String {
    val base = if (semanal) {
        "${inicio.enEspanol()} al\n${inicio.plus(6, DateTimeUnit.DAY).enEspanol()}"
    } else {
        "${MESES[inicio.month.ordinal]} ${inicio.year}"
    }
    return if (inicioDe(hoy, semanal) == inicio) "● $base" else base
}

// ---------- tabla ----------

@Composable
private fun Celda(
    texto: String,
    ancho: Dp,
    fondo: Color,
    colorTexto: Color,
    negrita: Boolean = false,
    izquierda: Boolean = false
) {
    Box(
        modifier = Modifier
            .width(ancho)
            .height(ALTO_FILA)
            .background(fondo)
            .padding(horizontal = 10.dp),
        contentAlignment = if (izquierda) Alignment.CenterStart else Alignment.CenterEnd
    ) {
        Text(
            text = texto,
            fontSize = 13.sp,
            fontWeight = if (negrita) FontWeight.Bold else FontWeight.Normal,
            color = colorTexto,
            maxLines = 2,
            textAlign = if (izquierda) TextAlign.Start else TextAlign.End
        )
    }
}

/**
 * La primera fila de datos es el TOTAL GENERAL. La columna "Período" queda fija y el resto
 * se desliza hacia los lados.
 */
@Composable
private fun TablaReporte(filas: List<Pair<String, Totales>>) {
    val primario = MaterialTheme.colorScheme.primary
    val sobrePrimario = MaterialTheme.colorScheme.onPrimary
    val normal = MaterialTheme.colorScheme.surface
    val cebra = primario.copy(alpha = 0.07f)
    val destacado = MaterialTheme.colorScheme.primaryContainer
    val textoNormal = MaterialTheme.colorScheme.onSurface
    val textoDestacado = MaterialTheme.colorScheme.onPrimaryContainer

    fun fondoDe(indice: Int): Color = when {
        indice == 0 -> destacado
        indice % 2 == 0 -> cebra
        else -> normal
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row {
            //columna fija: el periodo.
            Column {
                Celda("Período", ANCHO_PERIODO, primario, sobrePrimario, negrita = true, izquierda = true)
                filas.forEachIndexed { indice, (titulo, _) ->
                    Celda(
                        texto = titulo,
                        ancho = ANCHO_PERIODO,
                        fondo = fondoDe(indice),
                        colorTexto = if (indice == 0) textoDestacado else textoNormal,
                        negrita = indice == 0,
                        izquierda = true
                    )
                }
            }

            //columnas con los numeros: se deslizan hacia los lados.
            Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                Row {
                    COLUMNAS.forEach { columna ->
                        Celda(columna.titulo, columna.ancho, primario, sobrePrimario, negrita = true)
                    }
                }
                filas.forEachIndexed { indice, (_, totales) ->
                    Row {
                        COLUMNAS.forEach { columna ->
                            Celda(
                                texto = columna.valor(totales),
                                ancho = columna.ancho,
                                fondo = fondoDe(indice),
                                colorTexto = if (indice == 0) textoDestacado else textoNormal,
                                negrita = indice == 0
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Explicacion(nombre: String, detalle: String) {
    Column {
        Text(
            text = nombre,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = detalle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ---------- pantalla ----------

@Composable
fun VistaReportes(
    modifier: Modifier = Modifier,
    viajes: ViewModelViajes = viewModel(),
    pagos: ViewModelPagos = viewModel(),
    mantenciones: ViewModelMantenciones = viewModel()
) {
    //al abrir la pantalla se actualizan los datos.
    LaunchedEffect(Unit) {
        viajes.cargar()
        pagos.cargar()
        mantenciones.cargar()
    }

    var semanal by rememberSaveable { mutableStateOf(false) }

    val (total, periodos) = remember(viajes.items, pagos.items, mantenciones.items, semanal) {
        calcular(viajes.items, pagos.items, mantenciones.items, semanal)
    }

    val hoy = LocalDate.parse(fechaDeHoy())
    val cargando = viajes.cargando || pagos.cargando || mantenciones.cargando

    //primera fila = total general; despues, un periodo por fila (lo mas reciente primero).
    val filas = listOf("TOTAL GENERAL" to total) +
            periodos.map { (inicio, totales) -> tituloPeriodo(inicio, semanal, hoy) to totales }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Encabezado("Reportes", "Totales por mes o por semana") }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = !semanal,
                    onClick = { semanal = false },
                    label = { Text("Por mes") }
                )
                FilterChip(
                    selected = semanal,
                    onClick = { semanal = true },
                    label = { Text("Por semana") }
                )
            }
        }

        if (cargando) {
            item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
        }

        item {
            Text(
                text = "Deslice la tabla hacia los lados para ver todas las columnas.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item { TablaReporte(filas) }

        if (!cargando && periodos.isEmpty()) {
            item {
                Text(
                    text = "Todavía no hay datos para mostrar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            TarjetaFormulario("¿Qué significa cada columna?") {
                Explicacion(
                    "Período",
                    if (semanal) "Cada fila es una semana, de lunes a domingo."
                    else "Cada fila es un mes completo, del día 1 al último día."
                )
                Explicacion("● (punto)", "Marca el período actual.")
                Explicacion("Viajes", "Cantidad de viajes realizados en ese período, según la fecha del viaje.")
                Explicacion("Kilómetros", "Suma de los kilómetros de ida y vuelta de esos viajes.")
                Explicacion(
                    "Ingresos por viajes",
                    "Suma del costo de los viajes: (ida + vuelta) × \$900 por kilómetro."
                )
                Explicacion(
                    "Pagos cobrados",
                    "Pagos registrados con estado \"Pagado\", según la fecha de pago."
                )
                Explicacion(
                    "Pagos pendientes",
                    "Pagos registrados que todavía no están en estado \"Pagado\"."
                )
                Explicacion("Mantenciones", "Cantidad de mantenciones de vehículos hechas en ese período.")
                Explicacion(
                    "TOTAL GENERAL",
                    "Suma de todos los datos registrados. Si hay más de 24 períodos, " +
                            "la tabla muestra solo los más recientes."
                )
            }
        }
    }
}