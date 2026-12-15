package com.vexoria.launcher

import android.os.Bundle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import android.content.pm.ActivityInfo
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF090811)
private val Panel = Color(0xFF171323)
private val Purple = Color(0xFF9B5CFF)
private val Muted = Color(0xFFAAA3B8)
private const val VEXORIA_SITE_URL = "https://site.vexoriamc.xyz"
private const val ADMIN_API_BASE_URL = ""

private enum class AppLanguage(val label: String) { ENGLISH("English"), Azerbaijan("Azərbaycan"), Turkish("Türkçe") }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        setContent { VexoriaApp() }
    }
}

@Composable
private fun VexoriaApp() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var language by remember { mutableStateOf(AppLanguage.ENGLISH) }
    var showAdminLogin by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Purple,
        background = Night,
        surface = Panel,
        onPrimary = Color.White,
        onBackground = Color.White,
        onSurface = Color.White
    )) {
        when {
            showAdminPanel -> AdminThemePanel(onBack = { showAdminPanel = false })
            showAdminLogin -> AdminLoginScreen(onBack = { showAdminLogin = false }, onOpenPanel = { showAdminLogin = false; showAdminPanel = true })
            isLoggedIn -> LauncherHome(language = language, onLanguageChange = { language = it }, onLogout = { isLoggedIn = false })
            else -> AuthScreen(language = language, onLanguageChange = { language = it }, onContinue = { isLoggedIn = true }, onAdminClick = { showAdminLogin = true })
        }
    }
}

@Composable
private fun AuthScreen(language: AppLanguage, onLanguageChange: (AppLanguage) -> Unit, onContinue: () -> Unit, onAdminClick: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Sayt hesabınla daxil ol.") }
    val uriHandler = LocalUriHandler.current

    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(Color(0xFF211039), Night, Color(0xFF100D1B)))
        ).padding(22.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.vexoria_logo),
                contentDescription = "Vexoria Launcher logo",
                modifier = Modifier.size(112.dp)
            )
            Spacer(Modifier.height(18.dp))
            LanguagePicker(language = language, onLanguageChange = onLanguageChange)
            Spacer(Modifier.height(14.dp))
            Text("VEXORIA", fontSize = 30.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
            Text("MINECRAFT JAVA LAUNCHER", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(28.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Panel.copy(alpha = 0.96f)),
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(when (language) { AppLanguage.ENGLISH -> "Sign in"; AppLanguage.Azerbaijan -> "Hesabına daxil ol"; AppLanguage.Turkish -> "Hesabına giriş yap" }, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text(when (language) { AppLanguage.ENGLISH -> "Use the account you registered on the Vexoria website."; AppLanguage.Azerbaijan -> "Vexoria saytında qeydiyyatdan keçdiyin hesabı istifadə et."; AppLanguage.Turkish -> "Vexoria sitesinde kayıt olduğun hesabı kullan." }, color = Muted, fontSize = 13.sp)
                    TextButton(onClick = { uriHandler.openUri(VEXORIA_SITE_URL) }, contentPadding = PaddingValues(0.dp)) {
                        Text(when (language) { AppLanguage.ENGLISH -> "Register at: site.vexoriamc.xyz"; AppLanguage.Azerbaijan -> "Qeydiyyat saytı: site.vexoriamc.xyz"; AppLanguage.Turkish -> "Kayıt ol: site.vexoriamc.xyz" }, color = Purple, fontSize = 12.sp)
                    }
                    OutlinedTextField(
                        value = username, onValueChange = { username = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text(when (language) { AppLanguage.ENGLISH -> "Username or email"; AppLanguage.Azerbaijan -> "İstifadəçi adı və ya e-poçt"; AppLanguage.Turkish -> "Kullanıcı adı veya e-posta" }) },
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = password, onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text(when (language) { AppLanguage.ENGLISH -> "Password"; AppLanguage.Azerbaijan -> "Şifrə"; AppLanguage.Turkish -> "Şifre" }) },
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Button(
                        onClick = { message = "Sayt ünvanı əlavə edildi. Giriş sistemi sayt hazır olduqdan sonra qoşulacaq." },
                        enabled = username.isNotBlank() && password.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Text(when (language) { AppLanguage.ENGLISH -> "SIGN IN"; AppLanguage.Azerbaijan -> "DAXİL OL"; AppLanguage.Turkish -> "GİRİŞ YAP" }, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Default.ArrowForward, null)
                    }
                    Text(message, color = Color(0xFFC7A8FF), fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(when (language) { AppLanguage.ENGLISH -> "REGISTRATION IS ONLY ON THE VEXORIA WEBSITE"; AppLanguage.Azerbaijan -> "QEYDİYYAT YALNIZ VEXORIA SAYTINDA"; AppLanguage.Turkish -> "KAYIT SADECE VEXORIA WEB SİTESİNDE" }, color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
            TextButton(onClick = onAdminClick) {
                Icon(Icons.Default.AdminPanelSettings, null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
                Text("ADMIN GİRİŞİ", fontWeight = FontWeight.Bold)
            }
        }
    }
}


@Composable
private fun AdminLoginScreen(onBack: () -> Unit, onOpenPanel: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Admin hesabı ilə daxil ol.") }
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF211039), Night, Color(0xFF100D1B)))).padding(24.dp), contentAlignment = Alignment.Center) {
        Card(Modifier.widthIn(max = 440.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("VEXORIA ADMIN", fontSize = 22.sp, fontWeight = FontWeight.Black)
                OutlinedTextField(username, { username = it }, Modifier.fillMaxWidth(), label = { Text("Admin istifadəçi adı") }, singleLine = true)
                OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Şifrə") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
                Text(message, color = Color(0xFFFFC76B), fontSize = 12.sp)
                Button(onClick = { message = "Admin API hələ yerləşdirilməyib. Təhlükəsizlik üçün giriş serverə qoşulmadan aktiv edilmir." }, modifier = Modifier.fillMaxWidth(), enabled = username.isNotBlank() && password.isNotBlank()) { Text("DAXİL OL") }
                OutlinedButton(onClick = onOpenPanel, modifier = Modifier.fillMaxWidth()) { Text("PANEL ÖNİZLƏMƏSİ") }
                TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("GERİ") }
            }
        }
    }
}

