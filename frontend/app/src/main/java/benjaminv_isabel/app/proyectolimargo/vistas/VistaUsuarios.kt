package benjaminv_isabel.app.proyectolimargo.vistas

import android.util.Patterns
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import benjaminv_isabel.app.proyectolimargo.ViewModelUsuarios
import benjaminv_isabel.app.proyectolimargo.serializador.Usuarios
import benjaminv_isabel.app.proyectolimargo.utilidades.ReglasClave

//lo que se envia a la API es la primera palabra (lectura, escritura o admin).
private val ROLES = listOf(
    "lectura · solo puede ver",
    "escritura · puede ver y agregar",
    "admin · acceso total"
)

//el primero es el valor por defecto del menu: los usuarios nuevos quedan activos.
private val ESTADOS_USUARIO = listOf("Activo", "Inactivo")

@Composable
fun VistaUsuarios(modifier: Modifier = Modifier, vm: ViewModelUsuarios = viewModel()) {
    PantallaCrud(
        titulo = "Usuarios",
        vm = vm,
        campos = listOf(
            CampoForm("nombre", "Nombre"),
            CampoForm("correo", "Correo", "EJ: nombre@correo.cl"),
            CampoForm("clave", "Contraseña inicial", "Mín. ${ReglasClave.MIN_LARGO} caract., mayúscula, minúscula, número y especial"),
            campoOpciones("rol", "Rol", ROLES, mitad = true),
            campoOpciones("activo", "Estado", ESTADOS_USUARIO, mitad = true)
        ),
        construir = { v ->
            val nombre = v.texto("nombre", "Nombre")

            val correo = v.texto("correo", "Correo").lowercase()
            require(Patterns.EMAIL_ADDRESS.matcher(correo).matches()) { "Ingrese un correo válido." }

            val clave = v.texto("clave", "Contraseña inicial")
            val errorClave = ReglasClave.validar(clave, correo, nombre)
            require(errorClave == null) { "Contraseña inicial no válida. $errorClave" }

            Usuarios(
                nombre = nombre,
                correo = correo,
                contraseña = clave,
                rol = v.texto("rol", "Rol").substringBefore(" "),
                activo = v.texto("activo", "Estado") == "Activo"
            )
        },
        extraFormulario = {
            //recordatorio de las reglas de la contraseña, debajo de los campos.
            Aviso(ReglasClave.DESCRIPCION)
        },
        resumen = {
            it.nombre to "${it.correo} · ${it.rol} · ${if (it.activo == false) "Inactivo" else "Activo"}"
        },
        buscarPor = { "${it.nombre} ${it.correo}" },
        textoBusqueda = "Buscar usuario por nombre o correo...",
        modifier = modifier
    )
}