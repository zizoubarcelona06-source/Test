package com.example.core.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.sector.SectorCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object EquipmentPhotoHelper {

    private const val PHOTOS_DIR = "equipment_photos"
    private const val DOCS_DIR = "chat_docs"

    suspend fun savePhotoFromUri(
        context: Context,
        uri: Uri,
        dirName: String = PHOTOS_DIR,
        prefix: String = "eq_"
    ): String? = withContext(Dispatchers.IO) {
        try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            var sampleSize = 1
            val maxDim = 900
            while (boundsOpts.outWidth / sampleSize > maxDim || boundsOpts.outHeight / sampleSize > maxDim) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
            if (decoded != null) {
                writeBitmapToInternalFile(context, decoded, dirName, prefix)
            } else {
                val dir = File(context.filesDir, dirName).apply { mkdirs() }
                val outFile = File(dir, "${prefix}${UUID.randomUUID()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(outFile).use { output ->
                        input.copyTo(output)
                    }
                }
                Uri.fromFile(outFile).toString()
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveDocumentFromUri(
        context: Context,
        uri: Uri,
        displayName: String
    ): String? = withContext(Dispatchers.IO) {
        try {
            val safeName = displayName
                .replace(Regex("[^A-Za-z0-9._-]"), "_")
                .ifBlank { "document.bin" }
            val dir = File(context.filesDir, DOCS_DIR).apply { mkdirs() }
            val outFile = File(dir, "${UUID.randomUUID().toString().take(8)}_$safeName")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            Uri.fromFile(outFile).toString()
        } catch (_: Exception) {
            null
        }
    }

    fun resolveViewableUri(context: Context, uriString: String): Uri? {
        if (uriString.isBlank()) return null
        return try {
            val parsed = Uri.parse(uriString)
            if (parsed.scheme == "file" && parsed.path != null) {
                val file = File(parsed.path!!)
                if (!file.exists()) return null
                androidx.core.content.FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
            } else {
                parsed
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun savePhotoFromBitmap(context: Context, bitmap: Bitmap): String? = withContext(Dispatchers.IO) {
        try {
            writeBitmapToInternalFile(context, bitmap, PHOTOS_DIR, "eq_")
        } catch (_: Exception) {
            null
        }
    }

    private fun writeBitmapToInternalFile(
        context: Context,
        bitmap: Bitmap,
        dirName: String,
        prefix: String
    ): String {
        val dir = File(context.filesDir, dirName).apply { mkdirs() }
        val outFile = File(dir, "${prefix}${UUID.randomUUID()}.jpg")
        FileOutputStream(outFile).use { output ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 86, output)
        }
        return Uri.fromFile(outFile).toString()
    }

    suspend fun loadEquipmentBitmap(context: Context, uriString: String): ImageBitmap? = withContext(Dispatchers.IO) {
        if (uriString.isBlank()) return@withContext null
        try {
            val uri = Uri.parse(uriString)
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            if (uri.scheme == "file" && uri.path != null) {
                BitmapFactory.decodeFile(uri.path, boundsOpts)
            } else {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                }
            }
            val req = 480
            var sampleSize = 1
            while (boundsOpts.outHeight / sampleSize > req || boundsOpts.outWidth / sampleSize > req) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bmp = if (uri.scheme == "file" && uri.path != null) {
                BitmapFactory.decodeFile(uri.path, decodeOpts)
            } else {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                }
            }
            bmp?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
}

@Composable
fun EquipmentImageArtwork(
    imageUri: String,
    category: String,
    name: String,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customBitmap by produceState<ImageBitmap?>(initialValue = null, imageUri) {
        value = if (imageUri.isNotBlank()) {
            EquipmentPhotoHelper.loadEquipmentBitmap(context, imageUri)
        } else {
            null
        }
    }

    val shape = RoundedCornerShape(14.dp)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = modifier.size(size)
    ) {
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap!!,
                contentDescription = name.ifBlank { category },
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
            )
        } else {
            val drawableRes = SectorCatalog.resolveEquipmentDrawableRes(category = category, name = name)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = name.ifBlank { category },
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
