package ru.kopilka.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.ceil
import kotlin.random.Random

private data class KopilkaPalette(
    val background: Color,
    val surface: Color,
    val text: Color,
    val secondaryText: Color,
    val primary: Color,
    val softPrimary: Color,
    val muted: Color,
    val outline: Color,
    val green: Color,
    val red: Color,
    val isDark: Boolean,
    val onPrimary: Color,
    val backgroundEnd: Color,
    // Главная карточка цели: собственные цвета, чтобы белый текст читался в любой теме.
    val heroStart: Color,
    val heroEnd: Color,
    val heroMuted: Color,
    val heroAccent: Color
)

private enum class KopilkaTheme(val title: String, val description: String) {
    CARAMEL("Карамель", "Тёплый уютный тон"),
    MIDNIGHT("Ночной город", "Контрастный тёмный стиль"),
    LAVENDER("Лаванда", "Мягкий фиолетовый акцент");

    val palette: KopilkaPalette
        get() = when (this) {
            CARAMEL -> KopilkaPalette(
                background = Color(0xFFFBF0E3), surface = Color(0xFFFFFCF7), text = Color(0xFF422C22),
                secondaryText = Color(0xFF6B4A39), primary = Color(0xFF9A4830), softPrimary = Color(0xFFF6DCCB),
                muted = Color(0xFF6B5A50), outline = Color(0xFFEAD9C8), green = Color(0xFF42633B), red = Color(0xFFA8443A),
                isDark = false, onPrimary = Color.White, backgroundEnd = Color(0xFFF8E3CC),
                heroStart = Color(0xFF5A3022), heroEnd = Color(0xFF9C5236), heroMuted = Color(0xFFFFE9DA), heroAccent = Color(0xFFFFC98A)
            )
            MIDNIGHT -> KopilkaPalette(
                background = Color(0xFF0E1020), surface = Color(0xFF1B1F33), text = Color(0xFFF4F1FC),
                secondaryText = Color(0xFFC9BFE0), primary = Color(0xFFC29BFF), softPrimary = Color(0xFF38305A),
                muted = Color(0xFFABA5C2), outline = Color(0xFF383B57), green = Color(0xFF86D6A0), red = Color(0xFFFF93A0),
                isDark = true, onPrimary = Color(0xFF1D0F38), backgroundEnd = Color(0xFF1C1838),
                heroStart = Color(0xFF452C86), heroEnd = Color(0xFF1F4480), heroMuted = Color(0xFFDDD6F7), heroAccent = Color(0xFFFFD479)
            )
            LAVENDER -> KopilkaPalette(
                background = Color(0xFFF6EFFD), surface = Color(0xFFFFFBFF), text = Color(0xFF35284A),
                secondaryText = Color(0xFF5C4B78), primary = Color(0xFF7748B8), softPrimary = Color(0xFFE6D8F8),
                muted = Color(0xFF615473), outline = Color(0xFFE0D2EE), green = Color(0xFF316548), red = Color(0xFFAE3F58),
                isDark = false, onPrimary = Color.White, backgroundEnd = Color(0xFFECDFFA),
                heroStart = Color(0xFF4F3189), heroEnd = Color(0xFF7E50BD), heroMuted = Color(0xFFF1E6FF), heroAccent = Color(0xFFFFC6E5)
            )
        }
}

private fun KopilkaPalette.toColorScheme(): ColorScheme =
    (if (isDark) darkColorScheme() else lightColorScheme()).copy(
        primary = primary, onPrimary = onPrimary, primaryContainer = softPrimary, onPrimaryContainer = text,
        secondary = secondaryText, onSecondary = if (isDark) background else Color.White,
        secondaryContainer = softPrimary, onSecondaryContainer = text,
        tertiary = green, onTertiary = if (isDark) background else Color.White,
        background = background, onBackground = text,
        surface = surface, onSurface = text, surfaceVariant = softPrimary, onSurfaceVariant = muted,
        surfaceTint = primary, surfaceContainerLowest = surface, surfaceContainerLow = surface,
        surfaceContainer = surface, surfaceContainerHigh = surface, surfaceContainerHighest = softPrimary,
        outline = muted, outlineVariant = outline,
        error = red, onError = if (isDark) background else Color.White
    )

private val LocalKopilkaPalette = staticCompositionLocalOf { KopilkaTheme.CARAMEL.palette }
private val Cream: Color
    @Composable @ReadOnlyComposable get() = LocalKopilkaPalette.current.background
private val Paper: Color
    @Composable @ReadOnlyComposable get() = LocalKopilkaPalette.current.surface
private val Chocolate: Color
    @Composable @ReadOnlyComposable get() = LocalKopilkaPalette.current.text
private val Brown: Color
    @Composable @ReadOnlyComposable get() = LocalKopilkaPalette.current.secondaryText
private val Terracotta: Color
    @Composable @ReadOnlyComposable get() = LocalKopilkaPalette.current.primary
private val PaleTerracotta: Color
    @Composable @ReadOnlyComposable get() = LocalKopilkaPalette.current.softPrimary
private val Muted: Color
    @Composable @ReadOnlyComposable get() = LocalKopilkaPalette.current.muted
private val Line: Color
    @Composable @ReadOnlyComposable get() = LocalKopilkaPalette.current.outline
private val Green: Color
    @Composable @ReadOnlyComposable get() = LocalKopilkaPalette.current.green
private val Red: Color
    @Composable @ReadOnlyComposable get() = LocalKopilkaPalette.current.red
private enum class OpType(val title: String) { INCOME("Доход"), EXPENSE("Расход"), DEPOSIT("Пополнение"), WITHDRAWAL("Снятие") }
private data class Operation(
    val id: Long, val type: OpType, val amount: Int, val category: String,
    val comment: String, val date: Long, val goalId: Long = 1L
)
/** На сколько запись меняет баланс цели. Доходы и расходы на него не влияют. */
private fun Operation.balanceChange(): Long = when (type) {
    OpType.DEPOSIT -> amount.toLong()
    OpType.WITHDRAWAL -> -amount.toLong()
    else -> 0L
}
private const val DEFAULT_GOAL_NAME = "Новая цель"
private data class Goal(val name: String = DEFAULT_GOAL_NAME, val price: Int = 15000, val saved: Int = 0, val id: Long = 1L)

/** Задание с наградой. Опыт за каждое начисляется один раз; id хранится на устройстве, не меняй его. */
private enum class Quest(val id: String, val title: String, val description: String, val doneText: String, val xp: Int) {
    FIRST_STEP("first_step", "Первый шаг", "Добавь первую финансовую операцию", "Первая операция записана", 20),
    OWN_GOAL("own_goal", "Своя мечта", "Дай цели своё название", "У тебя есть своя цель", 20),
    FIRST_DEPOSIT("first_deposit", "Первое пополнение", "Положи деньги в копилку", "Копилка пополнена первый раз", 20),
    DIARY("diary_10", "Финансовый дневник", "Запиши 10 операций", "В дневнике уже 10 операций", 50),
    FIRST_INCOME("first_income", "Первый доход", "Запиши первый полученный доход", "Первый доход записан", 20),
    HALF_WAY("half_way", "Половина пути", "Накопи 50% цели", "Накоплена половина цели", 70),
    GOAL_REACHED("goal_reached", "Цель достигнута", "Накопи нужную сумму", "Вся сумма на цель собрана", 140);

