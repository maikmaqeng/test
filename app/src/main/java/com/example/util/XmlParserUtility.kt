package com.example.util

import com.example.data.FornecedorCliente
import com.example.data.EntryInvoice
import com.example.data.EntryInvoiceItem
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.InputStream
import javax.xml.parsers.DocumentBuilderFactory

data class ParsedXmlNfe(
    val fornecedor: FornecedorCliente,
    val invoice: EntryInvoice,
    val items: List<EntryInvoiceItem>
)

object XmlParserUtility {
    fun parseNfe(inputStream: InputStream): ParsedXmlNfe {
        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val doc: Document = builder.parse(inputStream)
        doc.documentElement.normalize()

        fun getTagText(element: Element, tag: String): String {
            val list = element.getElementsByTagName(tag)
            if (list.length > 0) {
                return list.item(0).textContent.trim()
            }
            return ""
        }

        // Parse Emit (Fornecedor)
        val emitList = doc.getElementsByTagName("emit")
        val emitEl = if (emitList.length > 0) emitList.item(0) as Element else throw IllegalArgumentException("Elemento 'emit' não encontrado no XML.")
        val xNome = getTagText(emitEl, "xNome")
        val cnpj = getTagText(emitEl, "CNPJ").ifEmpty { getTagText(emitEl, "CPF") }
        val ie = getTagText(emitEl, "IE")
        val cep = getTagText(emitEl, "CEP")
        val logr = getTagText(emitEl, "xLgr")
        val nro = getTagText(emitEl, "nro")
        val bairro = getTagText(emitEl, "xBairro")
        val mun = getTagText(emitEl, "xMun")
        val uf = getTagText(emitEl, "UF")

        val fornecedor = FornecedorCliente(
            tipo = "Fornecedor",
            pessoa = if (cnpj.length <= 11) "F" else "J",
            doc = formatDoc(cnpj),
            ie = ie,
            im = "",
            razao = xNome,
            fantasia = getTagText(emitEl, "xFant").ifEmpty { xNome },
            cep = formatCep(cep),
            cidade = "$mun / $uf",
            end = "$logr, $nro" + (if (bairro.isNotEmpty()) " - $bairro" else ""),
            tel = "",
            cel = "",
            email = ""
        )

        // Parse IDE (Invoice Identity)
        val ideList = doc.getElementsByTagName("ide")
        val ideEl = if (ideList.length > 0) ideList.item(0) as Element else throw IllegalArgumentException("Elemento 'ide' não encontrado no XML.")
        val nNF = getTagText(ideEl, "nNF")
        val dserie = getTagText(ideEl, "serie")
        val dhEmi = getTagText(ideEl, "dhEmi").ifEmpty { getTagText(ideEl, "dEmi") }

        // Parse Total
        val totalList = doc.getElementsByTagName("ICMSTot")
        val totalEl = if (totalList.length > 0) totalList.item(0) as? Element else null
        val vNFString = totalEl?.let { getTagText(it, "vNF") } ?: "0.0"
        val vNF = vNFString.toDoubleOrNull() ?: 0.0

        val invoice = EntryInvoice(
            nNF = nNF,
            serie = dserie,
            dhEmi = if (dhEmi.length >= 10) dhEmi.substring(0, 10) else dhEmi,
            entrada = getCurrentFormattedDate(),
            chNFe = doc.getElementsByTagName("infNFe").item(0)?.let { (it as Element).getAttribute("Id").replace("NFe", "") } ?: "",
            fornId = 0,
            fornNome = xNome,
            fornCNPJ = formatDoc(cnpj),
            vNF = vNF
        )

        // Parse Items
        val detList = doc.getElementsByTagName("det")
        val items = mutableListOf<EntryInvoiceItem>()
        for (i in 0 until detList.length) {
            val detEl = detList.item(i) as Element
            val prodList = detEl.getElementsByTagName("prod")
            if (prodList.length > 0) {
                val prodEl = prodList.item(0) as Element
                val cProd = getTagText(prodEl, "cProd")
                val xProd = getTagText(prodEl, "xProd")
                val ncm = getTagText(prodEl, "NCM")
                val uCom = getTagText(prodEl, "uCom")
                val qCom = getTagText(prodEl, "qCom").toDoubleOrNull() ?: 0.0
                val vUnCom = getTagText(prodEl, "vUnCom").toDoubleOrNull() ?: 0.0
                val vProd = getTagText(prodEl, "vProd").toDoubleOrNull() ?: (qCom * vUnCom)

                items.add(
                    EntryInvoiceItem(
                        notaId = 0,
                        cProd = cProd,
                        xProd = xProd,
                        ncm = ncm,
                        uCom = uCom,
                        qCom = qCom,
                        vUnCom = vUnCom,
                        vProd = vProd
                    )
                )
            }
        }

        return ParsedXmlNfe(fornecedor, invoice, items)
    }

    fun formatDoc(doc: String): String {
        val clean = doc.replace(Regex("\\D"), "")
        return when (clean.length) {
            14 -> "${clean.substring(0, 2)}.${clean.substring(2, 5)}.${clean.substring(5, 8)}/${clean.substring(8, 12)}-${clean.substring(12, 14)}"
            11 -> "${clean.substring(0, 3)}.${clean.substring(3, 6)}.${clean.substring(6, 9)}-${clean.substring(9, 11)}"
            else -> clean
        }
    }

    fun formatCep(cep: String): String {
        val clean = cep.replace(Regex("\\D"), "")
        return if (clean.length == 8) {
            "${clean.substring(0, 5)}-${clean.substring(5, 8)}"
        } else {
            clean
        }
    }

    private fun getCurrentFormattedDate(): String {
        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
        return sdf.format(java.util.Date())
    }
}
