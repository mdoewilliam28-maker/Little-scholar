package tz.littlescholar

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.speech.tts.TextToSpeech
import java.util.Locale
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.IOException
import kotlin.random.Random

private data class HubQuestion(val topic:String,val prompt:String,val choices:List<String>,val answer:Int,val explanation:String)
private fun newHubQuestion(level:Int):HubQuestion {
    val a=Random.nextInt(2,12+level*3); val b=Random.nextInt(2,10+level*2); val answer=a*b
    val raw=listOf(answer,answer+2,answer-3,answer+5).shuffled()
    return HubQuestion("Multiplication","What is "+a+" × "+b+"?",raw.map{it.toString()},raw.indexOf(answer),"Multiply "+a+" by "+b+". The product is "+answer+".")
}
private fun solveArithmetic(raw:String):String {
    val s=raw.replace("×","*").replace("÷","/").replace(" ","")
    val m=Regex("^(-?\\d+(?:\\.\\d+)?)([+*/-])(-?\\d+(?:\\.\\d+)?)$").matchEntire(s)
        ?: return "This starter solver handles one-step sums such as 24 × 3 or 90 ÷ 5. Check the recognised text and try again."
    val a=m.groupValues[1].toDouble(); val op=m.groupValues[2]; val b=m.groupValues[3].toDouble()
    if(op=="/" && b==0.0) return "Division by zero is not defined. Check the question."
    val value=when(op){"+"->a+b;"-"->a-b;"*"->a*b;else->a/b}
    val result=if(value%1.0==0.0)value.toLong().toString() else value.toString()
    return "Worked answer: "+s+" = "+result+". Identify the operation, calculate, then check your result."
}
private fun writeLearningPdf(context:Context,uri:Uri,lessons:Int,points:Int,best:Int) {
    val pdf=PdfDocument()
    val page=pdf.startPage(PdfDocument.PageInfo.Builder(595,842,1).create())
    val heading=Paint().apply{textSize=19f;isFakeBoldText=true;color=android.graphics.Color.rgb(42,42,85)}
    val body=Paint().apply{textSize=13f;color=android.graphics.Color.DKGRAY}
    page.canvas.drawText("Little Scholar — Learning Report",40f,60f,heading)
    page.canvas.drawText("Private learning summary generated on this device",40f,88f,body)
    page.canvas.drawText("Lessons completed: "+lessons,40f,145f,body)
    page.canvas.drawText("Learning points: "+points,40f,175f,body)
    page.canvas.drawText("Best quiz score: "+best+" / 6",40f,205f,body)
    page.canvas.drawText("Suggested next steps",40f,260f,heading)
    page.canvas.drawText("• Revisit topics that were difficult.",40f,292f,body)
    page.canvas.drawText("• Practise a short set of questions regularly.",40f,320f,body)
    page.canvas.drawText("• Explain new ideas in your own words.",40f,348f,body)
    page.canvas.drawText("This is an app activity summary, not an official school record.",40f,410f,body)
    pdf.finishPage(page)
    context.contentResolver.openOutputStream(uri)?.use{pdf.writeTo(it)}?:throw IOException("Could not write PDF")
    pdf.close()
}