    fun isDone(goals: List<Goal>, operations: List<Operation>): Boolean = when (this) {
        FIRST_STEP -> operations.isNotEmpty()
        OWN_GOAL -> goals.any { it.name != DEFAULT_GOAL_NAME }
        FIRST_DEPOSIT -> operations.any { it.type == OpType.DEPOSIT }
        DIARY -> operations.size >= 10
        FIRST_INCOME -> operations.any { it.type == OpType.INCOME }
        HALF_WAY -> goals.any { it.price > 0 && it.saved * 2L >= it.price }
        GOAL_REACHED -> goals.any { it.price > 0 && it.saved >= it.price }
    }
}
/** Задания на день. Они не требуют тратить или придумывать записи: день без трат тоже считается. */
private enum class DailyQuest(val id: String, val title: String, val description: String, val doneText: String, val xp: Int) {
    MARK_DAY("daily_mark", "Отметь день", "Запиши операцию или отметь день без трат", "Сегодняшний день отмечен", 10),
    CHECK_PLAN("daily_plan", "Загляни в план", "Открой вкладку «План»", "План на сегодня просмотрен", 5),
    CHECK_STATS("daily_stats", "Проверь расходы", "Открой вкладку «Статы»", "Расходы на сегодня проверены", 5)
}

/** Номер дня по местному времени: меняется в полночь. */
private fun currentDay(): Long {
    val now = System.currentTimeMillis()
    return Math.floorDiv(now + TimeZone.getDefault().getOffset(now), 86_400_000L)
}
private fun isToday(time: Long, today: Long): Boolean =
    Math.floorDiv(time + TimeZone.getDefault().getOffset(time), 86_400_000L) == today

/**
 * [day] — самый поздний день, за который давали опыт. Если часы перевели назад, новых наград нет,
 * пока эта дата не наступит снова. [xp] — весь опыт за ежедневные задания.
 */
private data class DailyState(
    val day: Long = 0L, val done: Set<String> = emptySet(),
    val streak: Int = 0, val lastMarkedDay: Long = 0L, val xp: Int = 0
) {
    fun clockMovedBack(today: Long): Boolean = today < day
    fun isDone(quest: DailyQuest, today: Long): Boolean = today <= day && quest.id in done
    /** Серия не сгорает, пока сегодняшний день ещё можно отметить. */
    fun currentStreak(today: Long): Int = if (lastMarkedDay >= today - 1) streak else 0
    /** Состояние после выполнения или null, если награды сейчас не положено. */
    fun complete(quest: DailyQuest, today: Long): DailyState? {
        if (clockMovedBack(today) || isDone(quest, today)) return null
        val doneToday = if (today == day) done else emptySet()
        val next = copy(day = today, done = doneToday + quest.id, xp = xp + quest.xp)
        return if (quest == DailyQuest.MARK_DAY) next.copy(streak = currentStreak(today) + 1, lastMarkedDay = today) else next
    }
}
private fun daysText(count: Int): String = "$count " + when {
    count % 100 in 11..14 -> "дней"
    count % 10 == 1 -> "день"
    count % 10 in 2..4 -> "дня"
    else -> "дней"
}

private const val XP_PER_LEVEL = 100
private fun totalXp(completed: Set<String>): Int = Quest.values().filter { it.id in completed }.sumOf { it.xp }
private fun levelOf(xp: Int): Int = xp / XP_PER_LEVEL + 1

private class KopilkaStore(context: Context) {
    private val prefs = context.getSharedPreferences("kopilka", Context.MODE_PRIVATE)
    fun loadTheme(): KopilkaTheme = prefs.getString("theme", KopilkaTheme.CARAMEL.name)
        ?.let { name -> KopilkaTheme.values().firstOrNull { it.name == name } }
        ?: KopilkaTheme.CARAMEL
    fun saveTheme(theme: KopilkaTheme) { prefs.edit().putString("theme", theme.name).apply() }

    fun loadCompletedQuests(): Set<String> = prefs.getStringSet("completed_quests", emptySet())?.toSet() ?: emptySet()
    fun saveCompletedQuests(ids: Set<String>) { prefs.edit().putStringSet("completed_quests", ids.toSet()).apply() }

    fun loadDaily(): DailyState = try {
        val item = JSONObject(prefs.getString("daily", "{}") ?: "{}")
        val done = item.optJSONArray("done") ?: JSONArray()
        DailyState(
            day = item.optLong("day"), done = (0 until done.length()).map { done.getString(it) }.toSet(),
            streak = item.optInt("streak"), lastMarkedDay = item.optLong("lastMarkedDay"), xp = item.optInt("xp")
        )
    } catch (_: Exception) { DailyState() }
    fun saveDaily(state: DailyState) {
        val item = JSONObject().put("day", state.day).put("done", JSONArray(state.done.toList()))
            .put("streak", state.streak).put("lastMarkedDay", state.lastMarkedDay).put("xp", state.xp)
        prefs.edit().putString("daily", item.toString()).apply()
    }

    // Раньше новая копилка начиналась с 2500 ₽, которых никто не вносил. Теперь с нуля.
    // У тех, кто уже пользовался старой версией без ключа "goals", показанный баланс не меняем.
    private fun defaultSaved(): Int = if (prefs.all.isEmpty() || prefs.contains("goals")) 0 else 2500

    fun loadGoal(): Goal = Goal(
        prefs.getString("goal_name", DEFAULT_GOAL_NAME) ?: DEFAULT_GOAL_NAME,
        prefs.getInt("goal_price", 15000), prefs.getInt("goal_saved", defaultSaved())
    )
    fun saveGoal(goal: Goal) { prefs.edit().putString("goal_name", goal.name).putInt("goal_price", goal.price).putInt("goal_saved", goal.saved).apply() }

    // Income and expenses are journal entries. Only explicit deposits/withdrawals
    // change the goal balance, so old journal entries must not be replayed into it.
    fun loadGoalWithMigration(): Goal {
        var goal = loadGoal()
        // Previous 1.2.0 builds could add the journal net to the savings balance.
        // Undo that one-time adjustment only when the old migration actually ran.
        if (prefs.getBoolean("income_expense_balance_migrated", false) &&
            !prefs.getBoolean("journal_balance_migration_reverted", false)) {
            val raw = prefs.getString("operations", "[]") ?: "[]"
            val journalNet = try {
                val arr = JSONArray(raw)
                (0 until arr.length()).sumOf { i ->
                    val item = arr.getJSONObject(i)
                    when (item.optString("type")) {
                        "INCOME" -> item.optInt("amount").toLong()
                        "EXPENSE" -> -item.optInt("amount").toLong()
                        else -> 0L
                    }
                }
            } catch (_: Exception) { 0L }
            goal = goal.copy(saved = (goal.saved.toLong() - journalNet)
                .coerceIn(0L, Int.MAX_VALUE.toLong()).toInt())
            saveGoal(goal)
            prefs.edit().putBoolean("journal_balance_migration_reverted", true).apply()
        }
        return goal
    }

