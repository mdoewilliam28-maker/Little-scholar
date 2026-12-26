package tz.littlescholar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray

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
    Home("Home"), Lessons("Lessons"), Exams("Exams"), Progress("Progress"),
    Timetable("Timetable"), Games("Games"), Discover("Discover"), Rewards("Rewards"), Settings("Settings")
}
private data class Lesson(val day:String, val subject:String, val topic:String, val notes:String, val example:String, val activity:String, val questions:String)
private data class QuizQuestion(val question:String, val choices:List<String>, val answer:Int, val explanation:String)

private val lessonData = listOf(
    Lesson("Monday","Mathematics","Place value and numbers",
        "Place value tells us the value of a digit because of its position in a number. In 4,582: 4 is thousands, 5 is hundreds, 8 is tens and 2 is ones. Expanded form is 4,000 + 500 + 80 + 2. Compare numbers from the leftmost digit. The number with the greater digit at the first different place is greater.",
        "3,746 = 3,000 + 700 + 40 + 6. In 6,205, the digit 2 represents 200.",
        "Make a place-value chart. Write 2,438 and 5,071 in it. Say each digit's value aloud. Then order 2,438, 2,483 and 2,348 from smallest to largest.",
        "1. What is the value of 7 in 3,725?  2. Write 4,609 in expanded form.  3. Which is greater: 5,321 or 5,231? Explain."),
    Lesson("Tuesday","English Language","Nouns and sentences",
        "A noun names a person, place, animal or thing. Common nouns include teacher, school, goat and pencil. Proper nouns are special names and begin with capital letters, for example Tanzania, Rania and Dar es Salaam. A sentence expresses a complete thought. It begins with a capital letter and normally ends with a full stop, question mark or exclamation mark.",
        "Common noun: city. Proper noun: Dodoma. Sentence: The pupils read a story.",
        "Find five nouns in a story. Sort them into people, places, animals and things. Write three complete sentences using proper nouns.",
        "1. Give two examples of proper nouns.  2. Identify the nouns: Amina visits the library.  3. Correct the capitals: my friend lives in tanzania."),
    Lesson("Wednesday","Science","Living and non-living things",
        "Living things carry out life processes: they need food or nutrients, respire, grow, respond to their surroundings, reproduce and eventually die. Plants and animals are living things. A stone, a desk and water are non-living. Some non-living things move, but movement alone does not make something living.",
        "A seed is living because it can germinate and grow when it has suitable conditions. A toy car moves but does not grow or reproduce.",
        "Observe a plant and a stone. Record which life processes each can carry out. Draw and label a plant.",
        "1. List four characteristics of living things.  2. Why is a toy car non-living?  3. Give three examples of non-living things."),
    Lesson("Thursday","Kiswahili","Nomino na sentensi",
        "Nomino ni maneno yanayotaja watu, wanyama, vitu au mahali. Mifano: mtoto, simba, kitabu na shule. Sentensi ni kundi la maneno lenye maana kamili. Sentensi huanza kwa herufi kubwa na huishia kwa alama inayofaa.",
        "Nomino: mwalimu, Dar es Salaam, kalamu. Sentensi: Juma anasoma kitabu.",
        "Taja nomino tano unazoziona nyumbani. Andika sentensi tatu ukitumia nomino hizo.",
        "1. Nomino ni nini?  2. Taja nomino tatu za wanyama.  3. Andika sentensi moja kuhusu shule."),
    Lesson("Friday","Geography & Environment","Our environment",
        "The environment includes all the things around us, both natural and human-made. Natural features include hills, rivers, forests and lakes. Human-made features include roads, houses, bridges and schools. We protect the environment by planting trees, keeping water sources clean, disposing of waste safely and avoiding unnecessary destruction of habitats.",
        "A river is a natural feature. A bridge built across it is a human-made feature.",
        "Draw your neighbourhood. Label two natural and two human-made features. Discuss three ways pupils can keep the school environment clean.",
        "1. What is the environment?  2. Name two natural features.  3. Give three ways to protect the environment."),
    Lesson("Saturday","Historia ya Tanzania na Maadili","Community and good citizenship",
        "A community is a group of people living or working together in an area. Community members cooperate by helping one another, respecting rules, protecting shared property and solving problems peacefully. Good citizenship includes honesty, responsibility, respect, fairness and care for others.",
        "Pupils show responsibility by caring for classroom books and keeping the school compound clean.",
        "Role-play a situation in which neighbours work together to solve a community problem. Name three responsibilities of a good citizen.",
        "1. What is a community?  2. Mention four good citizenship values.  3. How can pupils help their community?"),
    Lesson("Sunday","Arts, Sports & Revision","Creative skills and healthy play",
        "Arts include drawing, painting, music, dance and crafts. Sports and games help people practise teamwork, coordination, fair play and respect for rules. Warm up before physical activity, use safe spaces and equipment, drink water and rest when tired. Weekly revision helps us remember what we have learned.",
        "A team game requires players to communicate, cooperate and follow agreed rules.",
        "Draw a picture of a sport you enjoy. Explain two rules and two ways teammates can show fair play.",
        "1. Name three forms of art.  2. Why do players warm up?  3. Give two examples of fair play.")
)

