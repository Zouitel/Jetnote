package zouitel.neighborhood.document

import java.io.File

/**
 * Compatibility facade for callers in Jetnote.
 * PDF text extraction is provided by the RikkaHub document parser.
 */
object PdfParser {
    fun parserPdf(file: File): String = me.rerere.document.PdfParser.parserPdf(file)
}
