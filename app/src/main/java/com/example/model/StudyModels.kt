package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class TaskPriority(val labelTr: String) {
    LOW("Düşük"),
    MEDIUM("Orta"),
    HIGH("Yüksek");

    companion object {
        fun fromRaw(raw: String?): TaskPriority =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class TimerMode(val labelTr: String, val shortTr: String) {
    FOCUS("Odaklanma", "Odak"),
    SHORT_BREAK("Kısa Mola", "Kısa"),
    LONG_BREAK("Uzun Mola", "Uzun");

    companion object {
        fun fromRaw(raw: String?): TimerMode =
            entries.firstOrNull { it.name == raw } ?: FOCUS
    }
}

enum class StatsPeriod(val labelTr: String) {
    DAILY("Günlük"),
    WEEKLY("Haftalık"),
    MONTHLY("Aylık")
}

val DefaultSubjects = listOf(
    "Matematik",
    "Türkçe",
    "Fizik",
    "Kimya",
    "Biyoloji",
    "Tarih",
    "Coğrafya",
    "İngilizce",
    "Yazılım",
    "Genel"
)

@Keep
@IgnoreExtraProperties
data class UserSettings(
    @DocumentId val id: String = "settings",
    val userId: String = "",
    val focusMinutes: Long = 25L,
    val shortBreakMinutes: Long = 5L,
    val longBreakMinutes: Long = 15L,
    val dailyGoalMinutes: Long = 120L,
    val darkMode: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "Genel",
    val targetPomodoros: Long = 1L,
    val completedPomodoros: Long = 0L,
    val completed: Boolean = false,
    val priority: String = TaskPriority.MEDIUM.name,
    val dueDateKey: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val priorityEnum: TaskPriority get() = TaskPriority.fromRaw(priority)
}

@Keep
@IgnoreExtraProperties
data class StudySession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "Genel",
    val taskId: String? = null,
    val taskTitle: String? = null,
    val durationMinutes: Long = 25L,
    val mode: String = TimerMode.FOCUS.name,
    val dateKey: String = "",
    val weekKey: String = "",
    val monthKey: String = "",
    val hourOfDay: Long = 12L,
    val note: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val modeEnum: TimerMode get() = TimerMode.fromRaw(mode)
}

enum class GoalCategory(val labelTr: String, val emoji: String) {
    DERS("Ders", "📚"),
    KISISEL("Kişisel", "🌱"),
    SAGLIK("Sağlık", "💧"),
    ALISKANLIK("Alışkanlık", "✨"),
    DIGER("Diğer", "🎯");

    companion object {
        fun fromRaw(raw: String?): GoalCategory =
            entries.firstOrNull { it.name == raw } ?: DERS
    }
}

enum class GoalPeriod(val labelTr: String) {
    DAILY("Günlük"),
    WEEKLY("Haftalık"),
    MONTHLY("Aylık"),
    LONG_TERM("Uzun Vadeli");

    companion object {
        fun fromRaw(raw: String?): GoalPeriod =
            entries.firstOrNull { it.name == raw } ?: DAILY
    }
}

@Keep
@IgnoreExtraProperties
data class StudyGoal(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = GoalCategory.DERS.name,
    val period: String = GoalPeriod.DAILY.name,
    val targetValue: Long = 1L,
    val currentValue: Long = 0L,
    val unit: String = "adet",
    val completed: Boolean = false,
    val dueDateKey: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: GoalCategory get() = GoalCategory.fromRaw(category)
    val periodEnum: GoalPeriod get() = GoalPeriod.fromRaw(period)
    val progressRatio: Float
        get() = if (targetValue <= 0L) 0f
        else (currentValue.toFloat() / targetValue.toFloat()).coerceIn(0f, 1f)
}

enum class JournalMood(val emoji: String, val labelTr: String, val score: Int) {
    GREAT("😄", "Harika", 5),
    GOOD("🙂", "İyi", 4),
    OKAY("😐", "Normal", 3),
    TIRED("😔", "Yorucu", 2),
    TOUGH("😫", "Zor", 1);

    companion object {
        fun fromRaw(raw: String?): JournalMood =
            entries.firstOrNull { it.name == raw } ?: GOOD
    }
}

val DefaultJournalTags = listOf(
    "Verimli",
    "Odaklı",
    "Sakin",
    "Dinlenmiş",
    "Motive",
    "Minnettar",
    "Yorgun",
    "Stresli"
)

@Keep
@IgnoreExtraProperties
data class DailyJournalEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val mood: String = JournalMood.GOOD.name,
    val tags: List<String> = emptyList(),
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val moodEnum: JournalMood get() = JournalMood.fromRaw(mood)
}

