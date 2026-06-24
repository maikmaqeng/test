package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Add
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
import com.example.ui.ErpViewModel
import com.example.ui.Screen
import com.example.ui.theme.*

@Composable
fun ConfigShortcutsScreen(viewModel: ErpViewModel) {
    val bottomShortcuts by viewModel.bottomBarShortcuts.collectAsState()
    var selectedShortcuts by remember(bottomShortcuts) { mutableStateOf(bottomShortcuts) }

    val allScreens = remember { 
        Screen.values().filter { it != Screen.CONFIG_SHORTCUTS } 
    }

    var activeTab by remember { mutableStateOf(0) } // 0: Atalhos, 1: Cadastros Master

    val groups by viewModel.productGroups.collectAsState()
    val types by viewModel.productTypes.collectAsState()
    val units by viewModel.productUnits.collectAsState()
    val supplyOptions by viewModel.productSupplyOptions.collectAsState()

    Scaffold(
        containerColor = DarkBg,
        modifier = Modifier.fillMaxSize()
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(text = "🔧", fontSize = 24.sp)
                Column {
                    Text(
                        text = "Configuração do Sistema",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ajuste os parâmetros Globais e a navegação do seu ERP.",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
            }

            // Custom Tabs with modern Pill design
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkPanel, RoundedCornerShape(10.dp))
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Tab 0
                val isTab0 = activeTab == 0
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isTab0) AccentPrimary else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { activeTab = 0 }
                        .padding(vertical = 10.dp)
                ) {
                    Text(
                        text = "📱 Atalhos da Barra",
                        color = if (isTab0) Color.White else TextMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                // Tab 1
                val isTab1 = activeTab == 1
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1.2f)
                        .background(
                            if (isTab1) AccentPrimary else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { activeTab = 1 }
                        .padding(vertical = 10.dp)
                ) {
                    Text(
                        text = "🏷 Parâmetros de Produtos",
                        color = if (isTab1) Color.White else TextMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Divider(color = DarkBorder, thickness = 1.dp)

            // Main Content Area based on Tab
            Box(modifier = Modifier.weight(1f)) {
                if (activeTab == 0) {
                    // TAB 0: SHORTCUT CONFIGURE
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // 1. Description Card
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = DarkPanel),
                                    border = BorderStroke(1.dp, DarkBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "📱 Personalização da Barra Inferior",
                                            color = Color.White,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Escolha as funções que você mais utiliza para acessar rapidamente de qualquer lugar na parte inferior da tela.",
                                            color = TextMuted,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier
                                                .background(AccentPrimary.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                                                .padding(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = "Info",
                                                tint = AccentPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Selecione entre 3 e 5 atalhos no total.",
                                                color = AccentSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }

                            // 2. Mock Bottom Bar Live Preview
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = DarkPanel),
                                    border = BorderStroke(1.dp, DarkBorder.copy(alpha = 0.8f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "PRÉ-VISUALIZAÇÃO EM TEMPO REAL",
                                            color = TextDark,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )

                                        // Miniature mockup of bottom navigation
                                        Surface(
                                            color = DarkPanel2,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, DarkBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(60.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxSize(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceAround
                                            ) {
                                                selectedShortcuts.forEach { screen ->
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text(
                                                            text = screen.icon,
                                                            color = AccentPrimary,
                                                            fontSize = 16.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Spacer(modifier = Modifier.height(2.dp))
                                                        Text(
                                                            text = screen.shortTitle,
                                                            color = TextLight,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Medium
                                                        )
                                                    }
                                                }
                                                // Simulated Menu item "Mais"
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(
                                                        text = "☰",
                                                        color = TextMuted,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = "Mais",
                                                        color = TextMuted,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 3. Selection Title
                            item {
                                Text(
                                    text = "Selecione as Opções:",
                                    color = TextLight,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                                )
                            }

                            // 4. Shortcut list
                            items(allScreens) { screen ->
                                val isChecked = selectedShortcuts.contains(screen)
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isChecked) DarkPanel2 else DarkPanel
                                    ),
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isChecked) AccentPrimary.copy(alpha = 0.5f) else DarkBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val newList = selectedShortcuts.toMutableList()
                                            if (isChecked) {
                                                if (newList.size <= 3) {
                                                    viewModel.showToast("Mínimo de 3 atalhos é necessário!")
                                                } else {
                                                    newList.remove(screen)
                                                    selectedShortcuts = newList
                                                }
                                            } else {
                                                if (newList.size >= 5) {
                                                    viewModel.showToast("Máximo de 5 atalhos permitido!")
                                                } else {
                                                    newList.add(screen)
                                                    selectedShortcuts = newList
                                                }
                                            }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Icon symbol
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(
                                                    if (isChecked) AccentPrimary.copy(alpha = 0.12f) else DarkBg,
                                                    RoundedCornerShape(8.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = screen.icon,
                                                color = if (isChecked) AccentPrimary else TextMuted,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        // Details
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = screen.title,
                                                color = if (isChecked) Color.White else TextLight,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "Rótulo: ${screen.shortTitle}",
                                                color = TextDark,
                                                fontSize = 11.sp
                                            )
                                        }

                                        // Selection indicator/checkbox
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = { checked ->
                                                val newList = selectedShortcuts.toMutableList()
                                                if (checked) {
                                                    if (newList.size >= 5) {
                                                        viewModel.showToast("Máximo de 5 atalhos permitido!")
                                                    } else {
                                                        newList.add(screen)
                                                        selectedShortcuts = newList
                                                    }
                                                } else {
                                                    if (newList.size <= 3) {
                                                        viewModel.showToast("Mínimo de 3 atalhos é necessário!")
                                                    } else {
                                                        newList.remove(screen)
                                                        selectedShortcuts = newList
                                                    }
                                                }
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = AccentPrimary,
                                                uncheckedColor = TextDark
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // Bottom Actions for shortcuts
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    selectedShortcuts = listOf(
                                        Screen.DASHBOARD,
                                        Screen.PRODUTOS,
                                        Screen.PEDIDOS,
                                        Screen.ESTOQUE
                                    )
                                    viewModel.saveShortcuts(selectedShortcuts)
                                },
                                border = BorderStroke(1.dp, AccentPrimary.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentPrimary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Padrão", fontSize = 13.sp)
                            }

                            Button(
                                onClick = {
                                    viewModel.saveShortcuts(selectedShortcuts)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary),
                                modifier = Modifier.weight(1.2f)
                            ) {
                                Text("Salvar Atalhos", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    // TAB 1: PRODUCT REGISTER OPTION MANAGEMENT
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Info item description
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                                border = BorderStroke(1.dp, DarkBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(text = "💡", fontSize = 18.sp)
                                    Text(
                                        text = "Os valores adicionados aqui aparecem instantaneamente como opções de seleção no cadastro, listagem e importação de produtos no IndusERP.",
                                        color = TextLight,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }

                        // 1. Groups Category Card
                        item {
                            ParameterConfigCategoryCard(
                                title = "Grupos de Produtos",
                                icon = "🏷",
                                description = "Segmentações funcionais dos itens (ex: Mecânico, Elétrico, etc.)",
                                items = groups,
                                onAdd = { newGroup ->
                                    val updated = groups.toMutableList().apply { add(newGroup) }
                                    viewModel.saveProductGroups(updated)
                                },
                                onDelete = { groupToDelete ->
                                    val updated = groups.toMutableList().apply { remove(groupToDelete) }
                                    viewModel.saveProductGroups(updated)
                                },
                                viewModel = viewModel
                            )
                        }

                        // 2. Types Category Card
                        item {
                            ParameterConfigCategoryCard(
                                title = "Tipos de Produtos",
                                icon = "📦",
                                description = "Categorias de industrialização (ex: Matéria-Prima, Produto Acabado)",
                                items = types,
                                onAdd = { newType ->
                                    val updated = types.toMutableList().apply { add(newType) }
                                    viewModel.saveProductTypes(updated)
                                },
                                onDelete = { typeToDelete ->
                                    val updated = types.toMutableList().apply { remove(typeToDelete) }
                                    viewModel.saveProductTypes(updated)
                                },
                                viewModel = viewModel
                            )
                        }

                        // 3. Units of Measure Card
                        item {
                            ParameterConfigCategoryCard(
                                title = "Unidades de Medida (UN)",
                                icon = "📐",
                                description = "Unidades de controle de inventário (ex: UN, KG, LT, M)",
                                items = units,
                                onAdd = { newUnit ->
                                    val updated = units.toMutableList().apply { add(newUnit.uppercase()) }
                                    viewModel.saveProductUnits(updated)
                                },
                                onDelete = { unitToDelete ->
                                    val updated = units.toMutableList().apply { remove(unitToDelete) }
                                    viewModel.saveProductUnits(updated)
                                },
                                viewModel = viewModel
                            )
                        }

                        // 4. Supply Options Category Card
                        item {
                            ParameterConfigCategoryCard(
                                title = "Opções de Fornecimento",
                                icon = "⚙",
                                description = "Métodos de suprimento dos produtos (ex: Fabricado, Comprado, etc.)",
                                items = supplyOptions,
                                onAdd = { newOption ->
                                    val updated = supplyOptions.toMutableList().apply { add(newOption) }
                                    viewModel.saveProductSupplyOptions(updated)
                                },
                                onDelete = { optionToDelete ->
                                    val updated = supplyOptions.toMutableList().apply { remove(optionToDelete) }
                                    viewModel.saveProductSupplyOptions(updated)
                                },
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ParameterConfigCategoryCard(
    title: String,
    icon: String,
    description: String,
    items: List<String>,
    onAdd: (String) -> Unit,
    onDelete: (String) -> Unit,
    viewModel: ErpViewModel
) {
    var newValue by remember { mutableStateOf("") }

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkPanel),
        border = BorderStroke(1.dp, DarkBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Title & Icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = icon, fontSize = 20.sp)
                Column {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = description,
                        color = TextMuted,
                        fontSize = 11.sp,
                        lineHeight = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Scrollable chips row (safest layout wrapper in Compose)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                items(items) { item ->
                    Surface(
                        color = DarkPanel2,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DarkBorder),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = item, color = TextLight, fontSize = 11.sp)
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable {
                                        if (items.size <= 1) {
                                            viewModel.showToast("É necessário manter pelo menos um item!")
                                        } else {
                                            onDelete(item)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remover $item",
                                    tint = DangerRed,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Add input bar
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = newValue,
                    onValueChange = { newValue = it },
                    placeholder = { Text("Novo item...", fontSize = 11.sp, color = TextMuted) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentSecondary,
                        unfocusedBorderColor = DarkBorder,
                        cursorColor = AccentSecondary,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight
                    ),
                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                )

                Button(
                    onClick = {
                        val trimmed = newValue.trim()
                        if (trimmed.isEmpty()) {
                            viewModel.showToast("Informe um valor!")
                        } else if (items.any { it.equals(trimmed, ignoreCase = true) }) {
                            viewModel.showToast("Este item já existe!")
                        } else {
                            onAdd(trimmed)
                            newValue = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary),
                    modifier = Modifier.height(44.dp),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Adicionar",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Add", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
