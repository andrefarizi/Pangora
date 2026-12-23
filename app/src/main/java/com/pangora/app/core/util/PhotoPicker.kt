package com.pangora.app.core.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.pangora.app.BuildConfig
import com.pangora.app.core.network.RetrofitProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

/** Membuka galeri dan mengembalikan foto yang sudah diperkecil, atau null kalau foto tidak bisa dibaca. */
@Composable
fun rememberPhotoPicker(onPicked: (ByteArray?) -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch { onPicked(withContext(Dispatchers.IO) { readScaledJpeg(context, uri) }) }
        }
    }
    return { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
}

private fun readScaledJpeg(context: Context, uri: Uri, maxDim: Int = 1280): ByteArray? = runCatching {
    val source = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val largest = maxOf(info.size.width, info.size.height)
            if (largest > maxDim) decoder.setTargetSampleSize((largest + maxDim - 1) / maxDim)
        }
    } else {
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
    } ?: return null
    ByteArrayOutputStream().use { out ->
        source.compress(Bitmap.CompressFormat.JPEG, 82, out)
        out.toByteArray()
    }
}.getOrNull()

/** Mengubah path "/uploads/…" dari server menjadi alamat lengkap. */
fun resolvePhotoUrl(path: String?): String? {
    if (path.isNullOrBlank()) return null
    if (path.startsWith("http")) return path
    val root = BuildConfig.API_BASE_URL.substringBefore("/api/")
    val host = RetrofitProvider.activeHostOverride
    return (if (host != null) root.replace("10.0.2.2", host) else root) + path
}
