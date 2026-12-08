package benjaminv_isabel.app.proyectolimargo.vistas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import benjaminv_isabel.app.proyectolimargo.Sesion
import benjaminv_isabel.app.proyectolimargo.ViewModelClientes
import benjaminv_isabel.app.proyectolimargo.ViewModelConductores
import benjaminv_isabel.app.proyectolimargo.ViewModelMantenciones
import benjaminv_isabel.app.proyectolimargo.ViewModelPagos
import benjaminv_isabel.app.proyectolimargo.ViewModelVehiculos
import benjaminv_isabel.app.proyectolimargo.ViewModelViajes
import benjaminv_isabel.app.proyectolimargo.ui.theme.ColoresSeccion

//destino de la pantalla "Cambiar contraseña" (la usa MainActivity).
private const val CUENTA = 7

private class Opcion(
    val destino: Int,
    val icono: String,
    val titulo: String,
    val detalle: String,
    val color: Color
)

private class Estadistica(
    val titulo: String,
    val valor: Int,
    val color: Color,
    val ancho: Boolean = false
)

//el numero de "destino" es el que usa MainActivity para saber que pantalla mostrar.
private val opciones = listOf(
    Opcion(1, "🧭", "Viajes", "Ver y registrar", ColoresSeccion.Viajes),
    Opcion(2, "👤", "Clientes", "Ver y registrar", ColoresSeccion.Clientes),
    Opcion(3, "🚗", "Conductores", "Equipo de trabajo", ColoresSeccion.Conductores),
    Opcion(4, "🚙", "Vehículos", "Flota de la empresa", ColoresSeccion.Vehiculos),
    Opcion(5, "🔧", "Mantenciones", "Historial por vehículo", ColoresSeccion.Mantenciones),
    Opcion(6, "💲", "Pagos", "Cobros de los viajes", ColoresSeccion.Pagos),
    Opcion(8, "📊", "Reportes", "Totales por mes o semana", ColoresSeccion.Reportes)

)

@Composable
fun PantallaInicio(
    alElegir: (Int) -> Unit,
    alCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
    clientes: ViewModelClientes = viewModel(),
    conductores: ViewModelConductores = viewModel(),
    vehiculos: ViewModelVehiculos = viewModel(),
    viajes: ViewModelViajes = viewModel(),
    mantenciones: ViewModelMantenciones = viewModel(),
    pagos: ViewModelPagos = viewModel()
) {
    //al entrar al inicio se actualizan los totales.
    LaunchedEffect(Unit) {
        clientes.cargar()
        conductores.cargar()
        vehiculos.cargar()
        viajes.cargar()
        mantenciones.cargar()
        pagos.cargar()
    }

    val estadisticas = listOf(
        Estadistica("Total clientes", clientes.items.size, ColoresSeccion.Clientes),
        Estadistica("Total conductores", conductores.items.size, ColoresSeccion.Conductores),
        Estadistica("Total vehículos", vehiculos.items.size, ColoresSeccion.Vehiculos),
        Estadistica("Viajes programados", viajes.items.count { it.estado == "Programado" }, ColoresSeccion.Viajes),
        Estadistica("Total mantenciones", mantenciones.items.size, ColoresSeccion.Mantenciones),
        Estadistica("Total pagos", pagos.items.size, ColoresSeccion.Pagos)
    )

    //el boton "Usuarios" solo aparece para quien puede administrarlos.
    val menu = if (Sesion.puedeVerUsuarios) {
        opciones + Opcion(9, "👥", "Usuarios", "Accesos y roles", ColoresSeccion.Usuarios)
    } else {
        opciones
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier,
        contentPadding = PaddingValues(top = 20.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        //banner con degradado y el usuario que ingreso.
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fondoDegradado()
                    .padding(20.dp)
            ) {
                Text(
                    text = "LimarGO",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                Text(
                    text = "Panel de control",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "👤 ${Sesion.nombre} · ${Sesion.rolVisible}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = { alElegir(CUENTA) }) {
                    Text("🔑 Cambiar contraseña")
                }
                TextButton(
                    onClick = alCerrarSesion,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Cerrar sesión")
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = "Resumen",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(estadisticas, span = { GridItemSpan(if (it.ancho) maxLineSpan else 1) }) { estadistica ->
            TarjetaEstadistica(estadistica)
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = "¿Qué desea gestionar?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(menu) { opcion ->
            TarjetaMenu(opcion, alElegir)
        }
    }
}

@Composable
private fun TarjetaEstadistica(estadistica: Estadistica) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            //franja de color a la izquierda.
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(estadistica.color)
            )
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = estadistica.titulo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = estadistica.valor.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = estadistica.color
                )
            }
        }
    }
}

@Composable
private fun TarjetaMenu(opcion: Opcion, alElegir: (Int) -> Unit) {
    Card(
        onClick = { alElegir(opcion.destino) },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = opcion.color),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(Color.White.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(opcion.icono, fontSize = 28.sp)
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = opcion.titulo,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = opcion.detalle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}