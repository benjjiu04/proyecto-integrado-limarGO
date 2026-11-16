package benjaminv_isabel.app.proyectolimargo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import benjaminv_isabel.app.proyectolimargo.ui.theme.ProyectoLimarGOTheme
import benjaminv_isabel.app.proyectolimargo.vistas.VistaClientes
import benjaminv_isabel.app.proyectolimargo.vistas.VistaConductores
import benjaminv_isabel.app.proyectolimargo.vistas.VistaMantenciones
import benjaminv_isabel.app.proyectolimargo.vistas.VistaVehiculos
import benjaminv_isabel.app.proyectolimargo.vistas.VistaViajes

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      ProyectoLimarGOTheme {

        val opciones = listOf(
          "🧭" to "Viajes",
          "👤" to "Clientes",
          "🚗" to "Conductores",
          "🚙" to "Vehículos",
          "🔧" to "Mantenciones"
        )
        var pantalla by rememberSaveable { mutableIntStateOf(0) }

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          bottomBar = {
            NavigationBar {
              opciones.forEachIndexed { indice, (icono, nombre) ->
                NavigationBarItem(
                  selected = pantalla == indice,
                  onClick = { pantalla = indice },
                  icon = { Text(icono) },
                  label = { Text(nombre, fontSize = 11.sp, maxLines = 1) }
                )
              }
            }
          }
        ) { innerPadding ->
          val contenido = Modifier
            .padding(innerPadding)
            .padding(horizontal = 15.dp)
            .fillMaxSize()

          when (pantalla) {
            0 -> VistaViajes.RegistrarViaje(contenido)
            1 -> VistaClientes(contenido)
            2 -> VistaConductores(contenido)
            3 -> VistaVehiculos(contenido)
            else -> VistaMantenciones(contenido)
          }
        }
      }
    }
  }
}