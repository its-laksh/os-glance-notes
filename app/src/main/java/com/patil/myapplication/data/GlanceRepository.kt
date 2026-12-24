package com.patil.myapplication.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import com.patil.myapplication.model.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

class GlanceRepository(private val context: Context) {

    private val stateFile: File
        get() = File(context.filesDir, "glance_notes_state.json")

    private val photosDir: File
        get() = File(context.filesDir, "wall_photos").apply { if (!exists()) mkdirs() }

    fun loadState(): GlanceAppState {
        if (!stateFile.exists()) {
            val starter = createStarterState()
            saveState(starter)
            return starter
        }
        return try {
            val raw = stateFile.readText()
            parseStateJson(raw).let { parsed ->
                if (parsed.walls.isEmpty()) createStarterState() else parsed
            }
        } catch (_: Exception) {
            createStarterState()
        }
    }

    fun saveState(state: GlanceAppState) {
        try {
            val json = serializeStateJson(state)
            stateFile.writeText(json)
        } catch (_: Exception) {
            // Keep app resilient if disk write transiently fails
        }
    }

    fun exportBackupJson(state: GlanceAppState): String = serializeStateJson(state)

    fun importBackupJson(jsonText: String): Result<GlanceAppState> = runCatching {
        val parsed = parseStateJson(jsonText)
        require(parsed.walls.isNotEmpty()) { "Backup contains no walls." }
        saveState(parsed)
        parsed
    }

