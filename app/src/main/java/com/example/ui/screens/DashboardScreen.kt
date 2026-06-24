package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.TrendingUp
import com.example.ui.ErpViewModel
import com.example.ui.Screen
import com.example.ui.AlertType
import com.example.ui.ErpAlert
import com.example.ui.theme.*

@Composable
fun DashboardScreen(viewModel: ErpViewModel) {
    val products by viewModel.products.collectAsState()
    val salesOrders by viewModel.salesOrders.collectAsState()
    val contacts by viewModel.contacts.collectAsState()
    val stock by viewModel.stock.collectAsState()
    val parentIdsWithBom by viewModel.parentIdsWithBom.collectAsState()
    val requirements by viewModel.requirements.collectAsState()
    val purchaseOrders by viewModel.purchaseOrders.collectAsState()
    val entryInvoices by viewModel.entryInvoices.collectAsState()
    val outboundInvoices by viewModel.outboundInvoices.collectAsState()
    val financialEntries by viewModel.financialEntries.collectAsState()
    val activeAlerts by viewModel.activeAlerts.collectAsState()

    // Calculations
    val totalProducts = products.size
    val activeOrders = salesOrders.count { it.status != "Concluído" }
    val totalContacts = contacts.size
    val criticalItems = remember(products, stock) {
        stock.filter { s ->
            val p = products.find { it.id == s.prodId }
            p != null && s.qtd <= s.minimo && s.minimo > 0
        }
    }
    val totalBoms = parentIdsWithBom.size
    val pendingRequirements = requirements.count { it.status == "Pendente" }
    val activePurchaseOrders = purchaseOrders.count { it.status != "Recebido" }
    val pendingFinance = financialEntries.count { it.status == "Pendente" }
    val totalEntryInvoices = entryInvoices.size
    val totalOutboundInvoices = outboundInvoices.count { it.status != "Cancelada" }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth > 720.dp
        val paddingVal = if (isWide) 24.dp else 12.dp
        val spacingVal = if (isWide) 16.dp else 8.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingVal),
            verticalArrangement = Arrangement.spacedBy(spacingVal)
        ) {
            // Grid Summary Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(spacingVal)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacingVal)
                    ) {
                        StatCard(
                            title = "Produtos",
                            value = totalProducts.toString(),
                            subtitle = "cadastrados",
                            barColor = AccentPrimary,
                            icon = Icons.Default.ShoppingCart,
                            isWide = isWide,
                            onClick = { viewModel.currentScreen = Screen.PRODUTOS },
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Pedidos Abertos",
                            value = activeOrders.toString(),
                            subtitle = "em carteira",
                            barColor = AccentSecondary,
                            icon = Icons.Default.List,
                            isWide = isWide,
                            onClick = { viewModel.currentScreen = Screen.PEDIDOS },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacingVal)
                    ) {
                        StatCard(
                            title = "Contatos",
                            value = totalContacts.toString(),
                            subtitle = "clientes/fornecedores",
                            barColor = SuccessGreen,
                            icon = Icons.Default.Person,
                            isWide = isWide,
                            onClick = { viewModel.currentScreen = Screen.FORNECEDORES },
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Estoque Crítico",
                            value = criticalItems.size.toString(),
                            subtitle = "abaixo do mínimo",
                            barColor = DangerRed,
                            icon = Icons.Default.Warning,
                            isAlert = criticalItems.isNotEmpty(),
                            isWide = isWide,
                            onClick = { viewModel.currentScreen = Screen.ESTOQUE },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 3: Estruturas and MRP
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacingVal)
                    ) {
                        StatCard(
                            title = "Estruturas BOM",
                            value = totalBoms.toString(),
                            subtitle = "produtos estruturados",
                            barColor = Color(0xFF0288D1),
                            icon = Icons.Default.Build,
                            isWide = isWide,
                            onClick = { viewModel.currentScreen = Screen.ESTRUTURAS },
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Necessidade MRP",
                            value = pendingRequirements.toString(),
                            subtitle = "necessidades pendentes",
                            barColor = Color(0xFFF57C00),
                            icon = Icons.Default.Refresh,
                            isWide = isWide,
                            onClick = { viewModel.currentScreen = Screen.NECESSIDADE },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 4: Compras and Financeiro
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacingVal)
                    ) {
                        StatCard(
                            title = "Pedidos de Compra",
                            value = activePurchaseOrders.toString(),
                            subtitle = "compras em aberto",
                            barColor = Color(0xFF388E3C),
                            icon = Icons.Default.ShoppingCart,
                            isWide = isWide,
                            onClick = { viewModel.currentScreen = Screen.COMPRAS },
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Financeiro",
                            value = pendingFinance.toString(),
                            subtitle = "lançamentos pendentes",
                            barColor = Color(0xFF9C27B0),
                            icon = Icons.Default.AccountBalance,
                            isWide = isWide,
                            onClick = { viewModel.currentScreen = Screen.FINANCEIRO },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 5: Notas and Faturamento
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacingVal)
                    ) {
                        StatCard(
                            title = "Notas de Entrada",
                            value = totalEntryInvoices.toString(),
                            subtitle = "NFs de entrada",
                            barColor = Color(0xFF009688),
                            icon = Icons.Default.Receipt,
                            isWide = isWide,
                            onClick = { viewModel.currentScreen = Screen.NOTAS },
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Faturamento",
                            value = totalOutboundInvoices.toString(),
                            subtitle = "NFs de saída",
                            barColor = Color(0xFF795548),
                            icon = Icons.Default.TrendingUp,
                            isWide = isWide,
                            onClick = { viewModel.currentScreen = Screen.NF_SAIDA },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkPanel),
                    border = BorderStroke(1.dp, if (activeAlerts.isNotEmpty()) DangerRed.copy(alpha = 0.3f) else DarkBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Alertas",
                                tint = if (activeAlerts.isNotEmpty()) DangerRed else SuccessGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "⚠️ Central de Alertas de Atenção",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Surface(
                                color = if (activeAlerts.isNotEmpty()) DangerRed.copy(alpha = 0.15f) else SuccessGreen.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (activeAlerts.size == 1) "1 alerta" else "${activeAlerts.size} alertas",
                                    color = if (activeAlerts.isNotEmpty()) DangerRed else SuccessGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (activeAlerts.isEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SuccessGreen.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                    .border(BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.15f)), RoundedCornerShape(8.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "✨ Todos os parâmetros operacionais estão conformes. Nenhum prazo estourado, nível crítico ou atraso identificado.",
                                    color = TextMuted,
                                    fontSize = 12.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                activeAlerts.forEach { alert ->
                                    val iconColor = when (alert.type) {
                                        AlertType.STOCK_CRITICAL -> DangerRed
                                        AlertType.ORDER_DEADLINE -> WarningYellow
                                        AlertType.REQUIREMENT_DELAYED -> Color(0xFFF57C00)
                                    }
                                    val bgAlpha = 0.07f
                                    val borderAlpha = 0.2f

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(iconColor.copy(alpha = bgAlpha), RoundedCornerShape(10.dp))
                                            .border(BorderStroke(1.dp, iconColor.copy(alpha = borderAlpha)), RoundedCornerShape(10.dp))
                                            .clickable { viewModel.triggerAlertEdit(alert) }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .background(iconColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = when (alert.type) {
                                                    AlertType.STOCK_CRITICAL -> "📊"
                                                    AlertType.ORDER_DEADLINE -> "📋"
                                                    AlertType.REQUIREMENT_DELAYED -> "📦"
                                                },
                                                fontSize = 14.sp
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = alert.title,
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = alert.description,
                                                color = TextLight,
                                                fontSize = 11.sp,
                                                lineHeight = 15.sp
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Clique para editar ou ajustar o item agora ➔",
                                                color = iconColor,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold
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

@Composable
fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    barColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isAlert: Boolean = false,
    isWide: Boolean = true,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkPanel),
        border = BorderStroke(1.dp, if (isAlert) DangerRed.copy(alpha = 0.5f) else DarkBorder),
        modifier = modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isWide) 16.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title.uppercase(),
                    fontSize = if (isWide) 10.sp else 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isAlert) DangerRed else TextMuted,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    fontSize = if (isWide) 26.sp else 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    color = if (isAlert) DangerRed else TextLight
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = if (isWide) 11.sp else 9.sp,
                    color = TextDark
                )
            }

            Box(
                modifier = Modifier
                    .size(if (isWide) 40.dp else 32.dp)
                    .background(barColor.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                    .border(BorderStroke(1.dp, barColor.copy(alpha = 0.25f)), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = barColor,
                    modifier = Modifier.size(if (isWide) 18.dp else 14.dp)
                )
            }
        }
    }
}