private val quizQuestions = listOf(
    QuizQuestion("What is the value of 5 in 3,582?", listOf("5","50","500","5,000"),2,"The 5 is in the hundreds place, so its value is 500."),
    QuizQuestion("Which word is a proper noun?", listOf("school","river","Tanzania","teacher"),2,"Tanzania is the special name of a country and begins with a capital letter."),
    QuizQuestion("Which is a living thing?", listOf("stone","desk","bean plant","plastic cup"),2,"A bean plant grows and carries out life processes."),
    QuizQuestion("Choose the Kiswahili word that is a noun (nomino).", listOf("haraka","kitabu","sana","jana"),1,"Kitabu names a thing, so it is a nomino."),
    QuizQuestion("Which is a natural feature?", listOf("bridge","road","river","school"),2,"A river is a natural feature of the environment."),
    QuizQuestion("Which action shows good citizenship?", listOf("damaging books","helping neighbours","littering","breaking rules"),1,"Helping neighbours shows cooperation and responsibility.")
)

@Composable
private fun LittleScholarApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("little_scholar", 0) }
    var page by remember { mutableStateOf(Page.Home) }
    var mode by remember { mutableStateOf(prefs.getString("mode","Teacher") ?: "Teacher") }
    var completed by remember { mutableIntStateOf(prefs.getInt("completed",0)) }
    var points by remember { mutableIntStateOf(prefs.getInt("points",0)) }
    var bestScore by remember { mutableIntStateOf(prefs.getInt("best",0)) }
    var selectedLesson by remember { mutableStateOf<Lesson?>(null) }
    var selectedQuestion by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableIntStateOf(-1) }
    var quizScore by remember { mutableIntStateOf(0) }
    var quizFinished by remember { mutableStateOf(false) }
    var lessonSearch by remember { mutableStateOf("") }
    var customTopic by remember { mutableStateOf(prefs.getString("customTopic","") ?: "") }
    var teacherNote by remember { mutableStateOf(prefs.getString("teacherNote","") ?: "") }
    var childName by remember { mutableStateOf(prefs.getString("childName","Rania") ?: "Rania") }
    var bookmarked by remember { mutableStateOf<Set<String>>(prefs.getStringSet("bookmarks", emptySet()) ?: emptySet()) }
    fun save() {
        prefs.edit().putString("mode",mode).putInt("completed",completed).putInt("points",points)
            .putInt("best",bestScore).putString("customTopic",customTopic).putString("teacherNote",teacherNote)
            .putString("childName",childName).putStringSet("bookmarks",bookmarked.toMutableSet()).apply()
    }

    MaterialTheme(colorScheme = lightColorScheme(primary=Purple,secondary=Sky,background=Cream,surface=Color.White,onSurface=Ink)) {
        Scaffold(containerColor=Cream, bottomBar={
            NavigationBar(containerColor=Color.White) {
                Page.entries.forEach { item ->
                    NavigationBarItem(selected=page==item,onClick={page=item;selectedLesson=null},
                        icon={ Icon(when(item){
                            Page.Home->Icons.Default.Home; Page.Lessons->Icons.Default.MenuBook
                            Page.Exams->Icons.Default.Quiz; Page.Progress->Icons.Default.Insights
                            Page.Timetable->Icons.Default.CalendarMonth; Page.Games->Icons.Default.SportsEsports; Page.Discover->Icons.Default.Explore
                            Page.Rewards->Icons.Default.EmojiEvents; Page.Settings->Icons.Default.Settings
                        },contentDescription=item.label) },label={Text(item.label,fontSize=9.sp)})
                }
            }
        }) { padding ->
            Box(Modifier.fillMaxSize()) {
                if (selectedLesson != null) {
                    LessonDetail(selectedLesson!!, bookmarked.contains(selectedLesson!!.topic),
                        onBookmark={
                            bookmarked = if (bookmarked.contains(selectedLesson!!.topic)) bookmarked - selectedLesson!!.topic else bookmarked + selectedLesson!!.topic
                            save()
                        },onComplete={ completed++;points+=10;save();selectedLesson=null },modifier=Modifier.padding(padding))
                } else when(page) {
                    Page.Home -> HomeScreen(childName,mode,completed,points,{page=Page.Timetable},{page=Page.Lessons},Modifier.padding(padding))
                    Page.Lessons -> LessonsScreen(lessonSearch,{lessonSearch=it},bookmarked,{selectedLesson=it},Modifier.padding(padding))
                    Page.Exams -> ExamsScreen(selectedQuestion,selectedAnswer,quizScore,quizFinished,
                        onAnswer={selectedAnswer=it},onNext={
                            if(selectedAnswer==quizQuestions[selectedQuestion].answer) quizScore++
                            if(selectedQuestion==quizQuestions.lastIndex) {
                                quizFinished=true
                                val finalScore=quizScore+if(selectedAnswer==quizQuestions[selectedQuestion].answer)1 else 0
                                if(finalScore>bestScore)bestScore=finalScore
                                points+=finalScore*5;save()
                            } else {selectedQuestion++;selectedAnswer=-1}
                        },onRestart={selectedQuestion=0;selectedAnswer=-1;quizScore=0;quizFinished=false},Modifier.padding(padding))
                    Page.Progress -> ProgressScreen(completed,bestScore,points,teacherNote,{teacherNote=it;save()},Modifier.padding(padding))
                    Page.Timetable -> TimetableScreen({selectedLesson=it},Modifier.padding(padding))
                    Page.Games -> GamesScreen({points+=it;save()},Modifier.padding(padding))
                    Page.Discover -> LearningHubScreen(completed,points,bestScore,{points+=it;save()},{topic,correct -> val suffix=topic.replace(" ","_");val key="mastery_"+suffix;val old=prefs.getInt(key,0);val difficultyKey="difficulty_"+suffix;val difficulty=prefs.getInt(difficultyKey,1);prefs.edit().putInt(key,(old+if(correct)1 else -1).coerceAtLeast(0)).putInt(difficultyKey,(difficulty+if(correct)1 else -1).coerceIn(1,5)).apply();if(correct){points+=2;save()} })
                    Page.Rewards -> RewardsScreen(points,completed,bestScore,Modifier.padding(padding))
                    Page.Settings -> SettingsScreen(mode,{mode=it;save()},childName,{childName=it;save()},customTopic,{customTopic=it;save()},Modifier.padding(padding))
                }
                KitoCompanionOverlay(childName,completed,points,Modifier.align(Alignment.BottomEnd).padding(end=12.dp,bottom=padding.calculateBottomPadding()+12.dp))
            }
        }
    }
}


