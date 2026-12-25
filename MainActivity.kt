package com.moaz.tools

import android.os.Bundle
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.security.MessageDigest
import java.util.UUID
import kotlin.random.Random

private val BG = Color(0xFF090B0E)
private val PANEL = Color(0xFF171B20)
private val SILVER = Color(0xFFE7E9EC)
private val MUTED = Color(0xFF9AA3AD)
private val ACCENT = Color(0xFFB7C5D6)

data class Tool(val category: String, val name: String, val key: String, val info: String)

private val catalog = listOf(
    Tool("الحسابات", "الحاسبة الأساسية", "calc", "عمليات الجمع والطرح والضرب والقسمة"),
    Tool("الحسابات", "النسبة المئوية", "percent", "حساب نسبة من قيمة"),
    Tool("الحسابات", "الخصم", "discount", "حساب السعر بعد الخصم"),
    Tool("الحسابات", "ضريبة القيمة المضافة", "vat", "حساب الضريبة والإجمالي"),
    Tool("الحسابات", "العمر", "age", "حساب العمر بين تاريخين يدويًا"),
    Tool("الحسابات", "فرق التاريخ", "date", "حساب الفرق بين تاريخين بالأيام"),
    Tool("الحسابات", "المتوسط", "average", "حساب متوسط مجموعة أرقام"),
    Tool("الحسابات", "مقسّم الفاتورة", "split", "تقسيم المبلغ على أشخاص"),
    Tool("الحسابات", "سعر الوحدة", "unitprice", "مقارنة سعر الكمية"),
    Tool("الحسابات", "تحويل المتر", "length", "متر وسنتيمتر وكيلومتر وقدم وبوصة"),
    Tool("الحسابات", "تحويل الوزن", "weight", "كيلوجرام وجرام ورطل"),
    Tool("الحسابات", "تحويل الحرارة", "temperature", "سيلسيوس وفهرنهايت"),
    Tool("النصوص", "عداد النصوص", "counter", "الكلمات والحروف والأسطر"),
    Tool("النصوص", "تنسيق النص", "textformat", "تنظيف وتنسيق النص"),
    Tool("النصوص", "تحويل حالة الأحرف", "case", "كبيرة وصغيرة"),
    Tool("النصوص", "حذف المسافات الزائدة", "spaces", "إزالة المسافات المتكررة"),
    Tool("النصوص", "حذف الأسطر المكررة", "duplicates", "إزالة التكرارات"),
    Tool("النصوص", "عكس النص", "reverse", "عكس ترتيب الأحرف"),
    Tool("النصوص", "ترتيب الأسطر", "sort", "ترتيب الأسطر أبجديًا"),
    Tool("النصوص", "مقارنة النصوص", "compare", "مقارنة نصين"),
    Tool("النصوص", "Base64", "base64", "ترميز وفك ترميز Base64"),
    Tool("النصوص", "URL Encode / Decode", "url", "ترميز وفك ترميز الروابط"),
    Tool("النصوص", "منشئ Slug", "slug", "إنشاء نص مناسب للروابط"),
    Tool("المطورين", "منسق JSON", "json", "تنسيق والتحقق من JSON"),
    Tool("المطورين", "تصغير JSON", "jsonmin", "إزالة المسافات من JSON"),
    Tool("المطورين", "مولد UUID", "uuid", "إنشاء معرف عشوائي"),
    Tool("المطورين", "مولد Hash", "hash", "SHA-256 وSHA-512"),
    Tool("المطورين", "محول الأنظمة العددية", "radix", "ثنائي وعشري وست عشري"),
    Tool("المطورين", "مولد أرقام عشوائية", "random", "إنشاء أرقام عشوائية"),
    Tool("المطورين", "مولد كلمات مرور", "password", "إنشاء كلمة مرور محلية"),
    Tool("الإنتاجية", "ملاحظاتي", "notes", "حفظ الملاحظات محليًا"),
    Tool("الإنتاجية", "قائمة المهام", "todo", "إضافة وإنجاز المهام"),
    Tool("الإنتاجية", "مؤقت بومودورو", "pomodoro", "مؤقت تركيز 25 دقيقة"),
    Tool("الإنتاجية", "قائمة التسوق", "shopping", "قائمة مشتريات محلية"),
    Tool("الإنتاجية", "متتبع العادات", "habits", "قائمة عادات يومية"),
    Tool("الحياة اليومية", "ميزانية المصروفات", "budget", "تسجيل وحساب المصروفات"),
    Tool("الحياة اليومية", "حاسبة الوقود", "fuel", "تقدير تكلفة الوقود"),
    Tool("الحياة اليومية", "مؤقت الطبخ", "cook", "مؤقت يدوي للطبخ"),
    Tool("الحياة اليومية", "قائمة السفر", "travel", "قائمة تجهيزات السفر"),
    Tool("الحياة اليومية", "مخطط الوجبات", "meals", "ملاحظات تخطيط الوجبات"),
    Tool("الجهاز", "معلومات الجهاز", "device", "عرض معلومات أساسية عن الجهاز"),
    Tool("الجهاز", "معلومات التخزين", "storage", "فتح إعدادات التخزين"),
    Tool("التعليم", "جدول الضرب", "tables", "عرض جدول الضرب"),
    Tool("التعليم", "الأرقام الرومانية", "roman", "تحويل رقم إلى روماني"),
    Tool("الأمان", "فاحص قوة كلمة المرور", "strength", "تقييم محلي تقريبي"),
    Tool("الأمان", "مولد PIN", "pin", "إنشاء رقم PIN عشوائي"),
    Tool("الأمان", "نصائح الخصوصية", "privacy", "قائمة مراجعة الخصوصية")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background=BG, surface=PANEL, primary=ACCENT, onBackground=SILVER, onSurface=SILVER)) {
                App()
            }
        }
    }
}