@Composable
private fun AdminThemePanel(onBack: () -> Unit) {
    val themes = listOf(
        "Klassik Vexoria", "Yeni il", "Cadılar bayramı", "Novruz", "Yay", "Qış", "Ramazan",
        "Qurban bayramı", "Milad", "Pasxa", "Sevgililər günü", "28 May – Müstəqillik günü",
        "8 Noyabr – Zəfər günü", "31 Dekabr – Həmrəylik günü", "29 Oktyabr – Respublika bayramı",
        "23 Aprel – Uşaqlar bayramı", "19 May – Gənclik və idman bayramı"
    )
    var selected by remember { mutableStateOf("Klassik Vexoria") }
    Column(Modifier.fillMaxSize().background(Night).verticalScroll(rememberScrollState()).padding(22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ADMIN • LAUNCHER TEMALARI", Modifier.weight(1f), color = Purple, fontWeight = FontWeight.Black, fontSize = 20.sp)
            TextButton(onClick = onBack) { Text("GERİ") }
        }
        Text("Adminin seçdiyi tema bütün istifadəçilərin launcher görünüşünə tətbiq olunacaq.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(14.dp))
        themes.forEach { title ->
            Card(Modifier.fillMaxWidth().padding(bottom = 7.dp).clickable { selected = title }, colors = CardDefaults.cardColors(containerColor = if (selected == title) Color(0xFF382253) else Panel), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (selected == title) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked, null, tint = Purple)
                    Spacer(Modifier.width(10.dp))
                    Text(title, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Text("Seçilən tema: " + selected, color = Color.White)
        Text("Qlobal yadda saxlama üçün admin API-nin yerləşdirilməsi və giriş bağlantısı lazımdır.", color = Color(0xFFFFC76B), fontSize = 12.sp)
    }
}



@Composable
private fun VexoriaLabScreen() {
    var issue by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("Xətanı axtar: məsələn, crash, black screen, out of memory, mod conflict.") }
    var javaReady by remember { mutableStateOf(false) }
    var versionReady by remember { mutableStateOf(false) }
    var storageReady by remember { mutableStateOf(false) }
    val fixes = listOf(
        "black screen" to "Qrafika modlarını müvəqqəti söndür, renderer və Java uyğunluğunu yoxla. Modları bir-bir aktivləşdirərək səbəbi tap.",
        "crash" to "Oyunun crash hesabatını yoxla. Minecraft versiyası, mod loader və mod versiyalarının eyni olduğuna əmin ol.",
        "out of memory" to "Yaddaş limitini cihazın imkanlarına uyğun saxla. RAM-in hamısını launcher-ə ayırma və ağır shader-ləri söndür.",
        "mod conflict" to "Modları eyni loader və Minecraft versiyası üçün seç. Son əlavə etdiyin modları bir-bir yoxla.",
        "login" to "İnternet bağlantısını, hesab məlumatlarını və xidmətin vəziyyətini yoxla. Şifrəni heç kimlə paylaşma.",
        "connection" to "Server ünvanını və portu yoxla, sonra internet bağlantısını sına. Server texniki xidmətdə ola bilər."
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageHeading("VEXORIA LAB", "Launcher daxilində ağıllı alətlər və test mərkəzi.")
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BuildCircle, null, tint = Purple, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(9.dp))
                    Text("QUICK FIX · Xəta köməkçisi", fontWeight = FontWeight.Bold)
                }
                OutlinedTextField(value = issue, onValueChange = { issue = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Xətanı yaz (məs. black screen)") })
                Button(onClick = {
                    val match = fixes.firstOrNull { issue.contains(it.first, ignoreCase = true) }
                    result = match?.second ?: "Bu xəta üçün hazır izah tapılmadı. Xəta mesajını tam yaz və ya Vexoria AI bölməsində soruş."
                }, enabled = issue.isNotBlank()) { Icon(Icons.Default.Search, null); Spacer(Modifier.width(7.dp)); Text("HƏLLİ AXTAR") }
                Text(result, color = Muted, fontSize = 12.sp)
            }
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("SMART SETUP · Başlanğıc yoxlaması", fontWeight = FontWeight.Bold)
                Text("Oyuna başlamazdan əvvəl bunları yoxla.", color = Muted, fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(javaReady, { javaReady = it }); Text("Uyğun Java runtime hazırdır") }
                Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(versionReady, { versionReady = it }); Text("Minecraft versiyası seçilib") }
                Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(storageReady, { storageReady = it }); Text("Yaddaşda kifayət qədər boş yer var") }
                val done = listOf(javaReady, versionReady, storageReady).count { it }
                LinearProgressIndicator(progress = { done / 3f }, modifier = Modifier.fillMaxWidth(), color = Purple)
                Text("$done / 3 yoxlama tamamlandı", color = Muted, fontSize = 11.sp)
            }
        }
        FeatureCard("Mod uyğunluğu", "Minecraft versiyası və mod loader məlumatlarını müqayisə edən yoxlayıcı növbəti mərhələdə canlı kataloqa bağlanacaq.", Icons.Default.Extension)
        FeatureCard("Crash analizatoru", "Crash hesabatını AI-yə göndərərək səbəbini izah etdirmək üçün Vexoria AI bağlantısı tələb olunur.", Icons.Default.BugReport)
        InfoNote("Quick Fix və başlanğıc yoxlaması hazırda internet olmadan işləyir. Canlı mod yoxlaması və crash analizi server bağlantısı tələb edir.")
    }
}

