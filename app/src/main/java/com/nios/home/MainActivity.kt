package com.nios.home

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Ink = Color(0xFF08090D)
private val Panel = Color(0xFF191B23)
private val Muted = Color(0xFF9A9DA8)
private val White = Color(0xFFF7F7FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility = (android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
        setContent { NiosHome() }
    }
}

private data class AppItem(val name: String, val glyph: String, val tint: Color, val packageName: String? = null)
private data class HomeFolder(val name: String, val apps: List<AppItem>)
private val apps = listOf(
    AppItem("Téléphone", "☎", Color(0xFF25C76A), "com.android.dialer"),
    AppItem("Safari", "◉", Color(0xFF1688F8)),
    AppItem("Messages", "●", Color(0xFF20C96B), "com.android.messaging"),
    AppItem("Musique", "♫", Color(0xFFFF405B)),
    AppItem("Photos", "✿", Color(0xFFFFB52E)),
    AppItem("Appareil photo", "◎", Color(0xFF777D8A), "com.android.camera2"),
    AppItem("Réglages", "⚙", Color(0xFF737B8D), "com.android.settings"),
    AppItem("YouTube", "▶", Color(0xFFFF3030)),
    AppItem("Instagram", "◎", Color(0xFFE83E91)),
    AppItem("TikTok", "♪", Color(0xFF171923)),
    AppItem("Chrome", "◉", Color(0xFF4285F4), "com.android.chrome"),
    AppItem("Horloge", "◷", Color(0xFF5B6475), "com.android.deskclock")
)

