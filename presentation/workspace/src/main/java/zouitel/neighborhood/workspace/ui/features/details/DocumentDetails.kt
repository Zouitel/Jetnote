
package zouitel.neighborhood.workspace.ui.features.details

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ContextualFlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import zouitel.neighborhood.document.PdfParser
import zouitel.neighborhood.logic.R
import zouitel.neighborhood.ui.CommonColors
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun DocumentDetails(path: String?, onClose: () -> Unit) {
    if (path == null) return

    var docProperties by remember {
        mutableStateOf<DocumentProperties?>(null)
    }
    var isLoading by remember {
        mutableStateOf(false)
    }

    val fileDoesNotExistResource =
        stringResource(R.string.file_does_not_exist)

    val couldNotReadPdfMetadataResource =
        stringResource(R.string.could_not_read_pdf_metadata)

    val securityErrorProcessingFileResource =
        stringResource(R.string.security_error_processing_file)

    val anUnexpectedErrorOccurredResource =
        stringResource(R.string.an_unexpected_error_occurred)

    LaunchedEffect(path) {
        isLoading = true
        docProperties = null

        val loaded = withContext(Dispatchers.IO) {
            var props = DocumentProperties()

            try {
                val file = File(path)

                if (!file.exists()) {
                    return@withContext DocumentProperties(
                        error = "$fileDoesNotExistResource: $path"
                    )
                }

                val extension =
                    file.extension.lowercase(Locale.getDefault())

                props = props.copy(
                    fileName = file.nameWithoutExtension,
                    extension = extension,
                    sizeBytes = file.length(),
                    lastModified = file.lastModified(),
                    mimeType = mimeFromExtension(extension)
                )

                if (extension == "pdf") {
                    runCatching {
                        val metadata = PdfParser.metadata(file)

                        props = props.copy(
                            pageCount = metadata.pageCount.takeIf { it > 0 },
                            metaTitle = metadata.title,
                            metaAuthor = metadata.author,
                            metaSubject = metadata.subject,
                            metaKeywords = metadata.keywords,
                            metaCreator = metadata.creator,
                            metaProducer = metadata.producer,
                            metaCreationDate = metadata.creationDate,
                            metaModDate = metadata.modificationDate,
                            metaFormat = metadata.format,
                            metaEncryption =
                                if (metadata.isEncrypted) "Encrypted"
                                else null
                        )
                    }.onFailure { error ->
                        props = props.copy(
                            error = "$couldNotReadPdfMetadataResource: ${error.message}"
                        )
                    }
                }

            } catch (error: SecurityException) {
                props = props.copy(
                    error = "$securityErrorProcessingFileResource: ${error.message}"
                )
            } catch (error: Exception) {
                props = props.copy(
                    error = "$anUnexpectedErrorOccurredResource: ${error.message}"
                )
            }

            props
        }

        docProperties = loaded
        isLoading = false
    }

    ModalBottomSheet(onClose) {
        Column(Modifier.padding(horizontal = 8.dp)) {

            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        )
                    )
                    Text(stringResource(R.string.loading_media_info))
                }

                docProperties?.error != null &&
                        !docProperties!!.isValidInfo -> {

                    Text(
                        stringResource(R.string.error),
                        fontWeight = FontWeight.Bold,
                        color = Color.Red
                    )

                    Text(
                        docProperties!!.error!!,
                        color = Color.Red
                    )
                }

                docProperties != null -> {
                    val props = docProperties!!

                    if (!props.error.isNullOrBlank()) {
                        Text(
                            "${stringResource(R.string.something_wrong_with_file)}Note:",
                            fontWeight = FontWeight.Bold,
                            color = Color.Red
                        )

                        Text(props.error, color = Color.Red)
                        Spacer(Modifier.height(8.dp))
                    }

                    props.lastModified?.let { epoch ->
                        val format = SimpleDateFormat(
                            "EEEE, dd MMMM yyyy, HH:mm",
                            LocalLocale.current.platformLocale
                        )

                        Text(
                            format.format(epoch),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val subHeader = buildString {
                        props.fileName?.let { append(it) }

                        props.metaAuthor
                            ?.takeIf(String::isNotBlank)
                            ?.let {
                                if (isNotEmpty()) append("  ·  ")
                                append(it)
                            }
                    }

                    if (subHeader.isNotBlank()) {
                        Text(
                            subHeader,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    val entries = props.properties().entries.toList()

                    if (entries.isNotEmpty()) {
                        ContextualFlowRow(
                            itemCount = entries.size
                        ) { index ->
                            var showKey by remember {
                                mutableStateOf(false)
                            }

                            val entry = entries[index]

                            AssistChip(
                                modifier = Modifier.padding(
                                    horizontal = 3.dp
                                ),
                                onClick = {
                                    showKey = !showKey
                                },
                                label = {
                                    Text(
                                        text = if (showKey) {
                                            entry.key
                                        } else {
                                            entry.value.orEmpty()
                                        },
                                        modifier = Modifier.animateContentSize()
                                    )
                                },
                                shape = MaterialTheme.shapes.large,
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor =
                                        if (showKey) CommonColors.prime
                                        else MaterialTheme.colorScheme.surface,
                                    labelColor = Color.LightGray
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    CommonColors.prime
                                )
                            )
                        }
                    } else {
                        Text(
                            stringResource(
                                R.string.no_metadata_available_for_this_document
                            )
                        )
                    }
                }

                else -> {
                    Text(
                        stringResource(R.string.no_file_path_provided)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

private fun mimeFromExtension(ext: String): String? =
    when (ext) {
        "pdf" -> "application/pdf"
        "doc" -> "application/msword"
        "docx" ->
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        "xls" -> "application/vnd.ms-excel"
        "xlsx" ->
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        "ppt" -> "application/vnd.ms-powerpoint"
        "pptx" ->
            "application/vnd.openxmlformats-officedocument.presentationml.presentation"
        "txt" -> "text/plain"
        else -> null
    }
