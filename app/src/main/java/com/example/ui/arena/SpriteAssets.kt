package com.example.ui.arena

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import com.example.R
import com.example.data.CharacterCatalog
import com.example.data.CustomSpriteRepository
import com.example.data.SpriteAnimSlot
import com.example.engine.FighterActionState

data class CharacterSpriteSet(
    val idle: ImageBitmap,
    val walk: ImageBitmap = idle,
    val run: ImageBitmap,
    val jump: ImageBitmap,
    val attack: ImageBitmap,
    val special: ImageBitmap = attack,
    val hit: ImageBitmap = jump,
    val endPose: ImageBitmap
) {
    fun spriteFor(state: FighterActionState, moveRatio: Float = 1f): ImageBitmap = when (state) {
        FighterActionState.IDLE, FighterActionState.BLOCK -> idle
        FighterActionState.RUN -> if (moveRatio < 0.62f) walk else run
        FighterActionState.DODGE -> run
        FighterActionState.JUMP -> jump
        FighterActionState.ATTACK_1,
        FighterActionState.ATTACK_2,
        FighterActionState.ATTACK_3 -> attack
        FighterActionState.SPECIAL,
        FighterActionState.TECHNIQUE,
        FighterActionState.ULTIMATE,
        FighterActionState.TRANSFORM -> special
        FighterActionState.HITSTUN -> hit
        FighterActionState.VICTORY, FighterActionState.KO -> endPose
    }
}

data class ArenaGraphicBundle(
    val characterSprites: Map<String, CharacterSpriteSet>,
    val kaelenSprites: CharacterSpriteSet,
    val anbuSprites: CharacterSpriteSet,
    val watchtowerBg: ImageBitmap,
    val eclipseBg: ImageBitmap,
    val customSprites: Map<String, Map<SpriteAnimSlot, ImageBitmap>> = emptyMap(),
    val bijuuSprites: Map<String, ImageBitmap> = emptyMap()
) {
    fun spriteForBijuu(bijuuId: String?): ImageBitmap? =
        if (bijuuId == null) null else bijuuSprites[bijuuId]

    fun customSpriteFor(characterId: String, state: FighterActionState): ImageBitmap? {
        val slots = customSprites[characterId] ?: return null
        val targetSlot = when (state) {
            FighterActionState.IDLE, FighterActionState.BLOCK -> SpriteAnimSlot.IDLE
            FighterActionState.RUN, FighterActionState.DODGE -> SpriteAnimSlot.RUN
            FighterActionState.JUMP -> SpriteAnimSlot.JUMP
            FighterActionState.ATTACK_1,
            FighterActionState.ATTACK_2,
            FighterActionState.ATTACK_3 -> SpriteAnimSlot.ATTACK
            FighterActionState.SPECIAL,
            FighterActionState.TECHNIQUE,
            FighterActionState.ULTIMATE,
            FighterActionState.TRANSFORM -> SpriteAnimSlot.SPECIAL
            FighterActionState.HITSTUN -> SpriteAnimSlot.HIT
            FighterActionState.VICTORY, FighterActionState.KO -> SpriteAnimSlot.VICTORY
        }
        return slots[targetSlot] ?: slots[SpriteAnimSlot.IDLE]
    }

    fun spriteForCharacter(
        characterId: String,
        state: FighterActionState,
        moveSpeedAbs: Float = 0f,
        maxMoveSpeed: Float = 300f
    ): ImageBitmap? {
        customSpriteFor(characterId, state)?.let { return it }
        val ratio = if (maxMoveSpeed > 1f) (moveSpeedAbs / maxMoveSpeed).coerceIn(0f, 1.5f) else 1f
        return when (characterId) {
            "enemy_anbu" -> anbuSprites.spriteFor(state, ratio)
            "kaelen" -> kaelenSprites.spriteFor(state, ratio)
            else -> characterSprites[characterId]?.spriteFor(state, ratio)
        }
    }
}

