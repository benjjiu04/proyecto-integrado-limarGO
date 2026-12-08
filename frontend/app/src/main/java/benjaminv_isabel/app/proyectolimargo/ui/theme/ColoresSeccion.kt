package benjaminv_isabel.app.proyectolimargo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

object ColoresSeccion {
    val Viajes = Color(0xFF3F51B5)
    val Clientes = Color(0xFF3F51B5)
    val Conductores = Color(0xFF3F51B5)
    val Vehiculos = Color(0xFF3F51B5)
    val Mantenciones = Color(0xFF3F51B5)
    val Pagos = Color(0xFF3F51B5)

    val Reportes = Color(0xFF3F51B5)

    val Usuarios = Color(0xFF37474F)
}

/** Cambia el color principal del tema solo para el contenido que va adentro. */
@Composable
fun SeccionTema(acento: Color, contenido: @Composable () -> Unit) {
    val base = MaterialTheme.colorScheme
    val oscuro = base.background.luminance() < 0.5f

    val primario = if (oscuro) lerp(acento, Color.White, 0.25f) else acento
    val contenedor = if (oscuro) acento.copy(alpha = 0.35f) else acento.copy(alpha = 0.14f)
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