    fun loadGoals(): List<Goal> {
        val raw = prefs.getString("goals", null)
        if (raw.isNullOrBlank()) {
            val migrated = loadGoalWithMigration().copy(id = 1L)
            saveGoals(listOf(migrated))
            return listOf(migrated)
        }
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                Goal(
                    name = item.optString("name", DEFAULT_GOAL_NAME),
                    price = item.optInt("price", 15000).coerceAtLeast(1),
                    saved = item.optInt("saved", 0).coerceAtLeast(0),
                    id = item.optLong("id", index.toLong() + 1L)
                )
            }.ifEmpty { listOf(loadGoalWithMigration().copy(id = 1L)) }
        } catch (_: Exception) {
            listOf(loadGoalWithMigration().copy(id = 1L))
        }
    }

    fun saveGoals(goals: List<Goal>) {
        val array = JSONArray()
        goals.forEach { goal ->
            array.put(JSONObject().put("id", goal.id).put("name", goal.name)
                .put("price", goal.price).put("saved", goal.saved))
        }
        prefs.edit().putString("goals", array.toString()).apply()
    }

    fun loadSelectedGoalId(fallback: Long): Long =
        prefs.getLong("selected_goal_id", fallback).takeIf { id -> id > 0L } ?: fallback
    fun saveSelectedGoalId(id: Long) { prefs.edit().putLong("selected_goal_id", id).apply() }
    fun loadLimit(): Int = prefs.getInt("monthly_limit", 5000)
    fun saveLimit(value: Int) { prefs.edit().putInt("monthly_limit", value).apply() }
    fun loadPlannedIncome(): Int = prefs.getInt("planned_income", 0)
    fun savePlannedIncome(value: Int) { prefs.edit().putInt("planned_income", value).apply() }
    fun loadPlannedExpenses(): Int = prefs.getInt("planned_expenses", 0)
    fun savePlannedExpenses(value: Int) { prefs.edit().putInt("planned_expenses", value).apply() }
    fun loadOperations(defaultGoalId: Long): List<Operation> {
        val raw = prefs.getString("operations", "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Operation(
                    o.getLong("id"),
                    when (o.getString("type")) {
                        "INCOME" -> OpType.INCOME
                        "EXPENSE" -> OpType.EXPENSE
                        "DEPOSIT" -> OpType.DEPOSIT
                        "WITHDRAWAL" -> OpType.WITHDRAWAL
                        else -> OpType.EXPENSE
                    },
                    o.getInt("amount"), o.optString("category"), o.optString("comment"), o.getLong("date"),
                    o.optLong("goalId", defaultGoalId)
                )
            }.sortedByDescending { it.date }
        } catch (_: Exception) { emptyList() }
    }
    fun saveOperations(ops: List<Operation>) {
        val arr = JSONArray()
        ops.forEach { op -> arr.put(JSONObject().put("id", op.id).put("type", op.type.name).put("amount", op.amount).put("category", op.category).put("comment", op.comment).put("date", op.date).put("goalId", op.goalId)) }
        prefs.edit().putString("operations", arr.toString()).apply()
    }

}

