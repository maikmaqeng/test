package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class ErpRepository(private val db: AppDatabase) {

    val products: Flow<List<Product>> = db.productDao().getAllProducts()
    val salesOrders: Flow<List<SalesOrder>> = db.salesOrderDao().getAllSalesOrders()
    val contacts: Flow<List<FornecedorCliente>> = db.fornecedorClienteDao().getAllFornecedorClientes()
    val requirements: Flow<List<PurchaseRequirement>> = db.purchaseRequirementDao().getAllRequirements()
    val purchaseOrders: Flow<List<PurchaseOrder>> = db.purchaseOrderDao().getAllPurchaseOrders()
    val entryInvoices: Flow<List<EntryInvoice>> = db.entryInvoiceDao().getAllEntryInvoices()
    val outboundInvoices: Flow<List<OutboundInvoice>> = db.outboundInvoiceDao().getAllOutboundInvoices()
    val stock: Flow<List<StockItem>> = db.stockDao().getAllStock()
    val parentIdsWithBom: Flow<List<Int>> = db.bomDao().getParentIdsWithBom()
    val financialEntries: Flow<List<FinancialEntry>> = db.financialEntryDao().getAllFinancialEntries()

    fun getBomItems(paiId: Int): Flow<List<BomItem>> = db.bomDao().getItemsForParent(paiId)

    suspend fun getBomItemsSync(paiId: Int): List<BomItem> = db.bomDao().getItemsForParentSync(paiId)

    suspend fun getAllBomItemsSync(): List<BomItem> = db.bomDao().getAllBomItemsSync()

    fun getNcItems(ncId: Int): Flow<List<PurchaseRequirementItem>> = db.purchaseRequirementDao().getItemsForRequirement(ncId)

    suspend fun getNcItemsSync(ncId: Int): List<PurchaseRequirementItem> = db.purchaseRequirementDao().getItemsForRequirementSync(ncId)

    fun getPcItems(pcId: Int): Flow<List<PurchaseOrderItem>> = db.purchaseOrderDao().getItemsForPurchaseOrder(pcId)

    fun getNfEntryItems(notaId: Int): Flow<List<EntryInvoiceItem>> = db.entryInvoiceDao().getItemsForInvoice(notaId)

    fun getNfsItems(nfsId: Int): Flow<List<OutboundInvoiceItem>> = db.outboundInvoiceDao().getItemsForOutbound(nfsId)

    // PRODUCTS
    suspend fun saveProduct(product: Product) {
        if (product.id == 0) {
            val newId = db.productDao().insertProduct(product).toInt()
            // Ensure stock item exists
            val existingStock = db.stockDao().getStockByProduct(newId)
            if (existingStock == null) {
                db.stockDao().insertStock(StockItem(prodId = newId, qtd = 0.0, minimo = 0.0))
            }
        } else {
            db.productDao().updateProduct(product)
            // Ensure stock item exists
            val existingStock = db.stockDao().getStockByProduct(product.id)
            if (existingStock == null) {
                db.stockDao().insertStock(StockItem(prodId = product.id, qtd = 0.0, minimo = 0.0))
            }
        }
    }

    suspend fun deleteProduct(product: Product) {
        db.productDao().deleteProduct(product)
        db.bomDao().deleteItemsForParent(product.id)
        val stockItem = db.stockDao().getStockByProduct(product.id)
        if (stockItem != null) {
            // Delete stock item is implicitly cascade-managed, but let's handle it
            // Simple DB doesn't block
        }
    }

    // BOM
    suspend fun saveBom(paiId: Int, items: List<BomItem>) {
        db.bomDao().deleteItemsForParent(paiId)
        for (item in items) {
            db.bomDao().insertBomItem(item.copy(id = 0, paiId = paiId))
        }
    }

    // SALES ORDERS
    suspend fun saveSalesOrder(order: SalesOrder) {
        if (order.id == 0) {
            db.salesOrderDao().insertSalesOrder(order)
        } else {
            db.salesOrderDao().updateSalesOrder(order)
        }
    }

    suspend fun deleteSalesOrder(order: SalesOrder) {
        db.salesOrderDao().deleteSalesOrder(order)
    }

    // CONTACTS
    suspend fun saveContact(item: FornecedorCliente) {
        if (item.id == 0) {
            db.fornecedorClienteDao().insertFornecedorCliente(item)
        } else {
            db.fornecedorClienteDao().updateFornecedorCliente(item)
        }
    }

    suspend fun deleteContact(item: FornecedorCliente) {
        db.fornecedorClienteDao().deleteFornecedorCliente(item)
    }

    // PURCHASE REQUIREMENTS
    suspend fun saveRequirement(req: PurchaseRequirement, items: List<PurchaseRequirementItem>) {
        val reqId = if (req.id == 0) {
            db.purchaseRequirementDao().insertRequirement(req).toInt()
        } else {
            db.purchaseRequirementDao().updateRequirement(req)
            db.purchaseRequirementDao().deleteItemsForRequirement(req.id)
            req.id
        }

        for (item in items) {
            db.purchaseRequirementDao().insertRequirementItem(item.copy(id = 0, ncId = reqId))
        }
    }

    suspend fun deleteRequirement(id: Int) {
        db.purchaseRequirementDao().deleteRequirement(id)
        db.purchaseRequirementDao().deleteItemsForRequirement(id)
    }

    suspend fun updateRequirementStatus(req: PurchaseRequirement, status: String) {
        db.purchaseRequirementDao().updateRequirement(req.copy(status = status))
    }

    // PURCHASE ORDERS
    suspend fun savePurchaseOrder(po: PurchaseOrder, items: List<PurchaseOrderItem>) {
        val poId = if (po.id == 0) {
            db.purchaseOrderDao().insertPurchaseOrder(po).toInt()
        } else {
            db.purchaseOrderDao().insertPurchaseOrder(po)
            db.purchaseOrderDao().deleteItemsForPurchaseOrder(po.id)
            po.id
        }

        for (item in items) {
            db.purchaseOrderDao().insertPurchaseOrderItem(item.copy(id = 0, pcId = poId))
        }
    }

    suspend fun deletePurchaseOrder(id: Int) {
        db.purchaseOrderDao().deletePurchaseOrder(id)
        db.purchaseOrderDao().deleteItemsForPurchaseOrder(id)
    }

    // LEDGER AND ENTRY XML INVOICES
    suspend fun importXmlInvoice(
        invoice: EntryInvoice,
        rawItems: List<EntryInvoiceItem>,
        fornecedorRaw: FornecedorCliente
    ): String {
        // 1. Cadastra fornecedor se não existir
        val cnpjLimpo = fornecedorRaw.doc.replace(Regex("\\D"), "")
        val allC = db.fornecedorClienteDao().getAllFornecedorClientes().firstOrNull() ?: emptyList()
        var matchedForn = allC.find { it.doc.replace(Regex("\\D"), "") == cnpjLimpo }

        if (matchedForn == null) {
            val fId = db.fornecedorClienteDao().insertFornecedorCliente(fornecedorRaw).toInt()
            matchedForn = fornecedorRaw.copy(id = fId)
        }

        // 2. Insere a Nota de Entrada principal
        val notaId = db.entryInvoiceDao().insertEntryInvoice(invoice.copy(fornId = matchedForn.id)).toInt()

        // 3. Processa cada item do XML
        for (rawItem in rawItems) {
            db.entryInvoiceDao().insertEntryInvoiceItem(rawItem.copy(notaId = notaId))

            // Verifica se o produto com o código já existe
            val allProd = db.productDao().getAllProducts().firstOrNull() ?: emptyList()
            var matchedProd = allProd.find { it.codigo.lowercase().trim() == rawItem.cProd.lowercase().trim() }

            if (matchedProd == null) {
                // Cadastra como matéria prima
                val newProd = Product(
                    codigo = rawItem.cProd,
                    descricao = rawItem.xProd,
                    ncm = rawItem.ncm,
                    grupo = "Outros",
                    un = rawItem.uCom,
                    tipo = "Matéria-Prima",
                    opcao = "Comprado",
                    revisao = "Rev. 01",
                    comp = 0.0,
                    alt = 0.0,
                    larg = 0.0,
                    pesob = 0.0,
                    pesol = 0.0,
                    valor = rawItem.vUnCom,
                    obs = "Importado via XML Nota nº ${invoice.nNF}",
                    img = ""
                )
                val newProdId = db.productDao().insertProduct(newProd).toInt()
                matchedProd = newProd.copy(id = newProdId)
            }

            // Incrementa o estoque desse produto
            val existingStock = db.stockDao().getStockByProduct(matchedProd.id)
            if (existingStock != null) {
                db.stockDao().updateStock(existingStock.copy(qtd = existingStock.qtd + rawItem.qCom))
            } else {
                db.stockDao().insertStock(StockItem(prodId = matchedProd.id, qtd = rawItem.qCom, minimo = 0.0))
            }
        }

        return matchedForn.razao
    }

    suspend fun deleteEntryInvoice(id: Int) {
        db.entryInvoiceDao().deleteInvoice(id)
    }

    // OUTBOUND INVOICES
    suspend fun saveOutboundInvoice(nfs: OutboundInvoice, items: List<OutboundInvoiceItem>) {
        val nfsId = if (nfs.id == 0) {
            db.outboundInvoiceDao().insertOutboundInvoice(nfs).toInt()
        } else {
            db.outboundInvoiceDao().deleteItemsForOutbound(nfs.id)
            nfs.id
        }

        for (item in items) {
            db.outboundInvoiceDao().insertOutboundInvoiceItem(item.copy(id = 0, nfsId = nfsId))

            // Deduct stock if outbound is emitted ("Emitida")
            if (nfs.status == "Emitida") {
                val stockItem = db.stockDao().getStockByProduct(item.prodId)
                if (stockItem != null) {
                    db.stockDao().updateStock(stockItem.copy(qtd = maxOf(0.0, stockItem.qtd - item.qtd)))
                }
            }
        }
    }

    suspend fun deleteOutboundInvoice(id: Int) {
        db.outboundInvoiceDao().deleteOutboundInvoice(id)
        db.outboundInvoiceDao().deleteItemsForOutbound(id)
    }

    suspend fun cancelOutboundInvoice(nfs: OutboundInvoice) {
        db.outboundInvoiceDao().updateOutboundInvoice(nfs.copy(status = "Cancelada"))
    }

    // STOCK MANAGEMENT
    suspend fun saveStockMinimo(prodId: Int, minimo: Double, un: String) {
        // Enforce product unit
        val prod = db.productDao().getProductById(prodId)
        if (prod != null && prod.un != un) {
            db.productDao().updateProduct(prod.copy(un = un))
        }

        val existing = db.stockDao().getStockByProduct(prodId)
        if (existing != null) {
            db.stockDao().updateStock(existing.copy(minimo = minimo))
        } else {
            db.stockDao().insertStock(StockItem(prodId = prodId, qtd = 0.0, minimo = minimo))
        }
    }

    suspend fun saveStockAdjust(prodId: Int, qty: Double, minimo: Double) {
        val existing = db.stockDao().getStockByProduct(prodId)
        if (existing != null) {
            db.stockDao().updateStock(existing.copy(qtd = qty, minimo = minimo))
        } else {
            db.stockDao().insertStock(StockItem(prodId = prodId, qtd = qty, minimo = minimo))
        }
    }

    suspend fun deleteStock(stockItem: StockItem) {
        // Just empty/reset or let cascade handled
    }

    // FINANCIAL OPERATIONS
    suspend fun saveFinancialEntry(entry: FinancialEntry) {
        if (entry.id == 0) {
            db.financialEntryDao().insertFinancialEntry(entry)
        } else {
            // Room Insert REPLACE serves as update, but lets delete and insert or standard insert
            db.financialEntryDao().insertFinancialEntry(entry)
        }
    }

    suspend fun deleteFinancialEntry(id: Int) {
        db.financialEntryDao().deleteFinancialEntryById(id)
    }

    // SEEDING DATABASE
    suspend fun seedDatabaseIfEmpty() {
        if (db.productDao().countProducts() > 0) return

        // 1. Seed Products
        val productsToSeed = listOf(
            Product(1, "PA-0001", "Prensa Hidráulica 50T", "84629900", "Mecânico", "UN", "Produto Acabado", "Fabricado", "Rev. 03", 2000.0, 1800.0, 900.0, 1200.0, 1150.0, 38000.0, "", ""),
            Product(2, "PA-0002", "Esteira Transportadora 10m", "84283300", "Mecânico", "UN", "Produto Acabado", "Fabricado", "Rev. 02", 10000.0, 900.0, 600.0, 450.0, 420.0, 24500.0, "", ""),
            Product(3, "MP-0042", "Chapa de Aço 3mm", "72085200", "Estrutural", "KG", "Matéria-Prima", "Comprado", "Rev. 01", 0.0, 0.0, 0.0, 0.0, 0.0, 8.5, "", ""),
            Product(4, "MP-0019", "Parafuso M8 x 30", "73181500", "Fixadores", "UN", "Matéria-Prima", "Comprado", "Rev. 01", 0.0, 0.0, 0.0, 0.0, 0.0, 0.65, "", ""),
            Product(5, "MP-0067", "Tinta Epoxi Cinza 3,6L", "32081090", "Acabamento", "LATA", "Insumo", "Comprado", "Rev. 01", 0.0, 0.0, 0.0, 0.0, 0.0, 48.0, "", ""),
            Product(6, "MP-0011", "Óleo Hidráulico ISO 46", "27101980", "Lubrificação", "LT", "Insumo", "Comprado", "Rev. 01", 0.0, 0.0, 0.0, 0.0, 0.0, 22.0, "", "")
        )
        for (p in productsToSeed) {
            db.productDao().insertProduct(p)
        }

        // 2. Seed BOM Structures
        val bomToSeed = listOf(
            BomItem(id = 1, paiId = 1, prodId = 3, codigo = "MP-0042", descricao = "Chapa de Aço 3mm", qtd = 150.0, un = "KG"),
            BomItem(id = 2, paiId = 1, prodId = 4, codigo = "MP-0019", descricao = "Parafuso M8 x 30", qtd = 32.0, un = "UN"),
            BomItem(id = 3, paiId = 1, prodId = 5, codigo = "MP-0067", descricao = "Tinta Epoxi Cinza 3,6L", qtd = 3.0, un = "LATA"),
            BomItem(id = 4, paiId = 1, prodId = 6, codigo = "MP-0011", descricao = "Óleo Hidráulico ISO 46", qtd = 25.0, un = "LT"),
            BomItem(id = 8, paiId = 1, prodId = 2, codigo = "PA-0002", descricao = "Esteira Transportadora 10m", qtd = 1.0, un = "UN"),

            BomItem(id = 5, paiId = 2, prodId = 3, codigo = "MP-0042", descricao = "Chapa de Aço 3mm", qtd = 200.0, un = "KG"),
            BomItem(id = 6, paiId = 2, prodId = 4, codigo = "MP-0019", descricao = "Parafuso M8 x 30", qtd = 80.0, un = "UN"),
            BomItem(id = 7, paiId = 2, prodId = 5, codigo = "MP-0067", descricao = "Tinta Epoxi Cinza 3,6L", qtd = 5.0, un = "LATA")
        )
        for (item in bomToSeed) {
            db.bomDao().insertBomItem(item)
        }

        // 3. Seed Suppliers / Clients
        val contactsToSeed = listOf(
            FornecedorCliente(1, "Cliente", "J", "12.345.678/0001-90", "123456789", "", "Metalúrgica Silva Ltda", "Silva Metais", "07000-000", "Guarulhos / SP", "Av. Industrial, 1500 — Jardim Industrial", "(11) 3456-7890", "(11) 91234-5678", "compras@silva.com.br"),
            FornecedorCliente(2, "Cliente", "J", "98.765.432/0001-55", "987654321", "", "Indústria Ferreira SA", "Ferreira Ind", "09750-000", "São Bernardo / SP", "Rua das Máquinas, 400", "(11) 4321-8765", "", "compras@ferreira.com.br"),
            FornecedorCliente(3, "Fornecedor", "J", "98.765.432/0001-10", "456789123", "", "Aços Nacionais SA", "Aços Nac", "07200-000", "Guarulhos / SP", "Rua do Aço, 200", "(11) 4567-8901", "", "vendas@acos.com.br"),
            FornecedorCliente(4, "Fornecedor", "J", "11.223.344/0001-55", "", "", "Fixadores Brasil Ltda", "Fixadores BR", "01000-000", "São Paulo / SP", "Rua dos Fixadores, 88", "(11) 3344-5566", "", "contato@fixadores.com.br")
        )
        for (c in contactsToSeed) {
            db.fornecedorClienteDao().insertFornecedorCliente(c)
        }

        // 4. Seed Stock level
        val stockToSeed = listOf(
            StockItem(1, 3, 12.0, 50.0),
            StockItem(2, 4, 45.0, 200.0),
            StockItem(3, 5, 2.0, 5.0),
            StockItem(4, 6, 180.0, 50.0),
            StockItem(5, 1, 3.0, 0.0), // 3 units of final product
            StockItem(6, 2, 5.0, 0.0) // 5 units of final product
        )
        for (s in stockToSeed) {
            db.stockDao().insertStock(s)
        }

        // 5. Seed Sales Orders
        val salesToSeed = listOf(
            SalesOrder(1, "#2024-089", "SN-5522", "01.06.24", 1, "12.345.678/0001-90", "Metalúrgica Silva Ltda", "Carlos Mendes", 1, "PA-0001 — Prensa Hidráulica 50T", 1.0, 48000.0, 0.0, 48000.0, "30/60/90 dias", 30, "CIF", "Em Production", "Equipamento com garantia 12 meses."),
            SalesOrder(2, "#2024-088", "", "05.06.24", 2, "98.765.432/0001-55", "Indústria Ferreira SA", "Ana Paula", 2, "PA-0002 — Esteira Transportadora 10m", 1.0, 31200.0, 0.0, 31200.0, "30/60 dias", 25, "FOB", "Ag. Material", "")
        )
        for (so in salesToSeed) {
            db.salesOrderDao().insertSalesOrder(so)
        }

        // 6. Seed Purchase Requirements
        val requirement = PurchaseRequirement(1, "NC-2024-031", "#2024-089", "11.06.24", "Pendente")
        val reqId = db.purchaseRequirementDao().insertRequirement(requirement).toInt()
        val reqItems = listOf(
            PurchaseRequirementItem(1, reqId, 3, "MP-0042", "Chapa de Aço 3mm", 150.0, "KG"),
            PurchaseRequirementItem(2, reqId, 4, "MP-0019", "Parafuso M8 x 30", 320.0, "UN"),
            PurchaseRequirementItem(3, reqId, 6, "MP-0011", "Óleo Hidráulico ISO 46", 25.0, "LT")
        )
        for (ri in reqItems) {
            db.purchaseRequirementDao().insertRequirementItem(ri)
        }

        // 7. Seed Purchase Orders
        val po = PurchaseOrder(1, "PC-2024-058", 3, "Aços Nacionais SA", "18.06.24", "30 dias", "NC-2024-030", "Enviado")
        val poId = db.purchaseOrderDao().insertPurchaseOrder(po).toInt()
        db.purchaseOrderDao().insertPurchaseOrderItem(
            PurchaseOrderItem(1, poId, 3, "MP-0042", "Chapa de Aço 3mm", 150.0, "KG", 8.5)
        )

        // 8. Seed Entry Invoice
        val entry = EntryInvoice(1, "42578", "1", "10.06.24", "11.06.24", "35240698765432000110550010000425781000084940", 3, "Aços Nacionais SA", "98.765.432/0001-10", 4250.0)
        val entryId = db.entryInvoiceDao().insertEntryInvoice(entry).toInt()
        db.entryInvoiceDao().insertEntryInvoiceItem(
            EntryInvoiceItem(1, entryId, "CH3MM", "Chapa Aço SAE 1020 3mm", "72085200", "KG", 500.0, 8.5, 4250.0)
        )

        // 9. Seed Financial Entries
        val financeToSeed = listOf(
            FinancialEntry(1, "Faturamento Pedido #2024-089", "Receita", 48000.0, "30.06.26", "Pago"),
            FinancialEntry(2, "Duplicata Compra Chapa de Aço (Aços Nac)", "Despesa", 4250.0, "25.06.26", "Pago"),
            FinancialEntry(3, "Pagamento Energia Elétrica Copel", "Despesa", 1850.32, "20.06.26", "Pago"),
            FinancialEntry(4, "Faturamento Previsto Rec Ferreira SA", "Receita", 31200.0, "05.07.26", "Pendente"),
            FinancialEntry(5, "Aluguel Galpão Industrial", "Despesa", 6500.0, "10.07.26", "Pendente")
        )
        for (f in financeToSeed) {
            db.financialEntryDao().insertFinancialEntry(f)
        }
    }
}
