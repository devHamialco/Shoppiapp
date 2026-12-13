package com.example.shoppiapp.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import com.example.shoppiapp.ui.theme.DarkCocoa
import com.example.shoppiapp.ui.theme.HolidayYellow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private object AssetBitmapCache {
    private val maxMemoryKb = (Runtime.getRuntime().maxMemory() / 1024).toInt()
    private val cacheSizeKb = (maxMemoryKb / 8).coerceIn(4 * 1024, 24 * 1024)

    private val cache = object : LruCache<String, Bitmap>(cacheSizeKb) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    fun get(key: String): Bitmap? = cache.get(key)

    fun put(key: String, bitmap: Bitmap) {
        cache.put(key, bitmap)
    }
}

private fun decodeSampledAssetBitmap(
    context: Context,
    assetPath: String,
    reqWidth: Int,
    reqHeight: Int
): Bitmap? {
    val cacheKey = "$assetPath@${reqWidth}x$reqHeight"
    AssetBitmapCache.get(cacheKey)?.let { return it }

    return try {
        val boundsOptions = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        context.assets.open(assetPath).use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(boundsOptions, reqWidth, reqHeight)
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        val bitmap = context.assets.open(assetPath).use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        }
        if (bitmap != null) {
            AssetBitmapCache.put(cacheKey, bitmap)
        }
        bitmap
    } catch (_: Exception) {
        null
    }
}

private fun calculateInSampleSize(
    options: BitmapFactory.Options,
    reqWidth: Int,
    reqHeight: Int
): Int {
    val height = options.outHeight
    val width = options.outWidth
    var inSampleSize = 1
    if (height > reqHeight || width > reqWidth) {
        val halfHeight = height / 2
        val halfWidth = width / 2
        while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
            inSampleSize *= 2
        }
    }
    return inSampleSize
}

@Composable
fun AssetImage(
    assetPath: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    targetWidthPx: Int = 360,
    targetHeightPx: Int = 360
) {
    val context = LocalContext.current
    var bitmap by remember(assetPath, targetWidthPx, targetHeightPx) {
        mutableStateOf(AssetBitmapCache.get("$assetPath@${targetWidthPx}x$targetHeightPx"))
    }
    var loadFailed by remember(assetPath) { mutableStateOf(false) }

    LaunchedEffect(assetPath, targetWidthPx, targetHeightPx) {
        if (bitmap == null) {
            val decoded = withContext(Dispatchers.IO) {
                decodeSampledAssetBitmap(context, assetPath, targetWidthPx, targetHeightPx)
            }
            if (decoded != null) {
                bitmap = decoded
                loadFailed = false
            } else {
                loadFailed = true
            }
        }
    }

    val currentBitmap = bitmap
    if (currentBitmap != null) {
        Image(
            bitmap = currentBitmap.asImageBitmap(),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        Box(
            modifier = modifier.background(HolidayYellow),
            contentAlignment = Alignment.Center
        ) {
            if (loadFailed) {
                Text(
                    text = contentDescription,
                    style = MaterialTheme.typography.labelSmall,
                    color = DarkCocoa,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
