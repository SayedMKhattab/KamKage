package com.example.multiplayer

import androidx.compose.ui.graphics.Color
import com.example.engine.BurnZone
import com.example.engine.CombatInputState
import com.example.engine.FighterActionState
import com.example.engine.FighterState
import com.example.engine.HazardWarning
import com.example.engine.Projectile
import com.example.engine.ShadowClone
import org.json.JSONArray
import org.json.JSONObject

enum class MultiplayerMode(val label: String, val subtitle: String) {
    PVP_1V1("Player vs Player (1v1)", "Head-to-head shinobi duel over local Wi-Fi Direct"),
    COOP_2P_BOSS("2 Players vs Boss", "Co-op raid against Kurogane, The Phantom Kage")
}

enum class MultiplayerRole {
    NONE,
    HOST,
    CLIENT
}

enum class ConnectionStatus(val label: String) {
    IDLE("Ready"),
    DISCOVERING("Searching nearby Wi-Fi Direct rooms..."),
    HOSTING_WAITING("Room open — waiting for challenger..."),
    CONNECTING("Connecting via Wi-Fi Direct..."),
    CONNECTED_LOBBY("Connected! Select shinobi & ready up"),
    IN_BATTLE("Synchronized Battle Active"),
    RECONNECTING("Signal weak — reconnecting..."),
    DISCONNECTED("Connection closed"),
    ERROR("Connection error")
}

data class WifiPeerInfo(
    val deviceName: String,
    val deviceAddress: String,
    val statusLabel: String
)

data class LobbySyncState(
    val mode: MultiplayerMode = MultiplayerMode.PVP_1V1,
    val hostCharId: String = "naruto",
    val clientCharId: String = "sasuke",
    val hostReady: Boolean = false,
    val clientReady: Boolean = false,
    val matchStarted: Boolean = false
)

data class FighterSnap(
    val characterId: String,
    val name: String,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val facingRight: Boolean,
    val hp: Float,
    val maxHp: Float,
    val chakra: Float,
    val maxChakra: Float,
    val actionState: FighterActionState,
    val stateTimer: Float,
    val stateDuration: Float,
    val animTime: Float,
    val invulnTimer: Float,
    val hitFlashTimer: Float,
    val specialCooldown: Float,
    val secondaryCooldown: Float,
    val ultimateCooldown: Float,
    val dodgeCooldown: Float,
    val isTransformed: Boolean,
    val sharinganTimer: Float,
    val stunTimer: Float,
    val bossPhase: Int
)

data class ProjSnap(
    val ownerSlot: Int,
    val fromPlayer: Boolean,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val colorArgb: Int,
    val coreArgb: Int,
    val life: Float
)

data class CloneSnap(
    val ownerSlot: Int,
    val characterId: String,
    val x: Float,
    val y: Float,
    val vx: Float,
    val facingRight: Boolean,
    val life: Float,
    val maxLife: Float
)

data class ZoneSnap(
    val ownerSlot: Int,
    val x: Float,
    val y: Float,
    val radius: Float,
    val life: Float,
    val maxLife: Float
)

data class HazardSnap(
    val x: Float,
    val timer: Float,
    val maxTimer: Float,
    val radius: Float
)

sealed class MpPacket {
    data class LobbySync(
        val mode: MultiplayerMode,
        val hostCharId: String,
        val clientCharId: String,
        val hostReady: Boolean,
        val clientReady: Boolean,
        val startBattle: Boolean
    ) : MpPacket()

    data class ClientInput(
        val seq: Long,
        val moveX: Float,
        val jumpSeq: Int,
        val normalSeq: Int,
        val specialSeq: Int,
        val secondarySeq: Int,
        val ultimateSeq: Int,
        val dodgeSeq: Int,
        val transformSeq: Int,
        val blockHeld: Boolean
    ) : MpPacket()

    data class BattleSnapshot(
        val tick: Long,
        val p1: FighterSnap,
        val p2: FighterSnap,
        val boss: FighterSnap?,
        val projectiles: List<ProjSnap>,
        val clones: List<CloneSnap>,
        val burnZones: List<ZoneSnap>,
        val hazards: List<HazardSnap>,
        val cameraX: Float,
        val battleFinished: Boolean,
        val playerWon: Boolean,
        val outcomeTitle: String,
        val outcomeSubtitle: String
    ) : MpPacket()

