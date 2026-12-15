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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF090811)
private val Panel = Color(0xFF171323)
private val Purple = Color(0xFF9B5CFF)
private val Muted = Color(0xFFAAA3B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VexoriaApp() }
    }
}

@Composable
private fun VexoriaApp() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var register by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Purple,
        background = Night,
        surface = Panel,
        onPrimary = Color.White,
        onBackground = Color.White,
        onSurface = Color.White
    )) {
        if (isLoggedIn) LauncherHome(onLogout = { isLoggedIn = false })
        else AuthScreen(
            register = register,
            onToggle = { register = !register },
            onContinue = { isLoggedIn = true }
        )
    }
}

@Composable
private fun AuthScreen(
    register: Boolean,
    onToggle: () -> Unit,
    onContinue: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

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
                    Text(if (register) "Hesab yarat" else "Xoş gəlmisən!", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (register) "Vexoria dünyasına qoşul." else "Davam etmək üçün hesabına daxil ol.",
                        color = Muted, fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = username, onValueChange = { username = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("İstifadəçi adı") },
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        shape = RoundedCornerShape(14.dp)
                    )
                    if (register) {
                        OutlinedTextField(
                            value = email, onValueChange = { email = it },
                            modifier = Modifier.fillMaxWidth(), singleLine = true,
                            label = { Text("E-poçt") },
                            leadingIcon = { Icon(Icons.Default.Email, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                    OutlinedTextField(
                        value = password, onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("Şifrə") },
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Button(
                        onClick = onContinue,
                        enabled = username.isNotBlank() && password.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Text(if (register) "HESAB YARAT" else "DAXİL OL", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Default.ArrowForward, null)
                    }
                    TextButton(onClick = onToggle, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        Text(
                            if (register) "Artıq hesabın var? Daxil ol" else "Hesabın yoxdur? Qeydiyyatdan keç",
                            color = Color(0xFFC7A8FF)
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("İLK PROTOTİP • HESAB SİSTEMİ HƏLƏ QOŞULMAYIB", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun LauncherHome(onLogout: () -> Unit) {
    var selected by remember { mutableStateOf("Home") }
    val sections = listOf("Home", "Versions", "Mods", "Skins", "Settings")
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
            val detail = when (selected) {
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
