package com.habitflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitflow.app.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private val Violet = Color(0xFF7955F5)
private val Coral = Color(0xFFFF6B75)
private val Mint = Color(0xFF21BFA6)
private val Amber = Color(0xFFFFB547)
private val Ink = Color(0xFF29243A)
private val Canvas = Color(0xFFF7F5FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = HabitRepository(HabitDatabase.get(this).habitDao())
        setContent { HabitFlowApp(repo) }
    }
}

private class HabitViewModel(private val repo: HabitRepository) : ViewModel() {
    val habits = repo.habits.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allLogs = repo.allLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    fun add(name: String, type: HabitType, target: Double, unit: String, category: String, emoji: String, days: String) {
        viewModelScope.launch { repo.add(name, type, target, unit, category, emoji, days) }
    }
    fun toggle(habit: Habit, date: LocalDate = LocalDate.now()) { viewModelScope.launch { repo.toggle(habit, date) } }
    fun archive(habit: Habit) { viewModelScope.launch { repo.archive(habit) } }
    fun delete(habit: Habit) { viewModelScope.launch { repo.delete(habit) } }
}

@Composable
private fun HabitFlowApp(repo: HabitRepository) {
    val vm = remember { HabitViewModel(repo) }
    val habits by vm.habits.collectAsState()
    val logs by vm.allLogs.collectAsState()
    var tab by remember { mutableIntStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    var dark by remember { mutableStateOf(false) }
    var showChallenges by remember { mutableStateOf(false) }
    var customChallenges by remember { mutableStateOf(listOf<String>()) }
    val today = LocalDate.now().toString()
    val todayLogs = logs.filter { it.date == today }
    val completed = habits.count { h -> todayLogs.any { it.habitId == h.id && it.status == "DONE" } }
    val pct = if (habits.isEmpty()) 0 else completed * 100 / habits.size
    val totalDone = logs.count { it.status == "DONE" }
    val rank = when { totalDone >= 500 -> "Master"; totalDone >= 250 -> "Unstoppable"; totalDone >= 120 -> "Focused"; totalDone >= 60 -> "Disciplined"; totalDone >= 25 -> "Builder"; totalDone >= 5 -> "Explorer"; else -> "Seedling" }
    val rankNext = when(rank) { "Seedling" -> 5; "Explorer" -> 25; "Builder" -> 60; "Disciplined" -> 120; "Focused" -> 250; "Unstoppable" -> 500; else -> 500 }
    val rankStart = when(rank) { "Seedling" -> 0; "Explorer" -> 5; "Builder" -> 25; "Disciplined" -> 60; "Focused" -> 120; "Unstoppable" -> 250; else -> 500 }
    val progress = if (rank == "Master") 1f else ((totalDone-rankStart).toFloat()/(rankNext-rankStart).coerceAtLeast(1)).coerceIn(0f,1f)

    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary=Color(0xFFB7A4FF), secondary=Color(0xFF5DE0C8), background=Color(0xFF15121E), surface=Color(0xFF211C2D)) else lightColorScheme(primary=Violet, secondary=Mint, tertiary=Coral, background=Canvas, surface=Color.White)) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            floatingActionButton = { if (tab == 0) FloatingActionButton(onClick={showAdd=true}, containerColor=Violet, contentColor=Color.White) { Text("+", fontSize=28.sp) } },
            bottomBar = {
                NavigationBar(containerColor=MaterialTheme.colorScheme.surface) {
                    listOf("Home","Calendar","Insights","Awards","Settings").forEachIndexed { i, label ->
                        NavigationBarItem(selected=tab==i, onClick={tab=i}, icon={Text(listOf("⌂","▦","▥","★","⚙")[i], fontSize=19.sp)}, label={Text(label, fontSize=10.sp)})
                    }
                }
            }
        ) { padding ->
            when(tab) {
                0 -> HomeScreen(habits, logs, rank, progress, totalDone, pct, completed, Modifier.padding(padding), {showAdd=true}, {showChallenges=true}, vm)
                1 -> CalendarScreen(habits, logs, Modifier.padding(padding), vm)
                2 -> InsightsScreen(habits, logs, Modifier.padding(padding))
                3 -> AwardsScreen(rank, totalDone, logs, Modifier.padding(padding))
                else -> SettingsScreen(dark, {dark=it}, customChallenges.size, Modifier.padding(padding))
            }
        }
        if(showAdd) AddHabitDialog({showAdd=false}) { n,t,g,u,c,e,d -> vm.add(n,t,g,u,c,e,d); showAdd=false }
        if(showChallenges) ChallengeDialog(customChallenges, {customChallenges=it}, {showChallenges=false})
    }
}

