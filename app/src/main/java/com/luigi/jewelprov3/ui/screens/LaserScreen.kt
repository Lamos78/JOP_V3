package com.luigi.jewelprov3.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.*
import androidx.exifinterface.media.ExifInterface
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.luigi.jewelprov3.util.FontManager
import com.luigi.jewelprov3.util.FontOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.abs
import androidx.compose.ui.graphics.Color as ComposeColor

enum class LaserPhaseV3 {
    IMAGE_PREP,      // Fase 1: Smart Crop e Consolidamento
    TEXT_DESIGNER,   // Fase 2: Laboratorio Testo (Scelta font e stile)
    COMPOSITION,     // Fase 3: Posizionamento su foto consolidata
    FINAL_RESULT     // Fase 4: Anteprima finale con Dithering opzionale
}

data class TextBlockV3(
    val id: Long = System.currentTimeMillis(),
    val text: String = "",
    val percentX: Float = 0f, // Origine 0,0 al centro
    val percentY: Float = 0f,
    val rotation: Float = 0f,
    val fontSize: Float = 60f,
    val font: FontOption
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaserScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val availableFonts = remember { FontManager.getAvailableFonts() }

    var currentPhase by remember { mutableStateOf(LaserPhaseV3.IMAGE_PREP) }
    
    // Bitmaps
    var rawBitmap by remember { mutableStateOf<Bitmap?>(null) }           // Foto caricata
    var consolidatedBitmap by remember { mutableStateOf<Bitmap?>(null) } // Foto Ritagliata/Raddrizzata (Source of Truth)
    var resultBitmap by remember { mutableStateOf<Bitmap?>(null) }       // Risultato finale
    
    var isProcessing by remember { mutableStateOf(false) }

    // Stato Fase 1 (Crop)
    var rotationAngle by remember { mutableFloatStateOf(0f) }
    var cropLeft by remember { mutableFloatStateOf(0f) }
    var cropTop by remember { mutableFloatStateOf(0f) }
    var cropRight by remember { mutableFloatStateOf(0f) }
    var cropBottom by remember { mutableFloatStateOf(0f) }

    // Stato Fase 2 (Designer)
    var textBlocks by remember { mutableStateOf(listOf<TextBlockV3>()) }
    var selectedId by remember { mutableLongStateOf(-1L) }
    var tempInputText by remember { mutableStateOf("") }

    // Stato Fase 4 (Dithering)
    var useDithering by remember { mutableStateOf(false) }

    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var tempPhotoUri by remember { mutableStateOf<Uri?>(null) }

    // Launchers
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            rawBitmap?.recycle(); rawBitmap = loadScaledBitmap(context, it)
            tempInputText = "" // Pulisce il testo per una nuova sessione
            textBlocks = emptyList()
            currentPhase = LaserPhaseV3.IMAGE_PREP
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            tempPhotoUri?.let { uri ->
                rawBitmap?.recycle(); rawBitmap = loadScaledBitmap(context, uri)
                tempInputText = "" // Pulisce il testo per una nuova sessione
                textBlocks = emptyList()
                currentPhase = LaserPhaseV3.IMAGE_PREP
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            val uri = createTempPictureUri(context)
            tempPhotoUri = uri
            cameraLauncher.launch(uri)
        }
    }

    BackHandler(enabled = rawBitmap != null || consolidatedBitmap != null) {
        when (currentPhase) {
            LaserPhaseV3.IMAGE_PREP -> { rawBitmap?.recycle(); rawBitmap = null }
            LaserPhaseV3.TEXT_DESIGNER -> currentPhase = LaserPhaseV3.IMAGE_PREP
            LaserPhaseV3.COMPOSITION -> currentPhase = LaserPhaseV3.TEXT_DESIGNER
            LaserPhaseV3.FINAL_RESULT -> currentPhase = LaserPhaseV3.COMPOSITION
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Laser Studio V3") },
                actions = {
                    if (rawBitmap == null && consolidatedBitmap == null) {
                        IconButton(onClick = { 
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                val uri = createTempPictureUri(context)
                                tempPhotoUri = uri
                                cameraLauncher.launch(uri)
                            } else permissionLauncher.launch(Manifest.permission.CAMERA)
                        }) { Icon(Icons.Default.Add, null) }
                        IconButton(onClick = { galleryLauncher.launch("image/*") }) { Icon(Icons.Default.Menu, null) }
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            PhaseIndicator(currentPhase)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .onGloballyPositioned { containerSize = it.size },
                contentAlignment = Alignment.Center
            ) {
                when (currentPhase) {
                    LaserPhaseV3.IMAGE_PREP -> {
                        rawBitmap?.let { bitmap ->
                            CropScreenContent(
                                bitmap = bitmap,
                                rotation = rotationAngle,
                                cropLeft = cropLeft,
                                cropTop = cropTop,
                                cropRight = cropRight,
                                cropBottom = cropBottom,
                                containerSize = containerSize,
                                onRotationChange = { rotationAngle = it },
                                onCropChange = { l, t, r, b -> cropLeft = l; cropTop = t; cropRight = r; cropBottom = b }
                            )
                        } ?: Text("Nessuna immagine caricata", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    LaserPhaseV3.TEXT_DESIGNER -> {
                        TextDesignerScreen(
                            inputText = tempInputText,
                            onInputChange = { tempInputText = it },
                            fonts = availableFonts,
                            onAddBlock = { font ->
                                if (tempInputText.isNotEmpty()) {
                                    // Offset casuale per non sovrapporre i testi al centro
                                    val randomOffset = (textBlocks.size * 0.05f).coerceAtMost(0.4f)
                                    textBlocks = textBlocks + TextBlockV3(
                                        text = tempInputText, 
                                        font = font,
                                        percentY = randomOffset // Li sposta leggermente verso il basso ad ogni aggiunta
                                    )
                                    // RIMOSSO tempInputText = "" per permettere modifiche rapide o aggiunte simili
                                    currentPhase = LaserPhaseV3.COMPOSITION
                                }
                            }
                        )
                    }
                    LaserPhaseV3.COMPOSITION -> {
                        consolidatedBitmap?.let { bitmap ->
                            CompositionView(
                                bitmap = bitmap,
                                blocks = textBlocks,
                                selectedId = selectedId,
                                onSelect = { selectedId = it },
                                onUpdateBlocks = { textBlocks = it }
                            )
                        }
                    }
                    LaserPhaseV3.FINAL_RESULT -> {
                        resultBitmap?.let { bitmap ->
                            Image(bitmap.asImageBitmap(), null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                        }
                    }
                }
            }

            Surface(tonalElevation = 8.dp) {
                Column(Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (currentPhase) {
                        LaserPhaseV3.IMAGE_PREP -> {
                            if (rawBitmap != null) {
                                Button(onClick = {
                                    scope.launch {
                                        isProcessing = true
                                        val crop = Rect(cropLeft, cropTop, cropRight, cropBottom)
                                        val res = consolidateImage(rawBitmap!!, rotationAngle, crop, containerSize)
                                        if (res != null) {
                                            rawBitmap?.recycle(); rawBitmap = null
                                            consolidatedBitmap = res
                                            currentPhase = LaserPhaseV3.TEXT_DESIGNER
                                        }
                                        isProcessing = false
                                    }
                                }, modifier = Modifier.fillMaxWidth()) { Text("FISSA E CONTINUA") }
                            }
                        }
                        LaserPhaseV3.TEXT_DESIGNER -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { currentPhase = LaserPhaseV3.IMAGE_PREP }, Modifier.weight(1f)) { Text("INDIETRO") }
                                Button(onClick = { currentPhase = LaserPhaseV3.COMPOSITION }, Modifier.weight(1f), enabled = textBlocks.isNotEmpty()) { Text("AVANTI") }
                            }
                        }
                        LaserPhaseV3.COMPOSITION -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { currentPhase = LaserPhaseV3.TEXT_DESIGNER }, Modifier.weight(1f)) { Text("AGGIUNGI TESTO") }
                                Button(onClick = {
                                    scope.launch {
                                        isProcessing = true
                                        val res = renderFinal(consolidatedBitmap!!, textBlocks, useDithering)
                                        if (res != null) {
                                            resultBitmap?.recycle(); resultBitmap = res
                                            currentPhase = LaserPhaseV3.FINAL_RESULT
                                        }
                                        isProcessing = false
                                    }
                                }, Modifier.weight(1f)) { Text("GENERA ANTEPRIMA") }
                            }
                        }
                        LaserPhaseV3.FINAL_RESULT -> {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Dithering")
                                Switch(checked = useDithering, onCheckedChange = { 
                                    useDithering = it
                                    scope.launch {
                                        isProcessing = true
                                        val res = renderFinal(consolidatedBitmap!!, textBlocks, useDithering)
                                        resultBitmap?.recycle(); resultBitmap = res
                                        isProcessing = false
                                    }
                                })
                                Spacer(Modifier.weight(1f))
                                Button(onClick = { shareBitmap(context, resultBitmap!!) }) { Icon(Icons.Default.Share, null); Text("CONDIVIDI") }
                            }
                        }
                    }
                }
            }
        }

        if (isProcessing) {
            Box(Modifier.fillMaxSize().background(ComposeColor.Black.copy(0.5f)), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
fun PhaseIndicator(phase: LaserPhaseV3) {
    Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        PhaseChip("1. Crop", phase == LaserPhaseV3.IMAGE_PREP)
        PhaseChip("2. Designer", phase == LaserPhaseV3.TEXT_DESIGNER)
        PhaseChip("3. Placement", phase == LaserPhaseV3.COMPOSITION)
        PhaseChip("4. Output", phase == LaserPhaseV3.FINAL_RESULT)
    }
}

@Composable
fun PhaseChip(label: String, active: Boolean) {
    Surface(
        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.padding(4.dp)
    ) {
        Text(label, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), 
            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall)
    }
}

