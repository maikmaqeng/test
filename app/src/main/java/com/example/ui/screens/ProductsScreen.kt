package com.example.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.Product
import com.example.ui.ErpViewModel
import com.example.ui.Screen
import com.example.ui.theme.*
import java.io.InputStream

@Composable
fun ProductsScreen(viewModel: ErpViewModel) {
    val products by viewModel.products.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedTypeFilter by remember { mutableStateOf("Todos os Tipos") }

    var showingAddEditDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }

    // Filtering logic
    val filteredProducts = remember(products, searchQuery, selectedTypeFilter) {
        products.filter { p ->
            val matchQuery = searchQuery.isEmpty() || p.codigo.contains(searchQuery, ignoreCase = true) || p.descricao.contains(searchQuery, ignoreCase = true)
            val matchType = selectedTypeFilter == "Todos os Tipos" || p.tipo == selectedTypeFilter
            matchQuery && matchType
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth > 720.dp
        val paddingVal = if (isWide) 24.dp else 12.dp

        Column(modifier = Modifier.fillMaxSize().padding(paddingVal)) {
            // Headers with actions
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                Text(text = "Cadastro de Produtos", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextLight)
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        editingProduct = null
                        showingAddEditDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Novo", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Filters Panel
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(text = "Filtrar produtos...", color = TextDark, fontSize = 12.sp) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "S", tint = TextDark, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.weight(1f).height(44.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentSecondary,
                        unfocusedBorderColor = DarkBorder,
                        cursorColor = AccentSecondary
                    ),
                    shape = RoundedCornerShape(6.dp),
                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, color = TextLight)
                )

                var dropdownExpanded by remember { mutableStateOf(false) }
                val productTypesFilter by viewModel.productTypes.collectAsState()
                val filterOptions = remember(productTypesFilter) {
                    listOf("Todos os Tipos") + productTypesFilter
                }
                Box {
                    Button(
                        onClick = { dropdownExpanded = true },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkPanel),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, DarkBorder),
                        modifier = Modifier.height(44.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(text = selectedTypeFilter, fontSize = 11.sp, color = TextLight)
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier.background(DarkPanel)
                    ) {
                        filterOptions.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(text = opt, color = TextLight, fontSize = 12.sp) },
                                onClick = {
                                    selectedTypeFilter = opt
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Result Grid / List
            if (filteredProducts.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.weight(1f).fillMaxWidth().border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(8.dp))
                ) {
                    Text(text = "Nenhum produto cadastrado.", color = TextDark, fontSize = 12.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(8.dp)),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    if (isWide) {
                        // Table header labels (Wide screen only)
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().background(DarkPanel2).padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Imagem", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(60.dp))
                                Text(text = "Código/Grupo", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(110.dp))
                                Text(text = "Descrição/Un", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(text = "Val. Unitário", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(90.dp))
                                Text(text = "Tipo", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(110.dp))
                                Text(text = "Ações", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
                            }
                        }

                        items(filteredProducts) { p ->
                            Row(
                                modifier = Modifier.fillMaxWidth().background(DarkPanel).padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Product image representation
                                val bitmap = remember(p.img) { decodeBase64ToBitmap(p.img) }
                                if (bitmap != null) {
                                    Image(
                                        bitmap = bitmap,
                                        contentDescription = p.descricao,
                                        modifier = Modifier.size(36.dp).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp))
                                    )
                                } else {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(36.dp).background(DarkPanel2, RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp))
                                    ) {
                                        Text(text = "⚙", color = TextMuted, fontSize = 16.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                // Code details
                                Column(modifier = Modifier.width(110.dp)) {
                                    Text(text = p.codigo, color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(text = p.grupo, color = TextDark, fontSize = 10.sp)
                                }

                                // Desc details
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = p.descricao, color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text(text = "Unidade: ${p.un}", color = TextMuted, fontSize = 10.sp)
                                }

                                Text(
                                    text = "R$ %.2f".format(p.valor),
                                    color = TextLight,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.width(90.dp)
                                )

                                val badgeTypeColor = if (p.tipo == "Produto Acabado") AccentSecondary else if (p.tipo == "Matéria-Prima") AccentPrimary else TextDark
                                Box(
                                    modifier = Modifier.width(110.dp).padding(end = 8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(badgeTypeColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                            .border(BorderStroke(0.5.dp, badgeTypeColor.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = p.tipo, color = badgeTypeColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Row action choices
                                Row(
                                    modifier = Modifier.width(100.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (p.tipo == "Produto Acabado") {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.size(28.dp).background(DarkPanel2, RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp)).clickable {
                                                viewModel.currentScreen = Screen.ESTRUTURAS
                                            }
                                        ) {
                                            Text(text = "◈", color = AccentPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(28.dp).background(DarkPanel2, RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp)).clickable {
                                            editingProduct = p
                                            showingAddEditDialog = true
                                        }
                                    ) {
                                        Text(text = "✏", color = TextLight, fontSize = 12.sp)
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(28.dp).background(DangerRed.copy(alpha = 0.15f), RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DangerRed.copy(alpha = 0.3f)), RoundedCornerShape(4.dp)).clickable {
                                            viewModel.deleteProduct(p)
                                        }
                                    ) {
                                        Text(text = "🗑", color = DangerRed, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        // Compact List Layout for Smartphones
                        items(filteredProducts) { p ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = DarkPanel),
                                border = BorderStroke(0.5.dp, DarkBorder),
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp).fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Product image representation
                                    val bitmap = remember(p.img) { decodeBase64ToBitmap(p.img) }
                                    if (bitmap != null) {
                                        Image(
                                            bitmap = bitmap,
                                            contentDescription = p.descricao,
                                            modifier = Modifier.size(40.dp).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp))
                                        )
                                    } else {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.size(40.dp).background(DarkPanel2, RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp))
                                        ) {
                                            Text(text = "⚙", color = TextMuted, fontSize = 16.sp)
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = p.codigo,
                                                color = AccentSecondary,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                            Text(
                                                text = "R$ %.2f".format(p.valor),
                                                color = AccentPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = p.descricao,
                                            color = TextLight,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${p.tipo} • ${p.un}",
                                                color = TextDark,
                                                fontSize = 9.sp
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                if (p.tipo == "Produto Acabado") {
                                                    Text(
                                                        text = "◈ BOM",
                                                        color = AccentPrimary,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.clickable {
                                                            viewModel.currentScreen = Screen.ESTRUTURAS
                                                        }
                                                    )
                                                }
                                                Text(
                                                    text = "✏ Editar",
                                                    color = TextLight,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.clickable {
                                                        editingProduct = p
                                                        showingAddEditDialog = true
                                                    }
                                                )
                                                Text(
                                                    text = "🗑 Excluir",
                                                    color = DangerRed,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.clickable {
                                                        viewModel.deleteProduct(p)
                                                    }
                                                )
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

    // Modal Add Edit Product Dialog
    if (showingAddEditDialog) {
        ProductDialog(
            product = editingProduct,
            viewModel = viewModel,
            onDismiss = { showingAddEditDialog = false },
            onSave = { p ->
                viewModel.saveProduct(p)
                showingAddEditDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDialog(product: Product?, viewModel: ErpViewModel, onDismiss: () -> Unit, onSave: (Product) -> Unit) {
    val groups by viewModel.productGroups.collectAsState()
    val types by viewModel.productTypes.collectAsState()
    val units by viewModel.productUnits.collectAsState()
    val supplyOptions by viewModel.productSupplyOptions.collectAsState()

    var codigo by remember { mutableStateOf(product?.codigo ?: "") }
    var descricao by remember { mutableStateOf(product?.descricao ?: "") }
    var ncm by remember { mutableStateOf(product?.ncm ?: "") }
    var grupo by remember { mutableStateOf(product?.grupo ?: (groups.firstOrNull() ?: "Mecânico")) }
    var un by remember { mutableStateOf(product?.un ?: (units.firstOrNull() ?: "UN")) }
    var tipo by remember { mutableStateOf(product?.tipo ?: (types.firstOrNull() ?: "Produto Acabado")) }
    var opcao by remember { mutableStateOf(product?.opcao ?: (supplyOptions.firstOrNull() ?: "Fabricado")) }
    var revisao by remember { mutableStateOf(product?.revisao ?: "") }
    var comp by remember { mutableStateOf(product?.comp?.toString() ?: "") }
    var alt by remember { mutableStateOf(product?.alt?.toString() ?: "") }
    var larg by remember { mutableStateOf(product?.larg?.toString() ?: "") }
    var pesob by remember { mutableStateOf(product?.pesob?.toString() ?: "") }
    var pesol by remember { mutableStateOf(product?.pesol?.toString() ?: "") }
    var valor by remember { mutableStateOf(product?.valor?.toString() ?: "") }
    var obs by remember { mutableStateOf(product?.obs ?: "") }
    var imgBase64 by remember { mutableStateOf(product?.img ?: "") }

    val context = LocalContext.current

    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(it)
                val bytes = inputStream?.readBytes()
                if (bytes != null) {
                    imgBase64 = android.util.Base64.encodeToString(bytes, android.util.Base64.DEFAULT)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DarkBorder),
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = if (product == null) "⚙ Novo Produto" else "⚙ Editar Produto",
                    color = TextLight,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // General Details
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = codigo,
                            onValueChange = { codigo = it },
                            label = { Text(text = "Código *") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentSecondary, unfocusedBorderColor = DarkBorder)
                        )
                        OutlinedTextField(
                            value = revisao,
                            onValueChange = { revisao = it },
                            label = { Text(text = "Revisão") },
                            modifier = Modifier.weight(0.7f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentSecondary, unfocusedBorderColor = DarkBorder)
                        )
                    }

                    OutlinedTextField(
                        value = descricao,
                        onValueChange = { descricao = it },
                        label = { Text(text = "Descrição *") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentSecondary, unfocusedBorderColor = DarkBorder)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ncm,
                            onValueChange = { ncm = it },
                            label = { Text(text = "NCM") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentSecondary, unfocusedBorderColor = DarkBorder)
                        )
                        OutlinedTextField(
                            value = valor,
                            onValueChange = { valor = it },
                            label = { Text(text = "Valor (R$)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentSecondary, unfocusedBorderColor = DarkBorder)
                        )
                    }

                    // Spinner Selection lists
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Tipo dropdown selection
                        var drop1Expanded by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1.2f)) {
                            OutlinedTextField(
                                value = tipo,
                                onValueChange = {},
                                label = { Text(text = "Tipo") },
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AccentSecondary,
                                    unfocusedBorderColor = DarkBorder,
                                    focusedLabelColor = AccentSecondary,
                                    unfocusedLabelColor = TextMuted
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { drop1Expanded = true }
                            )
                            DropdownMenu(expanded = drop1Expanded, onDismissRequest = { drop1Expanded = false }, modifier = Modifier.background(DarkPanel)) {
                                types.forEach { t ->
                                    DropdownMenuItem(text = { Text(text = t, color = TextLight) }, onClick = { tipo = t; drop1Expanded = false })
                                }
                            }
                        }

                        // Unidade dropdown selection
                        var drop2Expanded by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(0.8f)) {
                            OutlinedTextField(
                                value = un,
                                onValueChange = {},
                                label = { Text(text = "Unidade") },
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AccentSecondary,
                                    unfocusedBorderColor = DarkBorder,
                                    focusedLabelColor = AccentSecondary,
                                    unfocusedLabelColor = TextMuted
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { drop2Expanded = true }
                            )
                            DropdownMenu(expanded = drop2Expanded, onDismissRequest = { drop2Expanded = false }, modifier = Modifier.background(DarkPanel)) {
                                units.forEach { u ->
                                    DropdownMenuItem(text = { Text(text = u, color = TextLight) }, onClick = { un = u; drop2Expanded = false })
                                }
                            }
                        }
                    }

                    // Groups and Supplying options grouped in same row
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        var drop3Expanded by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = grupo,
                                onValueChange = {},
                                label = { Text(text = "Grupo") },
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AccentSecondary,
                                    unfocusedBorderColor = DarkBorder,
                                    focusedLabelColor = AccentSecondary,
                                    unfocusedLabelColor = TextMuted
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { drop3Expanded = true }
                            )
                            DropdownMenu(expanded = drop3Expanded, onDismissRequest = { drop3Expanded = false }, modifier = Modifier.background(DarkPanel)) {
                                groups.forEach { g ->
                                    DropdownMenuItem(text = { Text(text = g, color = TextLight) }, onClick = { grupo = g; drop3Expanded = false })
                                }
                            }
                        }

                        var drop4Expanded by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = opcao,
                                onValueChange = {},
                                label = { Text(text = "Fornecimento") },
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AccentSecondary,
                                    unfocusedBorderColor = DarkBorder,
                                    focusedLabelColor = AccentSecondary,
                                    unfocusedLabelColor = TextMuted
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { drop4Expanded = true }
                            )
                            DropdownMenu(expanded = drop4Expanded, onDismissRequest = { drop4Expanded = false }, modifier = Modifier.background(DarkPanel)) {
                                supplyOptions.forEach { op ->
                                    DropdownMenuItem(text = { Text(text = op, color = TextLight) }, onClick = { opcao = op; drop4Expanded = false })
                                }
                            }
                        }
                    }

                    // Dimensions details
                    Text(text = "Dimensões e Peso", color = AccentPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = comp, onValueChange = { comp = it }, label = { Text("Comp (mm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentSecondary, unfocusedBorderColor = DarkBorder))
                        OutlinedTextField(value = alt, onValueChange = { alt = it }, label = { Text("Alt (mm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentSecondary, unfocusedBorderColor = DarkBorder))
                        OutlinedTextField(value = larg, onValueChange = { larg = it }, label = { Text("Larg (mm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentSecondary, unfocusedBorderColor = DarkBorder))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = pesob, onValueChange = { pesob = it }, label = { Text("P. Bruto (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentSecondary, unfocusedBorderColor = DarkBorder))
                        OutlinedTextField(value = pesol, onValueChange = { pesol = it }, label = { Text("P. Líquido") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentSecondary, unfocusedBorderColor = DarkBorder))
                    }

                    OutlinedTextField(
                        value = obs,
                        onValueChange = { obs = it },
                        label = { Text(text = "Observações") },
                        maxLines = 1,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentSecondary, unfocusedBorderColor = DarkBorder)
                    )

                    // Image Dropbox Uploader
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { imageLauncher.launch("image/*") }
                            .border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(8.dp))
                            .background(DarkPanel2)
                            .padding(8.dp)
                    ) {
                        val bitmap = remember(imgBase64) { decodeBase64ToBitmap(imgBase64) }
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap,
                                contentDescription = "P",
                                modifier = Modifier.size(36.dp).background(DarkPanel, RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "✓ Imagem carregada. Clique para trocar.", color = SuccessGreen, fontSize = 11.sp)
                        } else {
                            Icon(imageVector = Icons.Default.Image, contentDescription = "Cam", tint = TextMuted, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Clique para carregar uma imagem", color = TextMuted, fontSize = 11.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(text = "Cancelar", color = TextMuted)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (codigo.trim().isEmpty() || descricao.trim().isEmpty()) return@Button
                            val p = Product(
                                id = product?.id ?: 0,
                                codigo = codigo.trim(),
                                descricao = descricao.trim(),
                                ncm = ncm.trim(),
                                grupo = grupo,
                                un = un,
                                tipo = tipo,
                                opcao = opcao,
                                revisao = revisao.trim(),
                                comp = comp.toDoubleOrNull() ?: 0.0,
                                alt = alt.toDoubleOrNull() ?: 0.0,
                                larg = larg.toDoubleOrNull() ?: 0.0,
                                pesob = pesob.toDoubleOrNull() ?: 0.0,
                                pesol = pesol.toDoubleOrNull() ?: 0.0,
                                valor = valor.toDoubleOrNull() ?: 0.0,
                                obs = obs.trim(),
                                img = imgBase64
                            )
                            onSave(p)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
                    ) {
                        Text(text = "Salvar Produto", color = Color.White)
                    }
                }
            }
        }
    }
}

// Global Help utility to render base64 directly
fun decodeBase64ToBitmap(base64: String): ImageBitmap? {
    if (base64.isEmpty()) return null
    return try {
        val cleanBase64 = base64.substringAfter("base64,")
        val bytes = android.util.Base64.decode(cleanBase64, android.util.Base64.DEFAULT)
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        bitmap.asImageBitmap()
    } catch (e: Exception) {
        null
    }
}
