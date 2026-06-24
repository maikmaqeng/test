package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.window.DialogProperties
import com.example.data.Product
import com.example.ui.ErpViewModel
import com.example.ui.theme.*

data class ProductStockItem(
    val product: Product,
    val saldo: Double,
    val minimo: Double
)

@Composable
fun EstoqueScreen(viewModel: ErpViewModel) {
    val products by viewModel.products.collectAsState()
    val stock by viewModel.stock.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedTypeFilter by remember { mutableStateOf("Todos") }

    var showingAdjustDialog by remember { mutableStateOf<ProductStockItem?>(null) }

    LaunchedEffect(viewModel.pendingEditStockItemId, products, stock) {
        val targetId = viewModel.pendingEditStockItemId
        if (targetId != null) {
            val sItem = stock.find { it.id == targetId }
            if (sItem != null) {
                val prod = products.find { it.id == sItem.prodId }
                if (prod != null) {
                    showingAdjustDialog = ProductStockItem(
                        product = prod,
                        saldo = sItem.qtd,
                        minimo = sItem.minimo
                    )
                }
            }
            viewModel.pendingEditStockItemId = null
        }
    }

    val filteredProducts = remember(products, stock, searchQuery, selectedTypeFilter) {
        val q = searchQuery.trim()
        products.map { p ->
            val stockItem = stock.find { it.prodId == p.id }
            ProductStockItem(
                product = p,
                saldo = stockItem?.qtd ?: 0.0,
                minimo = stockItem?.minimo ?: 0.0
            )
        }.filter { item ->
            val p = item.product
            val matchQuery = q.isEmpty() ||
                    p.codigo.contains(q, ignoreCase = true) ||
                    p.descricao.contains(q, ignoreCase = true)
            val matchType = selectedTypeFilter == "Todos" || p.tipo == selectedTypeFilter
            matchQuery && matchType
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
                Text(text = "Gerenciamento de Estoque", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextLight)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(text = "Filtrar estoque...", color = TextDark, fontSize = 12.sp) },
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
                        Text(text = selectedTypeFilter, fontSize = 11.sp, color = TextLight)
                    }

                    DropdownMenu(expanded = dropExp, onDismissRequest = { dropExp = false }, modifier = Modifier.background(DarkPanel)) {
                        listOf("Todos", "Produto Acabado", "Matéria-Prima", "Insumo").forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(text = opt, color = TextLight, fontSize = 12.sp) },
                                onClick = {
                                    selectedTypeFilter = opt
                                    dropExp = false
                                }
                            )
                        }
                    }
                }
            }

            if (filteredProducts.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.weight(1f).fillMaxWidth().border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(8.dp))
                ) {
                    Text(text = "Nenhum produto correspondente.", color = TextMuted, fontSize = 12.sp)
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
                                Text(text = "Código de Barras", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
                                Text(text = "Descrição Comercial", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                                Text(text = "Grupo", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
                                Text(text = "Saldo Atual", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(90.dp))
                                Text(text = "Mín. Segurança", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(110.dp))
                                Text(text = "Status Estoque", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(115.dp))
                                Text(text = "Ação", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
                            }
                        }

                        items(filteredProducts) { pItem ->
                            val p = pItem.product
                            val stockoutChance = pItem.saldo <= pItem.minimo
                            val statusText = if (pItem.saldo == 0.0) "Esgotado!" else if (stockoutChance) "Crítico" else "Seguro"
                            val statusColor = if (pItem.saldo == 0.0) DangerRed else if (stockoutChance) WarningYellow else SuccessGreen

                            Row(
                                modifier = Modifier.fillMaxWidth().background(DarkPanel).padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = p.codigo, color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
                                Column(modifier = Modifier.weight(1.2f).padding(end = 4.dp)) {
                                    Text(text = p.descricao, color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text(text = "Tipo: ${p.tipo}", color = TextDark, fontSize = 10.sp)
                                }
                                Text(text = p.grupo, color = TextLight, fontSize = 12.sp, modifier = Modifier.width(100.dp))

                                Text(
                                    text = "%.1f %s".format(pItem.saldo, p.un),
                                    color = statusColor,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.width(90.dp)
                                )

                                Text(
                                    text = "%.1f %s".format(pItem.minimo, p.un),
                                    color = TextLight,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    modifier = Modifier.width(110.dp)
                                )

                                Box(modifier = Modifier.width(115.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                            .border(BorderStroke(0.5.dp, statusColor.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = statusText, color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Button(
                                    onClick = { showingAdjustDialog = pItem },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2),
                                    shape = RoundedCornerShape(4.dp),
                                    border = BorderStroke(1.dp, DarkBorder),
                                    modifier = Modifier.width(100.dp).height(28.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(text = "Ajustar", fontSize = 10.sp, color = TextLight, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        // Mobile stock items card list layout
                        items(filteredProducts) { pItem ->
                            val p = pItem.product
                            val stockoutChance = pItem.saldo <= pItem.minimo
                            val statusText = if (pItem.saldo == 0.0) "Esgotado!" else if (stockoutChance) "Crítico" else "Seguro"
                            val statusColor = if (pItem.saldo == 0.0) DangerRed else if (stockoutChance) WarningYellow else SuccessGreen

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
                                            text = p.codigo,
                                            color = AccentSecondary,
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
                                            Text(text = statusText, color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = p.descricao,
                                        color = TextLight,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Grupo: ${p.grupo} • Tipo: ${p.tipo}",
                                        color = TextDark,
                                        fontSize = 10.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Saldo: %.1f %s".format(pItem.saldo, p.un),
                                                color = statusColor,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                            Text(
                                                text = "Mínimo: %.1f %s".format(pItem.minimo, p.un),
                                                color = TextMuted,
                                                fontSize = 11.sp
                                            )
                                        }
                                        Button(
                                            onClick = { showingAdjustDialog = pItem },
                                            colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2),
                                            shape = RoundedCornerShape(4.dp),
                                            border = BorderStroke(1.dp, DarkBorder),
                                            modifier = Modifier.height(30.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = "Ajustar", fontSize = 11.sp, color = TextLight, fontWeight = FontWeight.Bold)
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

    showingAdjustDialog?.let { pItem ->
        StockAdjustDialog(
            productItem = pItem,
            onDismiss = { showingAdjustDialog = null },
            onSave = { updatedSaldo, updatedMinimo ->
                viewModel.saveStockAdjust(pItem.product.id, updatedSaldo, updatedMinimo)
                showingAdjustDialog = null
            }
        )
    }
}

@Composable
fun StockAdjustDialog(productItem: ProductStockItem, onDismiss: () -> Unit, onSave: (Double, Double) -> Unit) {
    val product = productItem.product
    var saldo by remember { mutableStateOf(productItem.saldo.toString()) }
    var minimo by remember { mutableStateOf(productItem.minimo.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val sVal = saldo.toDoubleOrNull() ?: productItem.saldo
                    val mVal = minimo.toDoubleOrNull() ?: productItem.minimo
                    onSave(sVal, mVal)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
            ) {
                Text(text = "Aplicar Ajustes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancelar", color = TextMuted)
            }
        },
        title = {
            Text(text = "📦 Ajustar Estoque: ${product.codigo}", color = TextLight, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        },
        containerColor = DarkPanel,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(0.95f),
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = product.descricao, color = TextLight, fontSize = 12.sp)

                OutlinedTextField(
                    value = saldo,
                    onValueChange = { saldo = it },
                    label = { Text("Novo Saldo Atual (${product.un})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = minimo,
                    onValueChange = { minimo = it },
                    label = { Text("Mínimo de Segurança (${product.un})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    )
}
