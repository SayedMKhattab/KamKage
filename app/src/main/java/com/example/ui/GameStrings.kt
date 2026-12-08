package com.example.ui

import com.example.data.AppLanguage
import com.example.data.CharacterTemplate
import com.example.data.EnemyConfig
import com.example.data.EquipmentItem
import com.example.data.EquipmentSlot
import com.example.data.GameDifficulty
import com.example.data.SkillBranch
import com.example.data.SkillNode
import com.example.data.StageConfig
import com.example.multiplayer.ConnectionStatus
import com.example.multiplayer.MultiplayerMode

data class AppStrings(
    val langToggleLabel: String,
    val backContentDesc: String,
    val levelShort: String,
    val goldLabel: String,
    val spLabel: String,
    val ageLabel: String,

    // Character Creation
    val creationBadge: String,
    val creationTitle: String,
    val creationSubtitle: String,
    val enterNameLabel: String,
    val enterNamePlaceholder: String,
    val enterAgeLabel: String,
    val enterAgePlaceholder: String,
    val createCharacterBtn: String,
    val errInvalidName: String,
    val errInvalidAge: String,
    val errInvalidProfile: String,

    // Main Menu
    val selectedBtn: String,
    val selectCharacterBtn: String,
    val lockedPrefix: String,
    val enterBattleTitle: String,
    val enterBattleSubtitle: String,
    val localMultiplayerTitle: String,
    val localMultiplayerSubtitle: String,
    val settingsTitle: String,
    val settingsSubtitle: String,
    val skillTreeTab: String,
    val gearUpgradeTab: String,
    val forgeBadge: String,
    val storeTab: String,

    // Character Roster
    val rosterTitle: String,
    val rosterSummaryFmt: (Int, Int) -> String,
    val specialLabel: String,
    val techniqueLabel: String,
    val ultimateLabel: String,
    val activeShinobiBtn: String,
    val selectShinobiBtn: String,

    // Stage Selection
    val stageMapTitle: String,
    val stageDragHint: String,
    val clearedFmt: (Int, Int) -> String,
    val pwrLabel: String,
    val bossStageBadge: String,
    val finalBossBadge: String,
    val lockedStageFmt: (Int) -> String,
    val replayBossFmt: String,
    val replayStageFmt: (Int) -> String,
    val fightBossFmt: (Int) -> String,
    val fightStageFmt: (Int) -> String,
    val unlockRewardFmt: (Int, Int, String?) -> String,

    // Battle HUD & Controls
    val victoryBanner: String,
    val defeatBanner: String,
    val battlePausedTitle: String,
    val resumeFightBtn: String,
    val retreatStagesBtn: String,
    val comboFmt: (Int) -> String,
    val vsLabel: String,
    val bossPrefix: String,
    val phase2Text: String,
    val phase1Prefix: String,
    val ckShort: String,
    val atkLabel: String,
    val comboSub: String,
    val jutsuSub: String,
    val techSub: String,
    val ultLabel: String,
    val blockLabel: String,
    val dodgeLabel: String,
    val jumpLabel: String,
    val awakenLabel: String,
    val activeLabel: String,

    // Rewards
    val victoryResultTitle: String,
    val defeatResultTitle: String,
    val rewardsStageHpFmt: (Int, String, String, Int) -> String,
    val goldenPerfectBadge: String,
    val goldEarnedBox: String,
    val xpGainedBox: String,
    val maxComboBox: String,
    val hitsSuffix: String,
    val starsBox: String,
    val levelUpFmt: (Int, Int, Int) -> String,
    val unlockedNextFmt: (Int, String) -> String,
    val newShinobiFmt: (String) -> String,
    val nextStageBtn: String,
    val replayStageBtn: String,
    val mainMenuBtn: String,

    // Skill Tree
    val skillTreeScreenTitle: String,
    val ownedBtn: String,
    val lockedBtn: String,

    // Gear & Store
    val storeScreenTitle: String,
    val forgeScreenTitle: String,
    val combatPowerFmt: (Int) -> String,
    val statMaxHp: String,
    val statMaxChakra: String,
    val statAttack: String,
    val statDefense: String,
    val statSpeed: String,
    val statCrit: String,
    val statChakraRegen: String,
    val gearForgeBtn: String,
    val storeBtn: String,
    val buyFmt: (Int) -> String,
    val equippedBtn: String,
    val equipBtn: String,
    val maxBtn: String,
    val upFmt: (Int) -> String,

    // Settings
    val settingsScreenTitle: String,
    val gameplayFeedbackHeader: String,
    val combatSoundTitle: String,
    val combatSoundSub: String,
    val hapticTitle: String,
    val hapticSub: String,
    val languageHeader: String,
    val difficultyHeader: String,
    val offlineProfileHeader: String,
    val offlineProfileDesc: String,
    val shinobiProfileFmt: (String, Int) -> String,
    val unlockedSkillsFmt: (Int, Int) -> String,
    val stagesClearedFmt: (Int, Int) -> String,
    val resetSaveBtn: String,
    val confirmResetText: String,
    val yesResetBtn: String,
    val cancelBtn: String,

    // Local Multiplayer
    val mpScreenTitle: String,
    val wifiPermNeededTitle: String,
    val wifiPermNeededDesc: String,
    val grantWifiPermBtn: String,
    val gameModeHeader: String,
    val hostCreateBtn: String,
    val joinFindBtn: String,
    val devicePrefix: String,
    val wifiOfflineNote: String,
    val roomStatusHeader: String,
    val nearbyRoomsHeader: String,
    val scanBtn: String,
    val hostWaitingText: String,
    val clientSearchingText: String,
    val idleGuideText: String,
    val joinBtn: String,
    val connectedPrefix: String,
    val p1HostLabel: String,
    val p2ChallengerLabel: String,
    val selectFighterLabel: String,
    val readyCheckBtn: String,
    val readyUpBtn: String,
    val startBattleBtn: String,
    val leaveBtn: String,
    val readyBadge: String,
    val selectingBadge: String,
    val connectionLostTitle: String,
    val returnLobbyBtn: String,
    val reconnectingBanner: String,

    // Squad & Bijuu Expansion
    val squadBijuuTab: String,
    val squadBijuuBadgeFmt: (Int) -> String,
    val squadBijuuScreenTitle: String,
    val autoSquadHeader: String,
    val autoSquadSubFmt: (Int) -> String,
    val slotPrefix: String,
    val autoFightTag: String,
    val emptySlotLabel: String,
    val unlockAtLevelFmt: (Int) -> String,
    val tapToAssignLabel: String,
    val clearSlotBtn: String,
    val bijuuShrineHeader: String,
    val targetCharacterLabel: String,
    val buyBijuuForCharFmt: (Int) -> String,
    val equipBijuuBtn: String,
    val equippedBijuuBtn: String,
    val unequipBijuuBtn: String,
    val tailsFmt: (Int) -> String,
    val chapterLabelFmt: (Int, Int) -> String,
    val jumpCurrentStageBtn: String,
    val enemiesAliveFmt: (Int, Int) -> String,
    val newSquadSlotsFmt: (Int) -> String,

    // Secret Code Redemption
    val secretCodeHeader: String,
    val secretCodePlaceholder: String,
    val redeemCodeBtn: String,
    val redeemSuccessMsg: String,
    val redeemInvalidMsg: String,

    // Skill Ranks, Training Resources & Squad Evolution
    val resourcesBtn: String,
    val resourcesScreenTitle: String,
    val skillRankFmt: (Int, Int) -> String,
    val allyRankFmt: (Int, Int) -> String,
    val trainAllyBtnFmt: (Int) -> String,
    val mirrorRuleHint: String
)

