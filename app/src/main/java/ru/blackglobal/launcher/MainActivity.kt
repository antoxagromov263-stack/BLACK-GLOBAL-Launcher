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

private val Bg = Color(0xFF08090C)
private val Panel = Color(0xFF14161C)
private val PanelRaised = Color(0xFF1C1F27)
private val Red = Color(0xFFFF3548)
private val TextMuted = Color(0xFF9297A5)
private val Green = Color(0xFF56D69A)

class MainActivity : ComponentActivity() {
    // Prefer the previously verified build, then try the official Play package.
    private val gamePackages = listOf("com.storm.russia", "com.launcher.brgame")
    private val installed = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installed.value = isGameInstalled()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Red,
                background = Bg,
                surface = Panel,
                onBackground = Color.White,
                onSurface = Color.White
            )) {
                BlackGlobalApp(
                    gameInstalled = installed.value,
                    onPlay = ::launchGame,
                    onInstall = { notice("Источник установки пока не настроен.") }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        installed.value = isGameInstalled()
    }

    private fun installedGamePackage(): String? = gamePackages.firstOrNull { pkg ->
        try {
            packageManager.getApplicationInfo(pkg, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    private fun isGameInstalled(): Boolean = installedGamePackage() != null

    private fun launchGame() {
        val pkg = installedGamePackage()
        val intent = pkg?.let(packageManager::getLaunchIntentForPackage)
        if (intent == null) notice("Совместимый клиент Black Russia не найден. Установите его из официального источника.")
        else startActivity(intent)
    }

    private fun notice(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}

@Composable
private fun BlackGlobalApp(
    gameInstalled: Boolean,
    onPlay: () -> Unit,
    onInstall: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Главная", "Сервер", "Обновления", "Профиль")
    val icons = listOf(Icons.Default.Home, Icons.Default.Dns, Icons.Default.SystemUpdate, Icons.Default.Person)

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = Color.White) {
                tabs.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Icon(icons[index], contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Red,
                            selectedTextColor = Red,
                            indicatorColor = Red.copy(alpha = 0.13f),
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                }
            }
        }
    ) { padding ->
        when (tab) {
            0 -> HomeScreen(padding, gameInstalled, onPlay, onInstall, { tab = 1 }, { tab = 2 })
            1 -> ServerScreen(padding)
            2 -> UpdatesScreen(padding)
            else -> ProfileScreen(padding, gameInstalled)
        }
    }
}

@Composable
private fun Page(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxSize().background(Bg).padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

@Composable
private fun BrandHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(46.dp).background(
                Brush.linearGradient(listOf(Red, Color(0xFF8F1425))),
                RoundedCornerShape(14.dp)
            ),
            contentAlignment = Alignment.Center
        ) {
            Text("BG", fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color.White)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text("BLACK GLOBAL", fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
            Text("COMMUNITY LAUNCHER", fontSize = 9.sp, color = TextMuted, letterSpacing = 2.sp)
        }
        Spacer(Modifier.weight(1f))
        Surface(color = Green.copy(alpha = 0.12f), shape = CircleShape) {
            Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).background(Green, CircleShape))
                Spacer(Modifier.width(6.dp))
                Text("LAUNCHER", color = Green, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun HomeScreen(
    padding: PaddingValues,
    gameInstalled: Boolean,
    onPlay: () -> Unit,
    onInstall: () -> Unit,
    openServers: () -> Unit,
    openUpdates: () -> Unit
) {
    Page(Modifier.padding(padding)) {
        BrandHeader()
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(15.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            item {
                Box(
                    Modifier.fillMaxWidth().height(170.dp).background(
                        Brush.linearGradient(listOf(Color(0xFF551522), Color(0xFF24121B), Color(0xFF171820))),
                        RoundedCornerShape(24.dp)
                    ).padding(22.dp)
                ) {
                    Column(Modifier.align(Alignment.CenterStart)) {
                        Text("ТВОЯ ИГРА.", fontSize = 27.sp, fontWeight = FontWeight.Black)
                        Text("ТВОЯ ИСТОРИЯ.", fontSize = 27.sp, fontWeight = FontWeight.Black, color = Red)
                        Spacer(Modifier.height(8.dp))
                        Text("Добро пожаловать в BLACK GLOBAL", color = Color(0xFFD4D5DA), fontSize = 12.sp)
                    }
                    Icon(Icons.Default.Bolt, null, tint = Color.White.copy(alpha = 0.08f), modifier = Modifier.align(Alignment.CenterEnd).size(118.dp))
                }
            }
            item {
                Text("ИГРОВОЙ ЦЕНТР", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(42.dp).background(Red.copy(alpha = 0.13f), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.SportsEsports, null, tint = Red)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Игровой клиент", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(if (gameInstalled) "Установлен • com.storm.russia" else "Не найден на устройстве", color = if (gameInstalled) Green else TextMuted, fontSize = 11.sp)
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = TextMuted)
                        }
                        Button(
                            onClick = onPlay,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Red)
                        ) {
                            Icon(Icons.Default.PlayArrow, null)
                            Spacer(Modifier.width(8.dp))
                            Text("ИГРАТЬ", fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                        }
                        OutlinedButton(onClick = onInstall, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                            Icon(Icons.Default.Download, null)
                            Spacer(Modifier.width(8.dp))
                            Text("УСТАНОВКА КЛИЕНТА")
                        }
                    }
                }
            }
            item {
                Text("БЫСТРЫЙ ДОСТУП", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickTile("СЕРВЕР", "MazeHost • CRMP", Icons.Default.Dns, Modifier.weight(1f), openServers)
                    QuickTile("ОБНОВЛЕНИЯ", "Версия и новости", Icons.Default.SystemUpdate, Modifier.weight(1f), openUpdates)
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(17.dp)) {
                    Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, null, tint = Red)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("BLACK GLOBAL • РАННИЙ ДОСТУП", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Сервер и обновления подключаются", color = TextMuted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTile(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier.height(94.dp), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, null, tint = Red)
            Column {
                Text(title, fontWeight = FontWeight.Black, fontSize = 11.sp)
                Text(subtitle, color = TextMuted, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun ServerScreen(padding: PaddingValues) {
    Page(Modifier.padding(padding)) {
        BrandHeader()
        Text("ИГРОВОЙ СЕРВЕР", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Dns, null, tint = Red, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("BLACK GLOBAL", fontWeight = FontWeight.Black, fontSize = 17.sp)
                        Text("CRMP / SA-MP • MazeHost", color = TextMuted, fontSize = 11.sp)
                    }
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                InfoLine("Адрес", "Ожидает IP-адрес")
                InfoLine("Порт", "Ожидает порт")
                InfoLine("Игроки онлайн", "Не подключено")
                Surface(color = Color(0xFF33252A), shape = RoundedCornerShape(10.dp)) {
                    Text("СЕРВЕР ЕЩЁ НЕ НАСТРОЕН", color = Color(0xFFFFB1B9), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
                }
            }
        }
        Text("После получения IP и порта добавим запрос статуса SA-MP и покажем реальный онлайн.", color = TextMuted, fontSize = 12.sp)
    }
}

@Composable
private fun UpdatesScreen(padding: PaddingValues) {
    Page(Modifier.padding(padding)) {
        BrandHeader()
        Text("ЦЕНТР ОБНОВЛЕНИЙ", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Icon(Icons.Default.CloudSync, null, tint = Red, modifier = Modifier.size(32.dp))
                Text("Обновления BLACK GLOBAL", fontSize = 18.sp, fontWeight = FontWeight.Black)
                Text("Текущая версия лаунчера: 0.1.0", color = TextMuted, fontSize = 12.sp)
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                InfoLine("Проверка обновлений", "Ожидает HTTPS-адрес")
                InfoLine("Обновления игры", "Через поддерживаемый источник клиента")
                Text("Собственную проверку версий и загрузку APK лаунчера подключим после настройки HTTPS-манифеста и места размещения сборок.", color = TextMuted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun ProfileScreen(padding: PaddingValues, gameInstalled: Boolean) {
    Page(Modifier.padding(padding)) {
        BrandHeader()
        Text("ПРОФИЛЬ", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.size(58.dp).background(Red.copy(alpha = 0.14f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, null, tint = Red, modifier = Modifier.size(30.dp))
                }
                Text("Игрок BLACK GLOBAL", fontWeight = FontWeight.Black, fontSize = 17.sp)
                InfoLine("Версия лаунчера", "0.1.0")
                InfoLine("Игровой клиент", if (gameInstalled) "Обнаружен" else "Не обнаружен")
                InfoLine("Платформа", "Android")
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = TextMuted, fontSize = 12.sp)
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
