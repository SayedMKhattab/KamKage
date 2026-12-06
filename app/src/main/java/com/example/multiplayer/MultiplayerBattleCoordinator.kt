package com.example.multiplayer

import com.example.audio.SoundManager
import com.example.data.CharacterCatalog
import com.example.data.ComputedPlayerStats
import com.example.data.GameDifficulty
import com.example.data.PlayerProgress
import com.example.data.StageCatalog
import com.example.data.StageConfig
import com.example.engine.CombatEngine
import com.example.engine.CombatInputState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MultiplayerBattleCoordinator(
    private val wifiDirect: WifiDirectManager?,
    val role: MultiplayerRole,
    val lobbyState: LobbySyncState,
    soundManager: SoundManager? = null
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val edgeTracker = InputEdgeTracker()
    private var latestClientMoveX: Float = 0f
    private var latestClientBlockHeld: Boolean = false
    private var queuedClientActions = CombatInputState()

    val stage: StageConfig = if (lobbyState.mode == MultiplayerMode.COOP_2P_BOSS) {
        StageCatalog.stages[9] // Stage 10 Final Boss Madara, Eclipse Summit
    } else {
        StageCatalog.stages[7] // Crimson Mangekyo Shrine for 1v1 PvP
    }

    val hostChar = CharacterCatalog.getById(lobbyState.hostCharId)
    val clientChar = CharacterCatalog.getById(lobbyState.clientCharId)

    // Balanced tournament stats for fair local multiplayer (while reflecting chosen character stats!)
    private fun balancedStatsFor(charId: String): ComputedPlayerStats {
        val c = CharacterCatalog.getById(charId)
        return ComputedPlayerStats(
            maxHp = c.baseHp + 90,
            maxChakra = c.baseChakra + 20,
            attack = c.baseAttack + 10,
            defense = c.baseDefense + 4,
            speed = c.baseSpeed + 8,
            critChance = 0.14f,
            chakraRegenPerSec = 9.5f,
            hasExtendedDodge = true,
            hasComboBoost = true,
            hasFlameSeal = true,
            hasTwinDragon = false,
            hasTransformation = true,
            hasCelestialOverload = false
        )
    }

    val hostStats: ComputedPlayerStats = balancedStatsFor(hostChar.id)
    val clientStats: ComputedPlayerStats = balancedStatsFor(clientChar.id)

    val engine = CombatEngine(
        stage = stage,
        playerCharacter = hostChar,
        stats = hostStats,
        difficulty = GameDifficulty.CHUNIN,
        soundManager = soundManager,
        p2Character = clientChar,
        p2Stats = clientStats,
        isPvpMode = (lobbyState.mode == MultiplayerMode.PVP_1V1),
        isCoopBossMode = (lobbyState.mode == MultiplayerMode.COOP_2P_BOSS)
    )

    val localFighter get() = when {
        role == MultiplayerRole.HOST -> engine.player
        lobbyState.mode == MultiplayerMode.COOP_2P_BOSS -> engine.ally ?: engine.player
        else -> engine.enemy
    }

    val localCharacter get() = if (role == MultiplayerRole.HOST) hostChar else clientChar

    private var packetJob: Job? = null
    private var tickCounter: Long = 0L
    private var clientSeqCounter: Long = 0L

    private var jumpSeq = 0
    private var normalSeq = 0
    private var specialSeq = 0
    private var secondarySeq = 0
    private var ultimateSeq = 0
    private var dodgeSeq = 0
    private var transformSeq = 0

    private val _outcomeTitle = MutableStateFlow<String?>(null)
    val outcomeTitle: StateFlow<String?> = _outcomeTitle.asStateFlow()

    private val _outcomeSubtitle = MutableStateFlow("")
    val outcomeSubtitle: StateFlow<String> = _outcomeSubtitle.asStateFlow()

    fun startListening() {
        val mgr = wifiDirect ?: return
        packetJob?.cancel()
        packetJob = scope.launch {
            mgr.incomingPackets.collect { pkt ->
                when {
                    role == MultiplayerRole.HOST && pkt is MpPacket.ClientInput -> {
                        onHostReceivedClientInput(pkt)
                    }
                    role == MultiplayerRole.CLIENT && pkt is MpPacket.BattleSnapshot -> {
                        applySnapshotToClient(pkt)
                    }
                }
            }
        }
    }

    fun onHostReceivedClientInput(packet: MpPacket.ClientInput) {
        val parsed = edgeTracker.consume(packet) ?: return
        synchronized(this) {
            latestClientMoveX = parsed.moveX
            latestClientBlockHeld = parsed.blockHeld
            queuedClientActions = CombatInputState(
                moveX = parsed.moveX,
                jumpPressed = queuedClientActions.jumpPressed || parsed.jumpPressed,
                normalPressed = queuedClientActions.normalPressed || parsed.normalPressed,
                specialPressed = queuedClientActions.specialPressed || parsed.specialPressed,
                secondaryPressed = queuedClientActions.secondaryPressed || parsed.secondaryPressed,
                ultimatePressed = queuedClientActions.ultimatePressed || parsed.ultimatePressed,
                blockHeld = parsed.blockHeld,
                dodgePressed = queuedClientActions.dodgePressed || parsed.dodgePressed,
                transformPressed = queuedClientActions.transformPressed || parsed.transformPressed
            )
        }
    }

    fun stepFrame(dt: Float, localInput: CombatInputState) {
        if (role == MultiplayerRole.HOST) {
            val p2Input: CombatInputState
            synchronized(this) {
                p2Input = queuedClientActions.copy(
                    moveX = latestClientMoveX,
                    blockHeld = latestClientBlockHeld
                )
                queuedClientActions = CombatInputState(
                    moveX = latestClientMoveX,
                    blockHeld = latestClientBlockHeld
                )
            }
            engine.step(dt, localInput, p2Input)
            tickCounter++
            if (engine.battleFinished && _outcomeTitle.value == null) {
                val (title, sub) = computeOutcomeStrings(engine.playerWon)
                _outcomeTitle.value = title
                _outcomeSubtitle.value = sub
            }
            if (tickCounter % 2L == 0L || engine.battleFinished) {
                wifiDirect?.sendPacket(buildAuthoritativeSnapshot())
            }
        } else {
            // Client emits monotonic edge-counted input packets; Host simulates authoritatively
            if (localInput.jumpPressed) jumpSeq++
            if (localInput.normalPressed) normalSeq++
            if (localInput.specialPressed) specialSeq++
            if (localInput.secondaryPressed) secondarySeq++
            if (localInput.ultimatePressed) ultimateSeq++
            if (localInput.dodgePressed) dodgeSeq++
            if (localInput.transformPressed) transformSeq++

            clientSeqCounter++
            val hasAction = localInput.jumpPressed || localInput.normalPressed || localInput.specialPressed ||
                localInput.secondaryPressed || localInput.ultimatePressed || localInput.dodgePressed || localInput.transformPressed

            if (hasAction || clientSeqCounter % 2L == 0L) {
                wifiDirect?.sendPacket(
                    MpPacket.ClientInput(
                        seq = clientSeqCounter,
                        moveX = localInput.moveX,
                        jumpSeq = jumpSeq,
                        normalSeq = normalSeq,
                        specialSeq = specialSeq,
                        secondarySeq = secondarySeq,
                        ultimateSeq = ultimateSeq,
                        dodgeSeq = dodgeSeq,
                        transformSeq = transformSeq,
                        blockHeld = localInput.blockHeld
                    )
                )
            }
        }
    }

    fun buildAuthoritativeSnapshot(): MpPacket.BattleSnapshot {
        val (title, sub) = if (engine.battleFinished) computeOutcomeStrings(engine.playerWon) else ("" to "")
        return MpPacket.BattleSnapshot(
            tick = tickCounter,
            p1 = engine.player.toSnap(),
            p2 = (engine.ally ?: engine.enemy).toSnap(),
            boss = if (lobbyState.mode == MultiplayerMode.COOP_2P_BOSS) engine.enemy.toSnap() else null,
            projectiles = engine.projectiles.map { it.toSnap() },
            clones = engine.clones.map { it.toSnap() },
            burnZones = engine.burnZones.map { it.toSnap() },
            hazards = engine.hazards.map { it.toSnap() },
            cameraX = engine.cameraX,
            battleFinished = engine.battleFinished,
            playerWon = engine.playerWon,
            outcomeTitle = title,
            outcomeSubtitle = sub
        )
    }

    fun applySnapshotToClient(snap: MpPacket.BattleSnapshot) {
        engine.player.applySnap(snap.p1)
        if (lobbyState.mode == MultiplayerMode.COOP_2P_BOSS) {
            engine.ally?.applySnap(snap.p2)
            snap.boss?.let { engine.enemy.applySnap(it) }
        } else {
            engine.enemy.applySnap(snap.p2)
        }
        engine.projectiles.clear()
        engine.projectiles.addAll(snap.projectiles.map { it.toProjectile() })
        engine.clones.clear()
        engine.clones.addAll(snap.clones.map { it.toClone() })
        engine.burnZones.clear()
        engine.burnZones.addAll(snap.burnZones.map { it.toZone() })
        engine.hazards.clear()
        engine.hazards.addAll(snap.hazards.map { it.toHazard() })
        engine.cameraX = snap.cameraX
        engine.battleFinished = snap.battleFinished
        engine.playerWon = snap.playerWon
        if (snap.battleFinished && snap.outcomeTitle.isNotBlank()) {
            val clientTitle = when {
                lobbyState.mode == MultiplayerMode.COOP_2P_BOSS && snap.playerWon -> "CO-OP BOSS VICTORY!"
                lobbyState.mode == MultiplayerMode.COOP_2P_BOSS && !snap.playerWon -> "DEFEATED BY KUROGANE"
                !snap.playerWon -> "VICTORY! YOU WIN!"
                else -> "DEFEAT! P1 WINS"
            }
            _outcomeTitle.value = clientTitle
            _outcomeSubtitle.value = snap.outcomeSubtitle
        }
    }

    private fun computeOutcomeStrings(p1OrTeamWon: Boolean): Pair<String, String> {
        return if (lobbyState.mode == MultiplayerMode.COOP_2P_BOSS) {
            if (p1OrTeamWon) {
                "CO-OP BOSS VICTORY!" to "${hostChar.name} & ${clientChar.name} defeated Kurogane!"
            } else {
                "DEFEATED BY KUROGANE" to "Both shinobi fell in battle."
            }
        } else {
            if (p1OrTeamWon) {
                "VICTORY! P1 WINS" to "${hostChar.name} prevailed in 1v1 combat!"
            } else {
                "DEFEAT! P2 WINS" to "${clientChar.name} claimed victory!"
            }
        }
    }

    fun dispose() {
        packetJob?.cancel()
        scope.cancel()
    }
}
