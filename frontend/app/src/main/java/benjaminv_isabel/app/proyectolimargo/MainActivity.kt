package benjaminv_isabel.app.proyectolimargo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import benjaminv_isabel.app.proyectolimargo.ui.theme.ProyectoLimarGOTheme

import benjaminv_isabel.app.proyectolimargo.vistas.*
import benjaminv.libs.peticion_http.PeticionHttp


class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {

      ProyectoLimarGOTheme {

        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

          VistaViajes.RegistrarViaje(
              Modifier
                .padding(innerPadding).
                fillMaxHeight()
            )

        }

      }
    }

  }
}