object GameStrings {
    private val EN = AppStrings(
        langToggleLabel = "عربي",
        backContentDesc = "Back",
        levelShort = "LV",
        goldLabel = "GOLD",
        spLabel = "SP",
        ageLabel = "Age",

        creationBadge = "HIDDEN LEAF SHINOBI REGISTRY",
        creationTitle = "CREATE YOUR NINJA",
        creationSubtitle = "Begin your journey in Konohagakure with Child Naruto Uzumaki",
        enterNameLabel = "ENTER YOUR NAME",
        enterNamePlaceholder = "e.g. Boruto",
        enterAgeLabel = "ENTER YOUR AGE",
        enterAgePlaceholder = "12",
        createCharacterBtn = "CREATE CHARACTER",
        errInvalidName = "Please enter a ninja name (at least 2 characters).",
        errInvalidAge = "Please enter a valid age between 5 and 99.",
        errInvalidProfile = "Invalid profile information.",

        selectedBtn = "SELECTED",
        selectCharacterBtn = "SELECT CHARACTER",
        lockedPrefix = "Locked",
        enterBattleTitle = "ENTER BATTLE",
        enterBattleSubtitle = "500-STAGE SHINOBI MAP (1v1 → 1v5)",
        localMultiplayerTitle = "LOCAL MULTIPLAYER",
        localMultiplayerSubtitle = "Wi-Fi Direct Offline 1v1 & 2P Co-op",
        settingsTitle = "SETTINGS",
        settingsSubtitle = "Sound, Haptics & Difficulty",
        skillTreeTab = "SKILLS",
        gearUpgradeTab = "GEAR",
        forgeBadge = "FORGE",
        storeTab = "STORE",

        rosterTitle = "Shinobi Roster",
        rosterSummaryFmt = { unlocked, total -> "Unlocked $unlocked / $total Shinobi • Clear stages or level up to unlock more!" },
        specialLabel = "Special",
        techniqueLabel = "Tech",
        ultimateLabel = "Ult",
        activeShinobiBtn = "Active Shinobi",
        selectShinobiBtn = "Select Shinobi",

        stageMapTitle = "500-Stage Shinobi Map",
        stageDragHint = "BROWSE CHAPTERS (1–500) • 1v2 AT 11 • 1v3 AT 41 • 1v4 AT 101 • 1v5 AT 221",
        clearedFmt = { cleared, total -> "CLEARED $cleared/$total" },
        pwrLabel = "PWR",
        bossStageBadge = "BOSS STAGE",
        finalBossBadge = "FINAL BOSS",
        lockedStageFmt = { prev -> "Locked (Clear $prev)" },
        replayBossFmt = "Replay Boss",
        replayStageFmt = { n -> "Replay Stage $n" },
        fightBossFmt = { n -> "Fight Boss $n" },
        fightStageFmt = { n -> "Fight Stage $n" },
        unlockRewardFmt = { g, xp, unlockName ->
            if (unlockName != null) "+${g}G • +$xp XP • Unlocks $unlockName"
            else "+${g}G • +$xp XP"
        },

        victoryBanner = "SHINOBI VICTORY!",
        defeatBanner = "DEFEATED...",
        battlePausedTitle = "BATTLE PAUSED",
        resumeFightBtn = "Resume Fight",
        retreatStagesBtn = "Retreat to Stages",
        comboFmt = { c -> "$c HIT COMBO!" },
        vsLabel = "VS",
        bossPrefix = "BOSS",
        phase2Text = "PHASE 2: PHANTOM SUSANOO ACTIVE",
        phase1Prefix = "PHASE 1",
        ckShort = "CK",
        atkLabel = "ATK",
        comboSub = "COMBO",
        jutsuSub = "JUTSU",
        techSub = "TECH",
        ultLabel = "ULT",
        blockLabel = "BLOCK",
        dodgeLabel = "DODGE",
        jumpLabel = "JUMP",
        awakenLabel = "AWAKEN",
        activeLabel = "ACTIVE",

        victoryResultTitle = "VICTORY — MISSION COMPLETE",
        defeatResultTitle = "DEFEAT — REGROUP & TRAIN",
        rewardsStageHpFmt = { n, title, enemy, hpPct -> "Stage $n: $title • vs $enemy • HP Remaining: $hpPct%" },
        goldenPerfectBadge = "100% HP UNTOUCHABLE — SHINING GOLDEN STARS!",
        goldEarnedBox = "GOLD EARNED",
        xpGainedBox = "XP GAINED",
        maxComboBox = "MAX COMBO",
        hitsSuffix = "HITS",
        starsBox = "STARS",
        levelUpFmt = { oldLv, newLv, sp -> "LEVEL UP! LV $oldLv → LV $newLv (+$sp SP)" },
        unlockedNextFmt = { n, title -> "UNLOCKED: Stage $n: $title" },
        newShinobiFmt = { names -> "NEW SHINOBI: $names" },
        nextStageBtn = "Next Stage",
        replayStageBtn = "Replay Stage",
        mainMenuBtn = "Main Menu",

        skillTreeScreenTitle = "Forbidden Skill Tree",
        ownedBtn = "Owned",
        lockedBtn = "Locked",

        storeScreenTitle = "Shinobi Store",
        forgeScreenTitle = "Gear Upgrade Forge",
        combatPowerFmt = { pwr -> "Combat Power: $pwr" },
        statMaxHp = "Max HP",
        statMaxChakra = "Max Chakra",
        statAttack = "Attack Power",
        statDefense = "Defense",
        statSpeed = "Speed",
        statCrit = "Crit Chance",
        statChakraRegen = "Chakra Regen",
        gearForgeBtn = "Gear Forge",
        storeBtn = "Store",
        buyFmt = { price -> "Buy ${price}G" },
        equippedBtn = "Equipped",
        equipBtn = "Equip",
        maxBtn = "MAX",
        upFmt = { cost -> "Up ${cost}G" },

        settingsScreenTitle = "Settings & Save Data",
        gameplayFeedbackHeader = "GAMEPLAY & FEEDBACK",
        combatSoundTitle = "Combat Sound FX",
        combatSoundSub = "Realistic synthesized battle & impact audio",
        hapticTitle = "Haptic Impact Vibration",
        hapticSub = "Tactile feedback on heavy strikes & ultimates",
        languageHeader = "LANGUAGE / اللغة",
        difficultyHeader = "DIFFICULTY TIER",
        offlineProfileHeader = "OFFLINE SAVE PROFILE",
        offlineProfileDesc = "KemKage runs 100% offline with zero network calls. Level, XP, gold, skill nodes, equipment levels, and unlocked stages are automatically saved to local storage.",
        shinobiProfileFmt = { name, age -> "Shinobi Profile: $name • Age $age" },
        unlockedSkillsFmt = { unlocked, total -> "Unlocked Skills: $unlocked / $total" },
        stagesClearedFmt = { cleared, total -> "Stages Cleared: $cleared / $total" },
        resetSaveBtn = "Reset Save Progress",
        confirmResetText = "Confirm full local reset?",
        yesResetBtn = "Yes, Reset",
        cancelBtn = "Cancel",

        mpScreenTitle = "Local Wi-Fi Direct Multiplayer",
        wifiPermNeededTitle = "Wi-Fi Direct Permission Needed",
        wifiPermNeededDesc = "Android requires nearby Wi-Fi peer permission to host or discover nearby devices completely offline.",
        grantWifiPermBtn = "Grant Nearby Wi-Fi Permission",
        gameModeHeader = "GAME MODE (OFFLINE WI-FI DIRECT)",
        hostCreateBtn = "Host: Create Room",
        joinFindBtn = "Join: Find Rooms",
        devicePrefix = "Device",
        wifiOfflineNote = "Requires 2 physical Android phones nearby with Wi-Fi enabled. Zero internet or mobile data needed.",
        roomStatusHeader = "ROOM STATUS",
        nearbyRoomsHeader = "NEARBY WI-FI DIRECT ROOMS",
        scanBtn = "Scan",
        hostWaitingText = "Room created!\nAsk Player 2 to open Local Multiplayer → Join: Find Rooms.",
        clientSearchingText = "Searching for nearby hosts...\nEnsure Host tapped 'Host: Create Room'.",
        idleGuideText = "Tap 'Host: Create Room' or 'Join: Find Rooms' to start.",
        joinBtn = "JOIN",
        connectedPrefix = "CONNECTED",
        p1HostLabel = "P1 (HOST)",
        p2ChallengerLabel = "P2 (CHALLENGER)",
        selectFighterLabel = "Select Your Fighter:",
        readyCheckBtn = "Ready ✓",
        readyUpBtn = "Ready Up",
        startBattleBtn = "Start Battle",
        leaveBtn = "Leave",
        readyBadge = "READY",
        selectingBadge = "SELECTING...",
        connectionLostTitle = "CONNECTION LOST",
        returnLobbyBtn = "Return to Local Lobby",
        reconnectingBanner = "Signal weak — reconnecting...",

        squadBijuuTab = "SQUAD & BIJUU",
        squadBijuuBadgeFmt = { active -> "$active/4" },
        squadBijuuScreenTitle = "Auto Squad & Tailed Beasts",
        autoSquadHeader = "AUTO-FIGHTING SQUAD (UP TO 4 ALLIES)",
        autoSquadSubFmt = { unlocked -> "Unlocked $unlocked/4 slots (After Lv 9, Lv 29, Lv 49 & Lv 100)" },
        slotPrefix = "SLOT",
        autoFightTag = "AUTO",
        emptySlotLabel = "Tap to Assign Shinobi",
        unlockAtLevelFmt = { req -> "Unlocks at LV $req" },
        tapToAssignLabel = "Select Shinobi for Slot",
        clearSlotBtn = "Clear",
        bijuuShrineHeader = "TAILED BEASTS (BIJUU 1–10 TAILS)",
        targetCharacterLabel = "Bonding Bijuu For:",
        buyBijuuForCharFmt = { price -> "Buy ${price}G" },
        equipBijuuBtn = "Equip",
        equippedBijuuBtn = "Bonded ✓",
        unequipBijuuBtn = "Remove",
        tailsFmt = { t -> "$t-Tail" },
        chapterLabelFmt = { start, end -> "$start–$end" },
        jumpCurrentStageBtn = "Current",
        enemiesAliveFmt = { alive, total -> "$alive/$total FOES" },
        newSquadSlotsFmt = { count -> "NEW AUTO-SQUAD ALLY UNLOCKED! (+$count)" },

        secretCodeHeader = "SECRET CODE",
        secretCodePlaceholder = "Enter secret code...",
        redeemCodeBtn = "Redeem",
        redeemSuccessMsg = "Unlocked 9,999,999 Gold, Level 100 & all 500 stages!",
        redeemInvalidMsg = "Invalid code.",

        resourcesBtn = "Resources",
        resourcesScreenTitle = "Shinobi Resources & Training",
        skillRankFmt = { cur, max -> "Lv $cur/$max" },
        allyRankFmt = { cur, max -> "Ally Lv $cur/$max" },
        trainAllyBtnFmt = { cost -> "Train ${cost}G" },
        mirrorRuleHint = "Each active companion spawns +1 mirrored enemy!"
    )

