package com.patil.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.patil.myapplication.data.GlanceRepository
import com.patil.myapplication.model.AppThemeMode
import com.patil.myapplication.ui.GlanceViewModel
import com.patil.myapplication.ui.screens.*
import com.patil.myapplication.ui.theme.GlanceNotesTheme

private enum class ActiveOverlay {
    NONE,
    CUSTOMIZER,
    ALL_WALLS,
    SETTINGS
}

class MainActivity : ComponentActivity() {

    private val viewModel: GlanceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsState()
            val snackbarHostState = remember { SnackbarHostState() }
            var overlay by remember { mutableStateOf(ActiveOverlay.NONE) }
            val context = androidx.compose.ui.platform.LocalContext.current

            val quickPhotoPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                if (uri != null) {
                    viewModel.importPhotoForActiveWall(uri)
                }
            }

            val quickGalleryFallback = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri ->
                if (uri != null) {
                    viewModel.importPhotoForActiveWall(uri)
                }
            }

            fun launchQuickPhotoPicker() {
                val ok = runCatching { quickGalleryFallback.launch("image/*") }.isSuccess
                if (!ok && ActivityResultContracts.PickVisualMedia.isPhotoPickerAvailable(context)) {
                    runCatching {
                        quickPhotoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                }
            }

            LaunchedEffect(uiState.snackbarMessage, uiState.lastDeletedNote) {
                val msg = uiState.snackbarMessage ?: return@LaunchedEffect
                val hasUndo = uiState.lastDeletedNote != null
                val result = snackbarHostState.showSnackbar(
                    message = msg,
                    actionLabel = if (hasUndo) "Undo" else null,
                    duration = if (hasUndo) SnackbarDuration.Short else SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed && hasUndo) {
                    viewModel.undoDeleteNote()
                } else {
                    viewModel.clearSnackbar()
                }
            }

            BackHandler(enabled = uiState.showApplySuccessForWall != null || overlay != ActiveOverlay.NONE) {
                when {
                    uiState.showApplySuccessForWall != null -> viewModel.dismissApplySuccess()
                    overlay != ActiveOverlay.NONE -> overlay = ActiveOverlay.NONE
                }
            }

            GlanceNotesTheme(themeMode = uiState.appState.appThemeMode) {
                Box(modifier = Modifier.fillMaxSize()) {
                    MainEditorScreen(
                        appState = uiState.appState,
                        isApplyingWallpaper = uiState.isApplyingWallpaper,
                        snackbarHostState = snackbarHostState,
                        onSelectWall = viewModel::selectWall,
                        onCreateWall = { name -> viewModel.createWall(name) },
                        onRenameWall = viewModel::renameWall,
                        onDeleteWall = viewModel::deleteWall,
                        onAddNote = { viewModel.addNote("") },
                        onUpdateNoteText = viewModel::updateNoteText,
                        onToggleNoteDone = viewModel::toggleNoteDone,
                        onDeleteNote = viewModel::deleteNote,
                        onMoveNote = viewModel::moveNote,
                        onOpenCustomizer = { overlay = ActiveOverlay.CUSTOMIZER },
                        onQuickPickPhoto = { launchQuickPhotoPicker() },
                        onOpenAllWalls = { overlay = ActiveOverlay.ALL_WALLS },
                        onOpenSettings = { overlay = ActiveOverlay.SETTINGS },
                        onApplyWallpaper = { viewModel.applyActiveWallToScreen() }
                    )

                    AnimatedVisibility(
                        visible = overlay == ActiveOverlay.CUSTOMIZER && uiState.appState.activeWall != null,
                        enter = slideInVertically { it / 4 } + fadeIn(),
                        exit = slideOutVertically { it / 4 } + fadeOut()
                    ) {
                        uiState.appState.activeWall?.let { wall ->
                            WallCustomizerScreen(
                                wall = wall,
                                targetLabel = uiState.appState.defaultTarget.label.lowercase(),
                                isApplying = uiState.isApplyingWallpaper,
                                onUpdateTheme = viewModel::updateActiveWallTheme,
                                onPickPhoto = viewModel::importPhotoForActiveWall,
                                onSaveToGallery = viewModel::saveActiveWallToGallery,
                                onApplyWallpaper = { viewModel.applyActiveWallToScreen() },
                                onClose = { overlay = ActiveOverlay.NONE }
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = overlay == ActiveOverlay.ALL_WALLS,
                        enter = slideInVertically { it / 4 } + fadeIn(),
                        exit = slideOutVertically { it / 4 } + fadeOut()
                    ) {
                        AllWallsScreen(
                            walls = uiState.appState.walls,
                            activeWallId = uiState.appState.activeWall?.id.orEmpty(),
                            onSelectWall = viewModel::selectWall,
                            onCreateWall = { name -> viewModel.createWall(name) },
                            onRenameWall = viewModel::renameWall,
                            onDuplicateWall = viewModel::duplicateWall,
                            onDeleteWall = viewModel::deleteWall,
                            onClose = { overlay = ActiveOverlay.NONE }
                        )
                    }

                    AnimatedVisibility(
                        visible = overlay == ActiveOverlay.SETTINGS,
                        enter = slideInVertically { it / 4 } + fadeIn(),
                        exit = slideOutVertically { it / 4 } + fadeOut()
                    ) {
                        val activeWall = uiState.appState.activeWall
                        SettingsScreen(
                            themeMode = uiState.appState.appThemeMode,
                            defaultTarget = uiState.appState.defaultTarget,
                            activeWallName = activeWall?.name ?: "Wall",
                            completedCountInActiveWall = activeWall?.notes?.count { it.isDone } ?: 0,
                            onSetThemeMode = viewModel::setAppThemeMode,
                            onSetDefaultTarget = viewModel::setDefaultTarget,
                            onClearCompleted = viewModel::clearCompletedInActiveWall,
                            onSaveActiveWallPng = viewModel::saveActiveWallToGallery,
                            onExportJson = viewModel::exportBackupJson,
                            onImportJson = viewModel::importBackupJson,
                            onResetStarterWalls = viewModel::resetToStarterWalls,
                            onClose = { overlay = ActiveOverlay.NONE }
                        )
                    }

                    AnimatedVisibility(
                        visible = uiState.showApplySuccessForWall != null,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        uiState.showApplySuccessForWall?.let { appliedWall ->
                            ApplySuccessOverlay(
                                wall = appliedWall,
                                target = uiState.appState.defaultTarget,
                                onSaveToGallery = viewModel::saveActiveWallToGallery,
                                onDone = {
                                    viewModel.dismissApplySuccess()
                                    overlay = ActiveOverlay.NONE
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun GlanceMainPreview() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val starter = remember { GlanceRepository(context).createStarterState() }
    GlanceNotesTheme(themeMode = AppThemeMode.LIGHT) {
        MainEditorScreen(
            appState = starter,
            isApplyingWallpaper = false,
            snackbarHostState = remember { SnackbarHostState() },
            onSelectWall = {},
            onCreateWall = {},
            onRenameWall = { _, _ -> },
            onDeleteWall = {},
            onAddNote = { "" },
            onUpdateNoteText = { _, _ -> },
            onToggleNoteDone = {},
            onDeleteNote = {},
            onMoveNote = { _, _ -> },
            onOpenCustomizer = {},
            onQuickPickPhoto = {},
            onOpenAllWalls = {},
            onOpenSettings = {},
            onApplyWallpaper = {}
        )
    }
}
