package com.example.shoppiapp.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.shoppiapp.BuildConfig
import com.example.shoppiapp.domain.model.Address
import com.example.shoppiapp.ui.theme.ChristmasGreen
import com.example.shoppiapp.ui.theme.DarkCocoa
import com.example.shoppiapp.ui.theme.DeepRed
import com.example.shoppiapp.ui.theme.HolidayYellow
import com.example.shoppiapp.ui.theme.SnowWhite
import com.example.shoppiapp.ui.theme.WarmGold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.tan

private data class GeocodedLocation(
    val latitude: Double,
    val longitude: Double
)

private sealed interface MapRenderState {
    data object Loading : MapRenderState
    data class Ready(val bitmap: Bitmap, val location: GeocodedLocation) : MapRenderState
    data class Error(val message: String) : MapRenderState
}

@Composable
fun AddressMapCard(
    address: Address,
    modifier: Modifier = Modifier
) {
    var reloadNonce by remember { mutableIntStateOf(0) }
    var zoomLevel by remember { mutableIntStateOf(16) }
    var cachedLocation by remember(address, reloadNonce) { mutableStateOf<GeocodedLocation?>(null) }
    var renderState by remember { mutableStateOf<MapRenderState>(MapRenderState.Loading) }

    LaunchedEffect(address, reloadNonce, zoomLevel) {
        renderState = MapRenderState.Loading
        val result = withContext(Dispatchers.IO) {
            val location = cachedLocation ?: when (val geo = geocodeAddressWithFallback(address)) {
                is GeoResult.Found -> {
                    cachedLocation = geo.location
                    geo.location
                }
                is GeoResult.Error -> return@withContext MapRenderState.Error(geo.message)
            }

            val stitchedBitmap = fetchCenteredMapBitmap(
                lat = location.latitude,
                lon = location.longitude,
                zoom = zoomLevel
            )
            if (stitchedBitmap != null) {
                MapRenderState.Ready(stitchedBitmap, location)
            } else {
                MapRenderState.Error("No se pudieron descargar los mosaicos del mapa. Verifica tu conexión y toca Actualizar.")
            }
        }
        renderState = result
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SnowWhite),
        border = BorderStroke(1.5.dp, WarmGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = AppIcons.LocationOn,
                        contentDescription = null,
                        tint = DeepRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ubicación en mapa",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkCocoa
                    )
                }

                OutlinedButton(
                    onClick = { reloadNonce += 1 },
                    border = BorderStroke(1.dp, ChristmasGreen),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SnowWhite,
                        contentColor = ChristmasGreen
                    )
                ) {
                    Text("Actualizar", style = MaterialTheme.typography.labelMedium)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(HolidayYellow),
                contentAlignment = Alignment.Center
            ) {
                when (val state = renderState) {
                    MapRenderState.Loading -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(color = ChristmasGreen)
                            Text(
                                text = "Buscando dirección en OpenStreetMap...",
                                style = MaterialTheme.typography.bodySmall,
                                color = DarkCocoa
                            )
                        }
                    }

                    is MapRenderState.Error -> {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = DarkCocoa,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    is MapRenderState.Ready -> {
                        Image(
                            bitmap = state.bitmap.asImageBitmap(),
                            contentDescription = "Mapa de ${address.formatted()}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        Icon(
                            imageVector = AppIcons.LocationOn,
                            contentDescription = null,
                            tint = DeepRed,
                            modifier = Modifier
                                .size(38.dp)
                                .offset(y = (-16).dp)
                        )

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = { if (zoomLevel < 18) zoomLevel += 1 },
                                enabled = zoomLevel < 18,
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(SnowWhite, RoundedCornerShape(8.dp))
                            ) {
                                Icon(
                                    imageVector = AppIcons.Add,
                                    contentDescription = "Acercar mapa",
                                    tint = ChristmasGreen
                                )
                            }
                            IconButton(
                                onClick = { if (zoomLevel > 12) zoomLevel -= 1 },
                                enabled = zoomLevel > 12,
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(SnowWhite, RoundedCornerShape(8.dp))
                            ) {
                                Icon(
                                    imageVector = AppIcons.Remove,
                                    contentDescription = "Alejar mapa",
                                    tint = ChristmasGreen
                                )
                            }
                        }

                        Text(
                            text = "© OpenStreetMap",
                            style = MaterialTheme.typography.labelSmall,
                            color = DarkCocoa,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(6.dp)
                                .background(SnowWhite, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Text(
                text = address.formatted(),
                style = MaterialTheme.typography.bodySmall,
                color = DarkCocoa
            )
        }
    }
}

private sealed interface GeoResult {
    data class Found(val location: GeocodedLocation) : GeoResult
    data class Error(val message: String) : GeoResult
}