    private val AR = AppStrings(
        langToggleLabel = "EN",
        backContentDesc = "رجوع",
        levelShort = "مستوى",
        goldLabel = "ذهب",
        spLabel = "نقاط",
        ageLabel = "العمر",

        creationBadge = "سجل شينوبي قرية الورق المخفية",
        creationTitle = "أنشئ مقاتل النينجا",
        creationSubtitle = "ابدأ رحلتك في كونوها بشخصية ناروتو أوزوماكي",
        enterNameLabel = "أدخل اسمك",
        enterNamePlaceholder = "مثال: بوروتو",
        enterAgeLabel = "أدخل عمرك",
        enterAgePlaceholder = "12",
        createCharacterBtn = "إنشاء الشخصية",
        errInvalidName = "من فضلك أدخل اسم نينجا (حرفان على الأقل).",
        errInvalidAge = "من فضلك أدخل عمراً صحيحاً بين 5 و 99.",
        errInvalidProfile = "بيانات الملف غير صالحة.",

        selectedBtn = "محددة",
        selectCharacterBtn = "اختر الشخصية",
        lockedPrefix = "مقفلة",
        enterBattleTitle = "ابدأ القتال",
        enterBattleSubtitle = "خريطة 500 مرحلة قتالية (1 ضد 1 ← 1 ضد 5)",
        localMultiplayerTitle = "لعب جماعي محلي",
        localMultiplayerSubtitle = "تحدي أوفلاين عبر Wi-Fi Direct 1 ضد 1 أو تعاوني",
        settingsTitle = "الإعدادات",
        settingsSubtitle = "الأصوات والاهتزاز واللغة والصعوبة",
        skillTreeTab = "المهارات",
        gearUpgradeTab = "العتاد",
        forgeBadge = "حدادة",
        storeTab = "المتجر",

        rosterTitle = "قائمة النينجا",
        rosterSummaryFmt = { unlocked, total -> "المفتوح $unlocked / $total نينجا • أنهِ المراحل أو ارفع مستواك لفتح المزيد!" },
        specialLabel = "الخاصة",
        techniqueLabel = "تقنية",
        ultimateLabel = "القاضية",
        activeShinobiBtn = "الشخصية النشطة",
        selectShinobiBtn = "اختر المقاتل",

        stageMapTitle = "خريطة الـ 500 مرحلة",
        stageDragHint = "اختر الفصل (1–500) • 1 ضد 2 ثم 1 ضد 3 ثم 1 ضد 4 ثم 1 ضد 5",
        clearedFmt = { cleared, total -> "المنجزة $cleared/$total" },
        pwrLabel = "القوة",
        bossStageBadge = "مرحلة زعيم",
        finalBossBadge = "الزعيم الأخير",
        lockedStageFmt = { prev -> "مقفلة (أنهِ $prev)" },
        replayBossFmt = "إعادة قتال الزعيم",
        replayStageFmt = { n -> "إعادة المرحلة $n" },
        fightBossFmt = { n -> "قاتل الزعيم $n" },
        fightStageFmt = { n -> "ابدأ المرحلة $n" },
        unlockRewardFmt = { g, xp, unlockName ->
            if (unlockName != null) "+$g ذهب • +$xp خبرة • يفتح $unlockName"
            else "+$g ذهب • +$xp خبرة"
        },

        victoryBanner = "انتصار النينجا!",
        defeatBanner = "هزيمة...",
        battlePausedTitle = "إيقاف مؤقت",
        resumeFightBtn = "استكمال القتال",
        retreatStagesBtn = "العودة للمراحل",
        comboFmt = { c -> "سلسلة $c ضربات!" },
        vsLabel = "ضد",
        bossPrefix = "زعيم",
        phase2Text = "الطور الثاني: سوسانو مفعل!",
        phase1Prefix = "الطور 1",
        ckShort = "تشاكرا",
        atkLabel = "ضرب",
        comboSub = "كومبو",
        jutsuSub = "جوتسو",
        techSub = "تقنية",
        ultLabel = "قاضية",
        blockLabel = "دفاع",
        dodgeLabel = "تفادي",
        jumpLabel = "قفز",
        awakenLabel = "إيقاظ",
        activeLabel = "مفعل",

        victoryResultTitle = "انتصار — اكتملت المهمة",
        defeatResultTitle = "هزيمة — تدرب وحاول مجدداً",
        rewardsStageHpFmt = { n, title, enemy, hpPct -> "المرحلة $n: $title • ضد $enemy • الصحة المتبقية: $hpPct%" },
        goldenPerfectBadge = "صحة 100% بلا خدش — نجوم ذهبية متوهجة!",
        goldEarnedBox = "الذهب المكتسب",
        xpGainedBox = "الخبرة المكتسبة",
        maxComboBox = "أقصى كومبو",
        hitsSuffix = "ضربة",
        starsBox = "النجوم",
        levelUpFmt = { oldLv, newLv, sp -> "ارتفع المستوى! $oldLv ← $newLv (+$sp نقاط)" },
        unlockedNextFmt = { n, title -> "تم فتح: المرحلة $n: $title" },
        newShinobiFmt = { names -> "نينجا جديد مفتوح: $names" },
        nextStageBtn = "المرحلة التالية",
        replayStageBtn = "إعادة المرحلة",
        mainMenuBtn = "القائمة الرئيسية",

        skillTreeScreenTitle = "شجرة المهارات المحرمة",
        ownedBtn = "مفعلة",
        lockedBtn = "مقفلة",

        storeScreenTitle = "متجر النينجا",
        forgeScreenTitle = "حدادة تطوير العتاد",
        combatPowerFmt = { pwr -> "القوة القتالية: $pwr" },
        statMaxHp = "أقصى صحة",
        statMaxChakra = "أقصى تشاكرا",
        statAttack = "قوة الهجوم",
        statDefense = "الدفاع",
        statSpeed = "السرعة",
        statCrit = "نسبة الحرج",
        statChakraRegen = "تجدد التشاكرا",
        gearForgeBtn = "الحدادة",
        storeBtn = "المتجر",
        buyFmt = { price -> "شراء ${price} ذ" },
        equippedBtn = "مُجهّز",
        equipBtn = "تجهيز",
        maxBtn = "أقصى",
        upFmt = { cost -> "ترقية ${cost} ذ" },

        settingsScreenTitle = "الإعدادات وملف الحفظ",
        gameplayFeedbackHeader = "اللعب والصوت والاهتزاز",
        combatSoundTitle = "المؤثرات الصوتية للقتال",
        combatSoundSub = "أصوات ضربات وجوتسو واقعية بدون إنترنت",
        hapticTitle = "اهتزاز الصدمات",
        hapticSub = "اهتزاز عند الضربات القوية والقاضية",
        languageHeader = "اللغة / LANGUAGE",
        difficultyHeader = "مستوى الصعوبة",
        offlineProfileHeader = "ملف الحفظ المحلي",
        offlineProfileDesc = "تعمل اللعبة أوفلاين بالكامل. يتم حفظ المستوى والذهب والمهارات والعتاد والمراحل المفتوحة تلقائياً على جهازك.",
        shinobiProfileFmt = { name, age -> "ملف النينجا: $name • العمر $age" },
        unlockedSkillsFmt = { unlocked, total -> "المهارات المفتوحة: $unlocked / $total" },
        stagesClearedFmt = { cleared, total -> "المراحل المنجزة: $cleared / $total" },
        resetSaveBtn = "إعادة تعيين الحفظ",
        confirmResetText = "تأكيد مسح التقدم المحلي؟",
        yesResetBtn = "نعم، امسح",
        cancelBtn = "إلغاء",

        mpScreenTitle = "اللعب الجماعي عبر Wi-Fi Direct",
        wifiPermNeededTitle = "مطلوب إذن الأجهزة القريبة",
        wifiPermNeededDesc = "يحتاج النظام لإذن Wi-Fi القريب لإنشاء غرفة أو البحث عن أجهزة قريبة أوفلاين.",
        grantWifiPermBtn = "منح إذن Wi-Fi القريب",
        gameModeHeader = "وضع اللعب (أوفلاين Wi-Fi Direct)",
        hostCreateBtn = "استضافة: إنشاء غرفة",
        joinFindBtn = "انضمام: بحث عن غرف",
        devicePrefix = "الجهاز",
        wifiOfflineNote = "يتطلب هاتفين أندرويد قريبين مع تفعيل الواي فاي. لا حاجة لإنترنت.",
        roomStatusHeader = "حالة الغرفة",
        nearbyRoomsHeader = "غرف Wi-Fi القريبة",
        scanBtn = "فحص",
        hostWaitingText = "تم إنشاء الغرفة!\nاطلب من اللاعب 2 فتح اللعب الجماعي ← انضمام: بحث عن غرف.",
        clientSearchingText = "جاري البحث عن غرف قريبة...\nتأكد من ضغط المضيف على إنشاء غرفة.",
        idleGuideText = "اضغط على إنشاء غرفة أو بحث عن غرف للبدء.",
        joinBtn = "انضم",
        connectedPrefix = "متصل",
        p1HostLabel = "اللاعب 1 (المضيف)",
        p2ChallengerLabel = "اللاعب 2 (المتحدي)",
        selectFighterLabel = "اختر مقاتلك",
        readyCheckBtn = "جاهز ✓",
        readyUpBtn = "استعداد",
        startBattleBtn = "ابدأ القتال",
        leaveBtn = "مغادرة",
        readyBadge = "جاهز",
        selectingBadge = "يختار الآن",
        connectionLostTitle = "انقطع الاتصال",
        returnLobbyBtn = "العودة للغرفة",
        reconnectingBanner = "الشبكة ضعيفة — جاري إعادة الاتصال...",

        squadBijuuTab = "الفريق والبيجو",
        squadBijuuBadgeFmt = { active -> "$active/4" },
        squadBijuuScreenTitle = "الفريق الآلي ووحوش البيجو",
        autoSquadHeader = "الفريق القتالي الآلي (حتى 4 مساعدين)",
        autoSquadSubFmt = { unlocked -> "المفتوح $unlocked/4 خانات (بعد لفل 9، 29، 49، و 100)" },
        slotPrefix = "خانة",
        autoFightTag = "ضرب آلي",
        emptySlotLabel = "اضغط لاختيار مقاتل",
        unlockAtLevelFmt = { req -> "يفتح عند مستوى $req" },
        tapToAssignLabel = "اختر شخصية للخانة",
        clearSlotBtn = "إزالة",
        bijuuShrineHeader = "وحوش البيجو (1 إلى 10 ذيول)",
        targetCharacterLabel = "شراء / ربط البيجو لـ:",
        buyBijuuForCharFmt = { price -> "شراء ${price} ذ" },
        equipBijuuBtn = "تجهيز",
        equippedBijuuBtn = "مرتبط ✓",
        unequipBijuuBtn = "فك",
        tailsFmt = { t -> "$t ذيول" },
        chapterLabelFmt = { start, end -> "$start–$end" },
        jumpCurrentStageBtn = "الحالية",
        enemiesAliveFmt = { alive, total -> "$alive/$total أعداء" },
        newSquadSlotsFmt = { count -> "انضم مقاتل جديد لفريقك القتالي التلقائي! (+$count)" },

        secretCodeHeader = "الكود السري",
        secretCodePlaceholder = "أدخل الكود السري...",
        redeemCodeBtn = "تفعيل",
        redeemSuccessMsg = "تم فتح 9,999,999 ذهب، مستوى 100، وجميع الـ 500 مرحلة!",
        redeemInvalidMsg = "الكود غير صحيح.",

        resourcesBtn = "الموارد",
        resourcesScreenTitle = "الموارد والتدريب بالذهب",
        skillRankFmt = { cur, max -> "مستوى $cur/$max" },
        allyRankFmt = { cur, max -> "مساعد $cur/$max" },
        trainAllyBtnFmt = { cost -> "تطوير ${cost} ذ" },
        mirrorRuleHint = "كل مرافق تفعّله يزيد عدواً إضافياً للخصم!"
    )

