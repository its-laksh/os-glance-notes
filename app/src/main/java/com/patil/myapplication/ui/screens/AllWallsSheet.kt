package com.patil.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patil.myapplication.model.NoteWall
import com.patil.myapplication.ui.components.AddPlusIcon
import com.patil.myapplication.ui.components.CloseCrossIcon
import com.patil.myapplication.ui.components.LockScreenPreview
import com.patil.myapplication.ui.components.MoreDotsIcon
import com.patil.myapplication.ui.theme.AttractiveFontFamily
import com.patil.myapplication.ui.theme.LocalGlanceColors

@Composable
fun AllWallsScreen(
    walls: List<NoteWall>,
    activeWallId: String,
    onSelectWall: (String) -> Unit,
    onCreateWall: (String) -> Unit,
    onRenameWall: (String, String) -> Unit,
    onDuplicateWall: (String) -> Unit,
    onDeleteWall: (String) -> Unit,
    onClose: () -> Unit
) {
    val colors = LocalGlanceColors.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var wallToRename by remember { mutableStateOf<NoteWall?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    CloseCrossIcon(tint = colors.inkPrimary)
                }
                Spacer(modifier = Modifier.weight(1f))
                FilledTonalButton(
                    onClick = { showCreateDialog = true },
                    shape = CircleShape,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colors.accentSoft,
                        contentColor = colors.accent
                    )
                ) {
                    AddPlusIcon(tint = colors.accent, size = 16.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Wall", fontWeight = FontWeight.SemiBold)
                }
            }

            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)) {
                Text(
                    text = buildAnnotatedString {
                        append("A wall for ")
                        withStyle(SpanStyle(color = colors.accent, fontStyle = FontStyle.Italic)) {
                            append("every part of life.")
                        }
                    },
                    fontFamily = AttractiveFontFamily,
                    fontSize = 27.sp,
                    lineHeight = 32.sp,
                    color = colors.inkPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Unlimited walls · Switch with one tap, completely free.",
                    fontSize = 13.sp,
                    color = colors.inkSecondary
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(walls, key = { it.id }) { wall ->
                    val isSelected = wall.id == activeWallId
                    var menuExpanded by remember { mutableStateOf(false) }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                onSelectWall(wall.id)
                                onClose()
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = wall.name,
                                fontFamily = AttractiveFontFamily,
                                fontSize = 18.sp,
                                color = if (isSelected) colors.accent else colors.inkPrimary,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                            Box {
                                IconButton(
                                    onClick = { menuExpanded = true },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    MoreDotsIcon(tint = colors.inkSecondary)
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Rename") },
                                        onClick = {
                                            wallToRename = wall
                                            menuExpanded = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Duplicate") },
                                        onClick = {
                                            onDuplicateWall(wall.id)
                                            menuExpanded = false
                                        }
                                    )
                                    if (walls.size > 1) {
                                        DropdownMenuItem(
                                            text = { Text("Delete", color = colors.accent) },
                                            onClick = {
                                                onDeleteWall(wall.id)
                                                menuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        LockScreenPreview(
                            wall = wall,
                            cornerRadius = 18.dp,
                            scaleFactor = 0.42f,
                            bezelColor = if (isSelected) colors.accent else Color(0xFF24211F),
                            bezelWidth = if (isSelected) 2.5.dp else 1.5.dp,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        val doneCount = wall.notes.count { it.isDone }
                        Text(
                            text = buildString {
                                append("${wall.notes.size} ${if (wall.notes.size == 1) "note" else "notes"}")
                                if (doneCount > 0) append(" · $doneCount done")
                            },
                            fontSize = 12.sp,
                            color = colors.inkSecondary
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        WallNameDialog(
            title = "New Wall",
            initialName = "",
            confirmLabel = "Create",
            onDismiss = { showCreateDialog = false },
            onConfirm = { name ->
                onCreateWall(name)
                showCreateDialog = false
                onClose()
            }
        )
    }

    wallToRename?.let { target ->
        WallNameDialog(
            title = "Rename Wall",
            initialName = target.name,
            confirmLabel = "Save",
            onDismiss = { wallToRename = null },
            onConfirm = { name ->
                onRenameWall(target.id, name)
                wallToRename = null
            }
        )
    }
}
