package com.habitflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitflow.app.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val Violet = Color(0xFF7955F5)
private val Coral = Color(0xFFFF6B75)
private val Mint = Color(0xFF21BFA6)
private val Amber = Color(0xFFFFB547)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = HabitRepository(HabitDatabase.get(this).habitDao())
        setContent { HabitFlowApp(repository) }
    }
}

class HabitViewModel(private val repository: HabitRepository) : ViewModel() {
    val habits = repository.habits.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val logs = repository.logs().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun add(name: String, type: HabitType, target: Double, unit: String) {
        viewModelScope.launch { repository.add(name, type, target, unit) }
    }
    fun toggle(habit: Habit) {
        viewModelScope.launch { repository.toggle(habit) }
    }
    fun archive(habit: Habit) {
        viewModelScope.launch { repository.archive(habit) }
    }
}

@Composable
fun HabitFlowApp(repository: HabitRepository) {
    val vm = remember { HabitViewModel(repository) }
    val habits by vm.habits.collectAsState()
    val logs by vm.logs.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Violet,
            secondary = Mint,
            tertiary = Coral,
            background = Color(0xFFF7F5FC),
            surface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Color(0xFFF7F5FC),
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAdd = true },
                    containerColor = Violet,
                    contentColor = Color.White
                ) { Text("+", fontSize = 28.sp) }
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("Home", "Calendar", "Insights", "Awards", "Settings").forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Text(listOf("⌂", "▦", "▥", "★", "⚙")[index], fontSize = 20.sp) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            when (selectedTab) {
                0 -> HomeScreen(habits, logs, vm, Modifier.padding(padding), onAdd = { showAdd = true })
                else -> PlaceholderScreen(
                    listOf("Home", "Calendar", "Insights", "Awards", "Settings")[selectedTab],
                    Modifier.padding(padding)
                )
            }
        }

        if (showAdd) {
            AddHabitDialog(
                onDismiss = { showAdd = false },
                onAdd = { name, type, target, unit ->
                    vm.add(name, type, target, unit)
                    showAdd = false
                }
            )
        }
    }
}

@Composable
private fun HomeScreen(
    habits: List<Habit>,
    logs: List<HabitLog>,
    vm: HabitViewModel,
    modifier: Modifier = Modifier,
    onAdd: () -> Unit
) {
    val doneIds = logs.filter { it.status == "DONE" }.map { it.habitId }.toSet()
    val completed = habits.count { it.id in doneIds }
    val percent = if (habits.isEmpty()) 0 else (completed * 100 / habits.size)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM")),
                color = Color.Gray,
                fontSize = 13.sp
            )
            Text("Make today count ✨", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Color(0xFF29243A))
            Spacer(Modifier.height(12.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE7FF)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("YOUR DAILY PROGRESS", color = Color(0xFF66558A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$percent%", color = Violet, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            LinearProgressIndicator(
                                progress = { if (habits.isEmpty()) 0f else percent / 100f },
                                modifier = Modifier.fillMaxWidth().height(9.dp),
                                color = Violet,
                                trackColor = Color(0xFFD7C9F8)
                            )
                            Text("$completed of ${habits.size} habits completed", color = Color(0xFF66558A), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Completed", "$completed/${habits.size}", Violet, Modifier.weight(1f))
                StatCard("Remaining", "${habits.size - completed}", Coral, Modifier.weight(1f))
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Today's habits", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("＋ Add", color = Violet, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { onAdd() })
            }
        }
        if (habits.isEmpty()) {
            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🌱", fontSize = 38.sp)
                        Text("Start with one small habit", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("Add something you want to make part of your day.", color = Color.Gray)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = onAdd) { Text("Create your first habit") }
                    }
                }
            }
        }
        items(habits, key = { it.id }) { habit ->
            HabitCard(habit, habit.id in doneIds, onToggle = { vm.toggle(habit) }, onArchive = { vm.archive(habit) })
        }
        item { Spacer(Modifier.height(70.dp)) }
    }
}

@Composable
private fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp)) {
            Text(value, color = color, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun HabitCard(habit: Habit, done: Boolean, onToggle: () -> Unit, onArchive: () -> Unit) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(46.dp).background(Color(habit.color).copy(alpha = 0.14f), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) { Text(habit.emoji, fontSize = 23.sp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(habit.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(
                    if (habit.type == HabitType.COMPLETION.name) "Daily habit"
                    else "Target: ${habit.target.toInt()} ${habit.unit}",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
            Checkbox(checked = done, onCheckedChange = { onToggle() }, colors = CheckboxDefaults.colors(checkedColor = Mint))
            Text("⋮", color = Color.Gray, modifier = Modifier.clickable { onArchive() }.padding(start = 5.dp))
        }
    }
}

@Composable
private fun AddHabitDialog(onDismiss: () -> Unit, onAdd: (String, HabitType, Double, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(HabitType.COMPLETION) }
    var target by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create a habit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Habit name") }, singleLine = true)
                Text("Habit type", fontWeight = FontWeight.SemiBold)
                HabitType.values().forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = type == option, onClick = { type = option })
                        Text(option.name.lowercase().replaceFirstChar { it.uppercase() })
                    }
                }
                if (type == HabitType.MEASURABLE || type == HabitType.DURATION) {
                    OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Target") }, singleLine = true)
                    OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit (pages, minutes, litres)") }, singleLine = true)
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onAdd(name, type, target.toDoubleOrNull() ?: 1.0, unit) }, enabled = name.isNotBlank()) {
                Text("Save habit")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun PlaceholderScreen(title: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("This section is part of the HabitFlow roadmap and will be implemented in the next development pass.", color = Color.Gray)
    }
}