    fun forLanguage(lang: AppLanguage): AppStrings = when (lang) {
        AppLanguage.EN -> EN
        AppLanguage.AR -> AR
    }

    fun heroName(id: String, fallback: String, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return fallback
        return when (id) {
            "naruto" -> "ناروتو أوزوماكي (صغير)"
            "sakura" -> "ساكورا هارونو"
            "sasuke" -> "ساسكي أوتشيها"
            "rock_lee" -> "روك لي"
            "kakashi" -> "كاكاشي هاتاكي"
            "gaara" -> "غارا"
            "might_guy" -> "مايت غاي"
            "deidara" -> "ديدارا"
            "sasori" -> "ساسوري"
            "kisame" -> "كيسامي هوشيغاكي"
            "itachi" -> "إيتاشي أوتشيها"
            "jiraiya" -> "جيرايا"
            "pain" -> "باين"
            "minato" -> "ميناتو ناميكازي"
            "madara" -> "مادارا أوتشيها"
            "kaelen" -> "كايلين كوروساوا"
            "enemy_anbu" -> "نينجا الأنبو المقنع"
            else -> fallback
        }
    }

    fun heroName(hero: CharacterTemplate, lang: AppLanguage): String = heroName(hero.id, hero.name, lang)

    fun heroTitle(hero: CharacterTemplate, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return hero.title
        return when (hero.id) {
            "naruto" -> "بطل قرية الورق المخفية"
            "sakura" -> "مقاتلة أزهار الكرز"
            "sasuke" -> "منتقم عشيرة الأوتشيها"
            "rock_lee" -> "وحش التايجوتسو الأخضر"
            "kakashi" -> "النينجا الناسخ"
            "gaara" -> "الكازيكاغي الخامس"
            "might_guy" -> "وحش كونوها الأخضر الأسطوري"
            "deidara" -> "فنان المتفجرات — الأكاتسكي"
            "sasori" -> "سيد الدمى والأكاسكي"
            "kisame" -> "وحش الضباب المخفي"
            "itachi" -> "شبح الأكاتسكي"
            "jiraiya" -> "حكيم الضفادع"
            "pain" -> "زعيم المسارات الستة"
            "minato" -> "الوميض الأصفر لكونوها"
            "madara" -> "أسطورة الأوتشيها"
            "kaelen" -> "شينوبي لهب الظل"
            else -> hero.title
        }
    }

