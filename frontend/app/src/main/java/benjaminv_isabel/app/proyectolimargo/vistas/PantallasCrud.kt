package benjaminv_isabel.app.proyectolimargo.vistas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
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
private val ESTADOS_VEHICULO = listOf("Disponible", "En viaje", "En mantención", "Fuera de servicio")
private val METODOS_PAGO = listOf("Efectivo", "Transferencia", "Tarjeta de débito", "Tarjeta de crédito")
private val ESTADOS_PAGO = listOf("Pendiente", "Pagado")

// ---------- valores automaticos ----------

fun fechaDeHoy(): String = Clock.System.todayIn(TimeZone.currentSystemDefault()).toString()

fun horaActual(): String {
    val ahora = Calendar.getInstance()
    return "%02d:%02d:00".format(ahora.get(Calendar.HOUR_OF_DAY), ahora.get(Calendar.MINUTE))
}

// Las opciones que representan un registro se escriben "#12 texto"; de ahi se saca el id.
fun String.idOpcion(): Int? =
    if (startsWith("#")) removePrefix("#").substringBefore(" ").toIntOrNull() else null

fun idDeOpcion(valor: String, nombre: String): Int =
    valor.idOpcion() ?: throw IllegalArgumentException("Primero registre un $nombre.")

// ---------- componentes visuales reutilizables ----------

@Composable
fun Encabezado(titulo: String, subtitulo: String) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(titulo, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimary)
            Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary)
        }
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

// ---------- campos para elegir en vez de escribir ----------

