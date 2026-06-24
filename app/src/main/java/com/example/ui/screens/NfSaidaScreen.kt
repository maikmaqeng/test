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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.ui.ErpViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun NfSaidaScreen(viewModel: ErpViewModel) {
    val outboundInvoices by viewModel.outboundInvoices.collectAsState()
    val customers by viewModel.contacts.collectAsState()
    val products by viewModel.products.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("Todos Status") }

    var showingAddEditDialog by remember { mutableStateOf(false) }
    var editingNfs by remember { mutableStateOf<OutboundInvoice?>(null) }
    var editingItemsTemp by remember { mutableStateOf<List<OutboundInvoiceItem>>(emptyList()) }
    var showingPdfPreview by remember { mutableStateOf<OutboundInvoice?>(null) }

    val filteredInvoices = remember(outboundInvoices, searchQuery, statusFilter) {
        val q = searchQuery.trim()
        outboundInvoices.filter { n ->
            val matchQuery = q.isEmpty() ||
                    n.num.contains(q, ignoreCase = true) ||
                    n.razao.contains(q, ignoreCase = true)
            val matchStatus = statusFilter == "Todos Status" || n.status == statusFilter
            matchQuery && matchStatus
        }
    }

    val coroutineContext = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Text(text = "Notas Fiscais de Saída", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextLight)
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = {
                    editingNfs = null
                    editingItemsTemp = emptyList()
                    showingAddEditDialog = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary),
                shape = RoundedCornerShape(6.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "A")
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Nova NF de Saída", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(text = "Buscar por nº NF, cliente ou produto...", color = TextDark, fontSize = 13.sp) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "S", tint = TextDark, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.weight(1f).height(48.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentSecondary,
                    unfocusedBorderColor = DarkBorder,
                    cursorColor = AccentSecondary
                ),
                shape = RoundedCornerShape(6.dp),
                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, color = TextLight)
            )

            var dropExp by remember { mutableStateOf(false) }
            Box {
                Button(
                    onClick = { dropExp = true },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkPanel),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, DarkBorder),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(text = statusFilter, fontSize = 12.sp, color = TextLight)
                }
                DropdownMenu(expanded = dropExp, onDismissRequest = { dropExp = false }, modifier = Modifier.background(DarkPanel)) {
                    listOf("Todos Status", "Rascunho", "Emitida", "Cancelada").forEach { opt ->
                        DropdownMenuItem(
                            text = { Text(text = opt, color = TextLight, fontSize = 12.sp) },
                            onClick = {
                                statusFilter = opt
                                dropExp = false
                            }
                        )
                    }
                }
            }
        }

        if (filteredInvoices.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.weight(1f).fillMaxWidth().border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(8.dp))
            ) {
                Text(text = "Nenhuma NF de saída gerada.", color = TextMuted, fontSize = 13.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(8.dp)),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(DarkPanel2).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Nº NF", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(90.dp))
                        Text(text = "Cliente", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(text = "Valor Total", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(110.dp))
                        Text(text = "Emissão", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(110.dp))
                        Text(text = "CFOP", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(80.dp))
                        Text(text = "Status", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(95.dp))
                        Text(text = "Ações", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(130.dp))
                    }
                }

                items(filteredInvoices) { n ->
                    var activeItemsList by remember { mutableStateOf<List<OutboundInvoiceItem>>(emptyList()) }
                    LaunchedEffect(n.id) {
                        viewModel.getNfsItems(n.id).collect {
                            activeItemsList = it
                        }
                    }

                    val calculatedTotal = remember(activeItemsList, n.descGeral) {
                        val subTotal = activeItemsList.sumOf { it.total }
                        subTotal * (1.0 - n.descGeral / 100.0)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().background(DarkPanel).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = n.num, color = AccentPrimary, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(90.dp))
                        Text(text = n.razao, color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                        Text(text = "R$ %.2f".format(calculatedTotal), color = SuccessGreen, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(110.dp))
                        Text(text = n.data, color = TextMuted, fontSize = 12.sp, modifier = Modifier.width(110.dp))
                        Text(text = n.cfop, color = TextLight, fontFamily = FontFamily.Monospace, fontSize = 12.sp, modifier = Modifier.width(80.dp))

                        val statusColor = when (n.status) {
                            "Emitida" -> SuccessGreen
                            "Cancelada" -> DangerRed
                            else -> TextMuted
                        }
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

                        Row(modifier = Modifier.width(130.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(28.dp).background(DarkPanel2, RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp)).clickable {
                                    showingPdfPreview = n
                                }
                            ) {
                                Text(text = "👁", color = TextLight, fontSize = 12.sp)
                            }

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(28.dp).background(DarkPanel2, RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp)).clickable {
                                    coroutineContext.launch {
                                        viewModel.getNfsItems(n.id).collect {
                                            editingNfs = n
                                            editingItemsTemp = it
                                            showingAddEditDialog = true
                                        }
                                    }
                                }
                            ) {
                                Text(text = "✏", color = TextLight, fontSize = 12.sp)
                            }

                            if (n.status != "Cancelada") {
                                Button(
                                    onClick = { viewModel.cancelarOutboundInvoice(n) },
                                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed.copy(alpha = 0.15f)),
                                    shape = RoundedCornerShape(4.dp),
                                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.3f)),
                                    modifier = Modifier.height(28.dp).padding(horizontal = 2.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(text = "Canc", fontSize = 8.sp, color = DangerRed)
                                }
                            }

                            IconButton(
                                onClick = { viewModel.deleteOutboundInvoice(n.id) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Text(text = "🗑", color = DangerRed, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showingAddEditDialog) {
        OutboundInvoiceDialog(
            invoice = editingNfs,
            initialItems = editingItemsTemp,
            allCustomers = customers.filter { it.tipo == "Cliente" || it.tipo == "Ambos" },
            allProducts = products,
            onDismiss = { showingAddEditDialog = false },
            onSave = { nfs, items, status ->
                viewModel.saveOutboundInvoice(nfs.copy(status = status), items)
                showingAddEditDialog = false
            }
        )
    }

    val pdfInvoice = showingPdfPreview
    if (pdfInvoice != null) {
        NfPdfPrintPreviewDialog(invoice = pdfInvoice, viewModel = viewModel, onDismiss = { showingPdfPreview = null })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutboundInvoiceDialog(
    invoice: OutboundInvoice?,
    initialItems: List<OutboundInvoiceItem>,
    allCustomers: List<FornecedorCliente>,
    allProducts: List<Product>,
    onDismiss: () -> Unit,
    onSave: (OutboundInvoice, List<OutboundInvoiceItem>, String) -> Unit
) {
    var num by remember { mutableStateOf(invoice?.num ?: String.format("%06d", (System.currentTimeMillis() % 100000).toInt() + 1000)) }
    var serie by remember { mutableStateOf(invoice?.serie ?: "1") }
    var data by remember { mutableStateOf(convertToDdMmYy(invoice?.data)) }
    var selectedClienteId by remember { mutableStateOf(invoice?.clienteId ?: 0) }
    var cnpj by remember { mutableStateOf(invoice?.cnpj ?: "") }
    var razao by remember { mutableStateOf(invoice?.razao ?: "") }
    var ie by remember { mutableStateOf(invoice?.ie ?: "") }
    var end by remember { mutableStateOf(invoice?.end ?: "") }
    var cidade by remember { mutableStateOf(invoice?.cidade ?: "") }
    var cfop by remember { mutableStateOf(invoice?.cfop ?: "5102") }
    var nat by remember { mutableStateOf(invoice?.nat ?: "Venda de Mercadoria") }
    var frete by remember { mutableStateOf(invoice?.frete ?: "CIF") }
    var transp by remember { mutableStateOf(invoice?.transp ?: "") }
    var pedRef by remember { mutableStateOf(invoice?.pedRef ?: "") }
    var pagamento by remember { mutableStateOf(invoice?.pagamento ?: "À Vista") }
    var obs by remember { mutableStateOf(invoice?.obs ?: "") }
    var descGeral by remember { mutableStateOf(invoice?.descGeral?.toString() ?: "0") }

    var itemsList by remember { mutableStateOf(initialItems) }

    var productQuery by remember { mutableStateOf("") }
    val matchingProducts = remember(allProducts, productQuery) {
        val q = productQuery.trim()
        allProducts.filter { p ->
            q.isNotEmpty() && (p.codigo.contains(q, ignoreCase = true) || p.descricao.contains(q, ignoreCase = true))
        }
    }

    val subTotalCalculated = remember(itemsList) {
        itemsList.sumOf { it.total }
    }
    val grandTotalCalculated = remember(subTotalCalculated, descGeral) {
        val d = descGeral.toDoubleOrNull() ?: 0.0
        subTotalCalculated * (1.0 - d / 100.0)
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
                    text = "📤 Nota Fiscal de Saída (Faturamento)",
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
                        OutlinedTextField(value = num, onValueChange = {}, label = { Text("Nº NF") }, modifier = Modifier.weight(1f), readOnly = true)
                        OutlinedTextField(value = serie, onValueChange = { serie = it }, label = { Text("Série") }, modifier = Modifier.weight(0.5f))
                        DatePickerField(value = data, onValueChange = { data = it }, label = "Faturamento", modifier = Modifier.weight(1.2f))
                    }

                    // Customer Selector lists
                    Text(text = "Destinatário Comercial", color = AccentPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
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
                        DropdownMenu(expanded = customerDropNew, onDismissRequest = { customerDropNew = false }, modifier = Modifier.background(DarkPanel)) {
                            allCustomers.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text("${c.doc} - ${c.razao}", color = TextLight) },
                                    onClick = {
                                        selectedClienteId = c.id
                                        cnpj = c.doc
                                        razao = c.razao
                                        ie = c.ie
                                        end = c.end
                                        cidade = c.cidade
                                        customerDropNew = false
                                    }
                                )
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
                        OutlinedTextField(
                            value = ie,
                            onValueChange = { ie = it },
                            label = { Text("Insc. Estadual") },
                            modifier = Modifier.weight(1.0f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentSecondary, unfocusedBorderColor = DarkBorder)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Fiscal parameters lists selection
                        var dropCfop by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1.2f)) {
                            OutlinedTextField(
                                value = cfop,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("CFOP") },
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
                                    .clickable { dropCfop = true }
                            )
                            DropdownMenu(expanded = dropCfop, onDismissRequest = { dropCfop = false }, modifier = Modifier.background(DarkPanel)) {
                                listOf("5102", "5101", "6102", "5910", "5949").forEach { code ->
                                    DropdownMenuItem(text = { Text(code, color = TextLight) }, onClick = { cfop = code; dropCfop = false })
                                }
                            }
                        }

                        OutlinedTextField(value = nat, onValueChange = { nat = it }, label = { Text("Natureza da Operação") }, modifier = Modifier.weight(1.5f))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = pedRef, onValueChange = { pedRef = it }, label = { Text("Pedido de Venda Ref.") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = transp, onValueChange = { transp = it }, label = { Text("Transportadora") }, modifier = Modifier.weight(1.2f))
                    }

                    // Products additions list
                    Text(text = "Adicionar Produto:", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = productQuery,
                        onValueChange = { productQuery = it },
                        placeholder = { Text(text = "Filtrar por código ou descrição...") },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    )

                    if (productQuery.isNotEmpty() && matchingProducts.isNotEmpty()) {
                        Card(colors = CardDefaults.cardColors(containerColor = DarkPanel2), modifier = Modifier.fillMaxWidth().height(100.dp).verticalScroll(rememberScrollState())) {
                            matchingProducts.forEach { p ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        if (itemsList.none { it.prodId == p.id }) {
                                            itemsList = itemsList + OutboundInvoiceItem(
                                                nfsId = invoice?.id ?: 0,
                                                prodId = p.id,
                                                codigo = p.codigo,
                                                descricao = p.descricao,
                                                ncm = p.ncm,
                                                un = p.un,
                                                qtd = 1.0,
                                                vunit = p.valor,
                                                total = p.valor
                                            )
                                        }
                                        productQuery = ""
                                    }.padding(8.dp)
                                ) {
                                    Text(text = p.codigo, color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.width(80.dp))
                                    Text(text = p.descricao, color = TextLight, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                    Text(text = "+ Add", color = AccentPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (itemsList.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                Text(text = "Nenhum faturamento de itens selecionado.", color = TextDark, fontSize = 12.sp)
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
                                                if (idx == index) old.copy(qtd = q, total = q * old.vunit) else old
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
                                                if (idx == index) old.copy(vunit = v, total = old.qtd * v) else old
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

                    Spacer(modifier = Modifier.height(6.dp))

                    // Billing summary calculations sums
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(text = "Subtotal:", color = TextMuted, fontSize = 12.sp)
                        Text(text = "R$ %.2f".format(subTotalCalculated), color = TextLight, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = descGeral, onValueChange = { descGeral = it }, label = { Text("Desc (%)") }, modifier = Modifier.width(95.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "VALOR TOTAL DA NFE:", color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(text = "R$ %.2f".format(grandTotalCalculated), color = SuccessGreen, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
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
                            if (razao.isEmpty() || itemsList.isEmpty()) return@Button
                            val n = OutboundInvoice(
                                id = invoice?.id ?: 0, num = num, serie = serie, data = data,
                                cnpj = cnpj, razao = razao, ie = ie, end = end, cidade = cidade,
                                clienteId = selectedClienteId, cfop = cfop, nat = nat, frete = frete,
                                transp = transp, pedRef = pedRef, pagamento = pagamento, obs = obs,
                                descGeral = descGeral.toDoubleOrNull() ?: 0.0, status = "Rascunho"
                            )
                            onSave(n, itemsList, "Rascunho")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2),
                        border = BorderStroke(1.dp, DarkBorder)
                    ) {
                        Text(text = "Salvar Rascunho", color = TextLight, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (razao.isEmpty() || itemsList.isEmpty()) return@Button
                            val n = OutboundInvoice(
                                id = invoice?.id ?: 0, num = num, serie = serie, data = data,
                                cnpj = cnpj, razao = razao, ie = ie, end = end, cidade = cidade,
                                clienteId = selectedClienteId, cfop = cfop, nat = nat, frete = frete,
                                transp = transp, pedRef = pedRef, pagamento = pagamento, obs = obs,
                                descGeral = descGeral.toDoubleOrNull() ?: 0.0, status = "Emitida"
                            )
                            onSave(n, itemsList, "Emitida")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
                    ) {
                        Text(text = "Transmitir NFe", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// DANFE INVOICE PRINT PREVIEW SIMULATOR DIALOG
@Composable
fun NfPdfPrintPreviewDialog(invoice: OutboundInvoice, viewModel: ErpViewModel, onDismiss: () -> Unit) {
    var itemsList by remember { mutableStateOf<List<OutboundInvoiceItem>>(emptyList()) }
    LaunchedEffect(invoice.id) {
        viewModel.getNfsItems(invoice.id).collect {
            itemsList = it
        }
    }

    val subTotal = remember(itemsList) { itemsList.sumOf { it.total } }
    val grandTotal = remember(subTotal, invoice.descGeral) { subTotal * (1.0 - invoice.descGeral / 100.0) }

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
                    text = "DANFE - Visualização de Nota Fiscal Eletrônica",
                    color = TextLight,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color.White, RoundedCornerShape(6.dp))
                        .border(BorderStroke(1.dp, Color.LightGray), RoundedCornerShape(6.dp))
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Header DANFE
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(text = "IndustrialERP Ltda", color = Color(0xFF1A1A2E), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(text = "Chave de Acesso: NFe3526068...", color = Color.Gray, fontSize = 8.sp)
                        }
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.End) {
                                Text(text = "DANFE NFe", color = Color(0xFF1A1A2E), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text(text = "Nº ${invoice.num}", color = AccentPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(text = "SÉRIE: ${invoice.serie} | STATUS: ${invoice.status.uppercase()}", color = Color.DarkGray, fontSize = 8.sp)
                            }
                        }
                    }

                    Divider(color = Color.LightGray)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "NATUREZA OPERAÇÃO: ${invoice.nat}", color = Color.DarkGray, fontSize = 9.sp)
                        Text(text = "CFOP: ${invoice.cfop}", color = Color.DarkGray, fontSize = 9.sp)
                    }

                    Divider(color = Color.LightGray)

                    // Destinatário
                    Text(text = "DESTINATÁRIO / INDÚSTRIA COMPRADORA", color = AccentPrimary, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                    Text(text = "Razão: ${invoice.razao}", color = Color(0xFF1A1A2E), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(text = "CNPJ: ${invoice.cnpj} | IE: ${invoice.ie.ifEmpty { "ISENTO" }}", color = Color.Gray, fontSize = 9.sp)
                    Text(text = "Cidade/UF: ${invoice.cidade} | End: ${invoice.end}", color = Color.Gray, fontSize = 9.sp)

                    Divider(color = Color.LightGray)

                    // Items grid
                    Text(text = "DADOS DOS PRODUTOS / SERVIÇOS", color = AccentPrimary, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                    itemsList.forEach { item ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = item.descricao, color = Color(0xFF1A1A2E), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Cod: ${item.codigo} | NCM: ${item.ncm}", color = Color.Gray, fontSize = 8.sp)
                            }
                            Text(text = "%.0f %s x R$ %.2f".format(item.qtd, item.un, item.vunit), color = Color(0xFF1A1A2E), fontSize = 10.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = "R$ %.2f".format(item.total), color = Color(0xFF1A1A2E), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Divider(color = Color.LightGray)

                    // Totals
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                        Text(text = "Subtotal: R$ %.2f".format(subTotal), color = Color.DarkGray, fontSize = 9.sp)
                        if (invoice.descGeral > 0) {
                            Text(text = "Desconto geral NFe: - R$ %.2f".format(subTotal * invoice.descGeral / 100.0), color = Color.DarkGray, fontSize = 9.sp)
                        }
                        Text(text = "VALOR LÍQUIDO DANFE: R$ %.2f".format(grandTotal), color = AccentPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }

                    Divider(color = Color.LightGray)

                    Text(text = "TRANSPORTADORA: ${invoice.frete} | Cond. Pagto: ${invoice.pagamento}", color = Color.Gray, fontSize = 9.sp)
                    if (invoice.obs.isNotEmpty()) {
                        Text(text = "Inf. Complementares: ${invoice.obs}", color = Color.DarkGray, fontSize = 8.sp)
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