class MainActivity : ComponentActivity() {
    private val today = mutableLongStateOf(currentDay())
    private val clockReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) { today.longValue = currentDay() }
    }

    override fun onStart() {
        super.onStart()
        today.longValue = currentDay()
        val filter = IntentFilter(Intent.ACTION_TIME_TICK).apply {
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(this, clockReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    override fun onStop() {
        unregisterReceiver(clockReceiver)
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = KopilkaStore(this)
        applySystemBars(store.loadTheme().palette)
        setContent { KopilkaApp(store, today.longValue, onThemeChange = { applySystemBars(it.palette) }) }
    }

    /** Значки времени и батареи должны быть видны и на светлой, и на тёмной теме. */
    private fun applySystemBars(palette: KopilkaPalette) {
        val transparent = android.graphics.Color.TRANSPARENT
        val style = if (palette.isDark) SystemBarStyle.dark(transparent)
        else SystemBarStyle.light(transparent, 0x66000000)
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        window.setBackgroundDrawable(ColorDrawable(palette.background.toArgb()))
    }
}

@Composable
private fun KopilkaApp(store: KopilkaStore, today: Long, onThemeChange: (KopilkaTheme) -> Unit) {
    var goals by remember { mutableStateOf(store.loadGoals()) }
    var selectedGoalId by remember { mutableLongStateOf(store.loadSelectedGoalId(goals.first().id).takeIf { id -> goals.any { it.id == id } } ?: goals.first().id) }
    val goal = goals.firstOrNull { it.id == selectedGoalId } ?: goals.first()
    var operations by remember { mutableStateOf(store.loadOperations(goals.first().id)) }
    var monthlyLimit by remember { mutableIntStateOf(store.loadLimit()) }
    var plannedIncome by remember { mutableIntStateOf(store.loadPlannedIncome()) }
    var plannedExpenses by remember { mutableIntStateOf(store.loadPlannedExpenses()) }
    var tab by remember { mutableIntStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    var operationError by remember { mutableStateOf<String?>(null) }
    var editGoal by remember { mutableStateOf(false) }
    var newGoalDraft by remember { mutableStateOf<Goal?>(null) }
    var editingOperation by remember { mutableStateOf<Operation?>(null) }
    var deletingOperation by remember { mutableStateOf<Operation?>(null) }
    var selectedTheme by remember { mutableStateOf(store.loadTheme()) }
    var completedQuests by remember { mutableStateOf(store.loadCompletedQuests()) }
    // Задания, о которых ещё не показали сообщение. Переживают поворот экрана.
    var questsToShow by rememberSaveable { mutableStateOf(emptyList<String>()) }
    LaunchedEffect(goals, operations) {
        val fresh = Quest.values().filter { it.id !in completedQuests && it.isDone(goals, operations) }.map { it.id }
        if (fresh.isNotEmpty()) {
            completedQuests = completedQuests + fresh
            store.saveCompletedQuests(completedQuests)
            questsToShow = questsToShow + fresh
        }
    }
    var daily by remember { mutableStateOf(store.loadDaily()) }
    fun completeDaily(quest: DailyQuest) {
        val updated = daily.complete(quest, currentDay()) ?: return
        daily = updated
        store.saveDaily(updated)
        questsToShow = questsToShow + quest.id
    }
    LaunchedEffect(operations, today) {
        if (operations.any { isToday(it.date, today) }) completeDaily(DailyQuest.MARK_DAY)
    }
    val xp = totalXp(completedQuests) + daily.xp

    val monthOps = operations.filter { sameMonth(it.date, System.currentTimeMillis()) }
    val monthSpent = monthOps.filter { it.type == OpType.EXPENSE }.sumOf { it.amount }
    val actualSavings = goal.saved
    val remaining = (goal.price - actualSavings).coerceAtLeast(0)

    CompositionLocalProvider(LocalKopilkaPalette provides selectedTheme.palette) {
        val palette = selectedTheme.palette
        MaterialTheme(colorScheme = palette.toColorScheme()) {
        Scaffold(
            containerColor = Cream,
            contentColor = Chocolate,
            floatingActionButton = { if (tab == 1) FloatingActionButton(onClick = { showAdd = true }, containerColor = Terracotta, contentColor = LocalKopilkaPalette.current.onPrimary) { Icon(Icons.Default.Add, "Добавить операцию") } },
            bottomBar = {
                NavigationBar(containerColor = Paper, contentColor = Chocolate, tonalElevation = 0.dp) {
                    val items = listOf("Домой", "Операции", "План", "Статы", "Награды", "Темы")
                    val icons = listOf(Icons.Default.Home, Icons.Default.SwapHoriz, Icons.Default.Savings, Icons.Default.Analytics, Icons.Default.EmojiEvents, Icons.Default.Palette)
                    items.forEachIndexed { index, label -> NavigationBarItem(selected = tab == index, onClick = {
                        tab = index
                        if (index == 2) completeDaily(DailyQuest.CHECK_PLAN)
                        if (index == 3) completeDaily(DailyQuest.CHECK_STATS)
                    }, icon = { Icon(icons[index], label) }, label = { Text(label, fontSize = 9.sp, maxLines = 1, softWrap = false) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Terracotta, selectedTextColor = Terracotta, indicatorColor = PaleTerracotta, unselectedIconColor = Muted, unselectedTextColor = Muted)) }
                }
            }
        ) { padding ->
            ThemeBackground(selectedTheme, Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding()), topInset = padding.calculateTopPadding())
            when (tab) {
                0 -> HomeScreen(goal, remaining, operations, monthSpent, monthlyLimit, xp, daily, today, padding, onAdd = { showAdd = true }, onGoal = { editGoal = true }, onNoSpend = { completeDaily(DailyQuest.MARK_DAY) })
                1 -> OperationsScreen(operations, padding, onEdit = { editingOperation = it }, onDelete = { deletingOperation = it }, onAdd = { showAdd = true })
                2 -> PlanScreen(
                    goal, goals, selectedGoalId, remaining, operations, plannedIncome, plannedExpenses, padding,
                    onSelectGoal = { id -> selectedGoalId = id; store.saveSelectedGoalId(id) },
                    onAddGoal = { newGoalDraft = Goal(name = "", price = 15000, saved = 0, id = (goals.maxOfOrNull { it.id } ?: 0L) + 1L) },
                    onEdit = { editGoal = true },
                    onPlanChange = { income, expenses -> plannedIncome = income; plannedExpenses = expenses; store.savePlannedIncome(income); store.savePlannedExpenses(expenses) }
                )
                3 -> StatsScreen(operations, monthSpent, monthlyLimit, padding, onLimit = { monthlyLimit = it; store.saveLimit(it) })
                4 -> AchievementsScreen(completedQuests, xp, daily, today, padding, onNoSpend = { completeDaily(DailyQuest.MARK_DAY) })
                5 -> ThemeScreen(selectedTheme, padding) { theme ->
                    selectedTheme = theme
                    store.saveTheme(theme)
                    onThemeChange(theme)
                }
                else -> HomeScreen(goal, remaining, operations, monthSpent, monthlyLimit, xp, daily, today, padding, onAdd = { showAdd = true }, onGoal = { editGoal = true }, onNoSpend = { completeDaily(DailyQuest.MARK_DAY) })
            }
        }

    if (showAdd || editingOperation != null) {
        val originalOperation = editingOperation
        val operationGoalId = originalOperation?.goalId ?: selectedGoalId
        // Цель старой записи могла не сохраниться: тогда чужой баланс не трогаем.
        val operationGoal = goals.firstOrNull { it.id == operationGoalId }
        AddOperationDialog(
            initialOperation = originalOperation,
            goalId = operationGoalId,
            errorMessage = operationError,
            onDismiss = {
                showAdd = false
                editingOperation = null
                operationError = null
            },
            onSave = { op ->
                // Считаем без промежуточной обрезки до нуля, иначе в балансе появляются лишние деньги.
                val newBalance = (operationGoal?.saved ?: 0).toLong() -
                    (originalOperation?.balanceChange() ?: 0L) + op.balanceChange()
                if (operationGoal != null && (newBalance < 0L || newBalance > Int.MAX_VALUE)) {
                    operationError = when {
                        newBalance > Int.MAX_VALUE -> "Сумма превышает допустимый баланс."
                        op.type == OpType.WITHDRAWAL -> "Снятие превышает накопления этой цели."
                        else -> "Часть этих денег уже снята: не хватает ${money((-newBalance).toInt())}. Сначала измени или удали снятие."
                    }
                } else {
                    operationError = null
                    goals = goals.map { if (it.id == operationGoalId) it.copy(saved = newBalance.toInt()) else it }
                    store.saveGoals(goals)
                    operations = if (originalOperation == null) {
                        (operations + op).sortedByDescending { it.date }
                    } else {
                        operations.map { if (it.id == originalOperation.id) op else it }
                            .sortedByDescending { it.date }
                    }
                    store.saveOperations(operations)
                    showAdd = false
                    editingOperation = null
                }
            }
        )
    }
    if (editGoal) {
        GoalDialog(goal, onDismiss = { editGoal = false }, onSave = { updated ->
            goals = goals.map { if (it.id == goal.id) updated else it }
            store.saveGoals(goals)
            editGoal = false
        })
    }
    newGoalDraft?.let { draft ->
        GoalDialog(draft, isNew = true, onDismiss = { newGoalDraft = null }, onSave = { added ->
            goals = goals + added
            selectedGoalId = added.id
            store.saveGoals(goals)
            store.saveSelectedGoalId(added.id)
            newGoalDraft = null
        })
    }
    deletingOperation?.let { old ->
        val affectedGoal = goals.firstOrNull { it.id == old.goalId }
        val newBalance = (affectedGoal?.saved ?: 0).toLong() - old.balanceChange()
        // Если деньги уже сняты, сначала нужно удалить снятие. Когда снятий нет, это расхождение
        // из старых версий: удалить можно, но баланс не опустится ниже нуля.
        val blocked = affectedGoal != null && newBalance < 0L &&
            operations.any { it.type == OpType.WITHDRAWAL && it.goalId == old.goalId }
        val balanceAfter = newBalance.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
        AlertDialog(
            onDismissRequest = { deletingOperation = null },
            containerColor = Paper,
            title = { Text(if (blocked) "Пока нельзя удалить" else "Удалить запись?", color = Chocolate, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (blocked) "Часть этих денег уже снята из цели «${affectedGoal?.name}»: не хватает ${money((-newBalance).toInt())}. Сначала удали снятие, потом это пополнение."
                    else buildString {
                        append("${old.category.ifBlank { old.type.title }} · ${money(old.amount)}. Вернуть её будет нельзя.")
                        if (old.balanceChange() != 0L) {
                            if (affectedGoal != null) append("\n\nБаланс цели «${affectedGoal.name}»: ${money(affectedGoal.saved)} → ${money(balanceAfter)}.")
                            else append("\n\nЦели этой записи уже нет, поэтому балансы не изменятся.")
                        }
                    },
                    color = Muted
                )
            },
            confirmButton = {
                if (blocked) TextButton(onClick = { deletingOperation = null }) { Text("Понятно", color = Terracotta) }
                else TextButton(onClick = {
                    if (affectedGoal != null) {
                        goals = goals.map { if (it.id == affectedGoal.id) it.copy(saved = balanceAfter) else it }
                        store.saveGoals(goals)
                    }
                    operations = operations.filterNot { it.id == old.id }
                    store.saveOperations(operations)
                    deletingOperation = null
                }) { Text("Удалить", color = Red) }
            },
            dismissButton = if (blocked) null else ({ TextButton(onClick = { deletingOperation = null }) { Text("Отмена", color = Muted) } })
        )
    }
    val finishedQuests = DailyQuest.values().filter { it.id in questsToShow }.map { Reward(it.title, it.doneText, it.xp) } +
        Quest.values().filter { it.id in questsToShow }.map { Reward(it.title, it.doneText, it.xp) }
    if (finishedQuests.isNotEmpty() && !showAdd && editingOperation == null) {
        QuestDoneDialog(finishedQuests, xp, streak = if (DailyQuest.MARK_DAY.id in questsToShow) daily.currentStreak(today) else 0, onDismiss = { questsToShow = emptyList() })
    }
        }
    }
}

/** Свой рисунок для каждой темы. Он приглушённый, чтобы текст поверх него оставался читаемым. */
@Composable private fun ThemeBackground(theme: KopilkaTheme, modifier: Modifier, topInset: Dp = 0.dp, preview: Boolean = false) {
    val palette = theme.palette
    Canvas(modifier.clipToBounds()) {
        drawRect(Brush.verticalGradient(listOf(palette.background, palette.backgroundEnd)))
        when (theme) {
            KopilkaTheme.CARAMEL -> drawCaramel(preview)
            KopilkaTheme.MIDNIGHT -> drawNightCity(topInset.toPx(), preview)
            KopilkaTheme.LAVENDER -> drawLavender(preview)
        }
    }
}

/** Карамель стекает сверху, внизу лежат монетки. */
private fun DrawScope.drawCaramel(preview: Boolean) {
    val drips = listOf(0.45f, 0.8f, 0.35f, 1f, 0.55f, 0.3f, 0.7f)
    val depth = if (preview) size.height * 0.55f else 120.dp.toPx()
    val step = size.width / drips.size
    val path = Path().apply {
        moveTo(0f, 0f)
        lineTo(0f, depth * 0.25f)
        drips.forEachIndexed { i, length ->
            val x = i * step
            val top = depth * 0.25f
            val bottom = depth * length
            cubicTo(x + step * 0.25f, top, x + step * 0.12f, bottom, x + step * 0.5f, bottom)
            cubicTo(x + step * 0.88f, bottom, x + step * 0.75f, top, x + step, top)
        }
        lineTo(size.width, 0f)
        close()
    }
    drawPath(path, Color(0xFFF5D6B3))
    val unit = if (preview) size.height * 0.16f else 26.dp.toPx()
    listOf(
        Triple(0.08f, 1.2f, 1.2f), Triple(0.24f, 0.7f, 0.8f), Triple(0.90f, 1.3f, 1.4f),
        Triple(0.74f, 0.7f, 0.8f), Triple(0.94f, 4.4f, 0.7f), Triple(0.04f, 4.0f, 0.6f)
    ).forEach { (x, fromBottom, scale) ->
        val center = Offset(size.width * x, size.height - unit * fromBottom)
        drawCircle(Color(0xFFF3CFA2), unit * scale, center)
        drawCircle(Color(0xFFE9BC85), unit * scale * 0.74f, center, style = Stroke(unit * 0.09f))
    }
}

/** Луна, звёзды и дома со светящимися окнами. */
private fun DrawScope.drawNightCity(topInset: Float, preview: Boolean) {
    val random = Random(11)
    repeat(if (preview) 26 else 70) {
        drawCircle(
            Color.White.copy(alpha = 0.15f + random.nextFloat() * 0.4f),
            (0.5f + random.nextFloat()).dp.toPx(),
            Offset(random.nextFloat() * size.width, random.nextFloat() * size.height * 0.75f)
        )
    }
    val moon = if (preview) size.height * 0.2f else 21.dp.toPx()
    val moonCenter = Offset(size.width * 0.86f, if (preview) size.height * 0.32f else topInset + 34.dp.toPx())
    drawCircle(
        Brush.radialGradient(listOf(Color(0x40C9B6FF), Color.Transparent), moonCenter, moon * 3f),
        moon * 3f, moonCenter
    )
    val crescent = Path().apply {
        op(
            Path().apply { addOval(Rect(moonCenter, moon)) },
            Path().apply { addOval(Rect(moonCenter + Offset(-moon * 0.5f, -moon * 0.25f), moon * 0.9f)) },
            PathOperation.Difference
        )
    }
    drawPath(crescent, Color(0xFFF3E3B0))
    val cityHeight = if (preview) size.height * 0.62f else 170.dp.toPx()
    listOf(Color(0xFF1E2140) to 0.7f, Color(0xFF262A4E) to 0.45f).forEachIndexed { layer, (color, base) ->
        val count = 8 + layer * 2
        val width = size.width / count
        repeat(count) { i ->
            val height = cityHeight * (base + random.nextFloat() * 0.3f)
            val left = i * width
            val top = size.height - height
            drawRect(color, Offset(left, top), Size(width * 0.92f, height))
            if (layer == 1) {
                val cell = width * 0.92f / 4f
                var y = top + cell
                while (y < size.height - cell) {
                    repeat(2) { column ->
                        if (random.nextFloat() < 0.4f) drawRect(
                            Color(0x33FFD479), Offset(left + cell * (0.75f + column * 1.5f), y), Size(cell, cell * 0.9f)
                        )
                    }
                    y += cell * 1.9f
                }
            }
        }
    }
}

/** Холмы и веточки лаванды. */
private fun DrawScope.drawLavender(preview: Boolean) {
    val unit = if (preview) size.height / 130f else 1.dp.toPx()
    drawCircle(Color(0x80FFFFFF), 90f * unit, Offset(size.width * 0.9f, 60f * unit))
    drawCircle(Color(0x66FFE3F3), 60f * unit, Offset(size.width * 0.72f, 20f * unit))
    fun hill(height: Float, bend: Float, color: Color) {
        val top = size.height - height * unit
        drawPath(Path().apply {
            moveTo(0f, top)
            cubicTo(size.width * 0.3f, top - bend * unit, size.width * 0.65f, top + bend * unit, size.width, top - bend * unit * 0.4f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }, color)
    }
    hill(85f, 45f, Color(0xFFE6D6F8))
    hill(45f, -30f, Color(0xFFDDCAF3))
    listOf(0.04f to 105f, 0.11f to 80f, 0.19f to 60f, 0.82f to 70f, 0.90f to 110f, 0.97f to 85f).forEach { (x, height) ->
        val baseX = size.width * x
        val top = size.height - height * unit
        drawLine(Color(0xFFABC4AC), Offset(baseX, size.height), Offset(baseX, top), 2f * unit)
        repeat(6) { i ->
            val y = top + i * 7f * unit
            listOf(-1f, 1f).forEach { side ->
                val center = Offset(baseX + side * 3.5f * unit, y)
                rotate(side * 35f, center) {
                    drawOval(Color(0xFFBFA0E2), center - Offset(2.8f * unit, 5f * unit), Size(5.6f * unit, 10f * unit))
                }
            }
        }
    }
}

@Composable private fun ProgressLine(progress: Float, modifier: Modifier = Modifier, color: Color = Terracotta, trackColor: Color = PaleTerracotta) {
    val value = progress.coerceIn(0f, 1f)
    Box(
        modifier.fillMaxWidth().height(9.dp).clip(CircleShape).background(trackColor)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..1f) }
    ) {
        if (value > 0f) Box(Modifier.fillMaxHeight().fillMaxWidth(value).background(color, CircleShape))
    }
}

@Composable private fun SectionTitle(text: String) {
    Text(text, color = Chocolate, fontWeight = FontWeight.Bold, fontSize = 19.sp, modifier = Modifier.padding(top = 20.dp, bottom = 10.dp))
}

@Composable private fun SoftCard(modifier: Modifier = Modifier, color: Color = Paper, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color, contentColor = Chocolate),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Line),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) { Column(Modifier.padding(16.dp), content = content) }
}