@Composable
private fun App() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("moaz_tools_v2", Context.MODE_PRIVATE) }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("الكل") }
    var chosen by remember { mutableStateOf<Tool?>(null) }
    var favorites by remember { mutableStateOf(prefs.getStringSet("favorites", emptySet())?.toSet() ?: emptySet()) }
    val categories = listOf("الكل") + catalog.map { it.category }.distinct()
    val filtered = catalog.filter { (category == "الكل" || it.category == category) && (it.name.contains(query, true) || it.info.contains(query, true)) }

    Column(Modifier.fillMaxSize().background(BG).padding(16.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("MOAZ", color=SILVER, fontSize=28.sp, fontWeight=FontWeight.Black, letterSpacing=2.sp)
                Text("NEXT ERA  /  TOOLS", color=MUTED, fontSize=10.sp, letterSpacing=2.sp)
            }
            Text("V2.0", color=ACCENT, fontSize=12.sp)
        }
        Spacer(Modifier.height(16.dp))
        if (chosen == null) {
            Text("كل أدواتك في مكان واحد", color=SILVER, fontSize=20.sp, fontWeight=FontWeight.Bold)
            Text("${catalog.size} أداة ضمن ${categories.size-1} أقسام", color=MUTED, fontSize=12.sp)
            Spacer(Modifier.height(12.dp))
            Field(query, { query=it }, "ابحث عن أداة…")
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                categories.take(4).forEach { c ->
                    FilterChip(selected=category==c, onClick={category=c}, label={Text(c, fontSize=10.sp)})
                }
            }
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                categories.drop(4).forEach { c ->
                    FilterChip(selected=category==c, onClick={category=c}, label={Text(c, fontSize=10.sp)})
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                items(filtered) { tool ->
                    Card(Modifier.fillMaxWidth().clickable { chosen=tool },
                        colors=CardDefaults.cardColors(containerColor=PANEL), shape=RoundedCornerShape(15.dp)) {
                        Row(Modifier.padding(14.dp), verticalAlignment=Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(tool.name, color=SILVER, fontWeight=FontWeight.Bold, fontSize=14.sp)
                                Text(tool.info, color=MUTED, fontSize=11.sp)
                                Text(tool.category, color=ACCENT, fontSize=10.sp)
                            }
                            Text(if (tool.key in favorites) "★" else "☆", color=ACCENT,
                                modifier=Modifier.clickable {
                                    favorites = if (tool.key in favorites) favorites - tool.key else favorites + tool.key
                                    prefs.edit().putStringSet("favorites", favorites).apply()
                                }.padding(8.dp), fontSize=20.sp)
                        }
                    }
                }
            }
        } else {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text("‹ رجوع", color=ACCENT, modifier=Modifier.clickable { chosen=null }.padding(end=12.dp))
                Text(chosen!!.name, color=SILVER, fontWeight=FontWeight.Bold, fontSize=19.sp)
            }
            Spacer(Modifier.height(6.dp))
            Text(chosen!!.info, color=MUTED, fontSize=12.sp)
            Spacer(Modifier.height(18.dp))
            ToolScreen(chosen!!, prefs)
        }
    }
}

