package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.*
import com.example.ui.ErpViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ComprasScreen(viewModel: ErpViewModel) {
    val purchaseOrders by viewModel.purchaseOrders.collectAsState()
    val suppliers by viewModel.contacts.collectAsState()
    val products by viewModel.products.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showingAddEditDialog by remember { mutableStateOf(false) }

    var editingPO by remember { mutableStateOf<PurchaseOrder?>(null) }
    var editingItemsTemp by remember { mutableStateOf<List<PurchaseOrderItem>>(emptyList()) }

    var viewingPO by remember { mutableStateOf<PurchaseOrder?>(null) }
    var viewingItemsTemp by remember { mutableStateOf<List<PurchaseOrderItem>>(emptyList()) }
    var showingDetailsDialog by remember { mutableStateOf(false) }

    val filteredPOs = remember(purchaseOrders, searchQuery) {
        val q = searchQuery.trim()
        purchaseOrders.filter { p ->
            q.isEmpty() ||
            p.num.contains(q, ignoreCase = true) ||
            p.fornNome.contains(q, ignoreCase = true)
        }
    }

    val coroutineContext = rememberCoroutineScope()

    LaunchedEffect(viewModel.pendingNCForPurchaseOrder) {
        val pending = viewModel.pendingNCForPurchaseOrder
        if (pending != null) {
            val (nc, ncItems) = pending
            editingPO = PurchaseOrder(
                id = 0,
                num = "PC-2026-${String.format("%03d", (System.currentTimeMillis() % 1000).toInt())}",
                fornId = 0,
                fornNome = "",
                prazo = "30 dias",
                cond = "",
                ncOrig = nc.num,
                status = "Aguardando"
            )
            editingItemsTemp = ncItems.map { ncItem ->
                val prodPrice = products.find { it.id == ncItem.prodId }?.valor ?: 0.0
                PurchaseOrderItem(
                    id = 0,
                    pcId = 0,
                    prodId = ncItem.prodId,
                    codigo = ncItem.codigo,
                    descricao = ncItem.descricao,
                    qtd = ncItem.qtd,
                    un = ncItem.un,
                    vunit = prodPrice
                )
            }
            showingAddEditDialog = true
            viewModel.pendingNCForPurchaseOrder = null
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth > 720.dp
        val paddingVal = if (isWide) 24.dp else 12.dp

        Column(modifier = Modifier.fillMaxSize().padding(paddingVal)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Text(
                    text = "Pedidos de Compra (PC)",
                    fontSize = if (isWide) 16.sp else 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextLight
                )
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        editingPO = null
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
                        text = if (isWide) "Novo Pedido Compra" else "Novo",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(text = if (isWide) "Buscar por número, fornecedor ou material..." else "Pesquisar...", color = TextDark, fontSize = 12.sp) },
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

            if (filteredPOs.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.weight(1f).fillMaxWidth().border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(8.dp))
                ) {
                    Text(text = "Nenhum pedido de compra registrado.", color = TextMuted, fontSize = 13.sp)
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
                                Text(text = "Nº PC", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(110.dp))
                                Text(text = "Fornecedor", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                                Text(text = "Valor Total", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                                Text(text = "Prazo Entrega", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(110.dp))
                                Text(text = "NC Origem", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
                                Text(text = "Status", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(95.dp))
                                Text(text = "Ações", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(130.dp))
                            }
                        }

                        items(filteredPOs) { p ->
                            var itemFlowList by remember { mutableStateOf<List<PurchaseOrderItem>>(emptyList()) }
                            LaunchedEffect(p.id) {
                                viewModel.getPcItems(p.id).collect {
                                    itemFlowList = it
                                }
                            }

                            val totalSum = remember(itemFlowList) {
                                itemFlowList.sumOf { it.qtd * it.vunit }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().background(DarkPanel).padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = p.num, color = AccentPrimary, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(110.dp))
                                Text(text = p.fornNome, color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1.2f))
                                Text(text = "R$ %.2f".format(totalSum), color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                                Text(text = p.prazo, color = TextLight, fontSize = 12.sp, modifier = Modifier.width(110.dp))
                                Text(text = p.ncOrig.ifEmpty { "—" }, color = TextDark, fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.width(100.dp))

                                val statusColor = if (p.status == "Recebido") SuccessGreen else AccentSecondary
                                Box(modifier = Modifier.width(95.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                            .border(BorderStroke(0.5.dp, statusColor.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = p.status, color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Row(modifier = Modifier.width(130.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(28.dp).background(DarkPanel2, RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp)).clickable {
                                            coroutineContext.launch {
                                                viewModel.getPcItems(p.id).collect {
                                                    viewingPO = p
                                                    viewingItemsTemp = it
                                                    showingDetailsDialog = true
                                                }
                                            }
                                        }
                                    ) {
                                        Text(text = "👁", color = TextLight, fontSize = 12.sp)
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(28.dp).background(DarkPanel2, RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp)).clickable {
                                            coroutineContext.launch {
                                                viewModel.getPcItems(p.id).collect {
                                                    editingPO = p
                                                    editingItemsTemp = it
                                                    showingAddEditDialog = true
                                                }
                                            }
                                        }
                                    ) {
                                        Text(text = "✏", color = TextLight, fontSize = 12.sp)
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(28.dp).background(DangerRed.copy(alpha = 0.15f), RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp)).clickable {
                                            viewModel.deletePurchaseOrder(p.id)
                                        }
                                    ) {
                                        Text(text = "🗑", color = DangerRed, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        // COMPACT SCREEN LIST (Mobile UI cards)
                        items(filteredPOs) { p ->
                            var itemFlowList by remember { mutableStateOf<List<PurchaseOrderItem>>(emptyList()) }
                            LaunchedEffect(p.id) {
                                viewModel.getPcItems(p.id).collect {
                                    itemFlowList = it
                                }
                            }

                            val totalSum = remember(itemFlowList) {
                                itemFlowList.sumOf { it.qtd * it.vunit }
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
                                            text = p.num,
                                            color = AccentPrimary,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                        val statusColor = if (p.status == "Recebido") SuccessGreen else AccentSecondary
                                        Box(
                                            modifier = Modifier
                                                .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                                .border(BorderStroke(0.5.dp, statusColor.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = p.status, color = statusColor, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Text(
                                        text = p.fornNome,
                                        color = TextLight,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Text(text = "NC Origem: ", color = TextMuted, fontSize = 11.sp)
                                            Text(text = p.ncOrig.ifEmpty { "Nenhum" }, color = TextLight, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Text(text = "Prazo: ", color = TextMuted, fontSize = 11.sp)
                                            Text(text = p.prazo, color = TextLight, fontSize = 11.sp)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = "Valor Total: ", color = TextMuted, fontSize = 11.sp)
                                            Text(
                                                text = "R$ %.2f".format(totalSum),
                                                color = SuccessGreen,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Divider(color = DarkBorder, thickness = 0.5.dp)

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                coroutineContext.launch {
                                                    viewModel.getPcItems(p.id).collect {
                                                        viewingPO = p
                                                        viewingItemsTemp = it
                                                        showingDetailsDialog = true
                                                    }
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2),
                                            shape = RoundedCornerShape(4.dp),
                                            border = BorderStroke(1.dp, DarkBorder),
                                            modifier = Modifier.weight(1f).height(32.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text(text = "Ver", fontSize = 11.sp, color = TextLight)
                                        }

                                        Button(
                                            onClick = {
                                                coroutineContext.launch {
                                                    viewModel.getPcItems(p.id).collect {
                                                        editingPO = p
                                                        editingItemsTemp = it
                                                        showingAddEditDialog = true
                                                    }
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary.copy(alpha = 0.85f)),
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier.weight(1.1f).height(32.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text(text = "Editar", fontSize = 11.sp, color = Color.White)
                                        }

                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.size(32.dp).background(DangerRed.copy(alpha = 0.12f), RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp)).clickable {
                                                viewModel.deletePurchaseOrder(p.id)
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
        PurchaseOrderDialog(
            po = editingPO,
            initialItems = editingItemsTemp,
            allSuppliers = suppliers.filter { it.tipo == "Fornecedor" || it.tipo == "Ambos" },
            allProducts = products,
            onDismiss = { showingAddEditDialog = false },
            onSave = { po, items ->
                viewModel.savePurchaseOrder(po, items)
                showingAddEditDialog = false
            },
            showToast = { viewModel.showToast(it) }
        )
    }

    if (showingDetailsDialog) {
        val po = viewingPO
        if (po != null) {
            PurchaseOrderDetailsDialog(
                po = po,
                items = viewingItemsTemp,
                onDismiss = { showingDetailsDialog = false }
            )
        }
    }
}

@Composable
fun PurchaseOrderDialog(
    po: PurchaseOrder?,
    initialItems: List<PurchaseOrderItem>,
    allSuppliers: List<FornecedorCliente>,
    allProducts: List<Product>,
    onDismiss: () -> Unit,
    onSave: (PurchaseOrder, List<PurchaseOrderItem>) -> Unit,
    showToast: (String) -> Unit
) {
    var num by remember { mutableStateOf(po?.num ?: "PC-${2026}-${String.format("%03d", (System.currentTimeMillis() % 1000).toInt())}") }
    var selectedFornId by remember { mutableStateOf(po?.fornId ?: 0) }
    var fornNome by remember { mutableStateOf(po?.fornNome ?: "") }
    var prazo by remember { mutableStateOf(convertToDdMmYy(po?.prazo)) }
    var cond by remember { mutableStateOf(po?.cond ?: "") }
    var ncOrig by remember { mutableStateOf(po?.ncOrig ?: "") }
    var status by remember { mutableStateOf(po?.status ?: "Enviado") }
    var itemsList by remember { mutableStateOf(initialItems) }

    var itemQuery by remember { mutableStateOf("") }
    val matchingMaterials = remember(allProducts, itemQuery) {
        val q = itemQuery.trim()
        allProducts.filter { p ->
            q.isNotEmpty() && (p.codigo.contains(q, ignoreCase = true) || p.descricao.contains(q, ignoreCase = true))
        }
    }

    val finalGrandTotal = remember(itemsList) {
        itemsList.sumOf { it.qtd * it.vunit }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DarkBorder),
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = "🛒 Pedido de Compra",
                    color = TextLight,
                    fontSize = 15.sp,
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = num, onValueChange = {}, label = { Text("Nº PC") }, modifier = Modifier.weight(0.8f), readOnly = true)
                        DatePickerField(value = prazo, onValueChange = { prazo = it }, label = "Prazo de Entrega", modifier = Modifier.weight(1.2f))
                    }

                    // Supplier selects box list
                    var fornDropdown by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = if (fornNome.isEmpty()) "Selecionar Fornecedor..." else fornNome,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Fornecedor *") },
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
                                .clickable { fornDropdown = true }
                        )
                        DropdownMenu(expanded = fornDropdown, onDismissRequest = { fornDropdown = false }, modifier = Modifier.background(DarkPanel)) {
                            if (allSuppliers.isEmpty()) {
                                DropdownMenuItem(text = { Text("Nenhum fornecedor cadastrado.", color = TextMuted) }, onClick = {})
                            } else {
                                allSuppliers.forEach { f ->
                                    DropdownMenuItem(
                                        text = { Text("${f.doc} - ${f.razao}", color = TextLight) },
                                        onClick = {
                                            selectedFornId = f.id
                                            fornNome = f.razao
                                            fornDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = cond, onValueChange = { cond = it }, label = { Text("Condições Negociadas") }, modifier = Modifier.weight(1.2f))
                        OutlinedTextField(value = ncOrig, onValueChange = { ncOrig = it }, label = { Text("NC Origem (opcional)") }, modifier = Modifier.weight(1.0f))
                    }

                    // Add component item search
                    Text(text = "Adicionar Produto/Material:", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = itemQuery,
                        onValueChange = { itemQuery = it },
                        placeholder = { Text(text = "Filtrar por código ou descrição...") },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    )

                    if (itemQuery.isNotEmpty() && matchingMaterials.isNotEmpty()) {
                        Card(colors = CardDefaults.cardColors(containerColor = DarkPanel2), modifier = Modifier.fillMaxWidth().height(100.dp).verticalScroll(rememberScrollState())) {
                            matchingMaterials.forEach { p ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        if (itemsList.none { it.prodId == p.id }) {
                                            itemsList = itemsList + PurchaseOrderItem(
                                                pcId = po?.id ?: 0,
                                                prodId = p.id,
                                                codigo = p.codigo,
                                                descricao = p.descricao,
                                                qtd = 1.0,
                                                un = p.un,
                                                vunit = p.valor
                                            )
                                        }
                                        itemQuery = ""
                                    }.padding(8.dp)
                                ) {
                                    Text(text = p.codigo, color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.width(80.dp))
                                    Text(text = p.descricao, color = TextLight, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                    Text(text = "+ Add", color = AccentPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Products lists
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (itemsList.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                Text(text = "Nenhum item inserido no pedido.", color = TextDark, fontSize = 12.sp)
                            }
                        } else {
                            itemsList.forEachIndexed { index, it ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                                        Text(text = it.codigo, color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(text = it.descricao, color = TextLight, fontSize = 10.sp, maxLines = 1)
                                    }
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
                                    QuantityEditField(
                                        initialValue = it.vunit,
                                        onValueChange = { v ->
                                            itemsList = itemsList.mapIndexed { idx, old ->
                                                if (idx == index) old.copy(vunit = v) else old
                                            }
                                        },
                                        label = "Vl.Unit",
                                        modifier = Modifier.width(95.dp)
                                    )
                                    IconButton(onClick = { itemsList = itemsList.filterIndexed { i, _ -> i != index } }, modifier = Modifier.size(24.dp)) {
                                        Text(text = "✕", color = DangerRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "TOTAL COMPILADO:", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(text = "R$ %.2f".format(finalGrandTotal), color = AccentPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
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
                            if (fornNome.isEmpty()) {
                                showToast("Selecione um fornecedor para o pedido.")
                                return@Button
                            }
                            if (itemsList.isEmpty()) {
                                showToast("O pedido deve ter pelo menos um item.")
                                return@Button
                            }
                            val p = PurchaseOrder(
                                id = po?.id ?: 0,
                                num = num,
                                fornId = selectedFornId,
                                fornNome = fornNome,
                                prazo = prazo,
                                cond = cond.trim(),
                                ncOrig = ncOrig.trim(),
                                status = status
                            )
                            onSave(p, itemsList)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
                    ) {
                        Text(text = "Emitir Pedido")
                    }
                }
            }
        }
    }
}

@Composable
fun PurchaseOrderDetailsDialog(
    po: PurchaseOrder,
    items: List<PurchaseOrderItem>,
    onDismiss: () -> Unit
) {
    val totalSum = remember(items) {
        items.sumOf { it.qtd * it.vunit }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkPanel),
            border = BorderStroke(1.dp, DarkBorder),
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    Text(
                        text = "📋 Detalhes do Pedido de Compra",
                        color = TextLight,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Text("✕", color = TextLight, fontSize = 14.sp)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                        border = BorderStroke(0.5.dp, DarkBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(text = "Número PC: ", color = TextMuted, fontSize = 12.sp, modifier = Modifier.width(120.dp))
                                Text(text = po.num, color = AccentPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(text = "Fornecedor: ", color = TextMuted, fontSize = 12.sp, modifier = Modifier.width(120.dp))
                                Text(text = po.fornNome, color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(text = "Prazo de Entrega: ", color = TextMuted, fontSize = 12.sp, modifier = Modifier.width(120.dp))
                                Text(text = po.prazo, color = TextLight, fontSize = 12.sp)
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(text = "Condições: ", color = TextMuted, fontSize = 12.sp, modifier = Modifier.width(120.dp))
                                Text(text = po.cond.ifEmpty { "Não informada" }, color = TextLight, fontSize = 12.sp)
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(text = "NC Origem: ", color = TextMuted, fontSize = 12.sp, modifier = Modifier.width(120.dp))
                                Text(text = po.ncOrig.ifEmpty { "Nenhuma" }, color = TextLight, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "Status: ", color = TextMuted, fontSize = 12.sp, modifier = Modifier.width(120.dp))
                                val statusColor = if (po.status == "Recebido") SuccessGreen else AccentSecondary
                                Box(
                                    modifier = Modifier
                                        .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                        .border(BorderStroke(0.5.dp, statusColor.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(text = po.status, color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Text(
                        text = "Itens do Pedido (${items.size})",
                        color = TextLight,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    if (items.isEmpty()) {
                        Text(text = "Nenhum item associado a este pedido.", color = TextMuted, fontSize = 12.sp)
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items.forEach { item ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = DarkPanel2.copy(alpha = 0.5f)),
                                    border = BorderStroke(0.5.dp, DarkBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = item.codigo,
                                                color = AccentSecondary,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${item.qtd} ${item.un}",
                                                color = TextLight,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(text = item.descricao, color = TextLight, fontSize = 12.sp)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(text = "Vl. Unit: R$ %.2f".format(item.vunit), color = TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                            Text(text = "Total: R$ %.2f".format(item.qtd * item.vunit), color = SuccessGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Divider(color = DarkBorder, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "VALOR TOTAL:", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(text = "R$ %.2f".format(totalSum), color = SuccessGreen, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val context = androidx.compose.ui.platform.LocalContext.current
                        Button(
                            onClick = {
                                printPurchaseOrder(context, po, items)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentSecondary),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(text = "🖨️ Imprimir / PDF", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(text = "Fechar", color = Color.White)
                        }
                    }
                }
            }
        }
    }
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

private fun printPurchaseOrder(context: Context, po: PurchaseOrder, items: List<PurchaseOrderItem>) {
    val webView = WebView(context)
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
            val jobName = "Pedido_Compra_${po.num}"
            val printAdapter = view.createPrintDocumentAdapter(jobName)
            printManager.print(jobName, printAdapter, PrintAttributes.Builder().build())
        }
    }

    val html = generatePurchaseOrderHtml(po, items)
    webView.loadDataWithBaseURL(null, html, "text/html; charset=utf-8", "UTF-8", null)
}

private fun generatePurchaseOrderHtml(po: PurchaseOrder, items: List<PurchaseOrderItem>): String {
    val itemsRowsHtml = StringBuilder()
    var grandTotal = 0.0
    items.forEach { item ->
        val totalItem = item.qtd * item.vunit
        grandTotal += totalItem
        itemsRowsHtml.append("""
            <tr>
                <td>${item.codigo}</td>
                <td>${item.descricao}</td>
                <td class="text-center">${if (item.qtd % 1.0 == 0.0) item.qtd.toInt().toString() else item.qtd.toString()}</td>
                <td class="text-center">${item.un}</td>
                <td class="text-right">R$ ${"%.2f".format(item.vunit)}</td>
                <td class="text-right">R$ ${"%.2f".format(totalItem)}</td>
            </tr>
        """.trimIndent())
    }

    return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8">
            <title>Pedido de Compra ${po.num}</title>
            <style>
                body {
                    font-family: Arial, sans-serif;
                    margin: 20px;
                    color: #333;
                    font-size: 12px;
                    line-height: 1.4;
                }
                .header-table {
                    width: 100%;
                    border-collapse: collapse;
                    margin-bottom: 20px;
                }
                .header-table td {
                    padding: 5px;
                    vertical-align: top;
                }
                .title {
                    font-size: 18px;
                    font-weight: bold;
                    color: #1a1a2e;
                    text-transform: uppercase;
                    margin: 0;
                }
                .doc-num {
                    font-size: 14px;
                    color: #ff3366;
                    font-weight: bold;
                    margin-top: 5px;
                }
                .section-title {
                    background-color: #1a1a2e;
                    color: #ffffff;
                    padding: 6px 10px;
                    font-weight: bold;
                    font-size: 11px;
                    margin-top: 15px;
                    margin-bottom: 8px;
                    text-transform: uppercase;
                    border-radius: 3px;
                }
                .info-table {
                    width: 100%;
                    border-collapse: collapse;
                    margin-bottom: 10px;
                }
                .info-table td {
                    padding: 4px 8px;
                    border: 1px solid #e0e0e0;
                }
                .info-label {
                    font-weight: bold;
                    color: #555;
                    width: 25%;
                }
                .items-table {
                    width: 100%;
                    border-collapse: collapse;
                    margin-top: 10px;
                }
                .items-table th {
                    background-color: #f2f2f2;
                    border: 1px solid #d0d0d0;
                    padding: 8px;
                    text-align: left;
                    font-weight: bold;
                }
                .items-table td {
                    border: 1px solid #e0e0e0;
                    padding: 8px;
                }
                .text-right {
                    text-align: right;
                }
                .text-center {
                    text-align: center;
                }
                .totals-section {
                    margin-top: 15px;
                    text-align: right;
                    font-size: 14px;
                }
                .grand-total {
                    font-size: 16px;
                    font-weight: bold;
                    color: #00cc66;
                }
                .footer {
                    margin-top: 40px;
                    text-align: center;
                    font-size: 10px;
                    color: #777;
                }
                .signatures {
                    margin-top: 50px;
                    width: 100%;
                    border-collapse: collapse;
                }
                .signatures td {
                    width: 50%;
                    text-align: center;
                    padding: 20px;
                }
                .signature-line {
                    width: 80%;
                    border-top: 1px solid #000;
                    margin: 0 auto;
                    padding-top: 5px;
                }
            </style>
        </head>
        <body>
            <table class="header-table">
                <tr>
                    <td>
                        <div class="title">IndustrialERP</div>
                        <div style="font-size: 10px; color: #555;">Soluções de Manufatura e Controle Industrial</div>
                    </td>
                    <td class="text-right">
                        <div class="title">Pedido de Compra</div>
                        <div class="doc-num">Nº ${po.num}</div>
                        <div style="font-size: 10px; color: #555;">Status: ${po.status}</div>
                    </td>
                </tr>
            </table>

            <div class="section-title">Dados do Fornecedor</div>
            <table class="info-table">
                <tr>
                    <td class="info-label">Razão Social:</td>
                    <td>${po.fornNome}</td>
                </tr>
            </table>

            <div class="section-title">Condições Comerciais</div>
            <table class="info-table">
                <tr>
                    <td class="info-label">Prazo de Entrega:</td>
                    <td>${po.prazo}</td>
                    <td class="info-label">Condição de Pagto:</td>
                    <td>${po.cond.ifEmpty { "Não informada" }}</td>
                </tr>
                <tr>
                    <td class="info-label">NC de Origem:</td>
                    <td>${po.ncOrig.ifEmpty { "Não vinculada" }}</td>
                    <td class="info-label">Data de Emissão:</td>
                    <td>2026-06-24</td>
                </tr>
            </table>

            <div class="section-title">Itens do Pedido</div>
            <table class="items-table">
                <thead>
                    <tr>
                        <th>Código</th>
                        <th>Descrição</th>
                        <th class="text-center">Qtd</th>
                        <th class="text-center">Un</th>
                        <th class="text-right">Valor Unitário</th>
                        <th class="text-right">Total Item</th>
                    </tr>
                </thead>
                <tbody>
                    $itemsRowsHtml
                </tbody>
            </table>

            <div class="totals-section">
                <strong>VALOR TOTAL DO PEDIDO: </strong>
                <span class="grand-total">R$ ${"%.2f".format(grandTotal)}</span>
            </div>

            <table class="signatures">
                <tr>
                    <td>
                        <div class="signature-line">
                            <strong>Setor de Compras</strong><br>
                            IndustrialERP Ltda
                        </div>
                    </td>
                    <td>
                        <div class="signature-line">
                            <strong>Fornecedor (Aceite)</strong><br>
                            ${po.fornNome}
                        </div>
                    </td>
                </tr>
            </table>

            <div class="footer">
                Gerado pelo IndustrialERP em 24/06/2026. Documento comercial sem valor fiscal.
            </div>
        </body>
        </html>
    """.trimIndent()
}
