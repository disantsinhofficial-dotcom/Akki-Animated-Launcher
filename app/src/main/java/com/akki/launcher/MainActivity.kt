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
import androidx.compose.foundation.background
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AkkiLauncher() {
    val context = LocalContext.current
    val pm = context.packageManager
    var apps by remember { mutableStateOf(emptyList<LaunchableApp>()) }
    var query by remember { mutableStateOf("") }
    var drawer by remember { mutableStateOf(false) }
    var theme by remember { mutableStateOf("Neon") }

    LaunchedEffect(Unit) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        apps = pm.queryIntentActivities(intent, 0)
            .map { LaunchableApp(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    val transition = rememberInfiniteTransition(label = "glow")
    val pulse by transition.animateFloat(
        initialValue = 0.72f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
        label = "pulse"
    )
    val filtered = apps.filter { it.label.contains(query, ignoreCase = true) }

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
                    TextButton(onClick = { drawer = !drawer }) {
                        Text(if (drawer) "HOME" else "APPS", color = Color(0xFFFF70D5))
                    }
                }
                Spacer(Modifier.height(22.dp))
                if (!drawer) {
                    Text("YOUR SPACE", color = Color.LightGray, letterSpacing = 2.sp, fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth().height(150.dp).alpha(pulse),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2948))
                    ) {
                        Box(Modifier.fillMaxSize().padding(22.dp), contentAlignment = Alignment.CenterStart) {
                            Column {
                                Text("MAKE IT MOVE", color = Color(0xFF63F4FF), fontSize = 12.sp, letterSpacing = 2.sp)
                                Text("Your phone.
Your vibe.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold, lineHeight = 31.sp)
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
                    Spacer(Modifier.height(12.dp))
                    Text("${filtered.size} INSTALLED APPS", color = Color.LightGray, fontSize = 11.sp)
                }
                Spacer(Modifier.height(12.dp))
                val shown = if (drawer) filtered else apps.take(8)
                LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 12.dp)) {
                    items(shown) { app ->
                        Column(
                            modifier = Modifier.padding(6.dp).clickable {
                                val launch = pm.getLaunchIntentForPackage(app.packageName)
                                if (launch != null) context.startActivity(launch)
                            }.padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFF263653), modifier = Modifier.size(54.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(app.label.take(1).uppercase(), color = Color(0xFF75F5FF), fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(app.label, color = Color.White, fontSize = 10.sp, maxLines = 1)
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
    }
}