    fun heroUnlockCondition(hero: CharacterTemplate, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return hero.unlockConditionText
        return when (hero.id) {
            "naruto" -> "شخصية مجانية (المستوى 1)"
            "sakura" -> "أنهِ المرحلة 2"
            "sasuke" -> "أنهِ المرحلة 3"
            "rock_lee" -> "أنهِ المرحلة 4"
            "kakashi" -> "اهزم زعيم المرحلة 5 (كاكاشي)"
            "gaara" -> "أنهِ المرحلة 6"
            "might_guy" -> "بلوغ المستوى 6"
            "deidara" -> "أنهِ المرحلة 7"
            "sasori" -> "بلوغ المستوى 7"
            "kisame" -> "بلوغ المستوى 8"
            "itachi" -> "اهزم إيتاشي في المرحلة 8"
            "jiraiya" -> "بلوغ المستوى 9"
            "pain" -> "اهزم باين في المرحلة 9"
            "minato" -> "بلوغ المستوى 10"
            "madara" -> "اهزم الزعيم الأخير مادارا (المرحلة 10)"
            "kaelen" -> "أنهِ المرحلة 1"
            else -> hero.unlockConditionText
        }
    }

    fun specialName(hero: CharacterTemplate, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return hero.abilities.specialName
        return when (hero.id) {
            "naruto" -> "راسينغان"
            "sakura" -> "لكمة أزهار الكرز"
            "sasuke" -> "تشيدوري"
            "rock_lee" -> "إعصار الورق"
            "kakashi" -> "رايكيري البرق"
            "gaara" -> "تسونامي الرمال"
            "might_guy" -> "الدخول الديناميكي"
            "deidara" -> "طيور الطين المتفجرة C1"
            "sasori" -> "رذاذ الرمال الحديدية"
            "kisame" -> "قنبلة قرش الماء"
            "itachi" -> "لهب أماتيراس الأسود"
            "jiraiya" -> "قنبلة زيت الضفدع المشتعل"
            "pain" -> "الدفع الجبار (شينرا)"
            "minato" -> "وميض رايجين الطائر"
            "madara" -> "لهب المدمر العظيم"
            else -> hero.abilities.specialName
        }
    }

