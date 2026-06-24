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
import com.example.data.FornecedorCliente
import com.example.data.Product
import com.example.data.SalesOrder
import com.example.ui.ErpViewModel
import com.example.ui.theme.*

@Composable
fun SalesOrdersScreen(viewModel: ErpViewModel) {
    val salesOrders by viewModel.salesOrders.collectAsState()
    val customers by viewModel.contacts.collectAsState()
    val products by viewModel.products.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("Todos Status") }

    var showingAddEditDialog by remember { mutableStateOf(false) }
    var editingOrder by remember { mutableStateOf<SalesOrder?>(null) }
    var showingPrintPreview by remember { mutableStateOf<SalesOrder?>(null) }

    LaunchedEffect(viewModel.pendingEditSalesOrderId, salesOrders) {
        val targetId = viewModel.pendingEditSalesOrderId
        if (targetId != null) {
            val order = salesOrders.find { it.id == targetId }
            if (order != null) {
                editingOrder = order
                showingAddEditDialog = true
            }
            viewModel.pendingEditSalesOrderId = null
        }
    }

    val filteredOrders = remember(salesOrders, searchQuery, selectedStatusFilter) {
        val query = searchQuery.trim()
        salesOrders.filter { o ->
            val matchQuery = query.isEmpty() ||
                    o.num.contains(query, ignoreCase = true) ||
                    o.razao.contains(query, ignoreCase = true) ||
                    o.produtoNome.contains(query, ignoreCase = true)
            val matchStatus = selectedStatusFilter == "Todos Status" || o.status == selectedStatusFilter
            matchQuery && matchStatus
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth > 720.dp
        val paddingVal = if (isWide) 24.dp else 12.dp

        Column(modifier = Modifier.fillMaxSize().padding(paddingVal)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                Text(text = "Pedidos de Venda", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextLight)
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        editingOrder = null
                        showingAddEditDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "A", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Novo", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(text = "Buscar pedido, cliente...", color = TextDark, fontSize = 12.sp) },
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

                var dropExp by remember { mutableStateOf(false) }
                Box {
                    Button(
                        onClick = { dropExp = true },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkPanel),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, DarkBorder),
                        modifier = Modifier.height(44.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(text = selectedStatusFilter, fontSize = 11.sp, color = TextLight)
                    }
                    DropdownMenu(expanded = dropExp, onDismissRequest = { dropExp = false }, modifier = Modifier.background(DarkPanel)) {
                        listOf("Todos Status", "Em Aberto", "Em Produção", "Ag. Material", "Concluído").forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(text = opt, color = TextLight, fontSize = 12.sp) },
                                onClick = {
                                    selectedStatusFilter = opt
                                    dropExp = false
                                }
                            )
                        }
                    }
                }
            }

            if (filteredOrders.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.weight(1f).fillMaxWidth().border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(8.dp))
                ) {
                    Text(text = "Nenhum pedido de venda registrado.", color = TextMuted, fontSize = 12.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(8.dp)),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    if (isWide) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().background(DarkPanel2).padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Nº Pedido", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(90.dp))
                                Text(text = "Cliente / Contato", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(text = "Produto / Qtd", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(text = "Total Líquido", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
                                Text(text = "Status", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(95.dp))
                                Text(text = "Ações", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(110.dp))
                            }
                        }

                        items(filteredOrders) { o ->
                            Row(
                                modifier = Modifier.fillMaxWidth().background(DarkPanel).padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.width(90.dp)) {
                                    Text(text = o.num, color = AccentPrimary, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(text = o.serie.ifEmpty { "S/ Série" }, color = TextDark, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }

                                Column(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                                    Text(text = o.razao, color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text(text = o.contato, color = TextDark, fontSize = 10.sp)
                                }

                                Column(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                                    Text(text = o.produtoNome, color = TextLight, fontSize = 12.sp)
                                    Text(text = "Quantidade: %.1f".format(o.qtd), color = TextDark, fontSize = 10.sp)
                                }

                                Text(
                                    text = "R$ %.2f".format(o.total),
                                    color = AccentSecondary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(100.dp)
                                )

                                val statusColor = when (o.status) {
                                    "Concluído" -> SuccessGreen
                                    "Em Produção" -> AccentSecondary
                                    "Ag. Material" -> WarningYellow
                                    else -> TextMuted
                                }

                                Box(modifier = Modifier.width(95.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                            .border(BorderStroke(0.5.dp, statusColor.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = o.status, color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Row(modifier = Modifier.width(110.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(28.dp).background(DarkPanel2, RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp)).clickable {
                                            editingOrder = o
                                            showingAddEditDialog = true
                                        }
                                    ) {
                                        Text(text = "✏", color = TextLight, fontSize = 12.sp)
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(28.dp).background(DarkPanel2, RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp)).clickable {
                                            showingPrintPreview = o
                                        }
                                    ) {
                                        Text(text = "🖨", color = AccentPrimary, fontSize = 12.sp)
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(28.dp).background(DangerRed.copy(alpha = 0.15f), RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DangerRed.copy(alpha = 0.3f)), RoundedCornerShape(4.dp)).clickable {
                                            viewModel.deleteSalesOrder(o)
                                        }
                                    ) {
                                        Text(text = "🗑", color = DangerRed, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        // Compact List for Smartphones
                        items(filteredOrders) { o ->
                            val statusColor = when (o.status) {
                                "Concluído" -> SuccessGreen
                                "Em Produção" -> AccentSecondary
                                "Ag. Material" -> WarningYellow
                                else -> TextMuted
                            }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = DarkPanel),
                                border = BorderStroke(0.5.dp, DarkBorder),
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Pedido " + o.num,
                                            color = AccentPrimary,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                        Box(
                                            modifier = Modifier
                                                .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                                .border(BorderStroke(0.5.dp, statusColor.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = o.status, color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Cliente: " + o.razao,
                                        color = TextLight,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Produto: " + o.produtoNome + " • %.1f un".format(o.qtd),
                                        color = TextLight,
                                        fontSize = 11.sp
                                    )
                                    if (o.contato.isNotEmpty()) {
                                        Text(
                                            text = "Contato: " + o.contato,
                                            color = TextDark,
                                            fontSize = 10.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Total R$ %.2f".format(o.total),
                                            color = AccentSecondary,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text(
                                                text = "✏ Editar",
                                                color = TextLight,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.clickable {
                                                    editingOrder = o
                                                    showingAddEditDialog = true
                                                }
                                            )
                                            Text(
                                                text = "🖨 Imprimir",
                                                color = AccentPrimary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.clickable {
                                                    showingPrintPreview = o
                                                }
                                            )
                                            Text(
                                                text = "🗑 Excluir",
                                                color = DangerRed,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.clickable {
                                                    viewModel.deleteSalesOrder(o)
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

    // Modal forms dialogs
    if (showingAddEditDialog) {
        SalesOrderDialog(
            order = editingOrder,
            allCustomers = customers.filter { it.tipo == "Cliente" || it.tipo == "Ambos" },
            allProducts = products,
            onDismiss = { showingAddEditDialog = false },
            onSave = { o ->
                viewModel.saveSalesOrder(o)
                showingAddEditDialog = false
            }
        )
    }

    showingPrintPreview?.let { o ->
        ReceiptPrintDialog(order = o, products = products, onDismiss = { showingPrintPreview = null })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesOrderDialog(
    order: SalesOrder?,
    allCustomers: List<FornecedorCliente>,
    allProducts: List<Product>,
    onDismiss: () -> Unit,
    onSave: (SalesOrder) -> Unit
) {
    var num by remember { mutableStateOf(order?.num ?: "#${2026}-${String.format("%03d", (System.currentTimeMillis() % 1000).toInt())}") }
    var serie by remember { mutableStateOf(order?.serie ?: "") }
    var dataCriacao by remember { mutableStateOf(convertToDdMmYy(order?.dataCriacao)) }
    var selectedClienteId by remember { mutableStateOf(order?.clienteId ?: 0) }
    var cnpj by remember { mutableStateOf(order?.cnpj ?: "") }
    var razao by remember { mutableStateOf(order?.razao ?: "") }
    var contato by remember { mutableStateOf(order?.contato ?: "") }
    var selectedProdutoId by remember { mutableStateOf(order?.produtoId ?: 0) }
    var produtoNome by remember { mutableStateOf(order?.produtoNome ?: "") }
    var qtd by remember { mutableStateOf(order?.qtd?.toString() ?: "1") }
    var vunit by remember { mutableStateOf(order?.vunit?.toString() ?: "0") }
    var desc by remember { mutableStateOf(order?.desc?.toString() ?: "0") }
    var pagamento by remember { mutableStateOf(order?.pagamento ?: "À Vista") }
    var prazo by remember { mutableStateOf(order?.prazo?.toString() ?: "30") }
    var frete by remember { mutableStateOf(order?.frete ?: "CIF") }
    var status by remember { mutableStateOf(order?.status ?: "Em Aberto") }
    var obs by remember { mutableStateOf(order?.obs ?: "") }

    // Multipliers sum calculations in real-time
    val totalCalculated = remember(qtd, vunit, desc) {
        val qVal = qtd.toDoubleOrNull() ?: 0.0
        val vVal = vunit.toDoubleOrNull() ?: 0.0
        val dVal = desc.toDoubleOrNull() ?: 0.0
        qVal * vVal * (1.0 - dVal / 100.0)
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
                    text = if (order == null) "📋 Novo Pedido de Venda" else "📋 Editar Pedido #${order.num}",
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = num, onValueChange = { num = it }, label = { Text("Nº Pedido") }, modifier = Modifier.weight(1f), readOnly = true)
                        OutlinedTextField(value = serie, onValueChange = { serie = it }, label = { Text("Série") }, modifier = Modifier.weight(0.8f))
                        DatePickerField(value = dataCriacao, onValueChange = { dataCriacao = it }, label = "Emissão", modifier = Modifier.weight(1.2f))
                    }

                    // Customer selection box
                    Text(text = "Comprador / Destinatário", color = AccentPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    var customerDropNew by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = if (razao.isEmpty()) "Selecionar Cliente..." else razao,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Cliente *") },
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
                                .clickable { customerDropNew = true }
                        )
                        DropdownMenu(expanded = customerDropNew, onDismissRequest = { customerDropNew = false }, modifier = Modifier.background(DarkPanel).heightIn(max = 240.dp)) {
                            if (allCustomers.isEmpty()) {
                                DropdownMenuItem(text = { Text("Nenhum cliente cadastrado.", color = TextMuted) }, onClick = {})
                            } else {
                                allCustomers.forEach { c ->
                                    DropdownMenuItem(
                                        text = { Text("${c.doc} - ${c.razao}", color = TextLight) },
                                        onClick = {
                                            selectedClienteId = c.id
                                            cnpj = c.doc
                                            razao = c.razao
                                            contato = c.fantasia.ifEmpty { c.razao }
                                            customerDropNew = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = cnpj,
                            onValueChange = { cnpj = it },
                            label = { Text("CNPJ / CPF") },
                            modifier = Modifier.weight(1.2f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentSecondary, unfocusedBorderColor = DarkBorder)
                        )
                        OutlinedTextField(value = contato, onValueChange = { contato = it }, label = { Text("Contato") }, modifier = Modifier.weight(1f))
                    }

                    // Product selection box
                    Text(text = "Especificações do Produto", color = AccentPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    var productDropNew by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = if (produtoNome.isEmpty()) "Selecionar Produto..." else produtoNome,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Produto *") },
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
                                .clickable { productDropNew = true }
                        )
                        DropdownMenu(expanded = productDropNew, onDismissRequest = { productDropNew = false }, modifier = Modifier.background(DarkPanel).heightIn(max = 240.dp)) {
                            if (allProducts.isEmpty()) {
                                DropdownMenuItem(text = { Text("Nenhum produto cadastrado.", color = TextMuted) }, onClick = {})
                            } else {
                                allProducts.forEach { p ->
                                    DropdownMenuItem(
                                        text = { Text("${p.codigo} - ${p.descricao}", color = TextLight) },
                                        onClick = {
                                            selectedProdutoId = p.id
                                            produtoNome = p.codigo + " — " + p.descricao
                                            vunit = p.valor.toString()
                                            productDropNew = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = qtd, onValueChange = { qtd = it }, label = { Text("Quantidade") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = vunit, onValueChange = { vunit = it }, label = { Text("Valor Unitário") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1.2f))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Desconto (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = "R$ %.2f".format(totalCalculated), onValueChange = {}, label = { Text("Valor Total") }, modifier = Modifier.weight(1.2f), readOnly = true, textStyle = LocalTextStyle.current.copy(color = AccentPrimary, fontWeight = FontWeight.Bold))
                    }

                    // Terms
                    Text(text = "Condições Comerciais", color = AccentPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        var paymentDropNew by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1.2f)) {
                            OutlinedTextField(
                                value = pagamento,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Cond. Pagto") },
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
                                    .clickable { paymentDropNew = true }
                            )
                            DropdownMenu(expanded = paymentDropNew, onDismissRequest = { paymentDropNew = false }, modifier = Modifier.background(DarkPanel)) {
                                listOf("À Vista", "30 dias", "30/60 dias", "30/60/90 dias").forEach { pag ->
                                    DropdownMenuItem(text = { Text(pag, color = TextLight) }, onClick = { pagamento = pag; paymentDropNew = false })
                                }
                            }
                        }

                        OutlinedTextField(value = prazo, onValueChange = { prazo = it }, label = { Text("Prazo (d.u.)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.8f))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        var freteDropNew by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = frete,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Frete") },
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
                                    .clickable { freteDropNew = true }
                            )
                            DropdownMenu(expanded = freteDropNew, onDismissRequest = { freteDropNew = false }, modifier = Modifier.background(DarkPanel)) {
                                listOf("CIF", "FOB", "CIP", "A Combinar").forEach { fr ->
                                    DropdownMenuItem(text = { Text(fr, color = TextLight) }, onClick = { frete = fr; freteDropNew = false })
                                }
                            }
                        }

                        var statusDropNew by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1.2f)) {
                            OutlinedTextField(
                                value = status,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Status") },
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
                                    .clickable { statusDropNew = true }
                            )
                            DropdownMenu(expanded = statusDropNew, onDismissRequest = { statusDropNew = false }, modifier = Modifier.background(DarkPanel)) {
                                listOf("Em Aberto", "Em Produção", "Ag. Material", "Concluído").forEach { st ->
                                    DropdownMenuItem(text = { Text(st, color = TextLight) }, onClick = { status = st; statusDropNew = false })
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = obs,
                        onValueChange = { obs = it },
                        label = { Text("Observações") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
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
                            if (razao.isEmpty() || produtoNome.isEmpty()) return@Button
                            val o = SalesOrder(
                                id = order?.id ?: 0,
                                num = num,
                                serie = serie,
                                dataCriacao = dataCriacao,
                                clienteId = selectedClienteId,
                                cnpj = cnpj,
                                razao = razao,
                                contato = contato,
                                produtoId = selectedProdutoId,
                                produtoNome = produtoNome,
                                qtd = qtd.toDoubleOrNull() ?: 1.0,
                                vunit = vunit.toDoubleOrNull() ?: 0.0,
                                desc = desc.toDoubleOrNull() ?: 0.0,
                                total = totalCalculated,
                                pagamento = pagamento,
                                prazo = prazo.toIntOrNull() ?: 30,
                                frete = frete,
                                status = status,
                                obs = obs
                            )
                            onSave(o)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
                    ) {
                        Text(text = "Salvar Pedido")
                    }
                }
            }
        }
    }
}

// Simulated Thermal Receipt printing preview dialog!
@Composable
fun ReceiptPrintDialog(order: SalesOrder, products: List<Product>, onDismiss: () -> Unit) {
    val prod = remember(products, order) { products.find { it.id == order.produtoId } }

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
                    text = "Visualização de Impressão de Pedido",
                    color = TextLight,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color.White, RoundedCornerShape(8.dp))
                        .border(BorderStroke(1.dp, Color.LightGray), RoundedCornerShape(8.dp))
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Header
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "IndustrialERP", color = Color(0xFF1A1A2E), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(text = "PEDIDO: ${order.num}", color = AccentPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Text(text = "Emissão: ${order.dataCriacao}", color = Color.Gray, fontSize = 10.sp)
                    Spacer(modifier = Modifier.height(1.dp))
                    Divider(color = Color.LightGray, thickness = 2.dp)

                    // Customer
                    Text(text = "DADOS DO CLIENTE", color = AccentPrimary, fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = 1.sp)
                    Text(text = "Razão: ${order.razao}", color = Color(0xFF1A1A2E), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = "CNPJ/CPF: ${order.cnpj}", color = Color.Gray, fontSize = 10.sp)
                    Text(text = "Contato: ${order.contato}", color = Color.Gray, fontSize = 10.sp)

                    Divider(color = Color.LightGray, thickness = 1.dp)

                    // Product items
                    Text(text = "PRODS ESPECIFICADOS", color = AccentPrimary, fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = 1.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = order.produtoNome, color = Color(0xFF1A1A2E), fontSize = 11.sp, modifier = Modifier.weight(1f))
                        Text(text = "qtd: %.0f".format(order.qtd), color = Color(0xFF1A1A2E), fontSize = 11.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "v.unit: R$ %.2f".format(order.vunit), color = Color.Gray, fontSize = 10.sp)
                        if (order.desc > 0) {
                            Text(text = "Desc: %.0f%%".format(order.desc), color = Color.Gray, fontSize = 10.sp)
                        }
                    }

                    Divider(color = Color.LightGray, thickness = 1.dp)

                    // Totals
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "TOTAL COMPILADO:", color = Color(0xFF1A1A2E), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(text = "R$ %.2f".format(order.total), color = AccentPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    }

                    Divider(color = Color.LightGray, thickness = 1.dp)

                    // Terms log
                    Text(text = "FORMA PAGTO: ${order.pagamento}", color = Color.Gray, fontSize = 10.sp)
                    Text(text = "FRETE: ${order.frete}", color = Color.Gray, fontSize = 10.sp)
                    Text(text = "PRAZO DE ENTREGA: ${order.prazo} d.u.", color = Color.Gray, fontSize = 10.sp)

                    if (order.obs.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "OBS: ${order.obs}", color = Color.DarkGray, fontSize = 9.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)) {
                        Text(text = "Fechar", color = Color.White)
                    }
                }
            }
        }
    }
}