private fun expandedLessonNotes(lesson: Lesson): List<Pair<String,String>> {
    val core=lesson.notes
    val example=lesson.example
    val activity=lesson.activity
    return listOf(
        "1. Understanding the topic" to "Begin by connecting the topic, ${lesson.topic}, to things learners already know. In ${lesson.subject}, new ideas become easier when a learner can describe them in ordinary language before using formal terms. Read the explanation slowly, pause after each important sentence and ask what it means. The purpose is not simply to memorise a definition. It is to understand why the idea matters, recognise it in a new situation and explain it clearly to another person.\n\n$core",
        "2. Important ideas and vocabulary" to "Pay attention to the key words used in this topic. Explain each important word without copying a sentence from the page. Make a vocabulary list in an exercise book. Write the word, its meaning and one original example. Where two words seem similar, explain the difference between them. When a new term appears in a question, read the whole sentence and use the surrounding information to understand what is being asked. Return to the definitions during revision and improve them as understanding grows.",
        "3. A worked example explained carefully" to "Study this example: $example. First identify the information that is already known. Next decide what idea or rule connects that information to the answer. Work through the example one stage at a time rather than jumping straight to the result. Say what you are doing and why. After reaching an answer, check whether it makes sense and whether the original question has been answered. Then create a similar example using different names, numbers or objects. If the new example is difficult, compare it with the original and identify the step that needs more practice.",
        "4. Everyday applications" to "Learning becomes meaningful when a learner recognises an idea outside the classroom. Look for examples at home, at school and in the local community. Discuss how the topic might help someone solve a problem, make a careful decision, communicate information or understand the environment. Give an example from Tanzania or from familiar surroundings. Ask: What do you notice? What evidence supports your answer? Would the same idea work in a different situation? These questions develop understanding instead of encouraging memorisation alone.",
        "5. Guided and independent practice" to "$activity Complete the activity in an organised way. Read every instruction before beginning, gather the materials that are needed and write answers in complete sentences where appropriate. If the task involves a calculation, show the working. If it involves observation, record what was actually seen rather than guessing. If it involves writing, organise ideas in a clear order and check spelling and punctuation. After the first attempt, review the work and correct mistakes. Explain what changed and why.",
        "6. Common mistakes and improvement" to "A common learning mistake is to read quickly and assume that recognising a sentence means understanding it. Another is to memorise an example without learning how to solve a different question. Avoid these habits by closing the book and explaining the main idea from memory, then reopening it to check what was missed. Read questions carefully, underline important information and make sure the answer matches the instruction. When an answer is incorrect, identify the step that needs attention, revisit it, study another example and try a fresh question.",
        "7. Discussion and revision" to "Discuss the topic with a classmate, parent or teacher. One learner can explain the idea while the other asks questions, then change roles. Make a concept map that links this topic to earlier lessons. Write three questions of your own: one that checks a basic fact, one that asks for an explanation and one that asks the learner to apply the idea in a new situation. At the end of the week, revisit the notes and answer those questions without looking at the page. Regular revision helps knowledge remain available for future lessons."
    )
}