@Composable private fun ScreenTitle(kicker:String, title:String, subtitle:String?=null) {
    Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
        Text(kicker.uppercase(), color=Violet, fontSize=11.sp, fontWeight=FontWeight.Bold, letterSpacing=1.sp)
        Text(title, fontSize=27.sp, fontWeight=FontWeight.Bold, color=MaterialTheme.colorScheme.onBackground)
        if(subtitle!=null) Text(subtitle, color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=13.sp)
    }
}

@Composable private fun HomeScreen(habits:List<Habit>, logs:List<HabitLog>, rank:String, rankProgress:Float, totalDone:Int, pct:Int, completed:Int, modifier:Modifier, add:()->Unit, challenges:()->Unit, vm:HabitViewModel) {
    val today=LocalDate.now(); val todayLogs=logs.filter{it.date==today.toString()}
    LazyColumn(modifier.fillMaxSize(), contentPadding=PaddingValues(18.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
        item { ScreenTitle(today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")), "Make today count ✨", "Small actions. Remarkable progress.") }
        item {
            Card(shape=RoundedCornerShape(26.dp), colors=CardDefaults.cardColors(containerColor=Color(0xFFEDE7FF))) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { Text("YOUR DAILY PROGRESS", color=Color(0xFF66558A), fontSize=11.sp, fontWeight=FontWeight.Bold); Text("$pct%", color=Violet, fontSize=38.sp, fontWeight=FontWeight.ExtraBold) }
                        Box(Modifier.size(68.dp).background(Color.White.copy(alpha=.75f), RoundedCornerShape(22.dp)), contentAlignment=Alignment.Center) { Text("${completed}/${habits.size}", color=Violet, fontWeight=FontWeight.Bold, fontSize=18.sp) }
                    }
                    LinearProgressIndicator(progress={pct/100f}, modifier=Modifier.fillMaxWidth().height(9.dp), color=Violet, trackColor=Color(0xFFD7C9F8))
                    Text("${habits.size-completed} habits left for today", color=Color(0xFF66558A), fontSize=12.sp)
                }
            }
        }
        item {
            Card(shape=RoundedCornerShape(22.dp), colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) { Text("🏅  $rank", fontSize=19.sp, fontWeight=FontWeight.Bold, modifier=Modifier.weight(1f)); Text("$totalDone done", color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=12.sp) }
                    LinearProgressIndicator(progress={rankProgress}, modifier=Modifier.fillMaxWidth().height(8.dp), color=Amber)
                    Text(if(rank=="Master") "You've reached the highest current rank." else "${(rankProgress*100).toInt()}% toward your next rank", color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=12.sp)
                }
            }
        }
        item { Row(verticalAlignment=Alignment.CenterVertically) { Text("Today's habits", fontSize=20.sp, fontWeight=FontWeight.Bold, modifier=Modifier.weight(1f)); Text("＋ Add", color=Violet, fontWeight=FontWeight.Bold, modifier=Modifier.clickable{add()}) } }
        if(habits.isEmpty()) item { EmptyCard("🌱", "Start with one small habit", "Add something you want to make part of your day.", "Create habit", add) }
        items(habits, key={it.id}) { h ->
            val done=todayLogs.any{it.habitId==h.id && it.status=="DONE"}
            HabitCard(h, done, {vm.toggle(h)}, {vm.archive(h)})
        }
        item {
            Card(shape=RoundedCornerShape(22.dp), colors=CardDefaults.cardColors(containerColor=Color(0xFFFFF2DC)), modifier=Modifier.fillMaxWidth().clickable{challenges()}) {
                Row(Modifier.padding(16.dp), verticalAlignment=Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("WEEKLY QUESTS", color=Color(0xFF98631C), fontWeight=FontWeight.Bold, fontSize=11.sp); Text("Your next challenge awaits", color=Color(0xFF5F4727), fontWeight=FontWeight.SemiBold) }; Text("View quests  →", color=Color(0xFF98631C), fontWeight=FontWeight.Bold) }
            }
        }
    }
}

@Composable private fun EmptyCard(emoji:String,title:String,body:String,action:String,onClick:()->Unit) {
    Card(shape=RoundedCornerShape(22.dp)) { Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.spacedBy(8.dp)) { Text(emoji,fontSize=38.sp); Text(title,fontWeight=FontWeight.Bold,fontSize=17.sp); Text(body,color=MaterialTheme.colorScheme.onSurfaceVariant); Button(onClick=onClick){Text(action)} } }
}

