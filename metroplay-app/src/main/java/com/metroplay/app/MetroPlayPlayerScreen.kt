package com.metroplay.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metroplay.app.update.UpdatePanel

private val GlassWhite = Color(0x33FFFFFF)
private val GlassBorder = Color(0x55FFFFFF)
private val MainText = Color(0xFFF8F3F0)
private val MutedText = Color(0xFFBBAEAA)
private val WarmAccent = Color(0xFFE7B9A8)

@Composable
fun MetroPlayPlayerScreen() {
    var playing by remember { mutableStateOf(false) }
    var selectedMode by remember { mutableStateOf("Audio") }
    var liked by remember { mutableStateOf(false) }
    var shuffled by remember { mutableStateOf(false) }
    var repeating by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var showUpdates by remember { mutableStateOf(false) }
    var showLyrics by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf("") }
    var settingsPage by remember { mutableStateOf("") }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF3B1C1A), Color(0xFF241716), Color(0xFF111116)))
        ).safeDrawingPadding().padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        val landscape = maxWidth > maxHeight
        val portrait = !landscape
        val compact = maxHeight < 700.dp
        val artworkSize = if (landscape) {
            minOf(maxHeight * 0.70f, maxWidth * 0.32f)
        } else {
            minOf(maxWidth * 0.62f, maxHeight * 0.28f)
        }.coerceAtLeast(1.dp)
        val header: @Composable () -> Unit = {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                GlassButton("⌄", "Înapoi", onClick = { panel = "Înapoi" }, size = 40.dp)
                Row(
                    modifier = Modifier.clip(CircleShape).background(GlassWhite)
                        .border(1.dp, GlassBorder, CircleShape).padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ModeChip("♫ Audio", selectedMode == "Audio") { selectedMode = "Audio" }
                    ModeChip("▣ Video", selectedMode == "Video") { selectedMode = "Video" }
                }
                GlassButton("⌁", "Conectare dispozitiv", onClick = { panel = "Dispozitive" }, size = 40.dp)
            }
        }
        val controls: @Composable () -> Unit = {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Pregătit pentru muzica ta", color = MainText, fontSize = if (compact) 17.sp else 21.sp, fontWeight = FontWeight.Bold, maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    Text("MetroPlay • Player ${selectedMode.lowercase()}", color = MutedText, fontSize = 14.sp, maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
                GlassButton("↗", "Distribuie", onClick = { panel = "Distribuie" }, size = 42.dp)
                Spacer(Modifier.width(6.dp))
                GlassButton(if (liked) "♥" else "♡", "Favorite", onClick = { liked = !liked }, size = 42.dp)
            }
            Spacer(Modifier.height(4.dp))
            Slider(
                value = progress, onValueChange = { progress = it }, modifier = Modifier.fillMaxWidth().height(28.dp),
                colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFFEADBD4), inactiveTrackColor = Color(0x66FFFFFF)),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("0:00", color = MutedText, fontSize = 12.sp)
                Text("--:--", color = MutedText, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 24.dp)) {
                GlassButton("◂|", "Anterior", onClick = { panel = "Anterior" }, size = if (compact) 40.dp else 48.dp)
                Surface(
                    modifier = Modifier.size(if (compact) 52.dp else 64.dp).clickable { playing = !playing },
                    shape = CircleShape, color = Color(0xFFF8F5F2), shadowElevation = 8.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(if (playing) "Ⅱ" else "▶", color = Color(0xFF171416), fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    }
                }
                GlassButton("|▸", "Următor", onClick = { panel = "Următor" }, size = 48.dp)
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().clip(CircleShape).background(GlassWhite)
                    .border(1.dp, GlassBorder, CircleShape).padding(horizontal = 4.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomAction("☷", "Coada") { panel = "Coada" }
                BottomAction("☾", "Timer") { panel = "Timer" }
                BottomAction("⤨", "Shuffle", active = shuffled) { shuffled = !shuffled }
                BottomAction("▤", "Versuri") { panel = "Versuri" }
                BottomAction("⇄", "Repeat", active = repeating) { repeating = !repeating }
                BottomAction("⋮", "Mai mult") { settingsPage = "Setări" }
            }
        }
        if (landscape) {
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MetroPlayArtwork(Modifier.width(artworkSize).aspectRatio(1f), selectedMode == "Video")
                Column(Modifier.weight(1f).fillMaxSize().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    header()
                    controls()
                }
            }
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp)) {
                header()
                MetroPlayArtwork(Modifier.width(artworkSize).aspectRatio(1f), selectedMode == "Video")
                controls()
            }
        }
    }
    if (settingsPage.isNotEmpty()) {
        val categories = listOf("Redare", "Audio și egalizator", "Aspect", "Player și versuri",
            "Descărcări și stocare", "Cont și sincronizare", "Istoric și confidențialitate",
            "Android Auto", "Backup și restaurare", "Instrumente dezvoltator", "Despre")
        AlertDialog(
            onDismissRequest = { settingsPage = "" },
            title = { Text(settingsPage) },
            text = {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (settingsPage == "Setări") {
                        categories.forEach { category ->
                            TextButton(onClick = { settingsPage = category }, modifier = Modifier.fillMaxWidth()) {
                                Text(category, color = MainText)
                            }
                        }
                        TextButton(onClick = { settingsPage = ""; showUpdates = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Actualizări", color = MainText)
                        }
                    } else {
                        Text("Această categorie din Metrolist nu este încă integrată în noul player MetroPlay.", color = MutedText)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { settingsPage = if (settingsPage == "Setări") "" else "Setări" }) {
                Text(if (settingsPage == "Setări") "Închide" else "Înapoi")
            } },
            containerColor = Color(0xFF2C2020), titleContentColor = MainText, textContentColor = MainText
        )
    }
    if (panel.isNotEmpty()) {
        AlertDialog(onDismissRequest = { panel = "" }, title = { Text(panel) },
            text = { Text("Funcția necesită conectarea motorului de redare.", color = MutedText) },
            confirmButton = { TextButton(onClick = { if (panel == "Mai mult") showUpdates = true; panel = "" }) { Text(if (panel == "Mai mult") "Verifică actualizări" else "Închide") } },
            containerColor = Color(0xFF2C2020), titleContentColor = MainText)
    }
    if (showUpdates) {
        AlertDialog(
            onDismissRequest = { showUpdates = false },
            title = { Text("MetroPlay") },
            text = { UpdatePanel() },
            confirmButton = { TextButton(onClick = { showUpdates = false }) { Text("Închide") } },
            containerColor = Color(0xFF2C2020), titleContentColor = MainText, textContentColor = MainText,
        )
    }
}