@DrawableRes
fun bijuuSpriteResIdFor(bijuuId: String): Int = when (bijuuId) {
    "shukaku" -> R.drawable.bijuu_shukaku
    "matatabi" -> R.drawable.bijuu_matatabi
    "isobu" -> R.drawable.bijuu_isobu
    "son_goku" -> R.drawable.bijuu_son_goku
    "kokuo" -> R.drawable.bijuu_kokuo
    "saiken" -> R.drawable.bijuu_saiken
    "chomei" -> R.drawable.bijuu_chomei
    "gyuki" -> R.drawable.bijuu_gyuki
    "kurama" -> R.drawable.bijuu_kurama
    "juubi" -> R.drawable.bijuu_juubi
    else -> R.drawable.bijuu_kurama
}

@DrawableRes
fun portraitResIdFor(characterId: String): Int = when (characterId) {
    "naruto" -> R.drawable.portrait_naruto
    "sasuke" -> R.drawable.portrait_sasuke
    "sakura" -> R.drawable.portrait_sakura
    "kakashi" -> R.drawable.portrait_kakashi
    "rock_lee" -> R.drawable.portrait_rock_lee
    "might_guy" -> R.drawable.portrait_might_guy
    "itachi" -> R.drawable.portrait_itachi
    "pain" -> R.drawable.portrait_pain
    "deidara" -> R.drawable.portrait_deidara
    "sasori" -> R.drawable.portrait_sasori
    "kisame" -> R.drawable.portrait_kisame
    "madara" -> R.drawable.portrait_madara
    "minato" -> R.drawable.portrait_minato
    "jiraiya" -> R.drawable.portrait_jiraiya
    "gaara" -> R.drawable.portrait_gaara
    "enemy_anbu" -> R.drawable.sprite_anbu_idle
    "kaelen" -> R.drawable.img_kaelen_portrait_1796408480325
    else -> R.drawable.portrait_naruto
}

@Composable
private fun rememberSheetSet(
    idleRes: Int,
    walkRes: Int,
    runRes: Int,
    jumpRes: Int,
    attackRes: Int,
    specialRes: Int,
    victoryRes: Int
): CharacterSpriteSet {
    val idle = ImageBitmap.imageResource(idleRes)
    val walk = ImageBitmap.imageResource(walkRes)
    val run = ImageBitmap.imageResource(runRes)
    val jump = ImageBitmap.imageResource(jumpRes)
    val attack = ImageBitmap.imageResource(attackRes)
    val special = ImageBitmap.imageResource(specialRes)
    val victory = ImageBitmap.imageResource(victoryRes)
    return remember(idle, walk, run, jump, attack, special, victory) {
        CharacterSpriteSet(
            idle = idle,
            walk = walk,
            run = run,
            jump = jump,
            attack = attack,
            special = special,
            hit = jump,
            endPose = victory
        )
    }
}

