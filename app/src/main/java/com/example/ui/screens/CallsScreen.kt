package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallMissed
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CallDirection
import com.example.data.CallLogEntity
import com.example.localization.AppStrings
import com.example.ui.ActiveCallState
import kotlinx.coroutines.delay

@Composable
fun CallsScreen(
    callLogs: List<CallLogEntity>,
    strings: AppStrings,
    onCallClick: (contactName: String, colorHex: Long, isVideo: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    if (callLogs.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Call,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                    modifier = Modifier.size(56.dp)
                )
                Text(
                    text = strings.emptyCalls,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            item {
                Text(
                    text = strings.recentCalls,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
            items(callLogs, key = { it.id }) { log ->
                CallLogRow(
                    log = log,
                    strings = strings,
                    onCall = { isVideo ->
                        onCallClick(log.contactName, log.avatarColorHex, isVideo)
                    }
                )
            }
        }
    }
}

@Composable
private fun CallLogRow(
    log: CallLogEntity,
    strings: AppStrings,
    onCall: (Boolean) -> Unit
) {
    val isMissed = log.direction == CallDirection.MISSED.name
    val directionIcon = when (log.direction) {
        CallDirection.INCOMING.name -> Icons.AutoMirrored.Filled.CallReceived
        CallDirection.OUTGOING.name -> Icons.AutoMirrored.Filled.CallMade
        else -> Icons.AutoMirrored.Filled.CallMissed
    }
    val directionLabel = when (log.direction) {
        CallDirection.INCOMING.name -> strings.incoming
        CallDirection.OUTGOING.name -> strings.outgoing
        else -> strings.missed
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCall(log.isVideoCall) }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("call_log_${log.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarCircle(
            initials = log.contactName.take(2),
            colorHex = log.avatarColorHex,
            size = 48.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = log.contactName,
                style = MaterialTheme.typography.titleMedium,
                color = if (isMissed) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurface
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = directionIcon,
                    contentDescription = directionLabel,
                    tint = if (isMissed) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "$directionLabel • ${formatTimeShort(log.timestamp)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        IconButton(onClick = { onCall(false) }) {
            Icon(
                imageVector = Icons.Filled.Call,
                contentDescription = strings.voiceCall,
                tint = MaterialTheme.colorScheme.primary
            )
        }
        IconButton(onClick = { onCall(true) }) {
            Icon(
                imageVector = Icons.Filled.Videocam,
                contentDescription = strings.videoCall,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun ActiveCallOverlay(
    callState: ActiveCallState,
    strings: AppStrings,
    onEndCall: () -> Unit
) {
    var elapsedSec by remember { mutableIntStateOf(0) }
    var isMuted by remember { mutableStateOf(false) }
    var isSpeaker by remember { mutableStateOf(callState.isVideoCall) }
    var isCameraOn by remember { mutableStateOf(callState.isVideoCall) }

    LaunchedEffect(callState) {
        while (true) {
            delay(1000)
            elapsedSec += 1
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF044D32), Color(0xFF0B141A))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = if (callState.isVideoCall) strings.videoCall else strings.voiceCall,
                color = Color.White.copy(alpha = 0.75f),
                style = MaterialTheme.typography.labelMedium
            )
            AvatarCircle(
                initials = callState.contactName.take(2),
                colorHex = callState.avatarColorHex,
                size = 104.dp
            )
            Text(
                text = callState.contactName,
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = if (elapsedSec < 2) strings.calling else "${strings.connected} • ${formatDuration(elapsedSec)}",
                color = Color(0xFFC9F2DE),
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CallControlButton(
                icon = if (isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                label = if (isMuted) strings.unmute else strings.mute,
                active = isMuted,
                onClick = { isMuted = !isMuted }
            )
            if (callState.isVideoCall) {
                CallControlButton(
                    icon = if (isCameraOn) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                    label = strings.camera,
                    active = isCameraOn,
                    onClick = { isCameraOn = !isCameraOn }
                )
            } else {
                CallControlButton(
                    icon = Icons.Filled.VolumeUp,
                    label = strings.speaker,
                    active = isSpeaker,
                    onClick = { isSpeaker = !isSpeaker }
                )
            }
            Surface(
                shape = CircleShape,
                color = Color(0xFFD32F2F),
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onEndCall)
                    .testTag("end_call_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.CallEnd,
                        contentDescription = strings.endCall,
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CallControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = if (active) Color.White else Color.White.copy(alpha = 0.2f),
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (active) Color(0xFF066744) else Color.White
                )
            }
        }
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