@Composable
private fun ToolScreen(tool: Tool, prefs: android.content.SharedPreferences) {
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var op by remember { mutableStateOf("+") }
    val ctx = LocalContext.current
    when (tool.key) {
        "notes", "todo", "shopping", "habits", "meals", "travel", "budget" -> {
            var text by remember { mutableStateOf(prefs.getString(tool.key, "") ?: "") }
            Field(text, { text=it; prefs.edit().putString(tool.key,it).apply() }, "اكتب هنا… يتم الحفظ تلقائيًا")
            Text("حفظ محلي تلقائي على الجهاز", color=MUTED, fontSize=11.sp)
        }
        "counter" -> {
            Field(a,{a=it},"اكتب النص")
            StatLine("الكلمات", a.trim().split(Regex("\\s+")).count{it.isNotBlank()}.toString())
            StatLine("الحروف",a.length.toString())
            StatLine("بدون مسافات",a.count{!it.isWhitespace()}.toString())
            StatLine("الأسطر",if(a.isEmpty()) "0" else (a.count{it=='\\n'}+1).toString())
        }
        "textformat","case","spaces","duplicates","reverse","sort","slug","base64","url","json","jsonmin","compare" -> {
            Field(a,{a=it},"أدخل النص هنا")
            if (tool.key=="compare") Field(b,{b=it},"النص الثاني")
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                Button(onClick={ result=processText(tool.key,a,b) }) { Text("تنفيذ") }
                OutlinedButton(onClick={copy(ctx,result)}) { Text("نسخ النتيجة") }
            }
            ResultBox(result)
        }
        "calc","percent","discount","vat","average","split","unitprice","length","weight","temperature","fuel" -> {
            Field(a,{a=it},"القيمة الأولى")
            Field(b,{b=it},"القيمة الثانية (عند الحاجة)")
            if (tool.key=="calc") Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                listOf("+","-","×","÷").forEach { Button(onClick={op=it}) { Text(it) } }
            }
            Button(onClick={ result=calculate(tool.key,a,b,op) }) { Text("احسب") }
            ResultBox(result)
        }
        "uuid" -> {
            Button(onClick={result=UUID.randomUUID().toString()}) { Text("إنشاء UUID") }
            ResultBox(result)
        }
        "hash" -> {
            Field(a,{a=it},"النص المراد حساب بصمته")
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                Button(onClick={result=digest("SHA-256",a)}) { Text("SHA-256") }
                Button(onClick={result=digest("SHA-512",a)}) { Text("SHA-512") }
            }
            ResultBox(result)
        }
        "random","password","pin" -> {
            Field(a,{a=it},"الطول أو الحد الأعلى (اختياري)")
            Button(onClick={result=when(tool.key) {
                "pin" -> (1..6).joinToString("") { Random.nextInt(0,10).toString() }
                "password" -> randomPassword(a.toIntOrNull()?.coerceIn(8,64) ?: 16)
                else -> Random.nextInt(0, (a.toIntOrNull()?.coerceAtLeast(1) ?: 100)+1).toString()
            }}) { Text("إنشاء") }
            ResultBox(result)
        }
        "radix" -> {
            Field(a,{a=it},"أدخل عددًا عشريًا صحيحًا")
            Button(onClick={result=try { val n=a.toLong(); "ثنائي: ${n.toString(2)}\\nست عشري: ${n.toString(16).uppercase()}\\nثماني: ${n.toString(8)}" } catch(e:Exception) {"رقم غير صالح"}}) { Text("تحويل") }
            ResultBox(result)
        }
        "strength" -> {
            Field(a,{a=it},"اكتب كلمة المرور محليًا")
            Button(onClick={result=passwordStrength(a)}) { Text("فحص القوة") }
            ResultBox(result)
        }
        "tables" -> {
            Field(a,{a=it},"رقم من 1 إلى 30")
            Button(onClick={result=try { val n=a.toInt().coerceIn(1,30); (1..12).joinToString("\\n"){"$n × $it = ${n*it}"} } catch(e:Exception) {"أدخل رقمًا صحيحًا"}}) { Text("عرض الجدول") }
            ResultBox(result)
        }
        "roman" -> {
            Field(a,{a=it},"رقم من 1 إلى 3999")
            Button(onClick={result=roman(a.toIntOrNull() ?: 0)}) { Text("تحويل") }
            ResultBox(result)
        }
        "device" -> {
            StatLine("إصدار Android", android.os.Build.VERSION.RELEASE ?: "غير متاح")
            StatLine("الشركة", android.os.Build.MANUFACTURER ?: "غير متاح")
            StatLine("الجهاز", android.os.Build.MODEL ?: "غير متاح")
            StatLine("الإصدار", android.os.Build.VERSION.SDK_INT.toString())
        }
        "storage" -> {
            Text("يمكنك مراجعة مساحة الهاتف من إعدادات Android.", color=SILVER)
            Button(onClick={ val i=android.content.Intent(android.provider.Settings.ACTION_INTERNAL_STORAGE_SETTINGS); ctx.startActivity(i) }) { Text("فتح إعدادات التخزين") }
        }
        "privacy" -> {
            Text("قائمة مراجعة الخصوصية", color=SILVER, fontWeight=FontWeight.Bold)
            listOf("راجع أذونات التطبيقات دوريًا","استخدم قفل شاشة قويًا","حدّث النظام والتطبيقات","لا تشارك رموز التحقق","استخدم كلمات مرور مختلفة").forEach { Text("• $it", color=MUTED, modifier=Modifier.padding(vertical=7.dp)) }
        }
        "pomodoro","cook" -> {
            Text(if(tool.key=="pomodoro") "جلسة تركيز مقترحة: 25 دقيقة" else "استخدم مؤقت النظام لضبط مدة الطبخ.", color=SILVER)
            Button(onClick={ val i=android.content.Intent(android.provider.AlarmClock.ACTION_SET_TIMER).putExtra(android.provider.AlarmClock.EXTRA_LENGTH, if(tool.key=="pomodoro") 1500 else 600).putExtra(android.provider.AlarmClock.EXTRA_SKIP_UI,false); ctx.startActivity(i) }) { Text("فتح مؤقت الهاتف") }
        }
        else -> {
            Text("هذه الأداة مدرجة في الكتالوج، وسيتم توصيل محركها المتخصص في تحديث لاحق.", color=MUTED)
        }
    }
}