    fun specialShort(hero: CharacterTemplate, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return hero.abilities.specialShort
        return when (hero.id) {
            "naruto" -> "راسينغان"
            "sakura" -> "تدمير"
            "sasuke" -> "تشيدوري"
            "rock_lee" -> "إعصار"
            "kakashi" -> "رايكيري"
            "gaara" -> "رمال"
            "might_guy" -> "اندفاع"
            "deidara" -> "تفجير"
            "sasori" -> "حديد"
            "kisame" -> "قرش"
            "itachi" -> "نار"
            "jiraiya" -> "جحيم"
            "pain" -> "شينرا"
            "minato" -> "وميض"
            "madara" -> "لهيب"
            else -> "جوتسو"
        }
    }

    fun techniqueShort(hero: CharacterTemplate, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return hero.abilities.techniqueShort
        return when (hero.id) {
            "naruto" -> "استنساخ"
            "sakura" -> "علاج"
            "sasuke" -> "شارينغان"
            "rock_lee" -> "بوابات"
            "kakashi" -> "نسخ"
            "gaara" -> "درع"
            "might_guy" -> "طاووس"
            "deidara" -> "لغم"
            "sasori" -> "دمية"
            "kisame" -> "سحب"
            "itachi" -> "غينجوتسو"
            "jiraiya" -> "راسين"
            "pain" -> "جذب"
            "minato" -> "انتقال"
            "madara" -> "عكس"
            else -> "تقنية"
        }
    }

    fun techName(hero: CharacterTemplate, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return hero.abilities.techniqueName
        return when (hero.id) {
            "naruto" -> "جوتسو النسخ المتعددة"
            "sakura" -> "علاج الكف الغامض"
            "sasuke" -> "كرة النار والشارينغان"
            "rock_lee" -> "تسريع البوابات الداخلية"
            "kakashi" -> "مرآة النينجا الناسخ"
            "gaara" -> "درع الرمل المطلق"
            "might_guy" -> "طاووس الصباح"
            "deidara" -> "لغم الطين C2"
            "sasori" -> "وابل إبر الدمى"
            "kisame" -> "امتصاص ساميهادا"
            "itachi" -> "تسوكويومي غينجوتسو"
            "jiraiya" -> "الراسينغان الضخم"
            "pain" -> "الجذب الشامل"
            "minato" -> "ختم الانتقال الآني"
            "madara" -> "انعكاس الأوتشيها"
            else -> hero.abilities.techniqueName
        }
    }

