package benjaminv_isabel.app.proyectolimargo.vistas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import benjaminv_isabel.app.proyectolimargo.ViewModelClientes
import benjaminv_isabel.app.proyectolimargo.ViewModelConductores
import benjaminv_isabel.app.proyectolimargo.ViewModelVehiculos
import benjaminv_isabel.app.proyectolimargo.ViewModelViajes
import benjaminv_isabel.app.proyectolimargo.serializador.Viajes
import benjaminv_isabel.app.proyectolimargo.utilidades.CalculoPago
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.parseOrNull
import java.math.BigDecimal

/** Viajes: pantalla para registrar o editar (con costo automatico) y pantalla con la lista de registros. */
@Composable
fun VistaViajes(
  modifier: Modifier = Modifier,
  vm: ViewModelViajes = viewModel(),
  clientes: ViewModelClientes = viewModel(),
  conductores: ViewModelConductores = viewModel(),
  vehiculos: ViewModelVehiculos = viewModel()
) {
  //al abrir la pantalla se actualizan las listas para los menus.
  LaunchedEffect(Unit) {
    clientes.cargar()
    conductores.cargar()
    vehiculos.cargar()
  }

  val opcionesCliente = clientes.items.map { "#${it.id ?: 0} ${it.nombre}" }
  val opcionesConductor = conductores.items.map { "#${it.id ?: 0} ${it.nombre} · ${it.rut}" }
  val opcionesVehiculo = vehiculos.items.map { "#${it.id ?: 0} ${it.patente} · ${it.marca} ${it.modelo}" }

  PantallaCrud(
    titulo = "Viajes",
    vm = vm,
    campos = listOf(
      campoOpciones("cliente", "Cliente", opcionesCliente),
      campoOpciones("conductor", "Conductor", opcionesConductor),
      campoOpciones("vehiculo", "Vehículo", opcionesVehiculo),
      CampoForm("kmIda", "Km de ida", "EJ: 22.32", mitad = true),
      CampoForm("kmVuelta", "Km de vuelta", "EJ: 12.2", mitad = true),
      CampoForm("destino", "Destino"),
      campoFecha("fecha", "Fecha", mitad = true),
      campoHora("hora", "Hora", mitad = true)
    ),
    extraFormulario = { datos -> CostoViaje(datos) },
    construir = { v ->
      val ida = v.decimal("kmIda", "Km de ida")
      val vuelta = v.decimal("kmVuelta", "Km de vuelta")

      Viajes(
        costo = CalculoPago.calcular(ida, vuelta),
        destino = v.texto("destino", "Destino"),
        kmIda = ida,
        kmVuelta = vuelta,
        fecha = LocalDate.parseOrNull(v.texto("fecha", "Fecha"))
          ?: throw IllegalArgumentException("Elija una fecha válida."),
        hora = LocalTime.parseOrNull(v.texto("hora", "Hora"))
          ?: throw IllegalArgumentException("Elija una hora válida."),
        clientesId = idDeOpcion(v["cliente"] ?: "", "cliente"),
        conductoresId = idDeOpcion(v["conductor"] ?: "", "conductor"),
        vehiculosId = idDeOpcion(v["vehiculo"] ?: "", "vehículo"),
        //al editar se conserva el estado del viaje (ej: Programado).
        estado = v["estado"]?.takeIf { it.isNotBlank() }
      )
    },
    aFormulario = { x ->
      mapOf(
        "cliente" to opcionesCliente.opcionDeId(x.clientesId),
        "conductor" to opcionesConductor.opcionDeId(x.conductoresId),
        "vehiculo" to opcionesVehiculo.opcionDeId(x.vehiculosId),
        "kmIda" to x.kmIda.toPlainString(),
        "kmVuelta" to x.kmVuelta.toPlainString(),
        "destino" to x.destino,
        "fecha" to x.fecha.toString(),
        "hora" to "%02d:%02d:00".format(x.hora.hour, x.hora.minute),
        "estado" to (x.estado ?: "")
      )
    },
    resumen = {
      "${it.destino} · ${it.fecha.enEspanol()}" to
              "Cliente ${it.clientesId} · Conductor ${it.conductoresId} · Vehículo ${it.vehiculosId}\n" +
              "${it.hora} · ${it.kmIda} + ${it.kmVuelta} km · ${CalculoPago.formatear(it.costo)} · ${it.estado ?: "-"}"
    },
    buscarPor = { it.destino },
    textoBusqueda = "Buscar viaje por destino...",
    modifier = modifier
  )
}

/** Tarjeta que muestra el costo mientras se escriben los kilometros: (ida + vuelta) x $900. */
@Composable
private fun CostoViaje(datos: Map<String, String>) {
  val ida = (datos["kmIda"] ?: "").trim().replace(',', '.').toBigDecimalOrNull() ?: BigDecimal.ZERO
  val vuelta = (datos["kmVuelta"] ?: "").trim().replace(',', '.').toBigDecimalOrNull() ?: BigDecimal.ZERO
  val costo = CalculoPago.calcular(ida, vuelta)

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .fondoDegradado()
      .padding(16.dp)
  ) {
    Text(
      text = "Costo del viaje",
      style = MaterialTheme.typography.titleMedium,
      color = Color.White
    )
    Text(
      text = CalculoPago.formatear(costo),
      style = MaterialTheme.typography.headlineLarge,
      color = Color.White
    )
    Text(
      text = "(ida + vuelta) × \$900 por kilómetro",
      style = MaterialTheme.typography.bodyMedium,
      color = Color.White.copy(alpha = 0.9f)
    )
  }
}