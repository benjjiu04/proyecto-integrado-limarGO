package benjaminv_isabel.app.proyectolimargo.vistas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import benjaminv_isabel.app.proyectolimargo.Sesion
import benjaminv_isabel.app.proyectolimargo.ViewModelClientes
import benjaminv_isabel.app.proyectolimargo.ViewModelConductores
import benjaminv_isabel.app.proyectolimargo.ViewModelCrud
import benjaminv_isabel.app.proyectolimargo.ViewModelMantenciones
import benjaminv_isabel.app.proyectolimargo.ViewModelPagos
import benjaminv_isabel.app.proyectolimargo.ViewModelVehiculos
import benjaminv_isabel.app.proyectolimargo.ViewModelViajes
import benjaminv_isabel.app.proyectolimargo.serializador.Clientes
import benjaminv_isabel.app.proyectolimargo.serializador.Conductores
import benjaminv_isabel.app.proyectolimargo.serializador.Mantenciones
import benjaminv_isabel.app.proyectolimargo.serializador.Pagos
import benjaminv_isabel.app.proyectolimargo.serializador.Vehiculos
import benjaminv_isabel.app.proyectolimargo.utilidades.CalculoPago
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.parseOrNull
import kotlinx.datetime.todayIn
import java.math.BigDecimal
import java.util.Calendar
import kotlin.time.Clock

// ---------- listas de opciones (editelas a gusto) ----------

private val FRECUENCIAS_CLIENTE = listOf("Frecuente", "Ocasional", "Nuevo")
private val TIPOS_CONDUCTOR = listOf("fijo", "externo")
private val ESTADOS_VEHICULO = listOf("Disponible", "En viaje", "En mantención", "Fuera de servicio")
private val METODOS_PAGO = listOf("Efectivo", "Transferencia", "Tarjeta de débito", "Tarjeta de crédito")
private val ESTADOS_PAGO = listOf("pendiente", "pagado")

//anios para el menu del vehiculo: desde el actual hacia atras hasta 1990.
private fun anosDisponibles(): List<String> {
    val actual = Clock.System.todayIn(TimeZone.currentSystemDefault()).year
    return (actual downTo 1990).map { it.toString() }
}

// ---------- valores automaticos ----------

fun fechaDeHoy(): String = Clock.System.todayIn(TimeZone.currentSystemDefault()).toString()

fun horaActual(): String {
    val ahora = Calendar.getInstance()
    return "%02d:%02d:00".format(ahora.get(Calendar.HOUR_OF_DAY), ahora.get(Calendar.MINUTE))
}

// "2026-11-17" -> "17/11/2026"
fun String.fechaEnEspanol(): String {
    val partes = split("-")
    return if (partes.size == 3) "${partes[2]}/${partes[1]}/${partes[0]}" else this
}

fun LocalDate.enEspanol(): String = toString().fechaEnEspanol()

// Las opciones que representan un registro se escriben "#12 texto"; de ahi se saca el id.
fun String.idOpcion(): Int? =
    if (startsWith("#")) removePrefix("#").substringBefore(" ").toIntOrNull() else null

fun idDeOpcion(valor: String, nombre: String): Int =
    valor.idOpcion() ?: throw IllegalArgumentException("Primero registre un $nombre.")

/** Al editar: busca en las opciones del menu la que corresponde a un id ("#12 ..."). */
fun List<String>.opcionDeId(id: Int): String = firstOrNull { it.idOpcion() == id } ?: ""

// ---------- estilo ----------

/** Fondo con degradado del color de la seccion (encabezados y tarjetas destacadas). */
@Composable
fun Modifier.fondoDegradado(): Modifier {
    val primario = MaterialTheme.colorScheme.primary
    return this.background(
        Brush.horizontalGradient(listOf(primario, lerp(primario, Color.Black, 0.30f))),
        MaterialTheme.shapes.large
    )
}

//publica: tambien la usa el campo de contraseña (vistas/Autenticacion.kt).
@Composable
fun coloresCampo() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = MaterialTheme.colorScheme.primary,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
)

// ---------- componentes visuales reutilizables ----------

@Composable
fun Encabezado(titulo: String, subtitulo: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .fondoDegradado()
            .padding(20.dp)
    ) {
        Text(titulo, style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
    }
}

