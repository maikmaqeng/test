package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ErpViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch

enum class ImportExportTab(val title: String, val icon: String) {
    PRODUTOS("Produtos", "⚙"),
    ESTRUTURAS("Estrutura BOM", "◈"),
    PARCEIROS("Parceiros", "🏭")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportExportScreen(viewModel: ErpViewModel) {
    var activeTab by remember { mutableStateOf(ImportExportTab.PRODUTOS) }
    var pasteText by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    val products by viewModel.products.collectAsState()
    val contacts by viewModel.contacts.collectAsState()

    // Real Native Android Storage Access File Picker for reading selected CSV
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            isProcessing = true
            scope.launch {
                try {
                    val inputStream = context.contentResolver.openInputStream(uri)
                    val bytes = inputStream?.readBytes() ?: byteArrayOf()
                    var csvContent = ""
                    if (bytes.isNotEmpty()) {
                        val utf8String = String(bytes, Charsets.UTF_8)
                        csvContent = if (utf8String.contains("\uFFFD")) {
                            try {
                                String(bytes, java.nio.charset.Charset.forName("Windows-1252"))
                            } catch (e: Exception) {
                                String(bytes, Charsets.ISO_8859_1)
                            }
                        } else {
                            utf8String
                        }
                    }
                    if (csvContent.isNotBlank()) {
                        val count = when (activeTab) {
                            ImportExportTab.PRODUTOS -> viewModel.importProductsFromCsv(csvContent)
                            ImportExportTab.ESTRUTURAS -> viewModel.importBomsFromCsv(csvContent)
                            ImportExportTab.PARCEIROS -> viewModel.importContactsFromCsv(csvContent)
                        }
                        viewModel.showToast("✓ Sucesso! $count registros importados/atualizados.")
                    } else {
                        viewModel.showToast("Erro: O arquivo selecionado está vazio!")
                    }
                } catch (e: Exception) {
                    viewModel.showToast("Erro ao ler arquivo: ${e.message}")
                } finally {
                    isProcessing = false
                }
            }
        }
    }

    // Define content templates
    val prodTemplate = "codigo;descricao;ncm;grupo;un;tipo;opcao;revisao;comp;alt;larg;pesob;pesol;valor;obs\n" +
            "PA-0001;Eixo de Transmissão Principal 50mm;84831019;EIXOS;UN;Produto Acabado;Fabricado;A;500.0;50.0;50.0;7.5;7.2;1200.00;Aço temperado retificado\n" +
            "MP-0010;Barra de Aço SAE 1045 Ø60mm;72283000;METAIS;MT;Matéria-Prima;Comprado;1;1000.0;60.0;60.0;22.2;22.2;180.00;Barra bruta laminada\n" +
            "INS-0005;Graxa Industrial de Lítio NLGI 2;34031900;QUIMICOS;KG;Insumo;Comprado;1;0.0;0.0;0.0;1.0;1.0;45.00;Para lubrificação de rolamentos"

    val bomTemplate = "codigo_pai;codigo_componente;qtd;un\n" +
            "PA-0001;MP-0010;0.5;MT\n" +
            "PA-0001;INS-0005;0.1;KG"

    val partnerTemplate = "tipo;pessoa;doc;ie;im;razao;fantasia;cep;cidade;end;tel;cel;email\n" +
            "Fornecedor;J;12.345.678/0001-90;111.222.333.444;;Metalúrgica Alfa Ltda;Alfa Metais;13450-000;Americana - SP;Rua João Pessoa, 123;1934061122;19991223344;vendas@alfametais.com.br\n" +
            "Cliente;F;444.333.222-11;;;Carlos Silva;;01234-567;São Paulo - SP;Av Paulista, 1000;1132456789;11987654321;carlos@email.com"

    val currentTemplate = when (activeTab) {
        ImportExportTab.PRODUTOS -> prodTemplate
        ImportExportTab.ESTRUTURAS -> bomTemplate
        ImportExportTab.PARCEIROS -> partnerTemplate
    }

    val currentFilename = when (activeTab) {
        ImportExportTab.PRODUTOS -> "modelo_produtos.xls"
        ImportExportTab.ESTRUTURAS -> "modelo_estrutura_bom.xls"
        ImportExportTab.PARCEIROS -> "modelo_parceiros.xls"
    }

    Scaffold(
        containerColor = DarkBg,
        modifier = Modifier.fillMaxSize()
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // General Informative Header
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkPanel),
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "💾 Central de Integração de Dados",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Importe ou exporte dados do sistema usando arquivos de planilhas. Baixe e compartilhe arquivos com formatação nativa do Microsoft Excel (.xls). Excelente para edição rápida e importação instantânea!",
                        color = TextMuted,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            // Custom Segmented Pill Tab Selectors
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ImportExportTab.values().forEach { tab ->
                    val isSelected = tab == activeTab
                    Button(
                        onClick = {
                            activeTab = tab
                            pasteText = "" // Reset paste buffer
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) AccentPrimary else DarkPanel,
                            contentColor = if (isSelected) Color.White else TextMuted
                        ),
                        border = if (isSelected) null else BorderStroke(1.dp, DarkBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = tab.icon, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = tab.title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // SECTION 1: Standard Spreadsheets Format Model
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkPanel),
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = AccentPrimary.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                text = "📋",
                                color = AccentPrimary,
                                modifier = Modifier.padding(6.dp),
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            text = "A. Planilha Modelo de Importação",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Colunas exigidas:",
                        color = TextLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Simulated visual CSV structure display
                    Column(
                        modifier = Modifier
                            .background(DarkPanel2, RoundedCornerShape(6.dp))
                            .border(1.dp, DarkBorder, RoundedCornerShape(6.dp))
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        val columnsList = currentTemplate.lines().firstOrNull()?.split(";") ?: emptyList()
                        Text(
                            text = columnsList.joinToString("  |  "),
                            color = AccentSecondary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Copy Model
                        OutlinedButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(currentTemplate))
                                viewModel.showToast("✓ Modelo copiado para área de transferência!")
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextLight),
                            border = BorderStroke(1.dp, DarkBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copiar",
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Copiar Texto Modelo", fontSize = 11.sp)
                        }

                        // Share Model file
                        OutlinedButton(
                            onClick = {
                                val xlsContent = csvToExcelHtml(currentTemplate)
                                shareExcelFile(context, currentFilename, xlsContent, viewModel)
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextLight),
                            border = BorderStroke(1.dp, DarkBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Compartilhar",
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Baixar Modelo Excel (.xls)", fontSize = 11.sp)
                        }
                    }
                }
            }

            // SECTION 2: Import Interface
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkPanel),
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = AccentSecondary.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                text = "📥",
                                color = AccentSecondary,
                                modifier = Modifier.padding(6.dp),
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            text = "B. Enviar Dados",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Option A: Selection files natively
                    Button(
                        onClick = { filePickerLauncher.launch("text/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentSecondary, contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileUpload,
                            contentDescription = "Upload",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Selecionar Arquivo de Planilha (.csv)", fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Decorative subtitle separator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = DarkBorder)
                        Text(
                            text = "OU COLE OS DADOS ABAIXO",
                            color = TextDark,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = DarkBorder)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = pasteText,
                        onValueChange = { pasteText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        placeholder = {
                            Text(
                                "Cole e edite as linhas da planilha separadas por ';' ou ','...\nExemplo:\n" +
                                        currentTemplate.lines().getOrNull(0) + "\n" +
                                        currentTemplate.lines().getOrNull(1),
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkPanel2,
                            unfocusedContainerColor = DarkPanel2,
                            focusedBorderColor = AccentPrimary,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        textStyle = LocalTextStyle.current.copy(
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (pasteText.isBlank()) {
                                viewModel.showToast("Cole o conteúdo em texto antes de importar!")
                                return@Button
                            }
                            isProcessing = true
                            scope.launch {
                                try {
                                    val count = when (activeTab) {
                                        ImportExportTab.PRODUTOS -> viewModel.importProductsFromCsv(pasteText)
                                        ImportExportTab.ESTRUTURAS -> viewModel.importBomsFromCsv(pasteText)
                                        ImportExportTab.PARCEIROS -> viewModel.importContactsFromCsv(pasteText)
                                    }
                                    viewModel.showToast("✓ Sucesso! $count registros importados/atualizados.")
                                    pasteText = "" // Clean pasted content after import completes successfully
                                } catch (e: Exception) {
                                    viewModel.showToast("Erro de formatação: ${e.message}")
                                } finally {
                                    isProcessing = false
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isProcessing,
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                        } else {
                            Text(text = "Processar Importação de Texto", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .background(AccentPrimary.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Nota",
                            tint = AccentSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Duplicidades de código ou documento já existentes serão atualizadas automaticamente (upsert).",
                            color = TextMuted,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            // SECTION 3: Export Data Interface
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkPanel),
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = SuccessGreen.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                text = "📤",
                                color = SuccessGreen,
                                modifier = Modifier.padding(6.dp),
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            text = "C. Exportar Banco de Dados Atual",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val recordCount = when (activeTab) {
                        ImportExportTab.PRODUTOS -> products.size
                        ImportExportTab.ESTRUTURAS -> "calculando..."
                        ImportExportTab.PARCEIROS -> contacts.size
                    }

                    Text(
                        text = "Registros prontos para exportar: $recordCount",
                        color = TextLight,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Copy Current DB To Clipboard
                        OutlinedButton(
                            onClick = {
                                val filename = when (activeTab) {
                                    ImportExportTab.PRODUTOS -> "${activeTab.title.lowercase()}_cadastros.csv"
                                    else -> "${activeTab.title.lowercase()}_dados.csv"
                                }
                                showExportAction(viewModel, scope, activeTab, clipboardOnly = true, context, filename)
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, DarkBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copiar",
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Copiar Tudo (CSV)", fontSize = 11.sp)
                        }

                        // Share Intent export file
                        OutlinedButton(
                            onClick = {
                                val filename = when (activeTab) {
                                    ImportExportTab.PRODUTOS -> "exportacao_produtos.xls"
                                    ImportExportTab.ESTRUTURAS -> "exportacao_estruturas.xls"
                                    ImportExportTab.PARCEIROS -> "exportacao_parceiros.xls"
                                }
                                showExportAction(viewModel, scope, activeTab, clipboardOnly = false, context, filename)
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, DarkBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Exportar",
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Compartilhar Excel (.xls)", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

private fun showExportAction(
    viewModel: ErpViewModel,
    scope: kotlinx.coroutines.CoroutineScope,
    tab: ImportExportTab,
    clipboardOnly: Boolean,
    context: Context,
    filename: String
) {
    scope.launch {
        try {
            val csvData = when (tab) {
                ImportExportTab.PRODUTOS -> viewModel.exportProductsToCsv()
                ImportExportTab.ESTRUTURAS -> viewModel.exportBomsToCsv()
                ImportExportTab.PARCEIROS -> viewModel.exportContactsToCsv()
            }
            if (clipboardOnly) {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Exportação CSV", csvData))
                viewModel.showToast("✓ Copiado para área de transferência!")
            } else {
                val xlsData = csvToExcelHtml(csvData)
                shareExcelFile(context, filename, xlsData, viewModel)
            }
        } catch (e: Exception) {
            viewModel.showToast("Erro ao exportar dados: ${e.message}")
        }
    }
}

fun csvToExcelHtml(csv: String): String {
    val builder = java.lang.StringBuilder()
    builder.append("<html xmlns:o=\"urn:schemas-microsoft-com:office:office\" ")
    builder.append("xmlns:x=\"urn:schemas-microsoft-com:office:excel\" ")
    builder.append("xmlns=\"http://www.w3.org/TR/REC-html40\">\n")
    builder.append("<head>\n")
    builder.append("<meta http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\">\n")
    builder.append("<style>\n")
    builder.append("  table { border-collapse: collapse; margin-top: 10px; }\n")
    builder.append("  th { background-color: #2E3B4E; color: white; font-weight: bold; border: 1px solid #1E2633; padding: 8px; text-align: left; }\n")
    builder.append("  td { mso-number-format:\"\\@\"; border: 1px solid #E0E0E0; padding: 8px; }\n")
    builder.append("</style>\n")
    builder.append("</head>\n")
    builder.append("<body>\n")
    builder.append("<h2>IndusERP - Central de Integração</h2>\n")
    builder.append("<table>\n")

    val lines = csv.lines()
    var isHeader = true
    for (line in lines) {
        if (line.trim().isEmpty()) continue
        val delimiter = if (line.contains(";")) ";" else ","
        val cells = line.split(delimiter)
        builder.append("  <tr>\n")
        for (cell in cells) {
            val sanitized = cell.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;")
            if (isHeader) {
                builder.append("    <th>$sanitized</th>\n")
            } else {
                builder.append("    <td>$sanitized</td>\n")
            }
        }
        builder.append("  </tr>\n")
        isHeader = false
    }

    builder.append("</table>\n")
    builder.append("</body>\n")
    builder.append("</html>")
    return builder.toString()
}

fun shareExcelFile(context: Context, filename: String, content: String, viewModel: ErpViewModel) {
    try {
        val cachePath = File(context.cacheDir, "shared_sheets")
        if (!cachePath.exists()) {
            cachePath.mkdirs()
        }
        val file = File(cachePath, filename)
        val outputStream = FileOutputStream(file)
        outputStream.write(content.toByteArray(Charsets.UTF_8))
        outputStream.close()

        val authority = "${context.packageName}.fileprovider"
        val fileUri = FileProvider.getUriForFile(context, authority, file)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.ms-excel"
            putExtra(Intent.EXTRA_SUBJECT, filename)
            putExtra(Intent.EXTRA_STREAM, fileUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Compartilhar Planilha Excel"))
    } catch (e: Exception) {
        viewModel.showToast("Erro ao gerar arquivo Excel: ${e.message}")
        e.printStackTrace()
    }
}
