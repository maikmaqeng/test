package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.data.EntryInvoice
import com.example.data.EntryInvoiceItem
import com.example.ui.ErpViewModel
import com.example.ui.theme.*
import com.example.util.ParsedXmlNfe
import java.io.ByteArrayInputStream
import java.io.InputStream

@Composable
fun NotasScreen(viewModel: ErpViewModel) {
    val entryInvoices by viewModel.entryInvoices.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showingImportDialog by remember { mutableStateOf(false) }
    var selectedInvoiceForView by remember { mutableStateOf<EntryInvoice?>(null) }

    val filteredInvoices = remember(entryInvoices, searchQuery) {
        val q = searchQuery.trim()
        entryInvoices.filter { n ->
            q.isEmpty() ||
            n.nNF.contains(q, ignoreCase = true) ||
            n.fornNome.contains(q, ignoreCase = true)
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
                    text = "Notas de Entrada (NF-e)",
                    fontSize = if (isWide) 16.sp else 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextLight
                )
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = { showingImportDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = if (isWide) 16.dp else 8.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isWide) "🧾 Importar XML NFe" else "🧾 Importar NFe",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(text = if (isWide) "Buscar por nº nota ou fornecedor..." else "Pesquisar...", color = TextDark, fontSize = 12.sp) },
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

            if (filteredInvoices.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.weight(1f).fillMaxWidth().border(BorderStroke(1.dp, DarkBorder), RoundedCornerShape(8.dp))
                ) {
                    Text(text = "Nenhuma nota fiscal escriturada.", color = TextMuted, fontSize = 13.sp)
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
                                Text(text = "Nº Nota", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
                                Text(text = "Fornecedor / Emitente", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                                Text(text = "Emissão", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(110.dp))
                                Text(text = "Registro Entrada", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(120.dp))
                                Text(text = "Valor Total NFe", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                                Text(text = "Ações", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(120.dp))
                            }
                        }

                        items(filteredInvoices) { n ->
                            Row(
                                modifier = Modifier.fillMaxWidth().background(DarkPanel).padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = n.nNF, color = AccentPrimary, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
                                Text(text = n.fornNome, color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1.2f))
                                Text(text = n.dhEmi, color = TextMuted, fontSize = 12.sp, modifier = Modifier.width(110.dp))
                                Text(text = n.entrada, color = TextDark, fontSize = 12.sp, modifier = Modifier.width(120.dp))
                                Text(text = "R$ %.2f".format(n.vNF), color = SuccessGreen, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))

                                Row(modifier = Modifier.width(120.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Button(
                                        onClick = { selectedInvoiceForView = n },
                                        colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2),
                                        shape = RoundedCornerShape(4.dp),
                                        border = BorderStroke(1.dp, DarkBorder),
                                        modifier = Modifier.height(28.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = "Detalhes", fontSize = 11.sp, color = TextLight)
                                    }

                                    IconButton(
                                        onClick = { viewModel.deleteEntryInvoice(n.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Text(text = "🗑", color = DangerRed, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        // COMPACT SCREEN LIST (Mobile UI cards)
                        items(filteredInvoices) { n ->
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
                                            text = "Nota: ${n.nNF}",
                                            color = AccentPrimary,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                        Text(
                                            text = "R$ %.2f".format(n.vNF),
                                            color = SuccessGreen,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Text(
                                        text = n.fornNome,
                                        color = TextLight,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Text(text = "Emissão: ", color = TextMuted, fontSize = 11.sp)
                                            Text(text = n.dhEmi, color = TextLight, fontSize = 11.sp)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Text(text = "Entrada: ", color = TextMuted, fontSize = 11.sp)
                                            Text(text = n.entrada, color = TextLight, fontSize = 11.sp)
                                        }
                                    }

                                    Divider(color = DarkBorder, thickness = 0.5.dp)

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                    ) {
                                        Button(
                                            onClick = { selectedInvoiceForView = n },
                                            colors = ButtonDefaults.buttonColors(containerColor = DarkPanel2),
                                            shape = RoundedCornerShape(4.dp),
                                            border = BorderStroke(1.dp, DarkBorder),
                                            modifier = Modifier.weight(1f).height(32.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text(text = "Detalhes da Nota", fontSize = 11.sp, color = TextLight)
                                        }

                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.size(32.dp).background(DangerRed.copy(alpha = 0.12f), RoundedCornerShape(4.dp)).border(BorderStroke(1.dp, DangerRed.copy(alpha = 0.25f)), RoundedCornerShape(4.dp)).clickable {
                                                viewModel.deleteEntryInvoice(n.id)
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

    // Modal Import xml dialog
    if (showingImportDialog) {
        ImportXmlDialog(
            viewModel = viewModel,
            onDismiss = { showingImportDialog = false }
        )
    }

    // Modal view invoice details
    selectedInvoiceForView?.let { invoice ->
        ViewInvoiceDetailsDialog(
            invoice = invoice,
            viewModel = viewModel,
            onDismiss = { selectedInvoiceForView = null }
        )
    }
}

@Composable
fun ImportXmlDialog(viewModel: ErpViewModel, onDismiss: () -> Unit) {
    var parsedResult by remember { mutableStateOf<ParsedXmlNfe?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current

    val fileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(it)
                if (inputStream != null) {
                    viewModel.importXml(
                        inputStream = inputStream,
                        onParsed = { parsed ->
                            parsedResult = parsed
                            errorMessage = null
                        },
                        onError = { err ->
                            errorMessage = err
                            parsedResult = null
                        }
                    )
                }
            } catch (e: Exception) {
                errorMessage = e.message ?: "Erro ao carregar o arquivo"
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            parsedResult?.let { parsed ->
                Button(
                    onClick = {
                        viewModel.saveImportedInvoice(parsed)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)
                ) {
                    Text(text = "Importar e Escriturar", color = Color.White)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancelar", color = TextMuted)
            }
        },
        title = {
            Text(text = "🧾 Importar NFe (XML)", color = TextLight, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        },
        containerColor = DarkPanel,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.widthIn(max = 500.dp).fillMaxWidth(0.95f).heightIn(max = 530.dp),
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            // Upload Drag Drop button
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                border = BorderStroke(2.dp, DarkBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clickable { fileLauncher.launch("text/xml") }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "📁", fontSize = 28.sp)
                    Text(text = "Selecione o arquivo XML de NF-e", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Clique aqui para navegar pelo celular", color = TextDark, fontSize = 10.sp)
                }
            }

            // Quick inject testing buttons!
            Button(
                onClick = {
                    val mockXmlStream = ByteArrayInputStream(getMockXmlString().toByteArray())
                    viewModel.importXml(
                        inputStream = mockXmlStream,
                        onParsed = { parsed ->
                            parsedResult = parsed
                            errorMessage = null
                        },
                        onError = { err ->
                            errorMessage = err
                            parsedResult = null
                        }
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentSecondary.copy(alpha = 0.15f)),
                border = BorderStroke(1.dp, AccentSecondary),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "⚡ Injetar XML de Teste (Mock)", color = AccentSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            errorMessage?.let { err ->
                Card(colors = CardDefaults.cardColors(containerColor = DangerRed.copy(alpha = 0.15f)), border = BorderStroke(1.dp, DangerRed)) {
                    Text(text = "Erro: $err", color = DangerRed, fontSize = 11.sp, modifier = Modifier.padding(12.dp))
                }
            }

            parsedResult?.let { parsed ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "Dados do Fornecedor:", color = AccentPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Nome: ${parsed.fornecedor.razao}", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(text = "CNPJ: ${parsed.fornecedor.doc}", color = TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        Text(text = "Cidade: ${parsed.fornecedor.cidade}", color = TextMuted, fontSize = 11.sp)

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(text = "Resumo da Nota Fiscal:", color = AccentPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Nº Nota: ${parsed.invoice.nNF} | Série: ${parsed.invoice.serie}", color = TextLight, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        Text(text = "Chave: ${parsed.invoice.chNFe}", color = TextDark, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        Text(text = "Valor Total: R$ %.2f".format(parsed.invoice.vNF), color = SuccessGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }

                Text(text = "Itens mapeados (${parsed.items.size}):", color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Card(colors = CardDefaults.cardColors(containerColor = DarkPanel2)) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        parsed.items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = item.cProd, color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.width(80.dp))
                                Text(text = item.xProd, color = TextLight, fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1)
                                Text(text = "%.0f %s".format(item.qCom, item.uCom), color = TextMuted, fontSize = 11.sp)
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
fun ViewInvoiceDetailsDialog(invoice: EntryInvoice, viewModel: ErpViewModel, onDismiss: () -> Unit) {
    var itemsList by remember { mutableStateOf<List<EntryInvoiceItem>>(emptyList()) }
    LaunchedEffect(invoice.id) {
        viewModel.getNfEntryItems(invoice.id).collect {
            itemsList = it
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary)) {
                Text(text = "Fechar", color = Color.White)
            }
        },
        title = {
            Text(text = "🧾 Detalhes NFe: ${invoice.nNF}", color = TextLight, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        },
        containerColor = DarkPanel,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.widthIn(max = 500.dp).fillMaxWidth(0.95f).heightIn(max = 520.dp),
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
            Card(colors = CardDefaults.cardColors(containerColor = DarkPanel2)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "Fornecedor: ${invoice.fornNome}", color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(text = "CNPJ: ${invoice.fornCNPJ}", color = TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Text(text = "Emissão: ${invoice.dhEmi} | Entrada: ${invoice.entrada}", color = TextDark, fontSize = 11.sp)
                    Text(text = "Total da Nota: R$ %.2f".format(invoice.vNF), color = SuccessGreen, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }

            Text(text = "Itens da Nota:", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            if (itemsList.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AccentSecondary)
                }
            } else {
                Card(colors = CardDefaults.cardColors(containerColor = DarkPanel2)) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        itemsList.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = item.cProd, color = AccentSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.width(80.dp))
                                Column(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                                    Text(text = item.xProd, color = TextLight, fontSize = 11.sp, maxLines = 1)
                                    Text(text = "uCom: ${item.uCom} | vUn: R$ %.2f".format(item.vUnCom), color = TextDark, fontSize = 9.sp)
                                }
                                Text(text = "R$ %.2f".format(item.vProd), color = TextLight, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
    }
)
}

// REALISTIC NF-e XML MOCK STRINGS GENERATION
fun getMockXmlString(): String {
    return """
        <?xml version="1.0" encoding="UTF-8"?>
        <nfeProc xmlns="http://www.portalfiscal.inf.br/nfe" versao="4.00">
            <NFe>
                <infNFe Id="NFe35240698765432000110550010000425781000084940" versao="4.00">
                    <ide>
                        <cUF>35</cUF>
                        <cNF>00084940</cNF>
                        <natOp>Compra para industrializacao</natOp>
                        <mod>55</mod>
                        <serie>1</serie>
                        <nNF>42578</nNF>
                        <dhEmi>2026-06-12T08:00:00-03:00</dhEmi>
                        <tpNF>1</tpNF>
                        <idDest>1</idDest>
                        <cMunFG>3518800</cMunFG>
                        <tpImp>1</tpImp>
                        <tpEmis>1</tpEmis>
                    </ide>
                    <emit>
                        <CNPJ>98765432000110</CNPJ>
                        <xNome>Aços Nacionais SA</xNome>
                        <xFant>Aços Nacionais</xFant>
                        <enderEmit>
                            <xLgr>Av Doutor Renato</xLgr>
                            <nro>400</nro>
                            <xBairro>Distrito Industrial</xBairro>
                            <cMun>3518800</cMun>
                            <xMun>Guarulhos</xMun>
                            <UF>SP</UF>
                            <CEP>07200000</CEP>
                        </enderEmit>
                        <IE>456789123</IE>
                    </emit>
                    <dest>
                        <CNPJ>12345678000190</CNPJ>
                        <xNome>Metalurgica Premium Ltda</xNome>
                        <IE>321654987</IE>
                    </dest>
                    <det nItem="1">
                        <prod>
                            <cProd>MP-0042</cProd>
                            <cEAN>SEM GTIN</cEAN>
                            <xProd>Chapa de Aço 3mm</xProd>
                            <NCM>72085200</NCM>
                            <CFOP>5101</CFOP>
                            <uCom>KG</uCom>
                            <qCom>500.0000</qCom>
                            <vUnCom>8.5000000000</vUnCom>
                            <vProd>4250.00</vProd>
                        </prod>
                    </det>
                    <det nItem="2">
                        <prod>
                            <cProd>MP-0019</cProd>
                            <cEAN>SEM GTIN</cEAN>
                            <xProd>Parafuso M8 x 30</xProd>
                            <NCM>73181500</NCM>
                            <CFOP>5101</CFOP>
                            <uCom>UN</uCom>
                            <qCom>1000.0000</qCom>
                            <vUnCom>0.6500000000</vUnCom>
                            <vProd>650.00</vProd>
                        </prod>
                    </det>
                    <total>
                        <ICMSTot>
                            <vBC>0.00</vBC>
                            <vICMS>0.00</vICMS>
                            <vProd>4900.00</vProd>
                            <vNF>4900.00</vNF>
                        </ICMSTot>
                    </total>
                </infNFe>
            </NFe>
        </nfeProc>
    """.trimIndent()
}
