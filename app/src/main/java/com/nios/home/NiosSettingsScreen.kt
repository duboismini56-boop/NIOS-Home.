package com.nios.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NiosSettingsScreen(onClose: () -> Unit, onLockScreen: () -> Unit = {}, onWallpaper: () -> Unit = {}) {
    var darkMode by remember { mutableStateOf(true) }
    var animations by remember { mutableStateOf(true) }
    var haptics by remember { mutableStateOf(false) }
    var labels by remember { mutableStateOf(true) }
    var iconSize by remember { mutableFloatStateOf(1f) }
    var selected by remember { mutableStateOf("Apparence") }
    val bg = Color(0xFF090A0E)
    val card = Color(0xFF191B23)
    val fg = Color(0xFFF7F7FA)
    val muted = Color(0xFF9A9DA8)

    Box(Modifier.fillMaxSize().background(bg)) {
        Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.Default.ArrowBack, "Retour", tint = fg) }
                Column(Modifier.weight(1f)) {
                    Text("Réglages", color = fg, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                    Text("Personnalisez votre N.IOS", color = muted, fontSize = 12.sp)
                }
                Text("N.IOS", color = fg, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Row(Modifier.fillMaxWidth().background(card, RoundedCornerShape(18.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).background(Color(0xFF343947), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, null, tint = fg, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Utilisateur N.IOS", color = fg, fontWeight = FontWeight.SemiBold)
                    Text("Compte local • Android", color = muted, fontSize = 11.sp)
                }
                Icon(Icons.Default.ChevronRight, null, tint = muted)
            }
            Spacer(Modifier.height(22.dp))
            Text("PERSONNALISATION", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            Spacer(Modifier.height(9.dp))
            Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(18.dp)).padding(horizontal = 15.dp)) {
                SettingSwitch("Mode sombre", "Interface noire et contrastée", darkMode, { darkMode = it }, Icons.Default.DarkMode)
                Divider(color = Color(0xFF30333D))
                SettingSwitch("Animations", "Transitions douces et légères", animations, { animations = it }, Icons.Default.Animation)
                Divider(color = Color(0xFF30333D))
                SettingSwitch("Retour haptique", "Vibrations au toucher", haptics, { haptics = it }, Icons.Default.Vibration)
                Divider(color = Color(0xFF30333D))
                SettingSwitch("Noms des applications", "Afficher les libellés sous les icônes", labels, { labels = it }, Icons.Default.Label)
            }
            Spacer(Modifier.height(22.dp))
            Text("ÉCRAN D’ACCUEIL", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            Spacer(Modifier.height(9.dp))
            Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(18.dp)).padding(16.dp)) {
                Text("Taille des icônes", color = fg, fontWeight = FontWeight.Medium)
                Slider(value = iconSize, onValueChange = { iconSize = it }, valueRange = .8f..1.2f, colors = SliderDefaults.colors(thumbColor = fg, activeTrackColor = fg))
                Text(when { iconSize < .93f -> "Petite"; iconSize > 1.07f -> "Grande"; else -> "Standard" }, color = muted, fontSize = 11.sp)
            }
            Spacer(Modifier.height(22.dp))
            Text("SYSTÈME", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            Spacer(Modifier.height(9.dp))
            Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(18.dp)).padding(horizontal = 15.dp)) {
                SettingRow("Écran verrouillé", "Aperçu du style N.IOS", Icons.Default.Lock, onLockScreen)
                Divider(color = Color(0xFF30333D))
                SettingRow("Fond d’écran", "Choisir une ambiance N.IOS", Icons.Default.Wallpaper, onWallpaper)
                Divider(color = Color(0xFF30333D))
                SettingRow("Notifications", "Gestion des alertes Android", Icons.Default.Notifications, { })\n                Divider(color = Color(0xFF30333D))\n                SettingRow("Confidentialité et sécurité", "Options Android", Icons.Default.Security)
                Divider(color = Color(0xFF30333D))
                SettingRow("À propos de N.IOS", "Version 0.2.0", Icons.Default.Info)
            }
            Spacer(Modifier.height(28.dp))
            Text("N.IOS • Nouvelle iOS", color = muted, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color(0xFFE6E8EF), modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color(0xFFF7F7FA), fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = Color(0xFF9A9DA8), fontSize = 10.sp)
        }
        Switch(checked = checked, onCheckedChange = onChecked, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF2879E8)))
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color(0xFFE6E8EF), modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color(0xFFF7F7FA), fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = Color(0xFF9A9DA8), fontSize = 10.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = Color(0xFF777B86))
    }
}