enum class AmbientTrackType {
    RAIN, OCEAN_WAVES, WINTER_WIND, NIGHT_CRICKETS,
    FOREST_BIRDS, THUNDER_RAIN, MOUNTAIN_STREAM,
    LIBRARY, CAFE_MURMUR, FIREPLACE, TRAIN_JOURNEY,
    LOFI_PAD, SOFT_PIANO, SINGING_BOWL,
    WIND_CHIMES, CELTIC_HARP, AMBIENT_FLUTE,
    CELLO_DRONE, MUSIC_BOX, ACOUSTIC_GUITAR, ELECTRIC_PIANO,
    KALIMBA, WARM_SYNTH, SNOW_CRUNCH, VINYL_LOFI,
    WHITE_FOCUS, ALPHA_WAVE, CLOCK_TICK, PINK_NOISE, DEEP_BROWN
}

data class AmbientTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val type: AmbientTrackType,
    @DrawableRes val coverRes: Int? = null
)

val OdakAmbientTracks = listOf(
    AmbientTrack(
        id = "rain",
        title = "Orman Yağmuru",
        subtitle = "Cama vuran yumuşak yağmur ve rüzgar dokusu",
        category = "Doğa",
        type = AmbientTrackType.RAIN,
        coverRes = R.drawable.img_music_rain_1797681159627
    ),
    AmbientTrack(
        id = "library",
        title = "Sessiz Kütüphane",
        subtitle = "Sıcak, derin ve dengeli kahverengi gürültü",
        category = "Ortam",
        type = AmbientTrackType.LIBRARY,
        coverRes = R.drawable.img_music_cafe_1797681159861
    ),
    AmbientTrack(
        id = "lofi_pad",
        title = "Gece Lofi Akorları",
        subtitle = "Sakinleştirici, nefes alan sıcak enstrümantal pad",
        category = "Müzik",
        type = AmbientTrackType.LOFI_PAD,
        coverRes = R.drawable.img_music_lofi_1797681160478
    ),
    AmbientTrack(
        id = "winter_wind",
        title = "Kar Rüzgarı",
        subtitle = "Çam ağaçları arasında esen dingin kış esintisi",
        category = "Doğa",
        type = AmbientTrackType.WINTER_WIND
    ),
    AmbientTrack(
        id = "ocean_waves",
        title = "Okyanus Dalgaları",
        subtitle = "Yavaş ve ritmik kıyıya vuran sakin deniz sesi",
        category = "Doğa",
        type = AmbientTrackType.OCEAN_WAVES
    ),
    AmbientTrack(
        id = "soft_piano",
        title = "Yumuşak Piyano",
        subtitle = "Aralıklı düşen huzurlu pentatonik melodi notaları",
        category = "Müzik",
        type = AmbientTrackType.SOFT_PIANO
    ),
    AmbientTrack(
        id = "cafe_murmur",
        title = "Sıcak Kafe Ortamı",
        subtitle = "Uzakta hafif fincan sesleri ve dingin uğultu",
        category = "Ortam",
        type = AmbientTrackType.CAFE_MURMUR
    ),
    AmbientTrack(
        id = "fireplace",
        title = "Şömine Çıtırtısı",
        subtitle = "Soğuk akşamlar için sıcak çıtırtı ve uğultu",
        category = "Ortam",
        type = AmbientTrackType.FIREPLACE
    ),
    AmbientTrack(
        id = "singing_bowl",
        title = "Tibet Çanağı",
        subtitle = "Zihni berraklaştıran harmonik çan rezonansı",
        category = "Müzik",
        type = AmbientTrackType.SINGING_BOWL
    ),
    AmbientTrack(
        id = "night_crickets",
        title = "Gece Çayırı",
        subtitle = "Uzakta yumuşak akşam doğası ve cırcır ritmi",
        category = "Doğa",
        type = AmbientTrackType.NIGHT_CRICKETS
    ),
    AmbientTrack(
        id = "white_focus",
        title = "Derin Maskeleme",
        subtitle = "Dış sesleri bastıran yumuşak odak filtresi",
        category = "Odak",
        type = AmbientTrackType.WHITE_FOCUS
    ),
    AmbientTrack(
        id = "alpha_wave",
        title = "Alfa Odak Dalgası",
        subtitle = "Düşük frekanslı dingin konsantrasyon tonu",
        category = "Odak",
        type = AmbientTrackType.ALPHA_WAVE
    ),
    AmbientTrack(
        id = "forest_birds",
        title = "Sabah Ormanı",
        subtitle = "Hafif kuş cıvıltıları ve taze yaprak hışırtısı",
        category = "Doğa",
        type = AmbientTrackType.FOREST_BIRDS
    ),
    AmbientTrack(
        id = "thunder_rain",
        title = "Fırtınalı Gece",
        subtitle = "Uzaktan gelen yumuşak gök gürültüsü ve yağmur",
        category = "Doğa",
        type = AmbientTrackType.THUNDER_RAIN
    ),
    AmbientTrack(
        id = "mountain_stream",
        title = "Dağ Deresi",
        subtitle = "Berrak ve akışkan sakin dere şırıltısı",
        category = "Doğa",
        type = AmbientTrackType.MOUNTAIN_STREAM
    ),
    AmbientTrack(
        id = "wind_chimes",
        title = "Rüzgar Çanları",
        subtitle = "Hafif esintide çınlayan zarif bahçe çanları",
        category = "Müzik",
        type = AmbientTrackType.WIND_CHIMES
    ),
    AmbientTrack(
        id = "train_journey",
        title = "Gece Treni",
        subtitle = "Raylarda ritmik ve huzurlu yolculuk uğultusu",
        category = "Ortam",
        type = AmbientTrackType.TRAIN_JOURNEY
    ),
    AmbientTrack(
        id = "clock_tick",
        title = "Çalışma Saati",
        subtitle = "Odak ritmini koruyan yumuşak mekanik tıkırtı",
        category = "Odak",
        type = AmbientTrackType.CLOCK_TICK
    ),
    AmbientTrack(
        id = "celtic_harp",
        title = "Sakin Arp",
        subtitle = "Sıcak ve dingin pentatonik arp arpejleri",
        category = "Müzik",
        type = AmbientTrackType.CELTIC_HARP
    ),
    AmbientTrack(
        id = "ambient_flute",
        title = "Mistik Flüt",
        subtitle = "Nefes gibi akan huzurlu bambu flüt melodisi",
        category = "Müzik",
        type = AmbientTrackType.AMBIENT_FLUTE
    ),
    AmbientTrack(
        id = "pink_noise",
        title = "Pembe Gürültü",
        subtitle = "Kulak yormayan dengeli ve yumuşak frekans örtüsü",
        category = "Odak",
        type = AmbientTrackType.PINK_NOISE
    ),
    AmbientTrack(
        id = "deep_brown",
        title = "Derin Bas Gürültüsü",
        subtitle = "Dış sesleri tamamen yumuşatan sıcak alt frekans",
        category = "Odak",
        type = AmbientTrackType.DEEP_BROWN
    ),
    AmbientTrack(
        id = "cello_drone",
        title = "Sıcak Çello",
        subtitle = "Derin ve huzurlu uzun yaylı çello armonileri",
        category = "Müzik",
        type = AmbientTrackType.CELLO_DRONE
    ),
    AmbientTrack(
        id = "music_box",
        title = "Müzik Kutusu",
        subtitle = "Sakinleştiren zarif ve berrak ninni tınıları",
        category = "Müzik",
        type = AmbientTrackType.MUSIC_BOX
    ),
    AmbientTrack(
        id = "acoustic_guitar",
        title = "Akustik Gitar",
        subtitle = "Yumuşak parmak tekniğiyle çalınan sıcak gitar arpejleri",
        category = "Müzik",
        type = AmbientTrackType.ACOUSTIC_GUITAR
    ),
    AmbientTrack(
        id = "electric_piano",
        title = "Rhodes Piyano",
        subtitle = "Tatlı tremololu kadife elektrik piyano akorları",
        category = "Müzik",
        type = AmbientTrackType.ELECTRIC_PIANO
    ),
    AmbientTrack(
        id = "kalimba",
        title = "Huzurlu Kalimba",
        subtitle = "Dingin ritimli sıcak ahşap parmak piyanosu",
        category = "Müzik",
        type = AmbientTrackType.KALIMBA
    ),
    AmbientTrack(
        id = "warm_synth",
        title = "Uzay Ambiyansı",
        subtitle = "Derin okuma ve kodlama için ferah synth pad",
        category = "Müzik",
        type = AmbientTrackType.WARM_SYNTH
    ),
    AmbientTrack(
        id = "snow_crunch",
        title = "Karlı Yürüyüş",
        subtitle = "Sessiz kış gecesinde yumuşak kar adımları ve esinti",
        category = "Doğa",
        type = AmbientTrackType.SNOW_CRUNCH
    ),
    AmbientTrack(
        id = "vinyl_lofi",
        title = "Plak Çıtırtısı",
        subtitle = "Nostaljik sıcaklık katan yumuşak vinil dokusu",
        category = "Ortam",
        type = AmbientTrackType.VINYL_LOFI
    )
)

