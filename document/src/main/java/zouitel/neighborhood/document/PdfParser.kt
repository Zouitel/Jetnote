package zouitel.neighborhood.document

import me.rerere.document.pdf.PdfDict
import me.rerere.document.pdf.PdfFile
import me.rerere.document.pdf.PdfString
import me.rerere.document.pdf.PdfTextExtractor
import java.io.File

data class PdfMetadata(
    val pageCount: Int,
    val title: String? = null,
    val author: String? = null,
    val subject: String? = null,
    val keywords: String? = null,
    val creator: String? = null,
    val producer: String? = null,
    val creationDate: String? = null,
    val modificationDate: String? = null,
    val format: String? = null,
    val isEncrypted: Boolean = false
)

object PdfParser {

    fun parserPdf(file: File): String {
        val pdf = PdfFile(file.readBytes())
        val extractor = PdfTextExtractor(pdf)
        val pages = pdf.pages()

        if (pages.isEmpty()) {
            throw IllegalStateException("No pages found in PDF")
        }

        val result = StringBuilder()

        pages.forEachIndexed { i, page ->
            result.append("---")
            result.append("Page ${i + 1}:\n")

            val text = try {
                extractor.extract(page)
            } catch (e: Exception) {
                "[Failed to extract text from this page: ${e.message}]"
            }

            result.append(text)
            result.appendLine()
        }

        return result.toString()
    }

    /** Reads document information directly from the PDF trailer and page tree. */
    fun metadata(file: File): PdfMetadata {
        val bytes = file.readBytes()
        val pdf = PdfFile(bytes)

        val info = pdf.resolve(pdf.trailer["Info"]) as? PdfDict

        fun value(key: String): String? =
            (pdf.resolve(info?.get(key)) as? PdfString)
                ?.text()
                ?.takeIf(String::isNotBlank)

        val header = bytes.take(8).toByteArray()
            .toString(Charsets.ISO_8859_1)

        val version = Regex("%PDF-[0-9.]+")
            .find(header)
            ?.value
            ?.removePrefix("%PDF-")

        return PdfMetadata(
            pageCount = pdf.pages().size,
            title = value("Title"),
            author = value("Author"),
            subject = value("Subject"),
            keywords = value("Keywords"),
            creator = value("Creator"),
            producer = value("Producer"),
            creationDate = value("CreationDate"),
            modificationDate = value("ModDate"),
            format = version?.let { "PDF $it" },
            isEncrypted = pdf.trailer["Encrypt"] != null
        )
    }
}
