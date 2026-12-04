package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream

enum class SpriteAnimSlot(val key: String, val label: String) {
    IDLE("idle", "Idle"),
    RUN("run", "Running"),
    JUMP("jump", "Jump"),
    ATTACK("attack", "Normal Attack"),
    SPECIAL("special", "Special Attack"),
    HIT("hit", "Hit Reaction"),
    VICTORY("victory", "Victory")
}

data class MissingSpriteAssetInfo(
    val characterId: String,
    val characterName: String,
    val expectedFilenames: List<String>,
    val importedCount: Int
)

class CustomSpriteRepository(private val context: Context) {
    private val rootDir = File(context.filesDir, "custom_sprites").apply { mkdirs() }
    private val cache = mutableMapOf<String, ImageBitmap>()

    private val _version = MutableStateFlow(0)
    val version: StateFlow<Int> = _version.asStateFlow()

    fun getSpriteFile(characterId: String, slot: SpriteAnimSlot): File {
        val charDir = File(rootDir, characterId).apply { mkdirs() }
        return File(charDir, "${characterId}_${slot.key}.png")
    }

    fun hasCustomSprite(characterId: String, slot: SpriteAnimSlot): Boolean {
        return getSpriteFile(characterId, slot).exists()
    }

    fun getCustomBitmap(characterId: String, slot: SpriteAnimSlot): ImageBitmap? {
        val cacheKey = "${characterId}_${slot.key}"
        cache[cacheKey]?.let { return it }
        val file = getSpriteFile(characterId, slot)
        if (!file.exists()) return null
        val bmp = BitmapFactory.decodeFile(file.absolutePath) ?: return null
        val img = bmp.asImageBitmap()
        cache[cacheKey] = img
        return img
    }

    fun importSpriteFromUri(characterId: String, slot: SpriteAnimSlot, uri: Uri): Boolean {
        return try {
            val stream = context.contentResolver.openInputStream(uri) ?: return false
            val raw = stream.use { BitmapFactory.decodeStream(it) } ?: return false
            val maxDim = 512
            val scaled = if (raw.width > maxDim || raw.height > maxDim) {
                val ratio = minOf(maxDim.toFloat() / raw.width, maxDim.toFloat() / raw.height)
                Bitmap.createScaledBitmap(
                    raw,
                    (raw.width * ratio).toInt().coerceAtLeast(1),
                    (raw.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                raw
            }
            val outFile = getSpriteFile(characterId, slot)
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
            cache["${characterId}_${slot.key}"] = scaled.asImageBitmap()
            _version.value += 1
            true
        } catch (_: Exception) {
            false
        }
    }

    fun clearCustomSprites(characterId: String) {
        val charDir = File(rootDir, characterId)
        if (charDir.exists()) {
            charDir.deleteRecursively()
        }
        SpriteAnimSlot.entries.forEach { slot ->
            cache.remove("${characterId}_${slot.key}")
        }
        _version.value += 1
    }

    fun hasBundledSprites(characterId: String): Boolean {
        return characterId in BUNDLED_SPRITE_CHARACTER_IDS
    }

    fun getMissingOfficialAssetsSummary(): List<MissingSpriteAssetInfo> {
        val missingTargets = listOf(
            "tailed_beasts" to "Tailed Beasts (Kurama / Shukaku / Gyuki)",
            "ten_tails" to "Ten-Tails (Juubi)",
            "summoning_creatures" to "Summoning Creatures (Gamabunta / Manda / Katsuyu)",
            "obito_uchiha" to "Obito Uchiha",
            "child_naruto_genin" to "Child Naruto (Classic Genin Orange Jumpsuit)"
        )
        return missingTargets.map { (id, name) ->
            val missing = SpriteAnimSlot.entries
                .filter { !hasCustomSprite(id, it) }
                .map { "${id}_${it.key}.png" }
            val imported = SpriteAnimSlot.entries.size - missing.size
            MissingSpriteAssetInfo(
                characterId = id,
                characterName = name,
                expectedFilenames = missing,
                importedCount = imported
            )
        }
    }

    companion object {
        val BUNDLED_SPRITE_CHARACTER_IDS = setOf(
            "naruto", "sasuke", "sakura", "kakashi", "rock_lee",
            "might_guy", "itachi", "pain", "deidara", "sasori",
            "kisame", "madara", "minato", "jiraiya", "gaara", "kaelen"
        )
    }
}
