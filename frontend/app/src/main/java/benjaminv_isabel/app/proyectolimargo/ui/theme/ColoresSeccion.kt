package benjaminv_isabel.app.proyectolimargo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

object ColoresSeccion {
    val Viajes = Color(0xFF1E88E5)
    val Clientes = Color(0xFF00897B)
    val Conductores = Color(0xFFF57C00)
    val Vehiculos = Color(0xFF43A047)
    val Mantenciones = Color(0xFFD81B60)
    val Pagos = Color(0xFF6D4C41)
}

/** Cambia el color principal del tema solo para el contenido que va adentro. */
@Composable
fun SeccionTema(acento: Color, contenido: @Composable () -> Unit) {
    val oscuro = isSystemInDarkTheme()
    val base = MaterialTheme.colorScheme

    val primario = if (oscuro) lerp(acento, Color.White, 0.25f) else acento
    val contenedor = if (oscuro) acento.copy(alpha = 0.35f) else acento.copy(alpha = 0.15f)
    val sobreContenedor = if (oscuro) Color.White else lerp(acento, Color.Black, 0.45f)

    MaterialTheme(
        colorScheme = base.copy(
            primary = primario,
            onPrimary = if (oscuro) Color.Black else Color.White,
            primaryContainer = contenedor,
            onPrimaryContainer = sobreContenedor,
            secondaryContainer = contenedor,
            onSecondaryContainer = sobreContenedor
        ),
        typography = MaterialTheme.typography,
        shapes = MaterialTheme.shapes,
        content = contenido
    )
}