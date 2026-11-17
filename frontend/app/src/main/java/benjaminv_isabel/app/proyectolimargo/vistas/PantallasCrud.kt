package benjaminv_isabel.app.proyectolimargo.vistas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import benjaminv_isabel.app.proyectolimargo.ViewModelClientes
import benjaminv_isabel.app.proyectolimargo.ViewModelConductores
import benjaminv_isabel.app.proyectolimargo.ViewModelCrud
import benjaminv_isabel.app.proyectolimargo.ViewModelMantenciones
import benjaminv_isabel.app.proyectolimargo.ViewModelVehiculos
import benjaminv_isabel.app.proyectolimargo.serializador.Clientes
import benjaminv_isabel.app.proyectolimargo.serializador.Conductores
import benjaminv_isabel.app.proyectolimargo.serializador.Mantenciones
import benjaminv_isabel.app.proyectolimargo.serializador.Vehiculos
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.parseOrNull
import kotlinx.datetime.todayIn
import java.math.BigDecimal
import kotlin.time.Clock

// ---------- componentes visuales reutilizables ----------

@Composable
fun Encabezado(titulo: String, subtitulo: String) {

    Column(modifier = Modifier.padding(top = 20.dp, bottom = 4.dp)) {
        Text(titulo, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun TarjetaFormulario(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            contenido()
        }
    }
}

@Composable
fun CampoTexto(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    ejemplo: String = "",
    error: String = ""
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        placeholder = { if (ejemplo.isNotEmpty()) Text(ejemplo) },
        isError = error.isNotEmpty(),
        supportingText = { if (error.isNotEmpty()) Text(error) },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun BotonPrincipal(texto: String, habilitado: Boolean = true, alPresionar: () -> Unit) {
    Button(
        onClick = alPresionar,
        enabled = habilitado,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        Text(texto, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun Aviso(texto: String) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(12.dp)
        )
    }
}

// ---------- ayudas para leer y validar el formulario ----------

class CampoForm(val clave: String, val etiqueta: String, val ejemplo: String = "")

fun Map<String, String>.texto(clave: String, nombre: String): String {
    val valor = (this[clave] ?: "").trim()
    require(valor.isNotEmpty()) { "Complete el campo: $nombre." }
    return valor
}

fun Map<String, String>.decimal(clave: String, nombre: String): BigDecimal {
    val numero = texto(clave, nombre).replace(',', '.').toBigDecimalOrNull()
        ?: throw IllegalArgumentException("$nombre debe ser un número (decimales con '.').")
    require(numero > BigDecimal.ZERO) { "$nombre debe ser mayor a 0." }
    return numero
}

fun Map<String, String>.entero(clave: String, nombre: String): Int {
    val numero = texto(clave, nombre).toIntOrNull()
        ?: throw IllegalArgumentException("$nombre debe ser un número entero.")
    require(numero > 0) { "$nombre debe ser mayor a 0." }
    return numero
}

// ---------- pantalla generica: formulario + lista + eliminar ----------

@Composable
fun <T : Any> PantallaCrud(
    titulo: String,
    vm: ViewModelCrud<T>,
    campos: List<CampoForm>,
    construir: (Map<String, String>) -> T,
    resumen: (T) -> Pair<String, String>,
    modifier: Modifier = Modifier
) {
    val valores = remember { mutableStateMapOf<String, String>() }
    var errorForm by remember { mutableStateOf("") }
    var porBorrar by remember { mutableStateOf<T?>(null) }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Encabezado(titulo, "${vm.items.size} registros") }

        item {
            TarjetaFormulario("Nuevo registro") {
                campos.forEach { campo ->
                    CampoTexto(
                        valor = valores[campo.clave] ?: "",
                        alCambiar = { valores[campo.clave] = it },
                        etiqueta = campo.etiqueta,
                        ejemplo = campo.ejemplo
                    )
                }

                if (errorForm.isNotEmpty()) {
                    Text(errorForm, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }

                BotonPrincipal("Guardar", habilitado = !vm.cargando) {
                    try {
                        val nuevo = construir(valores.toMap())
                        errorForm = ""
                        vm.crear(nuevo) { valores.clear() }

                    } catch (err: IllegalArgumentException) {
                        errorForm = err.message ?: "Revise los datos."
                    }
                }
            }
        }

        if (vm.cargando) {
            item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
        }

        vm.mensaje?.let { texto -> item { Aviso(texto) } }

        item {
            Text(
                text = "Registros",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (!vm.cargando && vm.items.isEmpty()) {
            item {
                Text(
                    text = "Todavía no hay registros.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(vm.items) { registro ->
            val (principal, detalle) = resumen(registro)

            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    //circulo con el id del registro.
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${vm.idDe(registro) ?: "-"}",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(principal, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(detalle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    TextButton(
                        onClick = { porBorrar = registro },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Eliminar")
                    }
                }
            }
        }
    }

    porBorrar?.let { registro ->
        AlertDialog(
            onDismissRequest = { porBorrar = null },
            title = { Text("Eliminar registro") },
            text = { Text("¿Seguro que desea eliminar \"${resumen(registro).first}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.eliminar(registro)
                        porBorrar = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { porBorrar = null }) { Text("Cancelar") }
            }
        )
    }
}

// ---------- las cuatro pantallas ----------

@Composable
fun VistaClientes(modifier: Modifier = Modifier, vm: ViewModelClientes = viewModel()) {
    PantallaCrud(
        titulo = "Clientes",
        vm = vm,
        campos = listOf(
            CampoForm("nombre", "Nombre"),
            CampoForm("telefono", "Teléfono", "EJ: +56912345678"),
            CampoForm("direccion", "Dirección"),
            CampoForm("frecuencia", "Frecuencia", "EJ: Frecuente")
        ),
        construir = { v ->
            Clientes(
                nombre = v.texto("nombre", "Nombre"),
                telefono = v.texto("telefono", "Teléfono"),
                direccion = v.texto("direccion", "Dirección"),
                frecuencia = v.texto("frecuencia", "Frecuencia"),
                fechaRegistro = "${Clock.System.todayIn(TimeZone.currentSystemDefault())}T00:00:00"
            )
        },
        resumen = { it.nombre to "${it.telefono} · ${it.direccion} · ${it.frecuencia}" },
        modifier = modifier
    )
}

@Composable
fun VistaConductores(modifier: Modifier = Modifier, vm: ViewModelConductores = viewModel()) {
    PantallaCrud(
        titulo = "Conductores",
        vm = vm,
        campos = listOf(
            CampoForm("nombre", "Nombre"),
            CampoForm("rut", "RUT", "EJ: 12345678-9"),
            CampoForm("telefono", "Teléfono", "EJ: +56912345678")
        ),
        construir = { v ->
            Conductores(
                nombre = v.texto("nombre", "Nombre"),
                rut = v.texto("rut", "RUT"),
                telefono = v.texto("telefono", "Teléfono"),
                activo = true
            )
        },
        resumen = { it.nombre to "${it.rut} · ${it.telefono} · ${if (it.activo) "Activo" else "Inactivo"}" },
        modifier = modifier
    )
}

@Composable
fun VistaVehiculos(modifier: Modifier = Modifier, vm: ViewModelVehiculos = viewModel()) {
    PantallaCrud(
        titulo = "Vehículos",
        vm = vm,
        campos = listOf(
            CampoForm("marca", "Marca"),
            CampoForm("modelo", "Modelo"),
            CampoForm("anio", "Año", "EJ: 2020"),
            CampoForm("patente", "Patente", "EJ: ABCD12"),
            CampoForm("kmActual", "Kilómetros actuales", "EJ: 45000"),
            CampoForm("estado", "Estado", "EJ: Disponible")
        ),
        construir = { v ->
            Vehiculos(
                anio = v.entero("anio", "Año"),
                modelo = v.texto("modelo", "Modelo"),
                marca = v.texto("marca", "Marca"),
                patente = v.texto("patente", "Patente").uppercase(),
                kmActual = v.decimal("kmActual", "Kilómetros actuales"),
                estado = v.texto("estado", "Estado")
            )
        },
        resumen = {
            "${it.marca} ${it.modelo} (${it.anio})" to "${it.patente} · ${it.kmActual} km · ${it.estado}"
        },
        modifier = modifier
    )
}

@Composable
fun VistaMantenciones(modifier: Modifier = Modifier, vm: ViewModelMantenciones = viewModel()) {
    PantallaCrud(
        titulo = "Mantenciones",
        vm = vm,
        campos = listOf(
            CampoForm("vehiculosId", "ID del vehículo", "EJ: 1"),
            CampoForm("fecha", "Fecha", "EJ: 2026-11-14"),
            CampoForm("kmMantencion", "Kilómetros de la mantención", "EJ: 45000"),
            CampoForm("piezasCambiadas", "Piezas cambiadas", "EJ: Filtro de aceite"),
            CampoForm("observaciones", "Observaciones")
        ),
        construir = { v ->
            Mantenciones(
                observaciones = (v["observaciones"] ?: "").trim(),
                piezasCambiadas = v.texto("piezasCambiadas", "Piezas cambiadas"),
                fecha = LocalDate.parseOrNull(v.texto("fecha", "Fecha"))
                    ?: throw IllegalArgumentException("La fecha debe tener formato AAAA-MM-DD."),
                kmMantencion = v.decimal("kmMantencion", "Kilómetros de la mantención"),
                vehiculosId = v.entero("vehiculosId", "ID del vehículo")
            )
        },
        resumen = {
            "Vehículo ${it.vehiculosId} · ${it.fecha}" to "${it.kmMantencion} km · ${it.piezasCambiadas}"
        },
        modifier = modifier
    )
}