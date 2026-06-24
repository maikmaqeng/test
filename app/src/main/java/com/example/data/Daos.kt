package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM produtos ORDER BY codigo ASC")
    fun getAllProducts(): Flow<List<Product>>

    @Query("SELECT * FROM produtos WHERE id = :id")
    suspend fun getProductById(id: Int): Product?

    @Query("SELECT COUNT(*) FROM produtos")
    suspend fun countProducts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product): Long

    @Update
    suspend fun updateProduct(product: Product)

    @Delete
    suspend fun deleteProduct(product: Product)
}

@Dao
interface BomDao {
    @Query("SELECT * FROM bom_itens WHERE paiId = :paiId ORDER BY id ASC")
    fun getItemsForParent(paiId: Int): Flow<List<BomItem>>

    @Query("SELECT * FROM bom_itens WHERE paiId = :paiId ORDER BY id ASC")
    suspend fun getItemsForParentSync(paiId: Int): List<BomItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBomItem(item: BomItem)

    @Query("DELETE FROM bom_itens WHERE paiId = :paiId")
    suspend fun deleteItemsForParent(paiId: Int)

    @Query("SELECT DISTINCT paiId FROM bom_itens")
    fun getParentIdsWithBom(): Flow<List<Int>>

    @Query("SELECT * FROM bom_itens ORDER BY id ASC")
    suspend fun getAllBomItemsSync(): List<BomItem>
}

@Dao
interface SalesOrderDao {
    @Query("SELECT * FROM pedidos_venda ORDER BY id DESC")
    fun getAllSalesOrders(): Flow<List<SalesOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalesOrder(order: SalesOrder)

    @Update
    suspend fun updateSalesOrder(order: SalesOrder)

    @Delete
    suspend fun deleteSalesOrder(order: SalesOrder)
}

@Dao
interface FornecedorClienteDao {
    @Query("SELECT * FROM fornecedores_clientes ORDER BY razao ASC")
    fun getAllFornecedorClientes(): Flow<List<FornecedorCliente>>

    @Query("SELECT COUNT(*) FROM fornecedores_clientes")
    suspend fun countFornecedorClientes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFornecedorCliente(item: FornecedorCliente): Long

    @Update
    suspend fun updateFornecedorCliente(item: FornecedorCliente)

    @Delete
    suspend fun deleteFornecedorCliente(item: FornecedorCliente)
}

@Dao
interface PurchaseRequirementDao {
    @Query("SELECT * FROM necessidades_compra ORDER BY id DESC")
    fun getAllRequirements(): Flow<List<PurchaseRequirement>>

    @Query("SELECT * FROM necessidades_compra_itens WHERE ncId = :ncId")
    fun getItemsForRequirement(ncId: Int): Flow<List<PurchaseRequirementItem>>

    @Query("SELECT * FROM necessidades_compra_itens WHERE ncId = :ncId")
    suspend fun getItemsForRequirementSync(ncId: Int): List<PurchaseRequirementItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequirement(req: PurchaseRequirement): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequirementItem(item: PurchaseRequirementItem)

    @Query("DELETE FROM necessidades_compra_itens WHERE ncId = :ncId")
    suspend fun deleteItemsForRequirement(ncId: Int)

    @Query("DELETE FROM necessidades_compra WHERE id = :id")
    suspend fun deleteRequirement(id: Int)

    @Update
    suspend fun updateRequirement(req: PurchaseRequirement)
}

@Dao
interface PurchaseOrderDao {
    @Query("SELECT * FROM pedidos_compra ORDER BY id DESC")
    fun getAllPurchaseOrders(): Flow<List<PurchaseOrder>>

    @Query("SELECT * FROM pedidos_compra_itens WHERE pcId = :pcId")
    fun getItemsForPurchaseOrder(pcId: Int): Flow<List<PurchaseOrderItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseOrder(po: PurchaseOrder): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseOrderItem(item: PurchaseOrderItem)

    @Query("DELETE FROM pedidos_compra_itens WHERE pcId = :pcId")
    suspend fun deleteItemsForPurchaseOrder(pcId: Int)

    @Query("DELETE FROM pedidos_compra WHERE id = :id")
    suspend fun deletePurchaseOrder(id: Int)
}

@Dao
interface EntryInvoiceDao {
    @Query("SELECT * FROM notas_entrada ORDER BY id DESC")
    fun getAllEntryInvoices(): Flow<List<EntryInvoice>>

    @Query("SELECT * FROM notas_entrada_itens WHERE notaId = :notaId")
    fun getItemsForInvoice(notaId: Int): Flow<List<EntryInvoiceItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntryInvoice(invoice: EntryInvoice): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntryInvoiceItem(item: EntryInvoiceItem)

    @Query("DELETE FROM notas_entrada WHERE id = :id")
    suspend fun deleteInvoice(id: Int)
}

@Dao
interface OutboundInvoiceDao {
    @Query("SELECT * FROM notas_saida ORDER BY id DESC")
    fun getAllOutboundInvoices(): Flow<List<OutboundInvoice>>

    @Query("SELECT * FROM notas_saida_itens WHERE nfsId = :nfsId")
    fun getItemsForOutbound(nfsId: Int): Flow<List<OutboundInvoiceItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOutboundInvoice(nfs: OutboundInvoice): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOutboundInvoiceItem(item: OutboundInvoiceItem)

    @Query("DELETE FROM notas_saida_itens WHERE nfsId = :nfsId")
    suspend fun deleteItemsForOutbound(nfsId: Int)

    @Query("DELETE FROM notas_saida WHERE id = :id")
    suspend fun deleteOutboundInvoice(id: Int)

    @Update
    suspend fun updateOutboundInvoice(nfs: OutboundInvoice)
}

@Dao
interface StockDao {
    @Query("SELECT * FROM estoque ORDER BY id DESC")
    fun getAllStock(): Flow<List<StockItem>>

    @Query("SELECT * FROM estoque WHERE prodId = :prodId")
    suspend fun getStockByProduct(prodId: Int): StockItem?

    @Query("SELECT COUNT(*) FROM estoque")
    suspend fun countStock(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStock(stock: StockItem)

    @Update
    suspend fun updateStock(stock: StockItem)
}

@Dao
interface FinancialEntryDao {
    @Query("SELECT * FROM financeiro ORDER BY data DESC, id DESC")
    fun getAllFinancialEntries(): Flow<List<FinancialEntry>>

    @Query("SELECT COUNT(*) FROM financeiro")
    suspend fun countFinancialEntries(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinancialEntry(entry: FinancialEntry): Long

    @Delete
    suspend fun deleteFinancialEntry(entry: FinancialEntry)

    @Query("DELETE FROM financeiro WHERE id = :id")
    suspend fun deleteFinancialEntryById(id: Int)
}
