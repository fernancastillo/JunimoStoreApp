package com.ct.junimostoreapp.view

import android.content.Context
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import com.ct.junimostoreapp.ProductoApplication
import com.ct.junimostoreapp.R
import com.ct.junimostoreapp.data.database.OrdenDatabase
import com.ct.junimostoreapp.data.model.Resena
import com.ct.junimostoreapp.data.repository.OrdenRepository
import com.ct.junimostoreapp.ui.theme.AmarilloMostaza
import com.ct.junimostoreapp.ui.theme.AzulCielo
import com.ct.junimostoreapp.viewmodel.ProductoViewModel
import com.ct.junimostoreapp.viewmodel.ProductoViewModelFactory
import kotlinx.coroutines.delay

fun provideProductoViewModelFactory(context: Context): ProductoViewModelFactory {
    val application = context.applicationContext as ProductoApplication
    val ordenDatabase = OrdenDatabase.getDatabase(context)
    val ordenRepository = OrdenRepository(ordenDatabase.ordenDao())
    return ProductoViewModelFactory(application.productoRepository, application.authRepository, ordenRepository)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductoFormScreen(navController: NavController, rut: String, codigo: String) {
    val vm: ProductoViewModel = viewModel(factory = provideProductoViewModelFactory(LocalContext.current))
    LaunchedEffect(codigo, rut) {
        vm.getProducto(codigo, rut)
    }

    val producto by vm.producto.collectAsState()
    val resenas by vm.resenas.collectAsState()
    var cantidad by remember { mutableStateOf(1) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showProcessingDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    val darkGreen = Color(0xFF006400)
    val indieFlowerFont = FontFamily(Font(R.font.indie_flower_regular))
    val context = LocalContext.current
    val imageLoader = ImageLoader.Builder(context)
        .components {
            if (Build.VERSION.SDK_INT >= 28) {
                add(ImageDecoderDecoder.Factory())
            } else {
                add(GifDecoder.Factory())
            }
        }
        .build()


    Scaffold(
        topBar = {
            JunimoTopAppBar(navController = navController, rut = rut, title = "Detalle del Producto")
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Image(
                painter = painterResource(id = R.drawable.fondostardew),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                producto?.let { p ->
                    val total = p.precio * cantidad
                    var totalConDescuento = if (vm.descuentoAplicado) total - 1000 else total
                    if (vm.descuentoDuoc) {
                        totalConDescuento = (totalConDescuento * 0.8).toInt()
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = AzulCielo
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                painter = painterResource(id = p.imagen),
                                contentDescription = p.nombre,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentScale = ContentScale.Fit
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(p.nombre, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Text("Precio: $${p.precio}")
                            if (p.stock > 0) {
                                Text("Stock: ${p.stock}")
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Cantidad: ")
                                    IconButton(onClick = { if (cantidad > 1) cantidad-- }) {
                                        Icon(Icons.Default.Remove, contentDescription = "Restar")
                                    }
                                    Text(cantidad.toString())
                                    IconButton(onClick = { if (cantidad < p.stock) cantidad++ }) {
                                        Icon(Icons.Default.Add, contentDescription = "Aumentar")
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))

                                if (vm.descuentoDuoc) {
                                    Text(
                                        text = "20% de descuento extra por correo DUOC",
                                        color = darkGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }

                                if (vm.descuentoAplicado) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(0.8f),
                                        colors = CardDefaults.cardColors(containerColor = darkGreen)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("SV1000", fontWeight = FontWeight.Bold, color = Color.White)
                                            Spacer(modifier = Modifier.weight(1f))
                                            VerticalDivider(color = AmarilloMostaza, thickness = 2.dp, modifier = Modifier.height(24.dp))
                                            IconButton(onClick = { vm.cancelarDescuento() }) {
                                                Icon(Icons.Default.Close, contentDescription = "Cancelar descuento", tint = Color.White)
                                            }
                                        }
                                    }
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(
                                            value = vm.descuentoCodigo,
                                            onValueChange = vm::onDescuentoChange,
                                            label = { Text("Código de descuento") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                unfocusedContainerColor = AmarilloMostaza,
                                                focusedContainerColor = AmarilloMostaza
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Button(onClick = { vm.aplicarDescuento() }, colors = ButtonDefaults.buttonColors(containerColor = AmarilloMostaza)) { 
                                            Text("Aplicar", color = Color.Black)
                                        }
                                    }
                                }

                                vm.descuentoMensaje?.let { 
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = it,
                                        color = if (vm.descuentoAplicado) darkGreen else MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                Text("Total: $${totalConDescuento}", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                Spacer(modifier = Modifier.height(16.dp))
                                Button( 
                                    onClick = { showConfirmDialog = true }, 
                                    colors = ButtonDefaults.buttonColors(containerColor = AmarilloMostaza)
                                ) {
                                    Text("Comprar", color = Color.Black)
                                }
                            } else { 
                                Text("Producto sin stock", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text( 
                        text = "Reseñas",
                        fontSize = 32.sp,
                        fontFamily = indieFlowerFont,
                        color = Color.White,
                        style = TextStyle(
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.8f),
                                offset = Offset(4f, 4f),
                                blurRadius = 8f
                            )
                        )
                    )

                    resenas.forEach { resena -> 
                        Card( 
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = AzulCielo)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(resena.titulo, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                    Spacer(modifier = Modifier.weight(1f))
                                    Row { 
                                        for (i in 1..5) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = "Estrella",
                                                tint = if (i <= resena.calificacion) Color.Yellow else Color.Gray
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(resena.texto)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { navController.popBackStack() }, colors = ButtonDefaults.buttonColors(containerColor = AmarilloMostaza)) { 
                        Text("Volver", color = Color.Black)
                    }
                }
            }
        }
    }

    if (showConfirmDialog) { 
        producto?.let { p ->
            val total = p.precio * cantidad
            var totalConDescuento = if (vm.descuentoAplicado) total - 1000 else total
            if (vm.descuentoDuoc) {
                totalConDescuento = (totalConDescuento * 0.8).toInt()
            }

            AlertDialog(
                onDismissRequest = { showConfirmDialog = false },
                title = { Text("Confirmar Compra") },
                text = { Text("¿Estás seguro de que quieres comprar $cantidad unidad(es) de ${p.nombre} por un total de $${totalConDescuento}?") },
                containerColor = AzulCielo,
                confirmButton = { 
                    Button(
                        onClick = {
                            showConfirmDialog = false
                            showProcessingDialog = true 
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AmarilloMostaza)
                    ) {
                        Text("Confirmar", color = Color.Black)
                    }
                },
                dismissButton = { 
                    Button(
                        onClick = { showConfirmDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }

    if (showProcessingDialog) { 
        LaunchedEffect(Unit) { 
            delay(2000) 
            producto?.let {
                val total = it.precio * cantidad
                var totalConDescuento = if (vm.descuentoAplicado) total - 1000 else total
                if (vm.descuentoDuoc) {
                    totalConDescuento = (totalConDescuento * 0.8).toInt()
                }
                vm.crearOrden(rut, it, cantidad, totalConDescuento) 
            }
            showProcessingDialog = false
            showSuccessDialog = true 
        }

        AlertDialog(
            onDismissRequest = {},
            containerColor = AzulCielo,
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = R.drawable.cargando,
                        contentDescription = "Cargando",
                        imageLoader = imageLoader,
                        modifier = Modifier.height(150.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Procesando la compra",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = indieFlowerFont,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {}
        )
    }

    if (showSuccessDialog) { 
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            containerColor = AzulCielo,
            title = {
                Text(
                    "Compra realizada con éxito",
                    fontFamily = indieFlowerFont,
                    fontSize = 28.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = { 
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = {
                            showSuccessDialog = false
                            navController.navigate("pedidos/$rut") {
                                popUpTo("productos/$rut")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AmarilloMostaza)
                    ) {
                        Text("Aceptar", color = Color.Black)
                    }
                }
            }
        )
    }
}