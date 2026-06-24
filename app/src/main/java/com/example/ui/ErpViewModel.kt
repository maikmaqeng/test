package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.util.ParsedXmlNfe
import com.example.util.XmlParserUtility
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class Screen(val title: String, val shortTitle: String, val icon: String) {
    DASHBOARD("Dashboard", "Dashboard", "⬡"),
    PRODUTOS("Produtos", "Produtos", "🏷"),
    ESTRUTURAS("Estruturas (BOM)", "BOM", "◈"),
    PEDIDOS("Pedidos de Venda", "Pedidos", "📋"),
    FORNECEDORES("Fornecedores / Clientes", "Parceiros", "🏭"),
    NECESSIDADE("Necessidade de Compra", "MRP", "📦"),
    COMPRAS("Pedidos de Compra", "Compras", "🛒"),
    NOTAS("Notas de Entrada", "Entradas", "🧾"),
    NF_SAIDA("NF de Saída", "Faturamento", "📤"),
    ESTOQUE("Estoque", "Estoque", "📊"),
    FINANCEIRO("Financeiro", "Financeiro", "💵"),
    CONFIG_SHORTCUTS("Configurar", "Configurar", "🛠"),
    IMPORT_EXPORT("Importar & Exportar", "Dados", "💾")
}

class ErpViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = ErpRepository(db)

    var currentScreen by mutableStateOf(Screen.DASHBOARD)
    var toastMessage by mutableStateOf<String?>(null)

    var pendingEditSalesOrderId by mutableStateOf<Int?>(null)
    var pendingEditStockItemId by mutableStateOf<Int?>(null)
    var pendingEditRequirementId by mutableStateOf<Int?>(null)
    var pendingNCForPurchaseOrder by mutableStateOf<Pair<PurchaseRequirement, List<PurchaseRequirementItem>>?>(null)

    fun triggerAlertEdit(alert: ErpAlert) {
        when (alert.type) {
            AlertType.STOCK_CRITICAL -> {
                pendingEditStockItemId = alert.itemId
                currentScreen = Screen.ESTOQUE
            }
            AlertType.ORDER_DEADLINE -> {
                pendingEditSalesOrderId = alert.itemId
                currentScreen = Screen.PEDIDOS
            }
            AlertType.REQUIREMENT_DELAYED -> {
                pendingEditRequirementId = alert.itemId
                currentScreen = Screen.NECESSIDADE
            }
        }
    }

    // Configurable shortcuts using SharedPreferences
    private val prefs = application.getSharedPreferences("erp_shortcuts", android.content.Context.MODE_PRIVATE)

    private val _bottomBarShortcuts = MutableStateFlow<List<Screen>>(loadShortcuts())
    val bottomBarShortcuts: StateFlow<List<Screen>> = _bottomBarShortcuts.asStateFlow()

    private fun loadShortcuts(): List<Screen> {
        val saved = prefs.getString("shortcuts", null)
        if (saved != null) {
            val names = saved.split(",")
            val list = names.mapNotNull { name ->
                try {
                    Screen.valueOf(name)
                } catch (e: Exception) {
                    null
                }
            }
            if (list.isNotEmpty()) return list
        }
        return listOf(
            Screen.DASHBOARD,
            Screen.PRODUTOS,
            Screen.PEDIDOS,
            Screen.ESTOQUE
        )
    }

    fun saveShortcuts(list: List<Screen>) {
        val str = list.joinToString(",") { it.name }
        prefs.edit().putString("shortcuts", str).apply()
        _bottomBarShortcuts.value = list
        showToast("Atalhos da barra inferior atualizados!")
    }

    private val _productGroups = MutableStateFlow<List<String>>(loadProductGroups())
    val productGroups: StateFlow<List<String>> = _productGroups.asStateFlow()

    private val _productTypes = MutableStateFlow<List<String>>(loadProductTypes())
    val productTypes: StateFlow<List<String>> = _productTypes.asStateFlow()

    private val _productUnits = MutableStateFlow<List<String>>(loadProductUnits())
    val productUnits: StateFlow<List<String>> = _productUnits.asStateFlow()

    private val _productSupplyOptions = MutableStateFlow<List<String>>(loadProductSupplyOptions())
    val productSupplyOptions: StateFlow<List<String>> = _productSupplyOptions.asStateFlow()

    private fun loadProductGroups(): List<String> {
        val saved = prefs.getString("product_groups", null)
        if (saved != null) {
            val list = saved.split("|").filter { it.isNotEmpty() }
            if (list.isNotEmpty()) return list
        }
        return listOf("Mecânico", "Elétrico", "Estrutural", "Hidráulico", "Acabamento", "Lubrificação", "Fixadores", "Outros")
    }

    private fun loadProductTypes(): List<String> {
        val saved = prefs.getString("product_types", null)
        if (saved != null) {
            val list = saved.split("|").filter { it.isNotEmpty() }
            if (list.isNotEmpty()) return list
        }
        return listOf("Produto Acabado", "Matéria-Prima", "Insumo", "Serviço")
    }

    private fun loadProductUnits(): List<String> {
        val saved = prefs.getString("product_units", null)
        if (saved != null) {
            val list = saved.split("|").filter { it.isNotEmpty() }
            if (list.isNotEmpty()) return list
        }
        return listOf("UN", "KG", "LT", "M", "M²", "PC", "CJ", "LATA", "CX")
    }

    private fun loadProductSupplyOptions(): List<String> {
        val saved = prefs.getString("product_supply_options", null)
        if (saved != null) {
            val list = saved.split("|").filter { it.isNotEmpty() }
            if (list.isNotEmpty()) return list
        }
        return listOf("Fabricado", "Comprado", "Terceirizado")
    }

    fun saveProductGroups(list: List<String>) {
        val str = list.joinToString("|")
        prefs.edit().putString("product_groups", str).apply()
        _productGroups.value = list
    }

    fun saveProductTypes(list: List<String>) {
        val str = list.joinToString("|")
        prefs.edit().putString("product_types", str).apply()
        _productTypes.value = list
    }

    fun saveProductUnits(list: List<String>) {
        val str = list.joinToString("|")
        prefs.edit().putString("product_units", str).apply()
        _productUnits.value = list
    }

    fun saveProductSupplyOptions(list: List<String>) {
        val str = list.joinToString("|")
        prefs.edit().putString("product_supply_options", str).apply()
        _productSupplyOptions.value = list
    }

    // Seeding trigger during initialization
    init {
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    // State flows from Repository
    val products: StateFlow<List<Product>> = repository.products
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val salesOrders: StateFlow<List<SalesOrder>> = repository.salesOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contacts: StateFlow<List<FornecedorCliente>> = repository.contacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val requirements: StateFlow<List<PurchaseRequirement>> = repository.requirements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val purchaseOrders: StateFlow<List<PurchaseOrder>> = repository.purchaseOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val entryInvoices: StateFlow<List<EntryInvoice>> = repository.entryInvoices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val outboundInvoices: StateFlow<List<OutboundInvoice>> = repository.outboundInvoices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stock: StateFlow<List<StockItem>> = repository.stock
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val parentIdsWithBom: StateFlow<List<Int>> = repository.parentIdsWithBom
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val financialEntries: StateFlow<List<FinancialEntry>> = repository.financialEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeAlerts: StateFlow<List<ErpAlert>> = combine(
        products, stock, salesOrders, requirements
    ) { prodList, stockList, orderList, reqList ->
        val alerts = mutableListOf<ErpAlert>()
        val today = Date()

        // 1. Stock Critical Alerts
        stockList.forEach { s ->
            val p = prodList.find { it.id == s.prodId }
            if (p != null && s.qtd <= s.minimo && s.minimo > 0) {
                alerts.add(
                    ErpAlert(
                        id = "stock_${s.id}",
                        type = AlertType.STOCK_CRITICAL,
                        title = "Estoque Crítico: ${p.codigo}",
                        description = "Quantidade em estoque (${s.qtd} ${p.un}) está abaixo do mínimo exigido (${s.minimo} ${p.un}).",
                        screen = Screen.ESTOQUE,
                        itemId = s.id
                    )
                )
            }
        }

        // 2. Sales Order Delivery Deadline Alerts (<= 5 working days)
        orderList.forEach { o ->
            if (o.status != "Concluído") {
                val creationDate = parseDate(o.dataCriacao)
                if (creationDate != null) {
                    val deliveryDate = addWorkingDays(creationDate, o.prazo)
                    val remainingUd = getWorkingDaysBetween(today, deliveryDate)
                    if (remainingUd <= 5) {
                        val alertText = if (remainingUd < 0) {
                            "ATRASADO em ${-remainingUd} d.u. (Prazo de ${o.prazo} d.u. venceu em ${SimpleDateFormat("dd.MM.yy", Locale.getDefault()).format(deliveryDate)})."
                        } else if (remainingUd == 0) {
                            "ENTREGA HOJE! (Prazo de ${o.prazo} d.u. vence hoje)."
                        } else {
                            "Sinal de atenção! Entrega em $remainingUd d.u. (Prazo de ${o.prazo} d.u. vence em ${SimpleDateFormat("dd.MM.yy", Locale.getDefault()).format(deliveryDate)})."
                        }
                        alerts.add(
                            ErpAlert(
                                id = "order_${o.id}",
                                type = AlertType.ORDER_DEADLINE,
                                title = "Prazo do Pedido de Venda: ${o.num}",
                                description = "Cliente: ${o.razao}. Produto: ${o.produtoNome}. $alertText",
                                screen = Screen.PEDIDOS,
                                itemId = o.id
                            )
                        )
                    }
                }
            }
        }

        // 3. Purchase Requirement Delayed Alerts (> 2 working days in Pendente)
        reqList.forEach { r ->
            if (r.status == "Pendente") {
                val creationDate = parseDate(r.dataCriacao)
                if (creationDate != null) {
                    val elapsedUd = getWorkingDaysBetween(creationDate, today)
                    if (elapsedUd > 2) {
                        alerts.add(
                            ErpAlert(
                                id = "req_${r.id}",
                                type = AlertType.REQUIREMENT_DELAYED,
                                title = "Necessidade Travada: ${r.num}",
                                description = "Esta necessidade de compra está pendente há $elapsedUd d.u. sem colocação de pedido de compra (Gerada em ${r.dataCriacao}). Ref: ${r.ref}.",
                                screen = Screen.NECESSIDADE,
                                itemId = r.id
                            )
                        )
                    }
                }
            }
        }

        alerts
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun parseDate(dateStr: String): Date? {
        if (dateStr.isBlank()) return null
        val formats = listOf("dd.MM.yy", "dd/MM/yy", "dd.MM.yyyy", "dd/MM/yyyy", "yyyy-MM-dd")
        for (format in formats) {
            try {
                val sdf = SimpleDateFormat(format, Locale.getDefault())
                val date = sdf.parse(dateStr.trim())
                if (date != null) return date
            } catch (e: Exception) {
                // Ignore
            }
        }
        return null
    }

    private fun addWorkingDays(startDate: Date, workingDays: Int): Date {
        val cal = Calendar.getInstance()
        cal.time = startDate
        var added = 0
        while (added < workingDays) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
            if (dayOfWeek != Calendar.SATURDAY && dayOfWeek != Calendar.SUNDAY) {
                added++
            }
        }
        return cal.time
    }

    private fun getWorkingDaysBetween(startDate: Date, endDate: Date): Int {
        val calStart = Calendar.getInstance().apply {
            time = startDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val calEnd = Calendar.getInstance().apply {
            time = endDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (calStart.after(calEnd)) {
            var count = 0
            val tempCal = Calendar.getInstance().apply {
                time = calEnd.time
            }
            while (tempCal.before(calStart)) {
                val dayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK)
                if (dayOfWeek != Calendar.SATURDAY && dayOfWeek != Calendar.SUNDAY) {
                    count--
                }
                tempCal.add(Calendar.DAY_OF_YEAR, 1)
            }
            return count
        }

        var count = 0
        val tempCal = Calendar.getInstance().apply {
            time = calStart.time
        }
        while (tempCal.before(calEnd)) {
            tempCal.add(Calendar.DAY_OF_YEAR, 1)
            val dayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK)
            if (dayOfWeek != Calendar.SATURDAY && dayOfWeek != Calendar.SUNDAY) {
                count++
            }
        }
        return count
    }

    // SHOW TOAST HELPER
    fun showToast(msg: String) {
        toastMessage = msg
    }

    fun dismissToast() {
        toastMessage = null
    }

    // PRODUCTS ACTIONS
    fun saveProduct(product: Product) {
        viewModelScope.launch {
            try {
                repository.saveProduct(product)
                showToast("Produto salvo com sucesso!")
            } catch (e: Exception) {
                showToast("Erro ao salvar produto: ${e.message}")
            }
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            try {
                repository.deleteProduct(product)
                showToast("Produto excluído com sucesso.")
            } catch (e: Exception) {
                showToast("Erro ao excluir produto: ${e.message}")
            }
        }
    }

    // BOM ACTIONS
    fun getBomItems(paiId: Int): Flow<List<BomItem>> {
        return repository.getBomItems(paiId)
    }

    suspend fun getBomItemsSync(paiId: Int): List<BomItem> {
        return repository.getBomItemsSync(paiId)
    }

    fun saveBom(paiId: Int, items: List<BomItem>) {
        viewModelScope.launch {
            try {
                repository.saveBom(paiId, items)
                showToast("Estrutura (BOM) salva com sucesso!")
            } catch (e: Exception) {
                showToast("Erro ao salvar estrutura: ${e.message}")
            }
        }
    }

    // SALES ORDERS
    fun saveSalesOrder(order: SalesOrder) {
        viewModelScope.launch {
            try {
                repository.saveSalesOrder(order)
                showToast("Pedido de Venda salvo com sucesso!")
            } catch (e: Exception) {
                showToast("Erro ao salvar pedido: ${e.message}")
            }
        }
    }

    fun deleteSalesOrder(order: SalesOrder) {
        viewModelScope.launch {
            try {
                repository.deleteSalesOrder(order)
                showToast("Pedido de Venda excluído.")
            } catch (e: Exception) {
                showToast("Erro ao excluir pedido: ${e.message}")
            }
        }
    }

    // CONTACTS
    fun saveContact(item: FornecedorCliente) {
        viewModelScope.launch {
            try {
                repository.saveContact(item)
                showToast("Registro empresarial salvo!")
            } catch (e: Exception) {
                showToast("Erro ao registrar doador: ${e.message}")
            }
        }
    }

    fun deleteContact(item: FornecedorCliente) {
        viewModelScope.launch {
            try {
                repository.deleteContact(item)
                showToast("Registro excluído com sucesso.")
            } catch (e: Exception) {
                showToast("Erro ao excluir contato: ${e.message}")
            }
        }
    }

    // PURCHASE REQUIREMENTS (NC)
    fun getNcItems(ncId: Int): Flow<List<PurchaseRequirementItem>> {
        return repository.getNcItems(ncId)
    }

    suspend fun getNcItemsSync(ncId: Int): List<PurchaseRequirementItem> {
        return repository.getNcItemsSync(ncId)
    }

    fun saveRequirement(req: PurchaseRequirement, items: List<PurchaseRequirementItem>) {
        viewModelScope.launch {
            try {
                repository.saveRequirement(req, items)
                showToast("Necessidade de Compra salva!")
            } catch (e: Exception) {
                showToast("Erro ao salvar NC: ${e.message}")
            }
        }
    }

    fun deleteRequirement(id: Int) {
        viewModelScope.launch {
            try {
                repository.deleteRequirement(id)
                showToast("Necessidade excluída.")
            } catch (e: Exception) {
                showToast("Erro ao excluir NC: ${e.message}")
            }
        }
    }

    // PURCHASE ORDERS (PC)
    fun getPcItems(pcId: Int): Flow<List<PurchaseOrderItem>> {
        return repository.getPcItems(pcId)
    }

    fun savePurchaseOrder(po: PurchaseOrder, items: List<PurchaseOrderItem>) {
        viewModelScope.launch {
            try {
                repository.savePurchaseOrder(po, items)
                // If it originated from NC, let's mark NC status as "Em Compra" as helper!
                if (po.ncOrig.isNotEmpty()) {
                    val nc = requirements.value.find { it.num == po.ncOrig }
                    if (nc != null) {
                        repository.updateRequirementStatus(nc, "Em Compra")
                    }
                }
                showToast("Pedido de Compra emitido!")
            } catch (e: Exception) {
                showToast("Erro ao emitir PC: ${e.message}")
            }
        }
    }

    fun deletePurchaseOrder(id: Int) {
        viewModelScope.launch {
            try {
                repository.deletePurchaseOrder(id)
                showToast("Pedido de Compra excluído.")
            } catch (e: Exception) {
                showToast("Erro ao excluir PC: ${e.message}")
            }
        }
    }

    // XML IMPORT / FISCAL ENTRY
    fun importXml(inputStream: InputStream, onParsed: (ParsedXmlNfe) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val parsed = XmlParserUtility.parseNfe(inputStream)
                onParsed(parsed)
            } catch (e: Exception) {
                onError(e.message ?: "Erro desconhecido ao ler XML")
            }
        }
    }

    fun saveImportedInvoice(parsed: ParsedXmlNfe) {
        viewModelScope.launch {
            try {
                val supplierName = repository.importXmlInvoice(parsed.invoice, parsed.items, parsed.fornecedor)
                showToast("Nota Fiscal ${parsed.invoice.nNF} importada de $supplierName. Estoque atualizado!")
            } catch (e: Exception) {
                showToast("Erro ao escriturar XML: ${e.message}")
            }
        }
    }

    fun deleteEntryInvoice(id: Int) {
        viewModelScope.launch {
            try {
                repository.deleteEntryInvoice(id)
                showToast("NF de Entrada removida do cadastro.")
            } catch (e: Exception) {
                showToast("Erro ao remover NF: ${e.message}")
            }
        }
    }

    // OUTBOUND SALES INVOICES (NF SAIDA)
    fun getNfsItems(nfsId: Int): Flow<List<OutboundInvoiceItem>> {
        return repository.getNfsItems(nfsId)
    }

    fun saveOutboundInvoice(nfs: OutboundInvoice, items: List<OutboundInvoiceItem>) {
        viewModelScope.launch {
            try {
                repository.saveOutboundInvoice(nfs, items)
                // If outbound invoice is emitted, we can set original sales order as "Concluído" if matched!
                if (nfs.status == "Emitida" && nfs.pedRef.isNotEmpty()) {
                    val matchedSales = salesOrders.value.find { it.num == nfs.pedRef }
                    if (matchedSales != null) {
                        repository.saveSalesOrder(matchedSales.copy(status = "Concluído"))
                    }
                }
                showToast(if (nfs.status == "Emitida") "NF de Saída emitida com sucesso!" else "Rascunho de NF-e salvo.")
            } catch (e: Exception) {
                showToast("Erro ao salvar NF de Saída: ${e.message}")
            }
        }
    }

    fun deleteOutboundInvoice(id: Int) {
        viewModelScope.launch {
            try {
                repository.deleteOutboundInvoice(id)
                showToast("NF-e de Saída removida.")
            } catch (e: Exception) {
                showToast("Erro ao excluir NF-e: ${e.message}")
            }
        }
    }

    fun cancelarOutboundInvoice(nfs: OutboundInvoice) {
        viewModelScope.launch {
            try {
                repository.cancelOutboundInvoice(nfs)
                showToast("NF-e de Saída Cancelada.")
            } catch (e: Exception) {
                showToast("Erro ao cancelar NF-e: ${e.message}")
            }
        }
    }

    // STOCK MANAGEMENT
    fun saveStockMinimo(prodId: Int, minimo: Double, un: String) {
        viewModelScope.launch {
            try {
                repository.saveStockMinimo(prodId, minimo, un)
                showToast("Configuração de estoque mínimo updated!")
            } catch (e: Exception) {
                showToast("Erro ao salvar estoque mínimo: ${e.message}")
            }
        }
    }

    fun saveStockAdjust(prodId: Int, qty: Double, minimo: Double) {
        viewModelScope.launch {
            try {
                repository.saveStockAdjust(prodId, qty, minimo)
                showToast("Estoque ajustado com sucesso!")
            } catch (e: Exception) {
                showToast("Erro ao ajustar estoque: ${e.message}")
            }
        }
    }

    // FINANCIAL MANAGEMENT
    fun saveFinancialEntry(entry: FinancialEntry) {
        viewModelScope.launch {
            try {
                repository.saveFinancialEntry(entry)
                showToast("Lançamento financeiro registrado com sucesso!")
            } catch (e: Exception) {
                showToast("Erro ao registrar lançamento: ${e.message}")
            }
        }
    }

    fun deleteFinancialEntry(id: Int) {
        viewModelScope.launch {
            try {
                repository.deleteFinancialEntry(id)
                showToast("Lançamento excluído.")
            } catch (e: Exception) {
                showToast("Erro ao excluir lançamento: ${e.message}")
            }
        }
    }

    fun getNfEntryItems(notaId: Int): Flow<List<EntryInvoiceItem>> {
        return repository.getNfEntryItems(notaId)
    }

    // ==========================================
    // IMPORT & EXPORT CSV EXCEL LOGIC
    // ==========================================

    suspend fun exportProductsToCsv(): String {
        val list = products.value
        val sb = StringBuilder()
        sb.append("codigo;descricao;ncm;grupo;un;tipo;opcao;revisao;comp;alt;larg;pesob;pesol;valor;obs\n")
        list.forEach { p ->
            sb.append("${p.codigo};${p.descricao};${p.ncm};${p.grupo};${p.un};${p.tipo};${p.opcao};${p.revisao};${p.comp};${p.alt};${p.larg};${p.pesob};${p.pesol};${p.valor};${p.obs}\n")
        }
        return sb.toString()
    }

    suspend fun exportContactsToCsv(): String {
        val list = contacts.value
        val sb = StringBuilder()
        sb.append("tipo;pessoa;doc;ie;im;razao;fantasia;cep;cidade;end;tel;cel;email\n")
        list.forEach { c ->
            sb.append("${c.tipo};${c.pessoa};${c.doc};${c.ie};${c.im};${c.razao};${c.fantasia};${c.cep};${c.cidade};${c.end};${c.tel};${c.cel};${c.email}\n")
        }
        return sb.toString()
    }

    suspend fun exportBomsToCsv(): String {
        val list = repository.getAllBomItemsSync()
        val prods = products.value
        val prodMap = prods.associateBy { it.id }
        
        val sb = StringBuilder()
        sb.append("codigo_pai;codigo_componente;qtd;un\n")
        list.forEach { item ->
            val parentCode = prodMap[item.paiId]?.codigo ?: ""
            val compCode = prodMap[item.prodId]?.codigo ?: item.codigo
            if (parentCode.isNotBlank() && compCode.isNotBlank()) {
                sb.append("$parentCode;$compCode;${item.qtd};${item.un}\n")
            }
        }
        return sb.toString()
    }

    suspend fun importProductsFromCsv(csvText: String): Int {
        var count = 0
        val lines = csvText.lines()
        if (lines.isEmpty()) return 0
        
        val existingList = products.value
        val existingMap = existingList.associateBy { it.codigo.trim() }

        lines.forEachIndexed { index, line ->
            if (line.isBlank()) return@forEachIndexed
            if (index == 0 && (line.contains("codigo") || line.contains("descricao"))) {
                return@forEachIndexed
            }
            
            val separator = if (line.contains(";")) ";" else ","
            val columns = line.split(separator).map { it.trim().removeSurrounding("\"") }
            if (columns.isEmpty()) return@forEachIndexed
            
            val codigo = columns.getOrNull(0) ?: ""
            if (codigo.isBlank()) return@forEachIndexed
            
            val descricao = columns.getOrNull(1) ?: ""
            val ncm = columns.getOrNull(2) ?: ""
            val grupo = columns.getOrNull(3) ?: ""
            val un = columns.getOrNull(4) ?: ""
            val tipo = columns.getOrNull(5) ?: "Produto Acabado"
            val opcao = columns.getOrNull(6) ?: "Fabricado"
            val revisao = columns.getOrNull(7) ?: "A"
            val comp = columns.getOrNull(8)?.toDoubleOrNull() ?: 0.0
            val alt = columns.getOrNull(9)?.toDoubleOrNull() ?: 0.0
            val larg = columns.getOrNull(10)?.toDoubleOrNull() ?: 0.0
            val pesob = columns.getOrNull(11)?.toDoubleOrNull() ?: 0.0
            val pesol = columns.getOrNull(12)?.toDoubleOrNull() ?: 0.0
            val valor = columns.getOrNull(13)?.toDoubleOrNull() ?: 0.0
            val obs = columns.getOrNull(14) ?: ""
            
            val existing = existingMap[codigo]
            val product = if (existing != null) {
                existing.copy(
                    descricao = descricao,
                    ncm = ncm,
                    grupo = grupo,
                    un = un,
                    tipo = tipo,
                    opcao = opcao,
                    revisao = revisao,
                    comp = comp,
                    alt = alt,
                    larg = larg,
                    pesob = pesob,
                    pesol = pesol,
                    valor = valor,
                    obs = obs
                )
            } else {
                Product(
                    codigo = codigo,
                    descricao = descricao,
                    ncm = ncm,
                    grupo = grupo,
                    un = un,
                    tipo = tipo,
                    opcao = opcao,
                    revisao = revisao,
                    comp = comp,
                    alt = alt,
                    larg = larg,
                    pesob = pesob,
                    pesol = pesol,
                    valor = valor,
                    obs = obs,
                    img = ""
                )
            }
            repository.saveProduct(product)
            count++
        }
        return count
    }

    suspend fun importContactsFromCsv(csvText: String): Int {
        var count = 0
        val lines = csvText.lines()
        if (lines.isEmpty()) return 0
        
        val existingList = contacts.value
        val docMap = existingList.filter { it.doc.isNotBlank() }.associateBy { it.doc.trim() }
        val nameMap = existingList.associateBy { it.razao.trim().lowercase() }

        lines.forEachIndexed { index, line ->
            if (line.isBlank()) return@forEachIndexed
            if (index == 0 && (line.contains("pessoa") || line.contains("razao") || line.contains("cnpj") || line.contains("tipo"))) {
                return@forEachIndexed
            }
            
            val separator = if (line.contains(";")) ";" else ","
            val columns = line.split(separator).map { it.trim().removeSurrounding("\"") }
            if (columns.isEmpty()) return@forEachIndexed
            
            val tipo = columns.getOrNull(0) ?: "Cliente"
            val pessoa = columns.getOrNull(1) ?: "J"
            val doc = columns.getOrNull(2) ?: ""
            val ie = columns.getOrNull(3) ?: ""
            val im = columns.getOrNull(4) ?: ""
            val razao = columns.getOrNull(5) ?: ""
            val fantasia = columns.getOrNull(6) ?: ""
            val cep = columns.getOrNull(7) ?: ""
            val cidade = columns.getOrNull(8) ?: ""
            val end = columns.getOrNull(9) ?: ""
            val tel = columns.getOrNull(10) ?: ""
            val cel = columns.getOrNull(11) ?: ""
            val email = columns.getOrNull(12) ?: ""
            
            if (razao.isBlank() && doc.isBlank()) return@forEachIndexed
            
            val existing = (if (doc.isNotBlank()) docMap[doc] else null) ?: nameMap[razao.lowercase()]
            val contact = if (existing != null) {
                existing.copy(
                    tipo = tipo,
                    pessoa = pessoa,
                    ie = ie,
                    im = im,
                    razao = razao,
                    fantasia = fantasia,
                    cep = cep,
                    cidade = cidade,
                    end = end,
                    tel = tel,
                    cel = cel,
                    email = email
                )
            } else {
                FornecedorCliente(
                    tipo = tipo,
                    pessoa = pessoa,
                    doc = doc,
                    ie = ie,
                    im = im,
                    razao = razao,
                    fantasia = fantasia,
                    cep = cep,
                    cidade = cidade,
                    end = end,
                    tel = tel,
                    cel = cel,
                    email = email
                )
            }
            repository.saveContact(contact)
            count++
        }
        return count
    }

    suspend fun importBomsFromCsv(csvText: String): Int {
        var count = 0
        val lines = csvText.lines()
        if (lines.isEmpty()) return 0
        
        val prods = products.value
        val prodMap = prods.associateBy { it.codigo.trim() }
        
        val rawItemsGrouped = mutableMapOf<String, MutableList<Triple<String, Double, String>>>()
        
        lines.forEachIndexed { index, line ->
            if (line.isBlank()) return@forEachIndexed
            if (index == 0 && (line.contains("codigo_pai") || line.contains("pai"))) {
                return@forEachIndexed
            }
            
            val separator = if (line.contains(";")) ";" else ","
            val columns = line.split(separator).map { it.trim().removeSurrounding("\"") }
            if (columns.size < 2) return@forEachIndexed
            
            val codigoPai = columns.getOrNull(0) ?: ""
            val codigoComponente = columns.getOrNull(1) ?: ""
            val qtd = columns.getOrNull(2)?.toDoubleOrNull() ?: 1.0
            val un = columns.getOrNull(3) ?: "UN"
            
            if (codigoPai.isBlank() || codigoComponente.isBlank()) return@forEachIndexed
            
            rawItemsGrouped.getOrPut(codigoPai) { mutableListOf() }.add(Triple(codigoComponente, qtd, un))
        }
        
        rawItemsGrouped.forEach { (codigoPai, rawComponents) ->
            val parentProd = prodMap[codigoPai]
            if (parentProd != null) {
                val bomItems = mutableListOf<BomItem>()
                rawComponents.forEach { (codigoComp, qtd, un) ->
                    val compProd = prodMap[codigoComp]
                    if (compProd != null) {
                        bomItems.add(
                            BomItem(
                                paiId = parentProd.id,
                                prodId = compProd.id,
                                codigo = compProd.codigo,
                                descricao = compProd.descricao,
                                qtd = qtd,
                                un = un
                            )
                        )
                        count++
                    }
                }
                if (bomItems.isNotEmpty()) {
                    repository.saveBom(parentProd.id, bomItems)
                }
            }
        }
        return count
    }
}

enum class AlertType {
    STOCK_CRITICAL,
    ORDER_DEADLINE,
    REQUIREMENT_DELAYED
}

data class ErpAlert(
    val id: String,
    val type: AlertType,
    val title: String,
    val description: String,
    val screen: Screen,
    val itemId: Int
)
