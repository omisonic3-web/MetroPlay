package com.metroplay.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metroplay.app.update.UpdatePanel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                if (BuildConfig.DEVICE_MODE == "tv") MetroPlayStartScreen(isTv = true) else MetroPlayPlayerScreen()
            }
        }
    }
}

@Composable
private fun MetroPlayStartScreen(isTv: Boolean) {
    val background = Color(0xFF07111D)
    val accent = Color(0xFF39D6D0)
    Surface(modifier = Modifier.fillMaxSize(), color = background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF10283A), background)))
                .padding(if (isTv) 56.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(if (isTv) 32.dp else 20.dp),
        ) {
            Text(
                text = if (isTv) "METROPLAY TV" else "METROPLAY",
                color = accent,
                fontSize = if (isTv) 20.sp else 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
            )
            Spacer(modifier = Modifier.height(if (isTv) 20.dp else 8.dp))
            Text(
                text = "Muzica ta. Fără limite.",
                color = Color.White,
                fontSize = if (isTv) 42.sp else 30.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "O experiență muzicală nouă, construită pe InnerTubeX.",
                color = Color(0xFFB7C7D5),
                fontSize = if (isTv) 20.sp else 15.sp,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                FeatureTile("Descoperă", "Muzică nouă", accent, isTv, Modifier.weight(1f))
                FeatureTile("Caută", "Artiști și melodii", accent, isTv, Modifier.weight(1f))
                FeatureTile("Bibliotecă", "Colecția ta", accent, isTv, Modifier.weight(1f))
            }
            UpdatePanel()
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "PREVIEW • MOTORUL DE DATE URMEAZĂ SĂ FIE CONECTAT",
                color = Color(0xFF71889B),
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
            )
        }
    }
}

@Composable
private fun FeatureTile(title: String, subtitle: String, accent: Color, isTv: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Color(0xFF142B3D), RoundedCornerShape(18.dp))
            .focusable()
            .padding(if (isTv) 24.dp else 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isTv) 8.dp else 5.dp)
                .background(accent, RoundedCornerShape(8.dp)),
        )
        Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = if (isTv) 22.sp else 16.sp)
        Text(subtitle, color = Color(0xFF9FB2C2), fontSize = if (isTv) 15.sp else 12.sp)
    }
}
