package com.luigi.jewelprov3.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.*
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.luigi.jewelprov3.util.FontManager
import com.luigi.jewelprov3.util.FontOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import androidx.compose.ui.graphics.Color as ComposeColor

enum class LaserPhase {
    IMAGE_EDITING,
    TEXT_COMPOSITION,
    FINAL_RESULT
}

data class TextData(
    val id: Long = System.currentTimeMillis(),
    val text: String = "",
    val position: Offset = Offset(100f, 100f),
    val scale: Float = 1.0f,
    val font: FontOption,
    val align: Paint.Align = Paint.Align.LEFT,
    val isItalic: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaserScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentPhase by remember { mutableStateOf(LaserPhase.IMAGE_EDITING) }
    
    // Bitmaps
    var sourceBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var editedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var resultBitmap by remember { mutableStateOf<Bitmap?>(null) }
    
    var isProcessing by remember { mutableStateOf(false) }

    // Text State
    val availableFonts = remember { FontManager.getAvailableFonts(context) }
    var textBlocks by remember { mutableStateOf(listOf<TextData>()) }
    var selectedTextId by remember { mutableLongStateOf(-1L) }
    
    // Editing State
    var rotationAngle by remember { mutableFloatStateOf(0f) }
    var isCropMode by remember { mutableStateOf(false) }
    var dragStart by remember { mutableStateOf(Offset.Zero) }
    var dragEnd by remember { mutableStateOf(Offset.Zero) }
    val cropRect = remember(dragStart, dragEnd) {
        if (dragStart == Offset.Zero && dragEnd == Offset.Zero) null
        else Rect(
            minOf(dragStart.x, dragEnd.x),
            minOf(dragStart.y, dragEnd.y),
            maxOf(dragStart.x, dragEnd.x),
            maxOf(dragStart.y, dragEnd.y)
        )
    }

    // Final State
    var useDithering by remember { mutableStateOf(true) }

    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var tempPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            sourceBitmap?.recycle()
            sourceBitmap = loadScaledBitmap(context, it)
            editedBitmap?.recycle()
            editedBitmap = null
            resultBitmap?.recycle()
            resultBitmap = null
            currentPhase = LaserPhase.IMAGE_EDITING
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            tempPhotoUri?.let { uri ->
                sourceBitmap?.recycle()
                sourceBitmap = loadScaledBitmap(context, uri)
                editedBitmap?.recycle()
                editedBitmap = null
                resultBitmap?.recycle()
                resultBitmap = null
                currentPhase = LaserPhase.IMAGE_EDITING
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            val uri = createTempPictureUri(context)
            tempPhotoUri = uri
            cameraLauncher.launch(uri)
        } else {
            Toast.makeText(context, "Permesso fotocamera necessario", Toast.LENGTH_SHORT).show()
        }
    }

    BackHandler(enabled = sourceBitmap != null) {
        when (currentPhase) {
            LaserPhase.IMAGE_EDITING -> {
                sourceBitmap?.recycle()
                sourceBitmap = null
            }
            LaserPhase.TEXT_COMPOSITION -> currentPhase = LaserPhase.IMAGE_EDITING
            LaserPhase.FINAL_RESULT -> currentPhase = LaserPhase.TEXT_COMPOSITION
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Simulatore Laser") },
                actions = {
                    if (sourceBitmap == null) {
                        IconButton(onClick = { 
                            when (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)) {
                                PackageManager.PERMISSION_GRANTED -> {
                                    val uri = createTempPictureUri(context)
                                    tempPhotoUri = uri
                                    cameraLauncher.launch(uri)
                                }
                                else -> permissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        }) { Icon(Icons.Default.Add, "Foto") }
                        IconButton(onClick = { galleryLauncher.launch("image/*") }) { Icon(Icons.Default.Refresh, "Galleria") }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Phase Progress Indicator
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                PhaseStep(1, "Editing", currentPhase == LaserPhase.IMAGE_EDITING)
                PhaseStep(2, "Testi", currentPhase == LaserPhase.TEXT_COMPOSITION)
                PhaseStep(3, "Risultato", currentPhase == LaserPhase.FINAL_RESULT)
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
                val bitmapToDisplay = when(currentPhase) {
                    LaserPhase.IMAGE_EDITING -> sourceBitmap
                    LaserPhase.TEXT_COMPOSITION -> editedBitmap
                    LaserPhase.FINAL_RESULT -> resultBitmap
                }

                if (bitmapToDisplay != null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Image(
                            bitmap = bitmapToDisplay.asImageBitmap(),
                            contentDescription = "Preview",
                            modifier = Modifier.fillMaxSize().graphicsLayer(
                                rotationZ = if (currentPhase == LaserPhase.IMAGE_EDITING) rotationAngle else 0f
                            ),
                            contentScale = ContentScale.Fit
                        )

                        // Interactive Layer
                        Canvas(
                            modifier = Modifier.fillMaxSize()
                                .pointerInput(currentPhase, textBlocks, isCropMode) {
                                    if (currentPhase == LaserPhase.IMAGE_EDITING && isCropMode) {
                                        detectDragGestures(
                                            onDragStart = { dragStart = it; dragEnd = it },
                                            onDrag = { change, dragAmount -> change.consume(); dragEnd += dragAmount }
                                        )
                                    } else if (currentPhase == LaserPhase.TEXT_COMPOSITION) {
                                        detectTapGestures { offset ->
                                            val hit = textBlocks.findLast { (it.position - offset).getDistance() < 60f * it.scale }
                                            selectedTextId = hit?.id ?: -1L
                                        }
                                    }
                                }
                                .pointerInput(currentPhase, selectedTextId) {
                                    if (currentPhase == LaserPhase.TEXT_COMPOSITION && selectedTextId != -1L) {
                                        detectDragGestures { change, dragAmount ->
                                            change.consume()
                                            textBlocks = textBlocks.map {
                                                if (it.id == selectedTextId) it.copy(position = it.position + dragAmount) else it
                                            }
                                        }
                                    }
                                }
                        ) {
                            drawContext.canvas.nativeCanvas.apply {
                                if (currentPhase == LaserPhase.IMAGE_EDITING && isCropMode && cropRect != null) {
                                    val p = Paint().apply { color = Color.RED; style = Paint.Style.STROKE; strokeWidth = 5f; pathEffect = DashPathEffect(floatArrayOf(10f, 10f), 0f) }
                                    drawRect(cropRect!!.left, cropRect!!.top, cropRect!!.right, cropRect!!.bottom, p)
                                }

                                if (currentPhase == LaserPhase.TEXT_COMPOSITION) {
                                    textBlocks.forEach { block ->
                                        val p = Paint().apply {
                                            color = if (block.id == selectedTextId) Color.YELLOW else Color.WHITE
                                            textSize = 40f * block.scale
                                            typeface = if (block.isItalic) Typeface.create(block.font.nativeTypeface, Typeface.ITALIC) else block.font.nativeTypeface
                                            textAlign = block.align
                                            isAntiAlias = true
                                            if (block.id == selectedTextId) setShadowLayer(10f, 0f, 0f, Color.BLACK)
                                        }
                                        val lines = block.text.split("\n")
                                        var y = block.position.y
                                        for (line in lines) {
                                            drawText(line, block.position.x, y, p)
                                            y += p.descent() - p.ascent()
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Text("Carica un'immagine per iniziare", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Controls
            if (sourceBitmap != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (currentPhase) {
                        LaserPhase.IMAGE_EDITING -> EditingControls(
                            rotationAngle = rotationAngle,
                            onRotationChange = { rotationAngle = it },
                            isCropMode = isCropMode,
                            onCropModeToggle = { isCropMode = it },
                            onConfirm = {
                                scope.launch {
                                    isProcessing = true
                                    val finalEdited = if (isCropMode && cropRect != null) {
                                        cropBitmap(sourceBitmap!!, cropRect, containerSize, rotationAngle)
                                    } else if (rotationAngle != 0f) {
                                        rotateBitmap(sourceBitmap!!, rotationAngle)
                                    } else {
                                        sourceBitmap!!.copy(Bitmap.Config.ARGB_8888, true)
                                    }
                                    editedBitmap?.recycle()
                                    editedBitmap = finalEdited
                                    currentPhase = LaserPhase.TEXT_COMPOSITION
                                    isProcessing = false
                                }
                            }
                        )
                        LaserPhase.TEXT_COMPOSITION -> TextCompositionControls(
                            textBlocks = textBlocks,
                            selectedId = selectedTextId,
                            availableFonts = availableFonts,
                            onUpdate = { textBlocks = it },
                            onSelect = { selectedTextId = it },
                            onBack = { currentPhase = LaserPhase.IMAGE_EDITING },
                            onConfirm = {
                                scope.launch {
                                    isProcessing = true
                                    val result = generateFinalBitmap(editedBitmap!!, textBlocks, containerSize, useDithering)
                                    resultBitmap?.recycle()
                                    resultBitmap = result
                                    currentPhase = LaserPhase.FINAL_RESULT
                                    isProcessing = false
                                }
                            }
                        )
                        LaserPhase.FINAL_RESULT -> ResultControls(
                            useDithering = useDithering,
                            onDitheringToggle = { 
                                useDithering = it
                                scope.launch {
                                    isProcessing = true
                                    val result = generateFinalBitmap(editedBitmap!!, textBlocks, containerSize, useDithering)
                                    resultBitmap?.recycle()
                                    resultBitmap = result
                                    isProcessing = false
                                }
                            },
                            onBack = { currentPhase = LaserPhase.TEXT_COMPOSITION },
                            onShare = { shareBitmap(context, resultBitmap!!) }
                        )
                    }
                }
            }
        }

        if (isProcessing) {
            Box(Modifier.fillMaxSize().background(ComposeColor.Black.copy(0.4f)), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
fun PhaseStep(step: Int, label: String, isActive: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = CircleShape,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(step.toString(), color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun EditingControls(
    rotationAngle: Float,
    onRotationChange: (Float) -> Unit,
    isCropMode: Boolean,
    onCropModeToggle: (Boolean) -> Unit,
    onConfirm: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Ruota", Modifier.width(60.dp))
            Slider(value = rotationAngle, onValueChange = onRotationChange, valueRange = -180f..180f, modifier = Modifier.weight(1f))
            IconButton(onClick = { onRotationChange((rotationAngle + 45f) % 360f) }) { Icon(Icons.Default.Refresh, null) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onCropModeToggle(!isCropMode) },
                colors = ButtonDefaults.buttonColors(containerColor = if (isCropMode) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary),
                modifier = Modifier.weight(1f)
            ) { Text(if (isCropMode) "Annulla Taglio" else "Taglia") }
            Button(onClick = onConfirm, modifier = Modifier.weight(1f)) { Text("Avanti") }
        }
    }
}

@Composable
fun TextCompositionControls(
    textBlocks: List<TextData>,
    selectedId: Long,
    availableFonts: List<FontOption>,
    onUpdate: (List<TextData>) -> Unit,
    onSelect: (Long) -> Unit,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    val selectedBlock = textBlocks.find { it.id == selectedId }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Incisioni (${textBlocks.size})")
            IconButton(onClick = {
                val new = TextData(font = availableFonts.first())
                onUpdate(textBlocks + new)
                onSelect(new.id)
            }) { Icon(Icons.Default.Add, null) }
        }

        selectedBlock?.let { block ->
            Card {
                Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = block.text, onValueChange = { t -> onUpdate(textBlocks.map { if (it.id == selectedId) it.copy(text = t) else it }) }, label = { Text("Testo") }, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Allinea")
                        listOf(Paint.Align.LEFT, Paint.Align.CENTER, Paint.Align.RIGHT).forEach { align ->
                            FilterChip(
                                selected = block.align == align,
                                onClick = { onUpdate(textBlocks.map { if (it.id == selectedId) it.copy(align = align) else it }) },
                                label = { Text(when(align) {
                                    Paint.Align.LEFT -> "Sx"
                                    Paint.Align.CENTER -> "Cx"
                                    else -> "Dx"
                                }) }
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        FilterChip(
                            selected = block.isItalic,
                            onClick = { onUpdate(textBlocks.map { if (it.id == selectedId) it.copy(isItalic = !it.isItalic) else it }) },
                            label = { Text("I") }
                        )
                        IconButton(onClick = { onUpdate(textBlocks.filter { it.id != selectedId }); onSelect(-1L) }) { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Indietro") }
            Button(onClick = onConfirm, modifier = Modifier.weight(1f)) { Text("Conferma") }
        }
    }
}

@Composable
fun ResultControls(useDithering: Boolean, onDitheringToggle: (Boolean) -> Unit, onBack: () -> Unit, onShare: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Dithering")
        Switch(checked = useDithering, onCheckedChange = onDitheringToggle)
        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = onBack) { Text("Modifica") }
        Button(onClick = onShare) { Text("Condividi") }
    }
}

private suspend fun generateFinalBitmap(
    source: Bitmap,
    textBlocks: List<TextData>,
    containerSize: IntSize,
    dither: Boolean
): Bitmap = withContext(Dispatchers.Default) {
    val base = if (dither) floydSteinberg(source) else source.copy(Bitmap.Config.ARGB_8888, true)
    val canvas = Canvas(base)
    val factor = maxOf(base.width.toFloat() / containerSize.width, base.height.toFloat() / containerSize.height)

    textBlocks.forEach { block ->
        if (block.text.isNotEmpty()) {
            val p = Paint().apply {
                color = Color.WHITE
                textSize = 40f * block.scale * factor
                typeface = if (block.isItalic) Typeface.create(block.font.nativeTypeface, Typeface.ITALIC) else block.font.nativeTypeface
                textAlign = block.align
                isAntiAlias = true
            }
            val lines = block.text.split("\n")
            var y = block.position.y * factor
            for (line in lines) {
                canvas.drawText(line, block.position.x * factor, y, p)
                y += p.descent() - p.ascent()
            }
        }
    }
    base
}

private fun rotateBitmap(source: Bitmap, angle: Float): Bitmap {
    val matrix = Matrix().apply { postRotate(angle) }
    return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
}

private fun cropBitmap(source: Bitmap, cropRect: Rect, containerSize: IntSize, rotation: Float): Bitmap {
    val rotated = if (rotation != 0f) rotateBitmap(source, rotation) else source
    val factor = maxOf(rotated.width.toFloat() / containerSize.width, rotated.height.toFloat() / containerSize.height)
    val offsetX = (containerSize.width - rotated.width / factor) / 2
    val offsetY = (containerSize.height - rotated.height / factor) / 2

    val left = ((cropRect.left - offsetX) * factor).toInt().coerceIn(0, rotated.width)
    val top = ((cropRect.top - offsetY) * factor).toInt().coerceIn(0, rotated.height)
    val width = ((cropRect.right - cropRect.left) * factor).toInt().coerceIn(1, rotated.width - left)
    val height = ((cropRect.bottom - cropRect.top) * factor).toInt().coerceIn(1, rotated.height - top)

    val cropped = Bitmap.createBitmap(rotated, left, top, width, height)
    if (rotated != source) rotated.recycle()
    return cropped
}

private fun floydSteinberg(source: Bitmap): Bitmap {
    val width = source.width
    val height = source.height
    val res = source.copy(Bitmap.Config.ARGB_8888, true)
    val pixels = IntArray(width * height)
    res.getPixels(pixels, 0, width, 0, 0, width, height)

    for (i in pixels.indices) {
        val p = pixels[i]
        val gray = (0.299 * ((p shr 16) and 0xff) + 0.587 * ((p shr 8) and 0xff) + 0.114 * (p and 0xff)).toInt()
        pixels[i] = gray
    }

    for (y in 0 until height) {
        for (x in 0 until width) {
            val oldPx = pixels[y * width + x]
            val newPx = if (oldPx < 128) 0 else 255
            pixels[y * width + x] = newPx
            val error = oldPx - newPx
            if (x + 1 < width) pixels[y * width + x + 1] += (error * 7 / 16)
            if (x - 1 >= 0 && y + 1 < height) pixels[(y + 1) * width + x - 1] += (error * 3 / 16)
            if (y + 1 < height) pixels[(y + 1) * width + x] += (error * 5 / 16)
            if (x + 1 < width && y + 1 < height) pixels[(y + 1) * width + x + 1] += (error * 1 / 16)
        }
    }

    for (i in pixels.indices) {
        val gray = pixels[i].coerceIn(0, 255)
        pixels[i] = Color.rgb(gray, gray, gray)
    }
    res.setPixels(pixels, 0, width, 0, 0, width, height)
    return res
}

private fun createTempPictureUri(context: Context): Uri {
    val tempDir = File(context.cacheDir, "camera")
    if (!tempDir.exists()) tempDir.mkdirs()
    return FileProvider.getUriForFile(context, "com.luigi.jewelprov3.fileprovider", File.createTempFile("cam_", ".jpg", tempDir))
}

private fun loadScaledBitmap(context: Context, uri: Uri, maxWidth: Int = 2000, maxHeight: Int = 2000): Bitmap? {
    return try {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, options) }
        var inSampleSize = 1
        while (options.outHeight / inSampleSize > maxHeight || options.outWidth / inSampleSize > maxWidth) inSampleSize *= 2
        options.apply { inJustDecodeBounds = false; this.inSampleSize = inSampleSize; inMutable = true }
        context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, options) }
    } catch (e: Exception) { null }
}

private fun shareBitmap(context: Context, bitmap: Bitmap) {
    try {
        val imagesDir = File(context.cacheDir, "images").apply { mkdirs() }
        val file = File(imagesDir, "result.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "com.luigi.jewelprov3.fileprovider", file)
        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }, "Condividi"))
    } catch (e: Exception) { e.printStackTrace() }
}
