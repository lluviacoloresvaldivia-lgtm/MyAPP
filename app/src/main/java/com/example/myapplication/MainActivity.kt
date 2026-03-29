package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import com.example.myapplication.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

// 1. Modelo de Datos
data class Producto(
    val id: String = UUID.randomUUID().toString(),
    val nombre: String,
    val proveedor: String,
    val cantidad: Double,
    val unidad: String, // "kg" o "und"
    val condicion: String,
    val fecha: String,
    val fechaVencimiento: String = ""
)

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val inventario = remember { 
                    mutableStateListOf(
                        Producto(nombre = "Leche Entera", proveedor = "Alpura", cantidad = 12.0, unidad = "und", condicion = "Frío", fecha = "10/05/2024", fechaVencimiento = "20/06/2024"),
                        Producto(nombre = "Filete de Res", proveedor = "Carnes SA", cantidad = 2.0, unidad = "kg", condicion = "Congelado", fecha = "11/05/2024", fechaVencimiento = "15/05/2024"),
                        Producto(nombre = "Tomate Cherry", proveedor = "Huerto Local", cantidad = 0.0, unidad = "kg", condicion = "Ambiente", fecha = "12/05/2024", fechaVencimiento = "18/05/2024")
                    )
                }
                
                var showAddSheet by remember { mutableStateOf(false) }
                var productToEdit by remember { mutableStateOf<Producto?>(null) }
                val sheetState = rememberModalBottomSheetState()

                Scaffold(
                    bottomBar = { BottomNavigationBar() },
                    floatingActionButton = {
                        ExtendedFloatingActionButton(
                            onClick = { showAddSheet = true },
                            containerColor = ForestGreen,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            icon = { Icon(Icons.Default.Add, contentDescription = null) },
                            text = { Text("Registrar Entrada") }
                        )
                    }
                ) { innerPadding ->
                    InventoryScreen(
                        modifier = Modifier.padding(innerPadding),
                        productos = inventario,
                        onProductClick = { productToEdit = it }
                    )

                    if (showAddSheet) {
                        ModalBottomSheet(
                            onDismissRequest = { showAddSheet = false },
                            sheetState = sheetState,
                            containerColor = Color.White
                        ) {
                            ProductForm(
                                title = "Nueva Entrada",
                                onDismiss = { showAddSheet = false },
                                onSave = { nuevo -> 
                                    inventario.add(nuevo)
                                    showAddSheet = false 
                                }
                            )
                        }
                    }

                    if (productToEdit != null) {
                        ModalBottomSheet(
                            onDismissRequest = { productToEdit = null },
                            containerColor = Color.White
                        ) {
                            ProductForm(
                                title = "Editar Producto",
                                initialProduct = productToEdit,
                                onDismiss = { productToEdit = null },
                                onSave = { editado ->
                                    val index = inventario.indexOfFirst { it.id == editado.id }
                                    if (index != -1) inventario[index] = editado
                                    productToEdit = null
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductForm(
    title: String,
    initialProduct: Producto? = null,
    onDismiss: () -> Unit,
    onSave: (Producto) -> Unit
) {
    var proveedor by remember { mutableStateOf(initialProduct?.proveedor ?: "") }
    var nombre by remember { mutableStateOf(initialProduct?.nombre ?: "") }
    var cantidad by remember { mutableStateOf(initialProduct?.cantidad?.toString() ?: "") }
    var unidad by remember { mutableStateOf(if (initialProduct?.unidad == "uds") "und" else (initialProduct?.unidad ?: "kg")) }
    var condiciones by remember { mutableStateOf(initialProduct?.condicion ?: "Ambiente") }
    
    // Usamos TextFieldValue para controlar el cursor (caret)
    var fechaVencimiento by remember { 
        mutableStateOf(TextFieldValue(initialProduct?.fechaVencimiento ?: "")) 
    }
    
    val fechaRegistro = remember { initialProduct?.fecha ?: SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()) }
    
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val highVisibilityTextStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { focusManager.clearFocus() }
            .verticalScroll(scrollState)
            .padding(24.dp).padding(bottom = 32.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = ForestGreen)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre del Producto", color = Color.Black) },
            modifier = Modifier.fillMaxWidth(), textStyle = highVisibilityTextStyle,
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = proveedor, onValueChange = { proveedor = it }, label = { Text("Proveedor", color = Color.Black) },
            modifier = Modifier.fillMaxWidth(), textStyle = highVisibilityTextStyle,
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = cantidad, onValueChange = { cantidad = it }, label = { Text("Cantidad", color = Color.Black) },
                textStyle = highVisibilityTextStyle, modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
            )
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                RadioButton(selected = unidad == "kg", onClick = { unidad = "kg" })
                Text("kg", color = Color.Black)
                RadioButton(selected = unidad == "und", onClick = { unidad = "und" })
                Text("und", color = Color.Black)
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // CAMPO DE FECHA CON TextFieldValue (Solución definitiva para el cursor)
        OutlinedTextField(
            value = fechaVencimiento,
            onValueChange = { newValue ->
                val digitsOnly = newValue.text.filter { it.isDigit() }
                
                if (newValue.text.length < fechaVencimiento.text.length) {
                    // Si el usuario borra, dejamos que borre normalmente
                    fechaVencimiento = newValue
                } else if (digitsOnly.length <= 8) {
                    // Si escribe, aplicamos el formato
                    val formatted = buildString {
                        for (i in digitsOnly.indices) {
                            append(digitsOnly[i])
                            if (i == 1 || i == 3) {
                                // Añadimos la barra solo si hay más números o si acabamos de completar el bloque
                                if (i < digitsOnly.lastIndex || digitsOnly.length == (if(i==1) 2 else 4)) {
                                    append("/")
                                }
                            }
                        }
                    }
                    // Forzamos el cursor (selection) siempre al final del texto formateado
                    fechaVencimiento = TextFieldValue(
                        text = formatted,
                        selection = TextRange(formatted.length)
                    )
                }
            },
            label = { Text("Fecha de Vencimiento", color = Color.Black) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = highVisibilityTextStyle,
            placeholder = { Text("DD/MM/AAAA", color = Color.Gray) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text("Condición", fontWeight = FontWeight.Bold, color = Color.Black)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Ambiente", "Frío", "Congelado").forEach { opcion ->
                FilterChip(
                    selected = condiciones == opcion,
                    onClick = { condiciones = opcion; focusManager.clearFocus() },
                    label = { Text(opcion) }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancelar") }
            Button(
                onClick = { 
                    if (nombre.isNotBlank() && cantidad.isNotBlank()) {
                        onSave(Producto(
                            id = initialProduct?.id ?: UUID.randomUUID().toString(),
                            nombre = nombre, proveedor = proveedor,
                            cantidad = cantidad.toDoubleOrNull() ?: 0.0,
                            unidad = unidad, condicion = condiciones, 
                            fecha = fechaRegistro,
                            fechaVencimiento = fechaVencimiento.text // Usamos .text para guardar
                        ))
                    }
                },
                modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) { Text("Guardar", fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun InventoryScreen(modifier: Modifier = Modifier, productos: List<Producto>, onProductClick: (Producto) -> Unit) {
    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Todos") }
    val focusManager = LocalFocusManager.current

    val productosFiltrados = productos.filter {
        it.nombre.contains(searchText, ignoreCase = true) && (selectedCategory == "Todos" || it.condicion == selectedCategory)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(BackgroundLight)
            .padding(horizontal = 16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            HeaderSection()
            Spacer(modifier = Modifier.height(16.dp))
            SearchBarWithSuggestions(searchText, { searchText = it }, productos, focusManager)
            Spacer(modifier = Modifier.height(16.dp))
            CategoriesRow(selectedCategory, { selectedCategory = it }, focusManager)
            Spacer(modifier = Modifier.height(16.dp))
            StatsRow(productos)
            Spacer(modifier = Modifier.height(16.dp))
            AlertsCard(productos)
            Spacer(modifier = Modifier.height(24.dp))
            Text("Inventario Actual", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.Black)
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(productosFiltrados) { producto ->
            ProductListItem(producto, onClick = { onProductClick(producto) })
            Spacer(modifier = Modifier.height(8.dp))
        }
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun ProductListItem(producto: Producto, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(8.dp), color = LightForestGreen.copy(0.5f), modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.ShoppingCart, null, tint = ForestGreen) }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(producto.nombre, fontWeight = FontWeight.Bold, color = Color.Black)
                Text(producto.proveedor, fontSize = 12.sp, color = Color.Gray)
                if (producto.fechaVencimiento.isNotBlank()) {
                    Text("Vence: ${producto.fechaVencimiento}", fontSize = 11.sp, color = Color.DarkGray)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${producto.cantidad} ${producto.unidad}", fontWeight = FontWeight.Bold, color = if (producto.cantidad < 5) AlertRed else Color.Black)
                Text(producto.condicion, fontSize = 11.sp, color = ForestGreen)
            }
        }
    }
}

@Composable
fun HeaderSection() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(text = "Inventario", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = Color.Black)
        Row {
            IconButton(onClick = {}) { Icon(Icons.Default.Notifications, null, tint = Color.Black) }
            Surface(shape = CircleShape, color = LightForestGreen, modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center) { Text("MR", color = ForestGreen, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun SearchBarWithSuggestions(text: String, onSearchChange: (String) -> Unit, allProducts: List<Producto>, focusManager: androidx.compose.ui.focus.FocusManager) {
    var showSuggestions by remember { mutableStateOf(false) }
    val suggestions = remember(text) {
        if (text.isEmpty()) emptyList() else allProducts.map { it.nombre }.distinct().filter { it.contains(text, ignoreCase = true) && it != text }
    }
    Box(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = text, onValueChange = { onSearchChange(it); showSuggestions = true },
                placeholder = { Text("Buscar producto...", color = Color.DarkGray) },
                modifier = Modifier.weight(1.0f).height(56.dp), shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Black) },
                singleLine = true, textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
                colors = TextFieldDefaults.colors(focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, unfocusedContainerColor = SurfaceWhite, focusedContainerColor = SurfaceWhite, unfocusedIndicatorColor = Color.Transparent, focusedIndicatorColor = Color.Transparent)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { focusManager.clearFocus() }, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = SurfaceWhite, contentColor = ForestGreen)) {
                Icon(Icons.Default.Menu, null); Spacer(modifier = Modifier.width(4.dp)); Text("Nombre", fontWeight = FontWeight.Bold)
            }
        }
        DropdownMenu(expanded = showSuggestions && suggestions.isNotEmpty(), onDismissRequest = { showSuggestions = false }, modifier = Modifier.fillMaxWidth(0.7f).background(Color.White), properties = PopupProperties(focusable = false)) {
            suggestions.forEach { suggestion ->
                DropdownMenuItem(text = { Text(suggestion, color = Color.Black) }, onClick = { onSearchChange(suggestion); showSuggestions = false; focusManager.clearFocus() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesRow(selectedCategory: String, onCategorySelected: (String) -> Unit, focusManager: androidx.compose.ui.focus.FocusManager) {
    val categories = listOf("Todos", "Ambiente", "Frío", "Congelado")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(categories) { category ->
            FilterChip(
                selected = category == selectedCategory, onClick = { onCategorySelected(category); focusManager.clearFocus() },
                label = { Text(category, fontWeight = if (category == selectedCategory) FontWeight.Bold else FontWeight.Normal) },
                shape = RoundedCornerShape(16.dp), colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ForestGreen, selectedLabelColor = Color.White, labelColor = Color.Black)
            )
        }
    }
}

@Composable
fun StatsRow(productos: List<Producto>) {
    val totalSkus = productos.size
    val enStock = productos.count { it.cantidad >= 5 }
    val stockBajo = productos.count { it.cantidad in 0.1..4.9 }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatCard(Modifier.weight(1f), totalSkus.toString(), "Total SKUs", Icons.Default.Info, LightForestGreen)
        StatCard(Modifier.weight(1f), enStock.toString(), "En Stock", Icons.Default.CheckCircle, LightForestGreen)
        StatCard(Modifier.weight(1f), stockBajo.toString(), "Stock Bajo", Icons.Default.Warning, AlertYellow)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsCard(productos: List<Producto>) {
    val agotados = productos.filter { it.cantidad <= 0 }
    val bajos = productos.filter { it.cantidad in 0.1..4.9 }
    if (agotados.isEmpty() && bajos.isEmpty()) return
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = AlertYellow.copy(alpha = 0.3f)), shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, AlertYellow)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, null, tint = AlertOrange)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Alertas de Stock", fontWeight = FontWeight.Bold, color = Color.Black)
                }
                Row {
                    if (agotados.isNotEmpty()) Badge(containerColor = AlertRed.copy(alpha = 0.2f)) { Text("${agotados.size} sin stock", color = AlertRed, fontWeight = FontWeight.Bold) }
                    Spacer(modifier = Modifier.width(4.dp))
                    if (bajos.isNotEmpty()) Badge(containerColor = AlertOrange.copy(alpha = 0.2f)) { Text("${bajos.size} bajo", color = AlertOrange, fontWeight = FontWeight.Bold) }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            agotados.forEach { AlertItem(it.nombre, "${it.cantidad} ${it.unidad}", AlertRed) }
            bajos.forEach { AlertItem(it.nombre, "${it.cantidad} ${it.unidad}", AlertOrange) }
        }
    }
}

@Composable
fun StatCard(modifier: Modifier, value: String, label: String, icon: ImageVector, color: Color) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = SurfaceWhite), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Surface(shape = RoundedCornerShape(8.dp), color = color, modifier = Modifier.size(32.dp)) { Icon(icon, null, tint = ForestGreen, modifier = Modifier.padding(4.dp)) }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(label, fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun AlertItem(name: String, amount: String, color: Color) {
    Surface(modifier = Modifier.padding(vertical = 4.dp), shape = RoundedCornerShape(8.dp), color = Color.White) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, null, tint = color, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(name, modifier = Modifier.weight(1f), fontSize = 14.sp, color = Color.Black, fontWeight = FontWeight.SemiBold)
            Text(amount, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        }
    }
}

@Composable
fun BottomNavigationBar() {
    NavigationBar(containerColor = SurfaceWhite) {
        NavigationBarItem(icon = { Icon(Icons.Default.Home, null) }, label = { Text("Inventario", fontWeight = FontWeight.Bold) }, selected = true, onClick = {})
        NavigationBarItem(icon = { Icon(Icons.AutoMirrored.Filled.List, null) }, label = { Text("Solicitudes", fontWeight = FontWeight.Bold) }, selected = false, onClick = {})
        NavigationBarItem(icon = { Icon(Icons.Default.Add, null) }, label = { Text("Entrada", fontWeight = FontWeight.Bold) }, selected = false, onClick = {})
    }
}