// --- FASE 1: SMART CROP LIQUID V3.1 ---

@Composable
fun CropScreenContent(
    bitmap: Bitmap, 
    rotation: Float, 
    cropLeft: Float, 
    cropTop: Float, 
    cropRight: Float, 
    cropBottom: Float,
    containerSize: IntSize,
    onRotationChange: (Float) -> Unit, 
    onCropChange: (Float, Float, Float, Float) -> Unit
) {
    val hitbox = 80f // Hitbox ampia per tablet
    
    // Ottimizzazione 1: Cache dei Paint per evitare allocazioni ad ogni frame del Canvas (Zero-Lag)
    val pDim = remember { Paint().apply { color = Color.BLACK; alpha = 180 } }
    val pClear = remember { Paint().apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR) } }
    val pLine = remember { Paint().apply { color = Color.WHITE; strokeWidth = 3f; style = Paint.Style.STROKE } }
    val pHandle = remember { Paint().apply { color = Color.WHITE; strokeWidth = 12f; strokeCap = Paint.Cap.ROUND } }

    // Ottimizzazione 2: Riferimenti stabili per il gesto per evitare il restart del pointerInput
    val currentCropLeft by rememberUpdatedState(cropLeft)
    val currentCropTop by rememberUpdatedState(cropTop)
    val currentCropRight by rememberUpdatedState(cropRight)
    val currentCropBottom by rememberUpdatedState(cropBottom)
    val currentOnCropChange by rememberUpdatedState(onCropChange)

    // Inizializzazione coordinate basata sulla dimensione reale dell'immagine visualizzata
    LaunchedEffect(bitmap, containerSize) {
        if (containerSize.width > 0 && containerSize.height > 0) {
            val bW = bitmap.width.toFloat()
            val bH = bitmap.height.toFloat()
            val cW = containerSize.width.toFloat()
            val cH = containerSize.height.toFloat()
            
            val scale = minOf(cW / bW, cH / bH)
            val dW = bW * scale
            val dH = bH * scale
            val offX = (cW - dW) / 2f
            val offY = (cH - dH) / 2f
            
            // Imposta i bordi iniziali esattamente sui bordi dell'immagine
            onCropChange(offX, offY, offX + dW, offY + dH)
        }
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().graphicsLayer(rotationZ = rotation),
            contentScale = ContentScale.Fit
        )
        
        Canvas(modifier = Modifier.fillMaxSize().pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                val pos = change.position
                
                // Determinazione bordo trascinato (Liquid logic) utilizzando gli stati correnti
                val nearLeft = abs(pos.x - currentCropLeft) < hitbox
                val nearRight = abs(pos.x - currentCropRight) < hitbox
                val nearTop = abs(pos.y - currentCropTop) < hitbox
                val nearBottom = abs(pos.y - currentCropBottom) < hitbox

                var nl = currentCropLeft; var nt = currentCropTop
                var nr = currentCropRight; var nb = currentCropBottom

                if (nearLeft) nl = (currentCropLeft + dragAmount.x).coerceIn(0f, currentCropRight - 50f)
                else if (nearRight) nr = (currentCropRight + dragAmount.x).coerceIn(currentCropLeft + 50f, size.width.toFloat())
                
                if (nearTop) nt = (currentCropTop + dragAmount.y).coerceIn(0f, currentCropBottom - 50f)
                else if (nearBottom) nb = (currentCropBottom + dragAmount.y).coerceIn(currentCropTop + 50f, size.height.toFloat())

                currentOnCropChange(nl, nt, nr, nb)
            }
        }) {
            drawContext.canvas.nativeCanvas.apply {
                // Sfruttiamo Xfermode.CLEAR per "bucare" l'oscuramento esterno (Zero-Lag optimization)
                val checkpoint = saveLayer(0f, 0f, size.width, size.height, null)

                // 1. Oscuramento totale dell'area
                drawRect(0f, 0f, size.width, size.height, pDim)

                // 2. Bucatura del rettangolo di ritaglio
                drawRect(cropLeft, cropTop, cropRight, cropBottom, pClear)

                restoreToCount(checkpoint)

                // 3. Rettangolo di ritaglio (cornice)
                drawRect(cropLeft, cropTop, cropRight, cropBottom, pLine)

                // 4. Barre di scorrimento (Bordi interattivi)
                val midX = cropLeft + (cropRight - cropLeft) / 2f
                val midY = cropTop + (cropBottom - cropTop) / 2f
                val hLen = 60f

                // Top
                drawLine(midX - hLen, cropTop, midX + hLen, cropTop, pHandle)
                // Bottom
                drawLine(midX - hLen, cropBottom, midX + hLen, cropBottom, pHandle)
                // Left
                drawLine(cropLeft, midY - hLen, cropLeft, midY + hLen, pHandle)
                // Right
                drawLine(cropRight, midY - hLen, cropRight, midY + hLen, pHandle)
            }
        }
        
        Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${rotation.toInt()}°", color = ComposeColor.White, style = MaterialTheme.typography.labelLarge)
            Slider(value = rotation, onValueChange = onRotationChange, valueRange = -180f..180f, modifier = Modifier.width(300.dp))
        }
    }
}