    fun ultName(hero: CharacterTemplate, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return hero.abilities.ultimateName
        return when (hero.id) {
            "naruto" -> "راسينشوريكين العملاقة"
            "sakura" -> "محطم أزهار الكرز القرمزية"
            "sasuke" -> "ضربة كيرين الصاعقة"
            "rock_lee" -> "نهاية اللوتس المخفية"
            "kakashi" -> "وميض كاموي رايكيري"
            "gaara" -> "دفن الرمال العملاق"
            "might_guy" -> "نمر الظهيرة (هيرودورا)"
            "deidara" -> "انفجار الفن الأسمى C0"
            "sasori" -> "عرض المئة دمية"
            "kisame" -> "قنبلة القرش الخارقة"
            "itachi" -> "ضربة سيف توتسوكا"
            "jiraiya" -> "ألترا راسينغان"
            "pain" -> "الدمار الكوكبي"
            "minato" -> "رايجين الطائر المستوى 2"
            "madara" -> "نيزك تينغاي شينسي"
            else -> hero.abilities.ultimateName
        }
    }

    fun stageTitle(stage: StageConfig, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return stage.title
        return when (stage.id) {
            "stage_1" -> "ساحة تدريب كونوها"
            "stage_2" -> "نزال أزهار الكرز"
            "stage_3" -> "جسر منافس الأوتشيها"
            "stage_4" -> "بوابات اختبار التشونين"
            "stage_5" -> "اختبار الأجراس: النينجا الناسخ"
            "stage_6" -> "عاصفة رمال سوناغاكوري"
            "stage_7" -> "كمين وادي الأكاتسكي"
            "stage_8" -> "معبد المانغيكيو القرمزي"
            "stage_9" -> "برج المطر: المسارات الستة"
            "stage_10" -> "وادي النهاية — الكسوف"
            else -> {
                val n = stage.stageNumber
                val vs = stage.enemyCount
                if (stage.enemy.isBoss) "زعيم الموجة $n (1 ضد $vs)"
                else "معركة المرحلة $n (1 ضد $vs)"
            }
        }
    }

    fun stageDifficulty(stage: StageConfig, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return stage.difficultyLabel
        return when (stage.stageNumber) {
            1 -> "غينين"
            2 -> "غينين+"
            3 -> "تشونين"
            4 -> "تشونين+"
            5 -> "زعيم جونين"
            6 -> "جونين"
            7 -> "رتبة S"
            8 -> "رتبة S+"
            9 -> "المسارات الستة"
            10 -> "الزعيم الأخير"
            else -> "1 ضد ${stage.enemyCount}"
        }
    }

    fun stageUnlockShort(stage: StageConfig, lang: AppLanguage): String? {
        return when (stage.stageNumber) {
            1 -> if (lang == AppLanguage.EN) "Kaelen" else "كايلين"
            2 -> if (lang == AppLanguage.EN) "Sakura" else "ساكورا"
            3 -> if (lang == AppLanguage.EN) "Sasuke" else "ساسكي"
            4 -> if (lang == AppLanguage.EN) "Rock Lee" else "روك لي"
            5 -> if (lang == AppLanguage.EN) "Kakashi" else "كاكاشي"
            6 -> if (lang == AppLanguage.EN) "Gaara" else "غارا"
            7 -> if (lang == AppLanguage.EN) "Deidara" else "ديدارا"
            8 -> if (lang == AppLanguage.EN) "Itachi" else "إيتاشي"
            9 -> if (lang == AppLanguage.EN) "Pain" else "باين"
            10 -> if (lang == AppLanguage.EN) "Madara" else "مادارا"
            else -> null
        }
    }

    fun enemyName(enemy: EnemyConfig, lang: AppLanguage): String = heroName(enemy.id, enemy.name, lang)

    fun enemyTitle(enemy: EnemyConfig, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return enemy.title
        return when (enemy.id) {
            "enemy_anbu" -> "منفذ العمليات السرية المقنع"
            "sakura" -> "مقاتلة أزهار الكرز"
            "sasuke" -> "عبقري الأوتشيها"
            "rock_lee" -> "متخصص التايجوتسو"
            "kakashi" -> "النينجا الناسخ"
            "gaara" -> "سيد الرمل المطلق"
            "deidara" -> "خبير متفجرات الأكاتسكي"
            "itachi" -> "شبح الأكاتسكي"
            "pain" -> "زعيم الأكاتسكي"
            "madara" -> "شبح الأوتشيها"
            else -> enemy.title
        }
    }

    fun difficultyName(diff: GameDifficulty, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return diff.name
        return when (diff) {
            GameDifficulty.GENIN -> "سهل (غينين)"
            GameDifficulty.CHUNIN -> "متوسط (تشونين)"
            GameDifficulty.KAGE -> "صعب (كاغي)"
        }
    }

    fun difficultyFullLabel(diff: GameDifficulty, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return diff.label
        return when (diff) {
            GameDifficulty.GENIN -> "غينين (عادي)"
            GameDifficulty.CHUNIN -> "تشونين (قياسي)"
            GameDifficulty.KAGE -> "كاغي (صعب)"
        }
    }

    fun branchTitle(branch: SkillBranch, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return branch.title.uppercase()
        return when (branch) {
            SkillBranch.TAIJUTSU -> "التايجوتسو (القتال الجسدي)"
            SkillBranch.NINJUTSU -> "النينجوتسو (الفنون)"
            SkillBranch.CHAKRA_CONTROL -> "التحكم بالتشاكرا"
        }
    }

    fun skillName(node: SkillNode, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return node.name
        return when (node.id) {
            "tai_1" -> "كاتا القبضة الحديدية"
            "tai_2" -> "خطوة الظل"
            "tai_3" -> "فنون الكومبو الفتاكة"
            "tai_4" -> "اندفاع البوابات الثماني"
            "nin_1" -> "ختم اللهب القرمزي"
            "nin_2" -> "موجة التنين المزدوج"
            "nin_3" -> "إيقاظ كسوف الكاغي"
            "nin_4" -> "إتقان اللفافة المحرمة"
            "chk_1" -> "وعاء الحيوية"
            "chk_2" -> "مخزون التشاكرا العميق"
            "chk_3" -> "التدفق السماوي الفائق"
            "chk_4" -> "ختم قيادة الحكيم"
            else -> node.name
        }
    }

