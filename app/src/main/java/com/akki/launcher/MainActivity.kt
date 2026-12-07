package com.akki.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class LaunchableApp(val label: String, val packageName: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AkkiLauncher() }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AkkiLauncher() {
    val context = LocalContext.current
    val pm = context.packageManager
    val prefs = remember { context.getSharedPreferences("akki_launcher", 0) }
    var apps by remember { mutableStateOf(emptyList<LaunchableApp>()) }
    var query by remember { mutableStateOf("") }
    var drawer by remember { mutableStateOf(false) }
    var theme by remember { mutableStateOf("Neon") }
    var animation by remember { mutableStateOf(prefs.getString("animation", "Pulse") ?: "Pulse") }
    var speed by remember { mutableFloatStateOf(prefs.getFloat("speed", 1f)) }
    var batterySaver by remember { mutableStateOf(prefs.getBoolean("battery_saver", false)) }
    var showSettings by remember { mutableStateOf(false) }
    var favoritesOnly by remember { mutableStateOf(false) }
    val animatedApps = remember { mutableStateMapOf<String, Boolean>() }
    val favorites = remember { mutableStateMapOf<String, Boolean>() }

    LaunchedEffect(Unit) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        apps = pm.queryIntentActivities(intent, 0)
            .map { LaunchableApp(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
        apps.forEach {
            animatedApps[it.packageName] = prefs.getBoolean("animate_${it.packageName}", true)
            favorites[it.packageName] = prefs.getBoolean("favorite_${it.packageName}", false)
        }
    }

    val transition = rememberInfiniteTransition(label = "icon-motion")
    val phase by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween((1800 / speed.coerceIn(0.5f, 2f)).toInt()), RepeatMode.Reverse),
        label = "phase"
    )
    val filtered = apps.filter {
        it.label.contains(query, ignoreCase = true) &&
            (!favoritesOnly || favorites[it.packageName] == true)
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFF62F5FF), secondary = Color(0xFFFF5CC8),
        background = Color(0xFF090D1A), surface = Color(0xFF151C30)
    )) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
            listOf(Color(0xFF101A35), Color(0xFF080B16), Color(0xFF17102C))
        ))) {
            Column(Modifier.fillMaxSize().padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text("AKKI", color = Color(0xFF63F4FF), fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                        Text("Animated Launcher", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { showSettings = true }) {
                        Text("SETTINGS", color = Color(0xFF63F4FF), fontSize = 11.sp)
                    }
                    TextButton(onClick = { drawer = !drawer }) {
                        Text(if (drawer) "HOME" else "APPS", color = Color(0xFFFF70D5))
                    }
                }
                Spacer(Modifier.height(22.dp))
                if (!drawer) {
                    Text("YOUR SPACE", color = Color.LightGray, letterSpacing = 2.sp, fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth().height(150.dp).alpha(if (batterySaver) 1f else 0.82f + phase * 0.18f),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2948))
                    ) {
                        Box(Modifier.fillMaxSize().padding(22.dp), contentAlignment = Alignment.CenterStart) {
                            Column {
                                Text("MAKE IT MOVE", color = Color(0xFF63F4FF), fontSize = 12.sp, letterSpacing = 2.sp)
                                Text("Your phone.\nYour vibe.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold, lineHeight = 31.sp)
                                Text("Long-press an icon to toggle its animation", color = Color.LightGray, fontSize = 10.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("FAVORITE APPS", color = Color.LightGray, fontSize = 11.sp, letterSpacing = 2.sp)
                } else {
                    OutlinedTextField(
                        value = query, onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search apps") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${filtered.size} APPS", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        FilterChip(selected = !favoritesOnly, onClick = { favoritesOnly = false }, label = { Text("All") })
                        Spacer(Modifier.width(6.dp))
                        FilterChip(selected = favoritesOnly, onClick = { favoritesOnly = true }, label = { Text("Favorites") })
                    }
                }
                Spacer(Modifier.height(12.dp))
                val shown = if (drawer) filtered else apps.take(8)
                LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 12.dp)) {
                    items(shown, key = { it.packageName }) { app ->
                        val enabled = animatedApps[app.packageName] != false && !batterySaver
                        val iconScale = if (enabled && animation == "Pulse") 0.88f + phase * 0.12f else 1f
                        val offsetY = if (enabled && animation == "Float") (phase * 8f - 4f) else 0f
                        val rotation = if (enabled && animation == "Rotate") phase * 12f - 6f else 0f
                        Column(
                            modifier = Modifier.padding(6.dp)
                                .combinedClickable(
                                    onClick = {
                                        val launch = pm.getLaunchIntentForPackage(app.packageName)
                                        if (launch != null) context.startActivity(launch)
                                    },
                                    onLongClick = {
                                        val next = !(animatedApps[app.packageName] ?: true)
                                        animatedApps[app.packageName] = next
                                        prefs.edit().putBoolean("animate_${app.packageName}", next).apply()
                                    }
                                )
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val appIcon = remember(app.packageName) {
                                runCatching { pm.getApplicationIcon(app.packageName).toBitmap().asImageBitmap() }.getOrNull()
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFF263653),
                                modifier = Modifier.size(54.dp).graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                    translationY = offsetY
                                    rotationZ = rotation
                                }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (appIcon != null) {
                                        Image(bitmap = appIcon, contentDescription = app.label, modifier = Modifier.fillMaxSize().padding(5.dp))
                                    } else {
                                        Text(app.label.take(1).uppercase(), color = Color(0xFF75F5FF), fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(app.label, color = Color.White, fontSize = 10.sp, maxLines = 1)
                            Text(
                                if (favorites[app.packageName] == true) "★" else "☆",
                                color = Color(0xFFFFD166), fontSize = 14.sp,
                                modifier = Modifier.clickable {
                                    val next = favorites[app.packageName] != true
                                    favorites[app.packageName] = next
                                    prefs.edit().putBoolean("favorite_${app.packageName}", next).apply()
                                }
                            )
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Text("STYLE", color = Color.LightGray, fontSize = 11.sp)
                    Spacer(Modifier.width(10.dp))
                    listOf("Neon", "Glass", "Minimal").forEach { choice ->
                        FilterChip(selected = theme == choice, onClick = { theme = choice }, label = { Text(choice, fontSize = 11.sp) })
                        Spacer(Modifier.width(5.dp))
                    }
                }
            }
        }

        if (showSettings) {
            AlertDialog(
                onDismissRequest = { showSettings = false },
                title = { Text("Animation Control Center") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Icon animation")
                        listOf("Pulse", "Float", "Rotate").forEach { mode ->
                            FilterChip(
                                selected = animation == mode,
                                onClick = {
                                    animation = mode
                                    prefs.edit().putString("animation", mode).apply()
                                },
                                label = { Text(mode) }
                            )
                        }
                        Text("Animation speed: ${String.format("%.1f", speed)}x")
                        Slider(value = speed, onValueChange = {
                            speed = it
                            prefs.edit().putFloat("speed", it).apply()
                        }, valueRange = 0.5f..2f)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Battery saver", modifier = Modifier.weight(1f))
                            Switch(checked = batterySaver, onCheckedChange = {
                                batterySaver = it
                                prefs.edit().putBoolean("battery_saver", it).apply()
                            })
                        }
                        Text("Tip: Long-press an app icon to enable or disable its animation.", fontSize = 12.sp)
                    }
                },
                confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Done") } }
            )
        }
    }
}