// --- FASE 2: TEXT DESIGNER ---

@Composable
fun TextDesignerScreen(inputText: String, onInputChange: (String) -> Unit, fonts: List<FontOption>, onAddBlock: (FontOption) -> Unit) {
    var selectedFontIndex by remember { mutableIntStateOf(0) }
    val currentFont = fonts.getOrNull(selectedFontIndex) ?: fonts.first()

    val textPaint = remember { 
        Paint().apply { 
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        } 
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = inputText,
            onValueChange = onInputChange,
            label = { Text("Testo da incidere") },
            placeholder = { Text("Scrivi qui...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        // AREA DI ANTEPRIMA GRANDE (Richiesta dell'utente)
        Card(
            modifier = Modifier.fillMaxWidth().height(140.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val display = if (inputText.isBlank()) "Anteprima Stile" else inputText
                    drawContext.canvas.nativeCanvas.drawText(
                        display,
                        size.width / 2,
                        size.height / 2 + 25f,
                        textPaint.apply { 
                            typeface = currentFont.typeface
                            textSize = 75f 
                        }
                    )
                }
                Text(
                    text = currentFont.name,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Text("Scegli lo Stile:", style = MaterialTheme.typography.titleMedium)

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            itemsIndexed(fonts) { index, font ->
                val isSelected = selectedFontIndex == index
                
                Card(
                    onClick = { selectedFontIndex = index },
                    modifier = Modifier.width(140.dp).height(80.dp),
                    border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer 
                                         else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(Modifier.fillMaxSize().padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(
                            text = "Abc",
                            style = androidx.compose.ui.text.TextStyle(
                                fontFamily = androidx.compose.ui.text.font.FontFamily(font.typeface ?: Typeface.DEFAULT),
                                fontSize = 24.sp,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Text(
                            text = font.name, 
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = { onAddBlock(currentFont) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            enabled = inputText.isNotBlank(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(8.dp))
            Text("AGGIUNGI QUESTA SCRITTA")
        }
    }
}

// --- FASE 3: COMPOSITION ---

@Composable
fun CompositionView(bitmap: Bitmap, blocks: List<TextBlockV3>, selectedId: Long, onSelect: (Long) -> Unit, onUpdateBlocks: (List<TextBlockV3>) -> Unit) {
    var viewRect by remember { mutableStateOf(Rect.Zero) }
    
    // Riferimenti aggiornati per evitare "stale state" nei gesti
    val currentBlocks by rememberUpdatedState(blocks)
    val currentSelectedId by rememberUpdatedState(selectedId)
    val currentViewRect by rememberUpdatedState(viewRect)

    val compPaint = remember { 
        Paint().apply { 
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        } 
    }
    
    Box(Modifier.fillMaxSize().onGloballyPositioned { 
        val w = it.size.width.toFloat(); val h = it.size.height.toFloat()
        val bW = bitmap.width.toFloat(); val bH = bitmap.height.toFloat()
        val scale = minOf(w/bW, h/bH)
        val dW = bW * scale; val dH = bH * scale
        viewRect = Rect((w-dW)/2, (h-dH)/2, (w-dW)/2 + dW, (h-dH)/2 + dH)
    }, contentAlignment = Alignment.Center) {
        Image(bitmap.asImageBitmap(), null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        
        Canvas(modifier = Modifier.fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val hit = currentBlocks.findLast { b ->
                        val px = currentViewRect.center.x + (b.percentX * currentViewRect.width)
                        val py = currentViewRect.center.y + (b.percentY * currentViewRect.height)
                        (Offset(px, py) - offset).getDistance() < 100f
                    }
                    onSelect(hit?.id ?: -1L)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        // Se non c'è nulla di selezionato, prova a selezionare quello sotto il dito all'inizio del drag
                        val hit = currentBlocks.findLast { b ->
                            val px = currentViewRect.center.x + (b.percentX * currentViewRect.width)
                            val py = currentViewRect.center.y + (b.percentY * currentViewRect.height)
                            (Offset(px, py) - offset).getDistance() < 100f
                        }
                        if (hit != null) onSelect(hit.id)
                    },
                    onDrag = { change, dragAmount ->
                        if (currentSelectedId != -1L) {
                            change.consume()
                            onUpdateBlocks(currentBlocks.map { 
                                if (it.id == currentSelectedId) {
                                    it.copy(
                                        percentX = (it.percentX + dragAmount.x / currentViewRect.width).coerceIn(-0.5f, 0.5f),
                                        percentY = (it.percentY + dragAmount.y / currentViewRect.height).coerceIn(-0.5f, 0.5f)
                                    )
                                } else it
                            })
                        }
                    }
                )
            }
        ) {
            drawContext.canvas.nativeCanvas.apply {
                blocks.forEach { b ->
                    val px = viewRect.center.x + (b.percentX * viewRect.width)
                    val py = viewRect.center.y + (b.percentY * viewRect.height)
                    save()
                    rotate(b.rotation, px, py)
                    drawText(b.text, px, py, compPaint.apply {
                        typeface = b.font.typeface; textSize = b.fontSize * (viewRect.height / 1000f)
                        color = if (b.id == selectedId) Color.YELLOW else Color.WHITE
                    })
                    restore()
                }
            }
        }
        if (selectedId != -1L) {
            val s = blocks.find { it.id == selectedId }!!
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .background(ComposeColor.Black.copy(0.7f), RoundedCornerShape(8.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rotazione Antioraria (Icona specchiata)
                IconButton(onClick = { onUpdateBlocks(blocks.map { if(it.id==selectedId) it.copy(rotation=it.rotation-5) else it }) }) { 
                    Icon(Icons.Default.Refresh, null, tint = ComposeColor.White, modifier = Modifier.graphicsLayer(scaleX = -1f)) 
                }
                
                // Slider con range esteso: da 5f (piccolissimo) a 600f (molto grande)
                Slider(
                    value = s.fontSize, 
                    onValueChange = { fs -> onUpdateBlocks(blocks.map { if(it.id==selectedId) it.copy(fontSize=fs) else it }) }, 
                    valueRange = 5f..600f, 
                    modifier = Modifier.width(180.dp)
                )
                
                // Rotazione Oraria
                IconButton(onClick = { onUpdateBlocks(blocks.map { if(it.id==selectedId) it.copy(rotation=it.rotation+5) else it }) }) { 
                    Icon(Icons.Default.Refresh, null, tint = ComposeColor.White) 
                }
                
                Spacer(Modifier.width(8.dp))
                
                IconButton(onClick = { onUpdateBlocks(blocks.filter { it.id != selectedId }); onSelect(-1L) }) { 
                    Icon(Icons.Default.Delete, null, tint = ComposeColor.Red) 
                }
            }
        }
    }
}

// --- FASE 4: RENDERING ---

private suspend fun consolidateImage(source: Bitmap, rotation: Float, crop: Rect, container: IntSize): Bitmap? = withContext(Dispatchers.Default) {
    try {
        val matrix = Matrix().apply { postRotate(rotation) }
        val rotated = Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        val factor = maxOf(rotated.width.toFloat() / container.width, rotated.height.toFloat() / container.height)
        val offX = (container.width - rotated.width / factor) / 2f
        val offY = (container.height - rotated.height / factor) / 2f
        val left = ((crop.left - offX) * factor).toInt().coerceIn(0, rotated.width)
        val top = ((crop.top - offY) * factor).toInt().coerceIn(0, rotated.height)
        val w = ((crop.right - crop.left) * factor).toInt().coerceIn(1, rotated.width - left)
        val h = ((crop.bottom - crop.top) * factor).toInt().coerceIn(1, rotated.height - top)
        val res = Bitmap.createBitmap(rotated, left, top, w, h)
        if (rotated != source) rotated.recycle(); source.recycle()
        res
    } catch (e: OutOfMemoryError) { System.gc(); null }
}

private suspend fun renderFinal(source: Bitmap, blocks: List<TextBlockV3>, dither: Boolean): Bitmap? = withContext(Dispatchers.Default) {
    try {
        val base = source.copy(Bitmap.Config.ARGB_8888, true); val canvas = Canvas(base)
        blocks.forEach { b ->
            val px = (base.width/2f) + (b.percentX*base.width); val py = (base.height/2f) + (b.percentY*base.height)
            canvas.save(); canvas.rotate(b.rotation, px, py)
            canvas.drawText(b.text, px, py, Paint().apply { typeface=b.font.typeface; textSize=b.fontSize*(base.height/1000f); color=Color.WHITE; textAlign=Paint.Align.CENTER; isAntiAlias=true })
            canvas.restore()
        }
        if (dither) floydSteinberg(base) else base
    } catch (e: OutOfMemoryError) { System.gc(); null }
}

private fun floydSteinberg(source: Bitmap): Bitmap {
    val w = source.width; val h = source.height; val pix = IntArray(w * h)
    source.getPixels(pix, 0, w, 0, 0, w, h)
    for (i in pix.indices) { val p = pix[i]; pix[i] = (0.299 * ((p shr 16) and 0xff) + 0.587 * ((p shr 8) and 0xff) + 0.114 * (p and 0xff)).toInt() }
    for (y in 0 until h) for (x in 0 until w) {
        val idx = y*w+x; val old = pix[idx]; val new = if (old < 128) 0 else 255; pix[idx] = new; val err = old - new
        if (x+1 < w) pix[idx+1] += (err*7/16)
        if (x-1 >= 0 && y+1 < h) pix[(y+1)*w+x-1] += (err*3/16)
        if (y+1 < h) pix[(y+1)*w+x] += (err*5/16)
        if (x+1 < w && y+1 < h) pix[(y+1)*w+x+1] += (err*1/16)
    }
    for (i in pix.indices) { val g = pix[i].coerceIn(0, 255); pix[i] = Color.rgb(g, g, g) }
    source.setPixels(pix, 0, w, 0, 0, w, h); return source
}

// --- UTILS ---

private fun createTempPictureUri(context: Context): Uri {
    val tempDir = File(context.cacheDir, "camera").apply { if (!exists()) mkdirs() }
    return FileProvider.getUriForFile(context, "com.luigi.jewelprov3.fileprovider", File.createTempFile("cam_", ".jpg", tempDir))
}

private fun getCorrectOrientation(context: Context, uri: Uri): Int {
    return try {
        context.contentResolver.openInputStream(uri)?.use { 
            val exif = ExifInterface(it)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        } ?: 0
    } catch (e: Exception) { 0 }
}

private fun loadScaledBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        val orientation = getCorrectOrientation(context, uri)
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, options) }
        var sample = 1; while (options.outHeight/sample > 1600 || options.outWidth/sample > 1600) sample *= 2
        options.apply { inJustDecodeBounds = false; inSampleSize = sample; inMutable = true }
        val b = context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, options) }
        if (orientation != 0 && b != null) {
            val m = Matrix().apply { postRotate(orientation.toFloat()) }
            val rb = Bitmap.createBitmap(b, 0, 0, b.width, b.height, m, true)
            b.recycle(); rb
        } else b
    } catch (e: Exception) { null }
}

private fun shareBitmap(context: Context, bitmap: Bitmap) {
    try {
        val file = File(context.cacheDir, "result_laser.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "com.luigi.jewelprov3.fileprovider", file)
        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = "image/png"; putExtra(Intent.EXTRA_STREAM, uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }, "Condividi Risultato"))
    } catch (e: Exception) { }
}
