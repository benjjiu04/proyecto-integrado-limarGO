package benjaminv_isabel.app.proyectolimargo.vistas

import android.util.Patterns
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import benjaminv_isabel.app.proyectolimargo.ApiClient
import benjaminv_isabel.app.proyectolimargo.Sesion
import benjaminv_isabel.app.proyectolimargo.utilidades.ReglasClave
import kotlinx.coroutines.launch

/** Campo de correo con teclado de correo electronico. */
@Composable
fun CampoCorreo(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        placeholder = { Text("EJ: nombre@correo.cl") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        shape = MaterialTheme.shapes.medium,
        colors = coloresCampo(),
        modifier = modifier.fillMaxWidth()
    )
}

/** Campo de contraseña con boton para mostrar u ocultar lo escrito. */
@Composable
fun CampoClave(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            Text(
                text = if (visible) "Ocultar" else "Mostrar",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clickable { visible = !visible }
                    .padding(8.dp)
            )
        },
        shape = MaterialTheme.shapes.medium,
        colors = coloresCampo(),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun PantallaLogin(modifier: Modifier = Modifier) {
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    val alcance = rememberCoroutineScope()

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(32.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fondoDegradado()
                .padding(24.dp)
        ) {
            Text("LimarGO", style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Text(
                text = "Inicie sesión para continuar",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.9f)
            )
        }

        TarjetaFormulario("Ingreso") {
            CampoCorreo(correo, { correo = it }, "Correo")
            CampoClave(clave, { clave = it }, "Contraseña")

            if (mensajeError.isNotEmpty()) {
                Text(mensajeError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            BotonPrincipal(if (cargando) "Ingresando..." else "Ingresar", habilitado = !cargando) {
                val correoLimpio = correo.trim().lowercase()

                when {
                    !Patterns.EMAIL_ADDRESS.matcher(correoLimpio).matches() ->
                        mensajeError = "Ingrese un correo válido (ej: nombre@correo.cl)."
                    clave.isEmpty() ->
                        mensajeError = "Ingrese su contraseña."
                    else -> {
                        mensajeError = ""
                        cargando = true
                        alcance.launch {
                            val resultado = ApiClient.iniciarSesion(correoLimpio, clave)
                            cargando = false
                            if (resultado != null) mensajeError = resultado
                        }
                    }
                }
            }
        }

        Text(
            text = "Si es su primer ingreso, use la contraseña que le entregó el administrador. " +
                    "Después puede cambiarla desde el inicio.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun PantallaCambiarClave(modifier: Modifier = Modifier) {
    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var repetir by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }
    var exito by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    val alcance = rememberCoroutineScope()

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Encabezado("Mi cuenta", "${Sesion.nombre} · ${Sesion.rolVisible}")

        TarjetaFormulario("Cambiar contraseña") {
            CampoClave(actual, { actual = it }, "Contraseña actual")
            CampoClave(nueva, { nueva = it }, "Nueva contraseña")
            CampoClave(repetir, { repetir = it }, "Repetir nueva contraseña")

            Text(
                text = ReglasClave.DESCRIPCION,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (mensajeError.isNotEmpty()) {
                Text(mensajeError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            BotonPrincipal(if (cargando) "Guardando..." else "Cambiar contraseña", habilitado = !cargando) {
                exito = ""
                val errorClave = ReglasClave.validar(nueva)

                when {
                    actual.isEmpty() || nueva.isEmpty() || repetir.isEmpty() ->
                        mensajeError = "Complete todos los campos."
                    errorClave != null ->
                        mensajeError = "La nueva contraseña no es válida. $errorClave"
                    nueva != repetir ->
                        mensajeError = "Las contraseñas nuevas no coinciden."
                    nueva == actual ->
                        mensajeError = "La nueva contraseña debe ser distinta de la actual."
                    else -> {
                        mensajeError = ""
                        cargando = true
                        alcance.launch {
                            val resultado = ApiClient.cambiarClave(actual, nueva)
                            cargando = false

                            if (resultado == null) {
                                exito = "Contraseña actualizada correctamente."
                                actual = ""
                                nueva = ""
                                repetir = ""
                            } else {
                                mensajeError = resultado
                            }
                        }
                    }
                }
            }
        }

        if (exito.isNotEmpty()) Aviso(exito)
    }
}