@Composable private fun LevelCard(xp: Int, modifier: Modifier = Modifier) {
    val inLevel = xp % XP_PER_LEVEL
    SoftCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(Terracotta, CircleShape), contentAlignment = Alignment.Center) {
                Text("${levelOf(xp)}", color = LocalKopilkaPalette.current.onPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Уровень ${levelOf(xp)}", fontWeight = FontWeight.Bold)
                    Text("$inLevel / $XP_PER_LEVEL опыта", color = Muted, fontSize = 13.sp)
                }
                Spacer(Modifier.height(8.dp))
                ProgressLine(inLevel / XP_PER_LEVEL.toFloat())
            }
        }
    }
}

private data class Reward(val title: String, val doneText: String, val xp: Int)

@Composable private fun QuestDoneDialog(quests: List<Reward>, xp: Int, streak: Int, onDismiss: () -> Unit) {
    val gained = quests.sumOf { it.xp }
    val levelUp = levelOf(xp) > levelOf(xp - gained)
    val scale = remember { Animatable(0.4f) }
    val burst = remember { Animatable(0f) }
    LaunchedEffect(Unit) { scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy)) }
    LaunchedEffect(Unit) { burst.animateTo(1f, tween(900)) }
    val confetti = listOf(Terracotta, Green, Red, LocalKopilkaPalette.current.heroAccent)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        icon = {
            Box(Modifier.fillMaxWidth().height(104.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    repeat(18) { i ->
                        rotate(i * 20f) {
                            val distance = (30f + (i % 3) * 12f + 14f * burst.value).dp.toPx() * burst.value
                            drawRoundRect(
                                confetti[i % confetti.size], Offset(center.x + distance, center.y - 2.dp.toPx()),
                                Size(8.dp.toPx(), 4.dp.toPx()), CornerRadius(2.dp.toPx())
                            )
                        }
                    }
                }
                Box(
                    Modifier.size(64.dp).graphicsLayer { scaleX = scale.value; scaleY = scale.value }.background(Terracotta, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.EmojiEvents, null, tint = LocalKopilkaPalette.current.onPrimary, modifier = Modifier.size(36.dp)) }
            }
        },
        title = {
            Text(if (quests.size == 1) "Задание выполнено!" else "Выполнено заданий: ${quests.size}", color = Chocolate, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                quests.forEach { quest ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(quest.title, color = Chocolate, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(quest.doneText, color = Muted, fontSize = 13.sp)
                        }
                        XpBadge(quest.xp)
                    }
                }
                if (streak > 0) Text("Серия: ${daysText(streak)} подряд", color = Terracotta, fontWeight = FontWeight.Bold)
                if (levelUp) Text("Новый уровень: ${levelOf(xp)}!", color = Green, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                LevelCard(xp)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Отлично!") }
        }
    )
}