    data class Heartbeat(val ts: Long) : MpPacket()
    data class Leave(val reason: String) : MpPacket()
}

class InputEdgeTracker {
    private var lastSeq = -1L
    private var lastJump = 0
    private var lastNormal = 0
    private var lastSpecial = 0
    private var lastSecondary = 0
    private var lastUltimate = 0
    private var lastDodge = 0
    private var lastTransform = 0

    fun reset() {
        lastSeq = -1L
        lastJump = 0
        lastNormal = 0
        lastSpecial = 0
        lastSecondary = 0
        lastUltimate = 0
        lastDodge = 0
        lastTransform = 0
    }

    fun consume(packet: MpPacket.ClientInput): CombatInputState? {
        if (packet.seq <= lastSeq) return null
        lastSeq = packet.seq

        val jump = packet.jumpSeq > lastJump
        val normal = packet.normalSeq > lastNormal
        val special = packet.specialSeq > lastSpecial
        val secondary = packet.secondarySeq > lastSecondary
        val ultimate = packet.ultimateSeq > lastUltimate
        val dodge = packet.dodgeSeq > lastDodge
        val transform = packet.transformSeq > lastTransform

        if (jump) lastJump = packet.jumpSeq
        if (normal) lastNormal = packet.normalSeq
        if (special) lastSpecial = packet.specialSeq
        if (secondary) lastSecondary = packet.secondarySeq
        if (ultimate) lastUltimate = packet.ultimateSeq
        if (dodge) lastDodge = packet.dodgeSeq
        if (transform) lastTransform = packet.transformSeq

        return CombatInputState(
            moveX = packet.moveX.coerceIn(-1f, 1f),
            jumpPressed = jump,
            normalPressed = normal,
            specialPressed = special,
            secondaryPressed = secondary,
            ultimatePressed = ultimate,
            blockHeld = packet.blockHeld,
            dodgePressed = dodge,
            transformPressed = transform
        )
    }
}

object MpPacketCodec {
    fun encode(packet: MpPacket): String {
        val obj = JSONObject()
        when (packet) {
            is MpPacket.LobbySync -> {
                obj.put("type", "lobby")
                obj.put("mode", packet.mode.name)
                obj.put("hostChar", packet.hostCharId)
                obj.put("clientChar", packet.clientCharId)
                obj.put("hostReady", packet.hostReady)
                obj.put("clientReady", packet.clientReady)
                obj.put("start", packet.startBattle)
            }
            is MpPacket.ClientInput -> {
                obj.put("type", "input")
                obj.put("seq", packet.seq)
                obj.put("mx", packet.moveX.toDouble())
                obj.put("j", packet.jumpSeq)
                obj.put("n", packet.normalSeq)
                obj.put("sp", packet.specialSeq)
                obj.put("sc", packet.secondarySeq)
                obj.put("u", packet.ultimateSeq)
                obj.put("d", packet.dodgeSeq)
                obj.put("tr", packet.transformSeq)
                obj.put("blk", packet.blockHeld)
            }
            is MpPacket.BattleSnapshot -> {
                obj.put("type", "snap")
                obj.put("tick", packet.tick)
                obj.put("p1", encodeFighter(packet.p1))
                obj.put("p2", encodeFighter(packet.p2))
                packet.boss?.let { obj.put("boss", encodeFighter(it)) }
                obj.put("proj", JSONArray().apply {
                    packet.projectiles.forEach { p ->
                        put(JSONObject().apply {
                            put("os", p.ownerSlot); put("fp", p.fromPlayer)
                            put("x", p.x.toDouble()); put("y", p.y.toDouble())
                            put("vx", p.vx.toDouble()); put("vy", p.vy.toDouble())
                            put("r", p.radius.toDouble()); put("c", p.colorArgb)
                            put("cc", p.coreArgb); put("l", p.life.toDouble())
                        })
                    }
                })
                obj.put("clones", JSONArray().apply {
                    packet.clones.forEach { c ->
                        put(JSONObject().apply {
                            put("os", c.ownerSlot); put("cid", c.characterId)
                            put("x", c.x.toDouble()); put("y", c.y.toDouble())
                            put("vx", c.vx.toDouble()); put("fr", c.facingRight)
                            put("l", c.life.toDouble()); put("ml", c.maxLife.toDouble())
                        })
                    }
                })
                obj.put("zones", JSONArray().apply {
                    packet.burnZones.forEach { z ->
                        put(JSONObject().apply {
                            put("os", z.ownerSlot); put("x", z.x.toDouble()); put("y", z.y.toDouble())
                            put("r", z.radius.toDouble()); put("l", z.life.toDouble()); put("ml", z.maxLife.toDouble())
                        })
                    }
                })
                obj.put("haz", JSONArray().apply {
                    packet.hazards.forEach { h ->
                        put(JSONObject().apply {
                            put("x", h.x.toDouble()); put("t", h.timer.toDouble())
                            put("mt", h.maxTimer.toDouble()); put("r", h.radius.toDouble())
                        })
                    }
                })
                obj.put("camX", packet.cameraX.toDouble())
                obj.put("fin", packet.battleFinished)
                obj.put("won", packet.playerWon)
                obj.put("ot", packet.outcomeTitle)
                obj.put("osub", packet.outcomeSubtitle)
            }
            is MpPacket.Heartbeat -> {
                obj.put("type", "ping")
                obj.put("ts", packet.ts)
            }
            is MpPacket.Leave -> {
                obj.put("type", "leave")
                obj.put("reason", packet.reason)
            }
        }
        return obj.toString()
    }

