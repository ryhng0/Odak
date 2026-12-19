package com.example.ui.screens.coloring

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BorderOuter
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.random.Random

fun jigsawProgressKey(puzzleId: String, difficulty: JigsawDifficulty): String =
    "${puzzleId}_${difficulty.name}"

@Composable
fun JigsawGalleryView(
    puzzles: List<JigsawPuzzleDef>,
    selectedDifficulty: JigsawDifficulty,
    onSelectDifficulty: (JigsawDifficulty) -> Unit,
    placedByKey: SnapshotStateMap<String, Set<Int>>,
    onSelectPuzzle: (JigsawPuzzleDef) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val isTr = s.language == AppLanguage.TR
    var selectedCategory by remember { mutableStateOf(JigsawCategory.ALL) }

    val filteredPuzzles = remember(puzzles, selectedCategory) {
        if (selectedCategory == JigsawCategory.ALL) puzzles
        else puzzles.filter { selectedCategory in it.categories }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Difficulty / Piece Count Picker (12 / 24 / 50 / 80)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            JigsawDifficulty.entries.forEach { diff ->
                FilterChip(
                    selected = selectedDifficulty == diff,
                    onClick = { onSelectDifficulty(diff) },
                    label = {
                        Text(
                            text = "${diff.totalPieces} · ${if (isTr) diff.tagTr else diff.tagEn}",
                            fontWeight = if (selectedDifficulty == diff) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    modifier = Modifier.testTag("jigsaw_diff_${diff.totalPieces}")
                )
            }
        }

        // Category Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            JigsawCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = {
                        Text("${cat.emoji} ${if (isTr) cat.labelTr else cat.labelEn}")
                    },
                    modifier = Modifier.testTag("jigsaw_cat_${cat.name.lowercase()}")
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(top = 2.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("jigsaw_gallery_grid")
        ) {
            items(filteredPuzzles, key = { it.id }) { puzzle ->
                val pKey = jigsawProgressKey(puzzle.id, selectedDifficulty)
                val placedCount = placedByKey[pKey]?.size ?: 0
                val total = selectedDifficulty.totalPieces
                val completed = placedCount >= total
                val progress = (placedCount.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                val title = if (isTr) puzzle.titleTr else puzzle.titleEn

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        width = if (completed || placedCount > 0) 1.5.dp else 1.dp,
                        color = if (completed) MaterialTheme.colorScheme.primary
                        else if (placedCount > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    ),
                    tonalElevation = if (placedCount > 0) 2.dp else 0.dp,
                    onClick = { onSelectPuzzle(puzzle) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("jigsaw_card_${puzzle.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.92f)
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            Image(
                                painter = painterResource(id = puzzle.imageRes),
                                contentDescription = title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                color = if (completed) MaterialTheme.colorScheme.primary
                                else Color.Black.copy(alpha = 0.62f),
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.Extension,
                                        contentDescription = null,
                                        tint = if (completed) MaterialTheme.colorScheme.onPrimary else Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = if (completed) "$total/$total"
                                        else s.puzzlePiecesBadge(total),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (completed) MaterialTheme.colorScheme.onPrimary else Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${puzzle.emoji} $title",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (placedCount > 0 && !completed) {
                                    Text(
                                        text = "$placedCount/$total",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            if (placedCount > 0) {
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JigsawPlayView(
    puzzle: JigsawPuzzleDef,
    difficulty: JigsawDifficulty,
    placedPieces: Set<Int>,
    onPlacedPiecesChange: (Set<Int>) -> Unit,
    onBack: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val isTr = s.language == AppLanguage.TR
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val trayState = rememberLazyListState()

    val cols = difficulty.cols
    val rows = difficulty.rows
    val totalPieces = difficulty.totalPieces
    val boardKey = jigsawProgressKey(puzzle.id, difficulty)

    val bitmap = ImageBitmap.imageResource(id = puzzle.imageRes)
    val (cropOffset, cropSize) = remember(bitmap) {
        computeCenterCrop(bitmap, JIGSAW_BOARD_ASPECT)
    }

    // 0 -> Off, 1 -> Soft 24%, 2 -> Clear 48%
    var previewLevel by remember(boardKey) { mutableIntStateOf(1) }
    var edgesOnly by remember(boardKey) { mutableStateOf(false) }
    var showBoxLidDialog by remember(boardKey) { mutableStateOf(false) }
    var selectedPiece by remember(boardKey) { mutableStateOf<Int?>(null) }
    var hintPiece by remember(boardKey) { mutableStateOf<Int?>(null) }
    var showWrongSpot by remember(boardKey) { mutableStateOf(false) }
    var shuffleSeed by remember(boardKey) { mutableIntStateOf(puzzle.seed + difficulty.totalPieces) }
    var elapsedSeconds by remember(boardKey) { mutableIntStateOf(0) }
    var draggingPos by remember(boardKey) { mutableStateOf<Offset?>(null) }
    var lastSnappedPiece by remember(boardKey) { mutableStateOf<Int?>(null) }
    val snapFlash = remember { Animatable(0f) }

    val isCompleted = placedPieces.size >= totalPieces

    // Elapsed play timer
    LaunchedEffect(boardKey, isCompleted) {
        while (!isCompleted) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    LaunchedEffect(showWrongSpot) {
        if (showWrongSpot) {
            delay(1600)
            showWrongSpot = false
        }
    }

    val unplacedOrder = remember(boardKey, shuffleSeed, placedPieces, edgesOnly) {
        (0 until totalPieces)
            .filter { it !in placedPieces }
            .filter { idx ->
                if (!edgesOnly) true
                else isBorderPiece(idx / cols, idx % cols, rows, cols)
            }
            .shuffled(Random(shuffleSeed))
    }

    val pulseTransition = rememberInfiniteTransition(label = "jigsaw_hint_pulse")
    val hintPulse by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hint_alpha"
    )

    val gridStrokeColor = Color(0xFF4E433B).copy(alpha = 0.28f)
    val slotRecessFill = Color(0xFF3E332B).copy(alpha = 0.055f)
    val placedSeamColor = Color.White.copy(alpha = 0.36f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val title = if (isTr) puzzle.titleTr else puzzle.titleEn
    val formattedTimer = remember(elapsedSeconds) {
        "%02d:%02d".format(elapsedSeconds / 60, elapsedSeconds % 60)
    }

    fun snapInPiece(idx: Int) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        val next = placedPieces + idx
        onPlacedPiecesChange(next)
        lastSnappedPiece = idx
        selectedPiece = null
        draggingPos = null
        if (hintPiece == idx) hintPiece = null
        showWrongSpot = false
        scope.launch {
            snapFlash.snapTo(1f)
            snapFlash.animateTo(0f, animationSpec = tween(550))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header Bar with Back, Title, Timer, Counter & Close
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("jigsaw_back_gallery")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (isTr) "Galeriye dön" else "Back to gallery"
                    )
                }
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = "${puzzle.emoji} $title",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${if (isTr) difficulty.tagTr else difficulty.tagEn} • $formattedTimer",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Surface(
                    color = if (isCompleted) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = "${placedPieces.size}/$totalPieces",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isCompleted) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isTr) "Kapat" else "Close"
                    )
                }
            }
        }

        // Tactile Strategy & Aid Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = previewLevel > 0,
                onClick = { previewLevel = (previewLevel + 1) % 3 },
                leadingIcon = {
                    Icon(
                        imageVector = if (previewLevel > 0) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    val pct = when (previewLevel) {
                        1 -> " %25"
                        2 -> " %50"
                        else -> ""
                    }
                    Text("${s.puzzlePreviewBtn}$pct")
                },
                modifier = Modifier.testTag("jigsaw_toggle_preview")
            )
            FilterChip(
                selected = showBoxLidDialog,
                onClick = { showBoxLidDialog = true },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text(if (isTr) "Resmi Gör" else "Box Lid") },
                modifier = Modifier.testTag("jigsaw_box_lid_btn")
            )
            FilterChip(
                selected = edgesOnly,
                onClick = { edgesOnly = !edgesOnly },
                enabled = !isCompleted,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.BorderOuter,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text(if (isTr) "Kenarlar" else "Edges") },
                modifier = Modifier.testTag("jigsaw_edges_filter")
            )
            FilterChip(
                selected = hintPiece != null,
                onClick = {
                    if (!isCompleted) {
                        val allRemaining = (0 until totalPieces).filter { it !in placedPieces }
                        val target = selectedPiece?.takeIf { it !in placedPieces }
                            ?: unplacedOrder.firstOrNull()
                            ?: allRemaining.firstOrNull()
                        if (target != null) {
                            if (edgesOnly && !isBorderPiece(target / cols, target % cols, rows, cols)) {
                                edgesOnly = false
                            }
                            selectedPiece = target
                            hintPiece = target
                            showWrongSpot = false
                            val trayIdx = unplacedOrder.indexOf(target)
                            if (trayIdx >= 0) {
                                scope.launch { trayState.animateScrollToItem(trayIdx) }
                            }
                        }
                    }
                },
                enabled = !isCompleted,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text(s.puzzleHintBtn) },
                modifier = Modifier.testTag("jigsaw_hint_btn")
            )
            FilterChip(
                selected = false,
                onClick = {
                    shuffleSeed = Random.nextInt(1, 1_000_000)
                    showWrongSpot = false
                },
                enabled = !isCompleted,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text(s.puzzleShuffleBtn) },
                modifier = Modifier.testTag("jigsaw_shuffle_btn")
            )
            FilterChip(
                selected = false,
                onClick = {
                    onPlacedPiecesChange(emptySet())
                    selectedPiece = null
                    hintPiece = null
                    draggingPos = null
                    showWrongSpot = false
                    elapsedSeconds = 0
                    shuffleSeed = Random.nextInt(1, 1_000_000)
                },
                enabled = placedPieces.isNotEmpty(),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text(s.puzzleResetBtn) },
                modifier = Modifier.testTag("jigsaw_reset_btn")
            )
        }

        // Framed Tactile Wooden / Felt Puzzle Mat Board
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val availW = maxWidth
            val availH = maxHeight
            val boardW = if (availW / JIGSAW_BOARD_ASPECT <= availH) availW else availH * JIGSAW_BOARD_ASPECT
            val boardH = boardW / JIGSAW_BOARD_ASPECT

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFEFEAE2), // warm natural felt/mat surface
                border = BorderStroke(
                    width = if (isCompleted) 2.5.dp else 2.dp,
                    color = if (isCompleted) primaryColor else Color(0xFFBBA992)
                ),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .width(boardW)
                    .height(boardH)
                    .testTag("jigsaw_board")
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(boardKey, selectedPiece, placedPieces) {
                            detectTapGestures { offset ->
                                if (isCompleted) return@detectTapGestures
                                val c = ((offset.x / size.width) * cols).toInt().coerceIn(0, cols - 1)
                                val r = ((offset.y / size.height) * rows).toInt().coerceIn(0, rows - 1)
                                val tappedIdx = r * cols + c
                                val chosen = selectedPiece ?: return@detectTapGestures
                                if (tappedIdx in placedPieces) return@detectTapGestures
                                if (chosen == tappedIdx) {
                                    snapInPiece(tappedIdx)
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showWrongSpot = true
                                }
                            }
                        }
                        .pointerInput(boardKey, selectedPiece, placedPieces) {
                            detectDragGestures(
                                onDragStart = { start ->
                                    if (!isCompleted && selectedPiece != null) {
                                        draggingPos = start
                                    }
                                },
                                onDrag = { change, _ ->
                                    if (!isCompleted && selectedPiece != null) {
                                        change.consume()
                                        draggingPos = change.position
                                    }
                                },
                                onDragEnd = {
                                    val chosen = selectedPiece
                                    val drop = draggingPos
                                    if (!isCompleted && chosen != null && drop != null) {
                                        val cellW = size.width.toFloat() / cols
                                        val cellH = size.height.toFloat() / rows
                                        val targetR = chosen / cols
                                        val targetC = chosen % cols
                                        val targetCx = (targetC + 0.5f) * cellW
                                        val targetCy = (targetR + 0.5f) * cellH
                                        val dist = hypot(drop.x - targetCx, drop.y - targetCy)
                                        val snapThreshold = maxOf(cellW, cellH) * 0.78f
                                        if (dist <= snapThreshold) {
                                            snapInPiece(chosen)
                                        } else {
                                            draggingPos = null
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            showWrongSpot = true
                                        }
                                    } else {
                                        draggingPos = null
                                    }
                                },
                                onDragCancel = { draggingPos = null }
                            )
                        }
                ) {
                    val cellW = size.width / cols
                    val cellH = size.height / rows

                    // Ghost reference artwork matching previewLevel (0, 24%, 48%)
                    val ghostAlpha = when (previewLevel) {
                        1 -> 0.24f
                        2 -> 0.48f
                        else -> 0f
                    }
                    if (ghostAlpha > 0f && !isCompleted) {
                        drawImage(
                            image = bitmap,
                            srcOffset = cropOffset,
                            srcSize = cropSize,
                            dstOffset = IntOffset.Zero,
                            dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                            alpha = ghostAlpha
                        )
                    }

                    // Recessed die-cut empty slots
                    if (!isCompleted) {
                        for (r in 0 until rows) {
                            for (c in 0 until cols) {
                                val idx = r * cols + c
                                if (idx !in placedPieces) {
                                    val seams = pieceSeamsFor(puzzle.seed, r, c, rows, cols)
                                    val slotPath = buildJigsawPiecePath(
                                        x = c * cellW,
                                        y = r * cellH,
                                        w = cellW,
                                        h = cellH,
                                        seams = seams
                                    )
                                    drawPath(path = slotPath, color = slotRecessFill)
                                    drawPath(
                                        path = slotPath,
                                        color = gridStrokeColor,
                                        style = Stroke(width = 1.25f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                }
                            }
                        }
                    }

                    // Locked-in physical cardboard pieces with bevel lighting
                    for (idx in placedPieces) {
                        val r = idx / cols
                        val c = idx % cols
                        drawJigsawPieceSlice(
                            bitmap = bitmap,
                            seed = puzzle.seed,
                            cols = cols,
                            rows = rows,
                            row = r,
                            col = c,
                            dstX = c * cellW,
                            dstY = r * cellH,
                            cellW = cellW,
                            cellH = cellH,
                            cropOffset = cropOffset,
                            cropSize = cropSize,
                            strokeColor = if (isCompleted) Color.White.copy(alpha = 0.12f) else placedSeamColor,
                            strokeWidth = if (isCompleted) 0.7f else 1.4f,
                            drawShadow = false,
                            drawThickness = false,
                            drawBevel = !isCompleted
                        )
                    }

                    // Celebratory snap-in glow flash on the just-placed piece
                    val snapped = lastSnappedPiece
                    if (snapped != null && snapFlash.value > 0.01f) {
                        val sr = snapped / cols
                        val sc = snapped % cols
                        val snapPath = buildJigsawPiecePath(
                            x = sc * cellW,
                            y = sr * cellH,
                            w = cellW,
                            h = cellH,
                            seams = pieceSeamsFor(puzzle.seed, sr, sc, rows, cols)
                        )
                        drawPath(
                            path = snapPath,
                            color = Color(0xFFFFD54F).copy(alpha = snapFlash.value * 0.45f)
                        )
                        drawPath(
                            path = snapPath,
                            color = Color.White.copy(alpha = snapFlash.value * 0.9f),
                            style = Stroke(width = 3.5f)
                        )
                    }

                    // Pulsing target highlight for Hint
                    val hIdx = hintPiece
                    if (hIdx != null && hIdx !in placedPieces) {
                        val hr = hIdx / cols
                        val hc = hIdx % cols
                        val hintPath = buildJigsawPiecePath(
                            x = hc * cellW,
                            y = hr * cellH,
                            w = cellW,
                            h = cellH,
                            seams = pieceSeamsFor(puzzle.seed, hr, hc, rows, cols)
                        )
                        drawPath(
                            path = hintPath,
                            color = primaryColor.copy(alpha = hintPulse * 0.28f)
                        )
                        drawPath(
                            path = hintPath,
                            color = primaryColor.copy(alpha = hintPulse),
                            style = Stroke(width = 4.2f)
                        )
                    }

                    // Floating realistic dragged piece under finger with raised shadow + cardboard rim
                    val chosen = selectedPiece
                    val dPos = draggingPos
                    if (chosen != null && dPos != null && !isCompleted) {
                        val r = chosen / cols
                        val c = chosen % cols
                        drawJigsawPieceSlice(
                            bitmap = bitmap,
                            seed = puzzle.seed,
                            cols = cols,
                            rows = rows,
                            row = r,
                            col = c,
                            dstX = dPos.x - cellW / 2f,
                            dstY = dPos.y - cellH / 2f,
                            cellW = cellW,
                            cellH = cellH,
                            cropOffset = cropOffset,
                            cropSize = cropSize,
                            strokeColor = Color.White.copy(alpha = 0.85f),
                            strokeWidth = 2.0f,
                            drawShadow = true,
                            drawThickness = true,
                            drawBevel = true,
                            shadowOffset = Offset(7f, 11f)
                        )
                    }
                }
            }
        }

        // Completion Banner OR Tactile Piece Tray
        if (isCompleted) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("jigsaw_completed_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.puzzleCompletedTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (isTr) "$totalPieces parçayı $formattedTimer sürede tamamladın!"
                            else "Completed all $totalPieces pieces in $formattedTimer!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        } else {
            val helperText = when {
                showWrongSpot -> s.puzzleWrongSpot
                selectedPiece != null -> {
                    val idx = selectedPiece!!
                    val r = (idx / cols) + 1
                    if (isTr) "Parçayı tahtada sürükle veya yerine dokun (~$r. satır)"
                    else "Drag onto the board or tap its spot (~Row $r)"
                }
                edgesOnly -> if (isTr) "Sadece düz kenar parçaları gösteriliyor (${unplacedOrder.size})"
                else "Showing border edge pieces only (${unplacedOrder.size})"
                else -> s.puzzleSelectHint
            }
            val helperColor by animateColorAsState(
                targetValue = if (showWrongSpot) MaterialTheme.colorScheme.error
                else if (selectedPiece != null) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                label = "jigsaw_helper_color"
            )
            Text(
                text = helperText,
                style = MaterialTheme.typography.labelSmall,
                color = helperColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Raised Felt Piece Tray with 3D cardboard pieces
            Surface(
                color = Color(0xFFE7E0D5),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFFCBBBA5)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
            ) {
                if (unplacedOrder.isEmpty() && edgesOnly) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { edgesOnly = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isTr) "Tüm kenar parçaları bitti! Diğerlerini görmek için dokun."
                            else "All edge pieces placed! Tap to view inner pieces.",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF4E433B),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    LazyRow(
                        state = trayState,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("jigsaw_piece_tray")
                    ) {
                        items(unplacedOrder, key = { it }) { pieceIdx ->
                            val isSelected = selectedPiece == pieceIdx
                            val r = pieceIdx / cols
                            val c = pieceIdx % cols
                            JigsawTrayPieceTile(
                                bitmap = bitmap,
                                seed = puzzle.seed,
                                cols = cols,
                                rows = rows,
                                row = r,
                                col = c,
                                cropOffset = cropOffset,
                                cropSize = cropSize,
                                selected = isSelected,
                                onClick = {
                                    selectedPiece = if (isSelected) null else pieceIdx
                                    draggingPos = null
                                    if (hintPiece != null && hintPiece != selectedPiece) {
                                        hintPiece = null
                                    }
                                    showWrongSpot = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Reference Box Lid Full Image Dialog
    if (showBoxLidDialog) {
        AlertDialog(
            onDismissRequest = { showBoxLidDialog = false },
            title = { Text("${puzzle.emoji} $title") },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(JIGSAW_BOARD_ASPECT)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Image(
                        painter = painterResource(id = puzzle.imageRes),
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showBoxLidDialog = false }) {
                    Text(if (isTr) "Kapat" else "Close")
                }
            }
        )
    }
}

@Composable
private fun JigsawTrayPieceTile(
    bitmap: ImageBitmap,
    seed: Int,
    cols: Int,
    rows: Int,
    row: Int,
    col: Int,
    cropOffset: IntOffset,
    cropSize: IntSize,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary
    else Color.Transparent
    val bgColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.68f)
    else Color(0xFFF6F2EB).copy(alpha = 0.65f)

    // True piece aspect ratio on the board
    val pieceAspect = (JIGSAW_BOARD_ASPECT * rows.toFloat()) / cols.toFloat()

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (selected) 2.2.dp else 1.dp, borderColor),
        shadowElevation = if (selected) 4.dp else 0.dp,
        modifier = Modifier
            .width(78.dp)
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .testTag("jigsaw_tray_piece_${row}_${col}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val maxCoreW = size.width / 1.48f
                val maxCoreH = size.height / 1.48f
                val coreW: Float
                val coreH: Float
                if (maxCoreW / pieceAspect <= maxCoreH) {
                    coreW = maxCoreW
                    coreH = maxCoreW / pieceAspect
                } else {
                    coreH = maxCoreH
                    coreW = maxCoreH * pieceAspect
                }
                val dstX = (size.width - coreW) / 2f
                val dstY = (size.height - coreH) / 2f
                drawJigsawPieceSlice(
                    bitmap = bitmap,
                    seed = seed,
                    cols = cols,
                    rows = rows,
                    row = row,
                    col = col,
                    dstX = dstX,
                    dstY = dstY,
                    cellW = coreW,
                    cellH = coreH,
                    cropOffset = cropOffset,
                    cropSize = cropSize,
                    strokeColor = Color(0xFF2B221C).copy(alpha = 0.55f),
                    strokeWidth = 1.4f,
                    drawShadow = true,
                    drawThickness = true,
                    drawBevel = true,
                    shadowOffset = if (selected) Offset(4f, 6f) else Offset(2.5f, 3.8f)
                )
            }
        }
    }
}