/** Menu desplegable: se toca y se elige una opcion. */
@Composable
fun CampoOpciones(
    valor: String,
    alElegir: (String) -> Unit,
    etiqueta: String,
    opciones: List<String>
) {
    var expandido by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            placeholder = { if (opciones.isEmpty()) Text("No hay opciones registradas") },
            trailingIcon = { Text("▼", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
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
fun CampoFecha(valor: String, alCambiar: (String) -> Unit, etiqueta: String) {
    var abierto by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            trailingIcon = { Text("📅") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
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
fun CampoHora(valor: String, alCambiar: (String) -> Unit, etiqueta: String) {
    var abierto by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            trailingIcon = { Text("🕒") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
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

class CampoForm(
    val clave: String,
    val etiqueta: String,
    val ejemplo: String = "",
    val tipo: TipoCampo = TipoCampo.TEXTO,
    val opciones: List<String>? = null
) {
    /** Valor que trae el campo antes de que el usuario toque algo. */
    fun valorInicial(): String = when (tipo) {
        TipoCampo.TEXTO -> ""
        TipoCampo.OPCIONES -> opciones?.firstOrNull() ?: ""
        TipoCampo.FECHA -> fechaDeHoy()
        TipoCampo.HORA -> horaActual()
    }
}

fun campoOpciones(clave: String, etiqueta: String, opciones: List<String>) =
    CampoForm(clave, etiqueta, tipo = TipoCampo.OPCIONES, opciones = opciones)

fun campoFecha(clave: String, etiqueta: String) =
    CampoForm(clave, etiqueta, tipo = TipoCampo.FECHA)

fun campoHora(clave: String, etiqueta: String) =
    CampoForm(clave, etiqueta, tipo = TipoCampo.HORA)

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

// ---------- pantalla generica: (boton registrar) + formulario + buscador + lista ----------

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
    alRegistrar: (() -> Unit)? = null,
    textoRegistrar: String = "Registrar nuevo >"
) {
    val valores = remember { mutableStateMapOf<String, String>() }
    var errorForm by remember { mutableStateOf("") }
    var porBorrar by remember { mutableStateOf<T?>(null) }
    var busqueda by remember { mutableStateOf("") }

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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Encabezado(titulo, "${visibles.size} registros") }

        //boton que lleva a otro formulario (se usa en la lista de viajes).
        if (alRegistrar != null) {
            item { BotonPrincipal(textoRegistrar) { alRegistrar() } }
        }

        //formulario de registro (si la pantalla lo tiene).
        if (campos.isNotEmpty()) {
            item {
                TarjetaFormulario("Nuevo registro") {
                    campos.forEach { campo ->
                        val valor = valores[campo.clave] ?: campo.valorInicial()
                        val cambiar: (String) -> Unit = { valores[campo.clave] = it }

                        when (campo.tipo) {
                            TipoCampo.TEXTO -> CampoTexto(valor, cambiar, campo.etiqueta, campo.ejemplo)
                            TipoCampo.OPCIONES -> CampoOpciones(valor, cambiar, campo.etiqueta, campo.opciones ?: emptyList())
                            TipoCampo.FECHA -> CampoFecha(valor, cambiar, campo.etiqueta)
                            TipoCampo.HORA -> CampoHora(valor, cambiar, campo.etiqueta)
                        }
                    }

                    if (errorForm.isNotEmpty()) {
                        Text(errorForm, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }

                    BotonPrincipal("Guardar", habilitado = !vm.cargando) {
                        try {
                            //se juntan los valores elegidos con los que traen los campos por defecto.
                            val datos = campos.associate { it.clave to (valores[it.clave] ?: it.valorInicial()) }
                            val nuevo = construir(datos)
                            errorForm = ""
                            vm.crear(nuevo) { valores.clear() }
                        } catch (err: IllegalArgumentException) {
                            errorForm = err.message ?: "Revise los datos."
                        }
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

// ---------- las pantallas ----------

@Composable
fun VistaClientes(modifier: Modifier = Modifier, vm: ViewModelClientes = viewModel()) {
    PantallaCrud(
        titulo = "Clientes",
        vm = vm,
        campos = listOf(
            CampoForm("nombre", "Nombre"),
            CampoForm("telefono", "Teléfono", "EJ: +56912345678"),
            CampoForm("direccion", "Dirección"),
            campoOpciones("frecuencia", "Frecuencia", FRECUENCIAS_CLIENTE)
        ),
        construir = { v ->
            Clientes(
                nombre = v.texto("nombre", "Nombre"),
                telefono = v.texto("telefono", "Teléfono"),
                direccion = v.texto("direccion", "Dirección"),
                frecuencia = v.texto("frecuencia", "Frecuencia"),
                fechaRegistro = "${fechaDeHoy()}T00:00:00"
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
            CampoForm("marca", "Marca"),
            CampoForm("modelo", "Modelo"),
            CampoForm("anio", "Año", "EJ: 2020"),
            CampoForm("patente", "Patente", "EJ: ABCD12"),
            CampoForm("kmActual", "Kilómetros actuales", "EJ: 45000"),
            campoOpciones("estado", "Estado", ESTADOS_VEHICULO)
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
            campoFecha("fecha", "Fecha de la mantención"),
            CampoForm("kmMantencion", "Kilómetros de la mantención", "EJ: 45000"),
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
        resumen = {
            "Vehículo ${it.vehiculosId} · ${it.fecha}" to "${it.kmMantencion} km · ${it.piezasCambiadas}"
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
        "#${it.id ?: 0} ${it.destino} · ${it.fecha} · ${CalculoPago.formatear(it.costo)}"
    }

    PantallaCrud(
        titulo = "Pagos",
        vm = vm,
        campos = listOf(
            campoOpciones("viaje", "Viaje", opcionesViaje),
            CampoForm("monto", "Monto", "EJ: 11250"),
            campoFecha("fechaPago", "Fecha de pago"),
            campoOpciones("metodo", "Método de pago", METODOS_PAGO),
            campoOpciones("estado", "Estado del pago", ESTADOS_PAGO)
        ),
        construir = { v ->
            Pagos(
                fechaPago = LocalDate.parseOrNull(v.texto("fechaPago", "Fecha de pago"))
                    ?: throw IllegalArgumentException("Elija una fecha válida."),
                viajesId = idDeOpcion(v["viaje"] ?: "", "viaje"),
                metodo = v.texto("metodo", "Método de pago"),
                monto = v.entero("monto", "Monto"),
                estado = v.texto("estado", "Estado del pago")
            )
        },
        resumen = {
            "Viaje ${it.viajesId} · ${CalculoPago.formatear(BigDecimal(it.monto))}" to
                    "${it.metodo} · ${it.fechaPago} · ${it.estado ?: "-"}"
        },
        buscarPor = { it.viajesId.toString() },
        textoBusqueda = "Buscar pago por ID de viaje...",
        modifier = modifier
    )
}

/** Lista de viajes (como la tabla de la web). El boton "Registrar viaje" abre el formulario. */
@Composable
fun ListaViajes(
    alRegistrar: () -> Unit,
    modifier: Modifier = Modifier,
    vm: ViewModelViajes = viewModel()
) {
    PantallaCrud(
        titulo = "Viajes",
        vm = vm,
        campos = emptyList(),
        construir = { throw IllegalStateException("Los viajes se registran desde el formulario.") },
        resumen = {
            "${it.destino} · ${it.fecha}" to
                    "Cliente ${it.clientesId} · Conductor ${it.conductoresId} · Vehículo ${it.vehiculosId}\n" +
                    "${it.hora} · ${it.kmIda} + ${it.kmVuelta} km · ${CalculoPago.formatear(it.costo)} · ${it.estado ?: "-"}"
        },
        buscarPor = { it.destino },
        textoBusqueda = "Buscar viaje por destino...",
        alRegistrar = alRegistrar,
        textoRegistrar = "Registrar viaje >",
        modifier = modifier
    )
}