@Composable private fun DailyCard(daily: DailyState, today: Long, onNoSpend: () -> Unit) {
    val streak = daily.currentStreak(today)
    SoftCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Задания на сегодня", fontWeight = FontWeight.Bold)
                Text("Выполнено ${DailyQuest.values().count { daily.isDone(it, today) }} из ${DailyQuest.values().size}", color = Muted, fontSize = 13.sp)
            }
            Icon(Icons.Default.LocalFireDepartment, null, tint = if (streak > 0) Terracotta else Muted, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(4.dp))
            Text(if (streak > 0) "${daysText(streak)} подряд" else "Начни серию", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        if (daily.clockMovedBack(today)) {
            Spacer(Modifier.height(8.dp))
            Text("Дата на телефоне раньше последнего засчитанного дня. Проверь дату: новые задания появятся после него.", color = Red, fontSize = 13.sp)
        } else if (!daily.isDone(DailyQuest.MARK_DAY, today)) {
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = onNoSpend, modifier = Modifier.fillMaxWidth()) { Text("Сегодня без трат") }
        }
    }
}

@Composable private fun XpBadge(xp: Int) {
    Text(
        "+$xp опыта", color = Chocolate, fontSize = 12.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.background(PaleTerracotta, CircleShape).padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable private fun ScreenColumn(title: String, padding: PaddingValues, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp), content = {
        Text(title, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Chocolate)
        Spacer(Modifier.height(16.dp))
        content()
    })
}

