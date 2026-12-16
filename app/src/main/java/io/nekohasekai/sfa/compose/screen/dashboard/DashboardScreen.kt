package io.nekohasekai.sfa.compose.screen.dashboard

import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.nekohasekai.sfa.compose.navigation.NewProfileArgs
import io.nekohasekai.sfa.compose.theme.SingBoxPrimary
import io.nekohasekai.sfa.compose.theme.WspBgDark
import io.nekohasekai.sfa.compose.theme.WspCardBorder
import io.nekohasekai.sfa.compose.theme.WspCardDark
import io.nekohasekai.sfa.compose.theme.WspCyanAccent
import io.nekohasekai.sfa.compose.topbar.LocalScaffoldPadding
import io.nekohasekai.sfa.compose.topbar.OverrideTopBar
import io.nekohasekai.sfa.constant.Status
import io.nekohasekai.sfa.database.TypedProfile

data class CardRenderItem(val cards: List<CardGroup>, val isRow: Boolean)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    serviceStatus: Status = Status.Stopped,
    showStartFab: Boolean = false,
    showStatusBar: Boolean = false,
    onOpenNewProfile: (NewProfileArgs) -> Unit = {},
    viewModel: DashboardViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scaffoldPadding = LocalScaffoldPadding.current

    val activeStatus = if (uiState.serviceStatus != Status.Stopped) uiState.serviceStatus else serviceStatus
    val isConnected = activeStatus == Status.Started
    val isConnecting = activeStatus == Status.Starting

    OverrideTopBar { }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WspBgDark)
            .padding(scaffoldPadding)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = SingBoxPrimary,
                        modifier = Modifier.size(28.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "WSP VPN",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp,
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (isConnected) SingBoxPrimary.copy(alpha = 0.15f) else WspCardDark)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = when {
                            isConnected -> "ONLINE"
                            isConnecting -> "ПОДКЛЮЧЕНИЕ..."
                            else -> "OFFLINE"
                        },
                        color = if (isConnected) SingBoxPrimary else Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                WspCyberReactor(
                    isConnected = isConnected,
                    isConnecting = isConnecting,
                    onClick = { viewModel.toggleService() },
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = when {
                        isConnected -> "ЗАЩИЩЁННОЕ СОЕДИНЕНИЕ АКТИВНО"
                        isConnecting -> "УСТАНОВКА ТУННЕЛЯ..."
                        else -> "НАЖМИТЕ ДЛЯ ЗАПУСКА"
                    },
                    color = if (isConnected) SingBoxPrimary else Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
            }
        }

        if (isConnected) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = WspCardDark),
                    border = BorderStroke(1.dp, WspCardBorder),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("СКАЧИВАНИЕ", color = Color(0xFF94A3B8), fontSize = 10.sp)
                            Text(uiState.downlink, color = SingBoxPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("ОТДАЧА", color = Color(0xFF94A3B8), fontSize = 10.sp)
                            Text(uiState.uplink, color = WspCyanAccent, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        val raw = clipboard.getText()?.text.orEmpty()
                        val match = Regex("""(https?|vless|hy2|hysteria2|trojan|ss)://[^\s"'<>]+""").find(raw)?.value
                        if (match != null) {
                            onOpenNewProfile(NewProfileArgs(importName = "Wsp Key", importURL = match))
                        } else {
                            Toast.makeText(context, "Скопируйте ключ или ссылку подписки в буфер", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SingBoxPrimary, contentColor = Color(0xFF04130D)),
                ) {
                    Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Вставить ключ", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                OutlinedButton(
                    onClick = { onOpenNewProfile(NewProfileArgs()) },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, WspCardBorder),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }

        items(uiState.profiles, key = { it.id }) { profile ->
            val selected = profile.id == uiState.selectedProfileId
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.selectProfile(profile.id) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (selected) Color(0xFF0D231C) else WspCardDark),
                border = BorderStroke(1.dp, if (selected) SingBoxPrimary else WspCardBorder),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (selected) SingBoxPrimary else Color(0xFF475569),
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.name,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (profile.typed.type == TypedProfile.Type.Remote) "Подписка Wsp" else "Локальный ключ",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                        )
                    }
                    if (profile.typed.type == TypedProfile.Type.Remote) {
                        IconButton(onClick = { viewModel.updateProfile(profile) }) {
                            if (uiState.updatingProfileId == profile.id) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = SingBoxPrimary)
                            } else {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = WspCyanAccent)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WspCyberReactor(
    isConnected: Boolean,
    isConnecting: Boolean,
    onClick: () -> Unit,
) {
    val accent = when {
        isConnected -> SingBoxPrimary
        isConnecting -> WspCyanAccent
        else -> Color(0xFF64748B)
    }
    val transition = rememberInfiniteTransition(label = "reactor")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(if (isConnected) 3500 else 10000, easing = LinearEasing), RepeatMode.Restart),
        label = "angle",
    )

    Box(
        modifier = Modifier.size(180.dp).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.25f), Color.Transparent)),
                radius = r,
            )
            rotate(angle) {
                drawCircle(
                    color = accent.copy(alpha = 0.6f),
                    radius = r * 0.85f,
                    style = Stroke(width = 3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(28f, 18f))),
                )
            }
            drawCircle(color = accent, radius = r * 0.62f, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
        }
        Box(
            modifier = Modifier.size(96.dp).clip(CircleShape).background(WspCardDark),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.PowerSettingsNew,
                contentDescription = null,
                tint = if (isConnected) SingBoxPrimary else Color.White,
                modifier = Modifier.size(42.dp),
            )
        }
    }
}
