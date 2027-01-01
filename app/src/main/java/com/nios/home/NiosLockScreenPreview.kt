package com.nios.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NiosLockScreenPreview(onClose: () -> Unit) {
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    val date = SimpleDateFormat("EEEE d MMMM", Locale.FRENCH).format(Date())
        .replaceFirstChar { it.uppercase() }
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(Color(0xFF30394D), Color(0xFF111722), Color(0xFF050609))
            )
        )
    ) {
        Column(
            Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(top = 74.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(date, color = Color.White.copy(alpha = .88f), fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            Text(time, color = Color.White, fontSize = 78.sp, fontWeight = FontWeight.Light, letterSpacing = (-3).sp)
            Spacer(Modifier.height(42.dp))
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 22.dp)
                    .background(Color(0x55252B36), RoundedCornerShape(22.dp)).padding(18.dp)
            ) {
                Text("Aucune notification", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                Text("Vos notifications apparaîtront ici.", color = Color.White.copy(alpha = .7f), fontSize = 12.sp)
            }
        }
        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 42.dp, vertical = 38.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LockCircle { Icon(Icons.Default.FlashlightOn, null, tint = Color.White) }
            LockCircle { Icon(Icons.Default.PhotoCamera, null, tint = Color.White) }
        }
        TextButton(onClick = onClose, modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)) {
            Text("Fermer l’aperçu", color = Color.White)
        }
        Box(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
                .width(108.dp).height(4.dp).background(Color.White, RoundedCornerShape(8.dp))
        )
    }
}

@Composable
private fun LockCircle(content: @Composable () -> Unit) {
    Box(
        Modifier.size(54.dp).background(Color(0x553D4350), RoundedCornerShape(50)),
        contentAlignment = Alignment.Center
    ) { content() }
}
