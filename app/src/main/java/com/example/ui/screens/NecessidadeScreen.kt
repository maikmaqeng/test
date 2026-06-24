package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.ui.ErpViewModel
import com.example.ui.Screen
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun NecessidadeScreen(viewModel: ErpViewModel) {
    val NCs by viewModel.requirements.collectAsState()
    val products by viewModel.products.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showingAddEditDialog by remember { mutableStateOf(false) }
    var editingNC by remember { mutableStateOf<PurchaseRequirement?>(null) }
    var editingItemsTemp by remember { mutableStateOf<List<PurchaseRequirementItem>>(emptyList()) }

    LaunchedEffect(viewModel.pendingEditRequirementId, NCs) {
        val targetId = viewModel.pendingEditRequirementId
        if (targetId != null) {
            val req = NCs.find { it.id == targetId }
            if (req != null) {
                val items = viewModel.getNcItemsSync(req.id)
                editingNC = req
                editingItemsTemp = items
                showingAddEditDialog = true
            }
            viewModel.pendingEditRequirementId = null
        }
    }

    val filteredNCs = remember(NCs, searchQuery) {
        val q = searchQuery.trim()
        NCs.filter { n ->
            q.isEmpty() ||
            n.num.contains(q, ignoreCase = true) ||
            n.ref.contains(q, ignoreCase = true)
        }
    }

    val coroutineScope = rememberCoroutineScope()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth > 720.dp
        val paddingVal = if (isWide) 24.dp else 12.dp

        Column(modifier = Modifier.fillMaxSize().padding(paddingVal)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Text(
                    text = "Necessidades de Compra (NC)",
                    fontSize = if (isWide) 16.sp else 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextLight
                )
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        editingNC = null
                        editingItemsTemp = emptyList()
                        showingAddEditDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = if (isWide) 16.dp else 8.dp, vertical = 8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isWide) "Nova Necessidade" else "Nova",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(text = if (isWide) "Buscar por nº NC ou pedido de venda..." else "Pesquisar...", color = TextDark, fontSize = 12.sp) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "S", tint = TextDark, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).height(48.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentSecondary,
                    unfocusedBorderColor = DarkBorder,
                    cursorColor = AccentSecondary
                ),
                shape = RoundedCornerShape(6.dp),
                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, color = TextLight)
            )

            if (filteredNCs.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.weight(1f).fillMaxWidth().border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(8.dp))
                ) {
                    Text(text = "Nenhuma necessidade de compra em aberto.", color = TextMuted, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(8.dp)),
                    verticalArrangement = Arrangement.spacedBy(if (isWide) 1.dp else 8.dp)
                ) {
                    if (isWide) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().background(DarkPanel2).padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Nº NC", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(110.dp))
                                Text(text = "Ref. Pedido", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(110.dp))
                                Text(text = "Itens da NC", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(text = "Data Geração", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(120.dp))
                                Text(text = "Status", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(95.dp))
                                Text(text = "Ações", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(170.dp))
                            }
                        }

                        items(filteredNCs) { n ->
                            // Load current count dynamically
                            var listCount by remember { mutableStateOf(emptyList<PurchaseRequirementItem>()) }
                            LaunchedEffect(n.id) {
                                viewModel.getNcItems(n.id).collect {
                                    listCount = it
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().background(DarkPanel).padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = n.num, color = AccentPrimary, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(110.dp))
                                Text(text = n.ref.ifEmpty { "—" }, color = TextLight, fontFamily = FontFamily.Monospace, fontSize = 12.sp, modifier = Modifier.width(110.dp))
                                Text(text = "${listCount.size} item(s) (${listCount.joinToString { it.codigo }})", color = TextLight, fontSize = 12.sp, maxLines = 1, modifier = Modifier.weight(1f).padding(end = 4.dp))
                                Text(text = n.dataCriacao, color = TextDark, fontSize = 12.sp, modifier = Modifier.width(120.dp))

                                val statusColor = if (n.status == "Pendente") WarningYellow else SuccessGreen
                                Box(modifier = Modifier.width(95.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                            .border(BorderStroke(0.5.dp, statusColor.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = n.status, color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Row(modifier = Modifier.width(170.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Button(
                                        onClick = {
                                            coroutineScope.launch {
                                                val items = viewModel.getNcItemsSync(n.id)
                                                editingNC = n
                                                editingItemsTemp = items
                                                showingAddEditDialog = true
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2),
                                        shape = RoundedCornerShape(4.dp),
                                        border = BorderStroke(1.dp, DarkBorder),
                                        modifier = Modifier.height(28.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = "Abrir", fontSize = 11.sp, color = TextLight)
                                    }

                                    Button(
                                        onClick = {
                                            coroutineScope.launch {
                                                val items = viewModel.getNcItemsSync(n.id)
                                                if (items.isEmpty()) {
                                                    viewModel.showToast("Adicione itens à necessidade de compra antes de gerar o pedido.")
                                                } else {
                                                    viewModel.pendingNCForPurchaseOrder = Pair(n, items)
                                                    viewModel.currentScreen = Screen.COMPRAS
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen.copy(alpha = 0.15f)),
                                        shape = RoundedCornerShape(4.dp),
                                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.3f)),
                                        modifier = Modifier.height(28.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = "Gerar PC", fontSize = 11.sp, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                    }

                                    IconButton(
                                        onClick = { viewModel.deleteRequirement(n.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Text(text = "🗑", color = DangerRed, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        // COMPACT SCREEN LIST (Mobile UI cards)
                        items(filteredNCs) { n ->
                            var listCount by remember { mutableStateOf(emptyList<PurchaseRequirementItem>()) }
                            LaunchedEffect(n.id) {
                                viewModel.getNcItems(n.id).collect {
                                    listCount = it
                                }
                            }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = DarkPanel),
                                border = BorderStroke(0.5.dp, DarkBorder),
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = n.num,
                                            color = AccentPrimary,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                        val statusColor = if (n.status == "Pendente") WarningYellow else SuccessGreen
                                        Box(
                                            modifier = Modifier
                                                .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                                .border(BorderStroke(0.5.dp, statusColor.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = n.status, color = statusColor, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Text(text = "Ref. Pedido Vend.: ", color = TextMuted, fontSize = 11.sp)
                                            Text(text = n.ref.ifEmpty { "Nenhum" }, color = TextLight, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Text(text = "Data Lanç.: ", color = TextMuted, fontSize = 11.sp)
                                            Text(text = n.dataCriacao, color = TextLight, fontSize = 11.sp)
                                        }
                                    }

                                    Divider(color = DarkBorder, thickness = 0.5.dp)

                                    Column {
                                        Text(text = "Itens mapeados (${listCount.size}):", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        listCount.forEach { item ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(text = item.codigo, color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.width(80.dp), maxLines = 1)
                                                Text(text = item.descricao, color = TextLight, fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1)
                                                Text(text = "${item.qtd} ${item.un}", color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                coroutineScope.launch {
                                                    val items = viewModel.getNcItemsSync(n.id)
                                                    editingNC = n
                                                    editingItemsTemp = items
                                                    showingAddEditDialog = true
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2),
                                            shape = RoundedCornerShape(4.dp),
                                            border = BorderStroke(1.dp, DarkBorder),
                                            modifier = Modifier.weight(1f).height(32.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text(text = "Ver / Editar", fontSize = 11.sp, color = TextLight)
                                        }

                                        Button(
                                            onClick = {
                                                coroutineScope.launch {
                                                    val items = viewModel.getNcItemsSync(n.id)
                                                    if (items.isEmpty()) {
                                                        viewModel.showToast("Adicione itens à necessidade de compra antes de gerar o pedido.")
                                                    } else {
                                                        viewModel.pendingNCForPurchaseOrder = Pair(n, items)
                                                        viewModel.currentScreen = Screen.COMPRAS
                                                    }
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier.weight(1.2f).height(32.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text(text = "Gerar Pedido (PC)", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        }

                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.size(32.dp).background(DangerRed.copy(alpha = 0.12f), RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DangerRed.copy(alpha = 0.25f)), RoundedCornerShape(4.dp)).clickable {
                                                viewModel.deleteRequirement(n.id)
                                            }
                                        ) {
                                            Text(text = "🗑", color = DangerRed, fontSize = 12.sp)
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

    if (showingAddEditDialog) {
        PurchaseRequirementDialog(
            requirement = editingNC,
            initialItems = editingItemsTemp,
            allProducts = products,
            onDismiss = { showingAddEditDialog = false },
            onSave = { req, items ->
                viewModel.saveRequirement(req, items)
                showingAddEditDialog = false
            }
        )
    }
}

@Composable
fun PurchaseRequirementDialog(
    requirement: PurchaseRequirement?,
    initialItems: List<PurchaseRequirementItem>,
    allProducts: List<Product>,
    onDismiss: () -> Unit,
    onSave: (PurchaseRequirement, List<PurchaseRequirementItem>) -> Unit
) {
    var num by remember { mutableStateOf(requirement?.num ?: "NC-${2026}-${String.format("%03d", (System.currentTimeMillis() % 1000).toInt())}") }
    var ref by remember { mutableStateOf(requirement?.ref ?: "") }
    var itemsList by remember { mutableStateOf(initialItems) }

    var itemQuery by remember { mutableStateOf("") }
    val matchingMaterials = remember(allProducts, itemQuery) {
        val q = itemQuery.trim()
        allProducts.filter { p ->
            (p.tipo == "Matéria-Prima" || p.tipo == "Insumo") &&
            (q.isNotEmpty() && (p.codigo.contains(q, ignoreCase = true) || p.descricao.contains(q, ignoreCase = true)))
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (itemsList.isEmpty()) return@Button
                    val r = PurchaseRequirement(
                        id = requirement?.id ?: 0,
                        num = num,
                        ref = ref.trim(),
                        dataCriacao = requirement?.dataCriacao ?: java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date()),
                        status = requirement?.status ?: "Pendente"
                    )
                    onSave(r, itemsList)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
            ) {
                Text(text = "Salvar NC")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancelar", color = TextMuted)
            }
        },
        title = {
            Text(text = "📦 Necessidade de Compra", color = TextLight, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        },
        containerColor = DarkPanel,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.widthIn(max = 500.dp).fillMaxWidth(0.95f).heightIn(max = 540.dp),
        text = {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = num, onValueChange = {}, label = { Text("Nº NC") }, modifier = Modifier.weight(1f), readOnly = true)
                    OutlinedTextField(value = ref, onValueChange = { ref = it }, label = { Text("Ref. Pedido de Venda") }, modifier = Modifier.weight(1f))
                }

                // Component Quick Add
                Text(text = "Filtro de Matéria-Prima ou Insumo:", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = itemQuery,
                    onValueChange = { itemQuery = it },
                    placeholder = { Text(text = "Filtrar por código ou descrição...") },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                )

                if (itemQuery.isNotEmpty() && matchingMaterials.isNotEmpty()) {
                    Card(colors = CardDefaults.cardColors(containerColor = DarkPanel2), modifier = Modifier.fillMaxWidth().height(100.dp).verticalScroll(rememberScrollState())) {
                        matchingMaterials.forEach { comp ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().clickable {
                                    if (itemsList.none { it.prodId == comp.id }) {
                                        itemsList = itemsList + PurchaseRequirementItem(
                                            ncId = requirement?.id ?: 0,
                                            prodId = comp.id,
                                            codigo = comp.codigo,
                                            descricao = comp.descricao,
                                            qtd = 1.0,
                                            un = comp.un
                                        )
                                    }
                                    itemQuery = ""
                                }.padding(8.dp)
                            ) {
                                Text(text = comp.codigo, color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.width(80.dp))
                                Text(text = comp.descricao, color = TextLight, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                Text(text = "+ Add", color = AccentPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Current lists
                Text(text = "Componentes especificados:", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                    modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())
                ) {
                    if (itemsList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                            Text(text = "Nenhum material inserido na necessidade.", color = TextDark, fontSize = 12.sp)
                        }
                    } else {
                        itemsList.forEachIndexed { index, it ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = it.codigo, color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.width(80.dp))
                                Text(text = it.descricao, color = TextLight, fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1)
                                QuantityEditField(
                                    initialValue = it.qtd,
                                    onValueChange = { q ->
                                        itemsList = itemsList.mapIndexed { idx, old ->
                                            if (idx == index) old.copy(qtd = q) else old
                                        }
                                    },
                                    label = "Qtd",
                                    modifier = Modifier.width(85.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = it.un, color = TextMuted, fontSize = 11.sp, modifier = Modifier.width(30.dp))
                                IconButton(onClick = { itemsList = itemsList.filterIndexed { i, _ -> i != index } }, modifier = Modifier.size(24.dp)) {
                                    Text(text = "✕", color = DangerRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun QuantityEditField(
    initialValue: Double,
    onValueChange: (Double) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    var textState by remember {
        val qtyStr = if (initialValue % 1.0 == 0.0) initialValue.toInt().toString() else initialValue.toString()
        mutableStateOf(qtyStr)
    }

    androidx.compose.runtime.LaunchedEffect(initialValue) {
        val currentParsed = textState.toDoubleOrNull() ?: 0.0
        if (initialValue != currentParsed) {
            textState = if (initialValue % 1.0 == 0.0) initialValue.toInt().toString() else initialValue.toString()
        }
    }

    OutlinedTextField(
        value = textState,
        onValueChange = { newValue ->
            var cleanValue = newValue.replace(',', '.')
            if (cleanValue.isEmpty()) {
                textState = ""
                onValueChange(0.0)
            } else {
                if (cleanValue.length > 1 && cleanValue.startsWith("0") && cleanValue[1].isDigit()) {
                    cleanValue = cleanValue.substring(1)
                }
                if (cleanValue.length > 2 && cleanValue.startsWith("-0") && cleanValue[2].isDigit()) {
                    cleanValue = "-" + cleanValue.substring(2)
                }
                if (cleanValue.toDoubleOrNull() != null || cleanValue == "." || cleanValue == "-") {
                    textState = cleanValue
                    val parsed = cleanValue.toDoubleOrNull()
                    if (parsed != null) {
                        onValueChange(parsed)
                    }
                }
            }
        },
        label = { Text(label) },
        modifier = modifier,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp)
    )
}