    fun importWallPhoto(wallId: String, uri: Uri): Result<String> = runCatching {
        val maxDim = 2400
        val bitmap: Bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val w = info.size.width
                val h = info.size.height
                val longest = max(w, h)
                if (longest > maxDim && w > 0 && h > 0) {
                    val scale = maxDim.toFloat() / longest.toFloat()
                    decoder.setTargetSize(
                        (w * scale).roundToInt().coerceAtLeast(1),
                        (h * scale).roundToInt().coerceAtLeast(1)
                    )
                }
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: error("Unable to open image")

            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxDim || bounds.outHeight / sampleSize > maxDim) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: error("Unable to decode image")
        }

        val destFile = File(photosDir, "${wallId}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(destFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        bitmap.recycle()
        destFile.absolutePath
    }

    fun createStarterState(): GlanceAppState {
        val homeId = "wall_home"
        val workId = "wall_work"
        val shoppingId = "wall_shopping"

        val homeWall = NoteWall(
            id = homeId,
            name = "Home",
            notes = listOf(
                NoteItem(text = "Call mom back", isDone = false),
                NoteItem(text = "Pick up dry cleaning", isDone = true),
                NoteItem(text = "Book dentist for Thursday", isDone = false),
                NoteItem(text = "30 min walk, no phone", isDone = false)
            ),
            theme = WallThemeConfig(
                backgroundType = BackgroundType.GRADIENT,
                gradientId = "sunset_dusk",
                fontStyle = WallFontStyle.CLEAN_SANS,
                boxStyle = HighlightBoxStyle.DARK_PILL,
                textAlignment = WallTextAlignment.LEFT,
                textSize = WallTextSize.MEDIUM,
                verticalPosition = WallVerticalPosition.TOP
            )
        )

        val workWall = NoteWall(
            id = workId,
            name = "Work",
            notes = listOf(
                NoteItem(text = "Ship the onboarding draft", isDone = false),
                NoteItem(text = "1:1 with Priya at 3", isDone = false),
                NoteItem(text = "Review Q4 roadmap", isDone = false)
            ),
            theme = WallThemeConfig(
                backgroundType = BackgroundType.GRADIENT,
                gradientId = "warm_alabaster",
                fontStyle = WallFontStyle.EDITORIAL_SERIF,
                boxStyle = HighlightBoxStyle.PLAIN_TEXT,
                textAlignment = WallTextAlignment.LEFT,
                textSize = WallTextSize.LARGE,
                verticalPosition = WallVerticalPosition.TOP
            )
        )

        val shoppingWall = NoteWall(
            id = shoppingId,
            name = "Shopping",
            notes = listOf(
                NoteItem(text = "Oat milk", isDone = false),
                NoteItem(text = "Eggs", isDone = false),
                NoteItem(text = "Basil", isDone = false),
                NoteItem(text = "Coffee beans", isDone = false)
            ),
            theme = WallThemeConfig(
                backgroundType = BackgroundType.GRADIENT,
                gradientId = "sage_breeze",
                fontStyle = WallFontStyle.CLEAN_SANS,
                boxStyle = HighlightBoxStyle.LIGHT_PILL,
                textAlignment = WallTextAlignment.LEFT,
                textSize = WallTextSize.MEDIUM,
                verticalPosition = WallVerticalPosition.TOP
            )
        )

        return GlanceAppState(
            walls = listOf(homeWall, workWall, shoppingWall),
            activeWallId = homeId,
            appThemeMode = AppThemeMode.SYSTEM,
            defaultTarget = WallpaperTarget.LOCK_SCREEN
        )
    }

    private fun serializeStateJson(state: GlanceAppState): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("activeWallId", state.activeWallId)
        root.put("appThemeMode", state.appThemeMode.name)
        root.put("defaultTarget", state.defaultTarget.name)

        val wallsArr = JSONArray()
        state.walls.forEach { wall ->
            val wObj = JSONObject()
            wObj.put("id", wall.id)
            wObj.put("name", wall.name)
            if (wall.lastAppliedSignature != null) {
                wObj.put("lastAppliedSignature", wall.lastAppliedSignature)
            }

            val notesArr = JSONArray()
            wall.notes.forEach { note ->
                notesArr.put(JSONObject().apply {
                    put("id", note.id)
                    put("text", note.text)
                    put("isDone", note.isDone)
                })
            }
            wObj.put("notes", notesArr)

            val t = wall.theme
            wObj.put("theme", JSONObject().apply {
                put("backgroundType", t.backgroundType.name)
                put("gradientId", t.gradientId)
                put("solidId", t.solidId)
                if (t.photoPath != null) put("photoPath", t.photoPath)
                put("photoOverlayDim", t.photoOverlayDim.toDouble())
                put("fontStyle", t.fontStyle.name)
                put("boxStyle", t.boxStyle.name)
                put("textAlignment", t.textAlignment.name)
                put("textSize", t.textSize.name)
                put("verticalPosition", t.verticalPosition.name)
                put("showCompletedOnWall", t.showCompletedOnWall)
                put("showWallTitleOnWall", t.showWallTitleOnWall)
                put("textInkOverride", t.textInkOverride.name)
            })
            wallsArr.put(wObj)
        }
        root.put("walls", wallsArr)
        return root.toString(2)
    }

    private fun parseStateJson(raw: String): GlanceAppState {
        val root = JSONObject(raw)
        val activeWallId = root.optString("activeWallId", "")
        val appThemeMode = enumOrDefault(root.optString("appThemeMode"), AppThemeMode.SYSTEM)
        val defaultTarget = enumOrDefault(root.optString("defaultTarget"), WallpaperTarget.LOCK_SCREEN)

        val wallsArr = root.optJSONArray("walls") ?: JSONArray()
        val walls = buildList {
            for (i in 0 until wallsArr.length()) {
                val wObj = wallsArr.optJSONObject(i) ?: continue
                val id = wObj.optString("id").ifBlank { UUID.randomUUID().toString() }
                val name = wObj.optString("name", "Notes")
                val lastSig = if (wObj.has("lastAppliedSignature") && !wObj.isNull("lastAppliedSignature")) {
                    wObj.optString("lastAppliedSignature")
                } else null

                val notesArr = wObj.optJSONArray("notes") ?: JSONArray()
                val notes = buildList {
                    for (j in 0 until notesArr.length()) {
                        val nObj = notesArr.optJSONObject(j) ?: continue
                        add(
                            NoteItem(
                                id = nObj.optString("id").ifBlank { UUID.randomUUID().toString() },
                                text = nObj.optString("text", ""),
                                isDone = nObj.optBoolean("isDone", false)
                            )
                        )
                    }
                }

                val tObj = wObj.optJSONObject("theme") ?: JSONObject()
                val theme = WallThemeConfig(
                    backgroundType = enumOrDefault(tObj.optString("backgroundType"), BackgroundType.GRADIENT),
                    gradientId = tObj.optString("gradientId", "sunset_dusk"),
                    solidId = tObj.optString("solidId", "warm_linen"),
                    photoPath = if (tObj.has("photoPath") && !tObj.isNull("photoPath")) {
                        tObj.optString("photoPath")
                    } else null,
                    photoOverlayDim = tObj.optDouble("photoOverlayDim", 0.28).toFloat().coerceIn(0f, 0.8f),
                    fontStyle = enumOrDefault(tObj.optString("fontStyle"), WallFontStyle.CLEAN_SANS),
                    boxStyle = enumOrDefault(tObj.optString("boxStyle"), HighlightBoxStyle.DARK_PILL),
                    textAlignment = enumOrDefault(tObj.optString("textAlignment"), WallTextAlignment.LEFT),
                    textSize = enumOrDefault(tObj.optString("textSize"), WallTextSize.MEDIUM),
                    verticalPosition = enumOrDefault(tObj.optString("verticalPosition"), WallVerticalPosition.TOP),
                    showCompletedOnWall = tObj.optBoolean("showCompletedOnWall", true),
                    showWallTitleOnWall = tObj.optBoolean("showWallTitleOnWall", false),
                    textInkOverride = enumOrDefault(tObj.optString("textInkOverride"), TextInkOverride.AUTO)
                )

                add(
                    NoteWall(
                        id = id,
                        name = name,
                        notes = notes,
                        theme = theme,
                        lastAppliedSignature = lastSig
                    )
                )
            }
        }

        val resolvedActiveId = if (walls.any { it.id == activeWallId }) activeWallId else walls.firstOrNull()?.id.orEmpty()
        return GlanceAppState(
            walls = walls,
            activeWallId = resolvedActiveId,
            appThemeMode = appThemeMode,
            defaultTarget = defaultTarget
        )
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(value: String?, default: T): T {
        if (value.isNullOrBlank()) return default
        return runCatching { enumValueOf<T>(value) }.getOrDefault(default)
    }
}