@Composable private fun HomeScreen(goal: Goal, remaining: Int, operations: List<Operation>, spent: Int, limit: Int, xp: Int, daily: DailyState, today: Long, padding: PaddingValues, onAdd: () -> Unit, onGoal: () -> Unit, onNoSpend: () -> Unit) {
    val palette = LocalKopilkaPalette.current
    ScreenColumn("Копилка", padding) {
        Text("Твоя цель становится ближе", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(14.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.fillMaxWidth()
                    .background(Brush.linearGradient(listOf(palette.heroStart, palette.heroEnd)), RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("ТВОЯ ЦЕЛЬ", color = palette.heroMuted, fontSize = 11.sp, letterSpacing = 1.4.sp)
                        Spacer(Modifier.height(5.dp))
                        Text(goal.name, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        Modifier.size(44.dp).background(Color(0x33FFFFFF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Savings, null, tint = palette.heroAccent, modifier = Modifier.size(26.dp))
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(money(goal.saved), color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Text("из " + money(goal.price), color = palette.heroMuted, fontSize = 14.sp)
                Spacer(Modifier.height(18.dp))
                val progress = if (goal.price > 0) (goal.saved.toFloat() / goal.price).coerceIn(0f, 1f) else 0f
                ProgressLine(progress, color = palette.heroAccent, trackColor = Color(0x40FFFFFF))
                Spacer(Modifier.height(9.dp))
                Text(
                    "Осталось " + money(remaining) + " · " + (progress * 100).toInt() + "%",
                    color = palette.heroMuted,
                    fontSize = 12.sp
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        LevelCard(xp)
        Spacer(Modifier.height(12.dp))
        DailyCard(daily, today, onNoSpend)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionTile("Добавить запись", "Доход или расход", Icons.Default.Add, Modifier.weight(1f).fillMaxHeight(), onAdd)
            ActionTile("Изменить цель", "Сумма и название", Icons.Default.Flag, Modifier.weight(1f).fillMaxHeight(), onGoal)
        }
        SectionTitle("Этот месяц")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("Потрачено", money(spent), Modifier.weight(1f), Red)
            MetricCard("Лимит", money(limit), Modifier.weight(1f), Green)
        }
        SectionTitle("Последние операции")
        if (operations.isEmpty()) EmptyHint("Пока нет операций. Добавь первую запись.")
        operations.take(3).forEach { OperationRow(it) }
    }
}

@Composable private fun ActionTile(title: String, subtitle: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Paper),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(36.dp).background(PaleTerracotta, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = Terracotta, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, color = Chocolate, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable private fun MetricCard(title: String, value: String, modifier: Modifier, color: Color) {
    Card(
        modifier,
        colors = CardDefaults.cardColors(containerColor = Paper),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(5.dp))
            Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        }
    }
}
@Composable private fun ThemeScreen(selectedTheme: KopilkaTheme, padding: PaddingValues, onSelect: (KopilkaTheme) -> Unit) {
    ScreenColumn("Выбери тему", padding) {
        Text("Настрой настроение своей копилки", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        Text("Выбор сохранится на этом устройстве", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        KopilkaTheme.values().forEach { theme ->
            val colors = theme.palette
            val selected = theme == selectedTheme
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).clickable { onSelect(theme) },
                colors = CardDefaults.cardColors(containerColor = if (selected) colors.softPrimary else colors.surface),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 4.dp else 1.dp)
            ) {
                ThemeBackground(theme, Modifier.fillMaxWidth().height(96.dp), preview = true)
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(theme.title, color = colors.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(theme.description, color = colors.muted, fontSize = 12.sp)
                        }
                        if (selected) {
                            Box(
                                Modifier.background(colors.primary, RoundedCornerShape(50))
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text("Выбрана", color = colors.onPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text("Подсказка: «Ночной город» комфортнее вечером", color = Muted, fontSize = 12.sp)
    }
}
@Composable private fun OperationsScreen(operations: List<Operation>, padding: PaddingValues, onEdit: (Operation) -> Unit, onDelete: (Operation) -> Unit, onAdd: () -> Unit) {
    ScreenColumn("Операции", padding) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) { Text("История доходов и расходов", color = Muted, fontSize = 13.sp); Text("+ Добавить", color = Terracotta, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onAdd)) }
        Spacer(Modifier.height(12.dp))
        if (operations.isEmpty()) EmptyHint("Здесь появятся твои записи")
        operations.forEach { op ->
            OperationRow(op) {
                IconButton(onClick = { onEdit(op) }) { Icon(Icons.Default.Edit, "Изменить запись", tint = Terracotta, modifier = Modifier.size(20.dp)) }
                IconButton(onClick = { onDelete(op) }) { Icon(Icons.Default.Delete, "Удалить запись", tint = Red, modifier = Modifier.size(20.dp)) }
            }
        }
    }
}

private fun operationIcon(op: Operation): ImageVector = when (op.category) {
    "Еда" -> Icons.Default.Restaurant
    "Транспорт" -> Icons.Default.DirectionsBus
    "Развлечения" -> Icons.Default.SportsEsports
    "Учёба" -> Icons.Default.School
    "Покупки", "Покупка цели" -> Icons.Default.ShoppingBag
    "Подработка" -> Icons.Default.Work
    "Подарок" -> Icons.Default.Redeem
    "Карманные деньги" -> Icons.Default.Payments
    "Пополнение" -> Icons.Default.Savings
    "Перевод" -> Icons.Default.SwapHoriz
    else -> Icons.Default.MoreHoriz
}

@Composable private fun OperationRow(op: Operation, actions: (@Composable RowScope.() -> Unit)? = null) {
    val sign = when (op.type) {
        OpType.INCOME, OpType.DEPOSIT -> "+"
        OpType.EXPENSE, OpType.WITHDRAWAL -> "−"
    }
    val color = when (op.type) {
        OpType.INCOME, OpType.DEPOSIT -> Green
        OpType.EXPENSE, OpType.WITHDRAWAL -> Red
    }
    Card(colors = CardDefaults.cardColors(containerColor = Paper), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).background(PaleTerracotta, CircleShape), contentAlignment = Alignment.Center) { Icon(operationIcon(op), null, tint = Terracotta, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) { Text(op.category.ifBlank { op.type.title }, color = Chocolate, fontWeight = FontWeight.SemiBold); Text("${op.type.title} · ${formatDate(op.date)}", color = Muted, fontSize = 11.sp); if (op.comment.isNotBlank()) Text(op.comment, color = Muted, fontSize = 11.sp) }
            Column(horizontalAlignment = Alignment.End) {
                Text("$sign${money(op.amount)}", color = color, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                if (actions != null) Row(content = actions)
            }
        }
    }
}

@Composable private fun PlanScreen(goal: Goal, goals: List<Goal>, selectedGoalId: Long, remaining: Int, operations: List<Operation>, plannedIncome: Int, plannedExpenses: Int, padding: PaddingValues, onSelectGoal: (Long) -> Unit, onAddGoal: () -> Unit, onEdit: () -> Unit, onPlanChange: (Int, Int) -> Unit) {
    var incomeText by remember(plannedIncome) { mutableStateOf(plannedIncome.toString()) }
    var expenseText by remember(plannedExpenses) { mutableStateOf(plannedExpenses.toString()) }
    ScreenColumn("План накоплений", padding) {
        SectionTitle("Мои цели")
        goals.forEach { item ->
            val selected = item.id == selectedGoalId
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable { onSelectGoal(item.id) },
                colors = CardDefaults.cardColors(containerColor = if (selected) PaleTerracotta else Paper),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 3.dp else 1.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(item.name, modifier = Modifier.weight(1f), color = Chocolate, fontWeight = FontWeight.SemiBold)
                        Text(money(item.saved) + " / " + money(item.price), color = Brown, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    val progress = if (item.price > 0) (item.saved.toFloat() / item.price).coerceIn(0f, 1f) else 0f
                    ProgressLine(progress, trackColor = Line)
                }
            }
        }
        TextButton(onClick = onAddGoal) { Text("+ Добавить цель", color = Terracotta, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(14.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Paper), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("Финансовая цель", color = Muted, fontSize = 13.sp)
                Text(goal.name, color = Chocolate, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("${money(goal.saved)} из ${money(goal.price)}", color = Brown)
                Spacer(Modifier.height(12.dp))
                val p = if (goal.price > 0) (goal.saved.toFloat() / goal.price).coerceIn(0f, 1f) else 0f
                ProgressLine(p)
                Spacer(Modifier.height(12.dp))
                Text("Осталось накопить: ${money(remaining)}", color = Chocolate, fontWeight = FontWeight.SemiBold)
                Text("Изменить цель", color = Terracotta, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onEdit).padding(top = 12.dp))
            }
        }
        SectionTitle("План на месяц")
        SoftCard {
        Text("Плановые значения используются только для прогноза и не меняют баланс накоплений.", color = Muted, fontSize = 12.sp)
        OutlinedTextField(incomeText, { incomeText = it.filter(Char::isDigit) }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Регулярный доход за месяц, ₽") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(expenseText, { expenseText = it.filter(Char::isDigit) }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Плановые регулярные расходы, ₽") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Button(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), onClick = { onPlanChange(incomeText.toIntOrNull() ?: 0, expenseText.toIntOrNull() ?: 0) }, colors = ButtonDefaults.buttonColors(containerColor = Terracotta)) { Text("Сохранить план") }
        }
        val monthlySaving = plannedIncome - plannedExpenses
        val months = if (remaining == 0) 0 else if (monthlySaving > 0) ceil(remaining.toDouble() / monthlySaving).toInt() else null
        SectionTitle("Прогноз")
        SoftCard { Text(when { remaining == 0 -> "Цель уже достигнута!"; months == null -> "При таком плане накопления не увеличиваются. Увеличь доход или сократи расходы."; else -> "При накоплении ${money(monthlySaving)} в месяц цель будет достигнута примерно за $months мес." }, color = if (months == null && remaining > 0) Red else Green, fontWeight = FontWeight.SemiBold) }
        SectionTitle("Как устроены накопления")
        Text("Доходы и расходы ведутся отдельно. Баланс цели меняется только при явном пополнении или снятии.", color = Muted, fontSize = 14.sp)
        val deposits = operations.filter { it.type == OpType.INCOME }.sumOf { it.amount}
        val withdrawals = operations.filter { it.type == OpType.EXPENSE }.sumOf { it.amount }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("Доходы по журналу", money(deposits), Modifier.weight(1f), Green)
            MetricCard("Расходы по журналу", money(withdrawals), Modifier.weight(1f), Red)
        }
        Row(Modifier.padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("Пополнения копилки", money(operations.filter { it.type == OpType.DEPOSIT }.sumOf { it.amount }), Modifier.weight(1f), Green)
            MetricCard("Снятия из копилки", money(operations.filter { it.type == OpType.WITHDRAWAL }.sumOf { it.amount }), Modifier.weight(1f), Red)
        }
    }
}

@Composable private fun StatsScreen(operations: List<Operation>, spent: Int, limit: Int, padding: PaddingValues, onLimit: (Int) -> Unit) {
    var limitText by remember(limit) { mutableStateOf(limit.toString()) }
    val expenses = operations.filter { it.type == OpType.EXPENSE && sameMonth(it.date, System.currentTimeMillis()) }
    val byCategory = expenses.groupBy { it.category.ifBlank { "Без категории" } }.mapValues { e -> e.value.sumOf { it.amount } }.toList().sortedByDescending { it.second }
    ScreenColumn("Статистика", padding) {
        Text("Текущий календарный месяц", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        MetricCard("Расходы за месяц", money(spent), Modifier.fillMaxWidth(), Red)
        Spacer(Modifier.height(12.dp))
        SectionTitle("Лимит расходов")
        SoftCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(limitText, { limitText = it.filter(Char::isDigit) }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), label = { Text("Лимит, ₽") })
            Spacer(Modifier.width(8.dp)); Button(onClick = { onLimit(limitText.toIntOrNull() ?: limit) }, colors = ButtonDefaults.buttonColors(containerColor = Terracotta)) { Text("Сохранить") }
        }
        Spacer(Modifier.height(12.dp))
        val left = limit - spent
        ProgressLine(if (limit > 0) spent.toFloat() / limit else 0f, color = if (left >= 0) Green else Red)
        Spacer(Modifier.height(8.dp))
        Text(if (left >= 0) "До лимита осталось ${money(left)}" else "Лимит превышен на ${money(-left)}", color = if (left >= 0) Green else Red, fontWeight = FontWeight.SemiBold)
        }
        SectionTitle("Расходы по категориям")
        if (byCategory.isEmpty()) EmptyHint("В этом месяце пока нет расходов")
        else SoftCard { byCategory.forEach { (category, amount) ->
            Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(category, color = Chocolate); Text(money(amount), color = Brown, fontWeight = FontWeight.SemiBold) }
                Spacer(Modifier.height(6.dp))
                val fraction = if (spent > 0) amount.toFloat() / spent else 0f
                ProgressLine(fraction, trackColor = Line)
            }
        } }
        if (spent > limit && limit > 0) Text("Рекомендация: проверь категории с наибольшими расходами и пересмотри лимиты на следующий месяц.", color = Brown, fontSize = 13.sp)
    }
}

