package benjaminv_isabel.app.proyectolimargo.vistas

import android.util.Patterns
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import benjaminv_isabel.app.proyectolimargo.ViewModelUsuarios
import benjaminv_isabel.app.proyectolimargo.serializador.Usuarios

//lo que se envia a la API es la primera palabra (lectura, escritura o admin).
private val ROLES = listOf(
    "lectura · solo puede ver",
    "escritura · puede ver y agregar",
    "admin · acceso total"
)

@Composable
fun VistaUsuarios(modifier: Modifier = Modifier, vm: ViewModelUsuarios = viewModel()) {
    PantallaCrud(
        titulo = "Usuarios",
        vm = vm,
        campos = listOf(
            CampoForm("nombre", "Nombre"),
            CampoForm("correo", "Correo", "EJ: nombre@correo.cl"),
            CampoForm("clave", "Contraseña inicial", "Mínimo 8 caracteres"),
            campoOpciones("rol", "Rol", ROLES)
        ),
        construir = { v ->
            val correo = v.texto("correo", "Correo").lowercase()
            require(Patterns.EMAIL_ADDRESS.matcher(correo).matches()) { "Ingrese un correo válido." }

            val clave = v.texto("clave", "Contraseña inicial")
            require(clave.length >= 8) { "La contraseña inicial debe tener al menos 8 caracteres." }

            Usuarios(
                nombre = v.texto("nombre", "Nombre"),
                correo = correo,
                contraseña = clave,
                rol = v.texto("rol", "Rol").substringBefore(" ")
            )
        },
        resumen = {
            it.nombre to "${it.correo} · ${it.rol} · ${if (it.activo == false) "Inactivo" else "Activo"}"
        },
        buscarPor = { "${it.nombre} ${it.correo}" },
        textoBusqueda = "Buscar usuario por nombre o correo...",
        modifier = modifier
    )
}