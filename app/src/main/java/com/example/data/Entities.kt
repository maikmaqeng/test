package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "produtos")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val codigo: String,
    val descricao: String,
    val ncm: String,
    val grupo: String,
    val un: String,
    val tipo: String, // "Produto Acabado", "Matéria-Prima", "Insumo", "Serviço"
    val opcao: String, // "Fabricado", "Comprado", "Terceirizado"
    val revisao: String,
    val comp: Double,
    val alt: Double,
    val larg: Double,
    val pesob: Double,
    val pesol: Double,
    val valor: Double,
    val obs: String,
    val img: String // Base64 image
)

@Entity(tableName = "bom_itens")
data class BomItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val paiId: Int, // Product ID of the mother product
    val prodId: Int, // Product ID of the component
    val codigo: String,
    val descricao: String,
    val qtd: Double,
    val un: String
)

@Entity(tableName = "pedidos_venda")
data class SalesOrder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val num: String,
    val serie: String,
    val dataCriacao: String,
    val clienteId: Int,
    val cnpj: String,
    val razao: String,
    val contato: String,
    val produtoId: Int,
    val produtoNome: String,
    val qtd: Double,
    val vunit: Double,
    val desc: Double, // Percentage
    val total: Double,
    val pagamento: String,
    val prazo: Int, // in working days
    val frete: String, // "CIF", "FOB", etc.
    val status: String, // "Em Aberto", "Em Produção", "Ag. Material", "Concluído"
    val obs: String
)

@Entity(tableName = "fornecedores_clientes")
data class FornecedorCliente(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tipo: String, // "Cliente", "Fornecedor", "Ambos"
    val pessoa: String, // "J" or "F"
    val doc: String, // CNPJ or CPF
    val ie: String,
    val im: String,
    val razao: String,
    val fantasia: String,
    val cep: String,
    val cidade: String,
    val end: String,
    val tel: String,
    val cel: String,
    val email: String
)

@Entity(tableName = "necessidades_compra")
data class PurchaseRequirement(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val num: String,
    val ref: String, // Sales Order Reference
    val dataCriacao: String,
    val status: String // "Pendente", "Em Compra", "Atendido"
)

@Entity(tableName = "necessidades_compra_itens")
data class PurchaseRequirementItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ncId: Int,
    val prodId: Int,
    val codigo: String,
    val descricao: String,
    val qtd: Double,
    val un: String
)

@Entity(tableName = "pedidos_compra")
data class PurchaseOrder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val num: String,
    val fornId: Int,
    val fornNome: String,
    val prazo: String,
    val cond: String,
    val ncOrig: String,
    val status: String // "Aguardando", "Enviado", "Recebido"
)

@Entity(tableName = "pedidos_compra_itens")
data class PurchaseOrderItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pcId: Int,
    val prodId: Int,
    val codigo: String,
    val descricao: String,
    val qtd: Double,
    val un: String,
    val vunit: Double
)

@Entity(tableName = "notas_entrada")
data class EntryInvoice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nNF: String,
    val serie: String,
    val dhEmi: String,
    val entrada: String,
    val chNFe: String,
    val fornId: Int,
    val fornNome: String,
    val fornCNPJ: String,
    val vNF: Double
)

@Entity(tableName = "notas_entrada_itens")
data class EntryInvoiceItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val notaId: Int,
    val cProd: String,
    val xProd: String,
    val ncm: String,
    val uCom: String,
    val qCom: Double,
    val vUnCom: Double,
    val vProd: Double
)

@Entity(tableName = "notas_saida")
data class OutboundInvoice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val num: String,
    val serie: String,
    val data: String,
    val cnpj: String,
    val razao: String,
    val ie: String,
    val end: String,
    val cidade: String,
    val clienteId: Int,
    val cfop: String,
    val nat: String,
    val frete: String,
    val transp: String,
    val pedRef: String,
    val pagamento: String,
    val obs: String,
    val descGeral: Double, // Percentage
    val status: String // "Rascunho", "Emitida", "Cancelada"
)

@Entity(tableName = "notas_saida_itens")
data class OutboundInvoiceItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nfsId: Int,
    val prodId: Int,
    val codigo: String,
    val descricao: String,
    val ncm: String,
    val un: String,
    val qtd: Double,
    val vunit: Double,
    val total: Double
)

@Entity(tableName = "estoque")
data class StockItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val prodId: Int, // Unique to Product ID
    val qtd: Double,
    val minimo: Double
)

@Entity(tableName = "financeiro")
data class FinancialEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val descricao: String,
    val tipo: String, // "Receita" or "Despesa"
    val valor: Double,
    val data: String, // "YYYY-MM-DD"
    val status: String // "Pago" or "Pendente"
)
