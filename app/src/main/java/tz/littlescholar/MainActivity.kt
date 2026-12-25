package tz.littlescholar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF20234A)
private val Purple = Color(0xFF7565D8)
private val Sky = Color(0xFF55B9D9)
private val Cream = Color(0xFFF7F6FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LittleScholarApp() }
    }
}

private enum class Page(val label: String) {
    Home("Home"), Timetable("Timetable"), Lessons("Lessons"), Progress("Progress")
}

@Composable
private fun LittleScholarApp() {
    var page by remember { mutableStateOf(Page.Home) }
    var holidayMode by remember { mutableStateOf(true) }
    var completed by remember { mutableIntStateOf(0) }
    var lessonNote by remember { mutableStateOf("") }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Purple,
            secondary = Sky,
            background = Cream,
            surface = Color.White,
            onPrimary = Color.White,
            onSurface = Ink
        )
    ) {
        Scaffold(
            containerColor = Cream,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    Page.entries.forEach { item ->
                        NavigationBarItem(
                            selected = page == item,
                            onClick = { page = item },
                            icon = {
                                Icon(
                                    when (item) {
                                        Page.Home -> Icons.Default.Home
                                        Page.Timetable -> Icons.Default.CalendarMonth
                                        Page.Lessons -> Icons.Default.MenuBook
                                        Page.Progress -> Icons.Default.Insights
                                    }, contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        ) { padding ->
            when (page) {
                Page.Home -> HomeScreen(
                    holidayMode, { holidayMode = it }, completed,
                    onOpenTimetable = { page = Page.Timetable },
                    modifier = Modifier.padding(padding)
                )
                Page.Timetable -> TimetableScreen(
                    holidayMode, { holidayMode = it }, modifier = Modifier.padding(padding)
                )
                Page.Lessons -> LessonsScreen(
                    note = lessonNote,
                    onNoteChange = { lessonNote = it },
                    onComplete = { completed++ },
                    modifier = Modifier.padding(padding)
                )
                Page.Progress -> ProgressScreen(completed, modifier = Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Text(subtitle, color = Color(0xFF777995), fontSize = 14.sp)
    }
}

@Composable
private fun HomeScreen(
    holiday: Boolean, onModeChange: (Boolean) -> Unit, completed: Int,
    onOpenTimetable: () -> Unit, modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Header("Little Scholar ✨", "Your friendly teaching companion") }
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Column(
                    Modifier.background(Brush.linearGradient(listOf(Purple, Sky)))
                        .fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("HELLO, TEACHER!", color = Color.White.copy(alpha = .8f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Ready for a bright learning day?", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("Class Four • Reading first • One subject each day", color = Color.White)
                    Button(onClick = onOpenTimetable, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Purple)) {
                        Text("View today's timetable")
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Learning calendar", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("School holidays", modifier = Modifier.weight(1f))
                        Switch(checked = holiday, onCheckedChange = onModeChange)
                        Text(if (holiday) "Holiday" else "School term", color = Purple, fontWeight = FontWeight.Bold)
                    }
                    Text(if (holiday) "Afternoon + evening sessions" else "After-school learning sessions", color = Color.Gray, fontSize = 13.sp)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Lessons logged", completed.toString(), Modifier.weight(1f))
                StatCard("Learning areas", "7", Modifier.weight(1f))
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Today's learning plan", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    LessonRow("5:00 PM", "Reading Academy", "Read, discuss and practise comprehension", Purple)
                    LessonRow(if (holiday) "6:00 PM" else "6:00 PM", "Daily subject", "A rotating Class Four learning area", Sky)
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Purple)
            Text(label, color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun LessonRow(time: String, title: String, detail: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(9.dp).background(tint, RoundedCornerShape(50)))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(detail, fontSize = 12.sp, color = Color.Gray)
        }
        Text(time, color = tint, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
private fun TimetableScreen(holiday: Boolean, onModeChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val days = listOf(
        "Monday" to "Mathematics",
        "Tuesday" to "English Language",
        "Wednesday" to "Science",
        "Thursday" to "Kiswahili",
        "Friday" to "Geography & Environment",
        "Saturday" to "Historia ya Tanzania na Maadili",
        "Sunday" to "Arts, Sports & weekly revision"
    )
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Header("Timetable", "Two sessions every learning day") }
        item {
            Card(shape = RoundedCornerShape(20.dp)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Holiday schedule", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    Switch(checked = holiday, onCheckedChange = onModeChange)
                    Text(if (holiday) "ON" else "OFF", color = Purple, fontWeight = FontWeight.Bold)
                }
            }
        }
        item { Text(if (holiday) "HOLIDAY MODE • 4:00 PM & 6:00 PM" else "SCHOOL TERM • 5:00 PM & 6:00 PM", color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
        items(days) { (day, subject) ->
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(day, fontWeight = FontWeight.ExtraBold, color = Ink)
                    LessonRow(if (holiday) "4:00 PM" else "5:00 PM", "Reading session", "English reading and comprehension", Purple)
                    LessonRow(if (holiday) "6:00 PM" else "6:00 PM", subject, "Topic lesson + practice questions", Sky)
                }
            }
        }
    }
}

@Composable
private fun LessonsScreen(note: String, onNoteChange: (String) -> Unit, onComplete: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Header("Lesson diary", "Record what you taught today")
        Card(shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Teacher's lesson notes", fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = note, onValueChange = onNoteChange,
                    modifier = Modifier.fillMaxWidth(), minLines = 4,
                    label = { Text("Topic taught, activities and observations") }
                )
                Button(onClick = onComplete, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Mark lesson completed")
                }
                Text("Demo stage: lesson entries are currently held in memory and will reset when the app closes.", color = Color.Gray, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun ProgressScreen(completed: Int, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Header("Learning progress", "A kind, evidence-based view of learning")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Lessons completed", completed.toString(), Modifier.weight(1f))
            StatCard("Assessments", "0", Modifier.weight(1f))
        }
        Card(shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Understanding levels", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Excellent: 90–100%")
                Text("Good: 75–89%")
                Text("Developing: 50–74%")
                Text("Needs more practice: below 50%")
                Text("Assessment history and topic-level charts will be added in the next development stage.", color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}