@Composable
fun TarjetaFormulario(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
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
    error: String = "",
    modifier: Modifier = Modifier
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
        colors = coloresCampo(),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun BotonPrincipal(texto: String, habilitado: Boolean = true, alPresionar: () -> Unit) {
    Button(
        onClick = alPresionar,
        enabled = habilitado,
        shape = MaterialTheme.shapes.medium,
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(texto, style = MaterialTheme.typography.labelLarge)
    }
}

/** Boton con borde (sin relleno), para acciones secundarias como "Ver registros". */
@Composable
fun BotonSecundario(texto: String, alPresionar: () -> Unit) {
    OutlinedButton(
        onClick = alPresionar,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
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
            modifier = Modifier.padding(14.dp)
        )
    }
}

// ---------- campos para elegir en vez de escribir ----------

/** Menu desplegable (con scroll si hay muchas opciones): se toca y se elige. */
@Composable
fun CampoOpciones(
    valor: String,
    alElegir: (String) -> Unit,
    etiqueta: String,
    opciones: List<String>,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            placeholder = { if (opciones.isEmpty()) Text("No hay opciones registradas") },
            trailingIcon = { Text("▼", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary) },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            colors = coloresCampo(),
            modifier = Modifier.fillMaxWidth()
        )

        //capa transparente que recibe el toque y abre el menu.
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(enabled = opciones.isNotEmpty()) { expandido = true }
        )

        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        alElegir(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}

/** Fecha con calendario. El valor se guarda como "AAAA-MM-DD". */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoFecha(valor: String, alCambiar: (String) -> Unit, etiqueta: String, modifier: Modifier = Modifier) {
    var abierto by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = valor.fechaEnEspanol(),
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            trailingIcon = { Text("📅") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            colors = coloresCampo(),
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { abierto = true }
        )
    }

    if (abierto) {
        val inicial = LocalDate.parseOrNull(valor)?.let { it.toEpochDays().toLong() * 86_400_000L }
        val estado = rememberDatePickerState(initialSelectedDateMillis = inicial)

        DatePickerDialog(
            onDismissRequest = { abierto = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { milis ->
                        alCambiar(LocalDate.fromEpochDays((milis / 86_400_000L).toInt()).toString())
                    }
                    abierto = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { abierto = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = estado)
        }
    }
}

/** Hora con reloj. El valor se guarda como "HH:MM:SS". */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoHora(valor: String, alCambiar: (String) -> Unit, etiqueta: String, modifier: Modifier = Modifier) {
    var abierto by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            trailingIcon = { Text("🕒") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            colors = coloresCampo(),
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { abierto = true }
        )
    }

    if (abierto) {
        val partes = valor.split(":")
        val estado = rememberTimePickerState(
            initialHour = partes.getOrNull(0)?.toIntOrNull() ?: 12,
            initialMinute = partes.getOrNull(1)?.toIntOrNull() ?: 0,
            is24Hour = true
        )

        AlertDialog(
            onDismissRequest = { abierto = false },
            confirmButton = {
                TextButton(onClick = {
                    alCambiar("%02d:%02d:00".format(estado.hour, estado.minute))
                    abierto = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { abierto = false }) { Text("Cancelar") }
            },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(state = estado)
                }
            }
        )
    }
}

// ---------- definicion de los campos del formulario ----------

enum class TipoCampo { TEXTO, OPCIONES, FECHA, HORA }

/** mitad = true: el campo ocupa media fila (dos campos "mitad" seguidos van lado a lado). */
class CampoForm(
    val clave: String,
    val etiqueta: String,
    val ejemplo: String = "",
    val tipo: TipoCampo = TipoCampo.TEXTO,
    val opciones: List<String>? = null,
    val mitad: Boolean = false
) {
    /** Valor que trae el campo antes de que el usuario toque algo. */
    fun valorInicial(): String = when (tipo) {
        TipoCampo.TEXTO -> ""
        TipoCampo.OPCIONES -> opciones?.firstOrNull() ?: ""
        TipoCampo.FECHA -> fechaDeHoy()
        TipoCampo.HORA -> horaActual()
    }
}

fun campoOpciones(clave: String, etiqueta: String, opciones: List<String>, mitad: Boolean = false) =
    CampoForm(clave, etiqueta, tipo = TipoCampo.OPCIONES, opciones = opciones, mitad = mitad)

