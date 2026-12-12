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

private data class Vocab(val jp: String, val kana: String, val reading: String, val koreanReading: String, val meaning: String, val example: String)
private val vocab = listOf(
    Vocab("水", "みず", "mizu", "미즈", "물", "水を飲みます。"),
    Vocab("猫", "ねこ", "neko", "네코", "고양이", "猫がいます。"),
    Vocab("学校", "がっこう", "gakkō", "각코오", "학교", "学校へ行きます。"),
    Vocab("友達", "ともだち", "tomodachi", "토모다치", "친구", "友達と話します。"),
    Vocab("本", "ほん", "hon", "혼", "책", "本を読みます。"),
    Vocab("ありがとう", "ありがとう", "arigatō", "아리가토오", "고마워요", "ありがとう！"),
    Vocab("食べる", "たべる", "taberu", "타베루", "먹다", "ご飯を食べます。"),
    Vocab("今日", "きょう", "kyō", "쿄오", "오늘", "今日は暑いです。"),
    Vocab("犬", "いぬ", "inu", "이누", "개", "犬がいます。"),
    Vocab("山", "やま", "yama", "야마", "산", "山に登ります。"),
    Vocab("駅", "えき", "eki", "에키", "역", "駅へ行きます。"),
    Vocab("先生", "せんせい", "sensei", "센세이", "선생님", "先生に聞きます。"),
    Vocab("学生", "がくせい", "gakusei", "가쿠세이", "학생", "私は学生です。"),
    Vocab("ご飯", "ごはん", "gohan", "고항", "밥", "ごはんを食べます。"),
    Vocab("時間", "じかん", "jikan", "지칸", "시간", "時間があります。"),
    Vocab("電車", "でんしゃ", "densha", "덴샤", "전철", "電車に乗ります。"),
    Vocab("お金", "おかね", "okane", "오카네", "돈", "お金があります。"),
    Vocab("大丈夫", "だいじょうぶ", "daijōbu", "다이조오부", "괜찮음", "大丈夫です。"),
    Vocab("美味しい", "おいしい", "oishii", "오이시이", "맛있다", "これは美味しいです。")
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
    val hiraganaExtra = listOf(
        listOf("が","ぎ","ぐ","げ","ご"), listOf("ざ","じ","ず","ぜ","ぞ"),
        listOf("だ","ぢ","づ","で","ど"), listOf("ば","び","ぶ","べ","ぼ"), listOf("ぱ","ぴ","ぷ","ぺ","ぽ"),
        listOf("きゃ","きゅ","きょ","しゃ","しゅ"), listOf("しょ","ちゃ","ちゅ","ちょ","にゃ"),
        listOf("にゅ","にょ","ひゃ","ひゅ","ひょ"), listOf("みゃ","みゅ","みょ","りゃ","りゅ"), listOf("りょ","じゃ","じゅ","じょ","びゃ")
    )
    val katakana = listOf(
        listOf("ア","イ","ウ","エ","オ"), listOf("カ","キ","ク","ケ","コ"),
        listOf("サ","シ","ス","セ","ソ"), listOf("タ","チ","ツ","テ","ト"),
        listOf("ナ","ニ","ヌ","ネ","ノ"), listOf("ハ","ヒ","フ","ヘ","ホ"),
        listOf("マ","ミ","ム","メ","モ"), listOf("ヤ","","ユ","","ヨ"),
        listOf("ラ","リ","ル","レ","ロ"), listOf("ワ","","","","ヲ"), listOf("ン","","","","")
    )
    val katakanaExtra = listOf(
        listOf("ガ","ギ","グ","ゲ","ゴ"), listOf("ザ","ジ","ズ","ゼ","ゾ"),
        listOf("ダ","ヂ","ヅ","デ","ド"), listOf("バ","ビ","ブ","ベ","ボ"), listOf("パ","ピ","プ","ペ","ポ"),
        listOf("キャ","キュ","キョ","シャ","シュ"), listOf("ショ","チャ","チュ","チョ","ニャ"),
        listOf("ニュ","ニョ","ヒャ","ヒュ","ヒョ"), listOf("ミャ","ミュ","ミョ","リャ","リュ"), listOf("リョ","ジャ","ジュ","ジョ","ビャ")
    )
    val kanaPronunciations = mapOf(
        "あ" to ("a" to "아"), "い" to ("i" to "이"), "う" to ("u" to "우"), "え" to ("e" to "에"), "お" to ("o" to "오"),
        "か" to ("ka" to "카"), "き" to ("ki" to "키"), "く" to ("ku" to "쿠"), "け" to ("ke" to "케"), "こ" to ("ko" to "코"),
        "さ" to ("sa" to "사"), "し" to ("shi" to "시"), "す" to ("su" to "스"), "せ" to ("se" to "세"), "そ" to ("so" to "소"),
        "た" to ("ta" to "타"), "ち" to ("chi" to "치"), "つ" to ("tsu" to "츠"), "て" to ("te" to "테"), "と" to ("to" to "토"),
        "な" to ("na" to "나"), "に" to ("ni" to "니"), "ぬ" to ("nu" to "누"), "ね" to ("ne" to "네"), "の" to ("no" to "노"),
        "は" to ("ha" to "하"), "ひ" to ("hi" to "히"), "ふ" to ("fu" to "후"), "へ" to ("he" to "헤"), "ほ" to ("ho" to "호"),
        "ま" to ("ma" to "마"), "み" to ("mi" to "미"), "む" to ("mu" to "무"), "め" to ("me" to "메"), "も" to ("mo" to "모"),
        "や" to ("ya" to "야"), "ゆ" to ("yu" to "유"), "よ" to ("yo" to "요"), "ら" to ("ra" to "라"), "り" to ("ri" to "리"), "る" to ("ru" to "루"), "れ" to ("re" to "레"), "ろ" to ("ro" to "로"),
        "わ" to ("wa" to "와"), "を" to ("o" to "오"), "ん" to ("n" to "응"),
        "ア" to ("a" to "아"), "イ" to ("i" to "이"), "ウ" to ("u" to "우"), "エ" to ("e" to "에"), "オ" to ("o" to "오"),
        "カ" to ("ka" to "카"), "キ" to ("ki" to "키"), "ク" to ("ku" to "쿠"), "ケ" to ("ke" to "케"), "コ" to ("ko" to "코"),
        "サ" to ("sa" to "사"), "シ" to ("shi" to "시"), "ス" to ("su" to "스"), "セ" to ("se" to "세"), "ソ" to ("so" to "소"),
        "タ" to ("ta" to "타"), "チ" to ("chi" to "치"), "ツ" to ("tsu" to "츠"), "テ" to ("te" to "테"), "ト" to ("to" to "토"),
        "ナ" to ("na" to "나"), "ニ" to ("ni" to "니"), "ヌ" to ("nu" to "누"), "ネ" to ("ne" to "네"), "ノ" to ("no" to "노"),
        "ハ" to ("ha" to "하"), "ヒ" to ("hi" to "히"), "フ" to ("fu" to "후"), "ヘ" to ("he" to "헤"), "ホ" to ("ho" to "호"),
        "マ" to ("ma" to "마"), "ミ" to ("mi" to "미"), "ム" to ("mu" to "무"), "メ" to ("me" to "메"), "モ" to ("mo" to "모"),
        "ヤ" to ("ya" to "야"), "ユ" to ("yu" to "유"), "ヨ" to ("yo" to "요"), "ラ" to ("ra" to "라"), "リ" to ("ri" to "리"), "ル" to ("ru" to "루"), "レ" to ("re" to "레"), "ロ" to ("ro" to "로"),
        "ワ" to ("wa" to "와"), "ヲ" to ("o" to "오"), "ン" to ("n" to "응"),
        "が" to ("ga" to "가"), "ぎ" to ("gi" to "기"), "ぐ" to ("gu" to "구"), "げ" to ("ge" to "게"), "ご" to ("go" to "고"),
        "ざ" to ("za" to "자"), "じ" to ("ji" to "지"), "ず" to ("zu" to "즈"), "ぜ" to ("ze" to "제"), "ぞ" to ("zo" to "조"),
        "だ" to ("da" to "다"), "ぢ" to ("ji" to "지"), "づ" to ("zu" to "즈"), "で" to ("de" to "데"), "ど" to ("do" to "도"),
        "ば" to ("ba" to "바"), "び" to ("bi" to "비"), "ぶ" to ("bu" to "부"), "べ" to ("be" to "베"), "ぼ" to ("bo" to "보"),
        "ぱ" to ("pa" to "파"), "ぴ" to ("pi" to "피"), "ぷ" to ("pu" to "푸"), "ぺ" to ("pe" to "페"), "ぽ" to ("po" to "포"),
        "ガ" to ("ga" to "가"), "ギ" to ("gi" to "기"), "グ" to ("gu" to "구"), "ゲ" to ("ge" to "게"), "ゴ" to ("go" to "고"),
        "ザ" to ("za" to "자"), "ジ" to ("ji" to "지"), "ズ" to ("zu" to "즈"), "ゼ" to ("ze" to "제"), "ゾ" to ("zo" to "조"),
        "ダ" to ("da" to "다"), "ヂ" to ("ji" to "지"), "ヅ" to ("zu" to "즈"), "デ" to ("de" to "데"), "ド" to ("do" to "도"),
        "バ" to ("ba" to "바"), "ビ" to ("bi" to "비"), "ブ" to ("bu" to "부"), "ベ" to ("be" to "베"), "ボ" to ("bo" to "보"),
        "パ" to ("pa" to "파"), "ピ" to ("pi" to "피"), "プ" to ("pu" to "푸"), "ペ" to ("pe" to "페"), "ポ" to ("po" to "포"),
        "きゃ" to ("kya" to "캬"), "きゅ" to ("kyu" to "큐"), "きょ" to ("kyo" to "쿄"), "しゃ" to ("sha" to "샤"), "しゅ" to ("shu" to "슈"), "しょ" to ("sho" to "쇼"),
        "ちゃ" to ("cha" to "차"), "ちゅ" to ("chu" to "추"), "ちょ" to ("cho" to "초"), "にゃ" to ("nya" to "냐"), "にゅ" to ("nyu" to "뉴"), "にょ" to ("nyo" to "뇨"),
        "ひゃ" to ("hya" to "햐"), "ひゅ" to ("hyu" to "휴"), "ひょ" to ("hyo" to "효"), "みゃ" to ("mya" to "먀"), "みゅ" to ("myu" to "뮤"), "みょ" to ("myo" to "묘"),
        "りゃ" to ("rya" to "랴"), "りゅ" to ("ryu" to "류"), "りょ" to ("ryo" to "료"), "じゃ" to ("ja" to "자"), "じゅ" to ("ju" to "주"), "じょ" to ("jo" to "조"),
        "キャ" to ("kya" to "캬"), "キュ" to ("kyu" to "큐"), "キョ" to ("kyo" to "쿄"), "シャ" to ("sha" to "샤"), "シュ" to ("shu" to "슈"), "ショ" to ("sho" to "쇼"),
        "チャ" to ("cha" to "차"), "チュ" to ("chu" to "추"), "チョ" to ("cho" to "초"), "ニャ" to ("nya" to "냐"), "ニュ" to ("nyu" to "뉴"), "ニョ" to ("nyo" to "뇨"),
        "ヒャ" to ("hya" to "햐"), "ヒュ" to ("hyu" to "휴"), "ヒョ" to ("hyo" to "효"), "ミャ" to ("mya" to "먀"), "ミュ" to ("myu" to "뮤"), "ミョ" to ("myo" to "묘"),
        "リャ" to ("rya" to "랴"), "リュ" to ("ryu" to "류"), "リョ" to ("ryo" to "료"), "ジャ" to ("ja" to "자"), "ジュ" to ("ju" to "주"), "ジョ" to ("jo" to "조")
    )
    val grammar = listOf(
        Triple("は (wa)", "주제를 나타내는 조사", "わたしは がくせいです。\n저는 학생입니다."),
        Triple("です (desu)", "정중한 문장 끝 표현", "これは ほんです。\n이것은 책입니다."),
        Triple("を (o)", "동작의 대상을 나타내는 조사", "パンを たべます。\n빵을 먹습니다."),
        Triple("の (no)", "소유·소속을 나타내는 조사", "わたしの ほんです。\n저의 책입니다."),
        Triple("も (mo)", "‘~도’라는 뜻을 나타내는 조사", "わたしも がくせいです。\n저도 학생입니다."),
        Triple("に (ni)", "시간·도착점 등을 나타내는 조사", "７じに おきます。\n7시에 일어납니다."),
        Triple("で (de)", "동작이 이루어지는 장소를 나타내는 조사", "がっこうで べんきょうします。\n학교에서 공부합니다."),
        Triple("ます (masu)", "동사의 정중한 현재·미래 표현", "みずを のみます。\n물을 마십니다."),
        Triple("ません (masen)", "정중한 부정 표현", "コーヒーを のみません。\n커피를 마시지 않습니다."),
        Triple("が (ga)", "주어·새로운 정보를 나타내는 조사", "ねこが います。\n고양이가 있습니다."),
        Triple("と (to)", "‘~와/과’ 또는 인용을 나타내는 조사", "ともだちと いきます。\n친구와 갑니다.")
    )
    val todayOffset = LocalDate.now().dayOfYear
    val dailyVocab = (0 until minOf(10, vocab.size)).map { vocab[(todayOffset * 10 + it) % vocab.size] }
    val dailyGrammar = (0 until minOf(2, grammar.size)).map { grammar[(todayOffset * 2 + it) % grammar.size] }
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
                                    Stat("🔥 ${streak}일", "연속 출석")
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
                    items(if (kanaMode == "히라가나") hiragana + hiraganaExtra else katakana + katakanaExtra) { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEachIndexed { i, char ->
                                Card(Modifier.weight(1f).height(65.dp).clickable { if (char.isNotBlank()) speak(char) }, colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                        Text(char.ifBlank { " " }, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                        if (char.isNotBlank()) {
                                            Text(kanaPronunciations[char]?.first ?: "", fontSize = 10.sp, color = Color.Gray)
                                            Text(kanaPronunciations[char]?.second ?: "", fontSize = 10.sp, color = Pink)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Button(onClick = { complete("문자") }, modifier = Modifier.fillMaxWidth()) { Text("문자 학습 완료 +10점") } }
                }
                "단어" -> {
                    item { Text("단어 카드", fontSize = 21.sp, fontWeight = FontWeight.Bold) }
                    item { Text("오늘의 단어 ${cardIndex+1} / ${dailyVocab.size}", color = Color.Gray) }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = PalePink), shape = RoundedCornerShape(22.dp)) {
                            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(dailyVocab[cardIndex].jp, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Ink)
                                Text(dailyVocab[cardIndex].kana, fontSize = 24.sp, color = Pink)
                                Text("영어 발음: ${dailyVocab[cardIndex].reading}", color = Color.Gray)
                                Text("한국어 발음: ${dailyVocab[cardIndex].koreanReading}", color = Ink)
                                if (showMeaning) {
                                    Text(dailyVocab[cardIndex].meaning, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                                    Text(dailyVocab[cardIndex].example)
                                    TextButton(onClick = { speak(dailyVocab[cardIndex].example) }) { Icon(Icons.Default.VolumeUp, null); Text("예문 발음 듣기") }
                                } else Text("뜻을 떠올린 후 확인해 보세요.")
                                OutlinedButton(onClick = { speak(dailyVocab[cardIndex].kana) }) { Icon(Icons.Default.VolumeUp, null); Spacer(Modifier.width(6.dp)); Text("발음 듣기") }
                                Button(onClick = { showMeaning = !showMeaning }) { Text(if(showMeaning) "뜻 숨기기" else "뜻 확인하기") }
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { cardIndex = (cardIndex - 1 + dailyVocab.size) % dailyVocab.size; showMeaning = false }, modifier = Modifier.weight(1f)) { Text("이전") }
                            Button(onClick = { cardIndex = (cardIndex + 1) % dailyVocab.size; showMeaning = false }, modifier = Modifier.weight(1f)) { Text("다음 단어") }
                        }
                    }
                    item { Button(onClick = { complete("단어") }, modifier = Modifier.fillMaxWidth()) { Text("단어 학습 완료 +10점") } }
                }
                "문법" -> {
                    item { Text("기초 문법", fontSize = 21.sp, fontWeight = FontWeight.Bold) }
                    items(dailyGrammar) { g ->
                        Card {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text(g.first, color = Pink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                Text(g.second, fontWeight = FontWeight.SemiBold)
                                Text(g.third, lineHeight = 25.sp)
                                val grammarReading = when (g.first.substringBefore(" ")) {
                                    "は" -> Pair("와타시와 가쿠세이데스", "Watashi wa gakusei desu")
                                    "です" -> Pair("코레와 혼데스", "Kore wa hon desu")
                                    "を" -> Pair("판오 타베마스", "Pan o tabemasu")
                                    "の" -> Pair("와타시노 혼데스", "Watashi no hon desu")
                                    "も" -> Pair("와타시모 가쿠세이데스", "Watashi mo gakusei desu")
                                    "に" -> Pair("시치지니 오키마스", "Shichiji ni okimasu")
                                    "で" -> Pair("갓코오데 벤쿄오시마스", "Gakkō de benkyō shimasu")
                                    "ます" -> Pair("미즈오 노미마스", "Mizu o nomimasu")
                                    "ません" -> Pair("코오히이오 노미마센", "Kōhī o nomimasen")
                                    "が" -> Pair("네코가 이마스", "Neko ga imasu")
                                    else -> Pair("토모다치토 이키마스", "Tomodachi to ikimasu")
                                }
                                Text("한국어 발음: ${grammarReading.first}", color = Ink)
                                Text("영어 발음: ${grammarReading.second}", color = Color.Gray)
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
                                val talkPronunciations = listOf(
                                    Pair("코레오 쿠다사이", "Kore o kudasai"),
                                    Pair("하지메마시테", "Hajimemashite"),
                                    Pair("에키와 도코데스카", "Eki wa doko desu ka")
                                )
                                Text("한국어 발음: ${talkPronunciations[conversationIndex % talkPronunciations.size].first}", color = Ink)
                                Text("영어 발음: ${talkPronunciations[conversationIndex % talkPronunciations.size].second}", color = Color.Gray)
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
                                Text("🔥 연속 출석 ${streak}일")
                                Text("🏆 누적 정답 ${correctCount}개")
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
