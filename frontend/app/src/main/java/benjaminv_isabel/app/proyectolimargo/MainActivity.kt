package benjaminv_isabel.app.proyectolimargo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import benjaminv_isabel.app.proyectolimargo.ui.theme.ColoresSeccion
import benjaminv_isabel.app.proyectolimargo.ui.theme.ProyectoLimarGOTheme
import benjaminv_isabel.app.proyectolimargo.ui.theme.SeccionTema
import benjaminv_isabel.app.proyectolimargo.vistas.ListaViajes
import benjaminv_isabel.app.proyectolimargo.vistas.PantallaInicio
import benjaminv_isabel.app.proyectolimargo.vistas.VistaClientes
import benjaminv_isabel.app.proyectolimargo.vistas.VistaConductores
import benjaminv_isabel.app.proyectolimargo.vistas.VistaMantenciones
import benjaminv_isabel.app.proyectolimargo.vistas.VistaPagos
import benjaminv_isabel.app.proyectolimargo.vistas.VistaVehiculos
import benjaminv_isabel.app.proyectolimargo.vistas.VistaViajes

// Pantallas: 0 = inicio, 1 = lista de viajes, 2 = clientes, 3 = conductores,
// 4 = vehiculos, 5 = mantenciones, 6 = pagos, 7 = formulario para registrar un viaje.
private const val FORM_VIAJE = 7

private fun acentoDe(pantalla: Int): Color = when (pantalla) {
  1, FORM_VIAJE -> ColoresSeccion.Viajes
  2 -> ColoresSeccion.Clientes
  3 -> ColoresSeccion.Conductores
  4 -> ColoresSeccion.Vehiculos
  5 -> ColoresSeccion.Mantenciones
  else -> ColoresSeccion.Pagos
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      ProyectoLimarGOTheme {

        var pantalla by rememberSaveable { mutableIntStateOf(0) }

        // El boton atras sube un nivel: del formulario a la lista, y de cualquier pantalla al inicio.
        BackHandler(enabled = pantalla != 0) {
          pantalla = if (pantalla == FORM_VIAJE) 1 else 0
        }

        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          val contenido = Modifier
            .padding(innerPadding)
            .padding(horizontal = 15.dp)
            .fillMaxSize()

          if (pantalla == 0) {
            PantallaInicio(alElegir = { pantalla = it }, modifier = contenido)
          } else {
            SeccionTema(acentoDe(pantalla)) {
              Column(modifier = contenido) {
                TextButton(onClick = { pantalla = if (pantalla == FORM_VIAJE) 1 else 0 }) {
                  Text(if (pantalla == FORM_VIAJE) "← Viajes" else "← Inicio")
                }

                val pantallaActual = Modifier
                  .weight(1f)
                  .fillMaxWidth()

                when (pantalla) {
                  1 -> ListaViajes(alRegistrar = { pantalla = FORM_VIAJE }, modifier = pantallaActual)
                  2 -> VistaClientes(pantallaActual)
                  3 -> VistaConductores(pantallaActual)
                  4 -> VistaVehiculos(pantallaActual)
                  5 -> VistaMantenciones(pantallaActual)
                  6 -> VistaPagos(pantallaActual)
                  FORM_VIAJE -> VistaViajes.RegistrarViaje(pantallaActual)
                }
              }
            }
          }
        }
      }
    }
  }
}