@Composable
fun LearningHubScreen(completed:Int,points:Int,bestScore:Int,onEarn:(Int)->Unit,onPracticeResult:(String,Boolean)->Unit) {
    val context=LocalContext.current
    var feature by remember{mutableStateOf("menu")}
    var question by remember{mutableStateOf(newHubQuestion(1))}
    var selected by remember{mutableIntStateOf(-1)}
    var checked by remember{mutableStateOf(false)}
    var level by remember{mutableIntStateOf(context.getSharedPreferences("little_scholar",0).getInt("difficulty_Multiplication",1).coerceIn(1,5))}
    var tutorQuestion by remember{mutableStateOf("")}
    var tutorAnswer by remember{mutableStateOf("")}
    var temperature by remember{mutableFloatStateOf(20f)}
    var circuit by remember{mutableStateOf(false)}
    var scanText by remember{mutableStateOf("")}
    var scanResult by remember{mutableStateOf("")}
    var scanStatus by remember{mutableStateOf("Choose a worksheet photo, then review the recognised text.")}
    var kitoOutfit by remember{mutableIntStateOf(context.getSharedPreferences("little_scholar",0).getInt("kito_outfit",0).coerceIn(0,3))}
    var kitoMessage by remember{mutableStateOf("Hi! I'm Kito. What shall we learn today?")}
    var kitoSpeaking by remember{mutableStateOf(false)}
    val outfits = listOf("Classic black & gold","Ocean blue","Explorer green","Royal purple")
    val outfitColors = listOf(Color(0xFF171B2E),Color(0xFF125A9C),Color(0xFF176B50),Color(0xFF583B91))
    val tts = remember { TextToSpeech(context) { } }
    DisposableEffect(tts) {
        tts.language = Locale.UK
        tts.setOnUtteranceProgressListener(object: android.speech.tts.UtteranceProgressListener() {
            override fun onStart(id:String?) { kitoSpeaking=true }
            override fun onDone(id:String?) { kitoSpeaking=false }
            override fun onError(id:String?) { kitoSpeaking=false }
        })
        onDispose { tts.stop(); tts.shutdown() }
    }
    fun kitoTalk(message:String) {
        kitoMessage=message
        tts.speak(message,TextToSpeech.QUEUE_FLUSH,null,"kito-"+System.currentTimeMillis())
    }
    val imagePicker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri:Uri? ->
        if(uri!=null){
            scanStatus="Reading image…"
            try{
                val image=InputImage.fromFilePath(context,uri)
                TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).process(image)
                    .addOnSuccessListener{result->scanText=result.text;scanStatus=if(result.text.isBlank())"No readable text found. Try a clearer image." else "Text extracted. Edit it before solving."}
                    .addOnFailureListener{scanStatus="Could not read this image. You can type the question instead."}
            }catch(_:Exception){scanStatus="Could not open image. Try another one."}
        }
    }
    val pdfPicker=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")){uri:Uri? ->
        if(uri!=null)try{writeLearningPdf(context,uri,completed,points,bestScore)}catch(_:Exception){}
    }
    Column(Modifier.fillMaxSize().padding(16.dp)){
        if(feature!="menu"){
            Row(verticalAlignment=Alignment.CenterVertically){
                IconButton(onClick={feature="menu"}){Icon(Icons.Default.ArrowBack,contentDescription="Back")}
                Text(when(feature){"tutor"->"AI Personal Tutor";"mascot"->"Scholar Mascot";"arena"->"Quiz Arena";"lab"->"Virtual Laboratory";"tanzania"->"Explore Tanzania";"scan"->"Scan and Solve";"passport"->"Scholar Passport";else->"Parent PDF Reports"},fontSize=19.sp,fontWeight=FontWeight.Bold,color=Color(0xFF20234A))
            }
        }
        when(feature){
            "menu"->LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)){
                item{Text("Discover & Learn",fontSize=26.sp,fontWeight=FontWeight.ExtraBold,color=Color(0xFF20234A));Text("New tools for curious learners",color=Color.Gray)}
                item{HubFeatureCard("AI Personal Tutor","Guided explanations and hints","🧠"){feature="tutor"}}
                item{HubFeatureCard("Scholar Mascot","Meet Kito, your learning companion","🦉"){feature="mascot"}}
                item{HubFeatureCard("Quiz Arena","Adaptive practice challenges","🏆"){feature="arena"}}
                item{HubFeatureCard("Virtual Laboratory","Explore science through safe simulations","🔬"){feature="lab"}}
                item{HubFeatureCard("Explore Tanzania","Geography, places and heritage","🇹🇿"){feature="tanzania"}}
                item{HubFeatureCard("Scan and Solve","Read a worksheet photo and solve a calculation","📷"){feature="scan"}}
                item{HubFeatureCard("Scholar Passport","Track your learning milestones","🎖️"){feature="passport"}}
                item{HubFeatureCard("Parent PDF Reports","Export a learning summary","📄"){feature="report"}}
            }
            "tutor"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
                Text("This first version provides an offline guided tutor. Live AI explanations will be connected through a protected service in a later update.",color=Color.Gray)
                OutlinedTextField(tutorQuestion,{tutorQuestion=it},modifier=Modifier.fillMaxWidth(),label={Text("What would you like help understanding?")},minLines=2)
                Button(onClick={tutorAnswer=if(tutorQuestion.isBlank())"Enter a topic or question first." else "Let's work step by step. First, identify the key words. Next, decide what the question asks you to find. Then choose a rule or example from your lesson. Try the first step and check it. Your topic: "+tutorQuestion},modifier=Modifier.fillMaxWidth()){Text("Get guided help")}
                if(tutorAnswer.isNotBlank())HubPanel {Text("Kito's learning guide",fontWeight=FontWeight.Bold,color=Color(0xFF7565D8));Text(tutorAnswer)}
            }
            "mascot"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(13.dp)){
                Text("Your AI learning companion",fontSize=21.sp,fontWeight=FontWeight.ExtraBold,color=Color(0xFF20234A))
                KitoCharacter(outfitColors[kitoOutfit],kitoSpeaking)
                Text("Kito",fontSize=27.sp,fontWeight=FontWeight.ExtraBold,color=Color(0xFF20234A))
                HubPanel { Text(kitoMessage,textAlign=TextAlign.Center,fontSize=16.sp) }
                Text("Choose Kito's outfit",fontWeight=FontWeight.Bold)
                Row(horizontalArrangement=Arrangement.spacedBy(6.dp),modifier=Modifier.fillMaxWidth()){
                    outfits.forEachIndexed { i,name -> FilterChip(selected=kitoOutfit==i,onClick={kitoOutfit=i;context.getSharedPreferences("little_scholar",0).edit().putInt("kito_outfit",i).apply()},label={Text(listOf("Classic","Ocean","Explorer","Royal")[i],fontSize=11.sp)}) }
                }
                Button(onClick={kitoTalk("Hello! I'm Kito, your learning companion. I'm ready to explore, practise and discover with you.")},modifier=Modifier.fillMaxWidth()){Text("Kito, say hello")}
                OutlinedButton(onClick={kitoTalk(if(completed>=5)"Excellent progress! You've completed \${completed} lessons. Keep being curious and take one topic at a time." else "Every new idea starts with curiosity. Let's open a lesson and learn something new.")},modifier=Modifier.fillMaxWidth()){Text("Give me motivation")}
                OutlinedButton(onClick={kitoTalk("Here is a smart study tip. Read the question carefully, underline the important information, try one step, and check your answer.")},modifier=Modifier.fillMaxWidth()){Text("Give me a study tip")}
                Text("Kito is a stylised 3D-look character with idle movement, a waving arm, outfit colours and a speaking-mouth animation. Voice uses Android text-to-speech; live AI conversation and a true real-time 3D model are not included yet.",fontSize=11.sp,color=Color.Gray,textAlign=TextAlign.Center)
            }
            "arena"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
                Text("Offline Quiz Arena",fontSize=22.sp,fontWeight=FontWeight.Bold)
                Text("Adaptive practice level "+level+". Each round generates a fresh multiplication question.",color=Color.Gray)
                HubPanel {
                    Text(question.prompt,fontSize=20.sp,fontWeight=FontWeight.Bold)
                    question.choices.forEachIndexed{i,choice->Row(Modifier.fillMaxWidth().clickable(enabled=!checked){selected=i}.padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically){RadioButton(selected=selected==i,onClick={selected=i},enabled=!checked);Text(choice)}}
                    if(checked)Text(if(selected==question.answer)"Correct. "+question.explanation else "Not quite. "+question.explanation,color=if(selected==question.answer)Color(0xFF248653)else Color(0xFF9A6530))
                    Button(onClick={
                        if(!checked&&selected>=0){checked=true;val ok=selected==question.answer;onPracticeResult(question.topic,ok);level=if(ok)(level+1).coerceAtMost(5)else(level-1).coerceAtLeast(1)}
                        else if(checked){question=newHubQuestion(level);selected=-1;checked=false}
                    },enabled=selected>=0,modifier=Modifier.fillMaxWidth()){Text(if(checked)"Next challenge"else"Check answer")}
                }
            }
            "lab"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(13.dp)){
                Text("Simulation: heating water",fontSize=21.sp,fontWeight=FontWeight.Bold)
                Text("Move the control to explore a simplified digital model, not a real experiment.",color=Color.Gray)
                Text("Temperature: "+temperature.toInt()+" °C",fontSize=18.sp,fontWeight=FontWeight.Bold)
                Slider(value=temperature,onValueChange={temperature=it},valueRange=0f..110f)
                Text(if(temperature<0f)"Below freezing"else if(temperature<100f)"In this simplified model, water is liquid above 0 °C."else"At around 100 °C at sea level, water boils.")
                Divider()
                Text("Simple circuit model",fontSize=19.sp,fontWeight=FontWeight.Bold)
                Row(verticalAlignment=Alignment.CenterVertically){Switch(circuit,{circuit=it});Spacer(Modifier.width(8.dp));Text(if(circuit)"Circuit closed: model lamp is on."else"Circuit open: model lamp is off.")}
                Text("Do not build electrical circuits without a qualified adult.",fontSize=12.sp,color=Color.Gray)
            }
            "tanzania"->LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)){
                item{Text("Explore Tanzania",fontSize=22.sp,fontWeight=FontWeight.Bold);Text("A starter collection of country-learning notes.",color=Color.Gray)}
                item{HubPanel {Text("Dodoma",fontWeight=FontWeight.Bold,color=Color(0xFF7565D8));Text("Dodoma is Tanzania's capital city.")}}
                item{HubPanel {Text("Mount Kilimanjaro",fontWeight=FontWeight.Bold,color=Color(0xFF7565D8));Text("Kilimanjaro, in north-eastern Tanzania, is Africa's highest mountain.")}}
                item{HubPanel {Text("Lake Victoria",fontWeight=FontWeight.Bold,color=Color(0xFF7565D8));Text("Lake Victoria is shared by Tanzania, Uganda and Kenya and is Africa's largest lake by surface area.")}}
                item{HubPanel {Text("Indian Ocean",fontWeight=FontWeight.Bold,color=Color(0xFF7565D8));Text("Tanzania has an Indian Ocean coastline, with islands including Zanzibar, Pemba and Mafia.")}}
                item{Text("This starter set will be expanded and curriculum-reviewed.",fontSize=12.sp,color=Color.Gray)}
            }
            "scan"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
                Text("Choose a worksheet image. Text recognition runs on the device. Review the extracted text before solving.",color=Color.Gray)
                OutlinedButton(onClick={imagePicker.launch("image/*")},modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.CameraAlt,null);Spacer(Modifier.width(8.dp));Text("Choose worksheet image")}
                Text(scanStatus,fontSize=12.sp,color=Color.Gray)
                OutlinedTextField(scanText,{scanText=it},modifier=Modifier.fillMaxWidth(),label={Text("Recognised question — edit if needed")},minLines=4)
                Button(onClick={scanResult=solveArithmetic(scanText)},modifier=Modifier.fillMaxWidth()){Text("Explain calculation")}
                if(scanResult.isNotBlank())HubPanel {Text(scanResult)}
                Text("The first solver supports one-step arithmetic expressions. More question types need accuracy testing.",fontSize=12.sp,color=Color.Gray)
            }
            "passport"->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
                Text("Your Scholar Passport",fontSize=22.sp,fontWeight=FontWeight.Bold)
                Text("A private record of milestones stored on this device.",color=Color.Gray)
                HubPanel {Text("Lessons completed: "+completed);Text("Learning points: "+points);Text("Best quiz result: "+bestScore+" / 6")}
                HubRewardCard("First Steps","Complete your first lesson",completed>=1)
                HubRewardCard("Curious Learner","Complete 5 lessons",completed>=5)
                HubRewardCard("Quiz Starter","Score at least 4 in a quiz",bestScore>=4)
                HubRewardCard("Learning Champion","Collect 100 points",points>=100)
                Text("These are app milestones, not official school or NECTA certificates.",fontSize=12.sp,color=Color.Gray)
            }
            "report"->Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(12.dp)){
                Text("Parent learning report",fontSize=22.sp,fontWeight=FontWeight.Bold)
                Text("Create a PDF summary using learning data stored on this device.",color=Color.Gray)
                HubPanel {Text("Lessons completed: "+completed);Text("Learning points: "+points);Text("Best quiz score: "+bestScore+" / 6")}
                Button(onClick={pdfPicker.launch("Little-Scholar-Parent-Report.pdf")},modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.Download,null);Spacer(Modifier.width(8.dp));Text("Export PDF report")}
                Text("Share the report only with a parent, guardian or teacher you trust.",fontSize=12.sp,color=Color.Gray)
            }
        }
    }
}

