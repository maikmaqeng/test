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
import com.example.data.FinancialEntry
import com.example.ui.ErpViewModel
import com.example.ui.theme.*

@Composable
fun FinanceiroScreen(viewModel: ErpViewModel) {
    val entries by viewModel.financialEntries.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedTypeFilter by remember { mutableStateOf("Todos") }

    var showingAddEditDialog by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<FinancialEntry?>(null) }

    // Live aggregated statistics values
    val stats = remember(entries) {
        val receitasPagas = entries.filter { it.tipo == "Receita" && it.status == "Pago" }.sumOf { it.valor }
        val despesasPagas = entries.filter { it.tipo == "Despesa" && it.status == "Pago" }.sumOf { it.valor }
        val saldo = receitasPagas - despesasPagas

        val aReceber = entries.filter { it.tipo == "Receita" && it.status == "Pendente" }.sumOf { it.valor }
        val aPagar = entries.filter { it.tipo == "Despesa" && it.status == "Pendente" }.sumOf { it.valor }

        object {
            val dSaldo = saldo
            val dAReceber = aReceber
            val dAPagar = aPagar
        }
    }

    val filteredEntries = remember(entries, searchQuery, selectedTypeFilter) {
        val q = searchQuery.trim()
        entries.filter { e ->
            val matchQuery = q.isEmpty() || e.descricao.contains(q, ignoreCase = true)
            val matchType = selectedTypeFilter == "Todos" || e.tipo == selectedTypeFilter
            matchQuery && matchType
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
                    text = "Gerenciamento Financeiro (Caixa)",
                    fontSize = if (isWide) 16.sp else 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextLight
                )
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        editingEntry = null
                        showingAddEditDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = if (isWide) 16.dp else 8.dp, vertical = 8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isWide) "Novo Lançamento" else "Novo",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Mini KPI boards (Adaptive check)
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Balance KPI
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(text = "SALDO CAIXA REALIZADO", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "R$ %.2f".format(stats.dSaldo),
                                color = if (stats.dSaldo >= 0) SuccessGreen else DangerRed,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Receivable KPI
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(text = "CONTAS A RECEBER", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "R$ %.2f".format(stats.dAReceber),
                                color = AccentSecondary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Payable KPI
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(text = "CONTAS A PAGAR", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "R$ %.2f".format(stats.dAPagar),
                                color = WarningYellow,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            } else {
                // Mobile layout KPIs: two rows or stacked
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(text = "SALDO REALIZADO", color = TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "R$ %.2f".format(stats.dSaldo),
                                    color = if (stats.dSaldo >= 0) SuccessGreen else DangerRed,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(text = "CONTAS A RECEBER", color = TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "R$ %.2f".format(stats.dAReceber),
                                    color = AccentSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "CONTAS A PAGAR (FORNECEDORES)", color = TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "R$ %.2f".format(stats.dAPagar),
                                color = WarningYellow,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(text = if (isWide) "Filtro por descrição..." else "Pesquisar...", color = TextDark, fontSize = 12.sp) },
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

                var dropF by remember { mutableStateOf(false) }
                Box {
                    Button(
                        onClick = { dropF = true },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkPanel),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, DarkBorder),
                        modifier = Modifier.height(48.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Text(text = selectedTypeFilter, fontSize = 11.sp, color = TextLight)
                    }

                    DropdownMenu(expanded = dropF, onDismissRequest = { dropF = false }, modifier = Modifier.background(DarkPanel)) {
                        listOf("Todos", "Receita", "Despesa").forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(text = opt, color = TextLight, fontSize = 12.sp) },
                                onClick = {
                                    selectedTypeFilter = opt
                                    dropF = false
                                }
                            )
                        }
                    }
                }
            }

            if (filteredEntries.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.weight(1f).fillMaxWidth().border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(8.dp))
                ) {
                    Text(text = "Nenhum lançamento financeiro registrado.", color = TextMuted, fontSize = 13.sp)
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
                                Text(text = "Lançamento / Data", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                                Text(text = "Tipo", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(90.dp))
                                Text(text = "Valor", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(110.dp))
                                Text(text = "Status", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(95.dp))
                                Text(text = "Ações", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(130.dp))
                            }
                        }

                        items(filteredEntries) { e ->
                            val valueColor = if (e.tipo == "Receita") SuccessGreen else WarningYellow

                            Row(
                                modifier = Modifier.fillMaxWidth().background(DarkPanel).padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1.2f).padding(end = 4.dp)) {
                                    Text(text = e.descricao, color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text(text = "Data de Venc: ${e.data}", color = TextDark, fontSize = 10.sp)
                                }

                                Box(modifier = Modifier.width(90.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .background(valueColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                            .border(BorderStroke(0.5.dp, valueColor.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = e.tipo, color = valueColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Text(
                                    text = "R$ %.2f".format(e.valor),
                                    color = valueColor,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.width(110.dp)
                                )

                                val statusColor = if (e.status == "Pago") SuccessGreen else WarningYellow
                                Box(modifier = Modifier.width(95.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                            .border(BorderStroke(0.5.dp, statusColor.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = e.status, color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Row(modifier = Modifier.width(130.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (e.status == "Pendente") {
                                        Button(
                                            onClick = { viewModel.saveFinancialEntry(e.copy(status = "Pago")) },
                                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen.copy(alpha = 0.15f)),
                                            border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.3f)),
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier.height(28.dp),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = if (e.tipo == "Receita") "Rec" else "Pag", fontSize = 9.sp, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(28.dp).background(DarkPanel2, RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp)).clickable {
                                            editingEntry = e
                                            showingAddEditDialog = true
                                        }
                                    ) {
                                        Text(text = "✏", color = TextLight, fontSize = 12.sp)
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(28.dp).background(DangerRed.copy(alpha = 0.15f), RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DangerRed.copy(alpha = 0.3f)), RoundedCornerShape(4.dp)).clickable {
                                            viewModel.deleteFinancialEntry(e.id)
                                        }
                                    ) {
                                        Text(text = "🗑", color = DangerRed, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        // COMPACT SCREEN LIST (Mobile UI cards)
                        items(filteredEntries) { e ->
                            val valueColor = if (e.tipo == "Receita") SuccessGreen else WarningYellow
                            val statusColor = if (e.status == "Pago") SuccessGreen else WarningYellow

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
                                            text = e.descricao,
                                            color = TextLight,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "R$ %.2f".format(e.valor),
                                            color = valueColor,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(valueColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                                .border(BorderStroke(0.5.dp, valueColor.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = e.tipo, color = valueColor, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Box(
                                            modifier = Modifier
                                                .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                                .border(BorderStroke(0.5.dp, statusColor.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = e.status, color = statusColor, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "Vencimento: ${e.data}", color = TextMuted, fontSize = 11.sp)
                                    }

                                    Divider(color = DarkBorder, thickness = 0.5.dp)

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (e.status == "Pendente") {
                                            Button(
                                                onClick = { viewModel.saveFinancialEntry(e.copy(status = "Pago")) },
                                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                                shape = RoundedCornerShape(4.dp),
                                                modifier = Modifier.weight(1.5f).height(32.dp),
                                                contentPadding = PaddingValues(0.dp)
                                            ) {
                                                Text(
                                                    text = if (e.tipo == "Receita") "Receber" else "Pagar",
                                                    fontSize = 11.sp,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Button(
                                            onClick = {
                                                editingEntry = e
                                                showingAddEditDialog = true
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2),
                                            shape = RoundedCornerShape(4.dp),
                                            border = BorderStroke(1.dp, DarkBorder),
                                            modifier = Modifier.weight(1f).height(32.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text(text = "Editar", fontSize = 11.sp, color = TextLight)
                                        }

                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.size(32.dp).background(DangerRed.copy(alpha = 0.12f), RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DangerRed.copy(alpha = 0.25f)), RoundedCornerShape(4.dp)).clickable {
                                                viewModel.deleteFinancialEntry(e.id)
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
        FinancialDialog(
            entry = editingEntry,
            onDismiss = { showingAddEditDialog = false },
            onSave = { e ->
                viewModel.saveFinancialEntry(e)
                showingAddEditDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinancialDialog(
    entry: FinancialEntry?,
    onDismiss: () -> Unit,
    onSave: (FinancialEntry) -> Unit
) {
    var desc by remember { mutableStateOf(entry?.descricao ?: "") }
    var tipo by remember { mutableStateOf(entry?.tipo ?: "Receita") }
    // Clean currency double extraction
    var valor by remember { mutableStateOf(entry?.valor?.toString() ?: "0.0") }
    var data by remember { mutableStateOf(convertToDdMmYy(entry?.data)) }
    var status by remember { mutableStateOf(entry?.status ?: "Pago") }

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
                .wrapContentHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "💵 Lançamento de Caixa",
                    color = TextLight,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Descrição / Identificação *") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        var dropT by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = tipo,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Tipo") },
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
                                    .clickable { dropT = true }
                            )
                            DropdownMenu(expanded = dropT, onDismissRequest = { dropT = false }, modifier = Modifier.background(DarkPanel)) {
                                DropdownMenuItem(text = { Text("Receita", color = TextLight) }, onClick = { tipo = "Receita"; dropT = false })
                                DropdownMenuItem(text = { Text("Despesa", color = TextLight) }, onClick = { tipo = "Despesa"; dropT = false })
                            }
                        }

                        var dropS by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1f)) {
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
                                    .clickable { dropS = true }
                            )
                            DropdownMenu(expanded = dropS, onDismissRequest = { dropS = false }, modifier = Modifier.background(DarkPanel)) {
                                DropdownMenuItem(text = { Text("Pago", color = TextLight) }, onClick = { status = "Pago"; dropS = false })
                                DropdownMenuItem(text = { Text("Pendente", color = TextLight) }, onClick = { status = "Pendente"; dropS = false })
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = valor,
                            onValueChange = { valor = it },
                            label = { Text("Valor Nominal (R$)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )

                        DatePickerField(
                            value = data,
                            onValueChange = { data = it },
                            label = "Vencimento",
                            modifier = Modifier.weight(1.2f)
                        )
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
                            if (desc.trim().isEmpty()) return@Button
                            val e = FinancialEntry(
                                id = entry?.id ?: 0,
                                descricao = desc.trim(),
                                tipo = tipo,
                                valor = valor.toDoubleOrNull() ?: 0.0,
                                data = data,
                                status = status
                            )
                            onSave(e)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
                    ) {
                        Text(text = "Salvar Lançamento")
                    }
                }
            }
        }
    }
}