data class MusicPreset(
    val id: String,
    val title: String,
    val description: String,
    val levels: Map<String, Float>
)

val OdakMusicPresets = listOf(
    MusicPreset(
        id = "snowy_cabin",
        title = "Karlı Akşam",
        description = "Kar Rüzgarı + Şömine",
        levels = mapOf("winter_wind" to 0.55f, "fireplace" to 0.55f)
    ),
    MusicPreset(
        id = "rainy_library",
        title = "Yağmurlu Kütüphane",
        description = "Yağmur + Kütüphane",
        levels = mapOf("rain" to 0.65f, "library" to 0.45f)
    ),
    MusicPreset(
        id = "piano_sea",
        title = "Piyano & Deniz",
        description = "Piyano + Okyanus",
        levels = mapOf("soft_piano" to 0.55f, "ocean_waves" to 0.5f)
    ),
    MusicPreset(
        id = "night_focus",
        title = "Gece Maratonu",
        description = "Lofi Pad + Yağmur",
        levels = mapOf("lofi_pad" to 0.6f, "rain" to 0.35f)
    ),
    MusicPreset(
        id = "cozy_study",
        title = "Kafe Köşesi",
        description = "Kafe + Lofi Pad",
        levels = mapOf("cafe_murmur" to 0.55f, "lofi_pad" to 0.4f)
    ),
    MusicPreset(
        id = "deep_mask",
        title = "Kesintisiz Odak",
        description = "Maskeleme + Alfa",
        levels = mapOf("white_focus" to 0.5f, "alpha_wave" to 0.35f)
    ),
    MusicPreset(
        id = "forest_harp",
        title = "Ormanda Arp",
        description = "Sabah Ormanı + Arp",
        levels = mapOf("forest_birds" to 0.55f, "celtic_harp" to 0.5f)
    ),
    MusicPreset(
        id = "night_train_storm",
        title = "Yağmurlu Tren",
        description = "Gece Treni + Fırtına",
        levels = mapOf("train_journey" to 0.55f, "thunder_rain" to 0.45f)
    ),
    MusicPreset(
        id = "vinyl_rhodes",
        title = "Plak & Rhodes",
        description = "Rhodes Piyano + Plak",
        levels = mapOf("electric_piano" to 0.58f, "vinyl_lofi" to 0.48f)
    ),
    MusicPreset(
        id = "cello_snow",
        title = "Kış Çellosu",
        description = "Sıcak Çello + Kar Rüzgarı",
        levels = mapOf("cello_drone" to 0.55f, "winter_wind" to 0.40f)
    )
)

