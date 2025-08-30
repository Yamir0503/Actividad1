package com.example.actividad1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.actividad1.ui.theme.Actividad1Theme
import java.text.SimpleDateFormat
import java.util.*

// Modelo de datos
data class Transaccion(
    val id: String = UUID.randomUUID().toString(),
    val titulo: String,
    val cantidad: Double,
    val tipo: TipoTransaccion,
    val fecha: Date,
    val descripcion: String = ""
)

enum class TipoTransaccion {
    INGRESO, GASTO
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Actividad1Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AplicacionGastosIngresos()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AplicacionGastosIngresos() {
    var transacciones by remember { mutableStateOf(obtenerTransaccionesMuestra()) }
    var mostrarDialogoAgregar by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopAppBar(
            title = {
                Text(
                    "Control de Gastos e Ingresos",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            actions = {
                IconButton(onClick = { mostrarDialogoAgregar = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar")
                }
            }
        )

        PestañaTransacciones(transacciones)
    }

    if (mostrarDialogoAgregar) {
        DialogoAgregarTransaccion(
            alDescartar = { mostrarDialogoAgregar = false },
            alConfirmar = { nuevaTransaccion ->
                transacciones = transacciones + nuevaTransaccion
                mostrarDialogoAgregar = false
            }
        )
    }
}

@Composable
fun PestañaTransacciones(transacciones: List<Transaccion>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(transacciones) { transaccion ->
            TarjetaTransaccion(transaccion)
        }
    }
}

@Composable
fun TarjetaTransaccion(transaccion: Transaccion) {
    val colorTexto = when (transaccion.tipo) {
        TipoTransaccion.INGRESO -> Color(0xFF0745F8)
        TipoTransaccion.GASTO -> Color(0xFFD32F2F)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = transaccion.titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = formatearFechaHora(transaccion.fecha),
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Text(
                text = "${if (transaccion.tipo == TipoTransaccion.GASTO) "-" else "+"} S/ ${String.format("%.2f", transaccion.cantidad)}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = colorTexto
            )
        }
    }
}

@Composable
fun DialogoAgregarTransaccion(
    alDescartar: () -> Unit,
    alConfirmar: (Transaccion) -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var tipoSeleccionado by remember { mutableStateOf(TipoTransaccion.GASTO) }

    AlertDialog(
        onDismissRequest = alDescartar,
        title = { Text("Agregar Transacción") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = cantidad,
                    onValueChange = { cantidad = it },
                    label = { Text("Cantidad") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = fecha,
                    onValueChange = { fecha = it },
                    label = { Text("Fecha (dd/MM/yyyy)") },
                    placeholder = { Text("01/12/2024") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = hora,
                    onValueChange = { hora = it },
                    label = { Text("Hora (HH:mm)") },
                    placeholder = { Text("14:30") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    FilterChip(
                        onClick = { tipoSeleccionado = TipoTransaccion.INGRESO },
                        label = { Text("Ingreso") },
                        selected = tipoSeleccionado == TipoTransaccion.INGRESO
                    )
                    FilterChip(
                        onClick = { tipoSeleccionado = TipoTransaccion.GASTO },
                        label = { Text("Gasto") },
                        selected = tipoSeleccionado == TipoTransaccion.GASTO
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (titulo.isNotBlank() && cantidad.isNotBlank() && fecha.isNotBlank() && hora.isNotBlank()) {
                        val fechaHoraCompleta = "$fecha $hora"
                        val fechaParseada = try {
                            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).parse(fechaHoraCompleta) ?: Date()
                        } catch (e: Exception) {
                            Date()
                        }

                        val transaccion = Transaccion(
                            titulo = titulo,
                            cantidad = cantidad.toDoubleOrNull() ?: 0.0,
                            tipo = tipoSeleccionado,
                            fecha = fechaParseada
                        )
                        alConfirmar(transaccion)
                    }
                }
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = alDescartar) {
                Text("Cancelar")
            }
        }
    )
}

// Funciones auxiliares
fun formatearFechaHora(fecha: Date): String {
    val formateador = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return formateador.format(fecha)
}

fun obtenerTransaccionesMuestra(): List<Transaccion> {
    val formatoFechaHora = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return listOf(
        Transaccion(
            titulo = "Propina",
            cantidad = 1000.0,
            tipo = TipoTransaccion.INGRESO,
            fecha = formatoFechaHora.parse("15/08/2025 07:00") ?: Date()
        ),
        Transaccion(
            titulo = "Apuestas",
            cantidad = 250.0,
            tipo = TipoTransaccion.GASTO,
            fecha = formatoFechaHora.parse("19/08/2025 14:30") ?: Date()
        ),
        Transaccion(
            titulo = "Pago de David",
            cantidad = 500.0,
            tipo = TipoTransaccion.INGRESO,
            fecha = formatoFechaHora.parse("20/08/2025 16:45") ?: Date()
        ),
        Transaccion(
            titulo = "Salida con Amigos",
            cantidad = 180.0,
            tipo = TipoTransaccion.GASTO,
            fecha = formatoFechaHora.parse("23/08/2025 23:15") ?: Date()
        ),
        Transaccion(
            titulo = "Regalo para mi mamá",
            cantidad = 320.0,
            tipo = TipoTransaccion.GASTO,
            fecha = formatoFechaHora.parse("28/08/2025 19:20") ?: Date()
        )
    )
}

@Preview(showBackground = true)
@Composable
fun VistaPreviaDefecto() {
    Actividad1Theme {
        AplicacionGastosIngresos()
    }
}