    fun skillEffect(node: SkillNode, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return node.effectSummary
        return when (node.id) {
            "tai_1" -> "+12 هجوم لكل مستوى"
            "tai_2" -> "+12 سرعة وتفادي أطول (+4 سرعة/مستوى)"
            "tai_3" -> "+10% حرج و +15% كومبو (+3%/+6% لكل مستوى)"
            "tai_4" -> "+22 هجوم و +8% ضرر حرج لكل مستوى"
            "nin_1" -> "+12% ضرر الخاصة لكل مستوى و -5 تشاكرا"
            "nin_2" -> "موجة مزدوجة و +10% ضرر التقنية لكل مستوى"
            "nin_3" -> "إيقاظ (+35% هجوم) و +1.5ث مدة/مستوى"
            "nin_4" -> "+10% ضرر جميع الجوتسو والبيجو لكل مستوى"
            "chk_1" -> "+80 صحة و +8 دفاع لكل مستوى"
            "chk_2" -> "+28 تشاكرا و +15% تجدد لكل مستوى"
            "chk_3" -> "+20% قاضية (+10%/مستوى) وشفاء 15% صحة"
            "chk_4" -> "+9% قوة الفريق المساعد والبيجو لكل مستوى"
            else -> node.effectSummary
        }
    }

    fun skillDesc(node: SkillNode, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return node.description
        return when (node.id) {
            "tai_1" -> "يقسي ضربات النينجا بتركيز طاقة عالية."
            "tai_2" -> "يطيل مدة التفادي المناعي وخفة الحركة."
            "tai_3" -> "يوجه دقة قاتلة في كل سلسلة ضربات."
            "tai_4" -> "يحرر حدود البوابات الداخلية في كل ضربة."
            "nin_1" -> "يعزز الجوتسو الخاص بلهب تشاكرا مركز."
            "nin_2" -> "يطلق موجة كوناي ولهب إضافية خارقة."
            "nin_3" -> "يفتح زر التحول والإيقاظ أثناء القتال."
            "nin_4" -> "يربط الجوتسو المحرمة بطاقة البيجو والقتال."
            "chk_1" -> "يقوي مسارات الطاقة ضد الضربات العنيفة."
            "chk_2" -> "يوسع مخزون التشاكرا ويسرع استعادتها."
            "chk_3" -> "يضاعف قوة القدرة القاضية ويعالج جزءاً من الصحة."
            "chk_4" -> "يقوي شخصيات فريقك القتالي التلقائي والبيجو."
            else -> node.description
        }
    }

    fun equipSlotLabel(slot: EquipmentSlot, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return slot.label.uppercase()
        return when (slot) {
            EquipmentSlot.WEAPON -> "الأسلحة"
            EquipmentSlot.ARMOR -> "الدروع"
            EquipmentSlot.TALISMAN -> "التعويذات"
        }
    }

    fun equipName(item: EquipmentItem, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return item.name
        return when (item.id) {
            "iron_kunai" -> "كوناي حديد الظل"
            "blood_katana" -> "كاتانا الناب القرمزي"
            "eclipse_blade" -> "سيف أوداتشي كسوف الكاغي"
            "genin_vest" -> "درع شبكة الغينين"
            "anbu_cloak" -> "عباءة الأنبو السوداء"
            "kage_robe" -> "رداء الغيوم القرمزية"
            "ash_seal" -> "ختم تشاكرا الرماد"
            "crimson_magatama" -> "ماغاتاما قرمزية"
            "eclipse_eye" -> "شعار رينيغان الشبح"
            else -> item.name
        }
    }

    fun equipDesc(item: EquipmentItem, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return item.description
        return when (item.id) {
            "iron_kunai" -> "كوناي فولاذي أسود متوازن للمبتدئين."
            "blood_katana" -> "سيف مصقول بالتشاكرا المظلمة يخترق الدفاعات."
            "eclipse_blade" -> "نصل أسطوري يتوهج بلهب الكسوف البنفسجي."
            "genin_vest" -> "درع خفيف يرتديه مقاتلو الشينوبي."
            "anbu_cloak" -> "عباءة تسلل مقواة للمواجهات القوية."
            "kage_robe" -> "رداء احتفالي داكن محصن بأختام دفاعية."
            "ash_seal" -> "ختم ورقي يثبت تدفق التشاكرا."
            "crimson_magatama" -> "خرزة حجرية تعزز سرعة شحن الجوتسو."
            "eclipse_eye" -> "ختم عين قديم ينبض بطاقة ظلام لا محدودة."
            else -> item.description
        }
    }

    fun mpModeLabel(mode: MultiplayerMode, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return mode.label
        return when (mode) {
            MultiplayerMode.PVP_1V1 -> "قتال 1 ضد 1"
            MultiplayerMode.COOP_2P_BOSS -> "تعاوني ضد زعيم"
        }
    }

    fun mpModeSubtitle(mode: MultiplayerMode, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return mode.subtitle
        return when (mode) {
            MultiplayerMode.PVP_1V1 -> "قتال وجهاً لوجه على جهازين"
            MultiplayerMode.COOP_2P_BOSS -> "تعاون لاعب 1 + لاعب 2 ضد الزعيم"
        }
    }

    fun connectionStatusLabel(status: ConnectionStatus, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return status.label
        return when (status) {
            ConnectionStatus.IDLE -> "جاهز"
            ConnectionStatus.DISCOVERING -> "جاري البحث عن غرف"
            ConnectionStatus.HOSTING_WAITING -> "الغرفة مفتوحة — بانتظار لاعب 2"
            ConnectionStatus.CONNECTING -> "جاري الاتصال عبر Wi-Fi Direct..."
            ConnectionStatus.CONNECTED_LOBBY -> "متصل في الغرفة"
            ConnectionStatus.IN_BATTLE -> "داخل القتال"
            ConnectionStatus.RECONNECTING -> "إشارة ضعيفة — إعادة اتصال..."
            ConnectionStatus.DISCONNECTED -> "انقطع الاتصال"
            ConnectionStatus.ERROR -> "خطأ اتصال"
        }
    }
}
