package benjaminv_isabel.app.proyectolimargo.vistas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import benjaminv_isabel.app.proyectolimargo.ViewModelApiViajes
import benjaminv_isabel.app.proyectolimargo.serializador.Viajes
import benjaminv_isabel.app.proyectolimargo.utilidades.CalculoPago
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.parseOrNull
import kotlinx.datetime.todayIn
import java.math.BigDecimal
import kotlin.time.Clock

class VistaViajes {

  companion object {

    //TODO: reemplazar por selectores de cliente, conductor y vehiculo (la api los exige).
    private const val ID_PRUEBA = 1

    @Composable
    fun RegistrarViaje(
      modifier: Modifier = Modifier,
      viewModelApiViajes: ViewModelApiViajes = viewModel()
    ) {

      var kmIda by remember { mutableStateOf("") }
      var kmVuelta by remember { mutableStateOf("") }
      var destino by remember { mutableStateOf("") }
      var fecha by remember { mutableStateOf("") }
      var hora by remember { mutableStateOf("") }

      var errorKmIda by remember { mutableStateOf("") }
      var errorKmVuelta by remember { mutableStateOf("") }
      var errorDestino by remember { mutableStateOf("") }
      var errorFecha by remember { mutableStateOf("") }
      var errorHora by remember { mutableStateOf("") }

      //el costo se calcula solo: (km ida + km vuelta) * $900.
      val ida = kmIda.trim().replace(',', '.').toBigDecimalOrNull()
      val vuelta = kmVuelta.trim().replace(',', '.').toBigDecimalOrNull()
      val costo = CalculoPago.calcular(ida ?: BigDecimal.ZERO, vuelta ?: BigDecimal.ZERO)

      Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {

        Encabezado("Registrar viaje", "Complete los datos del recorrido")

        TarjetaFormulario("Datos del viaje") {
          CampoTexto(kmIda, { kmIda = it }, "Kilómetros de ida", "EJ: 22.32", errorKmIda)
          CampoTexto(kmVuelta, { kmVuelta = it }, "Kilómetros de vuelta", "EJ: 12.213", errorKmVuelta)
          CampoTexto(destino, { destino = it }, "Destino", "", errorDestino)
          CampoTexto(fecha, { fecha = it }, "Fecha (vacío = hoy)", "EJ: 2026-11-14", errorFecha)
          CampoTexto(hora, { hora = it }, "Hora del viaje", "EJ: 12:00:00", errorHora)
        }

        //tarjeta destacada con el costo automatico.
        Card(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "Costo del viaje",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
              text = CalculoPago.formatear(costo),
              style = MaterialTheme.typography.headlineLarge,
              color = MaterialTheme.colorScheme.primary
            )
            Text(
              text = "(ida + vuelta) × \$900 por kilómetro",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer
            )
          }
        }

        BotonPrincipal("Guardar viaje", habilitado = !viewModelApiViajes.apiCargando) {
          val fechaTexto = fecha.trim()
          val fechaViaje = if (fechaTexto.isEmpty()) {
            Clock.System.todayIn(TimeZone.currentSystemDefault())
          } else {
            LocalDate.parseOrNull(fechaTexto)
          }
          val horaViaje = LocalTime.parseOrNull(hora.trim())

          errorKmIda = if (ida == null || ida <= BigDecimal.ZERO)
            "Ingrese un número mayor a 0 (decimales con '.')." else ""
          errorKmVuelta = if (vuelta == null || vuelta <= BigDecimal.ZERO)
            "Ingrese un número mayor a 0 (decimales con '.')." else ""
          errorDestino = if (destino.isBlank()) "Por favor no deje vacío este campo." else ""
          errorFecha = if (fechaViaje == null) "Formato válido: AAAA-MM-DD." else ""
          errorHora = if (horaViaje == null) "Formato válido: HH:MM:SS." else ""

          val hayErrores = listOf(errorKmIda, errorKmVuelta, errorDestino, errorFecha, errorHora)
            .any { it.isNotEmpty() }

          if (!hayErrores && ida != null && vuelta != null && fechaViaje != null && horaViaje != null) {
            viewModelApiViajes.enviarDataViajes(
              Viajes(
                costo = costo,
                destino = destino.trim(),
                kmIda = ida,
                kmVuelta = vuelta,
                fecha = fechaViaje,
                hora = horaViaje,
                clientesId = ID_PRUEBA,
                conductoresId = ID_PRUEBA,
                vehiculosId = ID_PRUEBA
              )
            )
          }
        }

        if (viewModelApiViajes.apiCargando) {
          LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        viewModelApiViajes.resultadoApi?.let { Aviso(it) }

        Column(modifier = Modifier.padding(bottom = 16.dp)) {}
      }
    }
  }
}