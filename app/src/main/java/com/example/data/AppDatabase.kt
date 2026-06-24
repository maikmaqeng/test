package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Product::class,
        BomItem::class,
        SalesOrder::class,
        FornecedorCliente::class,
        PurchaseRequirement::class,
        PurchaseRequirementItem::class,
        PurchaseOrder::class,
        PurchaseOrderItem::class,
        EntryInvoice::class,
        EntryInvoiceItem::class,
        OutboundInvoice::class,
        OutboundInvoiceItem::class,
        StockItem::class,
        FinancialEntry::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun bomDao(): BomDao
    abstract fun salesOrderDao(): SalesOrderDao
    abstract fun fornecedorClienteDao(): FornecedorClienteDao
    abstract fun purchaseRequirementDao(): PurchaseRequirementDao
    abstract fun purchaseOrderDao(): PurchaseOrderDao
    abstract fun entryInvoiceDao(): EntryInvoiceDao
    abstract fun outboundInvoiceDao(): OutboundInvoiceDao
    abstract fun stockDao(): StockDao
    abstract fun financialEntryDao(): FinancialEntryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "industrial_erp_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