@Composable private fun HubFeatureCard(title:String,description:String,emoji:String,onClick:()->Unit){
    Card(Modifier.fillMaxWidth().clickable(onClick=onClick),shape=RoundedCornerShape(18.dp)){
        Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically){
            Text(emoji,fontSize=30.sp);Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){Text(title,fontWeight=FontWeight.Bold,fontSize=16.sp);Text(description,fontSize=12.sp,color=Color.Gray)}
            Text("›",fontSize=27.sp,color=Color(0xFF7565D8))
        }
    }
}

@Composable private fun HubPanel(content:@Composable ColumnScope.()->Unit){
    Card(shape=RoundedCornerShape(18.dp),modifier=Modifier.fillMaxWidth()){
        Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(8.dp),content=content)
    }
}
@Composable private fun HubRewardCard(title:String,description:String,earned:Boolean){
    Card(shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth()){
        Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){
            Text(if(earned)"🏅" else "🔒",fontSize=24.sp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)){Text(title,fontWeight=FontWeight.Bold);Text(description,fontSize=12.sp,color=Color.Gray)}
            Text(if(earned)"Earned" else "Locked",fontSize=11.sp,color=if(earned)Color(0xFF7565D8) else Color.Gray)
        }
    }
}

@Composable internal fun KitoCharacter(outfit:Color,speaking:Boolean){
    val transition= rememberInfiniteTransition(label="kito-idle")
    val bob by transition.animateFloat(0f,5f,infiniteRepeatable(tween(1400,easing=EaseInOutSine),RepeatMode.Reverse),label="bob")
    val wave by transition.animateFloat(-7f,7f,infiniteRepeatable(tween(650,easing=EaseInOutSine),RepeatMode.Reverse),label="wave")
    val mouthHeight by animateDpAsState(if(speaking)13.dp else 4.dp,label="mouth")
    val skin=Color(0xFF9B5B3B)
    val hair=Color(0xFF211914)
    val gold=Color(0xFFFFD15A)
    Box(Modifier.fillMaxWidth().height(290.dp),contentAlignment=Alignment.Center){
        Box(Modifier.align(Alignment.BottomCenter).padding(bottom=8.dp).width(190.dp).height(22.dp).clip(RoundedCornerShape(50)).background(Color(0x22000000)))
        Box(Modifier.offset(y=(-bob).dp).width(230.dp).height(275.dp),contentAlignment=Alignment.BottomCenter){
            // Backpack and shoulders
            Row(Modifier.align(Alignment.BottomCenter).padding(bottom=3.dp),horizontalArrangement=Arrangement.spacedBy(100.dp)){
                Box(Modifier.width(40.dp).height(118.dp).shadow(8.dp,RoundedCornerShape(22.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF222B43),Color(0xFF59627B))),RoundedCornerShape(22.dp)))
            }
            // Torso and hood
            Box(Modifier.align(Alignment.BottomCenter).padding(bottom=0.dp).width(174.dp).height(142.dp).shadow(15.dp,RoundedCornerShape(topStart=58.dp,topEnd=58.dp,bottomStart=24.dp,bottomEnd=24.dp)).background(Brush.linearGradient(listOf(outfit.copy(red=(outfit.red*.75f).coerceIn(0f,1f)),outfit,Color(0xFF080D1B))),RoundedCornerShape(topStart=58.dp,topEnd=58.dp,bottomStart=24.dp,bottomEnd=24.dp)))
            // Neck
            Box(Modifier.align(Alignment.BottomCenter).padding(bottom=117.dp).width(43.dp).height(45.dp).background(Brush.horizontalGradient(listOf(Color(0xFF75402F),skin,Color(0xFF6B382C))),RoundedCornerShape(12.dp)))
            // Head with ears and soft highlight
            Row(Modifier.align(Alignment.TopCenter).padding(top=18.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(0.dp)){
                Box(Modifier.size(24.dp,34.dp).shadow(3.dp,CircleShape).background(skin,CircleShape))
                Box(Modifier.size(112.dp,126.dp).shadow(14.dp,RoundedCornerShape(48.dp)).background(Brush.linearGradient(listOf(Color(0xFFC17B53),skin,Color(0xFF713D2D))),RoundedCornerShape(48.dp)),contentAlignment=Alignment.Center){
                    Column(Modifier.fillMaxWidth().padding(top=42.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)){
                        Row(horizontalArrangement=Arrangement.spacedBy(25.dp)){
                            KitoEye()
                            KitoEye()
                        }
                        Box(Modifier.width(24.dp).height(13.dp).clip(RoundedCornerShape(50)).background(Color(0x55713D2D)))
                        Box(Modifier.width(27.dp).height(mouthHeight).shadow(1.dp,CircleShape).clip(RoundedCornerShape(50)).background(Color(0xFF54231F)))
                    }
                    // Hair cap and curls
                    Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(47.dp).shadow(5.dp,RoundedCornerShape(topStart=50.dp,topEnd=50.dp,bottomStart=20.dp,bottomEnd=20.dp)).background(Brush.verticalGradient(listOf(Color(0xFF403027),hair)),RoundedCornerShape(topStart=50.dp,topEnd=50.dp,bottomStart=20.dp,bottomEnd=20.dp)))
                }
                Box(Modifier.size(24.dp,34.dp).shadow(3.dp,CircleShape).background(skin,CircleShape))
            }
            // Raised welcoming arm
            Box(Modifier.align(Alignment.CenterEnd).padding(end=1.dp).offset(y=(-8).dp).width(33.dp).height(105.dp).graphicsLayer { rotationZ=wave }.shadow(7.dp,RoundedCornerShape(22.dp)).background(Brush.horizontalGradient(listOf(skin,Color(0xFFB97850))),RoundedCornerShape(22.dp)))
            Box(Modifier.align(Alignment.CenterEnd).padding(end=0.dp).offset(x=4.dp,y=(-61).dp).size(38.dp).shadow(5.dp,CircleShape).background(Brush.radialGradient(listOf(Color(0xFFC9845B),skin)),CircleShape))
            // Outfit badge and gold drawstrings
            Text("✦",Modifier.align(Alignment.BottomCenter).padding(bottom=22.dp),color=gold,fontSize=25.sp)
            Row(Modifier.align(Alignment.BottomCenter).padding(bottom=54.dp),horizontalArrangement=Arrangement.spacedBy(38.dp)){
                Box(Modifier.width(3.dp).height(22.dp).clip(CircleShape).background(gold))
                Box(Modifier.width(3.dp).height(22.dp).clip(CircleShape).background(gold))
            }
        }
    }
}