object StudyDateUtils {
    private val trLocale = Locale("tr", "TR")

    private val shortMonths = arrayOf(
        "Oca", "Şub", "Mar", "Nis", "May", "Haz",
        "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"
    )
    private val fullMonths = arrayOf(
        "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
        "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"
    )
    private val shortDays = arrayOf("Paz", "Pzt", "Sal", "Çar", "Per", "Cum", "Cmt")

    fun calendarOf(year: Int, monthZeroBased: Int, day: Int): Calendar =
        Calendar.getInstance(trLocale).apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

    fun todayCalendar(): Calendar = Calendar.getInstance(trLocale).apply {
        firstDayOfWeek = Calendar.MONDAY
        minimalDaysInFirstWeek = 4
    }

    fun dateKey(cal: Calendar): String = String.format(
        Locale.US,
        "%04d-%02d-%02d",
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH)
    )

    fun todayKey(): String = dateKey(todayCalendar())

    fun monthKey(cal: Calendar): String = String.format(
        Locale.US,
        "%04d-%02d",
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1
    )

    fun currentMonthKey(): String = monthKey(todayCalendar())

    fun weekKey(cal: Calendar): String {
        val c = (cal.clone() as Calendar).apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
        }
        val week = c.get(Calendar.WEEK_OF_YEAR)
        val month = c.get(Calendar.MONTH)
        var weekYear = c.get(Calendar.YEAR)
        if (month == Calendar.JANUARY && week >= 52) weekYear -= 1
        if (month == Calendar.DECEMBER && week == 1) weekYear += 1
        return String.format(Locale.US, "%04d-W%02d", weekYear, week)
    }

    fun currentWeekKey(): String = weekKey(todayCalendar())

    fun parseDateKey(key: String): Calendar {
        val parts = key.split("-")
        return if (parts.size == 3) {
            val y = parts[0].toIntOrNull() ?: 2026
            val m = (parts[1].toIntOrNull() ?: 1) - 1
            val d = parts[2].toIntOrNull() ?: 1
            calendarOf(y, m, d)
        } else {
            todayCalendar()
        }
    }

    fun shiftDays(dateKey: String, deltaDays: Int): String {
        val cal = parseDateKey(dateKey)
        cal.add(Calendar.DAY_OF_MONTH, deltaDays)
        return dateKey(cal)
    }

    fun shortDayLabel(dateKey: String): String {
        val cal = parseDateKey(dateKey)
        return shortDays[cal.get(Calendar.DAY_OF_WEEK) - 1]
    }

    fun shortMonthName(monthZeroBased: Int): String =
        shortMonths[monthZeroBased.coerceIn(0, 11)]

    fun fullMonthTitle(year: Int, monthZeroBased: Int): String =
        "${fullMonths[monthZeroBased.coerceIn(0, 11)]} $year"

    fun readableDate(dateKey: String): String {
        val today = todayKey()
        if (dateKey == today) return "Bugün"
        if (dateKey == shiftDays(today, 1)) return "Yarın"
        if (dateKey == shiftDays(today, -1)) return "Dün"
        val cal = parseDateKey(dateKey)
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = fullMonths[cal.get(Calendar.MONTH)]
        return "$day $month ${cal.get(Calendar.YEAR)}"
    }

    fun formatDuration(minutes: Int): String {
        if (minutes <= 0) return "0 dk"
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "${h}sa ${m}dk"
            h > 0 -> "${h}sa"
            else -> "${m} dk"
        }
    }

    fun formatDurationShort(minutes: Int): String {
        if (minutes <= 0) return "0"
        return if (minutes >= 60) {
            val h = minutes / 60f
            if (minutes % 60 == 0) "${minutes / 60}s"
            else String.format(Locale.US, "%.1fs", h)
        } else {
            "${minutes}d"
        }
    }

    fun daysInMonth(year: Int, monthZeroBased: Int): Int {
        val cal = calendarOf(year, monthZeroBased, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    // 0 = Monday .. 6 = Sunday
    fun firstDayOfMonthOffsetMonday(year: Int, monthZeroBased: Int): Int {
        val cal = calendarOf(year, monthZeroBased, 1)
        val dow = cal.get(Calendar.DAY_OF_WEEK) // Sun=1, Mon=2..Sat=7
        return if (dow == Calendar.SUNDAY) 6 else dow - 2
    }
}

data class ComparisonBarPoint(
    val label: String,
    val detailLabel: String,
    val currentMinutes: Int,
    val previousMinutes: Int
)

data class SubjectBreakdown(
    val subject: String,
    val minutes: Int,
    val percentage: Float,
    val sessionCount: Int
)

data class TimeSlotStat(
    val label: String,
    val range: String,
    val minutes: Int
)

data class PeriodComparisonSummary(
    val period: StatsPeriod,
    val currentTotalMinutes: Int,
    val previousTotalMinutes: Int,
    val deltaPercent: Int,
    val currentAverageMinutes: Int,
    val bestLabel: String,
    val bestMinutes: Int,
    val completedPomodoros: Int,
    val activeStreakDays: Int,
    val points: List<ComparisonBarPoint>,
    val subjectBreakdown: List<SubjectBreakdown>,
    val timeOfDayStats: List<TimeSlotStat>
)

object AnalyticsCalculator {

    fun focusSessions(sessions: List<StudySession>): List<StudySession> =
        sessions.filter { it.modeEnum == TimerMode.FOCUS }

    fun calculateStreakDays(sessions: List<StudySession>): Int {
        val activeDates = focusSessions(sessions)
            .filter { it.durationMinutes > 0L }
            .map { it.dateKey }
            .toSet()
        if (activeDates.isEmpty()) return 0

        var cursor = StudyDateUtils.todayKey()
        if (!activeDates.contains(cursor)) {
            cursor = StudyDateUtils.shiftDays(cursor, -1)
        }
        var streak = 0
        while (activeDates.contains(cursor)) {
            streak++
            cursor = StudyDateUtils.shiftDays(cursor, -1)
        }
        return streak
    }

    fun compareDay(sessions: List<StudySession>, dateKey: String): Pair<Int, Int> {
        val focus = focusSessions(sessions)
        val cur = focus.filter { it.dateKey == dateKey }.sumOf { it.durationMinutes.toInt() }
        val prevKey = StudyDateUtils.shiftDays(dateKey, -1)
        val prev = focus.filter { it.dateKey == prevKey }.sumOf { it.durationMinutes.toInt() }
        return cur to prev
    }

    fun compareWeek(sessions: List<StudySession>, referenceCal: Calendar = StudyDateUtils.todayCalendar()): Pair<Int, Int> {
        val focus = focusSessions(sessions)
        val curWeekKey = StudyDateUtils.weekKey(referenceCal)
        val prevCal = (referenceCal.clone() as Calendar).apply { add(Calendar.WEEK_OF_YEAR, -1) }
        val prevWeekKey = StudyDateUtils.weekKey(prevCal)
        val cur = focus.filter { it.weekKey == curWeekKey }.sumOf { it.durationMinutes.toInt() }
        val prev = focus.filter { it.weekKey == prevWeekKey }.sumOf { it.durationMinutes.toInt() }
        return cur to prev
    }

    fun compareMonth(sessions: List<StudySession>, year: Int, monthZeroBased: Int): Pair<Int, Int> {
        val focus = focusSessions(sessions)
        val curCal = StudyDateUtils.calendarOf(year, monthZeroBased, 1)
        val prevCal = (curCal.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
        val curKey = StudyDateUtils.monthKey(curCal)
        val prevKey = StudyDateUtils.monthKey(prevCal)
        val cur = focus.filter { it.monthKey == curKey }.sumOf { it.durationMinutes.toInt() }
        val prev = focus.filter { it.monthKey == prevKey }.sumOf { it.durationMinutes.toInt() }
        return cur to prev
    }

    fun buildPeriodSummary(
        allSessions: List<StudySession>,
        period: StatsPeriod
    ): PeriodComparisonSummary {
        val focus = focusSessions(allSessions)
        val byDate = focus.groupBy { it.dateKey }.mapValues { e -> e.value.sumOf { it.durationMinutes.toInt() } }
        val byWeek = focus.groupBy { it.weekKey }.mapValues { e -> e.value.sumOf { it.durationMinutes.toInt() } }
        val byMonth = focus.groupBy { it.monthKey }.mapValues { e -> e.value.sumOf { it.durationMinutes.toInt() } }

        val today = StudyDateUtils.todayCalendar()
        val points = mutableListOf<ComparisonBarPoint>()
        val filteredSessions: List<StudySession>
        val curTotal: Int
        val prevTotal: Int
        val avgMinutes: Int

        when (period) {
            StatsPeriod.DAILY -> {
                val curKeys = mutableListOf<String>()
                for (i in 6 downTo 0) {
                    val c = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -i) }
                    val prevC = (c.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -7) }
                    val k = StudyDateUtils.dateKey(c)
                    val pk = StudyDateUtils.dateKey(prevC)
                    curKeys.add(k)
                    val label = StudyDateUtils.shortDayLabel(k)
                    val dayNum = c.get(Calendar.DAY_OF_MONTH)
                    val mShort = StudyDateUtils.shortMonthName(c.get(Calendar.MONTH))
                    points.add(
                        ComparisonBarPoint(
                            label = label,
                            detailLabel = "$dayNum $mShort (${label})",
                            currentMinutes = byDate[k] ?: 0,
                            previousMinutes = byDate[pk] ?: 0
                        )
                    )
                }
                curTotal = points.sumOf { it.currentMinutes }
                prevTotal = points.sumOf { it.previousMinutes }
                avgMinutes = (curTotal / 7f).roundToInt()
                filteredSessions = focus.filter { it.dateKey in curKeys }
            }

            StatsPeriod.WEEKLY -> {
                val curWeekKeys = mutableListOf<String>()
                for (i in 5 downTo 0) {
                    val c = (today.clone() as Calendar).apply { add(Calendar.WEEK_OF_YEAR, -i) }
                    val prevC = (c.clone() as Calendar).apply { add(Calendar.WEEK_OF_YEAR, -6) }
                    val wk = StudyDateUtils.weekKey(c)
                    val pwk = StudyDateUtils.weekKey(prevC)
                    curWeekKeys.add(wk)
                    val shortLabel = if (i == 0) "Bu Hf" else "-${i} Hf"
                    points.add(
                        ComparisonBarPoint(
                            label = shortLabel,
                            detailLabel = "$wk haftası",
                            currentMinutes = byWeek[wk] ?: 0,
                            previousMinutes = byWeek[pwk] ?: 0
                        )
                    )
                }
                curTotal = points.sumOf { it.currentMinutes }
                prevTotal = points.sumOf { it.previousMinutes }
                avgMinutes = (curTotal / 6f).roundToInt()
                filteredSessions = focus.filter { it.weekKey in curWeekKeys }
            }

            StatsPeriod.MONTHLY -> {
                val curMonthKeys = mutableListOf<String>()
                for (i in 5 downTo 0) {
                    val c = (today.clone() as Calendar).apply {
                        set(Calendar.DAY_OF_MONTH, 1)
                        add(Calendar.MONTH, -i)
                    }
                    val prevC = (c.clone() as Calendar).apply { add(Calendar.MONTH, -6) }
                    val mk = StudyDateUtils.monthKey(c)
                    val pmk = StudyDateUtils.monthKey(prevC)
                    curMonthKeys.add(mk)
                    val label = StudyDateUtils.shortMonthName(c.get(Calendar.MONTH))
                    val year = c.get(Calendar.YEAR)
                    points.add(
                        ComparisonBarPoint(
                            label = label,
                            detailLabel = "$label $year",
                            currentMinutes = byMonth[mk] ?: 0,
                            previousMinutes = byMonth[pmk] ?: 0
                        )
                    )
                }
                curTotal = points.sumOf { it.currentMinutes }
                prevTotal = points.sumOf { it.previousMinutes }
                avgMinutes = (curTotal / 6f).roundToInt()
                filteredSessions = focus.filter { it.monthKey in curMonthKeys }
            }
        }

        val deltaPercent = when {
            prevTotal == 0 && curTotal > 0 -> 100
            prevTotal == 0 -> 0
            else -> (((curTotal - prevTotal).toFloat() / prevTotal.toFloat()) * 100f).roundToInt()
        }

        val bestPoint = points.maxByOrNull { it.currentMinutes }
        val subjectTotal = filteredSessions.sumOf { it.durationMinutes.toInt() }.coerceAtLeast(1)
        val subjects = filteredSessions
            .groupBy { it.subject.ifBlank { "Genel" } }
            .map { (subj, list) ->
                val mins = list.sumOf { it.durationMinutes.toInt() }
                SubjectBreakdown(
                    subject = subj,
                    minutes = mins,
                    percentage = mins.toFloat() / subjectTotal.toFloat(),
                    sessionCount = list.size
                )
            }
            .sortedByDescending { it.minutes }

        val timeSlots = listOf(
            TimeSlotStat(
                label = "Sabah",
                range = "05–11",
                minutes = filteredSessions.filter { it.hourOfDay in 5..11 }.sumOf { it.durationMinutes.toInt() }
            ),
            TimeSlotStat(
                label = "Öğle",
                range = "12–16",
                minutes = filteredSessions.filter { it.hourOfDay in 12..16 }.sumOf { it.durationMinutes.toInt() }
            ),
            TimeSlotStat(
                label = "Akşam",
                range = "17–21",
                minutes = filteredSessions.filter { it.hourOfDay in 17..21 }.sumOf { it.durationMinutes.toInt() }
            ),
            TimeSlotStat(
                label = "Gece",
                range = "22–04",
                minutes = filteredSessions.filter { it.hourOfDay >= 22 || it.hourOfDay <= 4 }.sumOf { it.durationMinutes.toInt() }
            )
        )

        return PeriodComparisonSummary(
            period = period,
            currentTotalMinutes = curTotal,
            previousTotalMinutes = prevTotal,
            deltaPercent = deltaPercent,
            currentAverageMinutes = avgMinutes,
            bestLabel = if ((bestPoint?.currentMinutes ?: 0) > 0) bestPoint!!.label else "—",
            bestMinutes = bestPoint?.currentMinutes ?: 0,
            completedPomodoros = filteredSessions.size,
            activeStreakDays = calculateStreakDays(allSessions),
            points = points,
            subjectBreakdown = subjects,
            timeOfDayStats = timeSlots
        )
    }
}
