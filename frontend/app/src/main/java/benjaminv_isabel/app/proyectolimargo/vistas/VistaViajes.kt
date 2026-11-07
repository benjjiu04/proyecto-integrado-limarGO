package benjaminv_isabel.app.proyectolimargo.vistas


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import benjaminv_isabel.app.proyectolimargo.Colores
import benjaminv_isabel.app.proyectolimargo.MainActivity
import benjaminv_isabel.app.proyectolimargo.esPuntuacionValida

import benjaminv_isabel.app.proyectolimargo.minus
import benjaminv_isabel.app.proyectolimargo.plus
import benjaminv_isabel.app.proyectolimargo.utilidades.Chars
import benjaminv_isabel.app.proyectolimargo.utilidades.Strings
import benjaminv_isabel.app.proyectolimargo.utilidades.colorSegunTema

class VistaViajes {

  companion object {

    //variables globales para los textos.
    private val tamañoNormal: TextUnit = 18.sp
    private val tamañoTitulo = 28.sp
    private val tamañoSubtitulo = tamañoTitulo - 5.sp
    private val espacioWidgets = 15.dp


    @Composable
    fun RegistrarViaje(mainActivity: MainActivity, modifier: Modifier = Modifier) {

      Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
      ) {

        //no olvidar convertirlo a un BigDecimal los kilometros!
        val kmIda = rememberTextFieldState("")
        val kmVuelta = rememberTextFieldState("")
        val costoViaje = rememberTextFieldState("")
        val destino = rememberTextFieldState("")
        val hora = rememberTextFieldState("")


        var mensajeErrorkmIda: String by remember { mutableStateOf("") }
        var mensajeErrorkmVuelta: String by remember { mutableStateOf("") }

        Text(
          text = "Bienvenido! Registre su viaje aquí abajo",
          color = colorSegunTema(mainActivity, Color.Black, Color.White),
          textAlign = TextAlign.Center,
          fontSize = tamañoTitulo,
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 90.dp, bottom = 8.dp)
        )

        Spacer(Modifier.height(espacioWidgets + 90.dp))

        //input de kilometros de ida.
        TextField(
          state = kmIda,
          placeholder = {
            Text(text = "EJ: 22.32",
                fontSize = tamañoNormal)
                        },

          label = {
            Text(text = "Ingrese los kilometros de ida",
                 textAlign = TextAlign.Center,
                 fontSize = tamañoNormal)
                  },
          textStyle = TextStyle(fontSize = tamañoNormal + 3.sp),
          supportingText = {
            Text(text = mensajeErrorkmIda,
                color = MaterialTheme.colorScheme.error)
          }
        )

        Spacer(Modifier.height(espacioWidgets))


        //input de kilometros de vuelta.
        TextField(
          label = {
            Text(text =  "Ingrese los kilometros de vuelta",
                fontSize = tamañoNormal)
          },
          textStyle = TextStyle(fontSize = tamañoNormal + 3.sp),
          placeholder = {
            Text(text = "EJ: 12.213",
                 fontSize = tamañoNormal)
                        },
          state = kmVuelta,
          supportingText = {
            Text(text = mensajeErrorkmVuelta,
                 color = MaterialTheme.colorScheme.error)
          }
        )


        Spacer(Modifier.height(espacioWidgets))

        //input del costo.
        TextField(
          label = {
            Text(text = "Ingrese el costo del viaje",
                fontSize = tamañoNormal)
                  },
          placeholder = {
            Text(text = "EJ: 3000",
                 fontSize = tamañoNormal)
                        } ,
          state = costoViaje
        )

        Spacer(Modifier.height(espacioWidgets))

        //input del destino.
        TextField(
          label = {
            Text(text = "Ingrese el destino",
                fontSize = tamañoNormal)
          },
          state = destino
        )

        Spacer(Modifier.height(espacioWidgets))

        //input de las horas.
        TextField(
          label = {
            Text(text = "Ingrese la hora del viaje",
                fontSize = tamañoNormal)
          },
          placeholder = {
            Text(text = "EJ: 12:00:00",
                 fontSize = tamañoNormal)
                        } ,
          state = hora,
        )


        Spacer(Modifier.height(espacioWidgets))

        //boton para hacer la llamada a la api y registrar los datos.
        Button(
          content = {
            Text(text = "Guardar registro")
                    },
          colors = ButtonColors(Colores.lavanda, Color.White,
            Color.Gray, Color.Gray),
          onClick = {

            //TODO: validar que nada esté vacio y validar que se usan decimales.
            if (kmIda.text.toString().isEmpty() || kmVuelta.text.toString().isEmpty()){

              mensajeErrorkmIda  = "Porfavor no deje vacio este campo."
              mensajeErrorkmVuelta =  "Porfavor no deje vacio este campo. "
            }
            else{

              if (!esPuntuacionValida(kmIda.text.toString()) ||
                !esPuntuacionValida(kmVuelta.text.toString()) ){

                mensajeErrorkmIda = "Porfavor separe los decimales con un '.'"
                mensajeErrorkmVuelta = "Porfavor separe los decimales con un '.'"
              }

            }


          }
        )
      }
    }


  }
}