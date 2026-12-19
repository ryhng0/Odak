package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.screens.coloring.ColoringCategory
import com.example.ui.screens.coloring.ColoringPalette
import com.example.ui.screens.coloring.ColoringTemplate
import com.example.ui.screens.coloring.FreehandStroke
import com.example.ui.screens.coloring.JigsawDifficulty
import com.example.ui.screens.coloring.JigsawGalleryView
import com.example.ui.screens.coloring.JigsawPlayView
import com.example.ui.screens.coloring.JigsawPuzzleDef
import com.example.ui.screens.coloring.buildAllColoringTemplates
import com.example.ui.screens.coloring.buildAllJigsawPuzzles
import com.example.ui.screens.coloring.drawColoringTemplate
import com.example.ui.screens.coloring.findTappedRegion
import com.example.ui.screens.coloring.jigsawProgressKey

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColoringStudioSheet(
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val allTemplates = remember { buildAllColoringTemplates() }
    val allPuzzles = remember { buildAllJigsawPuzzles() }

    var studioTab by remember { mutableIntStateOf(0) } // 0 = Coloring, 1 = Jigsaw Puzzles
    var selectedCategory by remember { mutableStateOf(ColoringCategory.ALL) }
    var selectedDifficulty by remember { mutableStateOf(JigsawDifficulty.CLASSIC_50) }
    var activeTemplate by remember { mutableStateOf<ColoringTemplate?>(null) }
    var activePuzzle by remember { mutableStateOf<JigsawPuzzleDef?>(null) }
    var selectedColor by remember { mutableStateOf(ColoringPalette[0]) }
    var brushMode by remember { mutableStateOf(false) }
    var brushWidthRatio by remember { mutableFloatStateOf(0.026f) }

    val fillsByTemplate = remember { mutableStateMapOf<String, Map<String, Color>>() }
    val strokesByTemplate = remember { mutableStateMapOf<String, List<FreehandStroke>>() }
    val undoStackByTemplate = remember { mutableStateMapOf<String, List<Pair<String, Color?>>>() }
    val placedByPuzzle = remember { mutableStateMapOf<String, Set<Int>>() }
    val currentDragPoints = remember { mutableStateListOf<Offset>() }

    val filteredTemplates = remember(allTemplates, selectedCategory) {
        if (selectedCategory == ColoringCategory.ALL) allTemplates
        else allTemplates.filter { it.category == selectedCategory }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        val viewKey = Triple(studioTab, activeTemplate?.id, activePuzzle?.id)
        AnimatedContent(
            targetState = viewKey,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "coloring_studio_view",
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
        ) { (tab, templateId, puzzleId) ->
            val currentTemplate = remember(templateId) {
                allTemplates.firstOrNull { it.id == templateId }
            }
            val currentPuzzle = remember(puzzleId) {
                allPuzzles.firstOrNull { it.id == puzzleId }
            }

            if (currentPuzzle != null) {
                // ── FOCUSED REALISTIC JIGSAW PUZZLE VIEW ────────────────────────────
                val pKey = jigsawProgressKey(currentPuzzle.id, selectedDifficulty)
                JigsawPlayView(
                    puzzle = currentPuzzle,
                    difficulty = selectedDifficulty,
                    placedPieces = placedByPuzzle[pKey] ?: emptySet(),
                    onPlacedPiecesChange = { next ->
                        placedByPuzzle[pKey] = next
                    },
                    onBack = { activePuzzle = null },
                    onClose = onDismiss
                )
            } else if (currentTemplate == null) {
                // ── NEAT GALLERY VIEW (74 coloring drawings + 10 50-piece puzzles) ───
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (tab == 0) s.titleColoring else s.studioTabPuzzles,
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(50.dp)
                                ) {
                                    Text(
                                        text = if (tab == 0) {
                                            if (s.language == AppLanguage.TR) "${filteredTemplates.size} çizim"
                                            else "${filteredTemplates.size} drawings"
                                        } else {
                                            if (s.language == AppLanguage.TR) "${allPuzzles.size} yapboz"
                                            else "${allPuzzles.size} puzzles"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (tab == 0) s.coloringSubtitle
                                else if (s.language == AppLanguage.TR) "12, 24, 50 veya 80 parçalı yapboz seç ve tamamla"
                                else "Pick a 12, 24, 50, or 80-piece jigsaw puzzle",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = if (s.language == AppLanguage.TR) "Kapat" else "Close"
                            )
                        }
                    }

                    // Segmented Tab Toggle: Boyama (74) / Yapboz (10)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(
                                0 to "🎨 ${s.studioTabColoring} (${allTemplates.size})",
                                1 to "🧩 ${s.studioTabPuzzles} (${allPuzzles.size})"
                            ).forEach { (idx, label) ->
                                val selected = studioTab == idx
                                Surface(
                                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = RoundedCornerShape(50.dp),
                                    onClick = { studioTab = idx },
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag(if (idx == 0) "studio_tab_coloring" else "studio_tab_puzzles")
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (tab == 0) {
                        // Category Filter Chips (includes new Hard / Zor category!)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ColoringCategory.entries.forEach { category ->
                                FilterChip(
                                    selected = selectedCategory == category,
                                    onClick = { selectedCategory = category },
                                    label = {
                                        Text(
                                            text = "${category.emoji} ${if (s.language == AppLanguage.TR) category.labelTr else category.labelEn}"
                                        )
                                    },
                                    modifier = Modifier.testTag("coloring_cat_${category.name.lowercase()}")
                                )
                            }
                        }

                        // Crisp Adaptive Preview Grid
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 102.dp),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .testTag("coloring_gallery_grid")
                        ) {
                            items(filteredTemplates, key = { it.id }) { tpl ->
                                val fills = fillsByTemplate[tpl.id] ?: emptyMap()
                                val hasProgress = fills.isNotEmpty() || !strokesByTemplate[tpl.id].isNullOrEmpty()
                                ColoringGalleryCard(
                                    template = tpl,
                                    fills = fills,
                                    strokes = strokesByTemplate[tpl.id] ?: emptyList(),
                                    title = if (s.language == AppLanguage.TR) tpl.titleTr else tpl.titleEn,
                                    hasProgress = hasProgress,
                                    onClick = {
                                        currentDragPoints.clear()
                                        activeTemplate = tpl
                                    }
                                )
                            }
                        }
                    } else {
                        JigsawGalleryView(
                            puzzles = allPuzzles,
                            selectedDifficulty = selectedDifficulty,
                            onSelectDifficulty = { selectedDifficulty = it },
                            placedByKey = placedByPuzzle,
                            onSelectPuzzle = { puzzle -> activePuzzle = puzzle },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                // ── FOCUSED COLORING CANVAS VIEW ──────────────────────────────────────
                val currentFills = fillsByTemplate[currentTemplate.id] ?: emptyMap()
                val currentStrokes = strokesByTemplate[currentTemplate.id] ?: emptyList()
                val currentUndo = undoStackByTemplate[currentTemplate.id] ?: emptyList()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp)
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header with Back to Gallery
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
                                onClick = {
                                    currentDragPoints.clear()
                                    activeTemplate = null
                                },
                                modifier = Modifier.testTag("coloring_back_gallery")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = if (s.language == AppLanguage.TR) "Galeriye dön" else "Back to gallery"
                                )
                            }
                            Text(
                                text = "${currentTemplate.emoji} ${if (s.language == AppLanguage.TR) currentTemplate.titleTr else currentTemplate.titleEn}",
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = if (s.language == AppLanguage.TR) "Kapat" else "Close"
                            )
                        }
                    }

                    // Mode Switcher & Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !brushMode,
                                onClick = { brushMode = false },
                                leadingIcon = {
                                    Icon(Icons.Rounded.FormatColorFill, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text(s.coloringModeFill) },
                                modifier = Modifier.testTag("coloring_mode_fill")
                            )
                            FilterChip(
                                selected = brushMode,
                                onClick = { brushMode = true },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Brush, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text(s.coloringModeDraw) },
                                modifier = Modifier.testTag("coloring_mode_brush")
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = {
                                    if (brushMode && currentStrokes.isNotEmpty()) {
                                        strokesByTemplate[currentTemplate.id] = currentStrokes.dropLast(1)
                                    } else if (currentUndo.isNotEmpty()) {
                                        val (regId, prev) = currentUndo.last()
                                        undoStackByTemplate[currentTemplate.id] = currentUndo.dropLast(1)
                                        val updated = currentFills.toMutableMap()
                                        if (prev == null) updated.remove(regId) else updated[regId] = prev
                                        fillsByTemplate[currentTemplate.id] = updated
                                    }
                                },
                                enabled = (brushMode && currentStrokes.isNotEmpty()) || (!brushMode && currentUndo.isNotEmpty())
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = s.coloringUndo, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.coloringUndo)
                            }
                            IconButton(
                                onClick = {
                                    fillsByTemplate[currentTemplate.id] = emptyMap()
                                    strokesByTemplate[currentTemplate.id] = emptyList()
                                    undoStackByTemplate[currentTemplate.id] = emptyList()
                                }
                            ) {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = s.coloringClear)
                            }
                        }
                    }

                    // Optional brush size pills when Brush mode is active
                    if (brushMode) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (s.language == AppLanguage.TR) "Kalem:" else "Size:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            listOf(0.016f to 8.dp, 0.028f to 14.dp, 0.048f to 22.dp).forEach { (ratio, dotSize) ->
                                val active = brushWidthRatio == ratio
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .background(
                                            if (active) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceContainer
                                        )
                                        .clickable { brushWidthRatio = ratio }
                                        .size(36.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(dotSize)
                                            .clip(CircleShape)
                                            .background(selectedColor)
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                    )
                                }
                            }
                        }
                    }

                    // Crisp Centered Square Canvas
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .testTag("coloring_canvas")
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(currentTemplate.id, selectedColor, brushMode) {
                                    if (!brushMode) {
                                        detectTapGestures { offset ->
                                            val hit = findTappedRegion(
                                                template = currentTemplate,
                                                tapX = offset.x,
                                                tapY = offset.y,
                                                width = size.width.toFloat(),
                                                height = size.height.toFloat()
                                            )
                                            if (hit != null) {
                                                val map = (fillsByTemplate[currentTemplate.id] ?: emptyMap()).toMutableMap()
                                                val undo = (undoStackByTemplate[currentTemplate.id] ?: emptyList()).toMutableList()
                                                undo.add(hit.id to map[hit.id])
                                                undoStackByTemplate[currentTemplate.id] = undo
                                                map[hit.id] = selectedColor
                                                fillsByTemplate[currentTemplate.id] = map
                                            }
                                        }
                                    }
                                }
                                .pointerInput(currentTemplate.id, selectedColor, brushMode, brushWidthRatio) {
                                    if (brushMode) {
                                        detectDragGestures(
                                            onDragStart = { start ->
                                                currentDragPoints.clear()
                                                currentDragPoints.add(
                                                    Offset(
                                                        (start.x / size.width).coerceIn(0f, 1f),
                                                        (start.y / size.height).coerceIn(0f, 1f)
                                                    )
                                                )
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                currentDragPoints.add(
                                                    Offset(
                                                        (change.position.x / size.width).coerceIn(0f, 1f),
                                                        (change.position.y / size.height).coerceIn(0f, 1f)
                                                    )
                                                )
                                            },
                                            onDragEnd = {
                                                if (currentDragPoints.size > 1) {
                                                    val next = (strokesByTemplate[currentTemplate.id] ?: emptyList()) +
                                                        FreehandStroke(
                                                            points = currentDragPoints.toList(),
                                                            color = selectedColor,
                                                            widthRatio = brushWidthRatio
                                                        )
                                                    strokesByTemplate[currentTemplate.id] = next
                                                }
                                                currentDragPoints.clear()
                                            },
                                            onDragCancel = {
                                                currentDragPoints.clear()
                                            }
                                        )
                                    }
                                }
                        ) {
                            drawColoringTemplate(
                                template = currentTemplate,
                                fills = currentFills,
                                strokes = currentStrokes,
                                activeStrokePoints = currentDragPoints,
                                activeStrokeColor = selectedColor,
                                activeStrokeWidthRatio = brushWidthRatio,
                                isThumbnail = false
                            )
                        }
                    }

                    Text(
                        text = if (brushMode) s.coloringHintDraw else s.coloringHintFill,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    // 16-Color Botanical & Pastel Palette
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ColoringPalette.forEach { color ->
                            val active = selectedColor == color
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { selectedColor = color },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (active) 38.dp else 30.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(
                                            width = if (active) 3.dp else 1.5.dp,
                                            color = if (active) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outlineVariant,
                                            shape = CircleShape
                                        )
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
private fun ColoringGalleryCard(
    template: ColoringTemplate,
    fills: Map<String, Color>,
    strokes: List<FreehandStroke>,
    title: String,
    hasProgress: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (hasProgress) 1.5.dp else 1.dp,
            color = if (hasProgress) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        ),
        tonalElevation = if (hasProgress) 2.dp else 0.dp,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("coloring_tpl_${template.id}")
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawColoringTemplate(
                        template = template,
                        fills = fills,
                        strokes = strokes,
                        isThumbnail = true
                    )
                }
                if (hasProgress) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .border(1.dp, Color.White, CircleShape)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