@Composable
private fun MetroPlayArtwork(modifier: Modifier, isVideo: Boolean) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFB94D3E), Color(0xFF7C302B), Color(0xFF291B20))))
            .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(28.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color(0x66F4C0A5), Color.Transparent), radius = 520f)))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(if (isVideo) "▶" else "♫", color = Color(0xFFF8D9C9), fontSize = 36.sp, fontWeight = FontWeight.Light)
            Spacer(Modifier.height(12.dp))
            Text("METROPLAY", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("YOUR MUSIC SPACE", color = Color(0xFFDCC0B7), fontSize = 7.sp, letterSpacing = 1.sp)
        }
        
    }
}

@Composable
private fun ModeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier.clip(CircleShape).background(if (selected) Color(0x55FFFFFF) else Color.Transparent)
            .clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = MainText, fontSize = 14.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}

@Composable
private fun GlassButton(label: String, description: String, onClick: () -> Unit, size: Dp) {
    Surface(
        modifier = Modifier.size(size).clickable(onClick = onClick), shape = CircleShape,
        color = GlassWhite, border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
    ) {
        Box(contentAlignment = Alignment.Center) { Text(label, color = MainText, fontSize = 23.sp, textAlign = TextAlign.Center) }
    }
}

@Composable
private fun RowScope.BottomAction(label: String, description: String, active: Boolean = false, onClick: () -> Unit) {
    Column(
        modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(horizontal = 1.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(label, color = if (active) WarmAccent else MainText, fontSize = 20.sp, maxLines = 1, softWrap = false)
        Text(description, color = if (active) WarmAccent else MutedText, fontSize = 10.sp, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
    }
}
