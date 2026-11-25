package benjaminv_isabel.app.proyectolimargo.utilidades

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.graphics.Color
import benjaminv_isabel.app.proyectolimargo.MainActivity

/**
 * función que usa un dinamicamente un color segun el tema del dispositivo.
 */
fun colorSegunTema(context: Context, colorTemaClaro: Color, colorTemaOscuro: Color): Color{

  val esTemaOscuro = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                     == Configuration.UI_MODE_NIGHT_YES)

  if (esTemaOscuro){
    return colorTemaOscuro
  }
  else{
    return colorTemaClaro
  }

}