package com.alkisstam.taskbar.ui.clipboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.automirrored.filled.TextSnippet
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.alkisstam.taskbar.R
import com.alkisstam.taskbar.data.ClipItem
import com.alkisstam.taskbar.data.ClipType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import com.alkisstam.taskbar.ui.common.GlassCard
import com.alkisstam.taskbar.ui.theme.glass
import com.alkisstam.taskbar.ui.theme.glassGloss
import com.alkisstam.taskbar.ui.theme.Spacing
import androidx.compose.material3.ripple

@Composable
fun ClipItemCard(
    item: ClipItem,
    onToggleFavorite: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
    onOpenExternal: () -> Unit = {},
    onEdit: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val copyScope = rememberCoroutineScope()

    GlassCard(modifier) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer.glass()),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (item.type) {
                            ClipType.TEXT -> Icons.AutoMirrored.Filled.TextSnippet
                            ClipType.IMAGE -> Icons.Default.Image
                            ClipType.PDF -> Icons.Default.PictureAsPdf
                            ClipType.URL -> Icons.Default.Link
                            ClipType.TEXT_FILE -> Icons.Default.Description
                            ClipType.DOCUMENT -> Icons.Default.Description
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    modifier = Modifier.glassGloss(MaterialTheme.shapes.extraSmall),
                    shape = MaterialTheme.shapes.extraSmall,
                    color = MaterialTheme.colorScheme.surface.glass(),
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    Text(
                        text = item.sourceApp,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = formatTimestamp(item.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (item.isPinned) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            when (item.type) {
                ClipType.TEXT -> {
                    val lineHeightDp = with(LocalDensity.current) { MaterialTheme.typography.bodyMedium.lineHeight.toDp() }
                    Text(
                        text = item.content,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .heightIn(max = lineHeightDp * 6)
                            .verticalScroll(rememberScrollState())
                    )
                    val words = remember(item.content) {
                        item.content.trim().split(Regex("\\s+")).count { it.isNotEmpty() }
                    }
                    Text(
                        text = stringResource(R.string.clip_item_char_word_count, item.content.length, words),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ClipType.URL -> {
                    Box(modifier = Modifier.clickable {
                        onOpenExternal()
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(item.content)).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, R.string.clip_item_no_app_for_link, Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Text(
                            text = item.content,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                ClipType.TEXT_FILE -> {
                    val filename = item.fileName ?: remember(item.content) { File(item.content).name }
                    val preview by produceState<String?>(initialValue = null, item.content) {
                        value = withContext(Dispatchers.IO) {
                            runCatching { readTextPrefix(item.content, 300) }.getOrNull()
                        }
                    }
                    Box(modifier = Modifier.clickable { onOpenExternal(); openFile(context, item.content, "text/plain") }) {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            Text(
                                text = filename,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val previewText = preview
                            if (previewText != null) {
                                Text(
                                    text = previewText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                ClipType.IMAGE -> {
                    var bitmap by remember(item.content) { mutableStateOf<android.graphics.Bitmap?>(null) }
                    var loadFailed by remember(item.content) { mutableStateOf(false) }
                    LaunchedEffect(item.content) {
                        val decoded = withContext(Dispatchers.IO) {
                            runCatching { decodeSampledBitmapFromFile(item.content, 512, 512) }.getOrNull()
                        }
                        if (decoded != null) bitmap = decoded else loadFailed = true
                    }
                    val loadedBitmap = bitmap
                    if (loadedBitmap != null) {
                        Image(
                            bitmap = loadedBitmap.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(MaterialTheme.shapes.small)
                                .clickable(interactionSource = null, indication = ripple(focusRingShape = MaterialTheme.shapes.small)) { onOpenExternal(); openFile(context, item.content, "image/*") },
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .clip(MaterialTheme.shapes.small)
                                .glassGloss(MaterialTheme.shapes.small)
                                .background(MaterialTheme.colorScheme.surface.glass()),
                            contentAlignment = Alignment.Center
                        ) {
                            if (loadFailed) {
                                Icon(
                                    Icons.Default.BrokenImage,
                                    contentDescription = null,
                                    modifier = Modifier.size(36.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                ClipType.PDF -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(MaterialTheme.shapes.small)
                            .glassGloss(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.surface.glass())
                            .clickable(interactionSource = null, indication = ripple(focusRingShape = MaterialTheme.shapes.small)) { onOpenExternal(); openFile(context, item.content, "application/pdf") },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                item.fileName ?: stringResource(R.string.clip_item_pdf_fallback_name),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                ClipType.DOCUMENT -> {
                    val mimeType = remember(item.content) { documentMimeType(item.content) }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(MaterialTheme.shapes.small)
                            .glassGloss(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.surface.glass())
                            .clickable(interactionSource = null, indication = ripple(focusRingShape = MaterialTheme.shapes.small)) { onOpenExternal(); openFile(context, item.content, mimeType) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.Description,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                item.fileName ?: stringResource(R.string.clip_item_document_fallback_name),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                if (onEdit != null) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.clip_item_edit_action), modifier = Modifier.size(20.dp))
                    }
                }
                IconButton(onClick = {
                    copyScope.launch {
                        val textToCopy = when (item.type) {
                            ClipType.TEXT_FILE -> withContext(Dispatchers.IO) {
                                runCatching { readTextPrefix(item.content, 50_000) }.getOrElse { item.content }
                            }
                            else -> item.content
                        }
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("clip", textToCopy))
                    }
                }) {
                    Icon(
                        Icons.Default.ContentCopy,
                        contentDescription = stringResource(R.string.clip_item_copy_action),
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = { onOpenExternal(); shareClip(context, item) }) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = stringResource(R.string.clip_item_share_action),
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = stringResource(R.string.clip_item_favorite_action),
                        modifier = Modifier.size(20.dp),
                        tint = if (item.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onTogglePin) {
                    Icon(
                        Icons.Default.PushPin,
                        contentDescription = stringResource(R.string.clip_item_pin_action),
                        modifier = Modifier.size(20.dp),
                        tint = if (item.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = stringResource(R.string.clip_item_delete_action),
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

// Shared text files can be up to 50 MB; readText() would load all of it to show a prefix.
internal fun readTextPrefix(path: String, maxChars: Int): String =
    File(path).bufferedReader(Charsets.UTF_8).use { reader ->
        val buf = CharArray(maxChars)
        var total = 0
        while (total < maxChars) {
            val n = reader.read(buf, total, maxChars - total)
            if (n < 0) break
            total += n
        }
        String(buf, 0, total)
    }

private fun openFile(context: Context, path: String, mimeType: String) {
    try {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(path))
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, context.getString(R.string.clip_item_no_app_for_file), Toast.LENGTH_SHORT).show()
    }
}

private fun shareClip(context: Context, item: ClipItem) {
    try {
        val intent = when (item.type) {
            ClipType.TEXT, ClipType.URL -> Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, item.content)
            }
            ClipType.IMAGE, ClipType.PDF, ClipType.TEXT_FILE, ClipType.DOCUMENT -> {
                val file = File(item.content)
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                Intent(Intent.ACTION_SEND).apply {
                    type = when (item.type) {
                        ClipType.IMAGE -> "image/*"
                        ClipType.PDF -> "application/pdf"
                        ClipType.DOCUMENT -> documentMimeType(item.content)
                        else -> "text/plain"
                    }
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }
        }
        context.startActivity(Intent.createChooser(intent, null).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
    } catch (e: Exception) {
        Toast.makeText(context, context.getString(R.string.clip_item_unable_to_share), Toast.LENGTH_SHORT).show()
    }
}

private fun decodeSampledBitmapFromFile(path: String, reqWidth: Int, reqHeight: Int): android.graphics.Bitmap? {
    val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, boundsOptions)
    boundsOptions.inSampleSize = calculateInSampleSize(boundsOptions, reqWidth, reqHeight)
    boundsOptions.inJustDecodeBounds = false
    return BitmapFactory.decodeFile(path, boundsOptions)
}

private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
    val height = options.outHeight
    val width = options.outWidth
    var inSampleSize = 1
    if (height > reqHeight || width > reqWidth) {
        val halfHeight = height / 2
        val halfWidth = width / 2
        while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
            inSampleSize *= 2
        }
    }
    return inSampleSize
}

private fun documentMimeType(path: String): String = when (File(path).extension.lowercase()) {
    "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    "doc" -> "application/msword"
    "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    "xls" -> "application/vnd.ms-excel"
    "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
    "ppt" -> "application/vnd.ms-powerpoint"
    else -> "application/octet-stream"
}