private fun processText(key:String, input:String, second:String):String = try {
    when(key) {
        "textformat" -> input.trim().replace(Regex("[ \\t]+")," ").replace(Regex("\\n{3,}"),"\\n\\n")
        "case" -> "UPPERCASE:\\n${input.uppercase()}\\n\\nlowercase:\\n${input.lowercase()}"
        "spaces" -> input.trim().replace(Regex("\\s+")," ")
        "duplicates" -> input.lines().distinct().joinToString("\\n")
        "reverse" -> input.reversed()
        "sort" -> input.lines().sorted().joinToString("\\n")
        "slug" -> input.trim().lowercase().replace(Regex("[^a-z0-9\\u0600-\\u06FF]+"),"-").trim('-')
        "base64" -> if(input.startsWith("decode:")) String(Base64.decode(input.removePrefix("decode:"),Base64.DEFAULT)) else Base64.encodeToString(input.toByteArray(),Base64.NO_WRAP)
        "url" -> if(input.startsWith("decode:")) java.net.URLDecoder.decode(input.removePrefix("decode:"),"UTF-8") else java.net.URLEncoder.encode(input,"UTF-8")
        "json" -> JSONObject(input).toString(4)
        "jsonmin" -> JSONObject(input).toString()
        "compare" -> if(input==second) "النصان متطابقان" else "النصان مختلفان\\nالأول: ${input.length} حرف\\nالثاني: ${second.length} حرف"
        else -> input
    }
} catch(e:Exception) { "تعذر التنفيذ: ${e.message ?: "تحقق من المدخلات"}" }