@Composable
private fun NiosHome() {
    val homeApps = remember { mutableStateListOf<AppItem>().apply { addAll(apps) } }
    val selectedApps = remember { mutableStateListOf<AppItem>() }
    val homeFolders = remember { mutableStateListOf<HomeFolder>() }
    var folderName by remember { mutableStateOf("") }
    var namingFolder by remember { mutableStateOf(false) }
    var openedFolder by remember { mutableStateOf<HomeFolder?>(null) }
    val context = LocalContext.current
    val installedApps = remember {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        context.packageManager.queryIntentActivities(intent, 0).map { info ->
            AppItem(info.loadLabel(context.packageManager).toString(), "◉", Color(0xFF626B80), info.activityInfo.packageName)
        }.distinctBy { it.packageName }.sortedBy { it.name.lowercase(Locale.getDefault()) }
    }
    var page by remember { mutableIntStateOf(0) }
    var folder by remember { mutableStateOf(false) }
    var control by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var settings by remember { mutableStateOf(false) }
    var lockPreview by remember { mutableStateOf(false) }
    var wallpaperPicker by remember { mutableStateOf(false) }
    var wallpaper by remember { mutableIntStateOf(0) }
    val date = remember { SimpleDateFormat("EEEE d MMMM", Locale.FRENCH).format(Date()).replaceFirstChar { it.uppercase() } }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(when (wallpaper) { 1 -> listOf(Color(0xFF342B4A), Color(0xFF151020), Ink); 2 -> listOf(Color(0xFF27404A), Color(0xFF101B22), Ink); else -> listOf(Color(0xFF151923), Ink, Color(0xFF090A0E)) }))) {
        Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color(0x333D465E), Color.Transparent), radius = 900f)))
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .pointerInput(Unit) {
                    var drag = 0f
                    detectHorizontalDragGestures(onHorizontalDrag = { _, amount -> drag += amount }, onDragEnd = {
                        if (drag < -60) page = 1
                        if (drag > 60) page = 0
                        drag = 0f
                    })
                }.padding(horizontal = 22.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp).clickable { control = true }, horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("N.IOS", color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("21:47", color = White, fontSize = 12.sp)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.Wifi, null, tint = White, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Icon(Icons.Default.BatteryFull, null, tint = White, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.height(28.dp))
            if (page == 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f).height(142.dp).clip(RoundedCornerShape(25.dp)).background(Brush.linearGradient(listOf(Color(0xFF252B4D), Color(0xFF101321)))).padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
                        Text("Montréal", color = White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Column {
                            Text("−5°", color = White, fontSize = 34.sp, fontWeight = FontWeight.Light)
                            Text("☾  Ciel dégagé", color = Color(0xFFCDD2E5), fontSize = 11.sp)
                        }
                        Text("↑ 1°   ↓ −7°", color = Muted, fontSize = 10.sp)
                    }
                    Column(Modifier.weight(1f).height(142.dp).clip(RoundedCornerShape(25.dp)).background(Color(0xFFECECF1)).padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
                        Text(date.substringBefore(" ").replaceFirstChar { it.uppercase() }, color = Color(0xFFE04444), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(SimpleDateFormat("d", Locale.FRENCH).format(Date()), color = Color(0xFF171820), fontSize = 38.sp, fontWeight = FontWeight.Light)
                        Text("Aucun événement", color = Color(0xFF686A73), fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(28.dp))
                if (editing) {
                    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Sélectionnez des icônes pour les organiser", color = Muted, fontSize = 11.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("↑", color = if (selectedApps.size == 1 && homeApps.indexOf(selectedApps.first()) > 0) White else Muted, fontSize = 17.sp, modifier = Modifier.clickable {
                                if (selectedApps.size == 1) { val i = homeApps.indexOf(selectedApps.first()); if (i > 0) { val item = homeApps.removeAt(i); homeApps.add(i - 1, item) } }
                            })
                            Spacer(Modifier.width(9.dp))
                            Text("↓", color = if (selectedApps.size == 1 && homeApps.indexOf(selectedApps.first()) in 0 until (homeApps.size - 1)) White else Muted, fontSize = 17.sp, modifier = Modifier.clickable {
                                if (selectedApps.size == 1) { val i = homeApps.indexOf(selectedApps.first()); if (i >= 0 && i < homeApps.lastIndex) { val item = homeApps.removeAt(i); homeApps.add(i + 1, item) } }
                            })
                            Spacer(Modifier.width(12.dp))
                            Text("Dossier +", color = if (selectedApps.size >= 2) White else Muted, fontSize = 12.sp, modifier = Modifier.clickable { if (selectedApps.size >= 2) namingFolder = true })
                            Spacer(Modifier.width(14.dp))
                            Text("Terminé", color = White, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { editing = false; selectedApps.clear() })
                        }
                    }
                }
                LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
                    items(homeApps, key = { it.name + (it.packageName ?: "") }) { app -> AppIcon(app, editing, onClick = {
                        if (editing) { if (selectedApps.contains(app)) selectedApps.remove(app) else selectedApps.add(app); return@AppIcon }
                        if (app.name.startsWith("Dossier:")) { openedFolder = homeFolders.firstOrNull { it.name == app.name.removePrefix("Dossier: ") }; return@AppIcon }
                        if (app.name == "Réglages") settings = true
                        else if (app.name == "Photos") folder = true
                        else if (app.packageName != null) {
                            val launch = context.packageManager.getLaunchIntentForPackage(app.packageName)
                            if (launch != null) context.startActivity(launch)
                            else if (app.name == "Réglages") context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                        } else if (app.name == "Safari") {
                            context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com")))
                        } else folder = true
                    }, selected = selectedApps.contains(app), onLongClick = { editing = true; selectedApps.clear(); selectedApps.add(app) }, onRemove = { homeApps.remove(app); selectedApps.remove(app) }) }
                }
            } else {
                Text("Bibliothèque d’apps", color = White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                Text("${installedApps.size} applications installées", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(18.dp))
                Text("Suggestions", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                LazyVerticalGrid(columns = GridCells.Fixed(4), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
                    items(installedApps) { app -> AppIcon(app, false) { app.packageName?.let { pkg -> context.packageManager.getLaunchIntentForPackage(pkg)?.let(context::startActivity) } } }
                }
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.Center) {
                repeat(2) { i -> Box(Modifier.padding(4.dp).size(if (page == i) 7.dp else 6.dp).clip(CircleShape).background(if (page == i) White else Color(0xFF666A76))) }
            }
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Color(0xAA292D38)).padding(horizontal = 12.dp, vertical = 13.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                apps.take(4).forEach { AppIcon(it, false) {
                    it.packageName?.let { pkg -> context.packageManager.getLaunchIntentForPackage(pkg)?.let(context::startActivity) }
                } }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Maintenir une icône pour modifier", color = Muted, fontSize = 10.sp)
                Text("N.IOS  •  0.2", color = Muted, fontSize = 10.sp)
            }
            Spacer(Modifier.height(8.dp))
        }
        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 28.dp), horizontalArrangement = Arrangement.Center) {
            Text("   ", modifier = Modifier.width(110.dp).height(4.dp).clip(CircleShape).background(White))
        }
        AnimatedVisibility(control, Modifier.align(Alignment.BottomCenter)) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)).background(Color(0xF21B1E27)).padding(24.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Centre de contrôle", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Terminé", color = White, modifier = Modifier.clickable { control = false })
                }
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("✈" to "Avion", "◉" to "Wi-Fi", "ᛒ" to "Bluetooth", "☾" to "Sombre").forEach {
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(Panel).padding(15.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(it.first, color = White, fontSize = 24.sp); Text(it.second, color = Muted, fontSize = 10.sp)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Luminosité", color = White)
                Slider(value = .75f, onValueChange = {}, colors = SliderDefaults.colors(thumbColor = White, activeTrackColor = White))
                Text("Volume", color = White)
                Slider(value = .55f, onValueChange = {}, colors = SliderDefaults.colors(thumbColor = White, activeTrackColor = White))
            }
        }
        if (settings) NiosSettingsScreen(onClose = { settings = false }, onLockScreen = { lockPreview = true }, onWallpaper = { wallpaperPicker = true })
        if (lockPreview) NiosLockScreenPreview(onClose = { lockPreview = false })
        if (wallpaperPicker) AlertDialog(onDismissRequest = { wallpaperPicker = false }, containerColor = Panel, title = { Text("Fond d’écran", color = White) }, text = { Column { listOf("Minuit", "Violet profond", "Bleu arctique").forEachIndexed { index, name -> Row(Modifier.fillMaxWidth().clickable { wallpaper = index; wallpaperPicker = false }.padding(vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(34.dp).clip(CircleShape).background(listOf(Color(0xFF151923), Color(0xFF342B4A), Color(0xFF27404A))[index])); Spacer(Modifier.width(12.dp)); Text(name, color = White) } } } }, confirmButton = { TextButton(onClick = { wallpaperPicker = false }) { Text("Fermer", color = White) } })
        if (namingFolder) AlertDialog(onDismissRequest = { namingFolder = false }, containerColor = Panel, title = { Text("Nouveau dossier", color = White) }, text = { OutlinedTextField(value = folderName, onValueChange = { folderName = it }, label = { Text("Nom du dossier") }, singleLine = true) }, confirmButton = { TextButton(onClick = {
            val name = folderName.trim().ifBlank { "Applications" }
            val group = HomeFolder(name, selectedApps.toList())
            homeFolders.add(group)
            homeApps.removeAll(selectedApps.toSet())
            homeApps.add(AppItem("Dossier: $name", "▦", Color(0xFF69758C)))
            selectedApps.clear(); folderName = ""; namingFolder = false; editing = false
        }) { Text("Créer", color = White) } }, dismissButton = { TextButton(onClick = { namingFolder = false }) { Text("Annuler", color = Muted) } })
        if (openedFolder != null) AlertDialog(onDismissRequest = { openedFolder = null }, containerColor = Panel, title = { Text(openedFolder!!.name, color = White) }, text = { Column { openedFolder!!.apps.forEach { item -> Text(item.name, color = White, modifier = Modifier.fillMaxWidth().clickable { item.packageName?.let { pkg -> context.packageManager.getLaunchIntentForPackage(pkg)?.let(context::startActivity) }; openedFolder = null }.padding(12.dp)) } } }, confirmButton = { TextButton(onClick = { openedFolder = null }) { Text("Fermer", color = White) } })
        if (folder) AlertDialog(onDismissRequest = { folder = false }, containerColor = Color(0xFF242731), title = { Text("Réseaux sociaux", color = White) }, text = {
            Column { listOf("Instagram", "TikTok", "YouTube", "Chrome").forEach { Text(it, color = White, modifier = Modifier.fillMaxWidth().clickable { folder = false }.padding(12.dp)) } }
        }, confirmButton = { TextButton(onClick = { folder = false }) { Text("Fermer", color = White) } })
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun AppIcon(app: AppItem, editing: Boolean, selected: Boolean = false, onLongClick: () -> Unit = {}, onRemove: () -> Unit = {}, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick).alpha(if (editing) .88f else 1f)) {
        Box {
            Box(Modifier.size(58.dp).clip(RoundedCornerShape(17.dp)).background(Brush.linearGradient(listOf(app.tint, app.tint.copy(alpha = .72f)))), contentAlignment = Alignment.Center) {
                Text(app.glyph, color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.Light)
            }
            if (editing) {
                Box(Modifier.align(Alignment.TopStart).offset(x = (-5).dp, y = (-5).dp).size(19.dp).clip(CircleShape).background(Color(0xFFFF4B55)).clickable(onClick = onRemove), contentAlignment = Alignment.Center) {
                    Text("−", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(app.name, color = White, fontSize = 10.sp, maxLines = 1)
    }
}
