package com.nihongo.study

import android.os.Bundle
import android.speech.tts.TextToSpeech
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale

private val Pink = Color(0xFFE66B91)
private val PalePink = Color(0xFFFFF0F5)
private val Ink = Color(0xFF583746)

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        setContent { JapaneseStudyApp { speak(it) } }
    }
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) tts?.language = Locale.JAPANESE
    }
    private fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nihongo")
    }
    override fun onDestroy() {
        tts?.stop(); tts?.shutdown()
        super.onDestroy()
    }
}

private data class Vocab(val jp: String, val kana: String, val reading: String, val meaning: String, val example: String)
private val vocab = listOf(
    Vocab("水", "みず", "mizu", "물", "水を飲みます。"),
    Vocab("猫", "ねこ", "neko", "고양이", "猫がいます。"),
    Vocab("学校", "がっこう", "gakkou", "학교", "学校へ行きます。"),
    Vocab("友達", "ともだち", "tomodachi", "친구", "友達と話します。"),
    Vocab("本", "ほん", "hon", "책", "本を読みます。"),
    Vocab("ありがとう", "ありがとう", "arigatou", "고마워요", "ありがとう！"),
    Vocab("食べる", "たべる", "taberu", "먹다", "ご飯を食べます。"),
    Vocab("今日", "きょう", "kyou", "오늘", "今日は暑いです。")
)
private data class Quiz(val question: String, val choices: List<String>, val answer: String, val note: String)
private val quizzes = listOf(
    Quiz("「こんにちは」의 뜻은?", listOf("안녕하세요", "감사합니다", "잘 자요", "죄송합니다"), "안녕하세요", "낮에 사용하는 기본 인사말이에요."),
    Quiz("「ねこ」의 뜻은?", listOf("강아지", "고양이", "토끼", "새"), "고양이", "ねこ는 고양이라는 뜻이에요."),
    Quiz("「ありがとう」의 뜻은?", listOf("미안해요", "안녕하세요", "고마워요", "잘 자요"), "고마워요", "감사를 표현하는 말이에요."),
    Quiz("「みず」의 뜻은?", listOf("불", "물", "바람", "산"), "물", "みず는 물이라는 뜻이에요."),
    Quiz("「がっこう」의 뜻은?", listOf("회사", "집", "학교", "역"), "학교", "がっこう는 학교예요."),
    Quiz("「おはようございます」의 뜻은?", listOf("안녕히 가세요", "좋은 아침입니다", "잘 자요", "실례합니다"), "좋은 아침입니다", "아침에 사용하는 정중한 인사예요."),
    Quiz("「先生」의 읽기는?", listOf("せんせい", "がくせい", "ともだち", "せいと"), "せんせい", "先生는 せんせい라고 읽어요."),
    Quiz("「いぬ」의 뜻은?", listOf("고양이", "개", "말", "새"), "개", "いぬ는 개라는 뜻이에요."),
    Quiz("「ありがとう」에 대한 자연스러운 대답은?", listOf("どういたしまして", "おやすみ", "さようなら", "いただきます"), "どういたしまして", "どういたしまして는 천만에요라는 뜻이에요."),
    Quiz("「わたし」의 뜻은?", listOf("당신", "우리", "나", "그 사람"), "나", "わたし는 나를 뜻하는 말이에요."),
    Quiz("「月曜日」의 뜻은?", listOf("화요일", "월요일", "수요일", "금요일"), "월요일", "月曜日는 월요일이에요."),
    Quiz("「いただきます」는 언제 말할까요?", listOf("식사하기 전", "잠들기 전", "헤어질 때", "아침에 만날 때"), "식사하기 전", "식사 전 감사의 표현으로 사용해요."),
    Quiz("「大きい」의 뜻은?", listOf("작다", "빠르다", "크다", "새롭다"), "크다", "大きい는 크다는 뜻이에요."),
    Quiz("「駅」의 읽기는?", listOf("いえ", "えき", "みせ", "まち"), "えき", "駅는 えき라고 읽어요.")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JapaneseStudyApp(speak: (String) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nihongo_progress", 0) }
    var page by remember { mutableStateOf("홈") }
    var points by remember { mutableIntStateOf(prefs.getInt("points", 0)) }
    var completed by remember { mutableStateOf(prefs.getStringSet("completed", emptySet())?.toSet() ?: emptySet()) }
    var cardIndex by remember { mutableIntStateOf(0) }
    var showMeaning by remember { mutableStateOf(false) }
    var quizIndex by remember { mutableIntStateOf(prefs.getInt("quizIndex", 0)) }
    var selected by remember { mutableStateOf("") }
    var graded by remember { mutableStateOf(false) }
    var correctCount by remember {
    mutableIntStateOf(prefs.getInt("correct", 0))
}

var streak by remember {
    mutableIntStateOf(prefs.getInt("streak", 0))
}
    var wrongAnswers by remember { mutableStateOf(prefs.getStringSet("wrongAnswers", emptySet())?.toSet() ?: emptySet()) }
    var kanaMode by remember { mutableStateOf("히라가나") }
    var grammarIndex by remember { mutableIntStateOf(0) }
    var conversationIndex by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(prefs.getInt("streak", 0)) }
    var lastDate by remember { mutableStateOf(prefs.getString("lastDate", "") ?: "") }

    fun complete(name: String) {
        if (name !in completed) {
            completed = completed + name
            points += 10
            prefs.edit().putStringSet("completed", completed).putInt("points", points).apply()
        }
    }
    fun checkIn() {
        val today = LocalDate.now().toString()
        if (lastDate != today) {
            streak = if (lastDate.isNotBlank() && runCatching {
                    ChronoUnit.DAYS.between(LocalDate.parse(lastDate), LocalDate.now()) == 1L
                }.getOrDefault(false)) streak + 1 else 1
            lastDate = today
            prefs.edit().putInt("streak", streak).putString("lastDate", today).apply()
        }
    }

    val hiragana = listOf(
        listOf("あ","い","う","え","お"), listOf("か","き","く","け","こ"),
        listOf("さ","し","す","せ","そ"), listOf("た","ち","つ","て","と"),
        listOf("な","に","ぬ","ね","の"), listOf("は","ひ","ふ","へ","ほ"),
        listOf("ま","み","む","め","も"), listOf("や","","ゆ","","よ"),
        listOf("ら","り","る","れ","ろ"), listOf("わ","","","","を"), listOf("ん","","","","")
    )
    val katakana = listOf(
        listOf("ア","イ","ウ","エ","オ"), listOf("カ","キ","ク","ケ","コ"),
        listOf("サ","シ","ス","セ","ソ"), listOf("タ","チ","ツ","テ","ト"),
        listOf("ナ","ニ","ヌ","ネ","ノ"), listOf("ハ","ヒ","フ","ヘ","ホ"),
        listOf("マ","ミ","ム","メ","モ"), listOf("ヤ","","ユ","","ヨ"),
        listOf("ラ","リ","ル","レ","ロ"), listOf("ワ","","","","ヲ"), listOf("ン","","","","")
    )
    val romajiRows = listOf("a","i","u","e","o")
    val grammar = listOf(
        Triple("は (wa)", "주제를 나타내는 조사", "わたしは がくせいです。\n저는 학생입니다."),
        Triple("です (desu)", "정중한 문장 끝 표현", "これは ほんです。\n이것은 책입니다."),
        Triple("を (o)", "동작의 대상을 나타내는 조사", "パンを たべます。\n빵을 먹습니다."),
        Triple("の (no)", "소유·소속을 나타내는 조사", "わたしの ほんです。\n저의 책입니다.")
    )
    val talks = listOf(
        Triple("식당에서 주문하기", "これをください。", "이것 주세요."),
        Triple("처음 만났을 때", "はじめまして。", "처음 뵙겠습니다."),
        Triple("길 물어보기", "駅はどこですか。", "역은 어디인가요?")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Column { Text("일본어 공부", fontWeight = FontWeight.Bold); Text("매일 조금씩, 일본어 레벨 업! 🌸", fontSize = 11.sp, color = Color.Gray) } },
                actions = { Text("Lv.${1 + points / 100}  ", color = Pink, fontWeight = FontWeight.Bold) }
            )
        },
        bottomBar = {
            NavigationBar {
                listOf("홈", "문자", "단어", "문법", "JLPT", "회화", "기록").forEach { item ->
                    NavigationBarItem(
                        selected = page == item,
                        onClick = { page = item },
                        icon = { Icon(
                            when(item) {
                                "홈" -> Icons.Default.Home
                                "문자" -> Icons.Default.Translate
                                "단어" -> Icons.Default.MenuBook
                                "문법" -> Icons.Default.Edit
                                "JLPT" -> Icons.Default.EmojiEvents
                                "회화" -> Icons.Default.Chat
                                else -> Icons.Default.BarChart
                            }, contentDescription = item
                        ) },
                        label = { Text(item, fontSize = 9.sp) }
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(Color(0xFFFFFBFC)).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when(page) {
                "홈" -> {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = PalePink), shape = RoundedCornerShape(22.dp)) {
                            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("今日もがんばろう！", color = Pink, fontWeight = FontWeight.Bold)
                                Text("こんにちは！", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                                Text("오늘의 일본어 공부를 시작해 볼까요?", color = Ink)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Stat("⭐ $points", "획득 포인트")
                                    Stat("🔥 $streak일", "연속 출석")
                                    Stat("📚 ${completed.size}/5", "완료 코스")
                                }
                            }
                        }
                    }
                    item { Text("오늘의 학습 코스", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                    items(listOf("문자", "단어", "문법", "JLPT", "회화")) { name ->
                        Card(Modifier.fillMaxWidth().clickable { page = name }) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(when(name) { "문자" -> "あ"; "단어" -> "📖"; "문법" -> "✏️"; "JLPT" -> "🏆"; else -> "💬" }, fontSize = 27.sp)
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("$name 학습", fontWeight = FontWeight.Bold)
                                    Text(when(name) { "문자" -> "히라가나와 가타카나"; "단어" -> "생활 일본어 단어 암기"; "문법" -> "기초 문장 만들기"; "JLPT" -> "N5 기초 실력 테스트"; else -> "상황별 일본어 표현" }, color = Color.Gray, fontSize = 12.sp)
                                }
                                Icon(Icons.Default.ChevronRight, null)
                            }
                        }
                    }
                }
                "문자" -> {
                    item { Text("히라가나 · 가타카나", fontSize = 21.sp, fontWeight = FontWeight.Bold) }
                    item {
                        SingleChoiceSegmentedButtonRow {
                            listOf("히라가나","가타카나").forEachIndexed { i, s ->
                                SegmentedButton(selected = kanaMode == s, onClick = { kanaMode = s }, shape = SegmentedButtonDefaults.itemShape(i, 2)) { Text(s) }
                            }
                        }
                    }
                    items(if (kanaMode == "히라가나") hiragana else katakana) { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEachIndexed { i, char ->
                                Card(Modifier.weight(1f).height(65.dp).clickable { if (char.isNotBlank()) speak(char) }, colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                        Text(char.ifBlank { " " }, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                        Text(romajiRows[i], fontSize = 10.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                    item { Button(onClick = { complete("문자") }, modifier = Modifier.fillMaxWidth()) { Text("문자 학습 완료 +10점") } }
                }
                "단어" -> {
                    item { Text("단어 카드", fontSize = 21.sp, fontWeight = FontWeight.Bold) }
                    item { Text("단어 ${cardIndex+1} / ${vocab.size}", color = Color.Gray) }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = PalePink), shape = RoundedCornerShape(22.dp)) {
                            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(vocab[cardIndex].jp, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Ink)
                                Text(vocab[cardIndex].kana, fontSize = 24.sp, color = Pink)
                                Text(vocab[cardIndex].reading, color = Color.Gray)
                                if (showMeaning) {
                                    Text(vocab[cardIndex].meaning, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                                    Text(vocab[cardIndex].example)
                                    TextButton(onClick = { speak(vocab[cardIndex].example) }) { Icon(Icons.Default.VolumeUp, null); Text("예문 발음 듣기") }
                                } else Text("뜻을 떠올린 후 확인해 보세요.")
                                OutlinedButton(onClick = { speak(vocab[cardIndex].kana) }) { Icon(Icons.Default.VolumeUp, null); Spacer(Modifier.width(6.dp)); Text("발음 듣기") }
                                Button(onClick = { showMeaning = !showMeaning }) { Text(if(showMeaning) "뜻 숨기기" else "뜻 확인하기") }
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { cardIndex = (cardIndex - 1 + vocab.size) % vocab.size; showMeaning = false }, modifier = Modifier.weight(1f)) { Text("이전") }
                            Button(onClick = { cardIndex = (cardIndex + 1) % vocab.size; showMeaning = false }, modifier = Modifier.weight(1f)) { Text("다음 단어") }
                        }
                    }
                    item { Button(onClick = { complete("단어") }, modifier = Modifier.fillMaxWidth()) { Text("단어 학습 완료 +10점") } }
                }
                "문법" -> {
                    item { Text("기초 문법", fontSize = 21.sp, fontWeight = FontWeight.Bold) }
                    items(grammar) { g ->
                        Card {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text(g.first, color = Pink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                Text(g.second, fontWeight = FontWeight.SemiBold)
                                Text(g.third, lineHeight = 25.sp)
                                TextButton(onClick = { speak(g.third.substringBefore("\n")) }) { Icon(Icons.Default.VolumeUp, null); Text("예문 듣기") }
                            }
                        }
                    }
                    item { Button(onClick = { complete("문법") }, modifier = Modifier.fillMaxWidth()) { Text("문법 학습 완료 +10점") } }
                }
                "JLPT" -> {
                    val q = quizzes[quizIndex % quizzes.size]
                    item { Text("JLPT N5 문제은행", fontSize = 21.sp, fontWeight = FontWeight.Bold) }
                    item { Text("기초 어휘·표현 중심의 연습 문제 ${quizzes.size}개를 순환 학습해요.", color = Color.Gray) }
                    item { Text("문제 ${(quizIndex % quizzes.size)+1} / ${quizzes.size}", color = Color.Gray) }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = PalePink)) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(q.question, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                q.choices.forEach { choice ->
                                    OutlinedButton(onClick = { if (!graded) selected = choice }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = if(selected == choice) Color(0xFFFFDCE8) else Color.White)) { Text(choice) }
                                }
                                Button(onClick = {
                                    if (!graded && selected.isNotBlank()) {
                                        graded = true
                                        if (selected == q.answer) {
                                            points += 10; correctCount++
                                            prefs.edit().putInt("points", points).putInt("correct", correctCount).apply()
                                        } else {
                                            wrongAnswers = wrongAnswers + "${q.question}|||${q.answer}|||${q.note}"
                                            prefs.edit().putStringSet("wrongAnswers", wrongAnswers).apply()
                                        }
                                    }
                                }, modifier = Modifier.fillMaxWidth(), enabled = selected.isNotBlank() && !graded) { Text("정답 확인") }
                                if (graded) {
                                    Text(if(selected == q.answer) "정답입니다! +10점 🎉" else "정답: ${q.answer}", color = if(selected == q.answer) Color(0xFF218653) else Pink, fontWeight = FontWeight.Bold)
                                    Text(q.note)
                                }
                            }
                        }
                    }
                    item { Button(onClick = { quizIndex++; selected = ""; graded = false; prefs.edit().putInt("quizIndex", quizIndex).apply() }, modifier = Modifier.fillMaxWidth()) { Text("다음 문제") } }
                    item { Text("현재 정답 수: $correctCount", color = Color.Gray) }
                }
                "회화" -> {
                    val c = talks[conversationIndex % talks.size]
                    item { Text("상황별 회화", fontSize = 21.sp, fontWeight = FontWeight.Bold) }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = PalePink)) {
                            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(c.first, color = Pink, fontWeight = FontWeight.Bold)
                                Text(c.second, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
                                Text(c.third, fontSize = 17.sp)
                                Button(onClick = { speak(c.second) }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.VolumeUp, null); Spacer(Modifier.width(5.dp)); Text("일본어 발음 듣기") }
                            }
                        }
                    }
                    item { Button(onClick = { conversationIndex++ }, modifier = Modifier.fillMaxWidth()) { Text("다음 상황") } }
                    item { Button(onClick = { complete("회화") }, modifier = Modifier.fillMaxWidth()) { Text("회화 학습 완료 +10점") } }
                }
                "기록" -> {
                    item { Text("나의 학습 기록", fontSize = 21.sp, fontWeight = FontWeight.Bold) }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = PalePink)) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("⭐ $points 포인트", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
                                Text("🔥 연속 출석 $streak일")
                                Text("🏆 누적 정답 $correctCount개")
                                Text("📚 완료한 코스 ${completed.size}개")
                            }
                        }
                    }
                    item {
                        Button(onClick = {
                            val alreadyChecked = lastDate == LocalDate.now().toString()
                            checkIn()
                            if (!alreadyChecked) {
                                points += 5
                                prefs.edit().putInt("points", points).apply()
                            }
                        }, modifier = Modifier.fillMaxWidth(), enabled = lastDate != LocalDate.now().toString()) {
                            Text(if(lastDate == LocalDate.now().toString()) "오늘 출석 완료 ✓" else "출석 체크하고 +5점 받기 🎁")
                        }
                    }
                    item { Text("🎁 하루 한 번 출석하면 5점을 받아요.", color = Color(0xFF9C5470), fontSize = 12.sp) }
                    item { Text("학습 완료 현황", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                    items(listOf("문자","단어","문법","회화")) { name ->
                        ListItem(headlineContent = { Text(name) }, trailingContent = { Text(if(name in completed) "완료 ✓" else "미완료", color = if(name in completed) Color(0xFF218653) else Color.Gray) })
                    }
                    item { Text("📝 오답 노트 (${wrongAnswers.size})", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                    if (wrongAnswers.isEmpty()) {
                        item { Text("아직 오답이 없어요. JLPT 퀴즈에서 틀린 문제를 풀면 여기에 저장돼요.", color = Color.Gray, fontSize = 13.sp) }
                    } else {
                        items(wrongAnswers.toList().reversed()) { entry ->
                            val parts = entry.split("|||")
                            Card {
                                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(parts.getOrElse(0) { "문제" }, fontWeight = FontWeight.Bold)
                                    Text("정답: ${parts.getOrElse(1) { "" }}", color = Pink)
                                    Text(parts.getOrElse(2) { "" }, fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                        item {
                            OutlinedButton(onClick = {
                                wrongAnswers = emptySet()
                                prefs.edit().remove("wrongAnswers").apply()
                            }, modifier = Modifier.fillMaxWidth()) { Text("오답 노트 비우기") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Stat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp)
        Text(label, color = Ink, fontSize = 10.sp)
    }
}
