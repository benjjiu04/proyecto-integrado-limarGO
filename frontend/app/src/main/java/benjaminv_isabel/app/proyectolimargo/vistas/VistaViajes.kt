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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import benjaminv_isabel.app.proyectolimargo.ViewModelApiViajes
import benjaminv_isabel.app.proyectolimargo.ViewModelClientes
import benjaminv_isabel.app.proyectolimargo.ViewModelConductores
import benjaminv_isabel.app.proyectolimargo.ViewModelVehiculos
import benjaminv_isabel.app.proyectolimargo.serializador.Viajes
import benjaminv_isabel.app.proyectolimargo.utilidades.CalculoPago
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.parseOrNull
import java.math.BigDecimal

class VistaViajes {

  companion object {

    @Composable
    fun RegistrarViaje(
      modifier: Modifier = Modifier,
      viewModelApiViajes: ViewModelApiViajes = viewModel(),
      clientes: ViewModelClientes = viewModel(),
      conductores: ViewModelConductores = viewModel(),
      vehiculos: ViewModelVehiculos = viewModel()
    ) {

      //al abrir el formulario se actualizan las listas para los menus.
      LaunchedEffect(Unit) {
        clientes.cargar()
        conductores.cargar()
        vehiculos.cargar()
      }

      val opcionesCliente = clientes.items.map { "#${it.id ?: 0} ${it.nombre}" }
      val opcionesConductor = conductores.items.map { "#${it.id ?: 0} ${it.nombre} · ${it.rut}" }
      val opcionesVehiculo = vehiculos.items.map { "#${it.id ?: 0} ${it.patente} · ${it.marca} ${it.modelo}" }

      var cliente by remember { mutableStateOf("") }
      var conductor by remember { mutableStateOf("") }
      var vehiculo by remember { mutableStateOf("") }
      var kmIda by remember { mutableStateOf("") }
      var kmVuelta by remember { mutableStateOf("") }
      var destino by remember { mutableStateOf("") }
      var fecha by remember { mutableStateOf(fechaDeHoy()) }
      var hora by remember { mutableStateOf(horaActual()) }

      var errorKmIda by remember { mutableStateOf("") }
      var errorKmVuelta by remember { mutableStateOf("") }
      var errorDestino by remember { mutableStateOf("") }
      var errorSeleccion by remember { mutableStateOf("") }

      //si todavia no se elige nada, se muestra la primera opcion de cada menu.
      val clienteMostrado = if (cliente in opcionesCliente) cliente else opcionesCliente.firstOrNull() ?: ""
      val conductorMostrado = if (conductor in opcionesConductor) conductor else opcionesConductor.firstOrNull() ?: ""
      val vehiculoMostrado = if (vehiculo in opcionesVehiculo) vehiculo else opcionesVehiculo.firstOrNull() ?: ""

      //el costo se calcula solo: (km ida + km vuelta) * $900.
      val ida = kmIda.trim().replace(',', '.').toBigDecimalOrNull()
      val vuelta = kmVuelta.trim().replace(',', '.').toBigDecimalOrNull()
      val costo = CalculoPago.calcular(ida ?: BigDecimal.ZERO, vuelta ?: BigDecimal.ZERO)

      //cuando el viaje se guarda bien, el formulario se limpia solo.
      LaunchedEffect(viewModelApiViajes.resultadoApi) {
        if (viewModelApiViajes.resultadoApi?.startsWith("Viaje guardado") == true) {
          kmIda = ""
          kmVuelta = ""
          destino = ""
          fecha = fechaDeHoy()
          hora = horaActual()
        }
      }

      Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {

        Encabezado("Registrar viaje", "Complete los datos del recorrido")

        TarjetaFormulario("Datos del viaje") {
          CampoOpciones(clienteMostrado, { cliente = it }, "Cliente", opcionesCliente)
          CampoOpciones(conductorMostrado, { conductor = it }, "Conductor", opcionesConductor)
          CampoOpciones(vehiculoMostrado, { vehiculo = it }, "Vehículo", opcionesVehiculo)

          CampoTexto(kmIda, { kmIda = it }, "Kilómetros de ida", "EJ: 22.32", errorKmIda)
          CampoTexto(kmVuelta, { kmVuelta = it }, "Kilómetros de vuelta", "EJ: 12.213", errorKmVuelta)
          CampoTexto(destino, { destino = it }, "Destino", "", errorDestino)

          CampoFecha(fecha, { fecha = it }, "Fecha del viaje")
          CampoHora(hora, { hora = it }, "Hora del viaje")

          if (errorSeleccion.isNotEmpty()) {
            Text(errorSeleccion, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
          }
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
          val idCliente = clienteMostrado.idOpcion()
          val idConductor = conductorMostrado.idOpcion()
          val idVehiculo = vehiculoMostrado.idOpcion()
          val fechaViaje = LocalDate.parseOrNull(fecha)
          val horaViaje = LocalTime.parseOrNull(hora)

          errorKmIda = if (ida == null || ida <= BigDecimal.ZERO)
            "Ingrese un número mayor a 0 (decimales con '.')." else ""
          errorKmVuelta = if (vuelta == null || vuelta <= BigDecimal.ZERO)
            "Ingrese un número mayor a 0 (decimales con '.')." else ""
          errorDestino = if (destino.isBlank()) "Por favor no deje vacío este campo." else ""
          errorSeleccion = if (idCliente == null || idConductor == null || idVehiculo == null)
            "Primero registre al menos un cliente, un conductor y un vehículo." else ""

          val hayErrores = listOf(errorKmIda, errorKmVuelta, errorDestino, errorSeleccion)
            .any { it.isNotEmpty() }

          if (!hayErrores &&
            ida != null && vuelta != null &&
            idCliente != null && idConductor != null && idVehiculo != null &&
            fechaViaje != null && horaViaje != null
          ) {
            viewModelApiViajes.enviarDataViajes(
              Viajes(
                costo = costo,
                destino = destino.trim(),
                kmIda = ida,
                kmVuelta = vuelta,
                fecha = fechaViaje,
                hora = horaViaje,
                clientesId = idCliente,
                conductoresId = idConductor,
                vehiculosId = idVehiculo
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