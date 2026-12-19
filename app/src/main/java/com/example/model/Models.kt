package com.example.model

enum class AppDestination(val route: String) {
    DASHBOARD("dashboard"),
    QUESTS("quests"),
    TIMER("timer"),
    SHOP("shop"),
    STATS("stats"),
    PROFILE("profile"),
    SETTINGS("settings");

    val isMainTab: Boolean
        get() = this == DASHBOARD || this == QUESTS || this == TIMER || this == SHOP || this == STATS
}

enum class AppThemeId(val storageKey: String, val labelFa: String, val subtitleFa: String) {
    ROYAL_PURPLE("purple", "بنفش سلطنتی", "طلایی و بنفش (پیش‌فرض)"),
    EMERALD("emerald", "سبز زمردی", "Emerald & Gold"),
    CRIMSON("crimson", "قرمز یاقوتی", "Crimson & Gold"),
    MIDNIGHT("midnight", "آبی نیمه‌شب", "Midnight & Gold");

    companion object {
        fun fromKey(key: String): AppThemeId = entries.find { it.storageKey == key } ?: ROYAL_PURPLE
    }
}

enum class NumeralFormat(val storageKey: String) {
    PERSIAN("fa"),
    ENGLISH("en");

    companion object {
        fun fromKey(key: String): NumeralFormat = entries.find { it.storageKey == key } ?: PERSIAN
    }
}

enum class QuestDifficulty(val storageKey: String, val labelFa: String, val defaultXp: Int) {
    EASY("easy", "آسان", 25),
    MEDIUM("medium", "متوسط", 50),
    HARD("hard", "سخت", 100),
    LEGENDARY("legendary", "افسانه‌ای", 250);

    companion object {
        fun fromKey(key: String): QuestDifficulty = entries.find { it.storageKey == key } ?: MEDIUM
    }
}

enum class QuestType(val storageKey: String, val labelFa: String) {
    NORMAL("normal", "عادی"),
    TIMED("timed", "زمان‌دار"),
    RECURRING("recurring", "تکرارشونده");

    companion object {
        fun fromKey(key: String): QuestType = entries.find { it.storageKey == key } ?: NORMAL
    }
}

enum class QuestStatus(val storageKey: String, val labelFa: String) {
    PENDING("pending", "انجام نشده"),
    IN_PROGRESS("in_progress", "در حال انجام"),
    COMPLETED("completed", "تکمیل شده");

    companion object {
        fun fromKey(key: String): QuestStatus = entries.find { it.storageKey == key } ?: PENDING
    }
}

enum class MoodType(val storageKey: String, val emoji: String, val labelFa: String, val shortFa: String, val score: Int) {
    GREAT("great", "😄", "عالی", "عالی", 5),
    GOOD("good", "🙂", "خوب", "خوب", 4),
    NEUTRAL("neutral", "😐", "معمولی", "معمولی", 3),
    TIRED("tired", "😴", "خسته", "خسته", 2),
    HARD_DAY("hard", "😤", "روز سختی دارم", "روز سخت", 1);

    companion object {
        fun fromKey(key: String): MoodType = entries.find { it.storageKey == key } ?: GREAT
    }
}

enum class HeroRank(val labelFa: String, val minLevel: Int) {
    NOVICE("تازه‌کار", 1),
    ADVENTURER("ماجراجو", 4),
    WARRIOR("جنگجو", 8),
    HERO("قهرمان", 12),
    MASTER("استاد", 18),
    LEGEND("افسانه", 25);

    companion object {
        fun forLevel(level: Int): HeroRank = entries.lastOrNull { level >= it.minLevel } ?: NOVICE
    }
}

data class FocusPreset(
    val id: String,
    val name: String,
    val seconds: Int,
    val iconName: String,
    val isCustom: Boolean = false,
)

data class EquipmentItem(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String,
    val priceCoins: Int,
    val isOwnedByDefault: Boolean = false,
)

data class AchievementItem(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Int,
    val iconName: String,
    val isUnlocked: Boolean,
    val unlockedDateFa: String?,
)

data class DailyQuote(
    val id: String,
    val category: String,
    val text: String,
)

data class FloatingXpEvent(
    val id: Long,
    val text: String,
    val isEmerald: Boolean = true,
)

val DEFAULT_FOCUS_PRESETS = listOf(
    FocusPreset("preset-10m", "۱۰ دقیقه", 10 * 60, "bolt"),
    FocusPreset("preset-30m", "۳۰ دقیقه", 30 * 60, "hourglass_bottom"),
    FocusPreset("preset-1h", "۱ ساعت", 60 * 60, "schedule"),
    FocusPreset("preset-2h", "۲ ساعت", 120 * 60, "timelapse"),
    FocusPreset("preset-sleep", "خواب ۷ ساعت و ۳۰ دقیقه", (7 * 60 + 30) * 60, "bedtime"),
    FocusPreset("preset-study", "مطالعه", 45 * 60, "menu_book"),
    FocusPreset("preset-workout", "ورزش", 40 * 60, "fitness_center"),
    FocusPreset("preset-focus", "تمرکز", 25 * 60, "psychology"),
    FocusPreset("preset-rest", "استراحت", 15 * 60, "local_cafe"),
)

val QUEST_CATEGORIES = listOf("یادگیری", "سلامت", "کار", "خلاقیت", "شخصی")
val RECURRENCE_OPTIONS = listOf("روزانه", "هفتگی", "ماهانه")
val REWARD_ICON_OPTIONS = listOf(
    "sports_esports", "movie", "fastfood", "redeem",
    "local_cafe", "headphones", "auto_stories", "flight",
)

val DEFAULT_EQUIPMENT = listOf(
    EquipmentItem(
        id = "eq_gold_frame",
        title = "قاب آواتار طلایی",
        description = "درخشش افسانه‌ای دور تصویر قهرمان",
        iconName = "workspace_premium",
        priceCoins = 0,
        isOwnedByDefault = true,
    ),
    EquipmentItem(
        id = "eq_shadow_cloak",
        title = "شنل سایه",
        description = "پس‌زمینه بنفش تیره برای کارت پروفایل",
        iconName = "checkroom",
        priceCoins = 0,
        isOwnedByDefault = true,
    ),
    EquipmentItem(
        id = "eq_focus_crest",
        title = "نشان تمرکز",
        description = "نشان ویژه کنار نام در جدول قهرمانان",
        iconName = "flare",
        priceCoins = 500,
        isOwnedByDefault = false,
    ),
)

val DEFAULT_QUOTES = listOf(
    DailyQuote("qt1", "نظم و استمرار", "«قهرمانان واقعی در روزهایی ساخته می‌شوند که با وجود خستگی، یک قدم کوچک به جلو برمی‌دارند.»"),
    DailyQuote("qt2", "تمرکز عمیق", "«یک ساعت تمرکز خالص ارزشمندتر از یک روز کامل تلاش پراکنده است.»"),
    DailyQuote("qt3", "رشد تدریجی", "«هر مأموریت کوچک، سنگی در ساخت قلعه شخصیت و اراده توست.»"),
    DailyQuote("qt4", "شجاعت آغاز", "«سخت‌ترین بخش هر افسانه، برداشتن گام اول پیش از طلوع آفتاب است.»"),
    DailyQuote("qt5", "تداوم پیروزی", "«موفقیت نتیجه تصمیم‌های بزرگ نیست؛ نتیجه عادت‌های کوچک و روزانه است.»"),
)