@Composable
fun rememberArenaGraphicBundle(customRepo: CustomSpriteRepository? = null): ArenaGraphicBundle {
    val kIdle = ImageBitmap.imageResource(R.drawable.sprite_kaelen_idle)
    val kRun = ImageBitmap.imageResource(R.drawable.sprite_kaelen_run)
    val kJump = ImageBitmap.imageResource(R.drawable.sprite_kaelen_jump)
    val kAttack = ImageBitmap.imageResource(R.drawable.sprite_kaelen_attack)
    val kHit = ImageBitmap.imageResource(R.drawable.sprite_kaelen_hit)
    val kVictory = ImageBitmap.imageResource(R.drawable.sprite_kaelen_victory)

    val aIdle = ImageBitmap.imageResource(R.drawable.sprite_anbu_idle)
    val aRun = ImageBitmap.imageResource(R.drawable.sprite_anbu_run)
    val aJump = ImageBitmap.imageResource(R.drawable.sprite_anbu_jump)
    val aAttack = ImageBitmap.imageResource(R.drawable.sprite_anbu_attack)
    val aHit = ImageBitmap.imageResource(R.drawable.sprite_anbu_hit)
    val aKo = ImageBitmap.imageResource(R.drawable.sprite_anbu_ko)

    val narutoSet = rememberSheetSet(
        R.drawable.sprite_naruto_idle, R.drawable.sprite_naruto_walk, R.drawable.sprite_naruto_run,
        R.drawable.sprite_naruto_jump, R.drawable.sprite_naruto_attack, R.drawable.sprite_naruto_special,
        R.drawable.sprite_naruto_victory
    )
    val sasukeSet = rememberSheetSet(
        R.drawable.sprite_sasuke_idle, R.drawable.sprite_sasuke_walk, R.drawable.sprite_sasuke_run,
        R.drawable.sprite_sasuke_jump, R.drawable.sprite_sasuke_attack, R.drawable.sprite_sasuke_special,
        R.drawable.sprite_sasuke_victory
    )
    val sakuraSet = rememberSheetSet(
        R.drawable.sprite_sakura_idle, R.drawable.sprite_sakura_walk, R.drawable.sprite_sakura_run,
        R.drawable.sprite_sakura_jump, R.drawable.sprite_sakura_attack, R.drawable.sprite_sakura_special,
        R.drawable.sprite_sakura_victory
    )
    val kakashiSet = rememberSheetSet(
        R.drawable.sprite_kakashi_idle, R.drawable.sprite_kakashi_walk, R.drawable.sprite_kakashi_run,
        R.drawable.sprite_kakashi_jump, R.drawable.sprite_kakashi_attack, R.drawable.sprite_kakashi_special,
        R.drawable.sprite_kakashi_victory
    )
    val rockLeeSet = rememberSheetSet(
        R.drawable.sprite_rock_lee_idle, R.drawable.sprite_rock_lee_walk, R.drawable.sprite_rock_lee_run,
        R.drawable.sprite_rock_lee_jump, R.drawable.sprite_rock_lee_attack, R.drawable.sprite_rock_lee_special,
        R.drawable.sprite_rock_lee_victory
    )
    val mightGuySet = rememberSheetSet(
        R.drawable.sprite_might_guy_idle, R.drawable.sprite_might_guy_walk, R.drawable.sprite_might_guy_run,
        R.drawable.sprite_might_guy_jump, R.drawable.sprite_might_guy_attack, R.drawable.sprite_might_guy_special,
        R.drawable.sprite_might_guy_victory
    )
    val itachiSet = rememberSheetSet(
        R.drawable.sprite_itachi_idle, R.drawable.sprite_itachi_walk, R.drawable.sprite_itachi_run,
        R.drawable.sprite_itachi_jump, R.drawable.sprite_itachi_attack, R.drawable.sprite_itachi_special,
        R.drawable.sprite_itachi_victory
    )
    val painSet = rememberSheetSet(
        R.drawable.sprite_pain_idle, R.drawable.sprite_pain_walk, R.drawable.sprite_pain_run,
        R.drawable.sprite_pain_jump, R.drawable.sprite_pain_attack, R.drawable.sprite_pain_special,
        R.drawable.sprite_pain_victory
    )
    val deidaraSet = rememberSheetSet(
        R.drawable.sprite_deidara_idle, R.drawable.sprite_deidara_walk, R.drawable.sprite_deidara_run,
        R.drawable.sprite_deidara_jump, R.drawable.sprite_deidara_attack, R.drawable.sprite_deidara_special,
        R.drawable.sprite_deidara_victory
    )
    val sasoriSet = rememberSheetSet(
        R.drawable.sprite_sasori_idle, R.drawable.sprite_sasori_walk, R.drawable.sprite_sasori_run,
        R.drawable.sprite_sasori_jump, R.drawable.sprite_sasori_attack, R.drawable.sprite_sasori_special,
        R.drawable.sprite_sasori_victory
    )
    val kisameSet = rememberSheetSet(
        R.drawable.sprite_kisame_idle, R.drawable.sprite_kisame_walk, R.drawable.sprite_kisame_run,
        R.drawable.sprite_kisame_jump, R.drawable.sprite_kisame_attack, R.drawable.sprite_kisame_special,
        R.drawable.sprite_kisame_victory
    )
    val madaraSet = rememberSheetSet(
        R.drawable.sprite_madara_idle, R.drawable.sprite_madara_walk, R.drawable.sprite_madara_run,
        R.drawable.sprite_madara_jump, R.drawable.sprite_madara_attack, R.drawable.sprite_madara_special,
        R.drawable.sprite_madara_victory
    )
    val minatoSet = rememberSheetSet(
        R.drawable.sprite_minato_idle, R.drawable.sprite_minato_walk, R.drawable.sprite_minato_run,
        R.drawable.sprite_minato_jump, R.drawable.sprite_minato_attack, R.drawable.sprite_minato_special,
        R.drawable.sprite_minato_victory
    )
    val jiraiyaSet = rememberSheetSet(
        R.drawable.sprite_jiraiya_idle, R.drawable.sprite_jiraiya_walk, R.drawable.sprite_jiraiya_run,
        R.drawable.sprite_jiraiya_jump, R.drawable.sprite_jiraiya_attack, R.drawable.sprite_jiraiya_special,
        R.drawable.sprite_jiraiya_victory
    )
    val gaaraSet = rememberSheetSet(
        R.drawable.sprite_gaara_idle, R.drawable.sprite_gaara_walk, R.drawable.sprite_gaara_run,
        R.drawable.sprite_gaara_jump, R.drawable.sprite_gaara_attack, R.drawable.sprite_gaara_special,
        R.drawable.sprite_gaara_victory
    )

    val bShukaku = ImageBitmap.imageResource(R.drawable.bijuu_shukaku)
    val bMatatabi = ImageBitmap.imageResource(R.drawable.bijuu_matatabi)
    val bIsobu = ImageBitmap.imageResource(R.drawable.bijuu_isobu)
    val bSonGoku = ImageBitmap.imageResource(R.drawable.bijuu_son_goku)
    val bKokuo = ImageBitmap.imageResource(R.drawable.bijuu_kokuo)
    val bSaiken = ImageBitmap.imageResource(R.drawable.bijuu_saiken)
    val bChomei = ImageBitmap.imageResource(R.drawable.bijuu_chomei)
    val bGyuki = ImageBitmap.imageResource(R.drawable.bijuu_gyuki)
    val bKurama = ImageBitmap.imageResource(R.drawable.bijuu_kurama)
    val bJuubi = ImageBitmap.imageResource(R.drawable.bijuu_juubi)

    val watchtower = ImageBitmap.imageResource(R.drawable.img_arena_watchtower_1796409122451)
    val eclipse = ImageBitmap.imageResource(R.drawable.img_arena_eclipse_1796409138555)

    val customVersion = if (customRepo != null) {
        val v by customRepo.version.collectAsState()
        v
    } else 0

    return remember(kIdle, aIdle, narutoSet, madaraSet, bKurama, bJuubi, watchtower, eclipse, customRepo, customVersion) {
        val allSheetSets = mapOf(
            "naruto" to narutoSet,
            "sasuke" to sasukeSet,
            "sakura" to sakuraSet,
            "kakashi" to kakashiSet,
            "rock_lee" to rockLeeSet,
            "might_guy" to mightGuySet,
            "itachi" to itachiSet,
            "pain" to painSet,
            "deidara" to deidaraSet,
            "sasori" to sasoriSet,
            "kisame" to kisameSet,
            "madara" to madaraSet,
            "minato" to minatoSet,
            "jiraiya" to jiraiyaSet,
            "gaara" to gaaraSet
        )
        val bijuuMap = mapOf(
            "shukaku" to bShukaku,
            "matatabi" to bMatatabi,
            "isobu" to bIsobu,
            "son_goku" to bSonGoku,
            "kokuo" to bKokuo,
            "saiken" to bSaiken,
            "chomei" to bChomei,
            "gyuki" to bGyuki,
            "kurama" to bKurama,
            "juubi" to bJuubi
        )
        val customMap = if (customRepo != null) {
            CharacterCatalog.playableCharacters.map { it.id }.associateWith { cid ->
                buildMap {
                    SpriteAnimSlot.entries.forEach { slot ->
                        customRepo.getCustomBitmap(cid, slot)?.let { put(slot, it) }
                    }
                }
            }.filterValues { it.isNotEmpty() }
        } else emptyMap()

        ArenaGraphicBundle(
            characterSprites = allSheetSets,
            kaelenSprites = CharacterSpriteSet(
                idle = kIdle,
                walk = kRun,
                run = kRun,
                jump = kJump,
                attack = kAttack,
                special = kAttack,
                hit = kHit,
                endPose = kVictory
            ),
            anbuSprites = CharacterSpriteSet(
                idle = aIdle,
                walk = aRun,
                run = aRun,
                jump = aJump,
                attack = aAttack,
                special = aAttack,
                hit = aHit,
                endPose = aKo
            ),
            watchtowerBg = watchtower,
            eclipseBg = eclipse,
            customSprites = customMap,
            bijuuSprites = bijuuMap
        )
    }
}
