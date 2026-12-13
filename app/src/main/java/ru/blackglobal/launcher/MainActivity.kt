package ru.blackglobal.launcher

import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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

private val Background = Color(0xFF090909)
private val SurfaceDark = Color(0xFF171717)
private val AccentRed = Color(0xFFE53935)
private val Muted = Color(0xFF9B9B9B)

class MainActivity : ComponentActivity() {
    // Replace only after verifying the official game's Android package ID.
    private val officialGamePackage = "com.storm.russia"
    private val gameInstalled = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        gameInstalled.value = isGameInstalled()
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = AccentRed,
                    background = Background,
                    surface = SurfaceDark
                )
            ) {
                LauncherHome(
                    gameInstalled = gameInstalled.value,
                    onPlay = { launchOfficialGame() },
                    onInstall = { showIntegrationNotice() },
                    onUpdate = { showIntegrationNotice() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        gameInstalled.value = isGameInstalled()
    }

    private fun isGameInstalled(): Boolean = try {
        packageManager.getApplicationInfo(officialGamePackage, 0)
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    private fun launchOfficialGame() {

        val launchIntent = packageManager.getLaunchIntentForPackage(officialGamePackage)
        if (launchIntent == null) {
            Toast.makeText(this, "Официальный клиент не найден. Установите игру.", Toast.LENGTH_LONG).show()
        } else {
            startActivity(launchIntent)
        }
    }

    private fun showIntegrationNotice() {
        Toast.makeText(
            this,
            "Интеграция ожидает официальный APK, package ID и источник обновлений.",
            Toast.LENGTH_LONG
        ).show()
    }
}

@Composable
private fun LauncherHome(
    gameInstalled: Boolean,
    onPlay: () -> Unit,
    onInstall: () -> Unit,
    onUpdate: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val contextForToast = androidx.compose.ui.platform.LocalContext.current
    val tabNames = listOf("Главная", "Серверы", "Обновления", "Профиль")
    val tabIcons = listOf(
        Icons.Default.Home,
        Icons.Default.Dns,
        Icons.Default.SystemUpdate,
        Icons.Default.Person
    )

    Scaffold(
        containerColor = Background,
        bottomBar = {
            NavigationBar(containerColor = SurfaceDark) {
                tabNames.forEachIndexed { index, name ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tabIcons[index], contentDescription = name) },
                        label = { Text(name, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AccentRed,
                            selectedTextColor = AccentRed,
                            indicatorColor = AccentRed.copy(alpha = 0.15f),
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(44.dp).background(AccentRed, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("BG", color = Color.White, fontWeight = FontWeight.Black, fontSize = 17.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("BLACK GLOBAL", fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Text("GAME LAUNCHER", fontSize = 10.sp, color = Muted, letterSpacing = 2.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Surface(color = Color(0xFF292016), shape = CircleShape) {
                        Text(
                            "SETUP",
                            color = Color(0xFFFFC266),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            item {
                Box(
                    modifier = Modifier.fillMaxWidth().height(178.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF581414), Color(0xFF211111), Color(0xFF111111))
                            ),
                            RoundedCornerShape(22.dp)
                        ).padding(20.dp)
                ) {
                    Column(Modifier.align(Alignment.CenterStart)) {
                        Text("ТВОЙ ГОРОД.", fontSize = 25.sp, fontWeight = FontWeight.Black)
                        Text("ТВОИ ПРАВИЛА.", fontSize = 25.sp, color = AccentRed, fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(9.dp))
                        Text("Добро пожаловать в Black Russia", color = Color.LightGray, fontSize = 12.sp)
                    }
                    Icon(
                        Icons.Default.LocationCity,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.09f),
                        modifier = Modifier.align(Alignment.CenterEnd).size(112.dp)
                    )
                }
            }

            item {
                SectionTitle("ИГРОВОЙ ЦЕНТР")
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SportsEsports, null, tint = AccentRed)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Black Russia", fontWeight = FontWeight.Bold)
                                Text(if (gameInstalled) "Игра установлена" else "Игра не обнаружена", color = if (gameInstalled) Color(0xFF75D69A) else Muted, fontSize = 12.sp)
                            }
                            Text("—", color = Muted)
                        }
                        Button(
                            onClick = onPlay,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentRed)
                        ) {
                            Icon(Icons.Default.PlayArrow, null)
                            Spacer(Modifier.width(8.dp))
                            Text("ИГРАТЬ", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        }
                        OutlinedButton(
                            onClick = onInstall,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Icon(Icons.Default.Download, null)
                            Spacer(Modifier.width(8.dp))
                            Text("ИСТОЧНИК УСТАНОВКИ НЕ ПОДКЛЮЧЁН")
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f).height(112.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        shape = RoundedCornerShape(18.dp),
                        onClick = { selectedTab = 1 }
                    ) {
                        Row(
                            Modifier.fillMaxSize().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Dns, null, tint = AccentRed, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("СЕРВЕРЫ", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                                Text("Выбрать игровой сервер", color = Muted, fontSize = 11.sp)
                            }
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Default.ChevronRight, null, tint = Muted)
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f).height(112.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        shape = RoundedCornerShape(18.dp),
                        onClick = { Toast.makeText(contextForToast, "Ссылки на официальные соцсети добавим после подтверждения адресов.", Toast.LENGTH_LONG).show() }
                    ) {
                        Row(
                            Modifier.fillMaxSize().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Groups, null, tint = AccentRed, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("СОЦСЕТИ", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                                Text("Новости и сообщество", color = Muted, fontSize = 11.sp)
                            }
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Default.ChevronRight, null, tint = Muted)
                        }
                    }
                }
            }

            item {
                SectionTitle("ОБНОВЛЕНИЯ")
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    onClick = onUpdate
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CloudDownload, null, tint = AccentRed)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Проверить обновления", fontWeight = FontWeight.SemiBold)
                            Text("Версия лаунчера 0.1.0", color = Muted, fontSize = 11.sp)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = Muted)
                    }
                }
            }

            item {
                SectionTitle("СОСТОЯНИЕ ПРОЕКТА")
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatusRow("Black Russia", if (gameInstalled) "Установлена" else "Не найдена")
                        StatusRow("Источник обновлений", "Не настроен")
                        StatusRow("Версия лаунчера", "0.1.0")
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        color = Muted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun StatusRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Muted, fontSize = 12.sp)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