fun campoFecha(clave: String, etiqueta: String, mitad: Boolean = false) =
    CampoForm(clave, etiqueta, tipo = TipoCampo.FECHA, mitad = mitad)

fun campoHora(clave: String, etiqueta: String, mitad: Boolean = false) =
    CampoForm(clave, etiqueta, tipo = TipoCampo.HORA, mitad = mitad)

/** Junta de a dos los campos "mitad" consecutivos para mostrarlos lado a lado. */
fun agruparCampos(campos: List<CampoForm>): List<List<CampoForm>> {
    val filas = mutableListOf<List<CampoForm>>()
    var i = 0
    while (i < campos.size) {
        val actual = campos[i]
        val siguiente = campos.getOrNull(i + 1)

        if (actual.mitad && siguiente != null && siguiente.mitad) {
            filas.add(listOf(actual, siguiente))
            i += 2
        } else {
            filas.add(listOf(actual))
            i += 1
        }
    }
    return filas
}

@Composable
private fun CampoDeFormulario(
    campo: CampoForm,
    valor: String,
    cambiar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    when (campo.tipo) {
        TipoCampo.TEXTO -> CampoTexto(valor, cambiar, campo.etiqueta, campo.ejemplo, modifier = modifier)
        TipoCampo.OPCIONES -> CampoOpciones(valor, cambiar, campo.etiqueta, campo.opciones ?: emptyList(), modifier)
        TipoCampo.FECHA -> CampoFecha(valor, cambiar, campo.etiqueta, modifier)
        TipoCampo.HORA -> CampoHora(valor, cambiar, campo.etiqueta, modifier)
    }
}

// ---------- ayudas para leer y validar el formulario ----------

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

// ---------- pantalla generica: pantalla para REGISTRAR (o EDITAR) + pantalla con la LISTA ----------

/**
 * aFormulario: convierte un registro en los valores del formulario, para poder EDITARLO.
 * Si una pantalla no lo define, sus registros no tienen boton "Editar".
 * Puede incluir claves extra que no son campos visibles (ej: "estado") para conservarlas al guardar.
 */