@Composable private fun HabitCard(habit:Habit, done:Boolean, toggle:()->Unit, archive:()->Unit) {
    var menu by remember{mutableStateOf(false)}
    Card(shape=RoundedCornerShape(20.dp), colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) {
        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).background(Color(habit.color).copy(alpha=.14f),RoundedCornerShape(15.dp)),contentAlignment=Alignment.Center){Text(habit.emoji,fontSize=22.sp)}
            Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(habit.name,fontWeight=FontWeight.SemiBold); Text("${habit.category}  •  ${habit.type.lowercase().replaceFirstChar{it.uppercase()}}"+(if(habit.type==HabitType.COMPLETION.name) "" else "  •  ${habit.target.toInt()} ${habit.unit}"),color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=11.sp) }
            Checkbox(checked=done,onCheckedChange={toggle()},colors=CheckboxDefaults.colors(checkedColor=Mint))
            Box { Text("⋮",modifier=Modifier.clickable{menu=true}.padding(8.dp)); DropdownMenu(expanded=menu,onDismissRequest={menu=false}) { DropdownMenuItem(text={Text("Archive habit")},onClick={menu=false;archive()}) } }
        }
    }
}

@Composable private fun AddHabitDialog(onDismiss:()->Unit,onAdd:(String,HabitType,Double,String,String,String,String)->Unit) {
    var name by remember{mutableStateOf("")}; var type by remember{mutableStateOf(HabitType.COMPLETION)}; var target by remember{mutableStateOf("1")}; var unit by remember{mutableStateOf("")}; var category by remember{mutableStateOf("Personal")}; var emoji by remember{mutableStateOf("✨")}; var days by remember{mutableStateOf("1,2,3,4,5,6,7")}
    AlertDialog(onDismissRequest=onDismiss,title={Text("Create a habit")},text={
        Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name,{name=it},label={Text("Habit name")},singleLine=true)
            Text("Type",fontWeight=FontWeight.SemiBold); HabitType.values().forEach{t->Row(verticalAlignment=Alignment.CenterVertically){RadioButton(type==t,{type=t});Text(t.name.lowercase().replaceFirstChar{it.uppercase()})}}
            if(type==HabitType.MEASURABLE||type==HabitType.DURATION){OutlinedTextField(target,{target=it},label={Text("Target")},singleLine=true);OutlinedTextField(unit,{unit=it},label={Text("Unit (pages, minutes, litres)")},singleLine=true)}
            OutlinedTextField(category,{category=it},label={Text("Category")},singleLine=true)
            OutlinedTextField(emoji,{emoji=it},label={Text("Emoji")},singleLine=true)
            Text("Active weekdays",fontWeight=FontWeight.SemiBold)
            Row(horizontalArrangement=Arrangement.spacedBy(3.dp)){listOf("M" to 1,"T" to 2,"W" to 3,"T" to 4,"F" to 5,"S" to 6,"S" to 7).forEach{(label,day)->FilterChip(selected=days.split(",").contains(day.toString()),onClick={val s=days.split(",").filter{it.isNotBlank()}.toMutableSet();if(!s.add(day.toString()))s.remove(day.toString());days=s.sorted().joinToString(",")},label={Text(label)})}}
        }
    },confirmButton={Button(enabled=name.isNotBlank()&&days.isNotBlank(),onClick={onAdd(name,type,target.toDoubleOrNull()?:1.0,unit,category,emoji,days)}){Text("Save habit")}},dismissButton={TextButton(onClick=onDismiss){Text("Cancel")}})
}

