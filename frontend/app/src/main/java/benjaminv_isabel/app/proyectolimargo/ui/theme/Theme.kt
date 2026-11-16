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
  primary = Color(0xFF663399),
  onPrimary = Color.White,
  primaryContainer = Color(0xFFEADDFF),
  onPrimaryContainer = Color(0xFF2A0A4D),
  secondary = Color(0xFF5D3FD3),
  secondaryContainer = Color(0xFFEADDFF),
  onSecondaryContainer = Color(0xFF2A0A4D),
  background = Color(0xFFF7F3FB),
  onBackground = Color(0xFF1D1B20),
  surface = Color.White,
  onSurface = Color(0xFF1D1B20),
  surfaceVariant = Color(0xFFEFE8F7),
  onSurfaceVariant = Color(0xFF49454F),
  outline = Color(0xFF7A757F)
)

private val Formas = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(20.dp)
)

@Composable
fun ProyectoLimarGOTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  MaterialTheme(
    colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
    typography = Typography,
    shapes = Formas,
    content = content
  )
}