@Composable
private fun PlayerAiScreen() {
    var prompt by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("Salam! Mən Vexoria AI-yam. Minecraft və VexoriaLauncher barədə suallarını verə bilərsən.") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageHeading("Vexoria AI", "Minecraft və launcher üçün ağıllı köməkçi.")
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Text(answer, Modifier.padding(18.dp), color = Color.White)
        }
        OutlinedTextField(
            value = prompt, onValueChange = { prompt = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text("Sualını yaz...") }, minLines = 2, maxLines = 4
        )
        Button(
            onClick = {
                val question = prompt.trim()
                if (question.isNotEmpty() && !busy) {
                    busy = true
                    scope.launch {
                        answer = withContext(Dispatchers.IO) {
                            try {
                                if (ADMIN_API_BASE_URL.isBlank()) {
                                    "Vexoria AI interfeysi hazırdır. Cavabların işləməsi üçün Cloudflare Worker yerləşdirilməli və API ünvanı tətbiqə əlavə edilməlidir."
                                } else {
                                    val connection = (URL(ADMIN_API_BASE_URL.trimEnd('/') + "/api/ai/chat").openConnection() as HttpURLConnection)
                                    connection.requestMethod = "POST"
                                    connection.connectTimeout = 15000
                                    connection.readTimeout = 45000
                                    connection.doOutput = true
                                    connection.setRequestProperty("Content-Type", "application/json")
                                    connection.outputStream.use { it.write(JSONObject().put("message", question).toString().toByteArray(Charsets.UTF_8)) }
                                    val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
                                    val raw = stream.bufferedReader().use { it.readText() }
                                    connection.disconnect()
                                    val result = JSONObject(raw)
                                    if (result.has("answer")) result.getString("answer") else result.optString("error", "AI sorğusu alınmadı.")
                                }
                            } catch (_: Exception) {
                                "AI serverinə qoşulmaq mümkün olmadı. Server bağlantısını yoxla."
                            }
                        }
                        prompt = ""
                        busy = false
                    }
                }
            },
            enabled = prompt.isNotBlank() && !busy
        ) {
            Icon(Icons.Default.AutoAwesome, null)
            Spacer(Modifier.width(8.dp))
            Text(if (busy) "Düşünür..." else "VEXORIA AI-A GÖNDƏR")
        }
        Text("AI cavabları avtomatik yaradılır; vacib məlumatları yoxlamaq lazımdır.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun LauncherHome(language: AppLanguage, onLanguageChange: (AppLanguage) -> Unit, onLogout: () -> Unit) {
    var selected by remember { mutableStateOf("Home") }
    var modSearch by remember { mutableStateOf("") }
    var modCategory by remember { mutableStateOf("Hamısı") }
    val sections = listOf("Home", "Vexoria AI", "Vexoria Lab", "Versions", "Mods", "Skins", "Capes", "Controls", "Performance", "Settings")
    val scroll = rememberScrollState()

    Row(Modifier.fillMaxSize().background(Night)) {
        NavigationRail(containerColor = Panel, contentColor = Color.White) {
            Spacer(Modifier.height(12.dp))
            Text("V", color = Purple, fontSize = 25.sp, fontWeight = FontWeight.Black,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp))
            sections.forEach { item ->
                NavigationRailItem(
                    selected = selected == item,
                    onClick = { selected = item },
                    icon = {
                        Icon(
                            when (item) {
                                "Versions" -> Icons.Default.Extension
                                "Mods" -> Icons.Default.GridView
                                "Skins" -> Icons.Default.Face
                                "Capes" -> Icons.Default.Layers
                                "Controls" -> Icons.Default.Gamepad
                                "Performance" -> Icons.Default.Speed
                                "Settings" -> Icons.Default.Settings
                                "Vexoria AI" -> Icons.Default.AutoAwesome
                                "Vexoria Lab" -> Icons.Default.Science
                                else -> Icons.Default.Home
                            }, contentDescription = item
                        )
                    },
                    label = { Text(sectionLabel(item, language), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, "Çıxış") }
        }

        Column(
            Modifier.weight(1f).fillMaxHeight().verticalScroll(scroll).padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("VEXORIA", color = Purple, fontWeight = FontWeight.Black, letterSpacing = 3.sp, fontSize = 20.sp)
                    Text("Minecraft Java Launcher", color = Muted, fontSize = 11.sp)
                }
                LanguagePicker(language = language, onLanguageChange = onLanguageChange)
                Spacer(Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(50), color = Color(0xFF302047)) {
                    Row(Modifier.padding(horizontal = 11.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, null, tint = Purple, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Oyunçu", fontSize = 11.sp)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))

            when (selected) {
                "Home" -> {
                    Text("Salam, oyunçu!", fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Text("Macərana hazırlaş.", color = Muted)
                    Spacer(Modifier.height(20.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(25.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF241638))
                    ) {
                        Column(Modifier.padding(22.dp)) {
                            Text("VEXORIA NETWORK", color = Color(0xFFD6B7FF), fontSize = 10.sp, letterSpacing = 2.sp)
                            Spacer(Modifier.height(7.dp))
                            Text("Minecraft dünyasına xoş gəlmisən", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                            Text("Server ünvanları oyun daxilində Çoxoyunculu bölməsində görünəcək.", color = Muted, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Panel)
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Text("OYUN", color = Purple, fontSize = 10.sp, letterSpacing = 2.sp)
                            Spacer(Modifier.height(7.dp))
                            Text("Minecraft Java hələ quraşdırılmayıb", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("Versiya seçimi və oyun mühərriki növbəti mərhələdə qoşulacaq.", color = Muted, fontSize = 12.sp)
                            Spacer(Modifier.height(13.dp))
                            Button(onClick = { selected = "Versions" }) {
                                Icon(Icons.Default.Download, null)
                                Spacer(Modifier.width(7.dp))
                                Text("Versiya seç")
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("SÜRƏTLİ KEÇİD", color = Purple, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(10.dp))
                    val shortcuts = listOf(
                        "Mods" to Icons.Default.GridView,
                        "Skins" to Icons.Default.Face,
                        "Capes" to Icons.Default.Layers,
                        "Performance" to Icons.Default.Speed
                    )
                    shortcuts.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { (name, icon) ->
                                Card(
                                    modifier = Modifier.weight(1f).padding(bottom = 10.dp),
                                    onClick = { selected = name },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = Panel)
                                ) {
                                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                        Icon(icon, null, tint = Purple)
                                        Spacer(Modifier.height(8.dp))
                                        Text(name, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }

                "Vexoria AI" -> {
                    PlayerAiScreen()
                }

                "Vexoria Lab" -> { VexoriaLabScreen() }

                "Versions" -> {
                    PageHeading("Versiyalar", "Minecraft Java versiyanı idarə et.")
                    FeatureCard("Versiya kataloqu", "Release, Snapshot və köhnə versiyalar üçün siyahı hazırlanacaq.", Icons.Default.Extension)
                    FeatureCard("Quraşdırılmış versiyalar", "Endirilmiş oyun profilləri burada görünəcək.", Icons.Default.Folder)
                }

                "Mods" -> {
                    PageHeading("Mod mərkəzi", "Modlarını axtar və kateqoriyalara görə seç.")
                    OutlinedTextField(
                        value = modSearch, onValueChange = { modSearch = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("Mod axtar") },
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        shape = RoundedCornerShape(15.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf("Hamısı", "Modrinth", "CurseForge").forEach { category ->
                            FilterChip(
                                selected = modCategory == category,
                                onClick = { modCategory = category },
                                label = { Text(category, fontSize = 11.sp) }
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    FeatureCard("Mod kataloqu", "Axtarış: ${modSearch.ifBlank { "bütün modlar" }} · Mənbə: $modCategory. Canlı Modrinth və CurseForge nəticələri üçün API bağlantısı lazımdır.", Icons.Default.GridView)
                    InfoNote("Modları təhlükəsiz endirmək və quraşdırmaq üçün kataloq API-si və Minecraft fayl idarəetməsi qoşulmalıdır.")
                }

                "Skins" -> {
                    PageHeading("Skin studiyası", "Minecraft personajının görünüşünü dəyiş.")
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Panel)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                Modifier.size(112.dp).background(
                                    Brush.linearGradient(listOf(Color(0xFF4B2A70), Color(0xFF21162F))),
                                    RoundedCornerShape(22.dp)
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(66.dp))
                            }
                            Spacer(Modifier.height(12.dp))
                            Text("Skin önizləməsi", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Seçilmiş skin burada görünəcək.", color = Muted, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    FeatureCard("Skin qalereyası", "Öz skinlərini və hazır skinləri burada saxla.", Icons.Default.Collections)
                    FeatureCard("Skin yüklə", "PNG skin faylı seçmə funksiyası əlavə olunacaq.", Icons.Default.FileUpload)
                }

                "Capes" -> {
                    PageHeading("Pelerinlər", "Personajına pelerin görünüşü əlavə et.")
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Panel)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Layers, null, tint = Purple, modifier = Modifier.size(58.dp))
                            Spacer(Modifier.height(10.dp))
                            Text("Pelerin önizləməsi", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Seçilmiş pelerin burada göstəriləcək.", color = Muted, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    FeatureCard("Pelerin qalereyası", "Mövcud pelerinləri seçmək üçün qalereya hazırlanacaq.", Icons.Default.Collections)
                    FeatureCard("Pelerin əlavə et", "Pelerin faylı və hesab dəstəyi qoşulandan sonra aktiv olacaq.", Icons.Default.AddPhotoAlternate)
                }

                "Controls" -> { ControlsStudio() }

                "Performance" -> {
                    PageHeading("FPS və performans", "Telefonuna uyğun oyun parametrləri.")
                    FeatureCard("Yaddaş (RAM)", "Yaddaş limiti seçimi oyun mühərriki inteqrasiyası ilə aktivləşəcək.", Icons.Default.Memory)
                    FeatureCard("Qrafika", "Render məsafəsi, qrafika və effekt profilləri əlavə olunacaq.", Icons.Default.Tune)
                    FeatureCard("Sürətli profil", "Aşağı gecikmə və daha yüngül qrafika profili hazırlanacaq.", Icons.Default.Speed)
                }

                else -> {
                    PageHeading("Ayarlar", "Vexoria Launcher parametrləri.")
                    FeatureCard("Görünüş", "Qaranlıq bənövşəyi Vexoria mövzusu.", Icons.Default.Palette)
                    FeatureCard("Hesab", "Sayt hesabı ilə giriş sistemi backend hazır olduqda qoşulacaq.", Icons.Default.Person)
                    FeatureCard("Haqqında", "Vexoria Launcher · ilkin versiya.", Icons.Default.Info)
                    OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Logout, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Hesabdan çıx")
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
            Text("VEXORIA LAUNCHER • İLKİN İNTERFEYS", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun PageHeading(title: String, subtitle: String) {
    Text(title, fontSize = 27.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(4.dp))
    Text(subtitle, color = Muted, fontSize = 13.sp)
    Spacer(Modifier.height(20.dp))
}

@Composable
private fun FeatureCard(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 11.dp),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Purple, modifier = Modifier.size(27.dp))
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(description, color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun InfoNote(message: String) {
    Surface(color = Color(0xFF211A2D), shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Info, null, tint = Purple, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(9.dp))
            Text(message, color = Muted, fontSize = 11.sp)
        }
    }
}


@Composable
private fun LanguagePicker(language: AppLanguage, onLanguageChange: (AppLanguage) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp), shape = RoundedCornerShape(12.dp)) {
            Icon(Icons.Default.Language, contentDescription = "Language", modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(language.label, fontSize = 11.sp, maxLines = 1)
            Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            AppLanguage.values().forEach { option ->
                DropdownMenuItem(text = { Text(option.label) }, onClick = { onLanguageChange(option); expanded = false }, leadingIcon = { if (option == language) Icon(Icons.Default.Check, null, tint = Purple) })
            }
        }
    }
}

private fun sectionLabel(section: String, language: AppLanguage): String = when (language) {
    AppLanguage.ENGLISH -> when (section) { "Home" -> "Home"; "Vexoria Lab" -> "Vexoria Lab"; "Versions" -> "Versions"; "Mods" -> "Mods"; "Skins" -> "Skins"; "Capes" -> "Capes"; "Controls" -> "Controls"; "Performance" -> "Performance"; else -> "Settings" }
    AppLanguage.Azerbaijan -> when (section) { "Home" -> "Ana səhifə"; "Vexoria Lab" -> "Vexoria Lab"; "Versions" -> "Versiyalar"; "Mods" -> "Modlar"; "Skins" -> "Skinlər"; "Capes" -> "Pelerinlər"; "Controls" -> "İdarəetmə"; "Performance" -> "Performans"; else -> "Ayarlar" }
    AppLanguage.Turkish -> when (section) { "Home" -> "Ana sayfa"; "Vexoria Lab" -> "Vexoria Lab"; "Versions" -> "Sürümler"; "Mods" -> "Modlar"; "Skins" -> "Skinler"; "Capes" -> "Pelerinler"; "Controls" -> "Kontroller"; "Performance" -> "Performans"; else -> "Ayarlar" }
}

@Composable
private fun ControlsStudio() {
    var layout by remember { mutableStateOf("VEXORIA PRO") }
    var joystickSize by remember { mutableFloatStateOf(58f) }
    var buttonSize by remember { mutableFloatStateOf(54f) }
    var opacity by remember { mutableFloatStateOf(85f) }
    var keyboardOpen by remember { mutableStateOf(false) }
    var selectedButtons by remember { mutableStateOf(setOf("JUMP", "ATTACK", "USE", "SNEAK", "SPRINT", "INVENTORY", "CHAT", "DROP", "SWAP", "PERSPECTIVE", "MENU", "SHOP", "HOME", "SPAWN", "QUEST")) }
    val availableButtons = listOf("JUMP", "ATTACK", "USE", "SNEAK", "SPRINT", "INVENTORY", "CHAT", "DROP", "SWAP", "PERSPECTIVE", "PAUSE", "SCREENSHOT", "MENU", "SHOP", "HOME", "SPAWN", "QUEST")
    PageHeading("VEXORIA CONTROL LAB", "Joystikini və oyun düymələrini öz üslubunda qur.")
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF211631))) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("TOUCH HUD • LIVE PREVIEW", color = Color(0xFFD7B8FF), fontSize = 10.sp, letterSpacing = 1.5.sp)
                    Text("Minecraft • Vexoria Network HUD", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
                Surface(color = Color(0xFF392454), shape = RoundedCornerShape(30.dp)) {
                    Text("CUSTOM", modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = Color(0xFFE1CCFF), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth().height(255.dp).background(Brush.linearGradient(listOf(Color(0xFF29223B), Color(0xFF11101A))), RoundedCornerShape(18.dp)).padding(12.dp)) {
                Text("VEXORIA • HUD", color = Color(0xFF6F6680), fontSize = 9.sp, modifier = Modifier.align(Alignment.TopCenter))
                Row(
                    modifier = Modifier.align(Alignment.TopStart).padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HudTopKey("ESC")
                    HudTopKey("CHAT")
                    HudTopKey("TAB")
                    HudTopKey(if (keyboardOpen) "×" else "...") { keyboardOpen = !keyboardOpen }
                }
                if (keyboardOpen) {
                    KeyboardPreview(
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 34.dp),
                        onClose = { keyboardOpen = false }
                    )
                }
                Box(Modifier.align(Alignment.BottomStart).padding(start = 7.dp, bottom = 8.dp)) { JoystickPreview(size = joystickSize.dp) }
                Column(Modifier.align(Alignment.TopEnd).padding(end = 3.dp, top = 24.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if ("MENU" in selectedButtons) HudButton("MENU", buttonSize.dp * 0.62f, opacity / 100f)
                        if ("SHOP" in selectedButtons) HudButton("SHOP", buttonSize.dp * 0.62f, opacity / 100f)
                        if ("QUEST" in selectedButtons) HudButton("QUEST", buttonSize.dp * 0.62f, opacity / 100f)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if ("HOME" in selectedButtons) HudButton("HOME", buttonSize.dp * 0.62f, opacity / 100f)
                        if ("SPAWN" in selectedButtons) HudButton("SPAWN", buttonSize.dp * 0.62f, opacity / 100f)
                    }
                }
                Column(Modifier.align(Alignment.BottomEnd).padding(end = 5.dp, bottom = 7.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if ("SNEAK" in selectedButtons) HudButton("SNEAK", buttonSize.dp * 0.72f, opacity / 100f)
                        if ("SPRINT" in selectedButtons) HudButton("RUN", buttonSize.dp * 0.72f, opacity / 100f)
                        if ("JUMP" in selectedButtons) HudButton("JUMP", buttonSize.dp, opacity / 100f)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if ("INVENTORY" in selectedButtons) HudButton("BAG", buttonSize.dp * 0.72f, opacity / 100f)
                        if ("USE" in selectedButtons) HudButton("USE", buttonSize.dp, opacity / 100f)
                        if ("ATTACK" in selectedButtons) HudButton("HIT", buttonSize.dp * 1.12f, opacity / 100f)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        if ("CHAT" in selectedButtons) HudButton("CHAT", buttonSize.dp * 0.58f, opacity / 100f)
                        if ("DROP" in selectedButtons) HudButton("DROP", buttonSize.dp * 0.58f, opacity / 100f)
                        if ("SWAP" in selectedButtons) HudButton("SWAP", buttonSize.dp * 0.58f, opacity / 100f)
                        if ("PERSPECTIVE" in selectedButtons) HudButton("VIEW", buttonSize.dp * 0.58f, opacity / 100f)
                    }
                }
                Text("PREVIEW ONLY", color = Color(0xFF827A91), fontSize = 8.sp, modifier = Modifier.align(Alignment.TopEnd))
            }
            Spacer(Modifier.height(10.dp))
            Text("Bu, launcher daxilində idarəetmə dizaynının önizləməsidir. Oyunda işləməsi Minecraft mühərrikinə qoşulanda aktivləşəcək.", color = Muted, fontSize = 11.sp)
        }
    }
    Spacer(Modifier.height(16.dp))
    Text("HAZIR DÜZÜLÜŞLƏR", color = Purple, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    Spacer(Modifier.height(9.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        listOf("VEXORIA PRO", "CLAW", "SIMPLE").forEach { preset -> FilterChip(selected = layout == preset, onClick = { layout = preset }, label = { Text(preset, fontSize = 10.sp) }) }
    }
    FeatureCard("Seçilmiş profil: ${layout}", "Özəl HUD düzülüşünü bu profildə saxlamaq funksiyası sonrakı mərhələdə qoşulacaq.", Icons.Default.Tune)
    Text("DÜYMƏ KİTİ", color = Purple, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    Text("Önizləmədə göstərmək istədiyin düymələri seç.", color = Muted, fontSize = 11.sp)
    Spacer(Modifier.height(8.dp))
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.padding(14.dp)) {
            availableButtons.chunked(3).forEach { group ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    group.forEach { key ->
                        FilterChip(selected = key in selectedButtons, onClick = { selectedButtons = if (key in selectedButtons) selectedButtons - key else selectedButtons + key }, label = { Text(key, fontSize = 9.sp) }, modifier = Modifier.weight(1f))
                    }
                    repeat(3 - group.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    Text("ÖLÇÜ VƏ ŞƏFFAFLIQ", color = Purple, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    SettingSlider("Joystick ölçüsü", joystickSize, 42f, 78f, { joystickSize = it }, "${joystickSize.toInt()}%")
    SettingSlider("Düymə ölçüsü", buttonSize, 38f, 72f, { buttonSize = it }, "${buttonSize.toInt()}%")
    SettingSlider("HUD şəffaflığı", opacity, 25f, 100f, { opacity = it }, "${opacity.toInt()}%")
    OutlinedButton(onClick = {
        layout = "VEXORIA PRO"
        joystickSize = 58f
        buttonSize = 54f
        opacity = 85f
        selectedButtons = setOf("JUMP", "ATTACK", "USE", "SNEAK", "SPRINT", "INVENTORY", "CHAT", "DROP", "SWAP", "PERSPECTIVE", "MENU", "SHOP", "HOME", "SPAWN", "QUEST")
    }, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Default.RestartAlt, null)
        Spacer(Modifier.width(8.dp))
        Text("Standart düzülüşü bərpa et")
    }
}

@Composable
private fun HudTopKey(label: String, onClick: (() -> Unit)? = null) {
    Box(
        Modifier
            .height(25.dp)
            .width(if (label == "...") 34.dp else 42.dp)
            .background(Color(0xFF241536), RoundedCornerShape(6.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun KeyboardPreview(modifier: Modifier = Modifier, onClose: () -> Unit) {
    Column(
        modifier.fillMaxWidth()
            .background(Color(0xF20D0A17), RoundedCornerShape(9.dp))
            .padding(5.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            listOf("1","2","3","4","5","6","7","8","9","0","-","=").forEach {
                KeyboardKey(it, Modifier.weight(1f))
            }
            KeyboardKey("⌫", Modifier.weight(1.35f))
            KeyboardKey("×", Modifier.width(20.dp), onClick = onClose)
        }
        listOf("QWERTYUIOP[]\\", "ASDFGHJKL;'").forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                row.forEach { key -> KeyboardKey(key.toString(), Modifier.weight(1f)) }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            listOf("SHIFT","Z","X","C","V","B","N","M",",",".","/","ENTER").forEach {
                KeyboardKey(it, Modifier.weight(if (it.length > 1) 1.55f else 1f))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            listOf("CTRL","WIN","ALT","SPACE","ALT","FN","☰","CTRL").forEach {
                KeyboardKey(it, Modifier.weight(if (it == "SPACE") 3f else 1f))
            }
        }
    }
}

@Composable
private fun KeyboardKey(label: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    Box(
        modifier.height(19.dp)
            .background(Color(0xFF292338), RoundedCornerShape(4.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun JoystickPreview(size: androidx.compose.ui.unit.Dp) {
    Box(Modifier.size(size * 1.55f).background(Color(0x553F3650), RoundedCornerShape(100.dp)), contentAlignment = Alignment.Center) {
        Box(Modifier.size(size * 1.12f).background(Color(0x664F4562), RoundedCornerShape(100.dp)), contentAlignment = Alignment.Center) {
            Box(Modifier.size(size * 0.62f).background(Brush.linearGradient(listOf(Color(0xFFB889FF), Color(0xFF6C3DB0))), RoundedCornerShape(100.dp)))
        }
        Text("✥", color = Color.White.copy(alpha = 0.75f), fontSize = 17.sp)
    }
}

@Composable
private fun HudButton(label: String, size: androidx.compose.ui.unit.Dp, opacity: Float = 0.85f) {
    val serverAction = label in setOf("MENU", "SHOP", "QUEST", "HOME", "SPAWN")
    Box(Modifier.size(size).background(if (serverAction) Color(0xFF8A5AC8).copy(alpha = opacity) else Color(0xFF41404B).copy(alpha = opacity), RoundedCornerShape(7.dp)), contentAlignment = Alignment.Center) {
        Text(label, color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun SettingSlider(title: String, value: Float, min: Float, max: Float, onChange: (Float) -> Unit, valueText: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium, fontSize = 13.sp)
            Text(valueText, color = Purple, fontSize = 12.sp)
        }
        Slider(value = value, onValueChange = onChange, valueRange = min..max)
    }
}
