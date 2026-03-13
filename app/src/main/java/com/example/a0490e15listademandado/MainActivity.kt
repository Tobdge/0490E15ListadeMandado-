package com.example.a0490e15listademandado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a0490e15listademandado.ui.theme._0490E15ListaDeMandadoTheme

// ─── Modelo ────────────────────────────────────────────────────────────────

enum class Categoria(val label: String) {
    ABARROTES("Abarrotes"),
    LIMPIEZA("Limpieza"),
    ART_PERSONALES("Art. personales"),
    FARMACIA("Farmacia")
}

data class Articulo(
    val id: Int,
    val nombre: String,
    val categoria: Categoria,
    var enLista: Boolean = false,      // marcado en vista principal (quiero comprarlo)
    var conseguido: Boolean = false    // marcado en vista filtrada (ya lo conseguí)
)

// ─── Colores ────────────────────────────────────────────────────────────────

val Verde = Color(0xFF2ECC71)
val Azul = Color(0xFF2563EB)
val GrisBoton = Color(0xFFD1D5DB)
val GrisTexto = Color(0xFF374151)

// ─── Pantallas ──────────────────────────────────────────────────────────────

enum class Pantalla { PRINCIPAL, ANADIR, FILTRADA }

// ─── Activity ───────────────────────────────────────────────────────────────

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            _0490E15ListaDeMandadoTheme {
                ListaMandadoApp()
            }
        }
    }
}

@Composable
fun ListaMandadoApp() {
    var pantalla by remember { mutableStateOf(Pantalla.PRINCIPAL) }
    var categoriaActual by remember { mutableStateOf(Categoria.ABARROTES) }

    // Estado central de artículos (mutable list observada por Compose)
    val articulos = remember {
        mutableStateListOf(
            Articulo(1, "Sopa", Categoria.ABARROTES, enLista = true),
            Articulo(2, "Carne", Categoria.ABARROTES, enLista = true),
            Articulo(3, "Zanahoria", Categoria.ABARROTES),
            Articulo(4, "Tomate", Categoria.ABARROTES),
            Articulo(5, "Brócoli", Categoria.ABARROTES),
            Articulo(6, "Jabón", Categoria.LIMPIEZA),
            Articulo(7, "Detergente", Categoria.LIMPIEZA),
            Articulo(8, "Perfume", Categoria.ART_PERSONALES),
            Articulo(9, "Medicamento", Categoria.FARMACIA),
        )
    }

    var nextId by remember { mutableIntStateOf(10) }

    when (pantalla) {
        Pantalla.PRINCIPAL -> PantallaPrincipal(
            articulos = articulos,
            categoriaActual = categoriaActual,
            onCategoriaChange = { categoriaActual = it },
            onToggleEnLista = { id ->
                val idx = articulos.indexOfFirst { it.id == id }
                if (idx >= 0) articulos[idx] = articulos[idx].copy(enLista = !articulos[idx].enLista)
            },
            onEliminarArticulo = { id -> articulos.removeAll { it.id == id } },
            onAnadir = { pantalla = Pantalla.ANADIR },
            onFiltrar = { pantalla = Pantalla.FILTRADA }
        )

        Pantalla.ANADIR -> PantallaAnadir(
            categoriaPreseleccionada = categoriaActual,
            onGuardar = { nombre, cat ->
                articulos.add(Articulo(nextId++, nombre, cat))
                pantalla = Pantalla.PRINCIPAL
            },
            onCancelar = { pantalla = Pantalla.PRINCIPAL }
        )

        Pantalla.FILTRADA -> PantallaFiltrada(
            articulos = articulos,
            onToggleConseguido = { id ->
                val idx = articulos.indexOfFirst { it.id == id }
                if (idx >= 0) articulos[idx] = articulos[idx].copy(conseguido = !articulos[idx].conseguido)
            },
            onBorrarDeLista = {
                // Quita de lista activa pero el artículo sigue en el catálogo principal
                val indices = articulos.indices.filter { articulos[it].enLista }
                indices.forEach { idx ->
                    articulos[idx] = articulos[idx].copy(enLista = false, conseguido = false)
                }
            },
            onRegresar = { pantalla = Pantalla.PRINCIPAL }
        )
    }
}

// ─── Pantalla Principal ─────────────────────────────────────────────────────

@Composable
fun PantallaPrincipal(
    articulos: List<Articulo>,
    categoriaActual: Categoria,
    onCategoriaChange: (Categoria) -> Unit,
    onToggleEnLista: (Int) -> Unit,
    onEliminarArticulo: (Int) -> Unit,
    onAnadir: () -> Unit,
    onFiltrar: () -> Unit
) {
    val articulosCategoria = articulos.filter { it.categoria == categoriaActual }

    Scaffold(
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(24.dp))

            // Título
            Text(
                text = "LISTA DE MANDADO",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(16.dp))

            // Tabs de categorías
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                items(Categoria.entries) { cat ->
                    val seleccionado = cat == categoriaActual
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .padding(bottom = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TextButton(
                            onClick = { onCategoriaChange(cat) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = cat.label,
                                fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal,
                                color = GrisTexto,
                                fontSize = 15.sp
                            )
                        }
                        if (seleccionado) {
                            Divider(
                                color = GrisTexto,
                                thickness = 2.dp,
                                modifier = Modifier.width(cat.label.length.dp * 6)
                            )
                        }
                    }
                }
            }

            Divider(color = Color.LightGray, thickness = 1.dp)
            Spacer(Modifier.height(16.dp))

            // Lista de artículos
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(articulosCategoria, key = { it.id }) { articulo ->
                    ArticuloRowPrincipal(
                        articulo = articulo,
                        onToggle = { onToggleEnLista(articulo.id) },
                        onEliminar = { onEliminarArticulo(articulo.id) }
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }

            // Botones inferiores
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = onAnadir,
                    colors = ButtonDefaults.buttonColors(containerColor = Verde),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("+ AÑADIR", fontWeight = FontWeight.Bold, color = Color.White)
                }

                Button(
                    onClick = onFiltrar,
                    colors = ButtonDefaults.buttonColors(containerColor = GrisBoton),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("FILTRAR", fontWeight = FontWeight.Bold, color = GrisTexto)
                }
            }
        }
    }
}