@Composable private fun CalendarScreen(habits:List<Habit>,logs:List<HabitLog>,modifier:Modifier,vm:HabitViewModel) {
    var month by remember{mutableStateOf(YearMonth.now())}; var selected by remember{mutableStateOf(LocalDate.now())}
    val days=month.lengthOfMonth(); val offset=month.atDay(1).dayOfWeek.value-1
    val selectedLogs=logs.filter{it.date==selected.toString()}
    LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        item{ScreenTitle("YOUR HISTORY","Calendar","A clear view of your consistency.")}
        item{Card(shape=RoundedCornerShape(22.dp)){Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
            Row(verticalAlignment=Alignment.CenterVertically){Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy")),fontWeight=FontWeight.Bold,fontSize=18.sp,modifier=Modifier.weight(1f));Text("‹",fontSize=28.sp,modifier=Modifier.clickable{month=month.minusMonths(1)}.padding(horizontal=12.dp));Text("›",fontSize=28.sp,modifier=Modifier.clickable{month=month.plusMonths(1)}.padding(horizontal=12.dp))}
            Row { listOf("M","T","W","T","F","S","S").forEach{Text(it,modifier=Modifier.weight(1f),color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=12.sp)} }
            val cells=(0 until offset).map{0}+(1..days).toList()
            cells.chunked(7).forEach{week->Row{week.forEach{day->Box(Modifier.weight(1f).padding(3.dp).aspectRatio(1f).background(if(day==0)Color.Transparent else if(logs.any{it.date==month.atDay(day).toString()&&it.status=="DONE"})Mint.copy(alpha=.25f) else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp)).clickable{if(day>0)selected=month.atDay(day)},contentAlignment=Alignment.Center){if(day>0)Text(day.toString(),fontWeight=if(day==selected.dayOfMonth&&month==YearMonth.from(selected))FontWeight.Bold else FontWeight.Normal,color=if(day==selected.dayOfMonth&&month==YearMonth.from(selected))Violet else MaterialTheme.colorScheme.onSurface)}};repeat(7-week.size){Spacer(Modifier.weight(1f))}}}
        }} }
        item{Text(selected.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")),fontWeight=FontWeight.Bold,fontSize=19.sp)}
        if(selectedLogs.isEmpty()) item{Text("No recorded completions on this date.",color=MaterialTheme.colorScheme.onSurfaceVariant)}
        items(selectedLogs){log->val h=habits.firstOrNull{it.id==log.habitId};if(h!=null)ListItem(headlineContent={Text(h.name)},supportingContent={Text(log.status)},leadingContent={Text(h.emoji)})}
    }
}

@Composable private fun InsightsScreen(habits:List<Habit>,logs:List<HabitLog>,modifier:Modifier) {
    val done=logs.filter{it.status=="DONE"}; val today=LocalDate.now(); val week=done.count{runCatching{LocalDate.parse(it.date).isAfter(today.minusDays(7))}.getOrDefault(false)}; val month=done.count{runCatching{LocalDate.parse(it.date).month==today.month&&LocalDate.parse(it.date).year==today.year}.getOrDefault(false)}
    val activeDays=done.map{it.date}.distinct().size; val bestHabit=habits.maxByOrNull{h->done.count{it.habitId==h.id}}
    LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        item{ScreenTitle("YOUR PROGRESS","Insights","Measure the work you're putting in.")}
        item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){MetricCard("This week",week.toString(),Violet,Modifier.weight(1f));MetricCard("This month",month.toString(),Mint,Modifier.weight(1f))}}
        item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){MetricCard("Total completions",done.size.toString(),Coral,Modifier.weight(1f));MetricCard("Active days",activeDays.toString(),Amber,Modifier.weight(1f))}}
        item{Text("Habit performance",fontSize=19.sp,fontWeight=FontWeight.Bold)}
        if(habits.isEmpty()) item{Text("Create habits to start seeing your trends.",color=MaterialTheme.colorScheme.onSurfaceVariant)}
        items(habits){h->val count=done.count{it.habitId==h.id};Column(verticalArrangement=Arrangement.spacedBy(5.dp)){Row{Text("${h.emoji}  ${h.name}",modifier=Modifier.weight(1f),fontWeight=FontWeight.SemiBold);Text("$count",color=Violet,fontWeight=FontWeight.Bold)};LinearProgressIndicator(progress={(count.toFloat()/done.size.coerceAtLeast(1)).coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth().height(7.dp),color=Violet)}}
        item{if(bestHabit!=null)Card(shape=RoundedCornerShape(20.dp)){ListItem(headlineContent={Text("Top habit")},supportingContent={Text("${bestHabit.emoji} ${bestHabit.name} is your most completed habit.")},leadingContent={Text("🏆",fontSize=24.sp)})}}
    }
}

@Composable private fun MetricCard(label:String,value:String,color:Color,modifier:Modifier){Card(modifier,shape=RoundedCornerShape(20.dp)){Column(Modifier.padding(16.dp)){Text(value,fontSize=27.sp,fontWeight=FontWeight.Bold,color=color);Text(label,color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=12.sp)}}}

