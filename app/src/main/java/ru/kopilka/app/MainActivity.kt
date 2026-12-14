package ru.kopilka.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.ceil

private val Cream = Color(0xFFF7F1E8)
private val Paper = Color(0xFFFFFCF7)
private val Chocolate = Color(0xFF493329)
private val Brown = Color(0xFF765342)
private val Terracotta = Color(0xFFB9674D)
private val PaleTerracotta = Color(0xFFF1DED4)
private val Muted = Color(0xFF8A7A70)
private val Line = Color(0xFFE8DED2)
private val Green = Color(0xFF607B5A)
private val Red = Color(0xFFB85C50)

private enum class OpType(val title: String) { INCOME("Доход"), EXPENSE("Расход"), DEPOSIT("Пополнение"), WITHDRAWAL("Снятие") }
private data class Operation(
    val id: Long, val type: OpType, val amount: Int, val category: String,
    val comment: String, val date: Long
)
private data class Goal(val name: String = "Новая цель", val price: Int = 15000, val saved: Int = 2500)

private class KopilkaStore(context: Context) {
    private val prefs = context.getSharedPreferences("kopilka", Context.MODE_PRIVATE)
    fun loadGoal(): Goal = Goal(
        prefs.getString("goal_name", "Новая цель") ?: "Новая цель",
        prefs.getInt("goal_price", 15000), prefs.getInt("goal_saved", 2500)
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

    fun loadLimit(): Int = prefs.getInt("monthly_limit", 5000)
    fun saveLimit(value: Int) { prefs.edit().putInt("monthly_limit", value).apply() }
    fun loadPlannedIncome(): Int = prefs.getInt("planned_income", 0)
    fun savePlannedIncome(value: Int) { prefs.edit().putInt("planned_income", value).apply() }
    fun loadPlannedExpenses(): Int = prefs.getInt("planned_expenses", 0)
    fun savePlannedExpenses(value: Int) { prefs.edit().putInt("planned_expenses", value).apply() }
    fun loadOperations(): List<Operation> {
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
                    o.getInt("amount"), o.optString("category"), o.optString("comment"), o.getLong("date")
                )
            }.sortedByDescending { it.date }
        } catch (_: Exception) { emptyList() }
    }
    fun saveOperations(ops: List<Operation>) {
        val arr = JSONArray()
        ops.forEach { op -> arr.put(JSONObject().put("id", op.id).put("type", op.type.name).put("amount", op.amount).put("category", op.category).put("comment", op.comment).put("date", op.date)) }
        prefs.edit().putString("operations", arr.toString()).apply()
    }

}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = KopilkaStore(this)
        setContent { KopilkaApp(store) }
    }
}