@Composable
fun ArticuloRowPrincipal(
    articulo: Articulo,
    onToggle: () -> Unit,
    onEliminar: () -> Unit
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    val mostrarBotonBorrar = offsetX < -80f

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = { if (offsetX >= -80f) offsetX = 0f },
                    onHorizontalDrag = { _, delta ->
                        offsetX = (offsetX + delta).coerceIn(-200f, 0f)
                    }
                )
            }
    ) {
        // Checkbox cuadrado con color verde
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (articulo.enLista) Verde else Color.Transparent)
                .then(
                    if (!articulo.enLista) Modifier.background(Color(0xFFE5E7EB)) else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Checkbox(
                checked = articulo.enLista,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = Verde,
                    uncheckedColor = Color(0xFFE5E7EB),
                    checkmarkColor = Color.White
                ),
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Text(
            text = articulo.nombre,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )

        AnimatedVisibility(visible = mostrarBotonBorrar) {
            IconButton(onClick = onEliminar) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = Color.Red
                )
            }
        }
    }
}

// ─── Pantalla Añadir ────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAnadir(
    categoriaPreseleccionada: Categoria,
    onGuardar: (String, Categoria) -> Unit,
    onCancelar: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableStateOf(categoriaPreseleccionada) }
    var expandido by remember { mutableStateOf(false) }

    Scaffold(containerColor = Color.White) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            Text(
                "NUEVO ARTÍCULO",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del artículo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Dropdown categoría
            ExposedDropdownMenuBox(
                expanded = expandido,
                onExpandedChange = { expandido = !expandido }
            ) {
                OutlinedTextField(
                    value = categoriaSeleccionada.label,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandido,
                    onDismissRequest = { expandido = false }
                ) {
                    Categoria.entries.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.label) },
                            onClick = {
                                categoriaSeleccionada = cat
                                expandido = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    if (nombre.isNotBlank()) onGuardar(nombre.trim(), categoriaSeleccionada)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Azul),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("GUARDAR", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            TextButton(
                onClick = onCancelar,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    }
}

// ─── Pantalla Filtrada ──────────────────────────────────────────────────────

@Composable
fun PantallaFiltrada(
    articulos: List<Articulo>,
    onToggleConseguido: (Int) -> Unit,
    onBorrarDeLista: () -> Unit,
    onRegresar: () -> Unit
) {
    var soloFaltantes by remember { mutableStateOf(false) }

    val enLista = articulos.filter { it.enLista }
    val visibles = if (soloFaltantes) enLista.filter { !it.conseguido } else enLista
    val porCategoria = Categoria.entries.map { cat ->
        cat to visibles.filter { it.categoria == cat }
    }.filter { it.second.isNotEmpty() }

    Scaffold(containerColor = Color.White) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(24.dp))

            Text(
                "LISTA ACTUAL",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(8.dp))

            // Toggle: ver solo los que faltan
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = "Solo faltantes",
                    fontSize = 13.sp,
                    color = GrisTexto
                )
                Spacer(Modifier.width(6.dp))
                Switch(
                    checked = soloFaltantes,
                    onCheckedChange = { soloFaltantes = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Verde, checkedTrackColor = Verde.copy(alpha = 0.4f))
                )
            }

            Spacer(Modifier.height(8.dp))

            if (porCategoria.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No hay artículos en la lista", color = Color.Gray)
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    porCategoria.forEach { (cat, items) ->
                        item {
                            Text(
                                text = cat.label,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        items(items, key = { it.id }) { articulo ->
                            ArticuloRowFiltrada(
                                articulo = articulo,
                                onToggleConseguido = { onToggleConseguido(articulo.id) }
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        item { Spacer(Modifier.height(8.dp)) }
                    }
                }
            }

            // Botones inferiores
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = onBorrarDeLista,
                    colors = ButtonDefaults.buttonColors(containerColor = GrisBoton),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        "Borrar elementos\nde la lista",
                        color = GrisTexto,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Button(
                    onClick = onRegresar,
                    colors = ButtonDefaults.buttonColors(containerColor = GrisBoton),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("REGRESAR", fontWeight = FontWeight.Bold, color = GrisTexto)
                }
            }
        }
    }
}

@Composable
fun ArticuloRowFiltrada(
    articulo: Articulo,
    onToggleConseguido: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Checkbox verde igual que en principal
        Checkbox(
            checked = articulo.conseguido,
            onCheckedChange = { onToggleConseguido() },
            colors = CheckboxDefaults.colors(
                checkedColor = Verde,
                uncheckedColor = Verde,  // borde verde siempre
                checkmarkColor = Color.White
            ),
            modifier = Modifier.size(32.dp)
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = articulo.nombre,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            // Tachado si ya fue conseguido
            textDecoration = if (articulo.conseguido) TextDecoration.LineThrough else TextDecoration.None,
            color = if (articulo.conseguido) Color.Gray else Color.Black
        )
    }
}