private fun geocodeAddressWithFallback(address: Address): GeoResult {
    val queries = listOf(
        address.geocodeQuery(),
        listOf(address.street.trim(), address.neighborhood.trim(), address.city.trim(), "México")
            .filter { it.isNotBlank() }.joinToString(", "),
        listOf(address.neighborhood.trim(), address.city.trim(), "México")
            .filter { it.isNotBlank() }.joinToString(", "),
        listOf(address.city.trim(), "México")
            .filter { it.isNotBlank() }.joinToString(", ")
    ).distinct().filter { it.isNotBlank() }

    var lastNetworkError = false
    for (query in queries) {
        when (val outcome = queryNominatim(query)) {
            is NominatimOutcome.Found -> return GeoResult.Found(outcome.location)
            NominatimOutcome.NotFound -> continue
            NominatimOutcome.NetworkError -> {
                lastNetworkError = true
                break
            }
        }
    }

    return if (lastNetworkError) {
        GeoResult.Error("No se pudo conectar con OpenStreetMap. Verifica tu conexión y toca Actualizar.")
    } else {
        GeoResult.Error("No encontramos coordenadas para esa dirección. Revisa calle, colonia o ciudad.")
    }
}

private sealed interface NominatimOutcome {
    data class Found(val location: GeocodedLocation) : NominatimOutcome
    data object NotFound : NominatimOutcome
    data object NetworkError : NominatimOutcome
}

private fun queryNominatim(query: String): NominatimOutcome {
    var connection: HttpURLConnection? = null
    return try {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = URL("https://nominatim.openstreetmap.org/search?format=json&limit=1&q=$encoded")
        connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("User-Agent", "ShoppiappAndroid/1.0 (contact@shoppiapp.example)")
            setRequestProperty("Accept-Language", "es")
        }
        if (connection.responseCode != HttpURLConnection.HTTP_OK) {
            return NominatimOutcome.NetworkError
        }
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val results = JSONArray(body)
        if (results.length() == 0) return NominatimOutcome.NotFound
        val first = results.getJSONObject(0)
        val lat = first.getString("lat").toDoubleOrNull() ?: return NominatimOutcome.NotFound
        val lon = first.getString("lon").toDoubleOrNull() ?: return NominatimOutcome.NotFound
        NominatimOutcome.Found(GeocodedLocation(lat, lon))
    } catch (_: Exception) {
        NominatimOutcome.NetworkError
    } finally {
        connection?.disconnect()
    }
}

private fun fetchCenteredMapBitmap(lat: Double, lon: Double, zoom: Int): Bitmap? {
    val tileSize = 256
    val n = 2.0.pow(zoom.toDouble())
    val xExact = (lon + 180.0) / 360.0 * n
    val latRad = lat * PI / 180.0
    val yExact = (1.0 - ln(tan(latRad) + 1.0 / cos(latRad)) / PI) / 2.0 * n

    val centerTileX = floor(xExact).toInt()
    val centerTileY = floor(yExact).toInt()
    val maxIndex = (1 shl zoom)

    val gridBitmap = Bitmap.createBitmap(tileSize * 3, tileSize * 3, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(gridBitmap)
    val paint = Paint(Paint.FILTER_BITMAP_FLAG)

    var loadedTiles = 0
    for (dy in -1..1) {
        for (dx in -1..1) {
            val tx = ((centerTileX + dx) % maxIndex + maxIndex) % maxIndex
            val ty = (centerTileY + dy).coerceIn(0, maxIndex - 1)
            val tile = downloadTileBitmap(zoom, tx, ty)
            if (tile != null) {
                canvas.drawBitmap(tile, ((dx + 1) * tileSize).toFloat(), ((dy + 1) * tileSize).toFloat(), paint)
                tile.recycle()
                loadedTiles++
            }
        }
    }

    if (loadedTiles == 0) {
        gridBitmap.recycle()
        return null
    }

    val pixelOffsetX = ((xExact - centerTileX) * tileSize).toInt()
    val pixelOffsetY = ((yExact - centerTileY) * tileSize).toInt()
    val centerPxX = tileSize + pixelOffsetX
    val centerPxY = tileSize + pixelOffsetY

    val outWidth = 512
    val outHeight = 360
    val cropLeft = (centerPxX - outWidth / 2).coerceIn(0, gridBitmap.width - outWidth)
    val cropTop = (centerPxY - outHeight / 2).coerceIn(0, gridBitmap.height - outHeight)

    val cropped = Bitmap.createBitmap(gridBitmap, cropLeft, cropTop, outWidth, outHeight)
    gridBitmap.recycle()
    return cropped
}

private fun downloadTileBitmap(zoom: Int, x: Int, y: Int): Bitmap? {
    val apiKey = BuildConfig.CARTO_API_KEY
    val urls = buildList {
        if (apiKey.isNotBlank()) {
            add("https://basemaps.cartocdn.com/rastertiles/voyager/$zoom/$x/$y.png?key=$apiKey")
        }
        add("https://tile.openstreetmap.org/$zoom/$x/$y.png")
    }
    for (tileUrl in urls) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(tileUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7_000
                readTimeout = 7_000
                setRequestProperty("User-Agent", "ShoppiappAndroid/1.0 (contact@shoppiapp.example)")
            }
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val bmp = connection.inputStream.use { BitmapFactory.decodeStream(it) }
                if (bmp != null) return bmp
            }
        } catch (_: Exception) {
        } finally {
            connection?.disconnect()
        }
    }
    return null
}
