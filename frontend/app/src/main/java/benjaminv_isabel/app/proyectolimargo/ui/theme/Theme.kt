package benjaminv_isabel.app.proyectolimargo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

//false = siempre tema claro (mas luminoso). true = sigue el modo claro/oscuro del celular.
const val SEGUIR_TEMA_DEL_CELULAR = false

private val DarkColorScheme = darkColorScheme(
  primary = Color(0xFFC080FF),
  onPrimary = Color(0xFF2A0A4D),
  primaryContainer = Color(0xFF4A2A7A),
  onPrimaryContainer = Color(0xFFEADDFF),
  secondary = Color(0xFFB9A8FF),
  secondaryContainer = Color(0xFF4A2A7A),
  onSecondaryContainer = Color(0xFFEADDFF),
  background = Color(0xFF141218),
  onBackground = Color(0xFFE6E0E9),
  surface = Color(0xFF1D1B20),
  onSurface = Color(0xFFE6E0E9),
  surfaceVariant = Color(0xFF2B2733),
  onSurfaceVariant = Color(0xFFCAC4D0),
  outline = Color(0xFF948F99)
)

private val LightColorScheme = lightColorScheme(
  primary = Color(0xFF5B2EA6),
  onPrimary = Color.White,
  primaryContainer = Color(0xFFE9DDFF),
  onPrimaryContainer = Color(0xFF22005D),
  secondary = Color(0xFF5D3FD3),
  secondaryContainer = Color(0xFFE9DDFF),
  onSecondaryContainer = Color(0xFF22005D),
  background = Color(0xFFF2F3FA),
  onBackground = Color(0xFF1B1B2F),
  surface = Color.White,
  onSurface = Color(0xFF1B1B2F),
  surfaceVariant = Color(0xFFE6E8F4),
  onSurfaceVariant = Color(0xFF4A4A63),
  outline = Color(0xFF8C8CA6)
)

private val Formas = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(20.dp)
)

@Composable
fun ProyectoLimarGOTheme(
  darkTheme: Boolean = SEGUIR_TEMA_DEL_CELULAR && isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  MaterialTheme(
    colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
    typography = Typography,
    shapes = Formas,
    content = content
  )
}