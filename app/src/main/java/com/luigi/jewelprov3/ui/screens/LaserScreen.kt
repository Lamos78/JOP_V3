package com.luigi.jewelprov3.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.luigi.jewelprov3.util.FontManager
import com.luigi.jewelprov3.util.FontOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaserScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var originalBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var processedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isProcessing by remember { mutableStateOf(false) }

    // Text Overlay State
    var engravingText by rememberSaveable { mutableStateOf("") }
    var textPosition by remember { mutableStateOf(Offset(100f, 100f)) }
    var textScale by remember { mutableFloatStateOf(1.0f) }
    
    val availableFonts = remember { FontManager.getAvailableFonts(context) }
    var selectedFont by remember { mutableStateOf(availableFonts.first()) }

    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                originalBitmap = bitmap?.copy(Bitmap.Config.ARGB_8888, true)
                processedBitmap = null
                inputStream?.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        bitmap?.let {
            originalBitmap = it.copy(Bitmap.Config.ARGB_8888, true)
            processedBitmap = null
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Simulatore Incisione Laser",
                style = MaterialTheme.typography.displayLarge
            )

            // Image Source Buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { cameraLauncher.launch() }) {
                    Text("Fotocamera")
                }
                Button(onClick = { galleryLauncher.launch("image/*") }) {
                    Text("Galleria")
                }
            }

            // Image Preview Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .onGloballyPositioned { containerSize = it.size },
                contentAlignment = Alignment.Center
            ) {
                if (originalBitmap != null) {
                    val bitmapToDisplay = processedBitmap ?: originalBitmap!!
                    Image(
                        bitmap = bitmapToDisplay.asImageBitmap(),
                        contentDescription = "Preview",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )

                    // Interactive Text Overlay (only if not processed yet)
                    if (processedBitmap == null && engravingText.isNotEmpty()) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                                drawContext.canvas.nativeCanvas.apply {
                                    val paint = Paint().apply {
                                        color = Color.WHITE
                                        textSize = 40f * textScale
                                        typeface = selectedFont.nativeTypeface
                                        isAntiAlias = true
                                    }
                                    
                                    val lines = engravingText.split("\n")
                                    var currentY = textPosition.y
                                    for (line in lines) {
                                        drawText(line, textPosition.x, currentY, paint)
                                        currentY += paint.descent() - paint.ascent()
                                    }
                                }
                            }
                            
                            // Transparent overlay to catch drag gestures
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(Unit) {
                                        detectDragGestures { change, dragAmount ->
                                            change.consume()
                                            textPosition += dragAmount
                                        }
                                    }
                            )
                        }
                    }
                } else {
                    Text("Nessuna immagine selezionata", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (originalBitmap != null && processedBitmap == null) {
                // Settings Column
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = engravingText,
                        onValueChange = { engravingText = it },
                        label = { Text("Testo incisione") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Dimensione testo")
                    Slider(
                        value = textScale,
                        onValueChange = { textScale = it },
                        valueRange = 0.5f..3.0f
                    )

                    Text("Carattere")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(availableFonts) { font ->
                            FilterChip(
                                selected = selectedFont == font,
                                onClick = { selectedFont = font },
                                label = { Text(font.name) }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            scope.launch {
                                isProcessing = true
                                processedBitmap = applyDitheringAndText(
                                    originalBitmap!!, 
                                    engravingText, 
                                    textPosition, 
                                    textScale, 
                                    selectedFont,
                                    containerSize
                                )
                                isProcessing = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isProcessing
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Text("Applica Dithering")
                        }
                    }
                }
            }

            if (processedBitmap != null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Button(onClick = { shareBitmap(context, processedBitmap!!) }) {
                        Text("Condividi")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = { processedBitmap = null }) {
                        Text("Modifica")
                    }
                }
            }
        }
    }
}

private suspend fun applyDitheringAndText(
    source: Bitmap,
    text: String,
    previewPos: Offset,
    scale: Float,
    font: FontOption,
    containerSize: IntSize
): Bitmap = withContext(Dispatchers.Default) {
    // 1. Dither the image
    val dithered = floydSteinberg(source)
    
    // 2. Create a canvas to draw text
    val result = dithered.copy(Bitmap.Config.ARGB_8888, true)
    val canvas = Canvas(result)
    
    if (text.isNotEmpty()) {
        val paint = Paint().apply {
            color = Color.WHITE
            textSize = 40f * scale * (source.width.toFloat() / containerSize.width.toFloat())
            isAntiAlias = true
            typeface = font.nativeTypeface
            style = Paint.Style.FILL
        }

        val scaleX = source.width.toFloat() / containerSize.width.toFloat()
        val scaleY = source.height.toFloat() / containerSize.height.toFloat()
        val factor = Math.max(scaleX, scaleY)

        val x = previewPos.x * factor
        var y = previewPos.y * factor

        val lines = text.split("\n")
        for (line in lines) {
            canvas.drawText(line, x, y, paint)
            y += paint.descent() - paint.ascent()
        }
    }
    
    result
}

private fun floydSteinberg(source: Bitmap): Bitmap {
    val width = source.width
    val height = source.height
    val res = source.copy(Bitmap.Config.ARGB_8888, true)
    
    val pixels = IntArray(width * height)
    res.getPixels(pixels, 0, width, 0, 0, width, height)

    // Convert to grayscale first
    for (i in pixels.indices) {
        val p = pixels[i]
        val r = (p shr 16) and 0xff
        val g = (p shr 8) and 0xff
        val b = p and 0xff
        val gray = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
        pixels[i] = gray
    }

    for (y in 0 until height) {
        for (x in 0 until width) {
            val oldPx = pixels[y * width + x]
            val newPx = if (oldPx < 128) 0 else 255
            pixels[y * width + x] = newPx
            
            val error = oldPx - newPx
            
            if (x + 1 < width) {
                pixels[y * width + x + 1] += (error * 7 / 16)
            }
            if (x - 1 >= 0 && y + 1 < height) {
                pixels[(y + 1) * width + x - 1] += (error * 3 / 16)
            }
            if (y + 1 < height) {
                pixels[(y + 1) * width + x] += (error * 5 / 16)
            }
            if (x + 1 < width && y + 1 < height) {
                pixels[(y + 1) * width + x + 1] += (error * 1 / 16)
            }
        }
    }

    // Reconstruct colors
    for (i in pixels.indices) {
        val gray = pixels[i].coerceIn(0, 255)
        pixels[i] = Color.rgb(gray, gray, gray)
    }
    
    res.setPixels(pixels, 0, width, 0, 0, width, height)
    return res
}

private fun shareBitmap(context: Context, bitmap: Bitmap) {
    try {
        val cachePath = File(context.cacheDir, "images")
        cachePath.mkdirs()
        val stream = FileOutputStream("$cachePath/image.png")
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        stream.close()

        val imagePath = File(context.cacheDir, "images/image.png")
        val contentUri = FileProvider.getUriForFile(context, "com.luigi.jewelprov3.fileprovider", imagePath)

        val intent = Intent().apply {
            action = Intent.ACTION_SEND
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            setDataAndType(contentUri, context.contentResolver.getType(contentUri))
            putExtra(Intent.EXTRA_STREAM, contentUri)
        }
        context.startActivity(Intent.createChooser(intent, "Condividi incisione"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