@Composable
fun <T : Any> PantallaCrud(
    titulo: String,
    vm: ViewModelCrud<T>,
    campos: List<CampoForm>,
    construir: (Map<String, String>) -> T,
    resumen: (T) -> Pair<String, String>,
    modifier: Modifier = Modifier,
    buscarPor: ((T) -> String)? = null,
    textoBusqueda: String = "Buscar...",
    extraFormulario: (@Composable ColumnScope.(Map<String, String>) -> Unit)? = null,
    aFormulario: ((T) -> Map<String, String>)? = null
) {
    val valores = remember { mutableStateMapOf<String, String>() }
    var errorForm by remember { mutableStateOf("") }
    var porBorrar by remember { mutableStateOf<T?>(null) }
    var busqueda by remember { mutableStateOf("") }
    //el registro que se esta editando (null = se esta creando uno nuevo).
    var editando by remember { mutableStateOf<T?>(null) }

    //permisos segun el rol: lectura (solo ve), escritura (ve, agrega y edita), admin (todo).
    val puedeCrear = Sesion.puedeEscribir
    val puedeBorrar = Sesion.puedeEliminar
    val puedeEditar = puedeCrear && aFormulario != null

    //false = pantalla para REGISTRAR; true = pantalla con la LISTA de registros.
    var verLista by rememberSaveable { mutableStateOf(false) }
    //quien no puede registrar (rol lectura) entra directo a la lista.
    val mostrarLista = verLista || !puedeCrear || campos.isEmpty()

    fun cancelarEdicion() {
        editando = null
        valores.clear()
        errorForm = ""
    }

    //el boton atras del celular vuelve de la lista al formulario.
    BackHandler(enabled = verLista && puedeCrear) {
        vm.limpiarMensaje()
        verLista = false
    }
    //y, si se esta editando, cancela la edicion.
    BackHandler(enabled = editando != null) {
        vm.limpiarMensaje()
        cancelarEdicion()
    }

    //valores actuales del formulario (lo elegido o el valor por defecto de cada campo).
    val datosActuales = campos.associate { it.clave to (valores[it.clave] ?: it.valorInicial()) }

    //cada vez que se entra a la pantalla se vuelve a pedir la lista a la API.
    LaunchedEffect(Unit) { vm.cargar() }

    val filtro = busqueda.trim()
    val visibles = if (buscarPor != null && filtro.isNotEmpty()) {
        vm.items.filter { buscarPor(it).contains(filtro, ignoreCase = true) }
    } else {
        vm.items
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!mostrarLista) {
            // ================= PANTALLA PARA REGISTRAR / EDITAR =================
            item {
                Encabezado(
                    titulo,
                    if (editando != null) "Modifique los datos y presione Guardar cambios"
                    else "Complete los datos y presione Guardar"
                )
            }

            item {
                TarjetaFormulario(if (editando != null) "Editar registro" else "Nuevo registro") {
                    agruparCampos(campos).forEach { fila ->
                        if (fila.size == 2) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                fila.forEach { campo ->
                                    CampoDeFormulario(
                                        campo = campo,
                                        valor = valores[campo.clave] ?: campo.valorInicial(),
                                        cambiar = { valores[campo.clave] = it },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        } else {
                            val campo = fila[0]
                            CampoDeFormulario(
                                campo = campo,
                                valor = valores[campo.clave] ?: campo.valorInicial(),
                                cambiar = { valores[campo.clave] = it }
                            )
                        }
                    }

                    extraFormulario?.invoke(this, datosActuales)

                    if (errorForm.isNotEmpty()) {
                        Text(errorForm, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }

                    BotonPrincipal(
                        texto = if (editando != null) "Guardar cambios" else "Guardar",
                        habilitado = !vm.cargando
                    ) {
                        try {
                            //valores elegidos + los que traen los campos por defecto (+ claves extra al editar).
                            val datos = valores.toMap() +
                                    campos.associate { it.clave to (valores[it.clave] ?: it.valorInicial()) }
                            val nuevo = construir(datos)
                            errorForm = ""

                            val registro = editando
                            if (registro != null) {
                                val id = vm.idDe(registro)
                                if (id != null) {
                                    vm.actualizar(id, nuevo) {
                                        cancelarEdicion()
                                        verLista = true
                                    }
                                }
                            } else {
                                vm.crear(nuevo) { valores.clear() }
                            }
                        } catch (err: IllegalArgumentException) {
                            errorForm = err.message ?: "Revise los datos."
                        }
                    }

                    if (editando != null) {
                        BotonSecundario("Cancelar edición") {
                            vm.limpiarMensaje()
                            cancelarEdicion()
                        }
                    }
                }
            }

            if (vm.cargando) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            }

            vm.mensaje?.let { texto -> item { Aviso(texto) } }

            item {
                BotonSecundario("Ver registros (${vm.items.size}) >") {
                    vm.limpiarMensaje()
                    cancelarEdicion()
                    verLista = true
                }
            }
        } else {
            // ================= PANTALLA CON LA LISTA =================
            item { Encabezado("$titulo · registros", "${visibles.size} registros") }

            if (puedeCrear && campos.isNotEmpty()) {
                item {
                    BotonPrincipal("+ Registrar nuevo") {
                        vm.limpiarMensaje()
                        cancelarEdicion()
                        verLista = false
                    }
                }
            }

            if (!puedeCrear) {
                item { Aviso("Modo solo lectura: su usuario puede ver la información, pero no agregar, editar ni eliminar registros.") }
            } else if (!puedeBorrar) {
                item { Aviso("Su usuario puede agregar y editar registros, pero no eliminarlos.") }
            }

            if (vm.cargando) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            }

            vm.mensaje?.let { texto -> item { Aviso(texto) } }

            //buscador (equivale a la caja "Buscar ... Go" de la web).
            if (buscarPor != null) {
                item { CampoTexto(busqueda, { busqueda = it }, textoBusqueda) }
            }

            if (!vm.cargando && visibles.isEmpty()) {
                item {
                    Text(
                        text = if (filtro.isNotEmpty()) "No hay resultados para la búsqueda." else "Todavía no hay registros.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(visibles) { registro ->
                val (principal, detalle) = resumen(registro)

                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                        //franja de color a la izquierda.
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.primary)
                        )

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            //circulo con el id del registro.
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${vm.idDe(registro) ?: "-"}",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = principal,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = detalle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                //Editar: escritura y admin. Eliminar: solo admin.
                                if (puedeEditar || puedeBorrar) {
                                    Row {
                                        if (puedeEditar) {
                                            TextButton(onClick = {
                                                vm.limpiarMensaje()
                                                valores.clear()
                                                aFormulario?.invoke(registro)?.let { valores.putAll(it) }
                                                errorForm = ""
                                                editando = registro
                                                verLista = false
                                            }) {
                                                Text("Editar")
                                            }
                                        }
                                        if (puedeBorrar) {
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
                        }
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

// ---------- las pantallas ----------

@Composable
fun VistaClientes(modifier: Modifier = Modifier, vm: ViewModelClientes = viewModel()) {
    PantallaCrud(
        titulo = "Clientes",
        vm = vm,
        campos = listOf(
            CampoForm("nombre", "Nombre"),
            CampoForm("telefono", "Teléfono", "EJ: +56912345678", mitad = true),
            campoOpciones("frecuencia", "Frecuencia", FRECUENCIAS_CLIENTE, mitad = true),
            CampoForm("direccion", "Dirección")
        ),
        construir = { v ->
            Clientes(
                nombre = v.texto("nombre", "Nombre"),
                telefono = v.texto("telefono", "Teléfono"),
                direccion = v.texto("direccion", "Dirección"),
                frecuencia = v.texto("frecuencia", "Frecuencia"),
                //al editar se conserva la fecha de registro original.
                fechaRegistro = v["fechaRegistro"]?.takeIf { it.isNotBlank() } ?: "${fechaDeHoy()}T00:00:00"
            )
        },
        aFormulario = { c ->
            mapOf(
                "nombre" to c.nombre,
                "telefono" to c.telefono,
                "direccion" to c.direccion,
                "frecuencia" to c.frecuencia,
                "fechaRegistro" to (c.fechaRegistro ?: "")
            )
        },
        resumen = { it.nombre to "${it.telefono} · ${it.direccion} · ${it.frecuencia}" },
        buscarPor = { it.nombre },
        textoBusqueda = "Buscar cliente por nombre...",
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
            CampoForm("rut", "RUT", "EJ: 12345678-9", mitad = true),
            CampoForm("telefono", "Teléfono", "EJ: +56912345678", mitad = true),
            campoOpciones("tipo", "Tipo de conductor", TIPOS_CONDUCTOR)
        ),
        construir = { v ->
            Conductores(
                nombre = v.texto("nombre", "Nombre"),
                rut = v.texto("rut", "RUT"),
                telefono = v.texto("telefono", "Teléfono"),
                tipo = v.texto("tipo", "Tipo de conductor"),
                //al editar se conserva si estaba activo o no.
                activo = v["activo"]?.toBooleanStrictOrNull() ?: true
            )
        },
        aFormulario = { c ->
            mapOf(
                "nombre" to c.nombre,
                "rut" to c.rut,
                "telefono" to c.telefono,
                "tipo" to c.tipo,
                "activo" to c.activo.toString()
            )
        },
        resumen = { it.nombre to "${it.rut} · ${it.telefono} · ${it.tipo} · ${if (it.activo) "Activo" else "Inactivo"}" },
        buscarPor = { it.nombre },
        textoBusqueda = "Buscar conductor por nombre...",
        modifier = modifier
    )
}

@Composable
fun VistaVehiculos(modifier: Modifier = Modifier, vm: ViewModelVehiculos = viewModel()) {
    PantallaCrud(
        titulo = "Vehículos",
        vm = vm,
        campos = listOf(
            CampoForm("marca", "Marca", mitad = true),
            CampoForm("modelo", "Modelo", mitad = true),
            campoOpciones("anio", "Año", anosDisponibles(), mitad = true),
            CampoForm("patente", "Patente", "EJ: ABCD12", mitad = true),
            CampoForm("kmActual", "Km actuales", "EJ: 45000", mitad = true),
            campoOpciones("estado", "Estado", ESTADOS_VEHICULO, mitad = true)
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
        aFormulario = { x ->
            mapOf(
                "marca" to x.marca,
                "modelo" to x.modelo,
                "anio" to x.anio.toString(),
                "patente" to x.patente,
                "kmActual" to x.kmActual.toPlainString(),
                "estado" to x.estado
            )
        },
        resumen = {
            "${it.marca} ${it.modelo} (${it.anio})" to "${it.patente} · ${it.kmActual} km · ${it.estado}"
        },
        buscarPor = { it.patente },
        textoBusqueda = "Buscar vehículo por patente...",
        modifier = modifier
    )
}

@Composable
fun VistaMantenciones(
    modifier: Modifier = Modifier,
    vm: ViewModelMantenciones = viewModel(),
    vehiculos: ViewModelVehiculos = viewModel()
) {
    LaunchedEffect(Unit) { vehiculos.cargar() }

    val opcionesVehiculo = vehiculos.items.map {
        "#${it.id ?: 0} ${it.patente} · ${it.marca} ${it.modelo}"
    }

    PantallaCrud(
        titulo = "Mantenciones",
        vm = vm,
        campos = listOf(
            campoOpciones("vehiculo", "Vehículo", opcionesVehiculo),
            campoFecha("fecha", "Fecha", mitad = true),
            CampoForm("kmMantencion", "Km de la mantención", "EJ: 45000", mitad = true),
            CampoForm("piezasCambiadas", "Piezas cambiadas", "EJ: Filtro de aceite"),
            CampoForm("observaciones", "Observaciones")
        ),
        construir = { v ->
            Mantenciones(
                observaciones = (v["observaciones"] ?: "").trim(),
                piezasCambiadas = v.texto("piezasCambiadas", "Piezas cambiadas"),
                fecha = LocalDate.parseOrNull(v.texto("fecha", "Fecha"))
                    ?: throw IllegalArgumentException("Elija una fecha válida."),
                kmMantencion = v.decimal("kmMantencion", "Kilómetros de la mantención"),
                vehiculosId = idDeOpcion(v["vehiculo"] ?: "", "vehículo")
            )
        },
        aFormulario = { m ->
            mapOf(
                "vehiculo" to opcionesVehiculo.opcionDeId(m.vehiculosId),
                "fecha" to m.fecha.toString(),
                "kmMantencion" to m.kmMantencion.toPlainString(),
                "piezasCambiadas" to m.piezasCambiadas,
                "observaciones" to m.observaciones
            )
        },
        resumen = {
            "Vehículo ${it.vehiculosId} · ${it.fecha.enEspanol()}" to "${it.kmMantencion} km · ${it.piezasCambiadas}"
        },
        buscarPor = { it.vehiculosId.toString() },
        textoBusqueda = "Buscar mantención por ID de vehículo...",
        modifier = modifier
    )
}

@Composable
fun VistaPagos(
    modifier: Modifier = Modifier,
    vm: ViewModelPagos = viewModel(),
    viajes: ViewModelViajes = viewModel()
) {
    LaunchedEffect(Unit) { viajes.cargar() }

    val opcionesViaje = viajes.items.map {
        "#${it.id ?: 0} ${it.destino} · ${it.fecha.enEspanol()} · ${CalculoPago.formatear(it.costo)}"
    }

    PantallaCrud(
        titulo = "Pagos",
        vm = vm,
        campos = listOf(
            campoOpciones("viaje", "Viaje", opcionesViaje),
            CampoForm("monto", "Monto", "EJ: 11250", mitad = true),
            campoFecha("fechaPago", "Fecha de pago", mitad = true),
            campoOpciones("metodo", "Método de pago", METODOS_PAGO, mitad = true),
            campoOpciones("estado", "Estado del pago", ESTADOS_PAGO, mitad = true)
        ),
        construir = { v ->
            Pagos(
                fechaPago = LocalDate.parseOrNull(v.texto("fechaPago", "Fecha de pago"))
                    ?: throw IllegalArgumentException("Elija una fecha válida."),
                viajesId = idDeOpcion(v["viaje"] ?: "", "viaje"),
                metodo = v.texto("metodo", "Método de pago"),
                monto = v.decimal("monto", "Monto"),
                estado = v.texto("estado", "Estado del pago")
            )
        },
        aFormulario = { p ->
            mapOf(
                "viaje" to opcionesViaje.opcionDeId(p.viajesId),
                "monto" to p.monto.toPlainString(),
                "fechaPago" to p.fechaPago.toString(),
                "metodo" to p.metodo,
                "estado" to (p.estado ?: ESTADOS_PAGO.first())
            )
        },
        resumen = {
            "Viaje ${it.viajesId} · ${CalculoPago.formatear(it.monto)}" to
                    "${it.metodo} · ${it.fechaPago.enEspanol()} · ${it.estado ?: "-"}"
        },
        buscarPor = { it.viajesId.toString() },
        textoBusqueda = "Buscar pago por ID de viaje...",
        modifier = modifier
    )
}