package com.example.ui.screens

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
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
import com.example.data.BomItem
import com.example.data.Product
import com.example.ui.ErpViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

@Composable
fun BomTreeItemRow(
    parentId: Int,
    codigo: String,
    descricao: String,
    qtd: Double,
    un: String,
    level: Int,
    viewModel: ErpViewModel,
    parentIdsWithBom: List<Int>,
    multiplier: Double = 1.0
) {
    var isExpanded by remember { mutableStateOf(false) }
    val hasBom = remember(parentIdsWithBom, parentId) { parentIdsWithBom.contains(parentId) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = hasBom) { isExpanded = !isExpanded }
                .padding(vertical = 4.dp, horizontal = 8.dp)
                .height(IntrinsicSize.Min)
        ) {
            // Indentation lines or blank spaces
            for (i in 0 until level) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Spacer(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(DarkBorder.copy(alpha = 0.6f))
                    )
                }
            }

            // Current node indentation tick (L-shaped branch connector)
            if (level > 0) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .fillMaxHeight()
                ) {
                    Spacer(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .width(1.dp)
                            .fillMaxHeight(0.5f)
                            .background(DarkBorder.copy(alpha = 0.6f))
                    )
                    Spacer(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 9.dp)
                            .width(9.dp)
                            .height(1.dp)
                            .background(DarkBorder.copy(alpha = 0.6f))
                    )
                }
            }

            // Arrow expander indicator
            if (hasBom) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowRight,
                    contentDescription = if (isExpanded) "Recolher" else "Expandir",
                    tint = AccentPrimary,
                    modifier = Modifier
                        .size(16.dp)
                        .padding(end = 2.dp)
                )
            } else {
                Spacer(modifier = Modifier.width(16.dp))
            }

            // Directory / component icon
            Icon(
                imageVector = if (hasBom) {
                    if (isExpanded) Icons.Default.FolderOpen else Icons.Default.Folder
                } else {
                    Icons.Default.Description
                },
                contentDescription = null,
                tint = if (hasBom) Color(0xFFFFCA28) else AccentSecondary,
                modifier = Modifier
                    .size(18.dp)
                    .padding(end = 6.dp)
            )

            // Code element
            Text(
                text = codigo,
                color = if (hasBom) AccentSecondary else TextLight,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = if (hasBom) FontWeight.Bold else FontWeight.Medium,
                modifier = Modifier.width(90.dp)
            )

            // Description block with sub-assembly notice
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = descricao,
                    color = if (hasBom) TextLight else TextMuted,
                    fontSize = 11.sp,
                    maxLines = 1
                )
                if (hasBom) {
                    Text(
                        text = "Subcoeficiente",
                        color = AccentPrimary,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Total compiled product count box
            val computedQtd = remember(qtd, multiplier) { qtd * multiplier }
            Box(
                modifier = Modifier
                    .background(DarkPanel2, RoundedCornerShape(4.dp))
                    .border(BorderStroke(0.5.dp, DarkBorder), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Qtd: ",
                        color = TextDark,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (computedQtd % 1.0 == 0.0) "%.0f".format(computedQtd) else "%.2f".format(computedQtd),
                        color = if (hasBom) AccentPrimary else TextLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = " $un",
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }
            }
        }

        if (isExpanded && hasBom) {
            var subItems by remember { mutableStateOf<List<BomItem>>(emptyList()) }
            LaunchedEffect(parentId) {
                viewModel.getBomItems(parentId).collect {
                    subItems = it
                }
            }

            subItems.forEach { subChild ->
                BomTreeItemRow(
                    parentId = subChild.prodId,
                    codigo = subChild.codigo,
                    descricao = subChild.descricao,
                    qtd = subChild.qtd,
                    un = subChild.un,
                    level = level + 1,
                    viewModel = viewModel,
                    parentIdsWithBom = parentIdsWithBom,
                    multiplier = multiplier * qtd
                )
            }
        }
    }
}