@Composable
private fun KopilkaApp(store: KopilkaStore) {
    var goal by remember { mutableStateOf(store.loadGoalWithMigration()) }
    var operations by remember { mutableStateOf(store.loadOperations()) }
    var monthlyLimit by remember { mutableIntStateOf(store.loadLimit()) }
    var plannedIncome by remember { mutableIntStateOf(store.loadPlannedIncome()) }
    var plannedExpenses by remember { mutableIntStateOf(store.loadPlannedExpenses()) }
    var tab by remember { mutableIntStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    var operationError by remember { mutableStateOf<String?>(null) }
    var editGoal by remember { mutableStateOf(false) }
    var editingOperation by remember { mutableStateOf<Operation?>(null) }


    val monthOps = operations.filter { sameMonth(it.date, System.currentTimeMillis()) }
    val monthSpent = monthOps.filter { it.type == OpType.EXPENSE }.sumOf { it.amount }
    val actualSavings = goal.saved
    val remaining = (goal.price - actualSavings).coerceAtLeast(0)

    MaterialTheme(colorScheme = lightColorScheme(primary = Terracotta, secondary = Brown, background = Cream, surface = Paper)) {
        Scaffold(
            containerColor = Cream,
            floatingActionButton = { if (tab == 1) FloatingActionButton(onClick = { showAdd = true }, containerColor = Terracotta, contentColor = Color.White) { Icon(Icons.Default.Add, "Добавить операцию") } },
            bottomBar = {
                NavigationBar(containerColor = Paper, contentColor = Chocolate) {
                    val items = listOf("Главная", "Операции", "План", "Статистика", "Награды")
                    val icons = listOf(Icons.Default.Home, Icons.Default.SwapHoriz, Icons.Default.Savings, Icons.Default.Analytics, Icons.Default.EmojiEvents)
                    items.forEachIndexed { index, label -> NavigationBarItem(selected = tab == index, onClick = { tab = index }, icon = { Icon(icons[index], label) }, label = { Text(label, fontSize = 10.sp, maxLines = 1, softWrap = false) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Terracotta, selectedTextColor = Terracotta, indicatorColor = PaleTerracotta)) }
                }
            }
        ) { padding ->
            when (tab) {
                0 -> HomeScreen(goal, remaining, operations, monthSpent, monthlyLimit, padding, onAdd = { showAdd = true }, onGoal = { editGoal = true })
                1 -> OperationsScreen(operations, padding, onEdit = { editingOperation = it }, onDelete = { id ->
                    val old = operations.firstOrNull { it.id == id }
                    if (old != null) {
                        val correctedBalance = when (old.type) {
                            OpType.DEPOSIT -> (goal.saved - old.amount).coerceAtLeast(0)
                            OpType.WITHDRAWAL -> (goal.saved.toLong() + old.amount).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                            else -> goal.saved
                        }
                        goal = goal.copy(saved = correctedBalance)
                        store.saveGoal(goal)
                        operations = operations.filterNot { it.id == id }
                        store.saveOperations(operations)
                    }
                }, onAdd = { showAdd = true })
                2 -> PlanScreen(goal, remaining, operations, plannedIncome, plannedExpenses, padding, onEdit = { editGoal = true }, onPlanChange = { income, expenses -> plannedIncome = income; plannedExpenses = expenses; store.savePlannedIncome(income); store.savePlannedExpenses(expenses) })
                3 -> StatsScreen(operations, monthSpent, monthlyLimit, padding, onLimit = { monthlyLimit = it; store.saveLimit(it) })
                4 -> AchievementsScreen(goal, operations, padding)
                else -> AchievementsScreen(goal, operations, padding)
            }
        }
    }

    if (showAdd || editingOperation != null) {
        val originalOperation = editingOperation
        AddOperationDialog(
            initialOperation = originalOperation,
            errorMessage = operationError,
            onDismiss = {
                showAdd = false
                editingOperation = null
                operationError = null
            },
            onSave = { op ->
                val balanceBeforeOperation = if (originalOperation == null) goal.saved else when (originalOperation.type) {
                    OpType.DEPOSIT -> (goal.saved - originalOperation.amount).coerceAtLeast(0)
                    OpType.WITHDRAWAL -> (goal.saved.toLong() + originalOperation.amount)
                        .coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                    else -> goal.saved
                }
                val invalidWithdrawal = op.type == OpType.WITHDRAWAL && op.amount > balanceBeforeOperation
                val invalidDeposit = op.type == OpType.DEPOSIT &&
                    op.amount.toLong() + balanceBeforeOperation > Int.MAX_VALUE
                if (invalidWithdrawal || invalidDeposit) {
                    operationError = if (invalidWithdrawal) "Снятие превышает доступные накопления."
                    else "Сумма превышает допустимый баланс."
                } else {
                    operationError = null
                    val updatedBalance = when (op.type) {
                        OpType.DEPOSIT -> balanceBeforeOperation + op.amount
                        OpType.WITHDRAWAL -> balanceBeforeOperation - op.amount
                        else -> balanceBeforeOperation
                    }
                    goal = goal.copy(saved = updatedBalance)
                    store.saveGoal(goal)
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
        GoalDialog(goal, onDismiss = { editGoal = false }, onSave = { goal = it; store.saveGoal(it); editGoal = false })
    }
}

@Composable private fun ScreenColumn(title: String, padding: PaddingValues, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Cream).padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp), content = {
        Text(title, fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Chocolate)
        Spacer(Modifier.height(16.dp))
        content()
    })
}

@Composable private fun HomeScreen(goal: Goal, remaining: Int, operations: List<Operation>, spent: Int, limit: Int, padding: PaddingValues, onAdd: () -> Unit, onGoal: () -> Unit) {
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
                    .background(Brush.linearGradient(listOf(Chocolate, Brown)), RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("ТВОЯ ЦЕЛЬ", color = Color(0xFFE8D7C8), fontSize = 11.sp, letterSpacing = 1.4.sp)
                        Spacer(Modifier.height(5.dp))
                        Text(goal.name, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        Modifier.size(44.dp).background(Color(0x33FFFFFF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("₽", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(money(goal.saved), color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Text("из " + money(goal.price), color = Color(0xFFD8C4B5), fontSize = 14.sp)
                Spacer(Modifier.height(18.dp))
                val progress = if (goal.price > 0) (goal.saved.toFloat() / goal.price).coerceIn(0f, 1f) else 0f
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(9.dp),
                    color = Color(0xFFE1A184),
                    trackColor = Color(0x6670584B)
                )
                Spacer(Modifier.height(9.dp))
                Text(
                    "Осталось " + money(remaining) + " · " + (progress * 100).toInt() + "%",
                    color = Color(0xFFE8D7C8),
                    fontSize = 12.sp
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionTile("Добавить запись", "Доход или расход", "＋", Modifier.weight(1f), onAdd)
            ActionTile("Изменить цель", "Сумма и название", "◎", Modifier.weight(1f), onGoal)
        }
        Spacer(Modifier.height(20.dp))
        Text("Этот месяц", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Chocolate)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("Потрачено", money(spent), Modifier.weight(1f), Red)
            MetricCard("Лимит", money(limit), Modifier.weight(1f), Green)
        }
        Spacer(Modifier.height(18.dp))
        Text("Последние операции", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Chocolate)
        Spacer(Modifier.height(8.dp))
        if (operations.isEmpty()) EmptyHint("Пока нет операций. Добавь первую запись.")
        operations.take(3).forEach { OperationRow(it) }
    }
}

@Composable private fun ActionTile(title: String, subtitle: String, symbol: String, modifier: Modifier, onClick: () -> Unit) {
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
                Text(symbol, color = Terracotta, fontSize = 21.sp, fontWeight = FontWeight.Bold)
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
@Composable private fun OperationsScreen(operations: List<Operation>, padding: PaddingValues, onEdit: (Operation) -> Unit, onDelete: (Long) -> Unit, onAdd: () -> Unit) {
    ScreenColumn("Операции", padding) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) { Text("История доходов и расходов", color = Muted, fontSize = 13.sp); Text("+ Добавить", color = Terracotta, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onAdd)) }
        Spacer(Modifier.height(12.dp))
        if (operations.isEmpty()) EmptyHint("Здесь появятся твои записи")
        operations.forEach { op ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { OperationRow(op) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Изменить", color = Terracotta, fontSize = 12.sp, modifier = Modifier.clickable { onEdit(op) })
                    Text("Удалить", color = Red, fontSize = 12.sp, modifier = Modifier.clickable { onDelete(op.id) })
                }
            }
        }
    }
}

@Composable private fun OperationRow(op: Operation) {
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
            Box(Modifier.size(38.dp).background(PaleTerracotta, CircleShape), contentAlignment = Alignment.Center) { Text(when(op.type) { OpType.INCOME -> "↗"; OpType.EXPENSE -> "↘"; OpType.DEPOSIT -> "+"; OpType.WITHDRAWAL -> "−" }, color = Terracotta, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) { Text(op.category.ifBlank { op.type.title }, color = Chocolate, fontWeight = FontWeight.SemiBold); Text("${op.type.title} · ${formatDate(op.date)}", color = Muted, fontSize = 11.sp); if (op.comment.isNotBlank()) Text(op.comment, color = Muted, fontSize = 11.sp) }
            Text("$sign${money(op.amount)}", color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable private fun PlanScreen(goal: Goal, remaining: Int, operations: List<Operation>, plannedIncome: Int, plannedExpenses: Int, padding: PaddingValues, onEdit: () -> Unit, onPlanChange: (Int, Int) -> Unit) {
    var incomeText by remember(plannedIncome) { mutableStateOf(plannedIncome.toString()) }
    var expenseText by remember(plannedExpenses) { mutableStateOf(plannedExpenses.toString()) }
    ScreenColumn("План накоплений", padding) {
        Card(colors = CardDefaults.cardColors(containerColor = Paper), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("Финансовая цель", color = Muted, fontSize = 13.sp)
                Text(goal.name, color = Chocolate, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("${money(goal.saved)} из ${money(goal.price)}", color = Brown)
                Spacer(Modifier.height(12.dp))
                val p = if (goal.price > 0) (goal.saved.toFloat() / goal.price).coerceIn(0f, 1f) else 0f
                LinearProgressIndicator(progress = { p }, modifier = Modifier.fillMaxWidth().height(8.dp), color = Terracotta, trackColor = PaleTerracotta)
                Spacer(Modifier.height(12.dp))
                Text("Осталось накопить: ${money(remaining)}", color = Chocolate, fontWeight = FontWeight.SemiBold)
                Text("Изменить цель", color = Terracotta, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onEdit).padding(top = 12.dp))
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("План на месяц", color = Chocolate, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("Плановые значения используются только для прогноза и не меняют баланс накоплений.", color = Muted, fontSize = 12.sp)
        OutlinedTextField(incomeText, { incomeText = it.filter(Char::isDigit) }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Регулярный доход за месяц, ₽") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(expenseText, { expenseText = it.filter(Char::isDigit) }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Плановые регулярные расходы, ₽") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Button(onClick = { onPlanChange(incomeText.toIntOrNull() ?: 0, expenseText.toIntOrNull() ?: 0) }, colors = ButtonDefaults.buttonColors(containerColor = Terracotta)) { Text("Сохранить план") }
        val monthlySaving = plannedIncome - plannedExpenses
        val months = if (remaining == 0) 0 else if (monthlySaving > 0) ceil(remaining.toDouble() / monthlySaving).toInt() else null
        Text("Прогноз", color = Chocolate, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(when { remaining == 0 -> "Цель уже достигнута!"; months == null -> "При таком плане накопления не увеличиваются. Увеличь доход или сократи расходы."; else -> "При накоплении ${money(monthlySaving)} в месяц цель будет достигнута примерно за $months мес." }, color = if (months == null && remaining > 0) Red else Green, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text("Как устроены накопления", color = Chocolate, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("Доходы и расходы ведутся отдельно. Баланс цели меняется только при явном пополнении или снятии.", color = Muted, fontSize = 14.sp)
        val deposits = operations.filter { it.type == OpType.INCOME }.sumOf { it.amount}
        val withdrawals = operations.filter { it.type == OpType.EXPENSE }.sumOf { it.amount }
        Spacer(Modifier.height(12.dp))
        MetricCard("Доходы по журналу", money(deposits), Modifier.fillMaxWidth(), Green)
        MetricCard("Расходы по журналу", money(withdrawals), Modifier.fillMaxWidth(), Red)
        MetricCard("Пополнения копилки", money(operations.filter { it.type == OpType.DEPOSIT }.sumOf { it.amount }), Modifier.fillMaxWidth(), Green)
        MetricCard("Снятия из копилки", money(operations.filter { it.type == OpType.WITHDRAWAL }.sumOf { it.amount }), Modifier.fillMaxWidth(), Red)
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
        Text("Лимит расходов", color = Chocolate, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(limitText, { limitText = it.filter(Char::isDigit) }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), label = { Text("Лимит, ₽") })
            Spacer(Modifier.width(8.dp)); Button(onClick = { onLimit(limitText.toIntOrNull() ?: limit) }, colors = ButtonDefaults.buttonColors(containerColor = Terracotta)) { Text("Сохранить") }
        }
        Spacer(Modifier.height(12.dp))
        val left = limit - spent
        Text(if (left >= 0) "До лимита осталось ${money(left)}" else "Лимит превышен на ${money(-left)}", color = if (left >= 0) Green else Red, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(20.dp))
        Text("Расходы по категориям", color = Chocolate, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        if (byCategory.isEmpty()) EmptyHint("В этом месяце пока нет расходов")
        byCategory.forEach { (category, amount) ->
            Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(category, color = Chocolate); Text(money(amount), color = Brown, fontWeight = FontWeight.SemiBold) }
                val fraction = if (spent > 0) amount.toFloat() / spent else 0f
                LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth().height(6.dp), color = Terracotta, trackColor = Line)
            }
        }
        if (spent > limit && limit > 0) Text("Рекомендация: проверь категории с наибольшими расходами и пересмотри лимиты на следующий месяц.", color = Brown, fontSize = 13.sp)
    }
}

@Composable private fun AchievementsScreen(goal: Goal, operations: List<Operation>, padding: PaddingValues) {
    val count = operations.size
    val deposits = operations.count { it.type == OpType.INCOME }
    ScreenColumn("Достижения", padding) {
        Text("Небольшие шаги тоже считаются", color = Muted)
        Spacer(Modifier.height(14.dp))
        AchievementCard("Первый шаг", "Добавь первую финансовую операцию", count >= 1)
        AchievementCard("Финансовый дневник", "Запиши 10 операций", count >= 10)
        AchievementCard("Первый доход", "Запиши первый полученный доход", deposits >= 1)
        AchievementCard("Половина пути", "Накопить 50% цели", goal.price > 0 && goal.saved >= goal.price / 2)
        AchievementCard("Цель достигнута", "Накопить нужную сумму", goal.price > 0 && goal.saved >= goal.price)
        Text("Задания и награды будут расширяться по мере развития приложения.", color = Muted, fontSize = 12.sp)
    }
}
@Composable private fun AchievementCard(title: String, description: String, done: Boolean) {
    Card(colors = CardDefaults.cardColors(containerColor = if (done) PaleTerracotta else Paper), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp)) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (done) "✓" else "○", color = if (done) Green else Muted, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(12.dp)); Column { Text(title, color = Chocolate, fontWeight = FontWeight.Bold); Text(description, color = Muted, fontSize = 12.sp) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable private fun AddOperationDialog(initialOperation: Operation?, errorMessage: String?, onDismiss: () -> Unit, onSave: (Operation) -> Unit) {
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
                    onSave(Operation(initialOperation?.id ?: now, type, value, category, comment, initialOperation?.date ?: now))
                }
            }) { Text(if (initialOperation == null) "Сохранить" else "Сохранить изменения", color = Terracotta) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена", color = Muted) } }
    )
}

@Composable private fun GoalDialog(goal: Goal, onDismiss: () -> Unit, onSave: (Goal) -> Unit) {
    var name by remember { mutableStateOf(goal.name) }
    var price by remember { mutableStateOf(goal.price.toString()) }
    AlertDialog(onDismissRequest = onDismiss, containerColor = Paper, title = { Text("Моя цель", color = Chocolate) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Название цели") }, singleLine = true)
            OutlinedTextField(price, { price = it.filter(Char::isDigit) }, label = { Text("Стоимость, ₽") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            Text("Доходы и расходы учитываются отдельно. Баланс меняется только через пополнение и снятие.", color = Muted, fontSize = 12.sp)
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
