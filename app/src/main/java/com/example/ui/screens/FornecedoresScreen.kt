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
import com.example.data.FornecedorCliente
import com.example.ui.ErpViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

@Composable
fun FornecedoresScreen(viewModel: ErpViewModel) {
    val contacts by viewModel.contacts.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedTypeFilter by remember { mutableStateOf("Todos") }

    var showingAddEditDialog by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<FornecedorCliente?>(null) }

    val filteredContacts = remember(contacts, searchQuery, selectedTypeFilter) {
        val query = searchQuery.trim()
        contacts.filter { c ->
            val matchQuery = query.isEmpty() ||
                    c.doc.contains(query, ignoreCase = true) ||
                    c.razao.contains(query, ignoreCase = true) ||
                    c.fantasia.contains(query, ignoreCase = true)
            val matchType = selectedTypeFilter == "Todos" || c.tipo == selectedTypeFilter || c.tipo == "Ambos"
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
                Text(text = "Fornecedores & Clientes", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextLight)
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        editingContact = null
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
                    placeholder = { Text(text = "Buscar por razão, CNPJ...", color = TextDark, fontSize = 12.sp) },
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

                var dropExpanded by remember { mutableStateOf(false) }
                Box {
                    Button(
                        onClick = { dropExpanded = true },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkPanel),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, DarkBorder),
                        modifier = Modifier.height(44.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(text = selectedTypeFilter, fontSize = 11.sp, color = TextLight)
                    }

                    DropdownMenu(expanded = dropExpanded, onDismissRequest = { dropExpanded = false }, modifier = Modifier.background(DarkPanel)) {
                        listOf("Todos", "Cliente", "Fornecedor", "Ambos").forEach { type ->
                            DropdownMenuItem(
                                text = { Text(text = type, color = TextLight, fontSize = 12.sp) },
                                onClick = {
                                    selectedTypeFilter = type
                                    dropExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            if (filteredContacts.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.weight(1f).fillMaxWidth().border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(8.dp))
                ) {
                    Text(text = "Nenhum cadastro encontrado.", color = TextMuted, fontSize = 12.sp)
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
                                Text(text = "CNPJ / CPF", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(135.dp))
                                Text(text = "Razão Social / Nome Fantasia", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(text = "Tipo", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(95.dp))
                                Text(text = "Cidade/UF", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(130.dp))
                                Text(text = "Contato", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(130.dp))
                                Text(text = "Ações", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
                            }
                        }

                        items(filteredContacts) { c ->
                            Row(
                                modifier = Modifier.fillMaxWidth().background(DarkPanel).padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = c.doc, color = TextLight, fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.width(135.dp))

                                Column(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                                    Text(text = c.razao, color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    if (c.fantasia.isNotEmpty()) {
                                        Text(text = c.fantasia, color = TextDark, fontSize = 10.sp)
                                    }
                                }

                                val badgeColor = when (c.tipo) {
                                    "Cliente" -> AccentSecondary
                                    "Fornecedor" -> AccentPrimary
                                    else -> SuccessGreen
                                }

                                Box(modifier = Modifier.width(95.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .background(badgeColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                            .border(BorderStroke(0.5.dp, badgeColor.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = c.tipo, color = badgeColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Text(text = c.cidade.ifEmpty { "—" }, color = TextLight, fontSize = 12.sp, modifier = Modifier.width(130.dp))

                                Column(modifier = Modifier.width(130.dp)) {
                                    Text(text = c.tel.ifEmpty { c.cel }.ifEmpty { "—" }, color = TextLight, fontSize = 11.sp)
                                    if (c.email.isNotEmpty()) {
                                        Text(text = c.email, color = TextDark, fontSize = 9.sp)
                                    }
                                }

                                Row(modifier = Modifier.width(100.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(28.dp).background(DarkPanel2, RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(4.dp)).clickable {
                                            editingContact = c
                                            showingAddEditDialog = true
                                        }
                                    ) {
                                        Text(text = "✏", color = TextLight, fontSize = 12.sp)
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(28.dp).background(DangerRed.copy(alpha = 0.15f), RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DangerRed.copy(alpha = 0.3f)), RoundedCornerShape(4.dp)).clickable {
                                            viewModel.deleteContact(c)
                                        }
                                    ) {
                                        Text(text = "🗑", color = DangerRed, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        // Compact List for Smartphones
                        items(filteredContacts) { c ->
                            val badgeColor = when (c.tipo) {
                                "Cliente" -> AccentSecondary
                                "Fornecedor" -> AccentPrimary
                                else -> SuccessGreen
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
                                            text = c.doc,
                                            color = AccentSecondary,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                        Box(
                                            modifier = Modifier
                                                .background(badgeColor.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                                .border(BorderStroke(0.5.dp, badgeColor.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = c.tipo, color = badgeColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = c.razao,
                                        color = TextLight,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    if (c.fantasia.isNotEmpty()) {
                                        Text(
                                            text = c.fantasia,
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
                                        Column {
                                            Text(
                                                text = "Cidade: " + c.cidade.ifEmpty { "—" },
                                                color = TextMuted,
                                                fontSize = 10.sp
                                            )
                                            Text(
                                                text = c.tel.ifEmpty { c.cel }.ifEmpty { "Sem telefone" },
                                                color = TextMuted,
                                                fontSize = 10.sp
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Text(
                                                text = "✏ Editar",
                                                color = TextLight,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.clickable {
                                                    editingContact = c
                                                    showingAddEditDialog = true
                                                }
                                            )
                                            Text(
                                                text = "🗑 Excluir",
                                                color = DangerRed,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.clickable {
                                                    viewModel.deleteContact(c)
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

    if (showingAddEditDialog) {
        ContactDialog(
            contact = editingContact,
            onDismiss = { showingAddEditDialog = false },
            onSave = { c ->
                viewModel.saveContact(c)
                showingAddEditDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDialog(
    contact: FornecedorCliente?,
    onDismiss: () -> Unit,
    onSave: (FornecedorCliente) -> Unit
) {
    var tipo by remember { mutableStateOf(contact?.tipo ?: "Fornecedor") }
    var pessoa by remember { mutableStateOf(contact?.pessoa ?: "J") }
    var doc by remember { mutableStateOf(contact?.doc ?: "") }
    var ie by remember { mutableStateOf(contact?.ie ?: "") }
    var im by remember { mutableStateOf(contact?.im ?: "") }
    var razao by remember { mutableStateOf(contact?.razao ?: "") }
    var fantasia by remember { mutableStateOf(contact?.fantasia ?: "") }
    var cep by remember { mutableStateOf(contact?.cep ?: "") }
    var cidade by remember { mutableStateOf(contact?.cidade ?: "") }
    var end by remember { mutableStateOf(contact?.end ?: "") }
    var tel by remember { mutableStateOf(contact?.tel ?: "") }
    var cel by remember { mutableStateOf(contact?.cel ?: "") }
    var email by remember { mutableStateOf(contact?.email ?: "") }

    val coroutineScope = rememberCoroutineScope()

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
                    text = if (contact == null) "🏭 Cadastro de Fornecedor/Cliente" else "🏭 Editar Cadastro",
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
                    // Types lists selection
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        var dropT by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1.2f)) {
                            OutlinedTextField(
                                value = tipo,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Tipo de Cadastro") },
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
                                listOf("Fornecedor", "Cliente", "Ambos").forEach { opt ->
                                    DropdownMenuItem(text = { Text(opt, color = TextLight) }, onClick = { tipo = opt; dropT = false })
                                }
                            }
                        }

                        var dropP by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1.0f)) {
                            OutlinedTextField(
                                value = if (pessoa == "J") "Jurídica (CNPJ)" else "Física (CPF)",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Pessoa") },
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
                                    .clickable { dropP = true }
                            )
                            DropdownMenu(expanded = dropP, onDismissRequest = { dropP = false }, modifier = Modifier.background(DarkPanel)) {
                                DropdownMenuItem(text = { Text("Jurídica (CNPJ)", color = TextLight) }, onClick = { pessoa = "J"; dropP = false })
                                DropdownMenuItem(text = { Text("Física (CPF)", color = TextLight) }, onClick = { pessoa = "F"; dropP = false })
                            }
                        }
                    }

                    OutlinedTextField(
                        value = doc,
                        onValueChange = { doc = it.filter { c -> c.isDigit() } },
                        label = { Text(if (pessoa == "J") "CNPJ (14 dígitos) *" else "CPF (11 dígitos) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(if (pessoa == "J") "00.000.000/0000-00" else "000.000.000-00") }
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = ie, onValueChange = { ie = it }, label = { Text("Ins. Estadual") }, modifier = Modifier.weight(1.2f))
                        OutlinedTextField(value = im, onValueChange = { im = it }, label = { Text("Ins. Municipal") }, modifier = Modifier.weight(1f))
                    }

                    OutlinedTextField(
                        value = razao,
                        onValueChange = { razao = it },
                        label = { Text("Razão Social *") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = fantasia,
                        onValueChange = { fantasia = it },
                        label = { Text("Nome Fantasia") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // CEP Lookup with ViaCEP API fetch integration!
                    Text(text = "Localização & Endereço", color = AccentPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = cep,
                            onValueChange = { cep = it.filter { c -> c.isDigit() } },
                            label = { Text("CEP (8 dígitos) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            placeholder = { Text("00000-000") },
                            modifier = Modifier.weight(1f)
                        )

                        Button(
                            onClick = {
                                val cleanCep = cep.replace(Regex("\\D"), "")
                                if (cleanCep.length == 8) {
                                    coroutineScope.launch {
                                        try {
                                            val r = fetchCepFromApi(cleanCep)
                                            if (r != null) {
                                                cidade = "${r.localidade} / ${r.uf}"
                                                end = r.logradouro + (if (r.bairro.isNotEmpty()) ", ${r.bairro}" else "")
                                            }
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2),
                            border = BorderStroke(1.dp, DarkBorder),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.height(56.dp).padding(top = 4.dp)
                        ) {
                            Text(text = "Buscar", fontSize = 12.sp, color = TextLight)
                        }
                    }

                    OutlinedTextField(value = cidade, onValueChange = { cidade = it }, label = { Text("Cidade / UF") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("Endereço") }, modifier = Modifier.fillMaxWidth())

                    Text(text = "Contatos", color = AccentPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = tel, onValueChange = { tel = it }, label = { Text("Telefone") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = cel, onValueChange = { cel = it }, label = { Text("Celular") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("E-mail corporativo") }, modifier = Modifier.fillMaxWidth())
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
                            if (razao.trim().isEmpty() || doc.isEmpty()) return@Button
                            val c = FornecedorCliente(
                                id = contact?.id ?: 0,
                                tipo = tipo,
                                pessoa = pessoa,
                                doc = formatDocMask(doc, pessoa == "J"),
                                ie = ie,
                                im = im,
                                razao = razao.trim(),
                                fantasia = fantasia.trim(),
                                cep = formatCepMask(cep),
                                cidade = cidade,
                                end = end,
                                tel = tel,
                                cel = cel,
                                email = email.trim()
                            )
                            onSave(c)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
                    ) {
                        Text(text = "Salvar Cadastro")
                    }
                }
            }
        }
    }
}

// FORMAT MASKS DEFINITIONS FOR ROBUST PERSISTENCE
fun formatDocMask(d: String, isCnpj: Boolean): String {
    val filter = d.replace(Regex("\\D"), "")
    return if (isCnpj && filter.length == 14) {
        "${filter.substring(0, 2)}.${filter.substring(2, 5)}.${filter.substring(5, 8)}/${filter.substring(8, 12)}-${filter.substring(12, 14)}"
    } else if (!isCnpj && filter.length == 11) {
        "${filter.substring(0, 3)}.${filter.substring(3, 6)}.${filter.substring(6, 9)}-${filter.substring(9, 11)}"
    } else {
        d
    }
}

fun formatCepMask(c: String): String {
    val filter = c.replace(Regex("\\D"), "")
    return if (filter.length == 8) {
        "${filter.substring(0, 5)}-${filter.substring(5, 8)}"
    } else c
}

// API FETCH VIACEP SERVICE METHOD
data class ViaCepResponse(val logradouro: String, val bairro: String, val localidade: String, val uf: String)

suspend fun fetchCepFromApi(cep: String): ViaCepResponse? = withContext(Dispatchers.IO) {
    try {
        val url = URL("https://viacep.com.br/ws/$cep/json/")
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "GET"
        conn.connectTimeout = 4000
        conn.readTimeout = 4000

        if (conn.responseCode == 200) {
            val responseString = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(responseString)
            if (!json.has("erro")) {
                return@withContext ViaCepResponse(
                    logradouro = json.optString("logradouro", ""),
                    bairro = json.optString("bairro", ""),
                    localidade = json.optString("localidade", ""),
                    uf = json.optString("uf", "")
                )
            }
        }
        null
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