@Composable
fun BomScreen(viewModel: ErpViewModel) {
    val products by viewModel.products.collectAsState()
    val parentIdsWithBom by viewModel.parentIdsWithBom.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showingAddDialog by remember { mutableStateOf(false) }

    // Editing State
    var editingPaiId by remember { mutableStateOf<Int?>(null) }
    var editingItemsTemp by remember { mutableStateOf<List<BomItem>>(emptyList()) }

    // Map parent IDs to Product definitions
    val bomProducts = remember(products, parentIdsWithBom, searchQuery) {
        products.filter { p ->
            val matchId = parentIdsWithBom.contains(p.id) || p.tipo == "Produto Acabado"
            val matchQuery = searchQuery.isEmpty() || p.codigo.contains(searchQuery, ignoreCase = true) || p.descricao.contains(searchQuery, ignoreCase = true)
            matchId && matchQuery && p.tipo == "Produto Acabado"
        }
    }

    val coroutineScope = rememberCoroutineScope()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth > 720.dp
        val paddingVal = if (isWide) 24.dp else 12.dp

        Column(modifier = Modifier.fillMaxSize().padding(paddingVal)) {
            // Title banner
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Text(
                    text = "Estruturas de Produto (BOM)",
                    fontSize = if (isWide) 16.sp else 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextLight
                )
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = { showingAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = if (isWide) 16.dp else 8.dp, vertical = 8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isWide) "Nova Estrutura" else "Nova",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Search Bar filter
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(text = if (isWide) "Pesquisar produto pai por código ou descrição..." else "Pesquisar...", color = TextDark, fontSize = 12.sp) },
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

            // Mother BOM list
            if (bomProducts.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.weight(1f).fillMaxWidth().border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(8.dp))
                ) {
                    Text(text = "Nenhum Produto Acabado com comutação de estrutura.", color = TextMuted, fontSize = 13.sp)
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
                                Text(text = "Código Pai", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
                                Text(text = "Produto Acabado", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(text = "Componentes", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(120.dp))
                                Text(text = "Revisão", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(90.dp))
                                Text(text = "Ações", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
                            }
                        }

                        items(bomProducts) { p ->
                            // Load current count dynamically
                            var listCount by remember { mutableStateOf(0) }
                            LaunchedEffect(p.id) {
                                viewModel.getBomItems(p.id).collect {
                                    listCount = it.size
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().background(DarkPanel).padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = p.codigo, color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
                                Text(text = p.descricao, color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                                Text(text = "$listCount item(s)", color = TextMuted, fontSize = 12.sp, modifier = Modifier.width(120.dp))
                                Text(text = p.revisao.ifEmpty { "—" }, color = TextDark, fontSize = 12.sp, modifier = Modifier.width(90.dp))

                                Button(
                                    onClick = {
                                        coroutineScope.launch {
                                            val currentItems = viewModel.getBomItemsSync(p.id)
                                            editingPaiId = p.id
                                            editingItemsTemp = currentItems
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2),
                                    shape = RoundedCornerShape(4.dp),
                                    border = BorderStroke(1.dp, DarkBorder),
                                    modifier = Modifier.width(100.dp).height(28.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(text = "Editar BOM", fontSize = 10.sp, color = TextLight, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Nested tree structure components display
                            var expandedTree by remember { mutableStateOf(false) }
                            Column(modifier = Modifier.fillMaxWidth().clickable { expandedTree = !expandedTree }) {
                                if (listCount > 0) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Text(
                                            text = if (expandedTree) "▲ Recolher árvore" else "▼ Expandir árvore estrutural...",
                                            color = AccentPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (expandedTree) {
                                        var nestedItems by remember { mutableStateOf<List<BomItem>>(emptyList()) }
                                        LaunchedEffect(p.id) {
                                            viewModel.getBomItems(p.id).collect {
                                                nestedItems = it
                                            }
                                        }

                                        nestedItems.forEach { child ->
                                            BomTreeItemRow(
                                                parentId = child.prodId,
                                                codigo = child.codigo,
                                                descricao = child.descricao,
                                                qtd = child.qtd,
                                                un = child.un,
                                                level = 1,
                                                viewModel = viewModel,
                                                parentIdsWithBom = parentIdsWithBom
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                }
                            }
                        }
                    } else {
                        // COMPACT SCREEN LAYOUT (Mobile Portrait)
                        items(bomProducts) { p ->
                            var listCount by remember { mutableStateOf(0) }
                            LaunchedEffect(p.id) {
                                viewModel.getBomItems(p.id).collect {
                                    listCount = it.size
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(DarkPanel)
                                    .padding(12.dp)
                                    .border(BorderStroke(0.5.dp, DarkBorder), RoundedCornerShape(4.dp))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = p.codigo,
                                        color = AccentSecondary,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    if (p.revisao.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .background(AccentSoft, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(text = "Rev. ${p.revisao}", color = AccentPrimary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    IconButton(
                                        onClick = {
                                            coroutineScope.launch {
                                                val currentItems = viewModel.getBomItemsSync(p.id)
                                                editingPaiId = p.id
                                                editingItemsTemp = currentItems
                                            }
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Text(text = "✏", color = AccentPrimary, fontSize = 13.sp)
                                    }
                                }

                                Text(
                                    text = p.descricao,
                                    color = TextLight,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                ) {
                                    Text(
                                        text = "$listCount componente(s)",
                                        color = TextMuted,
                                        fontSize = 11.sp
                                    )

                                    var expandedTree by remember { mutableStateOf(false) }
                                    Text(
                                        text = if (expandedTree) "▲ Recolher" else "▼ Ver árvore",
                                        color = AccentPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { expandedTree = !expandedTree }.padding(4.dp)
                                    )

                                    if (expandedTree && listCount > 0) {
                                        var nestedItems by remember { mutableStateOf<List<BomItem>>(emptyList()) }
                                        LaunchedEffect(p.id) {
                                            viewModel.getBomItems(p.id).collect {
                                                nestedItems = it
                                            }
                                        }

                                        AlertDialog(
                                            onDismissRequest = { expandedTree = false },
                                            properties = DialogProperties(usePlatformDefaultWidth = false),
                                            modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(0.95f),
                                            confirmButton = {
                                                Button(onClick = { expandedTree = false }, colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)) {
                                                    Text("Fechar")
                                                }
                                            },
                                            title = {
                                                Text(text = "Estrutura: ${p.codigo}", color = TextLight, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            },
                                            containerColor = DarkPanel,
                                            text = {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(max = 350.dp)
                                                        .verticalScroll(rememberScrollState()),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    nestedItems.forEach { child ->
                                                        BomTreeItemRow(
                                                            parentId = child.prodId,
                                                            codigo = child.codigo,
                                                            descricao = child.descricao,
                                                            qtd = child.qtd,
                                                            un = child.un,
                                                            level = 0,
                                                            viewModel = viewModel,
                                                            parentIdsWithBom = parentIdsWithBom
                                                        )
                                                        Divider(color = DarkBorder, thickness = 0.5.dp)
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                // Large explicit button for touch safety
                                Button(
                                    onClick = {
                                        coroutineScope.launch {
                                            val currentItems = viewModel.getBomItemsSync(p.id)
                                            editingPaiId = p.id
                                            editingItemsTemp = currentItems
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2),
                                    shape = RoundedCornerShape(4.dp),
                                    border = BorderStroke(1.dp, DarkBorder),
                                    modifier = Modifier.fillMaxWidth().height(32.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(text = "Editar Componentes (BOM)", fontSize = 11.sp, color = TextLight, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Edit Dialog
    editingPaiId?.let { fatherId ->
        BomEditDialog(
            paiId = fatherId,
            initialItems = editingItemsTemp,
            allProducts = products,
            onDismiss = { editingPaiId = null },
            onSave = { items ->
                viewModel.saveBom(fatherId, items)
                editingPaiId = null
            }
        )
    }

    // Modal Nova Estrutura Dialog
    if (showingAddDialog) {
        NovaEstruturaDialog(
            products = products,
            onDismiss = { showingAddDialog = false },
            onSave = { fatherId, items ->
                viewModel.saveBom(fatherId, items)
                showingAddDialog = false
            }
        )
    }
}

@Composable
fun BomEditDialog(
    paiId: Int,
    initialItems: List<BomItem>,
    allProducts: List<Product>,
    onDismiss: () -> Unit,
    onSave: (List<BomItem>) -> Unit
) {
    val father = allProducts.find { it.id == paiId } ?: return
    var itemsList by remember { mutableStateOf(initialItems) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedTypeFilter by remember { mutableStateOf("") }

    val filteredComps = remember(allProducts, searchQuery, selectedTypeFilter) {
        allProducts.filter { p ->
            p.id != paiId &&
            (searchQuery.isEmpty() || p.codigo.contains(searchQuery, ignoreCase = true) || p.descricao.contains(searchQuery, ignoreCase = true)) &&
            (selectedTypeFilter.isEmpty() || p.tipo == selectedTypeFilter)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = { onSave(itemsList) },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
            ) {
                Text(text = "Salvar Estrutura")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Fechar", color = TextMuted)
            }
        },
        title = {
            Text(text = "◈ Estrutura Pai: ${father.codigo}", color = TextLight, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        },
        containerColor = DarkPanel,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.widthIn(max = 500.dp).fillMaxWidth(0.95f).heightIn(max = 540.dp),
        text = {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Adicionar componente:", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(text = "Pesquisar...", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f).height(46.dp)
                    )
                    // Filter
                    var expandedF by remember { mutableStateOf(false) }
                    Box {
                        Button(onClick = { expandedF = true }, colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2), shape = RoundedCornerShape(4.dp)) {
                            Text(text = if (selectedTypeFilter.isEmpty()) "Tipos" else selectedTypeFilter, fontSize = 11.sp)
                        }
                        DropdownMenu(expanded = expandedF, onDismissRequest = { expandedF = false }, modifier = Modifier.background(DarkPanel)) {
                            listOf("Todos", "Produto Acabado", "Matéria-Prima", "Insumo").forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(text = type, color = TextLight) },
                                    onClick = {
                                        selectedTypeFilter = if (type == "Todos") "" else type
                                        expandedF = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Available search list output
                if (filteredComps.isNotEmpty() && searchQuery.isNotEmpty()) {
                    Card(colors = CardDefaults.cardColors(containerColor = DarkPanel2), modifier = Modifier.fillMaxWidth().height(120.dp).verticalScroll(rememberScrollState())) {
                        filteredComps.forEach { comp ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().clickable {
                                    if (itemsList.none { it.prodId == comp.id }) {
                                        itemsList = itemsList + BomItem(
                                            paiId = paiId,
                                            prodId = comp.id,
                                            codigo = comp.codigo,
                                            descricao = comp.descricao,
                                            qtd = 1.0,
                                            un = comp.un
                                        )
                                    }
                                }.padding(12.dp)
                            ) {
                                Text(text = comp.codigo, color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 12.sp, modifier = Modifier.width(80.dp))
                                Text(text = comp.descricao, color = TextLight, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                Text(text = "+ Add", color = AccentPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Current items outputs
                Text(text = "Componentes cadastrados:", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                    modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())
                ) {
                    if (itemsList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text(text = "Nenhum componente cadastrado.", color = TextDark, fontSize = 12.sp)
                        }
                    } else {
                        itemsList.forEachIndexed { idx, it ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().padding(8.dp)
                            ) {
                                Text(text = it.codigo, color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.width(75.dp))
                                Text(text = it.descricao, color = TextLight, fontSize = 11.sp, modifier = Modifier.weight(1f))

                                OutlinedTextField(
                                    value = it.qtd.toString(),
                                    onValueChange = { ns ->
                                        val dVal = ns.toDoubleOrNull() ?: 1.0
                                        itemsList = itemsList.mapIndexed { i, old ->
                                            if (i == idx) old.copy(qtd = dVal) else old
                                        }
                                    },
                                    modifier = Modifier.width(75.dp).height(44.dp),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Right)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = it.un, color = TextMuted, fontSize = 10.sp, modifier = Modifier.width(30.dp))

                                IconButton(
                                    onClick = { itemsList = itemsList.filterIndexed { i, _ -> i != idx } },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Text(text = "✕", color = DangerRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
fun NovaEstruturaDialog(
    products: List<Product>,
    onDismiss: () -> Unit,
    onSave: (Int, List<BomItem>) -> Unit
) {
    var step by remember { mutableStateOf(1) }
    var selectedPaiId by remember { mutableStateOf<Int?>(null) }
    var bomItems by remember { mutableStateOf<List<BomItem>>(emptyList()) }

    var fatherQuery by remember { mutableStateOf("") }
    val fatherOptions = remember(products, fatherQuery) {
        products.filter { p ->
            p.tipo == "Produto Acabado" &&
            (fatherQuery.isEmpty() || p.codigo.contains(fatherQuery, ignoreCase = true) || p.descricao.contains(fatherQuery, ignoreCase = true))
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            if (step == 1) {
                Button(
                    onClick = {
                        if (selectedPaiId != null) step = 2
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
                ) {
                    Text(text = "Próximo Passo", color = Color.White)
                }
            } else {
                Button(
                    onClick = {
                        selectedPaiId?.let { onSave(it, bomItems) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
                ) {
                    Text(text = "Gerar Estrutura", color = Color.White)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancelar", color = TextMuted)
            }
        },
        title = {
            Text(text = "◈ Nova Estrutura BOM", color = TextLight, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        },
        containerColor = DarkPanel,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.widthIn(max = 500.dp).fillMaxWidth(0.95f).heightIn(max = 540.dp),
        text = {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                if (step == 1) {
                    Text(text = "Passo 1: Selecione o Produto Acabado Pai", color = TextLight, fontSize = 12.sp)
                    OutlinedTextField(
                        value = fatherQuery,
                        onValueChange = { fatherQuery = it },
                        placeholder = { Text(text = "Pesquisar por Código ou Descrição...") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(160.dp).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp)),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        items(fatherOptions) { p ->
                            val isSelected = p.id == selectedPaiId
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isSelected) AccentSoft else DarkPanel2)
                                    .clickable { selectedPaiId = p.id }
                                    .padding(8.dp)
                            ) {
                                Text(text = p.codigo, color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.width(80.dp))
                                Text(text = p.descricao, color = TextLight, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                if (isSelected) {
                                    Text(text = "✓ Selecionado", color = SuccessGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    // Step 2 Dialog list edit
                    selectedPaiId?.let { fatherId ->
                        val father = products.find { it.id == fatherId } ?: return@let
                        Text(text = "Passo 2: Adicione Componentes à BOM de [${father.codigo}]", color = TextLight, fontSize = 12.sp)

                        var searchQuery by remember { mutableStateOf("") }
                        val itemOptions = remember(products, searchQuery) {
                            products.filter { p ->
                                p.id != fatherId &&
                                (searchQuery.isEmpty() || p.codigo.contains(searchQuery, ignoreCase = true) || p.descricao.contains(searchQuery, ignoreCase = true))
                            }
                        }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(text = "Adicionar componente...") },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        )

                        if (searchQuery.isNotEmpty() && itemOptions.isNotEmpty()) {
                            Card(colors = CardDefaults.cardColors(containerColor = DarkPanel2), modifier = Modifier.fillMaxWidth().height(100.dp).verticalScroll(rememberScrollState())) {
                                itemOptions.take(10).forEach { item ->
                                    Row(
                                        modifier = Modifier.clickable {
                                            if (bomItems.none { it.prodId == item.id }) {
                                                bomItems = bomItems + BomItem(
                                                    paiId = fatherId,
                                                    prodId = item.id,
                                                    codigo = item.codigo,
                                                    descricao = item.descricao,
                                                    qtd = 1.0,
                                                    un = item.un
                                                )
                                            }
                                        }.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = item.codigo, color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.width(75.dp))
                                        Text(text = item.descricao, color = TextLight, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                        Text(text = "+ Add", color = AccentPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Card(colors = CardDefaults.cardColors(containerColor = DarkPanel2), modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())) {
                            bomItems.forEachIndexed { index, it ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = it.codigo, color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.width(75.dp))
                                    Text(text = it.descricao, color = TextLight, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                    QuantityEditField(
                                        initialValue = it.qtd,
                                        onValueChange = { parse ->
                                            bomItems = bomItems.mapIndexed { idx, old ->
                                                if (idx == index) old.copy(qtd = parse) else old
                                            }
                                        },
                                        label = "Qtd",
                                        modifier = Modifier.width(85.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = it.un, color = TextMuted, fontSize = 10.sp, modifier = Modifier.width(30.dp))
                                    IconButton(onClick = { bomItems = bomItems.filterIndexed { i, _ -> i != index } }, modifier = Modifier.size(24.dp)) {
                                        Text(text = "✕", color = DangerRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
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
