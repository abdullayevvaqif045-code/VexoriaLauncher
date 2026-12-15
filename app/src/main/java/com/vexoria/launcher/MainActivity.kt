package com.vexoria.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF090811)
private val Panel = Color(0xFF171323)
private val Purple = Color(0xFF9B5CFF)
private val Muted = Color(0xFFAAA3B8)
private const val VEXORIA_SITE_URL = "https://site.vexoriamc.xyz"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VexoriaApp() }
    }
}

@Composable
private fun VexoriaApp() {
    var isLoggedIn by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Purple,
        background = Night,
        surface = Panel,
        onPrimary = Color.White,
        onBackground = Color.White,
        onSurface = Color.White
    )) {
        if (isLoggedIn) LauncherHome(onLogout = { isLoggedIn = false })
        else AuthScreen(onContinue = { isLoggedIn = true })
    }
}

@Composable
private fun AuthScreen(onContinue: () -> Unit) {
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
            Box(
                modifier = Modifier.size(76.dp).background(
                    Brush.linearGradient(listOf(Purple, Color(0xFF5427A5))),
                    RoundedCornerShape(24.dp)
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.CatchingPokemon, null, tint = Color.White, modifier = Modifier.size(42.dp))
            }
            Spacer(Modifier.height(18.dp))
            Text("VEXORIA", fontSize = 30.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
            Text("MINECRAFT JAVA LAUNCHER", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(28.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Panel.copy(alpha = 0.96f)),
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Hesabına daxil ol", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("Vexoria saytında qeydiyyatdan keçdiyin hesabı istifadə et.", color = Muted, fontSize = 13.sp)
                    TextButton(onClick = { uriHandler.openUri(VEXORIA_SITE_URL) }, contentPadding = PaddingValues(0.dp)) {
                        Text("Qeydiyyat saytı: site.vexoriamc.xyz", color = Purple, fontSize = 12.sp)
                    }
                    OutlinedTextField(
                        value = username, onValueChange = { username = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("İstifadəçi adı və ya e-poçt") },
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = password, onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("Şifrə") },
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
                        Text("DAXİL OL", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Default.ArrowForward, null)
                    }
                    Text(message, color = Color(0xFFC7A8FF), fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("QEYDİYYAT YALNIZ VEXORIA SAYTINDA", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun LauncherHome(onLogout: () -> Unit) {
    var selected by remember { mutableStateOf("Home") }
    var selectedServer by remember { mutableStateOf("play.vexoriamc.xyz") }
    val sections = listOf("Home", "Servers", "Versions", "Mods", "Skins", "Settings")
    Row(Modifier.fillMaxSize().background(Night)) {
        NavigationRail(containerColor = Panel, contentColor = Color.White) {
            Spacer(Modifier.height(18.dp))
            Text("V", color = Purple, fontSize = 25.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(18.dp))
            sections.forEach { item ->
                NavigationRailItem(
                    selected = selected == item,
                    onClick = { selected = item },
                    icon = {
                        Icon(
                            when (item) {
                                "Servers" -> Icons.Default.Dns
                                "Versions" -> Icons.Default.Extension
                                "Mods" -> Icons.Default.GridView
                                "Skins" -> Icons.Default.Face
                                "Settings" -> Icons.Default.Settings
                                else -> Icons.Default.Home
                            }, contentDescription = item
                        )
                    },
                    label = { Text(item, fontSize = 10.sp) }
                )
            }
        }
        Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("VEXORIA", color = Purple, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    Text("Minecraft Java Launcher", color = Muted, fontSize = 12.sp)
                }
                IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, "Çıxış") }
            }
            Spacer(Modifier.height(28.dp))
            Text("Salam, oyunçu!", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Macərana hazırlaş.", color = Muted)
            Spacer(Modifier.height(24.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Panel)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("AVTOMATİK AÇILIŞ SERVERİ", color = Purple, fontSize = 10.sp, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Dünyanın ən qəşəng serveri", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("play.vexoriamc.xyz", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { selected = "Servers" }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Dns, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Server seç")
                    }
                    Text("Seçilmiş server: $selectedServer", color = Muted, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Panel)
            ) {
                Column(Modifier.padding(22.dp)) {
                    Text("MINECRAFT JAVA", color = Purple, fontSize = 11.sp, letterSpacing = 2.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Oyun hələ quraşdırılmayıb", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Növbəti mərhələdə versiya seçimi və oyun mühərriki əlavə olunacaq.", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = { selected = "Versions" }) {
                        Icon(Icons.Default.Download, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Versiyalara bax")
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
            Text(selected.uppercase(), color = Purple, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(10.dp))
            if (selected == "Servers") {
                Text("Server siyahısı", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                listOf("play.vexoriamc.xyz", "oyna.vexoriamc.xyz").forEach { address ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedServer == address) Color(0xFF302047) else Panel
                        ),
                        onClick = { selectedServer = address }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Dünyanın ən qəşəng serveri", fontWeight = FontWeight.Bold)
                                Text(address, color = Muted, fontSize = 12.sp)
                            }
                            if (selectedServer == address) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Seçilib", tint = Purple)
                            }
                        }
                    }
                }
                Text("İlkin server play.vexoriamc.xyz olaraq seçilib. Real qoşulma Minecraft mühərriki əlavə ediləndən sonra aktiv olacaq.", color = Muted, fontSize = 12.sp)
            }
            val detail = when (selected) {
                "Servers" -> "Server seçimi"
                "Versions" -> "Minecraft Java versiyalarının siyahısı növbəti mərhələdə qoşulacaq."
                "Mods" -> "Modrinth və CurseForge kataloqu hazırlanacaq."
                "Skins" -> "Skin seçimi və profil görünüşü hazırlanacaq."
                "Settings" -> "Yaddaş, Java və FPS parametrləri əlavə olunacaq."
                else -> "Vexoria Launcher-in ilkin idarəetmə paneli."
            }
            Text(detail, color = Muted, fontSize = 14.sp)
        }
    }
}
