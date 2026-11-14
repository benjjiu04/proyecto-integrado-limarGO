package benjaminv_isabel.app.proyectolimargo.vistas


import java.math.BigDecimal
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import benjaminv_isabel.app.proyectolimargo.Colores
import benjaminv_isabel.app.proyectolimargo.MainActivity
import benjaminv_isabel.app.proyectolimargo.ViewModelApi
import benjaminv_isabel.app.proyectolimargo.esPuntuacionValida

import benjaminv_isabel.app.proyectolimargo.minus
import benjaminv_isabel.app.proyectolimargo.plus
import benjaminv_isabel.app.proyectolimargo.serializador.Viajes
import benjaminv_isabel.app.proyectolimargo.utilidades.colorSegunTema
import kotlinx.datetime.LocalDate
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.parseOrNull
import kotlinx.datetime.todayIn
import kotlin.time.Clock

@Composable
fun RegistrarViaje(modifier: Modifier = Modifier, viewModelApi: ViewModelApi = viewModel()) {
  //variables globales para los textos.
  val tamañoNormal: TextUnit = 18.sp
  val tamañoTitulo = 28.sp
  val tamañoSubtitulo = tamañoTitulo - 5.sp
  val espacioWidgets = 15.dp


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
    val fecha = rememberTextFieldState("")


    var mensajeErrorkmIda: String by remember { mutableStateOf("") }
    var mensajeErrorkmVuelta: String by remember { mutableStateOf("") }

    Text(
      text = "Bienvenido! Registre su viaje aquí abajo",
      color = colorSegunTema(LocalContext.current, Color.Black, Color.White),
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
        Text(
          text = "EJ: 22.32",
          fontSize = tamañoNormal,
        )
      },

      label = {
        Text(
          text = "Ingrese los kilometros de ida",
          textAlign = TextAlign.Center,
          fontSize = tamañoNormal
        )
      },
      textStyle = TextStyle(fontSize = tamañoNormal + 3.sp),
      supportingText = {
        Text(
          text = mensajeErrorkmIda,
          color = MaterialTheme.colorScheme.error
        )
      }
    )

    Spacer(Modifier.height(espacioWidgets))


    //input de kilometros de vuelta.
    TextField(
      label = {
        Text(
          text = "Ingrese los kilometros de vuelta",
          fontSize = tamañoNormal
        )
      },
      textStyle = TextStyle(fontSize = tamañoNormal + 3.sp),
      placeholder = {
        Text(
          text = "EJ: 12.213",
          fontSize = tamañoNormal
        )
      },
      state = kmVuelta,
      supportingText = {
        Text(
          text = mensajeErrorkmVuelta,
          color = MaterialTheme.colorScheme.error
        )
      }
    )


    Spacer(Modifier.height(espacioWidgets))

    //input del costo.
    TextField(
      label = {
        Text(
          text = "Ingrese el costo del viaje",
          fontSize = tamañoNormal
        )
      },
      placeholder = {
        Text(
          text = "EJ: 3000",
          fontSize = tamañoNormal
        )
      },
      state = costoViaje
    )

    Spacer(Modifier.height(espacioWidgets))

    //input del destino.
    TextField(
      label = {
        Text(
          text = "Ingrese el destino",
          fontSize = tamañoNormal
        )
      },
      state = destino
    )

    //input de la fecha.
    TextField(
      label = {
        Text(
          text = "Ingrese el destino",
          fontSize = tamañoNormal
        )
      },
      state = fecha
    )

    Spacer(Modifier.height(espacioWidgets))

    //input de las horas.
    TextField(
      label = {
        Text(
          text = "Ingrese la hora del viaje",
          fontSize = tamañoNormal
        )
      },
      placeholder = {
        Text(
          text = "EJ: 12:00:00",
          fontSize = tamañoNormal
        )
      },
      state = hora,
    )

    val dataViajes = Viajes(
      costo = costoViaje.text.toString().toBigDecimalOrNull() ?: BigDecimal.ZERO,
      kmIda = kmIda.text.toString().toBigDecimalOrNull() ?: BigDecimal.ZERO,
      kmVuelta = kmVuelta.text.toString().toBigDecimalOrNull() ?: BigDecimal.ZERO,
      fecha = LocalDate.parseOrNull(fecha.text.toString()) ?: Clock.System.todayIn(TimeZone.currentSystemDefault()),
      hora = LocalTime.parseOrNull(hora.text.toString()) ?: LocalTime(0, 0, 0)

    )
    Spacer(Modifier.height(espacioWidgets))

    //boton para hacer la llamada a la api y registrar los datos.
    Button(
      content = {
        Text(text = "Guardar registro")
      },
      colors = ButtonColors(
        Colores.lavanda, Color.White,
        Color.Gray, Color.Gray
      ),
      onClick = {

        viewModelApi.enviarDataViajes(dataViajes)

      },
      enabled = !viewModelApi.apiCargando
    )
  }
}