    fun decode(line: String): MpPacket? {
        return try {
            val obj = JSONObject(line)
            when (obj.optString("type")) {
                "lobby" -> MpPacket.LobbySync(
                    mode = runCatching { MultiplayerMode.valueOf(obj.getString("mode")) }.getOrDefault(MultiplayerMode.PVP_1V1),
                    hostCharId = obj.optString("hostChar", "naruto"),
                    clientCharId = obj.optString("clientChar", "sasuke"),
                    hostReady = obj.optBoolean("hostReady", false),
                    clientReady = obj.optBoolean("clientReady", false),
                    startBattle = obj.optBoolean("start", false)
                )
                "input" -> MpPacket.ClientInput(
                    seq = obj.getLong("seq"),
                    moveX = obj.optDouble("mx", 0.0).toFloat(),
                    jumpSeq = obj.optInt("j", 0),
                    normalSeq = obj.optInt("n", 0),
                    specialSeq = obj.optInt("sp", 0),
                    secondarySeq = obj.optInt("sc", 0),
                    ultimateSeq = obj.optInt("u", 0),
                    dodgeSeq = obj.optInt("d", 0),
                    transformSeq = obj.optInt("tr", 0),
                    blockHeld = obj.optBoolean("blk", false)
                )
                "snap" -> {
                    val pArr = obj.optJSONArray("proj") ?: JSONArray()
                    val projs = List(pArr.length()) { i ->
                        val p = pArr.getJSONObject(i)
                        ProjSnap(
                            ownerSlot = p.getInt("os"),
                            fromPlayer = p.getBoolean("fp"),
                            x = p.getDouble("x").toFloat(),
                            y = p.getDouble("y").toFloat(),
                            vx = p.getDouble("vx").toFloat(),
                            vy = p.getDouble("vy").toFloat(),
                            radius = p.getDouble("r").toFloat(),
                            colorArgb = p.getInt("c"),
                            coreArgb = p.getInt("cc"),
                            life = p.getDouble("l").toFloat()
                        )
                    }
                    val cArr = obj.optJSONArray("clones") ?: JSONArray()
                    val clones = List(cArr.length()) { i ->
                        val c = cArr.getJSONObject(i)
                        CloneSnap(
                            ownerSlot = c.getInt("os"),
                            characterId = c.getString("cid"),
                            x = c.getDouble("x").toFloat(),
                            y = c.getDouble("y").toFloat(),
                            vx = c.getDouble("vx").toFloat(),
                            facingRight = c.getBoolean("fr"),
                            life = c.getDouble("l").toFloat(),
                            maxLife = c.getDouble("ml").toFloat()
                        )
                    }
                    val zArr = obj.optJSONArray("zones") ?: JSONArray()
                    val zones = List(zArr.length()) { i ->
                        val z = zArr.getJSONObject(i)
                        ZoneSnap(
                            ownerSlot = z.getInt("os"),
                            x = z.getDouble("x").toFloat(),
                            y = z.getDouble("y").toFloat(),
                            radius = z.getDouble("r").toFloat(),
                            life = z.getDouble("l").toFloat(),
                            maxLife = z.getDouble("ml").toFloat()
                        )
                    }
                    val hArr = obj.optJSONArray("haz") ?: JSONArray()
                    val hazards = List(hArr.length()) { i ->
                        val h = hArr.getJSONObject(i)
                        HazardSnap(
                            x = h.getDouble("x").toFloat(),
                            timer = h.getDouble("t").toFloat(),
                            maxTimer = h.getDouble("mt").toFloat(),
                            radius = h.getDouble("r").toFloat()
                        )
                    }
                    MpPacket.BattleSnapshot(
                        tick = obj.getLong("tick"),
                        p1 = decodeFighter(obj.getJSONObject("p1")),
                        p2 = decodeFighter(obj.getJSONObject("p2")),
                        boss = if (obj.has("boss")) decodeFighter(obj.getJSONObject("boss")) else null,
                        projectiles = projs,
                        clones = clones,
                        burnZones = zones,
                        hazards = hazards,
                        cameraX = obj.getDouble("camX").toFloat(),
                        battleFinished = obj.getBoolean("fin"),
                        playerWon = obj.getBoolean("won"),
                        outcomeTitle = obj.optString("ot", ""),
                        outcomeSubtitle = obj.optString("osub", "")
                    )
                }
                "ping" -> MpPacket.Heartbeat(obj.optLong("ts", 0L))
                "leave" -> MpPacket.Leave(obj.optString("reason", "Peer left room"))
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun encodeFighter(f: FighterSnap): JSONObject = JSONObject().apply {
        put("cid", f.characterId); put("nm", f.name)
        put("x", f.x.toDouble()); put("y", f.y.toDouble())
        put("vx", f.vx.toDouble()); put("vy", f.vy.toDouble())
        put("fr", f.facingRight)
        put("hp", f.hp.toDouble()); put("mhp", f.maxHp.toDouble())
        put("ck", f.chakra.toDouble()); put("mck", f.maxChakra.toDouble())
        put("as", f.actionState.name)
        put("st", f.stateTimer.toDouble()); put("sd", f.stateDuration.toDouble())
        put("at", f.animTime.toDouble())
        put("inv", f.invulnTimer.toDouble()); put("hf", f.hitFlashTimer.toDouble())
        put("sc", f.specialCooldown.toDouble()); put("scc", f.secondaryCooldown.toDouble())
        put("uc", f.ultimateCooldown.toDouble()); put("dc", f.dodgeCooldown.toDouble())
        put("tr", f.isTransformed); put("sh", f.sharinganTimer.toDouble())
        put("sn", f.stunTimer.toDouble()); put("bp", f.bossPhase)
    }

    private fun decodeFighter(o: JSONObject): FighterSnap = FighterSnap(
        characterId = o.getString("cid"),
        name = o.getString("nm"),
        x = o.getDouble("x").toFloat(),
        y = o.getDouble("y").toFloat(),
        vx = o.getDouble("vx").toFloat(),
        vy = o.getDouble("vy").toFloat(),
        facingRight = o.getBoolean("fr"),
        hp = o.getDouble("hp").toFloat(),
        maxHp = o.getDouble("mhp").toFloat(),
        chakra = o.getDouble("ck").toFloat(),
        maxChakra = o.getDouble("mck").toFloat(),
        actionState = runCatching { FighterActionState.valueOf(o.getString("as")) }.getOrDefault(FighterActionState.IDLE),
        stateTimer = o.getDouble("st").toFloat(),
        stateDuration = o.getDouble("sd").toFloat(),
        animTime = o.getDouble("at").toFloat(),
        invulnTimer = o.getDouble("inv").toFloat(),
        hitFlashTimer = o.getDouble("hf").toFloat(),
        specialCooldown = o.getDouble("sc").toFloat(),
        secondaryCooldown = o.getDouble("scc").toFloat(),
        ultimateCooldown = o.getDouble("uc").toFloat(),
        dodgeCooldown = o.getDouble("dc").toFloat(),
        isTransformed = o.getBoolean("tr"),
        sharinganTimer = o.getDouble("sh").toFloat(),
        stunTimer = o.getDouble("sn").toFloat(),
        bossPhase = o.getInt("bp")
    )
}

fun FighterState.toSnap(): FighterSnap = FighterSnap(
    characterId = characterId,
    name = name,
    x = x,
    y = y,
    vx = vx,
    vy = vy,
    facingRight = facingRight,
    hp = hp,
    maxHp = maxHp,
    chakra = chakra,
    maxChakra = maxChakra,
    actionState = actionState,
    stateTimer = stateTimer,
    stateDuration = stateDuration,
    animTime = animTime,
    invulnTimer = invulnTimer,
    hitFlashTimer = hitFlashTimer,
    specialCooldown = specialCooldown,
    secondaryCooldown = secondaryCooldown,
    ultimateCooldown = ultimateCooldown,
    dodgeCooldown = dodgeCooldown,
    isTransformed = isTransformed,
    sharinganTimer = sharinganTimer,
    stunTimer = stunTimer,
    bossPhase = bossPhase
)

fun FighterState.applySnap(s: FighterSnap) {
    x = s.x
    y = s.y
    vx = s.vx
    vy = s.vy
    facingRight = s.facingRight
    hp = s.hp
    chakra = s.chakra
    actionState = s.actionState
    stateTimer = s.stateTimer
    stateDuration = s.stateDuration
    animTime = s.animTime
    invulnTimer = s.invulnTimer
    hitFlashTimer = s.hitFlashTimer
    specialCooldown = s.specialCooldown
    secondaryCooldown = s.secondaryCooldown
    ultimateCooldown = s.ultimateCooldown
    dodgeCooldown = s.dodgeCooldown
    isTransformed = s.isTransformed
    sharinganTimer = s.sharinganTimer
    stunTimer = s.stunTimer
    bossPhase = s.bossPhase
}

fun Projectile.toSnap(): ProjSnap = ProjSnap(
    ownerSlot = ownerSlot,
    fromPlayer = fromPlayer,
    x = x,
    y = y,
    vx = vx,
    vy = vy,
    radius = radius,
    colorArgb = color.value.toInt(),
    coreArgb = coreColor.value.toInt(),
    life = life
)

fun ProjSnap.toProjectile(): Projectile = Projectile(
    ownerSlot = ownerSlot,
    fromPlayer = fromPlayer,
    x = x,
    y = y,
    vx = vx,
    vy = vy,
    radius = radius,
    damage = 0f,
    color = Color(colorArgb),
    coreColor = Color(coreArgb),
    life = life
)

fun ShadowClone.toSnap(): CloneSnap = CloneSnap(ownerSlot, characterId, x, y, vx, facingRight, life, maxLife)
fun CloneSnap.toClone(): ShadowClone = ShadowClone(ownerSlot, characterId, x, y, vx, facingRight, life, maxLife, 0f)

fun BurnZone.toSnap(): ZoneSnap = ZoneSnap(ownerSlot, x, y, radius, life, maxLife)
fun ZoneSnap.toZone(): BurnZone = BurnZone(ownerSlot, x, y, radius, life, maxLife, 0f)

fun HazardWarning.toSnap(): HazardSnap = HazardSnap(x, timer, maxTimer, radius)
fun HazardSnap.toHazard(): HazardWarning = HazardWarning(x, timer, maxTimer, radius, 0f)
