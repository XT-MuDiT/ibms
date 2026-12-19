package com.example.ui.screens

import com.example.ui.theme.NeoOnAccent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import com.example.ui.neo.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.neo.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.ui.theme.LocalIbmsPalette
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.data.model.ShopDocCategory
import com.example.data.model.ShopDocument
import com.example.ui.components.CredCircleBadge
import com.example.ui.components.CredConfirmDialog
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.ListSkeletonView
import com.example.ui.components.SubScreenScaffold
import com.example.ui.localization.Strings
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.FintechEmerald
import com.example.ui.theme.FintechEmeraldBright
import com.example.ui.theme.FintechEmeraldInk
import com.example.ui.theme.FintechEmeraldTint
import com.example.ui.theme.FintechIndigo
import com.example.ui.theme.FintechIndigoInk
import com.example.ui.theme.FintechIndigoTint
import com.example.ui.theme.FintechNavy
import com.example.ui.theme.FintechNavyDeep
import com.example.ui.theme.FintechSlateBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LossCrimsonBg
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfacePure
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBg
import com.example.ui.util.formatDateOnly
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

private const val MAX_VAULT_BASE64_CHARS = 880_000
private const val MAX_VAULT_RAW_BYTES = 650_000L

private data class PendingUploadPayload(
    val fileName: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val base64Data: String
)

/**
 * Boss-Only Synced Cloud Shop Papers Vault.
 * Uses zero-permission Android Photo Picker (PickVisualMedia) + SAF PDF Picker (OpenDocument)
 * to comply strictly with Google Play Developer Program policies.
 */
