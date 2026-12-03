package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
    onSendMessage: (String) -> Unit,
    onOpenGifts: () -> Unit,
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
                ChatBubbleRow(msg = msg)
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
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(ElectricViolet)
                    .testTag("send_chat_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
            }

            IconButton(
                onClick = onOpenGifts,
                modifier = Modifier
                    .size(46.dp)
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
fun ChatBubbleRow(msg: LiveMessage) {
    Surface(
        color = when (msg.messageType) {
            "GIFT" -> Color(0x994A154B)
            "SYSTEM" -> Color(0x992E1A4F)
            else -> Color(0x78120B24)
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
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
                color = Color.White,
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
        }
    }
}
