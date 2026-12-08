package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppLanguage
import com.example.data.BattleRewardSummary
import com.example.data.BijuuCatalog
import com.example.data.CharacterCatalog
import com.example.data.CustomSpriteRepository
import com.example.data.EquipmentCatalog
import com.example.data.GameDifficulty
import com.example.data.PlayerProgress
import com.example.data.ProgressRepository
import com.example.data.SkillTreeCatalog
import com.example.data.SpriteAnimSlot
import com.example.data.SquadRules
import com.example.data.StageCatalog
import com.example.data.TrainingResourceCatalog
import com.example.data.calculateBattleStarRating
import com.example.engine.CombatEngine
import com.example.engine.CombatInputState
import com.example.engine.FighterActionState
import com.example.engine.SquadCompanionSpec
import com.example.multiplayer.ConnectionStatus
import com.example.multiplayer.InputEdgeTracker
import com.example.multiplayer.LobbySyncState
import com.example.multiplayer.MpPacket
import com.example.multiplayer.MpPacketCodec
import com.example.multiplayer.MultiplayerBattleCoordinator
import com.example.multiplayer.MultiplayerMode
import com.example.multiplayer.MultiplayerRole
import com.example.multiplayer.WifiDirectManager
import com.example.ui.GameScreen
import com.example.ui.GearScreenMode
import com.example.ui.arena.ArenaGraphicBundle
import com.example.ui.arena.portraitResIdFor
import com.example.ui.arena.rememberArenaGraphicBundle
import com.example.ui.screens.BattleArenaScreen
import com.example.ui.screens.CharacterCreationScreen
import com.example.ui.screens.CharacterSelectionScreen
import com.example.ui.screens.CharacterStatusScreen
import com.example.ui.screens.LocalMultiplayerScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SquadAndBijuuScreen
import com.example.ui.screens.StageSelectionScreen
import com.example.ui.theme.KemKageTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w800dp-h400dp-land")
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `app name is KemKage`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("KemKage", appName)
    }

    @Test
    fun `all Konoha village, sprite frames and portrait drawables decode locally`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val resIds = listOf(
            R.drawable.bg_konoha_village,
            R.drawable.bg_stage_map,
            R.drawable.img_kemkage_logo,
            R.drawable.kemkage_launcher_logo,
            R.drawable.stage_medallion_one,
            R.drawable.frame_stage_medallion,
            R.drawable.frame_boss_medallion,
            R.drawable.portrait_naruto,
            R.drawable.portrait_sasuke,
            R.drawable.portrait_sakura,
            R.drawable.portrait_kakashi,
            R.drawable.portrait_rock_lee,
            R.drawable.portrait_might_guy,
            R.drawable.portrait_itachi,
            R.drawable.portrait_pain,
            R.drawable.portrait_deidara,
            R.drawable.portrait_sasori,
            R.drawable.portrait_kisame,
            R.drawable.portrait_madara,
            R.drawable.portrait_minato,
            R.drawable.portrait_jiraiya,
            R.drawable.portrait_gaara,
            R.drawable.sprite_naruto_idle,
            R.drawable.sprite_naruto_walk,
            R.drawable.sprite_naruto_run,
            R.drawable.sprite_naruto_jump,
            R.drawable.sprite_naruto_attack,
            R.drawable.sprite_naruto_special,
            R.drawable.sprite_naruto_victory,
            R.drawable.sprite_madara_special,
            R.drawable.sprite_kaelen_idle,
            R.drawable.sprite_anbu_idle,
            R.drawable.img_arena_watchtower_1796409122451,
            R.drawable.img_arena_eclipse_1796409138555,
            R.drawable.bijuu_shukaku,
            R.drawable.bijuu_matatabi,
            R.drawable.bijuu_isobu,
            R.drawable.bijuu_son_goku,
            R.drawable.bijuu_kokuo,
            R.drawable.bijuu_saiken,
            R.drawable.bijuu_chomei,
            R.drawable.bijuu_gyuki,
            R.drawable.bijuu_kurama,
            R.drawable.bijuu_juubi
        )
        resIds.forEach { id ->
            val bmp = BitmapFactory.decodeResource(context.resources, id)
            assertNotNull("Drawable $id failed to decode", bmp)
            assertTrue("Drawable $id has zero dimensions", bmp.width > 0 && bmp.height > 0)
        }
        val bijuuResIds = listOf(
            R.drawable.bijuu_shukaku,
            R.drawable.bijuu_matatabi,
            R.drawable.bijuu_isobu,
            R.drawable.bijuu_son_goku,
            R.drawable.bijuu_kokuo,
            R.drawable.bijuu_saiken,
            R.drawable.bijuu_chomei,
            R.drawable.bijuu_gyuki,
            R.drawable.bijuu_kurama,
            R.drawable.bijuu_juubi
        )
        bijuuResIds.forEach { id ->
            val bmp = BitmapFactory.decodeResource(context.resources, id)
            assertTrue("Bijuu sprite $id must keep outer corners transparent", android.graphics.Color.alpha(bmp.getPixel(0, 0)) < 16)
        }
    }

    @Test
    fun `scenario 1 and 2 character creation validates inputs and persists profile across launches`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ProgressRepository(context)
        runBlocking { repo.persistNow(PlayerProgress()) }

        var createdCount = 0
        composeRule.setContent {
            KemKageTheme {
                CharacterCreationScreen(
                    onCreateProfile = { name, age ->
                        val ok = repo.createProfile(name, age)
                        if (ok) createdCount++
                        ok
                    }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("kemkage_logo_image").assertIsDisplayed()

        // Empty submission shows validation error
        composeRule.onNodeWithTag("create_character_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("creation_error_text").assertIsDisplayed()
        assertEquals(0, createdCount)

        // Valid name and age saves profile
        composeRule.onNodeWithTag("player_name_input").performTextInput("Boruto")
        composeRule.onNodeWithTag("player_age_input").performTextInput("12")
        composeRule.onNodeWithTag("create_character_button").performClick()
        composeRule.waitForIdle()

        assertEquals(1, createdCount)
        assertTrue(repo.progress.value.profileCreated)
        assertEquals("Boruto", repo.progress.value.playerName)
        assertEquals(12, repo.progress.value.playerAge)

        // Persist explicitly & reload in a new ProgressRepository instance -> profile stays created
        runBlocking {
            repo.persistNow(repo.progress.value)
            val repo2 = ProgressRepository(context)
            repo2.loadBlocking()
            assertTrue(repo2.progress.value.profileCreated)
            assertEquals("Boruto", repo2.progress.value.playerName)
            assertEquals(12, repo2.progress.value.playerAge)
            repo2.persistNow(PlayerProgress())
        }
    }

    @Test
    fun `scenario 3 4 and 5 main menu navigation arrows selection and locked character behavior`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ProgressRepository(context)
        runBlocking { repo.persistNow(PlayerProgress(profileCreated = true, playerName = "Naruto", playerAge = 12)) }

        var navigatedTo: GameScreen? = null
        var activeProgress = repo.progress.value

        composeRule.setContent {
            KemKageTheme {
                MainMenuScreen(
                    progress = activeProgress,
                    onSelectCharacter = { id ->
                        val ok = repo.selectCharacter(id)
                        activeProgress = repo.progress.value
                        ok
                    },
                    onNavigate = { navigatedTo = it }
                )
            }
        }
        composeRule.waitForIdle()

        // New KemKage logo image is displayed
        composeRule.onNodeWithTag("kemkage_logo_image").assertIsDisplayed()

        // Default character is free Child Naruto Uzumaki
        composeRule.onNodeWithTag("displayed_character_name").assertIsDisplayed()
        composeRule.onNodeWithText("CHILD NARUTO UZUMAKI").assertIsDisplayed()
        composeRule.onNodeWithTag("select_character_button").assertIsNotEnabled() // Already selected

        // Next character arrow cycles to Sakura (locked until Stage 2)
        composeRule.onNodeWithTag("next_character_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("SAKURA HARUNO").assertIsDisplayed()
        composeRule.onNodeWithTag("locked_character_badge").assertIsDisplayed()
        assertFalse("Locked character must reject selection", repo.selectCharacter("sakura"))

        // Previous character arrow returns to Child Naruto Uzumaki
        composeRule.onNodeWithTag("prev_character_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("CHILD NARUTO UZUMAKI").assertIsDisplayed()

        // Verify all 6 menu navigation options
        composeRule.onNodeWithTag("enter_battle_button").performClick()
        assertEquals(GameScreen.StageSelection, navigatedTo)

        composeRule.onNodeWithTag("local_multiplayer_button").performClick()
        assertEquals(GameScreen.LocalMultiplayer, navigatedTo)

        composeRule.onNodeWithTag("settings_menu_button").performClick()
        assertEquals(GameScreen.Settings, navigatedTo)

        composeRule.onNodeWithTag("skill_tree_menu_button").performClick()
        assertEquals(GameScreen.SkillTree, navigatedTo)

        composeRule.onNodeWithTag("gear_upgrade_menu_button").performClick()
        assertEquals(GameScreen.CharacterStatus(GearScreenMode.UPGRADE), navigatedTo)

        composeRule.onNodeWithTag("squad_bijuu_menu_button").performClick()
        assertEquals(GameScreen.SquadAndBijuu, navigatedTo)

        composeRule.onNodeWithTag("store_menu_button").performClick()
        assertEquals(GameScreen.CharacterStatus(GearScreenMode.STORE), navigatedTo)
    }

    @Test
    fun `scenario 6 7 8 and 10 500-stage progression with 1v1 to 1v5 unlocks sequentially and preserves save`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ProgressRepository(context)
        runBlocking {
            repo.persistNow(PlayerProgress(profileCreated = true, playerName = "KonohaHero", playerAge = 15))
        }

        assertEquals(500, StageCatalog.stages.size)
        assertEquals(listOf(5, 10), StageCatalog.stages.take(10).filter { it.enemy.isBoss }.map { it.stageNumber })
        assertEquals(1, StageCatalog.stages[0].enemyCount)    // Stage 1: 1v1
        assertEquals(2, StageCatalog.stages[10].enemyCount)   // Stage 11: 1v2
        assertEquals(3, StageCatalog.stages[40].enemyCount)   // Stage 41: 1v3
        assertEquals(4, StageCatalog.stages[100].enemyCount)  // Stage 101: 1v4
        assertEquals(5, StageCatalog.stages[220].enemyCount)  // Stage 221: 1v5
        assertEquals(5, StageCatalog.stages[499].enemyCount)  // Stage 500: 1v5
        assertEquals(0, repo.progress.value.highestUnlockedStageIndex)

        // Stage 1 win unlocks Stage 2 and Kaelen
        val s1Summary = repo.recordBattleOutcome(StageCatalog.stages[0], victory = true, maxCombo = 5, remainingHp = 180f, maxHp = 200f)
        assertEquals(1, s1Summary.stageNumber)
        assertEquals(3, s1Summary.earnedStars)
        assertFalse(s1Summary.isGoldenPerfectStars)
        assertEquals(1, repo.progress.value.highestUnlockedStageIndex)
        assertTrue("kaelen" in repo.progress.value.unlockedCharacterIds)

        // Unlock remaining starter stages 2..10 sequentially -> also unlocks Stage 11 (1v2)!
        for (i in 1..8) {
            repo.recordBattleOutcome(StageCatalog.stages[i], victory = true, maxCombo = 4, remainingHp = 100f, maxHp = 100f)
            assertEquals(i + 1, repo.progress.value.highestUnlockedStageIndex)
        }
        // Stage 10 boss win unlocks Madara and advances highestUnlockedStageIndex to Stage 11 (index 10)
        repo.recordBattleOutcome(StageCatalog.stages[9], victory = true, maxCombo = 8, remainingHp = 100f, maxHp = 100f)
        assertEquals(10, repo.progress.value.highestUnlockedStageIndex)
        assertTrue("madara" in repo.progress.value.unlockedCharacterIds)

        // Replay Stage 1 with lower stars -> never downgrades best stars or unlocks
        repo.recordBattleOutcome(StageCatalog.stages[0], victory = true, maxCombo = 1, remainingHp = 30f, maxHp = 200f)
        assertEquals(10, repo.progress.value.highestUnlockedStageIndex)
        assertEquals(3, repo.progress.value.bestStarsForStage("stage_1"))

        // Verify StageSelectionScreen renders Stage 1 enabled, Stage 2 locked when index == 0, and chapter tabs switch to 1v5
        composeRule.setContent {
            KemKageTheme {
                StageSelectionScreen(
                    progress = PlayerProgress(profileCreated = true, highestUnlockedStageIndex = 0),
                    onStartBattle = {},
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stage_button_stage_1").performScrollTo().assertIsEnabled()
        composeRule.onNodeWithTag("stage_button_stage_2").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithTag("stage_chapters_row").performScrollToNode(hasTestTag("chapter_tab_25"))
        composeRule.onNodeWithTag("chapter_tab_25").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stage_button_stage_251").assertExists()
    }

    @Test
    fun `scenario 9 all star rating tiers and golden perfect 100 percent HP rewards UI work cleanly`() {
        assertEquals(0 to false, calculateBattleStarRating(victory = false, remainingHp = 120f, maxHp = 200f))
        assertEquals(1 to false, calculateBattleStarRating(victory = true, remainingHp = 99f, maxHp = 200f))
        assertEquals(2 to false, calculateBattleStarRating(victory = true, remainingHp = 100f, maxHp = 200f))
        assertEquals(2 to false, calculateBattleStarRating(victory = true, remainingHp = 168f, maxHp = 200f))
        assertEquals(3 to false, calculateBattleStarRating(victory = true, remainingHp = 170f, maxHp = 200f))
        assertEquals(3 to true, calculateBattleStarRating(victory = true, remainingHp = 200f, maxHp = 200f))

        val goldenSummary = BattleRewardSummary(
            stageNumber = 1,
            stageTitle = "Konoha Training Grounds",
            enemyName = "Shadow ANBU Operative",
            victory = true,
            remainingHpPercent = 100,
            earnedStars = 3,
            isGoldenPerfectStars = true,
            goldEarned = 130,
            xpEarned = 100,
            oldLevel = 1,
            newLevel = 2,
            skillPointsGained = 1,
            unlockedNextStageTitle = "Stage 2: Cherry Blossom Spar",
            newlyUnlockedCharacters = listOf("Kaelen Kurosawa"),
            maxCombo = 5,
            stageIndex = 0
        )

        var action = ""
        composeRule.setContent {
            KemKageTheme {
                RewardsScreen(
                    summary = goldenSummary,
                    canAdvanceNextStage = true,
                    onNextStage = { action = "next" },
                    onReplayStage = { action = "replay" },
                    onReturnMainMenu = { action = "menu" }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("rewards_stars_row").assertIsDisplayed()
        composeRule.onNodeWithTag("golden_perfect_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("rewards_next_stage_button")
            .performScrollTo()
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()
        composeRule.waitForIdle()
        assertEquals("next", action)
        composeRule.onNodeWithTag("rewards_replay_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("replay", action)
        composeRule.onNodeWithTag("rewards_main_menu_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("menu", action)
    }

    @Test
    fun `naruto shippuden roster characters are playable and balanced`() {
        val playableIds = CharacterCatalog.playableCharacters.map { it.id }.toSet()
        assertTrue(playableIds.containsAll(listOf("naruto", "sasuke", "kakashi", "itachi", "madara", "minato", "gaara", "kaelen")))
        CharacterCatalog.playableCharacters.forEach { hero ->
            assertTrue("${hero.id} attack should be balanced", hero.baseAttack in 22..32)
            assertTrue("${hero.id} HP should be balanced", hero.baseHp in 200..260)
            assertTrue(hero.abilities.specialName.isNotBlank())
            assertTrue(hero.abilities.techniqueName.isNotBlank())
        }
    }

    @Test
    fun `naruto shadow clone jutsu, itachi amaterasu and genjutsu apply real gameplay effects`() {
        val stage = StageCatalog.stages.first()

        // Naruto: Shadow Clone Jutsu spawns 2 clones and damages enemy
        val naruto = CharacterCatalog.getById("naruto")
        val narutoEngine = CombatEngine(stage, naruto, PlayerProgress(selectedCharacterId = "naruto").computeStats(), GameDifficulty.CHUNIN)
        narutoEngine.player.x = narutoEngine.enemy.x - 160f
        narutoEngine.player.chakra = 100f
        val hpBeforeClones = narutoEngine.enemy.hp
        narutoEngine.step(0.016f, CombatInputState(secondaryPressed = true))
        assertEquals("Shadow Clone Jutsu should spawn 2 clones", 2, narutoEngine.clones.size)
        repeat(25) { narutoEngine.step(0.02f, CombatInputState()) }
        assertTrue("Shadow clones should damage enemy", narutoEngine.enemy.hp < hpBeforeClones)

        // Itachi: Amaterasu spawns burn zone and Genjutsu stuns target
        val itachi = CharacterCatalog.getById("itachi")
        val itachiEngine = CombatEngine(stage, itachi, PlayerProgress(selectedCharacterId = "itachi").computeStats(), GameDifficulty.CHUNIN)
        itachiEngine.player.x = itachiEngine.enemy.x - 150f
        itachiEngine.player.chakra = 100f
        itachiEngine.step(0.016f, CombatInputState(specialPressed = true))
        assertEquals("Amaterasu should spawn BurnZone", 1, itachiEngine.burnZones.size)
        val hpBeforeBurn = itachiEngine.enemy.hp
        repeat(35) { itachiEngine.step(0.02f, CombatInputState()) }
        assertTrue("Amaterasu black flames should tick damage", itachiEngine.enemy.hp < hpBeforeBurn)

        itachiEngine.player.chakra = 100f
        itachiEngine.player.x = itachiEngine.enemy.x - 160f
        itachiEngine.step(0.016f, CombatInputState(secondaryPressed = true))
        repeat(20) { itachiEngine.step(0.02f, CombatInputState()) }
        assertTrue("Tsukuyomi Genjutsu should stun target", itachiEngine.enemy.stunTimer > 0f)
    }

    @Test
    fun `custom sprite repository imports PNG locally and lists missing official expansion assets`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CustomSpriteRepository(context)
        repo.clearCustomSprites("naruto")
        repo.clearCustomSprites("tailed_beasts")

        val missingBefore = repo.getMissingOfficialAssetsSummary().first { it.characterId == "tailed_beasts" }
        assertEquals(7, missingBefore.expectedFilenames.size)
        assertTrue(missingBefore.expectedFilenames.contains("tailed_beasts_idle.png"))

        val tempFile = File(context.cacheDir, "test_beast_idle.png")
        val bmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        FileOutputStream(tempFile).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }

        val ok = repo.importSpriteFromUri("tailed_beasts", SpriteAnimSlot.IDLE, Uri.fromFile(tempFile))
        assertTrue(ok)
        assertTrue(repo.hasCustomSprite("tailed_beasts", SpriteAnimSlot.IDLE))
        assertNotNull(repo.getCustomBitmap("tailed_beasts", SpriteAnimSlot.IDLE))

        val missingAfter = repo.getMissingOfficialAssetsSummary().first { it.characterId == "tailed_beasts" }
        assertEquals(1, missingAfter.importedCount)
        assertFalse(missingAfter.expectedFilenames.contains("tailed_beasts_idle.png"))
        repo.clearCustomSprites("tailed_beasts")
    }

    @Test
    fun `multiplayer packet codec, input deduplication, 1v1 pvp and 2p vs boss sync cleanly`() {
        val tracker = InputEdgeTracker()
        val p1 = MpPacket.ClientInput(seq = 1, moveX = 0.5f, jumpSeq = 0, normalSeq = 1, specialSeq = 0, secondarySeq = 0, ultimateSeq = 0, dodgeSeq = 0, transformSeq = 0, blockHeld = false)
        val first = tracker.consume(p1)
        assertNotNull(first)
        assertTrue(first!!.normalPressed)
        assertNull(tracker.consume(p1))
        val p2 = p1.copy(seq = 2, moveX = 1.0f)
        val second = tracker.consume(p2)!!
        assertFalse(second.normalPressed)
        assertEquals(1.0f, second.moveX, 0.01f)

        val lobby = LobbySyncState(MultiplayerMode.COOP_2P_BOSS, hostCharId = "naruto", clientCharId = "sasuke", hostReady = true, clientReady = true, matchStarted = true)
        val hostCoord = MultiplayerBattleCoordinator(null, MultiplayerRole.HOST, lobby)
        val clientCoord = MultiplayerBattleCoordinator(null, MultiplayerRole.CLIENT, lobby)

        assertNotNull("2P vs Boss must spawn ally fighter", hostCoord.engine.ally)
        assertTrue("Co-op boss should have boosted HP", hostCoord.engine.enemy.maxHp > 1500f)

        hostCoord.onHostReceivedClientInput(MpPacket.ClientInput(10, moveX = -1f, jumpSeq = 0, normalSeq = 1, specialSeq = 0, secondarySeq = 0, ultimateSeq = 0, dodgeSeq = 0, transformSeq = 0, blockHeld = false))
        hostCoord.stepFrame(0.016f, CombatInputState(moveX = 1f, specialPressed = true))
        val snap = hostCoord.buildAuthoritativeSnapshot()
        val encoded = MpPacketCodec.encode(snap)
        val decoded = MpPacketCodec.decode(encoded) as MpPacket.BattleSnapshot

        clientCoord.applySnapshotToClient(decoded)
        assertEquals(hostCoord.engine.player.x, clientCoord.engine.player.x, 0.5f)
        assertEquals(hostCoord.engine.ally!!.x, clientCoord.engine.ally!!.x, 0.5f)
        assertEquals(hostCoord.engine.enemy.hp, clientCoord.engine.enemy.hp, 0.5f)
        assertEquals(hostCoord.engine.projectiles.size, clientCoord.engine.projectiles.size)

        hostCoord.dispose()
        clientCoord.dispose()
    }

    @Test
    fun `progress serialization round trip and legacy migration preserve all save data`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ProgressRepository(context)
        val original = PlayerProgress(
            profileCreated = true,
            playerName = "ItachiFan",
            playerAge = 18,
            level = 4,
            xp = 120,
            gold = 450,
            skillPoints = 2,
            unlockedSkillIds = setOf("tai_1", "nin_1"),
            unlockedCharacterIds = setOf("naruto", "sasuke"),
            selectedCharacterId = "sasuke",
            equippedWeaponId = "blood_katana",
            ownedEquipmentIds = setOf("iron_kunai", "blood_katana", "genin_vest", "ash_seal"),
            equipmentLevels = mapOf("iron_kunai" to 1, "blood_katana" to 3, "genin_vest" to 2, "ash_seal" to 1),
            highestUnlockedStageIndex = 5,
            defeatedStageIds = setOf("stage_1", "stage_2"),
            stageBestStars = mapOf("stage_1" to 3, "stage_2" to 2),
            stagePerfectStars = setOf("stage_1"),
            totalWins = 5,
            difficulty = GameDifficulty.KAGE
        )
        val json = repo.serialize(original)
        val restored = repo.deserialize(json)
        assertEquals(original, restored)

        // Legacy v1 save (no profileCreated/playerName fields, level=3, totalWins=4) -> never wiped
        val legacyJson = """{"level":3,"gold":900,"totalWins":4,"selectedCharacterId":"sasuke"}"""
        val migrated = repo.deserialize(legacyJson)
        assertTrue(migrated.profileCreated)
        assertEquals(3, migrated.level)
        assertEquals(900, migrated.gold)
        assertTrue("sasuke" in migrated.unlockedCharacterIds)
    }

    @Test
    fun `combat engine executes melee combo, special projectile, and victory pose with VFX`() {
        val stage = StageCatalog.stages.first()
        val hero = CharacterCatalog.getById("kaelen")
        val progress = PlayerProgress(unlockedSkillIds = setOf("tai_1", "nin_1"))
        val engine = CombatEngine(stage, hero, progress.computeStats(), GameDifficulty.CHUNIN)

        engine.player.x = engine.enemy.x - 80f
        val initialEnemyHp = engine.enemy.hp

        engine.step(0.016f, CombatInputState(normalPressed = true))
        assertEquals(FighterActionState.ATTACK_1, engine.player.actionState)
        repeat(15) {
            engine.step(0.02f, CombatInputState())
        }
        assertTrue("Enemy should take melee damage", engine.enemy.hp < initialEnemyHp)

        engine.player.x = engine.enemy.x - 240f
        val hpBeforeSpecial = engine.enemy.hp
        engine.player.chakra = 80f
        engine.step(0.016f, CombatInputState(specialPressed = true))
        assertTrue("Special should spawn projectile", engine.projectiles.isNotEmpty())
        repeat(25) {
            engine.step(0.02f, CombatInputState())
        }
        assertTrue("Special projectile should damage enemy", engine.enemy.hp < hpBeforeSpecial)

        engine.enemy.hp = 10f
        engine.player.x = engine.enemy.x - 90f
        engine.player.chakra = 100f
        engine.step(0.016f, CombatInputState(ultimatePressed = true))
        assertTrue("Ultimate should spawn lightning arcs", engine.lightningArcs.isNotEmpty())
        assertTrue("Ultimate should spawn explosion rings", engine.explosionRings.isNotEmpty())
        repeat(20) {
            engine.step(0.02f, CombatInputState())
        }
        assertTrue(engine.battleFinished)
        assertTrue(engine.playerWon)
        assertEquals(FighterActionState.VICTORY, engine.player.actionState)
        assertEquals(FighterActionState.KO, engine.enemy.actionState)
    }

    @Test
    fun `boss enters phase 2 below 50 percent hp`() {
        val bossStage = StageCatalog.stages.first { it.enemy.isBoss }
        val hero = CharacterCatalog.getById("kaelen")
        val engine = CombatEngine(bossStage, hero, PlayerProgress().computeStats(), GameDifficulty.CHUNIN)

        assertEquals(1, engine.enemy.bossPhase)
        engine.enemy.hp = engine.enemy.maxHp * 0.45f
        engine.step(0.016f, CombatInputState())
        assertEquals(2, engine.enemy.bossPhase)
        assertTrue(engine.enemy.superArmor)
    }

    @Test
    fun `skill tree prerequisites and equipment upgrades compute higher stats`() {
        val base = PlayerProgress()
        val baseStats = base.computeStats()

        val upgraded = base.copy(
            unlockedSkillIds = setOf("tai_1", "chk_1"),
            equippedWeaponId = "blood_katana",
            equipmentLevels = mapOf("blood_katana" to 3, "genin_vest" to 1, "ash_seal" to 1)
        )
        val upStats = upgraded.computeStats()
        assertTrue(upStats.attack > baseStats.attack)
        assertTrue(upStats.maxHp > baseStats.maxHp)
        assertTrue(upStats.defense > baseStats.defense)
        assertFalse(SkillTreeCatalog.getById("nin_3")!!.prerequisiteId == null)
        assertTrue(EquipmentCatalog.getById("blood_katana").atkAt(3) > EquipmentCatalog.getById("blood_katana").atkAt(1))
    }

    @Test
    fun `language selection persists across serialize, deserialize and resetProgress`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ProgressRepository(context)
        val arabicProgress = PlayerProgress(
            profileCreated = true,
            playerName = "Boruto",
            playerAge = 12,
            language = AppLanguage.AR
        )
        val json = repo.serialize(arabicProgress)
        val restored = repo.deserialize(json)
        assertEquals(AppLanguage.AR, restored.language)

        runBlocking { repo.persistNow(arabicProgress) }
        repo.resetProgress()
        assertEquals(AppLanguage.AR, repo.progress.value.language)
        runBlocking { repo.persistNow(PlayerProgress()) }
    }

    @Test
    fun `main menu removes upload button, shows Arabic toggle and keeps showcase left and menu right under RTL`() {
        val arabicProgress = PlayerProgress(
            profileCreated = true,
            playerName = "ناروتو",
            playerAge = 14,
            language = AppLanguage.AR
        )
        var toggleCalls = 0
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KemKageTheme {
                    MainMenuScreen(
                        progress = arabicProgress,
                        onSelectCharacter = { true },
                        onToggleLanguage = { toggleCalls++ },
                        onNavigate = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("custom_sprites_button").assertDoesNotExist()
        composeRule.onNodeWithTag("language_toggle_button").assertIsDisplayed().performClick()
        assertEquals(1, toggleCalls)
        composeRule.onNodeWithText("ابدأ القتال").assertIsDisplayed()

        val showcaseLeft = composeRule.onNodeWithTag("displayed_character_name").getUnclippedBoundsInRoot().left
        val menuLeft = composeRule.onNodeWithTag("enter_battle_button").getUnclippedBoundsInRoot().left
        assertTrue(
            "Character showcase ($showcaseLeft) must stay strictly LEFT of battle menu ($menuLeft)",
            showcaseLeft < menuLeft
        )
    }

    @Test
    fun `character selection removes image upload buttons and localizes in Arabic`() {
        val arabicProgress = PlayerProgress(
            profileCreated = true,
            playerName = "ناروتو",
            playerAge = 14,
            language = AppLanguage.AR
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KemKageTheme {
                    CharacterSelectionScreen(
                        progress = arabicProgress,
                        onSelectCharacter = {},
                        onBack = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("missing_assets_button").assertDoesNotExist()
        composeRule.onNodeWithTag("import_sprites_special").assertDoesNotExist()
        composeRule.onNodeWithText("قائمة النينجا").assertIsDisplayed()
    }

    @Test
    fun `battle arena keeps movement joystick left and attack cluster right under RTL Arabic`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val stage = StageCatalog.stages.first()
        val hero = CharacterCatalog.getById("naruto")
        val stats = PlayerProgress().computeStats()
        val engine = CombatEngine(stage, hero, stats, GameDifficulty.CHUNIN)
        val spriteRepo = CustomSpriteRepository(context)

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KemKageTheme {
                    BattleArenaScreen(
                        stage = stage,
                        stats = stats,
                        engine = engine,
                        customSpriteRepository = spriteRepo,
                        language = AppLanguage.AR,
                        onBattleComplete = { _, _, _, _ -> },
                        onRetreat = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        val joystickBounds = composeRule.onNodeWithTag("virtual_joystick").getUnclippedBoundsInRoot()
        val attackBounds = composeRule.onNodeWithTag("attack_button").getUnclippedBoundsInRoot()
        assertTrue(
            "Movement joystick (${joystickBounds.left}) must stay strictly LEFT of attack button (${attackBounds.left})",
            joystickBounds.left < attackBounds.left
        )
    }

    @Test
    fun `all 15 playable characters load clean portraits and bundled combat sprites across states`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        var capturedBundle: ArenaGraphicBundle? = null
        composeRule.setContent {
            capturedBundle = rememberArenaGraphicBundle(null)
        }
        composeRule.waitForIdle()

        val bundle = requireNotNull(capturedBundle) { "ArenaGraphicBundle should be initialized" }
        val statesToCheck = listOf(
            FighterActionState.IDLE,
            FighterActionState.RUN,
            FighterActionState.JUMP,
            FighterActionState.ATTACK_1,
            FighterActionState.SPECIAL,
            FighterActionState.VICTORY
        )
        assertTrue(
            "Expected 15 Naruto characters plus Kaelen",
            CharacterCatalog.playableCharacters.size == 16
        )
        CharacterCatalog.playableCharacters.forEach { hero ->
            val portrait = BitmapFactory.decodeResource(context.resources, portraitResIdFor(hero.id))
            assertNotNull("Portrait for ${hero.id} should decode cleanly", portrait)
            assertTrue("Portrait dimensions should be valid", portrait.width > 0 && portrait.height > 0)
            if (hero.id != "kaelen") {
                assertTrue("Sheet portrait width for ${hero.id} should be >= 200", portrait.width >= 200)
            }

            statesToCheck.forEach { state ->
                val sprite = bundle.spriteForCharacter(hero.id, state, moveSpeedAbs = 250f, maxMoveSpeed = 300f)
                assertNotNull("Combat sprite for ${hero.id} in $state must not be null", sprite)
                assertTrue("Sprite for ${hero.id} should have valid size", sprite!!.width > 0 && sprite.height > 0)
                if (hero.id != "kaelen") {
                    assertTrue("HD combat sprite for ${hero.id} ($state) must have height >= 200 (got ${sprite.height})", sprite.height >= 200)
                }
            }
        }
    }

    @Test
    fun `multiplayer lobby keeps ready, start battle, and leave visible on compact landscape phone for host and client`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val wifiMgr = WifiDirectManager(context)
        val arabicProgress = PlayerProgress(
            profileCreated = true,
            playerName = "ناروتو",
            playerAge = 15,
            language = AppLanguage.AR
        )
        var startTriggered = false

        wifiMgr.setStateForTesting(
            role = MultiplayerRole.HOST,
            status = ConnectionStatus.CONNECTED_LOBBY,
            lobby = LobbySyncState(
                mode = MultiplayerMode.PVP_1V1,
                hostCharId = "naruto",
                clientCharId = "naruto",
                hostReady = false,
                clientReady = true,
                matchStarted = false
            )
        )

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KemKageTheme {
                    Box(modifier = Modifier.size(width = 720.dp, height = 340.dp)) {
                        LocalMultiplayerScreen(
                            progress = arabicProgress,
                            wifiDirectManager = wifiMgr,
                            onStartMultiplayerBattle = { startTriggered = true },
                            onBack = {}
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()

        val readyBoundsHost = composeRule.onNodeWithTag("lobby_ready_button").assertIsDisplayed().getUnclippedBoundsInRoot()
        val startBoundsHost = composeRule.onNodeWithTag("lobby_start_battle_button").assertIsDisplayed().getUnclippedBoundsInRoot()
        composeRule.onNodeWithTag("lobby_leave_button").assertIsDisplayed()
        assertTrue("Host Ready button bottom (${readyBoundsHost.bottom}) must stay inside 340dp viewport", readyBoundsHost.bottom <= 340.dp)
        assertTrue("Host Start Battle bottom (${startBoundsHost.bottom}) must stay inside 340dp viewport", startBoundsHost.bottom <= 340.dp)

        // Start Battle starts disabled until Host marks ready (Client is already ready)
        composeRule.onNodeWithTag("lobby_start_battle_button").assertIsNotEnabled()
        composeRule.onNodeWithTag("lobby_ready_button").performClick()
        composeRule.waitForIdle()
        assertTrue(wifiMgr.lobbyState.value.hostReady)
        composeRule.onNodeWithTag("lobby_start_battle_button").assertIsEnabled().performClick()
        composeRule.waitForIdle()
        assertTrue("Host Start Battle click should launch battle", startTriggered)

        // Verify RECONNECTING keeps lobby panel intact with weak-signal banner instead of dropping to peer discovery
        wifiMgr.setStateForTesting(
            role = MultiplayerRole.CLIENT,
            status = ConnectionStatus.RECONNECTING,
            lobby = LobbySyncState(
                mode = MultiplayerMode.PVP_1V1,
                hostCharId = "naruto",
                clientCharId = "sasuke",
                hostReady = true,
                clientReady = false,
                matchStarted = false
            )
        )
        composeRule.waitForIdle()
        val readyBoundsClient = composeRule.onNodeWithTag("lobby_ready_button").assertIsDisplayed().getUnclippedBoundsInRoot()
        composeRule.onNodeWithTag("lobby_start_battle_button").assertDoesNotExist()
        composeRule.onNodeWithText("الشبكة ضعيفة — جاري إعادة الاتصال...").assertIsDisplayed()
        assertTrue("Client Ready button bottom (${readyBoundsClient.bottom}) must stay inside 340dp viewport", readyBoundsClient.bottom <= 340.dp)

        composeRule.onNodeWithTag("lobby_ready_button").performClick()
        composeRule.waitForIdle()
        assertTrue("Client Ready button click should mark client ready", wifiMgr.lobbyState.value.clientReady)

        wifiMgr.dispose()
    }

    @Test
    fun `squad slots unlock after lv 9, 29, 49, 100 and bijuu can be bought and bonded per character`() {
        assertEquals(0, SquadRules.unlockedSlotsForLevel(9))
        assertEquals(1, SquadRules.unlockedSlotsForLevel(10))
        assertEquals(1, SquadRules.unlockedSlotsForLevel(29))
        assertEquals(2, SquadRules.unlockedSlotsForLevel(30))
        assertEquals(2, SquadRules.unlockedSlotsForLevel(49))
        assertEquals(3, SquadRules.unlockedSlotsForLevel(50))
        assertEquals(3, SquadRules.unlockedSlotsForLevel(99))
        assertEquals(4, SquadRules.unlockedSlotsForLevel(100))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ProgressRepository(context)
        runBlocking {
            repo.persistNow(
                PlayerProgress(
                    profileCreated = true,
                    playerName = "KageSquad",
                    playerAge = 16,
                    level = 100,
                    gold = 25000,
                    unlockedCharacterIds = setOf("naruto", "sasuke", "kakashi", "itachi", "minato"),
                    selectedCharacterId = "naruto"
                )
            )
        }

        assertTrue(repo.assignSquadMember(0, "sasuke"))
        assertTrue(repo.assignSquadMember(1, "kakashi"))
        assertTrue(repo.assignSquadMember(2, "itachi"))
        assertTrue(repo.assignSquadMember(3, "minato"))
        assertEquals(listOf("sasuke", "kakashi", "itachi", "minato"), repo.progress.value.activeSquadCharacterIds())

        val shukaku = BijuuCatalog.getById("shukaku")!!
        val kurama = BijuuCatalog.getById("kurama")!!
        val baseStats = repo.progress.value.computeStats("naruto")
        assertTrue(repo.buyAndAssignBijuu(kurama, "naruto"))
        assertTrue(repo.buyAndAssignBijuu(shukaku, "sasuke"))
        val boostedStats = repo.progress.value.computeStats("naruto")
        assertTrue("Kurama must increase attack & HP", boostedStats.attack > baseStats.attack && boostedStats.maxHp > baseStats.maxHp)
        assertEquals("kurama", repo.progress.value.assignedBijuuByCharacter["naruto"])
        assertEquals("shukaku", repo.progress.value.assignedBijuuByCharacter["sasuke"])

        val json = repo.serialize(repo.progress.value)
        val restored = repo.deserialize(json)
        assertEquals(repo.progress.value, restored)
    }

    @Test
    fun `1v5 combat mirrors squad allies 1-for-1 on enemy side and weak rank-1 allies scale with rank`() {
        val stage1v5 = StageCatalog.stages[299] // Stage 300 -> 1 vs 5 base
        assertEquals(5, stage1v5.enemyCount)

        val progress = PlayerProgress(
            profileCreated = true,
            level = 100,
            unlockedCharacterIds = setOf("naruto", "sasuke", "kakashi", "itachi", "minato"),
            selectedCharacterId = "naruto",
            squadMemberIds = listOf("sasuke", "kakashi", "itachi", "minato"),
            ownedBijuuIds = setOf("kurama", "gyuki"),
            assignedBijuuByCharacter = mapOf("naruto" to "kurama", "sasuke" to "gyuki")
        )
        val rank1Specs = progress.activeSquadCharacterIds().map { id ->
            SquadCompanionSpec(
                character = CharacterCatalog.getById(id),
                stats = progress.computeStats(id),
                bijuu = progress.bijuuForCharacter(id),
                allyRank = 1
            )
        }
        val rank15Specs = progress.activeSquadCharacterIds().map { id ->
            SquadCompanionSpec(
                character = CharacterCatalog.getById(id),
                stats = progress.computeStats(id),
                bijuu = progress.bijuuForCharacter(id),
                allyRank = SquadRules.MAX_ALLY_RANK
            )
        }
        val engine = CombatEngine(
            stage = stage1v5,
            playerCharacter = CharacterCatalog.getById("naruto"),
            stats = progress.computeStats("naruto"),
            difficulty = GameDifficulty.GENIN,
            squadCompanions = rank1Specs,
            playerBijuu = progress.bijuuForCharacter("naruto")
        )
        val evolvedEngine = CombatEngine(
            stage = stage1v5,
            playerCharacter = CharacterCatalog.getById("naruto"),
            stats = progress.computeStats("naruto"),
            difficulty = GameDifficulty.GENIN,
            squadCompanions = rank15Specs,
            playerBijuu = progress.bijuuForCharacter("naruto")
        )

        // 5 stage enemies + 4 mirrored enemies for 4 squad allies = 9 total enemies
        assertEquals(9, engine.enemies.size)
        assertEquals(4, engine.squadAllies.size)
        assertEquals(9, engine.player.bijuuTails)
        assertEquals(8, engine.squadAllies.first().bijuuTails)
        assertTrue(
            "Rank-1 ally must start noticeably weaker than Rank-15 ally",
            engine.squadAllies.first().attack < evolvedEngine.squadAllies.first().attack &&
                engine.squadAllies.first().maxHp < evolvedEngine.squadAllies.first().maxHp
        )

        val initialTotalEnemyHp = engine.enemies.sumOf { it.hp.toDouble() }.toFloat()
        // Run with idle player input so squad allies & Bijuu fight autonomously without instantly wiping the enemy team
        repeat(160) {
            engine.step(0.025f, CombatInputState())
        }
        val currentTotalEnemyHp = engine.enemies.sumOf { it.hp.toDouble() }.toFloat()
        assertTrue("Auto-fighting squad allies must damage enemies", currentTotalEnemyHp < initialTotalEnemyHp)
        assertFalse("Weak Rank-1 allies must not solo-finish Stage 300 while player stays idle", engine.playerWon)

        // Fresh engine to verify victory only triggers once ALL 9 enemies (5 base + 4 mirrored) are KO'd
        val koCheckEngine = CombatEngine(
            stage = stage1v5,
            playerCharacter = CharacterCatalog.getById("naruto"),
            stats = progress.computeStats("naruto"),
            difficulty = GameDifficulty.GENIN,
            squadCompanions = rank1Specs,
            playerBijuu = progress.bijuuForCharacter("naruto")
        )
        for (i in 0 until 8) {
            koCheckEngine.enemies[i].hp = 0f
            koCheckEngine.enemies[i].actionState = FighterActionState.KO
        }
        koCheckEngine.enemies[8].hp = 500f
        koCheckEngine.step(0.016f, CombatInputState())
        assertFalse("Battle must continue until all 9 enemies are defeated", koCheckEngine.battleFinished)

        // KO final 9th enemy -> player wins
        koCheckEngine.enemies[8].hp = 0f
        koCheckEngine.step(0.016f, CombatInputState())
        assertTrue(koCheckEngine.battleFinished)
        assertTrue(koCheckEngine.playerWon)
    }

    @Test
    fun `squad and bijuu screen renders 4 squad slots, ally upgrade button, and 10 bijuu beasts cleanly`() {
        val progress = PlayerProgress(
            profileCreated = true,
            playerName = "Boruto",
            playerAge = 15,
            level = 30,
            gold = 5000,
            language = AppLanguage.AR,
            unlockedCharacterIds = setOf("naruto", "sakura", "sasuke"),
            selectedCharacterId = "naruto",
            squadMemberIds = listOf("sakura")
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KemKageTheme {
                    SquadAndBijuuScreen(
                        progress = progress,
                        onAssignSquadMember = { _, _ -> true },
                        onUpgradeSquadCharacter = { true },
                        onBuyAndAssignBijuu = { _, _ -> true },
                        onUnequipBijuu = { true },
                        onBack = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("squad_lead_card").assertIsDisplayed()
        composeRule.onNodeWithTag("squad_slot_0").assertExists()
        composeRule.onNodeWithTag("upgrade_squad_sakura").assertExists()
        composeRule.onNodeWithTag("squad_slots_list").performScrollToNode(hasTestTag("squad_slot_3"))
        composeRule.onNodeWithTag("squad_slot_3").assertIsDisplayed()
        composeRule.onNodeWithTag("bijuu_card_shukaku").assertIsDisplayed()
        composeRule.onNodeWithTag("bijuu_shop_list").performScrollToNode(hasTestTag("bijuu_card_juubi"))
        composeRule.onNodeWithTag("bijuu_card_juubi").assertIsDisplayed()
    }

    @Test
    fun `multi-rank skills, gold resources, and squad ally ranks upgrade, scale stats, and serialize cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ProgressRepository(context)
        runBlocking {
            repo.persistNow(
                PlayerProgress(
                    profileCreated = true,
                    playerName = "KageTrainer",
                    playerAge = 17,
                    level = 40,
                    gold = 50_000,
                    skillPoints = 20,
                    unlockedCharacterIds = setOf("naruto", "sakura", "sasuke")
                )
            )
        }

        val tai1 = SkillTreeCatalog.getById("tai_1")!!
        val tai4 = SkillTreeCatalog.getById("tai_4")!!
        assertFalse("Tier 4 node must require prerequisite branch unlocked", repo.unlockSkill(tai4))
        assertTrue(repo.unlockSkill(tai1))
        assertTrue(repo.unlockSkill(tai1))
        assertEquals(2, repo.progress.value.getSkillRank("tai_1"))

        val beforeResStats = repo.progress.value.computeStats()
        val scrollAtk = TrainingResourceCatalog.getById("scroll_atk")!!
        assertTrue(repo.upgradeResource(scrollAtk))
        assertTrue(repo.upgradeResource(scrollAtk))
        assertEquals(2, repo.progress.value.getResourceLevel("scroll_atk"))
        assertTrue(repo.progress.value.computeStats().attack > beforeResStats.attack)

        assertTrue(repo.upgradeSquadCharacter("sakura"))
        assertEquals(2, repo.progress.value.getSquadRank("sakura"))

        val json = repo.serialize(repo.progress.value)
        val restored = repo.deserialize(json)
        assertEquals(repo.progress.value, restored)

        runBlocking { repo.persistNow(PlayerProgress()) }
    }

    @Test
    fun `character status resources tab displays training resources and upgrades with gold`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ProgressRepository(context)
        runBlocking {
            repo.persistNow(
                PlayerProgress(
                    profileCreated = true,
                    playerName = "GoldMaster",
                    playerAge = 18,
                    gold = 5_000,
                    language = AppLanguage.EN
                )
            )
        }

        composeRule.setContent {
            KemKageTheme {
                CharacterStatusScreen(
                    progress = repo.progress.value,
                    initialMode = GearScreenMode.UPGRADE,
                    onBuyOrEquip = {},
                    onUpgrade = {},
                    onUpgradeResource = repo::upgradeResource,
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("mode_resources_tab").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("resources_list").assertIsDisplayed()
        composeRule.onNodeWithTag("upgrade_resource_scroll_atk").performClick()
        composeRule.waitForIdle()
        assertEquals(1, repo.progress.value.getResourceLevel("scroll_atk"))

        runBlocking { repo.persistNow(PlayerProgress()) }
    }

    @Test
    fun `secret age code 1622005 in character creation unlocks gold and all 500 stages`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ProgressRepository(context)
        runBlocking { repo.persistNow(PlayerProgress()) }

        composeRule.setContent {
            KemKageTheme {
                CharacterCreationScreen(
                    onCreateProfile = repo::createProfile
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_name_input").performTextInput("Tester")
        composeRule.onNodeWithTag("player_age_input").performTextInput("1622005")
        composeRule.onNodeWithTag("create_character_button").performClick()
        composeRule.waitForIdle()

        val afterSignup = repo.progress.value
        assertTrue(afterSignup.profileCreated)
        assertTrue(afterSignup.gold >= 9_999_999)
        assertEquals(499, afterSignup.highestUnlockedStageIndex)
        assertEquals(100, afterSignup.level)
        assertEquals(4, afterSignup.unlockedSquadSlotCount())
        assertTrue(afterSignup.unlockedCharacterIds.containsAll(CharacterCatalog.playableCharacters.map { it.id }))

        runBlocking { repo.persistNow(PlayerProgress()) }
    }

    @Test
    fun `settings secret code box rejects invalid codes and unlocks with 1622005`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ProgressRepository(context)
        runBlocking {
            repo.persistNow(PlayerProgress(profileCreated = true, playerName = "NormalUser", playerAge = 14, gold = 50))
        }

        composeRule.setContent {
            KemKageTheme {
                SettingsScreen(
                    progress = repo.progress.value,
                    onUpdateSound = {},
                    onUpdateHaptics = {},
                    onUpdateDifficulty = {},
                    onRedeemCode = repo::redeemSecretCode,
                    onResetSave = {},
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("secret_code_input").performScrollTo().performTextInput("999999")
        composeRule.onNodeWithTag("redeem_code_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("redeem_code_status").performScrollTo().assertIsDisplayed()
        assertEquals(50, repo.progress.value.gold)

        assertFalse(repo.redeemSecretCode("999999"))
        assertTrue(repo.redeemSecretCode("1622005"))
        assertTrue(repo.progress.value.gold >= 9_999_999)
        assertEquals(499, repo.progress.value.highestUnlockedStageIndex)
        assertEquals(100, repo.progress.value.level)

        runBlocking { repo.persistNow(PlayerProgress()) }
    }
}
