package com.example.ui.screens

import com.example.ui.util.tx
import com.example.ui.theme.NeoOnAccent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.neo.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AiAssistantRole
import com.example.data.model.AiChatMessage
import com.example.ui.components.CredElevatedCard
import com.example.ui.components.JsonVectorAnimation
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.LossCrimson

private enum class AiSpeedMode(val label: String) {
    FAST("Fast"),
    SMART("Smart"),
    DEEP("Deep Reasoning")
}

@Composable
fun AiAssistantScreen(
    messages: List<AiChatMessage>,
    isStreaming: Boolean,
    errorMessage: String?,
    onSendMessage: (
        text: String,
        role: AiAssistantRole,
        deepMode: Boolean,
        fastMode: Boolean,
        includeLiveShopData: Boolean
    ) -> Unit,
    onClearChat: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    var inputText by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(AiAssistantRole.BUSINESS_ADVISOR) }
    var speedMode by remember { mutableStateOf(AiSpeedMode.SMART) }
    var includeLiveShopData by remember { mutableStateOf(true) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val starterPrompts = remember(selectedRole) {
        when (selectedRole) {
            AiAssistantRole.BUSINESS_ADVISOR -> listOf(
                tx("Aaj ka profit aur cashflow kaise badhayein?", "How to raise today's profit and cash flow?"),
                tx("Udhar recovery follow-up plan banao", "Make a credit recovery follow-up plan"),
                "Top 5 action points for this week"
            )
            AiAssistantRole.PRICING_MARGIN -> listOf(
                tx("Pc vs Pkt vs Carton wholesale slab margin suggest karo", "Suggest Pc vs Pkt vs Carton wholesale slab margins"),
                "Low-margin items par profit kaise improve karein?",
                tx("Credit customer discount rule kya hona chahiye?", "What should the credit customer discount rule be?")
            )
            AiAssistantRole.STOCK_RESTOCK -> listOf(
                tx("Low stock items ka priority reorder list banao", "Make a priority reorder list of low stock items"),
                tx("Dead stock clear karne ke 3 wholesale ideas", "3 wholesale ideas to clear dead stock"),
                tx("Festival demand ke liye kitna buffer stock rakhein?", "How much buffer stock for festival demand?")
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("ai_assistant_screen")
    ) {
        // Top Controls Card
        Surface(
            color = palette.card,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        JsonVectorAnimation(
                            rawJsonRes = R.raw.anim_vault_orbit,
                            centerVectorRes = R.drawable.ic_ai_spark,
                            size = 38.dp,
                            accentColor = AuroraPurple,
                            secondaryColor = AuroraPink,
                            contentDescription = "VyaparFlow AI Advisor"
                        )
                        Column {
                            Text(
                                text = "VYAPARFLOW BUSINESS AI",
                                style = CredOverlineStyle,
                                color = palette.accentPurple
                            )
                            Text(
                                text = "Multi-turn Wholesale Advisor",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textPrimary
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Shop Data",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.textSecondary
                        )
                        Spacer(Modifier.width(4.dp))
                        Switch(
                            checked = includeLiveShopData,
                            onCheckedChange = { includeLiveShopData = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = AuroraEmerald),
                            modifier = Modifier.testTag("ai_live_data_switch")
                        )
                        if (messages.isNotEmpty()) {
                            IconButton(
                                onClick = onClearChat,
                                modifier = Modifier.size(48.dp).testTag("ai_clear_chat_btn")
                            ) {
                                Icon(Icons.Default.DeleteSweep, contentDescription = "Clear chat", tint = palette.textSecondary)
                            }
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AiAssistantRole.entries) { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { selectedRole = role },
                            label = {
                                Text(role.label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AuroraPurple,
                                selectedLabelColor = NeoOnAccent,
                                containerColor = palette.cardMuted,
                                labelColor = palette.textPrimary
                            ),
                            modifier = Modifier.testTag("ai_role_${role.name.lowercase()}")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AiSpeedMode.entries.forEach { mode ->
                        val active = speedMode == mode
                        Surface(
                            onClick = { speedMode = mode },
                            color = if (active) AuroraBlue else palette.cardMuted,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, if (active) AuroraBlue else palette.border),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (active) NeoOnAccent else palette.textPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Scrollable Conversation Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    CredElevatedCard(borderColor = palette.accentPurple.copy(alpha = 0.3f)) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = palette.accentPurple)
                                Text(
                                    text = "${selectedRole.label} Ready",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.textPrimary
                                )
                            }
                            Text(
                                text = selectedRole.systemHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                            Text("TRY ASKING:", style = CredOverlineStyle, color = palette.accentEmerald)
                            starterPrompts.forEach { prompt ->
                                OutlinedButton(
                                    onClick = {
                                        onSendMessage(
                                            prompt,
                                            selectedRole,
                                            speedMode == AiSpeedMode.DEEP,
                                            speedMode == AiSpeedMode.FAST,
                                            includeLiveShopData
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    val isUser = msg.role == "USER"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (isUser) AuroraPurple else palette.card,
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (isUser) 18.dp else 4.dp,
                                bottomEnd = if (isUser) 4.dp else 18.dp
                            ),
                            border = if (isUser) null else BorderStroke(1.dp, palette.border),
                            modifier = Modifier.widthIn(max = 320.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (!isUser && msg.modelUsed.isNotBlank()) {
                                    Text(
                                        text = msg.modelUsed.uppercase(),
                                        style = CredOverlineStyle.copy(fontSize = 8.sp),
                                        color = palette.accentEmerald
                                    )
                                }
                                Text(
                                    text = msg.text.ifBlank { if (msg.isStreaming) "Thinking..." else "" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isUser) NeoOnAccent else palette.textPrimary
                                )
                                if (msg.isStreaming) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(12.dp),
                                            strokeWidth = 2.dp,
                                            color = palette.accentPurple
                                        )
                                        Text(
                                            text = "Streaming...",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                item {
                    Surface(
                        color = LossCrimson.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, LossCrimson.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = LossCrimson)
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = LossCrimson,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onDismissError) {
                                Text("Dismiss", color = LossCrimson, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Composer Bar
        Surface(
            color = palette.card,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask about sales, stock, margins, udhar...") },
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input")
                )
                Surface(
                    onClick = {
                        if (inputText.isNotBlank() && !isStreaming) {
                            val toSend = inputText
                            inputText = ""
                            onSendMessage(
                                toSend,
                                selectedRole,
                                speedMode == AiSpeedMode.DEEP,
                                speedMode == AiSpeedMode.FAST,
                                includeLiveShopData
                            )
                        }
                    },
                    enabled = inputText.isNotBlank() && !isStreaming,
                    color = if (inputText.isNotBlank() && !isStreaming) AuroraPurple else palette.cardMuted,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ai_chat_send_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send message",
                            tint = if (inputText.isNotBlank() && !isStreaming) NeoOnAccent else palette.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
