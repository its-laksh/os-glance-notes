package com.patil.myapplication.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.patil.myapplication.model.GlanceAppState
import com.patil.myapplication.model.NoteItem
import com.patil.myapplication.model.NoteWall
import com.patil.myapplication.ui.components.*
import com.patil.myapplication.ui.theme.AttractiveFontFamily
import com.patil.myapplication.ui.theme.LocalGlanceColors
import com.patil.myapplication.ui.theme.LovelaceFontFamily
import kotlin.math.roundToInt

@Composable
fun MainEditorScreen(
    appState: GlanceAppState,
    isApplyingWallpaper: Boolean,
    snackbarHostState: SnackbarHostState,
    onSelectWall: (String) -> Unit,
    onCreateWall: (String) -> Unit,
    onRenameWall: (String, String) -> Unit,
    onDeleteWall: (String) -> Unit,
    onAddNote: () -> String,
    onUpdateNoteText: (String, String) -> Unit,
    onToggleNoteDone: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onMoveNote: (Int, Int) -> Unit,
    onOpenCustomizer: () -> Unit,
    onQuickPickPhoto: () -> Unit,
    onOpenAllWalls: () -> Unit,
    onOpenSettings: () -> Unit,
    onApplyWallpaper: () -> Unit
) {
    val colors = LocalGlanceColors.current
    val activeWall = appState.activeWall ?: return
    val focusManager = LocalFocusManager.current

    var newlyAddedNoteId by remember { mutableStateOf<String?>(null) }
    var focusedNoteId by remember { mutableStateOf<String?>(null) }
    var showNewWallDialog by remember { mutableStateOf(false) }
    var wallForMenu by remember { mutableStateOf<NoteWall?>(null) }
    var wallToRename by remember { mutableStateOf<NoteWall?>(null) }

    // Drag-to-reorder state
    var draggedNoteId by remember { mutableStateOf<String?>(null) }
    var dragDeltaY by remember { mutableFloatStateOf(0f) }
    val itemStepPx = with(LocalDensity.current) { 58.dp.toPx() }

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlanceLogoMark(size = 30.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "O's glance notes",
                    color = colors.inkPrimary,
                    fontFamily = LovelaceFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onQuickPickPhoto) {
                    PhotoGalleryIcon(tint = colors.inkPrimary)
                }
                IconButton(onClick = onOpenCustomizer) {
                    PaletteOutlineIcon(tint = colors.inkPrimary)
                }
                IconButton(onClick = onOpenAllWalls) {
                    WallsGridIcon(tint = colors.inkPrimary)
                }
                IconButton(onClick = onOpenSettings) {
                    SettingsGearIcon(tint = colors.inkPrimary)
                }
            }
        },
        bottomBar = {
            ApplyBottomBar(
                wall = activeWall,
                targetLabel = appState.defaultTarget.label.lowercase(),
                isApplying = isApplyingWallpaper,
                onPreviewClick = onOpenCustomizer,
                onApplyClick = {
                    focusManager.clearFocus()
                    onApplyWallpaper()
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Editorial Wall Tabs Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                appState.walls.forEach { wall ->
                    val isSelected = wall.id == activeWall.id
                    Box {
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .combinedClickable(
                                    onClick = {
                                        focusManager.clearFocus()
                                        onSelectWall(wall.id)
                                    },
                                    onLongClick = { wallForMenu = wall }
                                )
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = wall.name,
                                fontFamily = AttractiveFontFamily,
                                fontSize = 25.sp,
                                color = if (isSelected) colors.inkPrimary else colors.inkMuted,
                                fontWeight = if (isSelected) FontWeight.Normal else FontWeight.Light
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .width(if (isSelected) 34.dp else 0.dp)
                                    .height(2.dp)
                                    .background(colors.accent, CircleShape)
                            )
                        }

                        DropdownMenu(
                            expanded = wallForMenu?.id == wall.id,
                            onDismissRequest = { wallForMenu = null }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Rename wall") },
                                onClick = {
                                    wallToRename = wall
                                    wallForMenu = null
                                }
                            )
                            if (appState.walls.size > 1) {
                                DropdownMenuItem(
                                    text = { Text("Delete wall", color = colors.accent) },
                                    onClick = {
                                        onDeleteWall(wall.id)
                                        wallForMenu = null
                                    }
                                )
                            }
                        }
                    }
                }

                // + Add Wall Circle Button
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(1.dp, colors.outline, CircleShape)
                        .background(colors.surface.copy(alpha = 0.6f))
                        .clickable { showNewWallDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    AddPlusIcon(
                        tint = colors.inkSecondary,
                        size = 18.dp
                    )
                }
            }

            // Meta & Gesture Hint Row
            val totalCount = activeWall.notes.size
            val doneCount = activeWall.notes.count { it.isDone }
            val countSummary = buildString {
                append("$totalCount ${if (totalCount == 1) "note" else "notes"}")
                if (doneCount > 0) append(" · $doneCount done")
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = countSummary,
                    color = colors.inkSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = "Tap to edit · swipe ← to delete",
                    color = colors.inkMuted,
                    fontSize = 12.sp
                )
            }

            // Notes Checklist
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(
                    items = activeWall.notes,
                    key = { _, item -> item.id }
                ) { index, note ->
                    val isDragging = draggedNoteId == note.id
                    val currentIndex by rememberUpdatedState(index)
                    val notesList by rememberUpdatedState(activeWall.notes)

                    NoteChecklistRow(
                        note = note,
                        isFocused = focusedNoteId == note.id,
                        shouldAutoFocus = newlyAddedNoteId == note.id,
                        isDragging = isDragging,
                        dragOffsetY = if (isDragging) dragDeltaY else 0f,
                        onFocusConsumed = {
                            if (newlyAddedNoteId == note.id) newlyAddedNoteId = null
                        },
                        onFocusChange = { focused ->
                            focusedNoteId = if (focused) note.id else if (focusedNoteId == note.id) null else focusedNoteId
                        },
                        onToggleDone = { onToggleNoteDone(note.id) },
                        onTextChange = { onUpdateNoteText(note.id, it) },
                        onDelete = { onDeleteNote(note.id) },
                        onSubmitNext = {
                            val newId = onAddNote()
                            newlyAddedNoteId = newId
                        },
                        onDragStart = {
                            draggedNoteId = note.id
                            dragDeltaY = 0f
                        },
                        onDragDelta = { deltaY ->
                            dragDeltaY += deltaY
                            val idx = notesList.indexOfFirst { it.id == note.id }
                            if (idx != -1) {
                                if (dragDeltaY > itemStepPx * 0.65f && idx < notesList.lastIndex) {
                                    onMoveNote(idx, idx + 1)
                                    dragDeltaY -= itemStepPx
                                } else if (dragDeltaY < -itemStepPx * 0.65f && idx > 0) {
                                    onMoveNote(idx, idx - 1)
                                    dragDeltaY += itemStepPx
                                }
                            }
                        },
                        onDragEnd = {
                            draggedNoteId = null
                            dragDeltaY = 0f
                        }
                    )
                }

                // Inline "Add a note" button
                item(key = "add_note_row") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                val id = onAddNote()
                                newlyAddedNoteId = id
                            }
                            .padding(horizontal = 32.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(colors.inkPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            AddPlusIcon(
                                tint = colors.background,
                                size = 15.dp
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = "Add a note",
                            color = colors.inkSecondary,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }

    if (showNewWallDialog) {
        WallNameDialog(
            title = "New Wall",
            initialName = "",
            confirmLabel = "Create",
            onDismiss = { showNewWallDialog = false },
            onConfirm = { name ->
                onCreateWall(name)
                showNewWallDialog = false
            }
        )
    }

    wallToRename?.let { targetWall ->
        WallNameDialog(
            title = "Rename Wall",
            initialName = targetWall.name,
            confirmLabel = "Save",
            onDismiss = { wallToRename = null },
            onConfirm = { name ->
                onRenameWall(targetWall.id, name)
                wallToRename = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteChecklistRow(
    note: NoteItem,
    isFocused: Boolean,
    shouldAutoFocus: Boolean,
    isDragging: Boolean,
    dragOffsetY: Float,
    onFocusConsumed: () -> Unit,
    onFocusChange: (Boolean) -> Unit,
    onToggleDone: () -> Unit,
    onTextChange: (String) -> Unit,
    onDelete: () -> Unit,
    onSubmitNext: () -> Unit,
    onDragStart: () -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val colors = LocalGlanceColors.current
    val haptic = LocalHapticFeedback.current
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(shouldAutoFocus) {
        if (shouldAutoFocus) {
            focusRequester.requestFocus()
            onFocusConsumed()
        }
    }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        }
    )

    val rowElevation by animateDpAsState(
        targetValue = if (isDragging) 8.dp else 0.dp,
        label = "drag_elevation"
    )

    val containerModifier = Modifier
        .fillMaxWidth()
        .zIndex(if (isDragging) 1f else 0f)
        .offset { IntOffset(0, dragOffsetY.roundToInt()) }
        .shadow(rowElevation, RoundedCornerShape(16.dp))

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = !isDragging,
        modifier = containerModifier,
        backgroundContent = {
            val bgColor by animateColorAsState(
                targetValue = if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) {
                    colors.accent
                } else {
                    colors.surfaceMuted
                },
                label = "swipe_bg"
            )
            val iconTint = if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) {
                Color.White
            } else {
                colors.inkSecondary
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(bgColor)
                    .padding(end = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                DeleteTrashIcon(tint = iconTint, size = 20.dp)
            }
        }
    ) {
        val cardBg = when {
            isDragging -> colors.surface
            isFocused -> colors.surface
            else -> colors.background
        }
        val borderModifier = if (isFocused || isDragging) {
            Modifier.border(
                width = 1.25.dp,
                color = colors.accent.copy(alpha = if (isFocused) 0.72f else 0.35f),
                shape = RoundedCornerShape(16.dp)
            )
        } else {
            Modifier
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(cardBg)
                .then(borderModifier)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 6-dot Drag Handle
            Box(
                modifier = Modifier
                    .padding(end = 6.dp)
                    .size(28.dp)
                    .pointerInput(note.id) {
                        detectDragGestures(
                            onDragStart = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onDragStart()
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                onDragDelta(dragAmount.y)
                            },
                            onDragEnd = { onDragEnd() },
                            onDragCancel = { onDragEnd() }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                DragGripIcon(tint = colors.inkMuted.copy(alpha = 0.7f))
            }

            // Circular Checkbox
            val circleColor by animateColorAsState(
                targetValue = if (note.isDone) colors.accent else Color.Transparent,
                label = "check_fill"
            )
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(circleColor)
                    .border(
                        width = 1.5.dp,
                        color = if (note.isDone) colors.accent else colors.inkMuted,
                        shape = CircleShape
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleDone()
                    },
                contentAlignment = Alignment.Center
            ) {
                if (note.isDone) {
                    CheckMarkIcon(tint = Color.White, size = 14.dp)
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Inline Editable Note Text
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (note.text.isEmpty()) {
                    Text(
                        text = "Write a note…",
                        color = colors.inkMuted,
                        fontSize = 16.sp
                    )
                }
                BasicTextField(
                    value = note.text,
                    onValueChange = onTextChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { onFocusChange(it.isFocused) },
                    textStyle = TextStyle(
                        fontFamily = AttractiveFontFamily,
                        color = if (note.isDone) colors.inkMuted else colors.inkPrimary,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        textDecoration = if (note.isDone) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    cursorBrush = SolidColor(colors.accent),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { onSubmitNext() }
                    ),
                    maxLines = 4
                )
            }
        }
    }
}

@Composable
private fun ApplyBottomBar(
    wall: NoteWall,
    targetLabel: String,
    isApplying: Boolean,
    onPreviewClick: () -> Unit,
    onApplyClick: () -> Unit
) {
    val colors = LocalGlanceColors.current
    val unapplied = wall.hasUnappliedChanges

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(26.dp),
        color = colors.surface,
        shadowElevation = 6.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, colors.outline.copy(alpha = 0.7f), RoundedCornerShape(26.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Live Mini Lock Screen Preview Thumbnail
            LockScreenPreview(
                wall = wall,
                cornerRadius = 11.dp,
                scaleFactor = 0.23f,
                showBottomLockButtons = false,
                bezelColor = Color(0xFF2B2825),
                bezelWidth = 1.5.dp,
                modifier = Modifier
                    .width(52.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .clickable(onClick = onPreviewClick)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (unapplied) colors.noticeAmber else Color(0xFF3E8E5B))
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = if (unapplied) "Changes not applied yet" else "Applied to $targetLabel",
                        color = if (unapplied) colors.noticeAmber else colors.inkSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Button(
                    onClick = onApplyClick,
                    enabled = !isApplying,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accentVibrant,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isApplying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Applying…",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        LockApplyIcon(tint = Color.White)
                        Spacer(modifier = Modifier.width(9.dp))
                        Text(
                            text = "Apply to $targetLabel",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WallNameDialog(
    title: String,
    initialName: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(initialName) }
    val colors = LocalGlanceColors.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = title,
                fontFamily = AttractiveFontFamily,
                fontSize = 22.sp,
                color = colors.inkPrimary
            )
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                placeholder = { Text("e.g. Weekend, Study, Gym") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { if (text.isNotBlank()) onConfirm(text) },
                enabled = text.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
            ) {
                Text(confirmLabel, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = colors.inkSecondary)
            }
        }
    )
}