@Composable private fun AchievementsScreen(completed: Set<String>, xp: Int, daily: DailyState, today: Long, padding: PaddingValues, onNoSpend: () -> Unit) {
    ScreenColumn("Задания и награды", padding) {
        Text("Небольшие шаги тоже считаются", color = Muted)
        Spacer(Modifier.height(14.dp))
        LevelCard(xp)
        SectionTitle("Каждый день")
        DailyCard(daily, today, onNoSpend)
        Spacer(Modifier.height(10.dp))
        DailyQuest.values().forEach { quest ->
            val done = daily.isDone(quest, today)
            QuestCard(quest.title, if (done) quest.doneText else quest.description, quest.xp, done)
        }
        Text("Обновляются в полночь. Серия растёт, когда день отмечен.", color = Muted, fontSize = 12.sp)
        SectionTitle("Достижения: ${Quest.values().count { it.id in completed }} из ${Quest.values().size}")
        Quest.values().forEach { quest ->
            val done = quest.id in completed
            QuestCard(quest.title, if (done) quest.doneText else quest.description, quest.xp, done)
        }
        Text("Опыт за каждое достижение начисляется один раз.", color = Muted, fontSize = 12.sp)
    }
}
@Composable private fun QuestCard(title: String, text: String, xp: Int, done: Boolean) {
    SoftCard(Modifier.padding(bottom = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).background(if (done) Terracotta else PaleTerracotta, CircleShape), contentAlignment = Alignment.Center) {
                Icon(
                    if (done) Icons.Default.Check else Icons.Default.Star, if (done) "Выполнено" else "Ещё не выполнено",
                    tint = if (done) LocalKopilkaPalette.current.onPrimary else Terracotta, modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Chocolate, fontWeight = FontWeight.Bold)
                Text(text, color = Muted, fontSize = 13.sp)
            }
            Spacer(Modifier.width(8.dp))
            XpBadge(xp)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable private fun AddOperationDialog(initialOperation: Operation?, goalId: Long, errorMessage: String?, onDismiss: () -> Unit, onSave: (Operation) -> Unit) {
    var type by remember(initialOperation?.id) { mutableStateOf(initialOperation?.type ?: OpType.EXPENSE) }
    var amount by remember(initialOperation?.id) { mutableStateOf(initialOperation?.amount?.toString() ?: "") }
    var category by remember(initialOperation?.id) { mutableStateOf(initialOperation?.category ?: "Покупки") }
    var comment by remember(initialOperation?.id) { mutableStateOf(initialOperation?.comment ?: "") }
    val categories = when (type) {
        OpType.INCOME -> listOf("Карманные деньги", "Подработка", "Подарок", "Другое")
        OpType.EXPENSE -> listOf("Покупки", "Еда", "Транспорт", "Развлечения", "Учёба", "Другое")
        OpType.DEPOSIT -> listOf("Пополнение", "Перевод", "Другое")
        OpType.WITHDRAWAL -> listOf("Покупка цели", "Перевод", "Другое")
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        title = { Text(if (initialOperation == null) "Новая операция" else "Редактировать операцию", color = Chocolate, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OpType.values().forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = {
                                type = t
                                category = when (t) {
                                    OpType.INCOME -> "Карманные деньги"
                                    OpType.EXPENSE -> "Покупки"
                                    OpType.DEPOSIT -> "Пополнение"
                                    OpType.WITHDRAWAL -> "Покупка цели"
                                }
                            },
                            label = { Text(t.title, maxLines = 1, softWrap = false) }
                        )
                    }
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter(Char::isDigit) },
                    label = { Text("Сумма, ₽") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Категория", color = Muted, fontSize = 12.sp)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { c ->
                        FilterChip(
                            selected = category == c,
                            onClick = { category = c },
                            label = { Text(c, maxLines = 1, softWrap = false) }
                        )
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Комментарий (необязательно)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    when (type) {
                        OpType.INCOME -> "Доход попадёт в финансовый журнал, но не изменит баланс копилки."
                        OpType.EXPENSE -> "Расход попадёт в финансовый журнал, но не спишется из копилки автоматически."
                        OpType.DEPOSIT -> "Пополнение сразу увеличит баланс накоплений."
                        OpType.WITHDRAWAL -> "Снятие сразу уменьшит баланс накоплений."
                    },
                    color = Brown,
                    fontSize = 12.sp
                )
                if (errorMessage != null) Text(errorMessage, color = Red, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val value = amount.toIntOrNull()
                if (value != null && value > 0) {
                    val now = System.currentTimeMillis()
                    onSave(Operation(initialOperation?.id ?: now, type, value, category, comment, initialOperation?.date ?: now, initialOperation?.goalId ?: goalId))
                }
            }) { Text(if (initialOperation == null) "Сохранить" else "Сохранить изменения", color = Terracotta) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена", color = Muted) } }
    )
}

@Composable private fun GoalDialog(goal: Goal, isNew: Boolean = false, onDismiss: () -> Unit, onSave: (Goal) -> Unit) {
    var name by remember { mutableStateOf(goal.name) }
    var price by remember { mutableStateOf(goal.price.toString()) }
    AlertDialog(onDismissRequest = onDismiss, containerColor = Paper, title = { Text(if (isNew) "Новая цель" else "Моя цель", color = Chocolate) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Название цели") }, singleLine = true)
            OutlinedTextField(price, { price = it.filter(Char::isDigit) }, label = { Text("Стоимость, ₽") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            Text("Доходы и расходы учитываются отдельно. Пополнение и снятие относятся к выбранной цели.", color = Muted, fontSize = 12.sp)
        }
    }, confirmButton = { TextButton(onClick = { val p = price.toIntOrNull(); if (name.isNotBlank() && p != null && p > 0) onSave(goal.copy(name = name.trim(), price = p)) }) { Text("Сохранить", color = Terracotta) } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена", color = Muted) } })
}

@Composable private fun EmptyHint(text: String) { Text(text, color = Muted, fontSize = 13.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) }
private fun money(value: Int): String = NumberFormat.getIntegerInstance(Locale("ru", "RU")).format(value) + " ₽"
private fun formatDate(time: Long): String = java.text.SimpleDateFormat("dd.MM.yyyy", Locale("ru")).format(time)
private fun sameMonth(a: Long, b: Long): Boolean {
    val x = Calendar.getInstance().apply { timeInMillis = a }
    val y = Calendar.getInstance().apply { timeInMillis = b }
    return x.get(Calendar.YEAR) == y.get(Calendar.YEAR) && x.get(Calendar.MONTH) == y.get(Calendar.MONTH)
}