@Composable private fun AwardsScreen(rank:String,total:Int,logs:List<HabitLog>,modifier:Modifier) {
    val milestones=listOf(5 to "Explorer",25 to "Builder",60 to "Disciplined",120 to "Focused",250 to "Unstoppable",500 to "Master")
    val badges=listOf(1 to "First Step" ,7 to "Seven Strong",30 to "Thirty Completions",100 to "Century Club",250 to "Quarter Master")
    LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        item{ScreenTitle("YOUR MILESTONES","Awards","Every completed habit moves you forward.")}
        item{Card(shape=RoundedCornerShape(24.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFFEDE7FF))){Column(Modifier.fillMaxWidth().padding(18.dp)){Text("CURRENT RANK",color=Color(0xFF66558A),fontWeight=FontWeight.Bold,fontSize=11.sp);Text("🏅 $rank",fontSize=28.sp,fontWeight=FontWeight.ExtraBold,color=Violet);Text("$total lifetime completions",color=Color(0xFF66558A))}}}
        item{Text("Rank milestones",fontSize=19.sp,fontWeight=FontWeight.Bold)}
        items(milestones){(goal,label)->ListItem(leadingContent={Text(if(total>=goal)"🏆" else "🔒",fontSize=22.sp)},headlineContent={Text(label,fontWeight=FontWeight.SemiBold)},supportingContent={Text("$goal completed habits")},trailingContent={Text(if(total>=goal)"Unlocked" else "${(goal-total).coerceAtLeast(0)} left",color=if(total>=goal)Mint else MaterialTheme.colorScheme.onSurfaceVariant,fontSize=11.sp)})}
        item{Text("Achievement badges",fontSize=19.sp,fontWeight=FontWeight.Bold)}
        items(badges){(goal,label)->ListItem(leadingContent={Text(if(total>=goal)"✨" else "◇",fontSize=23.sp)},headlineContent={Text(label)},supportingContent={Text("Complete $goal habits")},trailingContent={Text(if(total>=goal)"Earned" else "Locked",color=if(total>=goal)Mint else MaterialTheme.colorScheme.onSurfaceVariant,fontSize=11.sp)})}
    }
}

@Composable private fun SettingsScreen(dark:Boolean,onDark:(Boolean)->Unit,customCount:Int,modifier:Modifier) {
    LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        item{ScreenTitle("MAKE IT YOURS","Settings","Your app, your rhythm.")}
        item{Card(shape=RoundedCornerShape(20.dp)){ListItem(headlineContent={Text("Dark appearance")},supportingContent={Text("Switch between light and dark themes")},trailingContent={Switch(dark,onDark)})}}
        item{Card(shape=RoundedCornerShape(20.dp)){ListItem(headlineContent={Text("Challenges")},supportingContent={Text("Automatic weekly missions and your custom challenge list")},leadingContent={Text("🎯",fontSize=23.sp)},trailingContent={Text("$customCount custom",color=Violet,fontSize=12.sp)})}}
        item{Card(shape=RoundedCornerShape(20.dp)){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){Text("Data & privacy",fontWeight=FontWeight.Bold);Text("Your habits are stored locally on this device. Keep a device backup before uninstalling or clearing app data.",color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=13.sp)}}}
        item{Card(shape=RoundedCornerShape(20.dp)){Column(Modifier.padding(16.dp)){Text("HabitFlow 1.0",fontWeight=FontWeight.Bold);Text("Offline-first habit tracking with a personal progression system.",color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=13.sp)}}}
    }
}

@Composable private fun ChallengeDialog(challenges:List<String>,update:(List<String>)->Unit,onDismiss:()->Unit) {
    var text by remember{mutableStateOf("")}
    AlertDialog(onDismissRequest=onDismiss,title={Text("Weekly challenges")},text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
        Text("Automatic missions",fontWeight=FontWeight.Bold);listOf("Complete 5 habits this week","Complete 10 habit instances","Show up on 4 different days").forEachIndexed{i,s->ListItem(leadingContent={Text("🎯")},headlineContent={Text(s)},supportingContent={Text("Suggested weekly quest · ${listOf(50,100,75)[i]} bonus points")})}
        Divider();Text("Your challenges",fontWeight=FontWeight.Bold);challenges.forEach{ListItem(headlineContent={Text(it)},trailingContent={Text("×",modifier=Modifier.clickable{update(challenges-it)})})}
        OutlinedTextField(text,{text=it},label={Text("Create a personal challenge")},singleLine=true)
    }},confirmButton={Button(onClick={if(text.isNotBlank())update(challenges+text.trim());onDismiss()}){Text("Save")}},dismissButton={TextButton(onClick=onDismiss){Text("Close")}})
}
