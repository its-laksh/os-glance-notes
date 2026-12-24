package com.patil.myapplication.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.patil.myapplication.data.GlanceRepository
import com.patil.myapplication.model.*
import com.patil.myapplication.wallpaper.WallpaperRenderer
import com.patil.myapplication.widget.GlanceWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class DeletedNoteSnapshot(
    val wallId: String,
    val note: NoteItem,
    val index: Int
)

data class GlanceUiState(
    val appState: GlanceAppState = GlanceAppState(),
    val isApplyingWallpaper: Boolean = false,
    val showApplySuccessForWall: NoteWall? = null,
    val snackbarMessage: String? = null,
    val lastDeletedNote: DeletedNoteSnapshot? = null
)

class GlanceViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = GlanceRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(
        GlanceUiState(appState = repo.loadState())
    )
    val uiState: StateFlow<GlanceUiState> = _uiState.asStateFlow()

    private fun updateAppState(transform: (GlanceAppState) -> GlanceAppState) {
        _uiState.update { current ->
            val updated = transform(current.appState)
            repo.saveState(updated)
            GlanceWidgetProvider.refreshAllWidgets(getApplication())
            current.copy(appState = updated)
        }
    }

    private fun updateActiveWall(transform: (NoteWall) -> NoteWall) {
        updateAppState { app ->
            val activeId = app.activeWall?.id ?: return@updateAppState app
            val nextWalls = app.walls.map { wall ->
                if (wall.id == activeId) transform(wall) else wall
            }
            app.copy(walls = nextWalls)
        }
    }

    fun selectWall(wallId: String) {
        updateAppState { it.copy(activeWallId = wallId) }
    }

    fun createWall(name: String, templateTheme: WallThemeConfig? = null): String {
        val cleanName = name.trim().ifBlank { "Untitled" }
        val newWall = NoteWall(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            notes = emptyList(),
            theme = templateTheme ?: WallThemeConfig(
                gradientId = WallPresets.gradients.random().id
            )
        )
        updateAppState { app ->
            app.copy(
                walls = app.walls + newWall,
                activeWallId = newWall.id
            )
        }
        return newWall.id
    }

    fun renameWall(wallId: String, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) return
        updateAppState { app ->
            app.copy(walls = app.walls.map { if (it.id == wallId) it.copy(name = clean) else it })
        }
    }

    fun duplicateWall(wallId: String) {
        val source = _uiState.value.appState.walls.firstOrNull { it.id == wallId } ?: return
        val copyWall = NoteWall(
            id = UUID.randomUUID().toString(),
            name = "${source.name} Copy",
            notes = source.notes.map { it.copy(id = UUID.randomUUID().toString()) },
            theme = source.theme
        )
        updateAppState { app ->
            app.copy(
                walls = app.walls + copyWall,
                activeWallId = copyWall.id
            )
        }
    }

    fun deleteWall(wallId: String) {
        updateAppState { app ->
            if (app.walls.size <= 1) {
                // Keep at least one wall; reset its notes instead of deleting the last wall
                val sole = app.walls.first()
                app.copy(walls = listOf(sole.copy(notes = emptyList())))
            } else {
                val remaining = app.walls.filterNot { it.id == wallId }
                val nextActive = if (app.activeWallId == wallId) remaining.first().id else app.activeWallId
                app.copy(walls = remaining, activeWallId = nextActive)
            }
        }
    }

    fun addNote(text: String = ""): String {
        val newItem = NoteItem(text = text)
        updateActiveWall { wall ->
            wall.copy(notes = wall.notes + newItem)
        }
        return newItem.id
    }

    fun updateNoteText(noteId: String, newText: String) {
        updateActiveWall { wall ->
            wall.copy(
                notes = wall.notes.map { if (it.id == noteId) it.copy(text = newText) else it }
            )
        }
    }

    fun toggleNoteDone(noteId: String) {
        updateActiveWall { wall ->
            wall.copy(
                notes = wall.notes.map { if (it.id == noteId) it.copy(isDone = !it.isDone) else it }
            )
        }
    }

    fun deleteNote(noteId: String) {
        val activeWall = _uiState.value.appState.activeWall ?: return
        val idx = activeWall.notes.indexOfFirst { it.id == noteId }
        if (idx == -1) return
        val deleted = activeWall.notes[idx]

        updateActiveWall { wall ->
            wall.copy(notes = wall.notes.filterNot { it.id == noteId })
        }

        _uiState.update {
            it.copy(
                lastDeletedNote = DeletedNoteSnapshot(activeWall.id, deleted, idx),
                snackbarMessage = "Note removed"
            )
        }
    }

    fun undoDeleteNote() {
        val snapshot = _uiState.value.lastDeletedNote ?: return
        updateAppState { app ->
            val nextWalls = app.walls.map { wall ->
                if (wall.id == snapshot.wallId) {
                    val mutable = wall.notes.toMutableList()
                    val insertIdx = snapshot.index.coerceIn(0, mutable.size)
                    mutable.add(insertIdx, snapshot.note)
                    wall.copy(notes = mutable)
                } else wall
            }
            app.copy(walls = nextWalls, activeWallId = snapshot.wallId)
        }
        _uiState.update { it.copy(lastDeletedNote = null, snackbarMessage = null) }
    }

    fun clearCompletedInActiveWall() {
        updateActiveWall { wall ->
            wall.copy(notes = wall.notes.filterNot { it.isDone })
        }
    }

    fun moveNote(fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex) return
        updateActiveWall { wall ->
            val list = wall.notes.toMutableList()
            if (fromIndex !in list.indices || toIndex !in list.indices) return@updateActiveWall wall
            val item = list.removeAt(fromIndex)
            list.add(toIndex, item)
            wall.copy(notes = list)
        }
    }

    fun updateActiveWallTheme(transform: (WallThemeConfig) -> WallThemeConfig) {
        updateActiveWall { wall ->
            wall.copy(theme = transform(wall.theme))
        }
    }

    fun importPhotoForActiveWall(uri: Uri) {
        val activeId = _uiState.value.appState.activeWall?.id ?: return
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                repo.importWallPhoto(activeId, uri)
            }
            result.onSuccess { path ->
                updateActiveWallTheme {
                    it.copy(
                        backgroundType = BackgroundType.PHOTO,
                        photoPath = path
                    )
                }
                _uiState.update {
                    it.copy(snackbarMessage = "Photo added to wall")
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(snackbarMessage = "Couldn't load photo: ${err.localizedMessage ?: "error"}")
                }
            }
        }
    }

    fun applyActiveWallToScreen(targetOverride: WallpaperTarget? = null) {
        val wall = _uiState.value.appState.activeWall ?: return
        val target = targetOverride ?: _uiState.value.appState.defaultTarget

        _uiState.update { it.copy(isApplyingWallpaper = true) }
        viewModelScope.launch {
            val result = WallpaperRenderer.applyToWallpaper(getApplication(), wall, target)
            result.onSuccess {
                val sig = wall.computeSignature()
                updateAppState { app ->
                    app.copy(
                        walls = app.walls.map {
                            if (it.id == wall.id) it.copy(lastAppliedSignature = sig) else it
                        }
                    )
                }
                val updatedWall = _uiState.value.appState.walls.firstOrNull { it.id == wall.id } ?: wall
                _uiState.update {
                    it.copy(
                        isApplyingWallpaper = false,
                        showApplySuccessForWall = updatedWall
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isApplyingWallpaper = false,
                        snackbarMessage = "Failed to set wallpaper: ${err.localizedMessage ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun saveActiveWallToGallery() {
        val wall = _uiState.value.appState.activeWall ?: return
        viewModelScope.launch {
            val result = WallpaperRenderer.saveToGallery(getApplication(), wall)
            result.onSuccess {
                _uiState.update {
                    it.copy(snackbarMessage = "Saved to Pictures/GlanceNotes")
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(snackbarMessage = "Couldn't save image: ${err.localizedMessage ?: "error"}")
                }
            }
        }
    }

    fun dismissApplySuccess() {
        _uiState.update { it.copy(showApplySuccessForWall = null) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null, lastDeletedNote = null) }
    }

    fun setAppThemeMode(mode: AppThemeMode) {
        updateAppState { it.copy(appThemeMode = mode) }
    }

    fun setDefaultTarget(target: WallpaperTarget) {
        updateAppState { it.copy(defaultTarget = target) }
    }

    fun exportBackupJson(): String = repo.exportBackupJson(_uiState.value.appState)

    fun importBackupJson(jsonText: String): Result<Unit> {
        val result = repo.importBackupJson(jsonText)
        return result.map { newState ->
            _uiState.update {
                it.copy(appState = newState, snackbarMessage = "Backup restored")
            }
            GlanceWidgetProvider.refreshAllWidgets(getApplication())
        }
    }

    fun resetToStarterWalls() {
        val starter = repo.createStarterState()
        repo.saveState(starter)
        _uiState.update {
            it.copy(appState = starter, snackbarMessage = "Restored starter walls")
        }
        GlanceWidgetProvider.refreshAllWidgets(getApplication())
    }
}