@Composable private fun Header(title:String, subtitle:String) {
    Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
        Text(title,fontSize=26.sp,fontWeight=FontWeight.ExtraBold,color=Ink)
        Text(subtitle,color=Color(0xFF777995),fontSize=13.sp)
    }
}
@Composable private fun Panel(content:@Composable ColumnScope.()->Unit) {
    Card(shape=RoundedCornerShape(20.dp),modifier=Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content) }
}
@Composable private fun HomeScreen(name:String,mode:String,completed:Int,points:Int,onTimetable:()->Unit,onLessons:()->Unit,modifier:Modifier) {
    LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        item { Header("Little Scholar ✨","A brighter way to learn • Class Four") }
        item {
            Card(shape=RoundedCornerShape(24.dp),colors=CardDefaults.cardColors(containerColor=Color.Transparent)) {
                Column(Modifier.background(Brush.linearGradient(listOf(Purple,Sky))).fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("WELCOME, $name!",color=Color.White.copy(alpha=.85f),fontWeight=FontWeight.Bold,fontSize=12.sp)
                    Text("Small steps make big discoveries.",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)
                    Text("$mode mode • Learn at your own pace",color=Color.White)
                    Button(onClick=onLessons,colors=ButtonDefaults.buttonColors(containerColor=Color.White,contentColor=Purple)){Text("Open lessons")}
                }
            }
        }
        item { Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            MiniStat("Lessons",completed.toString(),Modifier.weight(1f));MiniStat("Points",points.toString(),Modifier.weight(1f));MiniStat("Subjects","7",Modifier.weight(1f))
        } }
        item { Panel {
            Text("Today's learning plan",fontWeight=FontWeight.Bold,fontSize=18.sp)
            Text("📖 Reading Academy  •  Read aloud, learn vocabulary and answer questions")
            Text("✏️ Main subject  •  Explore a topic, practise and review")
            OutlinedButton(onClick=onTimetable,modifier=Modifier.fillMaxWidth()){Text("View weekly timetable")}
        } }
        item { Panel {
            Text("Learning tip",fontWeight=FontWeight.Bold)
            Text("Read the lesson, explain it in your own words, then try the practice questions. Take short breaks when you need them.")
        } }
    }
}
@Composable private fun MiniStat(label:String,value:String,modifier:Modifier=Modifier) {
    Card(modifier,shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(13.dp)){Text(value,fontSize=23.sp,fontWeight=FontWeight.ExtraBold,color=Purple);Text(label,fontSize=11.sp,color=Color.Gray)}}
}
@Composable private fun LessonsScreen(search:String,onSearch:(String)->Unit,bookmarks:Set<String>,onOpen:(Lesson)->Unit,modifier:Modifier) {
    LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        item { Header("Lessons & Reading","Open a subject to see the full teaching notes") }
        item { OutlinedTextField(search,onSearch,modifier=Modifier.fillMaxWidth(),label={Text("Search subjects or topics")},leadingIcon={Icon(Icons.Default.Search,null)},singleLine=true) }
        items(lessonData.filter { it.subject.contains(search,true)||it.topic.contains(search,true)||it.day.contains(search,true) }) { lesson ->
            Card(Modifier.fillMaxWidth().clickable{onOpen(lesson)},shape=RoundedCornerShape(18.dp)) {
                Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                        Text(lesson.day.uppercase(),fontSize=10.sp,color=Purple,fontWeight=FontWeight.Bold)
                        Text(lesson.subject,fontWeight=FontWeight.Bold,fontSize=17.sp)
                        Text(lesson.topic,fontSize=13.sp,color=Color.Gray)
                    }
                    if(bookmarks.contains(lesson.topic)) Icon(Icons.Default.Bookmark,tint=Purple,contentDescription="Bookmarked")
                    Icon(Icons.Default.ChevronRight,tint=Purple,contentDescription="Open lesson")
                }
            }
        }
        item { Text("Reading Academy: practise reading a passage, pronunciation, vocabulary and comprehension during every reading session.",fontSize=12.sp,color=Color.Gray) }
    }
}
@Composable private fun LessonDetail(lesson:Lesson,isBookmarked:Boolean,onBookmark:()->Unit,onComplete:()->Unit,modifier:Modifier) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(13.dp)) {
        Header(lesson.subject,lesson.topic)
        Panel { Text("LEARNING OBJECTIVES",fontWeight=FontWeight.Bold,color=Purple);Text("By the end of this lesson, the learner should explain the key ideas, use the examples and complete the activities independently.") }
        Panel {
            Text("TEACHER NOTES & EXPLANATION",fontWeight=FontWeight.Bold,color=Purple)
            Text(lesson.notes,lineHeight=22.sp)
            expandedLessonNotes(lesson).forEach { section ->
                Spacer(Modifier.height(5.dp))
                Text(section.first,fontWeight=FontWeight.Bold,color=Purple,fontSize=15.sp)
                Text(section.second,lineHeight=22.sp)
            }
        }
        Panel { Text("WORKED EXAMPLE",fontWeight=FontWeight.Bold,color=Purple);Text(lesson.example,lineHeight=22.sp) }
        Panel { Text("CLASS ACTIVITY",fontWeight=FontWeight.Bold,color=Purple);Text(lesson.activity,lineHeight=22.sp) }
        Panel { Text("PRACTICE & HOMEWORK",fontWeight=FontWeight.Bold,color=Purple);Text(lesson.questions,lineHeight=22.sp);Text("Ask the learner to explain each answer. Review mistakes together and practise again.",fontSize=12.sp,color=Color.Gray) }
        OutlinedButton(onClick=onBookmark,modifier=Modifier.fillMaxWidth()) { Icon(if(isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,null);Spacer(Modifier.width(8.dp));Text(if(isBookmarked)"Remove bookmark" else "Bookmark lesson") }
        Button(onClick=onComplete,modifier=Modifier.fillMaxWidth()) { Icon(Icons.Default.CheckCircle,null);Spacer(Modifier.width(8.dp));Text("Complete lesson • earn 10 points") }
    }
}
@Composable private fun ExamsScreen(index:Int,answer:Int,score:Int,finished:Boolean,onAnswer:(Int)->Unit,onNext:()->Unit,onRestart:()->Unit,modifier:Modifier) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Header("Examination Centre","Short practice assessment • instant marking")
        if(finished) Panel {
            Text("Assessment complete!",fontSize=21.sp,fontWeight=FontWeight.Bold,color=Purple)
            Text("Your score: $score / ${quizQuestions.size}")
            Text("Review the explanations and try again to improve your understanding.")
            Button(onClick=onRestart,modifier=Modifier.fillMaxWidth()){Text("Retake assessment")}
        } else {
            Text("Question ${index+1} of ${quizQuestions.size}",fontWeight=FontWeight.Bold,color=Purple)
            LinearProgressIndicator(progress={(index+1).toFloat()/quizQuestions.size},modifier=Modifier.fillMaxWidth())
            Panel {
                Text(quizQuestions[index].question,fontWeight=FontWeight.Bold,fontSize=18.sp)
                quizQuestions[index].choices.forEachIndexed { i,choice ->
                    Row(Modifier.fillMaxWidth().clickable{onAnswer(i)}.padding(vertical=5.dp),verticalAlignment=Alignment.CenterVertically) {
                        RadioButton(selected=answer==i,onClick={onAnswer(i)})
                        Text(choice)
                    }
                }
                if(answer>=0) Text(if(answer==quizQuestions[index].answer) "Correct! ${quizQuestions[index].explanation}" else "Try thinking about it again. ${quizQuestions[index].explanation}",color=if(answer==quizQuestions[index].answer) Color(0xFF248653) else Color(0xFF9A6530),fontSize=13.sp)
                Button(onClick=onNext,enabled=answer>=0,modifier=Modifier.fillMaxWidth()){Text(if(index==quizQuestions.lastIndex)"Finish assessment" else "Next question")}
            }
        }
        Panel { Text("Exam modes",fontWeight=FontWeight.Bold);Text("Practice quizzes • Weekly review • Monthly tests • End-of-term revision. This starter question bank can be expanded by the teacher in Content Management.") }
    }
}
@Composable private fun ProgressScreen(completed:Int,best:Int,points:Int,note:String,onNote:(String)->Unit,modifier:Modifier) {
    LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(13.dp)) {
        item { Header("Parent Dashboard & Progress","Celebrate effort and identify what needs practice") }
        item { Row(horizontalArrangement=Arrangement.spacedBy(9.dp)){MiniStat("Lessons done",completed.toString(),Modifier.weight(1f));MiniStat("Best quiz", "${best}/${quizQuestions.size}",Modifier.weight(1f));MiniStat("Points",points.toString(),Modifier.weight(1f))} }
        item { Panel {
            Text("Learning overview",fontWeight=FontWeight.Bold,fontSize=18.sp)
            Text("Completed lessons: $completed")
            Text("Assessment best score: $best / ${quizQuestions.size}")
            Text("Achievements earned: ${if(points>=100) "3" else if(points>=30) "2" else if(points>=10) "1" else "0"}")
            Text("Use quiz results and lesson observations to decide which topics need another explanation.")
        } }
        item { Panel {
            Text("Parent / teacher observations",fontWeight=FontWeight.Bold)
            OutlinedTextField(note,onNote,modifier=Modifier.fillMaxWidth(),minLines=3,label={Text("Record strengths, challenges and next steps")})
            Text("Saved on this device.",fontSize=11.sp,color=Color.Gray)
        } }
    }
}
@Composable private fun TimetableScreen(onOpen:(Lesson)->Unit,modifier:Modifier) {
    LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(11.dp)) {
        item { Header("Weekly Timetable","Select any day to open its full lesson") }
        items(lessonData) { lesson ->
            Card(Modifier.fillMaxWidth().clickable{onOpen(lesson)},shape=RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    Text(lesson.day,fontWeight=FontWeight.ExtraBold,color=Purple)
                    Text("4:00 PM  •  Reading Academy",fontSize=13.sp)
                    Text("6:00 PM  •  ${lesson.subject}",fontWeight=FontWeight.Bold)
                    Text(lesson.topic,fontSize=12.sp,color=Color.Gray)
                }
            }
        }
    }
}
@Composable private fun GamesScreen(onEarn:(Int)->Unit,modifier:Modifier) {
    var number by remember { mutableIntStateOf(2) }
    var answer by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("Solve the multiplication challenge.") }
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(13.dp)) {
        Header("Learning Games","Practise through small challenges")
        Panel {
            Text("Multiplication challenge",fontWeight=FontWeight.Bold,fontSize=18.sp)
            Text("$number × 4 = ?",fontSize=28.sp,fontWeight=FontWeight.ExtraBold,color=Purple)
            OutlinedTextField(answer,{answer=it},label={Text("Your answer")},singleLine=true)
            Button(onClick={
                if(answer.toIntOrNull()==number*4){feedback="Correct! You earned 5 points.";onEarn(5);number=if(number>=12)2 else number+1;answer=""}
                else feedback="Not quite. Try again using repeated addition."
            },modifier=Modifier.fillMaxWidth()){Text("Check answer")}
            Text(feedback,color=Purple)
        }
        Panel { Text("Spelling practice",fontWeight=FontWeight.Bold);Text("Say and spell: environment, community, responsible, beautiful. Ask a teacher to check each word.") }
        Panel { Text("Science explorer",fontWeight=FontWeight.Bold);Text("Look around you. Find one living thing and one non-living thing. Explain how you know the difference.") }
        Panel { Text("Vocabulary builder",fontWeight=FontWeight.Bold);Text("Choose a new word from today's reading, explain its meaning and use it in your own sentence.") }
    }
}
@Composable private fun RewardsScreen(points:Int,completed:Int,best:Int,modifier:Modifier) {
    LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(13.dp)) {
        item { Header("Rewards & Achievements","Progress is built one lesson at a time") }
        item { Panel { Text("⭐ $points learning points",fontSize=23.sp,fontWeight=FontWeight.ExtraBold,color=Purple);Text("Complete lessons and learning challenges to collect points.") } }
        item { RewardCard("First Steps","Complete your first lesson",completed>=1) }
        item { RewardCard("Curious Learner","Complete 5 lessons",completed>=5) }
        item { RewardCard("Quiz Starter","Score at least 4 in a quiz",best>=4) }
        item { RewardCard("Learning Champion","Collect 100 points",points>=100) }
    }
}
@Composable private fun RewardCard(title:String,description:String,earned:Boolean) {
    Card(shape=RoundedCornerShape(18.dp)){Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically){
        Icon(if(earned)Icons.Default.EmojiEvents else Icons.Default.Lock,tint=if(earned)Purple else Color.LightGray,modifier=Modifier.size(30.dp),contentDescription=null)
        Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(title,fontWeight=FontWeight.Bold);Text(description,fontSize=12.sp,color=Color.Gray)}
        Text(if(earned)"Earned" else "Locked",fontSize=11.sp,color=if(earned)Purple else Color.Gray)
    }}
}
@Composable private fun SettingsScreen(mode:String,onMode:(String)->Unit,name:String,onName:(String)->Unit,topic:String,onTopic:(String)->Unit,modifier:Modifier) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(13.dp)) {
        Header("Settings & Content Manager","Manage the learner profile and learning material")
        Panel {
            Text("Learning mode",fontWeight=FontWeight.Bold)
            Text("Teacher mode gives access to notes and content tools. Student mode focuses on learning and practice.",fontSize=12.sp,color=Color.Gray)
            Row(verticalAlignment=Alignment.CenterVertically){FilterChip(selected=mode=="Teacher",onClick={onMode("Teacher")},label={Text("Teacher")});Spacer(Modifier.width(8.dp));FilterChip(selected=mode=="Student",onClick={onMode("Student")},label={Text("Student")})}
        }
        Panel {
            Text("Learner profile",fontWeight=FontWeight.Bold)
            OutlinedTextField(name,onName,modifier=Modifier.fillMaxWidth(),label={Text("Learner name")},singleLine=true)
        }
        Panel {
            Text("Content Management",fontWeight=FontWeight.Bold)
            Text("Add a topic reminder or custom teaching note. The built-in subject lessons remain available offline.",fontSize=12.sp,color=Color.Gray)
            OutlinedTextField(topic,onTopic,modifier=Modifier.fillMaxWidth(),minLines=3,label={Text("New topic / teacher content note")})
            Text("Custom content is saved on this device.",fontSize=11.sp,color=Color.Gray)
        }
        Panel {
            Text("App information",fontWeight=FontWeight.Bold)
            Text("Little Scholar • Season Two • Version 2.0.0")
            Text("Offline-first learning. Progress, profile, bookmarks and teacher notes are stored locally on this device.",fontSize=12.sp,color=Color.Gray)
        }
    }
}
