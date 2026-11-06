package benjaminv_isabel.app.proyectolimargo.vistas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import benjaminv.libs.peticion_http.PeticionHttp
import benjaminv_isabel.app.proyectolimargo.minus

class VistaViajes {

  companion object {

    //variables globales para los textos.
    private val tamañoNormal: TextUnit = 18.sp
    private val tamañoTitulo = 28.sp
    private val tamañoSubtitulo = tamañoTitulo - 5.sp
    private val espacioWidgets = 15.dp


    @Composable
    fun RegistrarViaje(modifier: Modifier = Modifier) {

      Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
      ) {

        //no olvidar convertirlo a un float o double!
        var kmIda: String by remember { mutableStateOf("") }
        var kmVuelta: String by remember { mutableStateOf("") }

        var mensajeError: String by remember { mutableStateOf("") }

        Text(
          text = "Bienvenido! Registre su viaje aquí abajo",
          color = Color.Black,
          textAlign = TextAlign.Center,
          fontSize = tamañoTitulo,
        )

        TextField(
          state = rememberTextFieldState(kmIda),
          placeholder = {Text(text = "EJ: 22.32")},
          label = {
            Text(text = "Ingrese los kilometros de ida",
                 textAlign = TextAlign.Center,
                 fontSize = tamañoNormal)
                  },
        )

        Spacer(Modifier.height(espacioWidgets))

        TextField(
          label = {
            Text(text =  "Ingrese los kilometros de vuelta",
            fontSize = tamañoNormal)
          },
          placeholder = { Text(text = "EJ: 12.213") },
          state = rememberTextFieldState(kmVuelta)
        )

        Spacer(Modifier.height(espacioWidgets))

        //texto en donde ira el mensaje de error cuando se ingresen datos invalidos.
        Text(
          text = mensajeError,
          color = Color.Red,
          fontSize = tamañoNormal,
          fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(espacioWidgets))

        //boton para hacer la llamada a la api y registrar los datos.
        Button(
          content = { Text(text = "Guardar registro") },
          colors = ButtonColors(Color.Magenta, Color.White,
            Color.Gray, Color.Gray),
          onClick = {
            if (kmVuelta.isEmpty() || kmIda.isEmpty()){
              mensajeError = "Porfavor escriba algo"
            }
          }

        )

      }
    }


  }
}