private fun calculate(key:String, aa:String, bb:String, op:String):String = try {
    val a=aa.toDouble(); val b=bb.toDoubleOrNull() ?: 0.0
    when(key) {
        "calc" -> when(op) { "+"->a+b; "-"->a-b; "×"->a*b; else-> if(b==0.0) "لا يمكن القسمة على صفر" else a/b }
        "percent" -> "${a*b/100} (${b}% من ${a})"
        "discount" -> "السعر بعد الخصم: ${a-(a*b/100)}"
        "vat" -> "قيمة الضريبة: ${a*b/100}\\nالإجمالي: ${a+(a*b/100)}"
        "average" -> aa.split(",").map{it.trim().toDouble()}.average()
        "split" -> if(b<=0) "عدد الأشخاص غير صالح" else a/b
        "unitprice" -> if(b<=0) "الكمية غير صالحة" else a/b
        "length" -> "سم: ${a*100}\\nكم: ${a/1000}\\nقدم: ${a*3.28084}\\nبوصة: ${a*39.3701}"
        "weight" -> "جرام: ${a*1000}\\nرطل: ${a*2.20462}"
        "temperature" -> "فهرنهايت: ${(a*9/5)+32}"
        "fuel" -> if(b<=0) "المسافة أو الاستهلاك غير صالح" else "التكلفة التقديرية: ${a*b/100}"
        else -> "—"
    }.toString()
} catch(e:Exception) { "تحقق من إدخال الأرقام" }

private fun digest(algorithm:String, text:String):String =
    MessageDigest.getInstance(algorithm).digest(text.toByteArray()).joinToString(""){"%02x".format(it)}
private fun randomPassword(n:Int):String {
    val chars="ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%&*"
    return (1..n).map{chars[Random.nextInt(chars.length)]}.joinToString("")
}
private fun passwordStrength(s:String):String {
    var score=0
    if(s.length>=8) score++; if(s.length>=12) score++
    if(s.any{it.isLowerCase()}) score++; if(s.any{it.isUpperCase()}) score++
    if(s.any{it.isDigit()}) score++; if(s.any{!it.isLetterOrDigit()}) score++
    return when(score) { in 0..2 -> "ضعيفة"; in 3..4 -> "متوسطة"; else -> "قوية نسبيًا" }
}
private fun roman(value:Int):String {
    if(value !in 1..3999) return "أدخل رقمًا من 1 إلى 3999"
    var n=value
    val vals=listOf(1000 to "M",900 to "CM",500 to "D",400 to "CD",100 to "C",90 to "XC",50 to "L",40 to "XL",10 to "X",9 to "IX",5 to "V",4 to "IV",1 to "I")
    val out=StringBuilder()
    vals.forEach{(v,s)-> while(n>=v){out.append(s);n-=v} }
    return out.toString()
}
private fun copy(ctx:Context, text:String) {
    val clipboard=ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("MOAZ TOOLS",text))
}

@Composable
private fun Field(value:String, onChange:(String)->Unit, hint:String) {
    BasicTextField(value=value,onValueChange=onChange,modifier=Modifier.fillMaxWidth().padding(vertical=5.dp).background(PANEL,RoundedCornerShape(13.dp)).padding(14.dp),
        textStyle=androidx.compose.ui.text.TextStyle(color=SILVER,fontSize=14.sp),
        decorationBox={ inner-> Box { if(value.isEmpty()) Text(hint,color=MUTED,fontSize=13.sp); inner() } })
}
@Composable
private fun ResultBox(value:String) {
    if(value.isNotEmpty()) Card(Modifier.fillMaxWidth().padding(top=12.dp),colors=CardDefaults.cardColors(containerColor=PANEL)) {
        Text(value,color=SILVER,modifier=Modifier.padding(14.dp),fontSize=13.sp)
    }
}
@Composable
private fun StatLine(label:String,value:String) {
    Row(Modifier.fillMaxWidth().padding(vertical=7.dp),horizontalArrangement=Arrangement.SpaceBetween) {
        Text(label,color=MUTED,fontSize=13.sp); Text(value,color=SILVER,fontSize=13.sp,fontWeight=FontWeight.SemiBold)
    }
}
