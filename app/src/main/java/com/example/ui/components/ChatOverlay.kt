package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.sp
import com.example.data.model.LiveMessage
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.StarGold

@Composable
fun ChatOverlay(
    messages: List<LiveMessage>,
    isMuted: Boolean,
    currentUserId: String = "",
    onSendMessage: (String) -> Unit,
    onOpenGifts: () -> Unit,
    onOpenLuckyPlay: () -> Unit = onOpenGifts,
    onGiftSender: (senderId: String, senderName: String, senderAvatar: String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var chatInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // Scrollable Message List
        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp, max = 150.dp)
                .testTag("chat_overlay_list")
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubbleRow(
                    msg = msg,
                    canGiftSender = msg.senderId.isNotBlank() &&
                        msg.senderId != currentUserId &&
                        msg.messageType != "SYSTEM",
                    onGiftSender = {
                        onGiftSender(msg.senderId, msg.senderName, msg.senderAvatarUrl)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Text Input & Send / Gift Dock
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = chatInput,
                onValueChange = { chatInput = it },
                enabled = !isMuted,
                placeholder = {
                    Text(
                        if (isMuted) "You are muted" else "Say something live...",
                        color = Color(0xFFB3AACF),
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xCC0D0818),
                    unfocusedContainerColor = Color(0xAA0D0818),
                    focusedBorderColor = CoralPulse,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("room_chat_input")
            )

            IconButton(
                onClick = {
                    if (chatInput.isNotBlank() && !isMuted) {
                        onSendMessage(chatInput)
                        chatInput = ""
                    }
                },
                enabled = !isMuted && chatInput.isNotBlank(),
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ElectricViolet)
                    .testTag("send_chat_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
            }

            IconButton(
                onClick = onOpenLuckyPlay,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(StarGold, ElectricViolet)))
                    .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                    .testTag("open_lucky_play_button")
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = "Lucky Play", tint = Color.White, modifier = Modifier.size(20.dp))
            }

            IconButton(
                onClick = onOpenGifts,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(CoralPulse, StarGold)))
                    .testTag("open_gifts_button")
            ) {
                Icon(Icons.Filled.CardGiftcard, contentDescription = "Gift", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun ChatBubbleRow(
    msg: LiveMessage,
    canGiftSender: Boolean = false,
    onGiftSender: () -> Unit = {}
) {
    Surface(
        color = when {
            msg.entryRideId.isNotBlank() -> Color(0xBB3A2208)
            msg.messageType == "GIFT" -> Color(0x994A154B)
            msg.messageType == "SYSTEM" -> Color(0x992E1A4F)
            else -> Color(0x78120B24)
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.border(
            1.dp,
            if (msg.entryRideId.isNotBlank()) StarGold.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.12f),
            RoundedCornerShape(14.dp)
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            if (msg.senderName.isNotBlank() && msg.messageType != "SYSTEM") {
                Text(
                    text = "${msg.senderName}: ",
                    style = MaterialTheme.typography.labelMedium,
                    color = when (msg.messageType) {
                        "GIFT" -> StarGold
                        else -> Color(0xFFC7BCEF)
                    },
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = msg.text,
                style = MaterialTheme.typography.bodySmall,
                color = if (msg.entryRideId.isNotBlank()) StarGold else Color.White,
                fontWeight = if (msg.entryRideId.isNotBlank()) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
            if (msg.giftCoins > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    color = StarGold.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "+${msg.giftCoins}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StarGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            if (canGiftSender) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    color = StarGold.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .border(1.dp, StarGold.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onGiftSender)
                        .testTag("gift_chat_message_${msg.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = "Gift ${msg.senderName}",
                            tint = StarGold,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Gift",
                            color = StarGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