@Composable
fun KitoCompanionOverlay(learnerName:String,completed:Int,points:Int,modifier:Modifier=Modifier) {
    val context=LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    var welcome by remember { mutableStateOf(true) }
    var question by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Hi $learnerName! I'm Kito. I can help you understand lessons, practise questions and celebrate your progress.") }
    var outfit by remember { mutableIntStateOf(context.getSharedPreferences("little_scholar",0).getInt("kito_outfit",0).coerceIn(0,3)) }
    val colors=listOf(Color(0xFF171B2E),Color(0xFF125A9C),Color(0xFF176B50),Color(0xFF583B91))
    val tts= remember { TextToSpeech(context) {} }
    DisposableEffect(tts) { onDispose { tts.stop(); tts.shutdown() } }
    val entrance by animateFloatAsState(if(welcome) 1f else 0f,animationSpec=tween(650),label="kitoEntrance")
    Box(modifier) {
        if(welcome) {
            Box(Modifier.fillMaxWidth().padding(start=12.dp,bottom=12.dp).graphicsLayer {
                alpha=entrance
                scaleX=.78f+.22f*entrance
                scaleY=.78f+.22f*entrance
                translationY=(1f-entrance)*100f
            },contentAlignment=Alignment.Center) {
                Card(shape=RoundedCornerShape(28.dp),colors=CardDefaults.cardColors(containerColor=Color.White),elevation=CardDefaults.cardElevation(16.dp)) {
                    Column(Modifier.padding(14.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Text("Kito is here!",fontSize=23.sp,fontWeight=FontWeight.ExtraBold,color=Color(0xFF20234A))
                        KitoCharacter(colors[outfit],false)
                        Text("Hello, $learnerName! Ready for today's discoveries? I'll stay with you while you learn.",textAlign=TextAlign.Center,color=Color(0xFF34364F))
                        Button(onClick={welcome=false;tts.speak("Hello $learnerName! I'm Kito. Let's learn something wonderful today.",TextToSpeech.QUEUE_FLUSH,null,"kito-welcome")},modifier=Modifier.fillMaxWidth()) { Text("Let's learn!") }
                        TextButton(onClick={welcome=false}) { Text("Continue to home") }
                    }
                }
            }
        } else {
            Column(horizontalAlignment=Alignment.End,verticalArrangement=Arrangement.spacedBy(8.dp)) {
                if(expanded) {
                    Card(Modifier.widthIn(max=310.dp).fillMaxWidth(),shape=RoundedCornerShape(22.dp),elevation=CardDefaults.cardElevation(12.dp),colors=CardDefaults.cardColors(containerColor=Color.White)) {
                        Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                            Row(verticalAlignment=Alignment.CenterVertically) {
                                Text("Kito • Learning companion",Modifier.weight(1f),fontWeight=FontWeight.Bold,color=Color(0xFF20234A))
                                TextButton(onClick={expanded=false}) { Text("Close") }
                            }
                            Text(message,color=Color(0xFF34364F),lineHeight=20.sp)
                            OutlinedTextField(question,{question=it},modifier=Modifier.fillMaxWidth(),label={Text("Ask Kito for help")},minLines=2)
                            Button(onClick={
                                val q=question.trim()
                                message=if(q.isBlank()) "Tell me what you are studying and I will help you break it into smaller steps." else "Let's explore: $q. First, tell me what you already know about this topic. Then we can identify the important words, look at an example and practise one step at a time. You have completed $completed lessons and collected $points points. Keep going steadily!"
                                tts.speak(message,TextToSpeech.QUEUE_FLUSH,null,"kito-reply")
                                question=""
                            },modifier=Modifier.fillMaxWidth()) { Text("Ask Kito") }
                            Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                                TextButton(onClick={message="Great effort, $learnerName! You have completed $completed lessons and earned $points points. Choose one small goal for your next study session.";tts.speak(message,TextToSpeech.QUEUE_FLUSH,null,"kito-motivate")}) { Text("Motivate me") }
                                TextButton(onClick={message="Study tip: read the whole question, underline the important information, try one step, and check whether your answer makes sense.";tts.speak(message,TextToSpeech.QUEUE_FLUSH,null,"kito-tip")}) { Text("Study tip") }
                            }
                            Text("Choose an outfit",fontWeight=FontWeight.Bold,fontSize=12.sp)
                            Row(horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                                listOf("Black","Blue","Green","Purple").forEachIndexed { i,label ->
                                    FilterChip(selected=outfit==i,onClick={outfit=i;context.getSharedPreferences("little_scholar",0).edit().putInt("kito_outfit",i).apply()},label={Text(label,fontSize=10.sp)})
                                }
                            }
                        }
                    }
                }
                FilledTonalButton(onClick={expanded=!expanded},shape=RoundedCornerShape(24.dp)) {
                    Text("🧑🏾‍🎓 Kito  ${if(expanded)"▲" else "•"}",fontWeight=FontWeight.Bold)
                }
            }
        }
    }
}

@Composable private fun KitoEye(){
    Box(Modifier.size(17.dp,22.dp).shadow(2.dp,CircleShape).background(Color(0xFF241A16),CircleShape),contentAlignment=Alignment.TopEnd){
        Box(Modifier.padding(4.dp).size(5.dp).background(Color.White,CircleShape))
    }
}
