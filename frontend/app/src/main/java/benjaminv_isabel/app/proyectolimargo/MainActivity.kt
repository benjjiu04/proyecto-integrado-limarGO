package benjaminv_isabel.app.proyectolimargo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import benjaminv_isabel.app.proyectolimargo.ui.theme.ColoresSeccion
import benjaminv_isabel.app.proyectolimargo.ui.theme.ProyectoLimarGOTheme
import benjaminv_isabel.app.proyectolimargo.ui.theme.SEGUIR_TEMA_DEL_CELULAR
import benjaminv_isabel.app.proyectolimargo.ui.theme.SeccionTema
import benjaminv_isabel.app.proyectolimargo.vistas.PantallaCambiarClave
import benjaminv_isabel.app.proyectolimargo.vistas.PantallaInicio
import benjaminv_isabel.app.proyectolimargo.vistas.PantallaLogin
import benjaminv_isabel.app.proyectolimargo.vistas.VistaClientes
import benjaminv_isabel.app.proyectolimargo.vistas.VistaConductores
import benjaminv_isabel.app.proyectolimargo.vistas.VistaMantenciones
import benjaminv_isabel.app.proyectolimargo.vistas.VistaPagos
import benjaminv_isabel.app.proyectolimargo.vistas.VistaReportes
import benjaminv_isabel.app.proyectolimargo.vistas.VistaUsuarios
import benjaminv_isabel.app.proyectolimargo.vistas.VistaVehiculos
import benjaminv_isabel.app.proyectolimargo.vistas.VistaViajes
import kotlinx.coroutines.launch

// Pantallas: 0 = inicio, 1 = viajes, 2 = clientes, 3 = conductores, 4 = vehiculos,
// 5 = mantenciones, 6 = pagos, 7 = cambiar contraseña, 8 = reportes, 9 = usuarios.
private fun acentoDe(pantalla: Int): Color = when (pantalla) {
  1 -> ColoresSeccion.Viajes
  2 -> ColoresSeccion.Clientes
  3 -> ColoresSeccion.Conductores
  4 -> ColoresSeccion.Vehiculos
  5 -> ColoresSeccion.Mantenciones
  6 -> ColoresSeccion.Pagos
  8 -> ColoresSeccion.Reportes
  9 -> ColoresSeccion.Usuarios
  else -> Color(0xFF455A64)
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Si quedo una sesion guardada (cifrada) de la vez anterior, se vuelve a dejar activa.
    Sesion.restaurar(applicationContext)

    // Con el tema claro fijo, los iconos de la barra de estado deben ser oscuros.
    if (SEGUIR_TEMA_DEL_CELULAR) {
      enableEdgeToEdge()
    } else {
      enableEdgeToEdge(
        statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
      )
    }

    setContent {
      ProyectoLimarGOTheme {

        var pantalla by rememberSaveable { mutableIntStateOf(0) }
        val scope = rememberCoroutineScope()

        // Al cerrar la sesion (o si expira) se vuelve al inicio, que muestra el login.
        LaunchedEffect(Sesion.activa) {
          if (!Sesion.activa) pantalla = 0
        }

        // El boton atras del celular vuelve al inicio en vez de cerrar la app.
        BackHandler(enabled = Sesion.activa && pantalla != 0) { pantalla = 0 }

        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          val contenido = Modifier
            .padding(innerPadding)
            .padding(horizontal = 15.dp)
            .fillMaxSize()

          if (!Sesion.activa) {
            PantallaLogin(modifier = contenido)
          } else if (pantalla == 0) {
            PantallaInicio(
              alElegir = { pantalla = it },
              // borra la sesion del celular y avisa a la API (/api/auth/logout).
              alCerrarSesion = { scope.launch { ApiClient.cerrarSesion() } },
              modifier = contenido
            )
          } else {
            SeccionTema(acentoDe(pantalla)) {
              Column(modifier = contenido) {
                TextButton(onClick = { pantalla = 0 }) {
                  Text("← Inicio")
                }

                val pantallaActual = Modifier
                  .weight(1f)
                  .fillMaxWidth()

                when (pantalla) {
                  1 -> VistaViajes(pantallaActual)
                  2 -> VistaClientes(pantallaActual)
                  3 -> VistaConductores(pantallaActual)
                  4 -> VistaVehiculos(pantallaActual)
                  5 -> VistaMantenciones(pantallaActual)
                  6 -> VistaPagos(pantallaActual)
                  7 -> PantallaCambiarClave(pantallaActual)
                  8 -> VistaReportes(pantallaActual)
                  // Aunque alguien llegue aqui, solo se muestra si su rol lo permite.
                  9 -> if (Sesion.puedeVerUsuarios) VistaUsuarios(pantallaActual)
                }
              }
            }
          }
        }
      }
    }
  }
}