@Composable
fun ShopDocumentsScreen(
    strings: Strings,
    isBoss: Boolean,
    documentsState: UiState<List<ShopDocument>>,
    onSaveDocument: (ShopDocument) -> Unit,
    onDeleteDocument: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    if (!isBoss) {
        SubScreenScaffold(
            title = "Shop Papers Vault",
            subtitle = "BOSS ONLY",
            onBack = onBack
        ) { innerModifier ->
            Box(
                modifier = innerModifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                CredElevatedCard(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CredCircleBadge(
                            icon = Icons.Default.Lock,
                            tint = LossCrimson,
                            containerColor = LossCrimsonBg,
                            size = 54.dp
                        )
                        Text(
                            text = "Boss-Only Restricted Vault",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkPrimary
                        )
                        Text(
                            text = "GST Certificates, Licenses, Rent Agreements & Shop Papers are private to the Shop Owner.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
        return
    }

    val docs = (documentsState as? UiState.Success)?.data ?: emptyList()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") }
    var pendingUpload by remember { mutableStateOf<PendingUploadPayload?>(null) }
    var statusError by remember { mutableStateOf<String?>(null) }
    var previewImageDoc by remember { mutableStateOf<ShopDocument?>(null) }
    var docToDelete by remember { mutableStateOf<ShopDocument?>(null) }

    val filteredDocs = remember(docs, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        docs.filter { d ->
            val catOk = selectedCategory == "ALL" || d.category == selectedCategory
            val qOk = q.isBlank() ||
                d.title.lowercase().contains(q) ||
                d.category.lowercase().contains(q) ||
                d.notes.lowercase().contains(q) ||
                d.fileName.lowercase().contains(q)
            catOk && qOk
        }
    }

    // Zero-Permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            statusError = null
            val encoded = withContext(Dispatchers.IO) {
                compressImageUriToBase64(context, uri)
            }
            encoded.onSuccess { payload ->
                pendingUpload = payload
            }.onFailure { err ->
                statusError = err.localizedMessage ?: "Could not process image."
            }
        }
    }

    // Zero-Permission SAF PDF Document Picker
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            statusError = null
            val encoded = withContext(Dispatchers.IO) {
                readPdfUriToBase64(context, uri)
            }
            encoded.onSuccess { payload ->
                pendingUpload = payload
            }.onFailure { err ->
                statusError = err.localizedMessage ?: "PDF could not be loaded."
            }
        }
    }

    // Full-Screen Pinch-to-Zoom Image Viewer
    previewImageDoc?.let { doc ->
        FullScreenZoomImageDialog(
            doc = doc,
            onShare = {
                openOrShareVaultDocument(context, doc, shareChooser = true)
                    .onFailure { statusError = it.localizedMessage }
            },
            onDismiss = { previewImageDoc = null }
        )
    }

    // Metadata Entry Dialog before Cloud Upload
    pendingUpload?.let { payload ->
        var title by remember(payload) { mutableStateOf(payload.fileName.substringBeforeLast('.').ifBlank { "Shop Document" }) }
        var category by remember(payload) { mutableStateOf(ShopDocCategory.GST) }
        var notes by remember(payload) { mutableStateOf("") }
        var expiryOption by remember(payload) { mutableStateOf("NONE") } // NONE | 6M | 1Y | 3Y

        AlertDialog(
            onDismissRequest = { pendingUpload = null },
            containerColor = SurfacePure,
            title = { Text("Save to Cloud Vault", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = FintechEmeraldTint,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${payload.fileName} • ${payload.fileSizeBytes / 1024} KB (${if (payload.mimeType == "application/pdf") "PDF" else "Photo"})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = FintechEmeraldInk,
                            modifier = Modifier.padding(8.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Document Title *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("vault_doc_title_input")
                    )
                    Text("CATEGORY", style = CredOverlineStyle, color = InkSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ShopDocCategory.ALL) { (code, label) ->
                            FilterChip(
                                selected = category == code,
                                onClick = { category = code },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FintechIndigo,
                                    selectedLabelColor = NeoOnAccent,
                                    containerColor = SurfaceMuted
                                )
                            )
                        }
                    }
                    Text("EXPIRY REMINDER", style = CredOverlineStyle, color = InkSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("NONE" to "None", "6M" to "6 Mo", "1Y" to "1 Yr", "3Y" to "3 Yr").forEach { (k, lbl) ->
                            FilterChip(
                                selected = expiryOption == k,
                                onClick = { expiryOption = k },
                                label = { Text(lbl, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FintechEmerald,
                                    selectedLabelColor = NeoOnAccent,
                                    containerColor = SurfaceMuted
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes / License No. (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val now = System.currentTimeMillis()
                        val dayMs = 24L * 60 * 60 * 1000L
                        val expMs = when (expiryOption) {
                            "6M" -> now + 180L * dayMs
                            "1Y" -> now + 365L * dayMs
                            "3Y" -> now + 1095L * dayMs
                            else -> 0L
                        }
                        onSaveDocument(
                            ShopDocument(
                                title = title.trim().ifBlank { "Shop Paper" },
                                category = category,
                                fileName = payload.fileName,
                                mimeType = payload.mimeType,
                                fileSizeBytes = payload.fileSizeBytes,
                                fileBase64 = payload.base64Data,
                                expiryDateMs = expMs,
                                notes = notes.trim()
                            )
                        )
                        pendingUpload = null
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = FintechIndigo, contentColor = Color.White),
                    modifier = Modifier.testTag("vault_save_doc_btn")
                ) {
                    Text("Upload to Vault", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingUpload = null }) { Text(strings.cancel) }
            }
        )
    }

    docToDelete?.let { target ->
        CredConfirmDialog(
            title = "Delete Shop Document?",
            message = "Permanently remove \"${target.title}\" from your cloud vault?",
            confirmLabel = "Delete",
            dismissLabel = strings.cancel,
            confirmColor = LossCrimson,
            icon = Icons.Default.DeleteOutline,
            onConfirm = {
                onDeleteDocument(target.id)
                docToDelete = null
            },
            onDismiss = { docToDelete = null }
        )
    }

    val palette = LocalIbmsPalette.current
    SubScreenScaffold(
        title = "Shop Papers Vault",
        subtitle = "BOSS-ONLY SYNCED CLOUD VAULT",
        onBack = onBack
    ) { innerModifier ->
        Column(
            modifier = innerModifier
                .fillMaxSize()
                .testTag("shop_documents_screen")
        ) {
            // PINNED SEARCH & CATEGORY FILTER HEADER
            Surface(
                color = palette.canvas.copy(alpha = 0.96f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = palette.accentPurple) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search", tint = palette.textSecondary)
                                }
                            }
                        },
                        placeholder = { Text("Search GST, license, rent, notes...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accentPurple,
                            unfocusedBorderColor = palette.border,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                            focusedContainerColor = palette.card,
                            unfocusedContainerColor = palette.card
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("vault_search_input")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedCategory == "ALL",
                                onClick = { selectedCategory = "ALL" },
                                label = { Text("All (${docs.size})", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.accentPurple,
                                    selectedLabelColor = NeoOnAccent,
                                    containerColor = palette.card,
                                    labelColor = palette.textPrimary
                                )
                            )
                        }
                        items(ShopDocCategory.ALL) { (code, label) ->
                            FilterChip(
                                selected = selectedCategory == code,
                                onClick = { selectedCategory = code },
                                label = { Text(label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.accentPurple,
                                    selectedLabelColor = NeoOnAccent,
                                    containerColor = palette.card,
                                    labelColor = palette.textPrimary
                                )
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = palette.border.copy(alpha = 0.6f))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Vault Hero Banner + Upload CTAs (collapses while searching)
                if (searchQuery.isBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            shadowElevation = 8.dp,
                            color = FintechNavy,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.linearGradient(listOf(palette.heroStart, palette.heroMid, palette.heroEnd)))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            color = Color.White.copy(alpha = 0.14f),
                                            shape = CircleShape,
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Default.FolderSpecial, contentDescription = null, tint = FintechEmeraldBright, modifier = Modifier.size(22.dp))
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("PRIVATE OWNER VAULT", style = CredOverlineStyle, color = FintechEmeraldBright)
                                            Text(
                                                text = "${docs.size} Synced Documents",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "GST, Shop Act, Rent Deed & Agreements — invisible to Staff.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.78f)
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = {
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = FintechIndigo),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f).height(46.dp).testTag("vault_add_photo_btn")
                                        ) {
                                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Add Photo", fontWeight = FontWeight.ExtraBold)
                                        }
                                        Button(
                                            onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                                            colors = ButtonDefaults.buttonColors(containerColor = FintechEmerald, contentColor = Color.White),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f).height(46.dp).testTag("vault_add_pdf_btn")
                                        ) {
                                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Add PDF", fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (!statusError.isNullOrBlank()) {
                    item {
                        Surface(
                            color = LossCrimsonBg,
                            border = BorderStroke(1.dp, LossCrimson.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = statusError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = LossCrimson,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // 3. Document List
                if (documentsState is UiState.Loading) {
                    item { ListSkeletonView(rows = 4) }
                } else if (filteredDocs.isEmpty()) {
                    item {
                        CredElevatedCard(elevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CredCircleBadge(
                                    icon = Icons.Default.Description,
                                    tint = palette.accentPurple,
                                    containerColor = palette.accentPurple.copy(alpha = 0.12f),
                                    size = 48.dp
                                )
                                Text(
                                    text = if (searchQuery.isBlank()) "No Documents Saved Yet" else "No Matching Documents",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "Upload photos or PDFs of your GST certificate, trade license, rent agreement, or supplier contracts for safe cloud backup.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(filteredDocs, key = { it.id }) { doc ->
                        ShopDocumentCard(
                            doc = doc,
                            onOpen = {
                                if (doc.mimeType.startsWith("image/")) {
                                    previewImageDoc = doc
                                } else {
                                    openOrShareVaultDocument(context, doc, shareChooser = false)
                                        .onFailure { statusError = it.localizedMessage }
                                }
                            },
                            onShare = {
                                openOrShareVaultDocument(context, doc, shareChooser = true)
                                    .onFailure { statusError = it.localizedMessage }
                            },
                            onDelete = { docToDelete = doc }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopDocumentCard(
    doc: ShopDocument,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val isPdf = doc.mimeType == "application/pdf"
    val thumbnail = remember(doc.id, doc.fileBase64) {
        if (!isPdf && doc.fileBase64.isNotBlank()) {
            runCatching {
                val bytes = Base64.decode(doc.fileBase64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
        } else null
    }
    val now = System.currentTimeMillis()
    val expiryStatus = when {
        doc.expiryDateMs <= 0L -> null
        doc.expiryDateMs < now -> Triple("EXPIRED", LossCrimsonBg, LossCrimson)
        doc.expiryDateMs - now <= 30L * 24 * 60 * 60 * 1000L -> Triple("EXPIRING SOON", WarningAmberBg, WarningAmber)
        else -> Triple("VALID • ${formatDateOnly(doc.expiryDateMs)}", FintechEmeraldTint, FintechEmeraldInk)
    }

    CredElevatedCard(
        onClick = onOpen,
        elevation = 3.dp,
        modifier = Modifier.fillMaxWidth().testTag("vault_doc_card_${doc.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (thumbnail != null) {
                Image(
                    bitmap = thumbnail,
                    contentDescription = doc.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Surface(
                    color = if (isPdf) LossCrimsonBg else FintechIndigoTint,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPdf) Icons.Default.PictureAsPdf else Icons.Default.Description,
                            contentDescription = null,
                            tint = if (isPdf) LossCrimson else FintechIndigo,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(color = FintechIndigoTint, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = ShopDocCategory.label(doc.category).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = FintechIndigoInk,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "${(doc.fileSizeBytes / 1024L).coerceAtLeast(1L)} KB",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
                Text(
                    text = doc.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (doc.notes.isNotBlank()) {
                    Text(
                        text = doc.notes,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                expiryStatus?.let { (label, bg, fg) ->
                    Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = fg,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onShare, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Share, contentDescription = "Share document", tint = FintechIndigo, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete document", tint = LossCrimson, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun FullScreenZoomImageDialog(
    doc: ShopDocument,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    val bitmap = remember(doc.id, doc.fileBase64) {
        runCatching {
            val bytes = Base64.decode(doc.fileBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = doc.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val nextScale = (scale * zoom).coerceIn(1f, 4f)
                                scale = nextScale
                                offset = if (nextScale > 1f) offset + pan else Offset.Zero
                            }
                        }
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offset.x,
                            translationY = offset.y
                        )
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(doc.title, color = Color.White, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Pinch to zoom • ${ShopDocCategory.label(doc.category)}", color = Color.White.copy(alpha = 0.72f), style = MaterialTheme.typography.labelSmall)
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }
}

private fun compressImageUriToBase64(context: Context, uri: Uri): Result<PendingUploadPayload> = runCatching {
    val inputBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        ?: throw IllegalStateException("Unable to read selected image.")
    val rawBitmap = BitmapFactory.decodeByteArray(inputBytes, 0, inputBytes.size)
        ?: throw IllegalStateException("Invalid image format.")

    val maxDim = 1200
    val scaleFactor = minOf(1f, maxDim.toFloat() / maxOf(rawBitmap.width, rawBitmap.height).toFloat())
    val scaled = if (scaleFactor < 1f) {
        Bitmap.createScaledBitmap(
            rawBitmap,
            (rawBitmap.width * scaleFactor).toInt().coerceAtLeast(1),
            (rawBitmap.height * scaleFactor).toInt().coerceAtLeast(1),
            true
        )
    } else rawBitmap

    var quality = 82
    var jpegBytes: ByteArray
    var b64: String
    do {
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        jpegBytes = baos.toByteArray()
        b64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
        quality -= 12
    } while ((b64.length > MAX_VAULT_BASE64_CHARS || jpegBytes.size > MAX_VAULT_RAW_BYTES) && quality >= 30)

    if (b64.length > MAX_VAULT_BASE64_CHARS) {
        throw IllegalStateException("Image is too large even after compression. Try a smaller photo.")
    }

    val name = resolveDisplayName(context, uri) ?: "shop_paper_${System.currentTimeMillis()}.jpg"
    PendingUploadPayload(
        fileName = name,
        mimeType = "image/jpeg",
        fileSizeBytes = jpegBytes.size.toLong(),
        base64Data = b64
    )
}

private fun readPdfUriToBase64(context: Context, uri: Uri): Result<PendingUploadPayload> = runCatching {
    val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        ?: throw IllegalStateException("Unable to read selected PDF.")
    if (rawBytes.size > MAX_VAULT_RAW_BYTES) {
        throw IllegalStateException("PDF exceeds 650 KB cloud sync limit (${rawBytes.size / 1024} KB). Please upload a compressed PDF or photo.")
    }
    val b64 = Base64.encodeToString(rawBytes, Base64.NO_WRAP)
    val name = resolveDisplayName(context, uri) ?: "shop_document_${System.currentTimeMillis()}.pdf"
    PendingUploadPayload(
        fileName = name,
        mimeType = "application/pdf",
        fileSizeBytes = rawBytes.size.toLong(),
        base64Data = b64
    )
}

private fun resolveDisplayName(context: Context, uri: Uri): String? = runCatching {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    }
}.getOrNull()

private fun openOrShareVaultDocument(
    context: Context,
    doc: ShopDocument,
    shareChooser: Boolean
): Result<Unit> = runCatching {
    val bytes = Base64.decode(doc.fileBase64, Base64.DEFAULT)
    val dir = File(context.cacheDir, "vault").apply { mkdirs() }
    val ext = if (doc.mimeType == "application/pdf") "pdf" else "jpg"
    val safeName = doc.title.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(32).ifBlank { "document" }
    val outFile = File(dir, "${safeName}_${doc.id.take(6)}.$ext")
    outFile.writeBytes(bytes)

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    val intent = if (shareChooser) {
        Intent(Intent.ACTION_SEND).apply {
            type = doc.mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, doc.title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    } else {
        Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, doc.mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
    val launchIntent = Intent.createChooser(intent, if (shareChooser) "Share ${doc.title}" else "Open ${doc.title}").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(launchIntent)
}
