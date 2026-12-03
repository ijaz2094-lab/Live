package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PlatformSettings
import com.example.data.model.ReferralRecord
import com.example.data.model.UserProfile
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

private val RewardCanvasBg = Color(0xFFF4F1FA)
private val RewardInkPrimary = Color(0xFF1A1626)
private val RewardInkMuted = Color(0xFF7B768C)
private val RewardCoinPink = Color(0xFFFF6D94)
private val RewardPurplePrimary = Color(0xFF8C3BF6)
private val RewardPurpleSoft = Color(0xFFF3EBFF)

@Composable
fun RewardCenterScreen(
    currentUser: UserProfile,
    settings: PlatformSettings,
    myReferrals: List<ReferralRecord>,
    myReferredStatus: ReferralRecord?,
    todayKey: String,
    initialSection: String = "Regular",
    onClaimReward: (missionType: String) -> Unit,
    onApplyReferralCode: (rawCodeOrLink: String) -> Unit,
    onGoToLiveSetup: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val numberFmt = remember { NumberFormat.getNumberInstance(Locale.US) }

    var selectedMainTab by remember(initialSection) {
        mutableStateOf(if (initialSection == "Refer") "Activity" else "Regular")
    }
    var selectedRegularFilter by remember { mutableStateOf("Live") }
    var showRulesDialog by remember { mutableStateOf(false) }
    var referralInput by remember { mutableStateOf("") }
    var copiedBannerMsg by remember { mutableStateOf<String?>(null) }

    val reqMins = settings.rewardRequiredMinutes.coerceAtLeast(1L)
    val dailyLiveMins = currentUser.effectiveDailyLiveMinutes(todayKey)
    val dailyPartyMins = currentUser.effectiveDailyPartyMinutes(todayKey)
    val todayEarned = currentUser.effectiveTodayTaskCoins(todayKey)
    val liveClaimed = currentUser.isLiveRewardClaimedToday(todayKey)
    val partyClaimed = currentUser.isPartyRewardClaimedToday(todayKey)
    val pkClaimed = currentUser.isPkRewardClaimedToday(todayKey)
    val inviteLink = "https://livestar.app/invite/${currentUser.starId}"

    var remainingTodaySeconds by remember { mutableLongStateOf(secondsUntilMidnight()) }
    LaunchedEffect(Unit) {
        while (true) {
            remainingTodaySeconds = secondsUntilMidnight()
            delay(1000L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RewardCanvasBg)
            .statusBarsPadding()
            .testTag("reward_center_screen")
    ) {
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 78.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 620.dp)
            ) {
                // 1. Top Navigation Header (< Reward ?)
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reward_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = RewardInkPrimary
                            )
                        }
                        Text(
                            text = "Reward",
                            style = MaterialTheme.typography.titleLarge,
                            color = RewardInkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { showRulesDialog = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reward_help_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                contentDescription = "Reward Details",
                                tint = RewardInkPrimary
                            )
                        }
                    }
                }

                // 2. Today's Task Earnings Card (Pink Coin + Gold Star)
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Today's Task Earnings",
                                style = MaterialTheme.typography.titleSmall,
                                color = RewardInkMuted,
                                fontWeight = FontWeight.Medium
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    PinkDollarBadge(size = 24.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = numberFmt.format(todayEarned),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RewardInkPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(22.dp)
                                        .background(Color(0xFFE7E2F1))
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 18.dp)
                                ) {
                                    GoldStarBadge(size = 24.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = numberFmt.format(currentUser.activeLiveMonthsCompleted),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RewardInkPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Purple Gradient Admin-Controlled Promo Banner (Matches Screenshot)
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(82.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF9C47FF), Color(0xFF7B2EF7), Color(0xFFB54CFF))
                                )
                            )
                            .clickable { showRulesDialog = true }
                            .testTag("reward_promo_banner")
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.14f),
                                radius = 38f,
                                center = Offset(48f, size.height * 0.55f)
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.12f),
                                radius = 52f,
                                center = Offset(size.width - 36f, size.height * 0.85f)
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = settings.rewardBannerTitle.ifBlank { "لائیو ٹاسک لیول کی تفصیلات" },
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = settings.rewardBannerSubtitle.ifBlank { "تفصیلات کے لیے یہاں کلک کریں۔" },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFF3E8FF),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // 4. Folder Tabs: Regular | Activity ($25 Refer)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                            .background(Color(0xFFEBE7F5))
                    ) {
                        listOf("Regular", "Activity").forEach { tab ->
                            val selected = selectedMainTab == tab
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                                    .background(if (selected) Color.White else Color.Transparent)
                                    .clickable { selectedMainTab = tab }
                                    .padding(vertical = 12.dp)
                                    .testTag("reward_tab_${tab.lowercase()}")
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (tab == "Activity") "Activity • $${settings.referralBonusUsd.toInt()}" else "Regular",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (selected) RewardInkPrimary else RewardInkMuted,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(22.dp)
                                            .height(3.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(if (selected) ElectricViolet else Color.Transparent)
                                    )
                                }
                            }
                        }
                    }
                }

                if (selectedMainTab == "Regular") {
                    // 5. Sub Filter Pills: Daily | Live | Party | PK Mission | Refer $25
                    item {
                        val subTabs = listOf("Daily", "Live", "Party", "PK Mission", "Refer $${settings.referralBonusUsd.toInt()}")
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(subTabs) { label ->
                                val selected = selectedRegularFilter == label
                                Surface(
                                    color = if (selected) Color.White else Color.Transparent,
                                    shape = RoundedCornerShape(50),
                                    shadowElevation = if (selected) 2.dp else 0.dp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            if (label.startsWith("Refer")) {
                                                selectedMainTab = "Activity"
                                            } else {
                                                selectedRegularFilter = label
                                            }
                                        }
                                        .testTag("reward_filter_${label.lowercase().replace(" ", "_")}")
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) RewardInkPrimary else RewardInkMuted,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 6. Main Weekly Earnings & Hourly Wage Dual-Panel Card (Matching Screenshot)
                    item {
                        val isPartyFocus = selectedRegularFilter == "Party"
                        val activeHourlyCoins = if (isPartyFocus) settings.partyHourlyRewardCoins else settings.liveHourlyRewardCoins
                        val activeMinsDone = if (isPartyFocus) dailyPartyMins else dailyLiveMins
                        val minsRemaining = (reqMins - activeMinsDone).coerceAtLeast(0L)

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(22.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reward_hourly_wage_card")
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                // Earnings Header Row
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Weekly Earnings: ",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = RewardInkMuted
                                        )
                                        PinkDollarBadge(size = 18.dp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = numberFmt.format(currentUser.weeklyTaskCoins),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = RewardInkPrimary,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    if (!settings.rewardsEnabled) {
                                        Text(
                                            text = "Paused",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CoralPulse,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                HorizontalDivider(color = Color(0xFFF1ECF8))

                                // Hourly Wage Row
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "Hourly Wage",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = RewardInkPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = if (minsRemaining > 0L) "Still Need " else "Goal Unlocked ",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = RewardInkMuted
                                            )
                                            PinkDollarBadge(size = 16.dp)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (minsRemaining > 0L) "${minsRemaining}m ($activeMinsDone/${reqMins}m)" else "+${numberFmt.format(activeHourlyCoins)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = RewardInkPrimary,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }

                                    Surface(
                                        color = RewardCanvasBg,
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.clickable {
                                            selectedRegularFilter = if (isPartyFocus) "Live" else "Party"
                                        }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            PinkDollarBadge(size = 16.dp)
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "${numberFmt.format(activeHourlyCoins)}/h",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = RewardInkPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Icon(
                                                imageVector = Icons.Filled.KeyboardArrowDown,
                                                contentDescription = null,
                                                tint = RewardInkPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                // Dual Tier Graphic: Party Rate (Left Soft Lavender) -> Live Rate (Right Bright Purple)
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(112.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        // Left Panel: Party Room 1h rate
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(94.dp)
                                                .clip(RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp))
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color(0xFFF6EFFE), Color(0xFFEDE1FC))
                                                    )
                                                )
                                                .clickable { selectedRegularFilter = "Party" }
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                PinkDollarBadge(size = 24.dp)
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = "${numberFmt.format(settings.partyHourlyRewardCoins)}/h",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = RewardPurplePrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Party Room",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = RewardInkMuted,
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }

                                        // Right Elevated Panel: Live Room 1h rate
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .weight(1.18f)
                                                .height(106.dp)
                                                .clip(RoundedCornerShape(18.dp))
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color(0xFFB774FF), Color(0xFF8E3CF7))
                                                    )
                                                )
                                                .clickable { selectedRegularFilter = "Live" }
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                PinkDollarBadge(size = 32.dp)
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = "${numberFmt.format(settings.liveHourlyRewardCoins)}/h",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                                Text(
                                                    text = "Live Room",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFFF3E8FF),
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }
                                    }

                                    // Center Upward White Arrow Bridge
                                    Surface(
                                        color = Color.White,
                                        shape = CircleShape,
                                        shadowElevation = 4.dp,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.NorthEast,
                                                contentDescription = null,
                                                tint = RewardPurplePrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = Color(0xFFF1ECF8))

                                // Mission Rows
                                if (selectedRegularFilter in listOf("Daily", "Live")) {
                                    RewardMissionActionRow(
                                        icon = Icons.Filled.PlayArrow,
                                        title = "Daily live duration >= $reqMins minutes",
                                        progressText = "($dailyLiveMins/$reqMins)",
                                        rewardCoinsText = "+${numberFmt.format(settings.liveHourlyRewardCoins)}",
                                        isReadyToClaim = dailyLiveMins >= reqMins,
                                        isClaimed = liveClaimed,
                                        testTag = "reward_live_mission_button",
                                        onClick = {
                                            if (dailyLiveMins >= reqMins && !liveClaimed) {
                                                onClaimReward("LIVE")
                                            } else if (!liveClaimed) {
                                                onGoToLiveSetup()
                                            }
                                        }
                                    )
                                }

                                if (selectedRegularFilter in listOf("Daily", "Party")) {
                                    RewardMissionActionRow(
                                        icon = Icons.Filled.Group,
                                        title = "Daily party room duration >= $reqMins minutes",
                                        progressText = "($dailyPartyMins/$reqMins)",
                                        rewardCoinsText = "+${numberFmt.format(settings.partyHourlyRewardCoins)}",
                                        isReadyToClaim = dailyPartyMins >= reqMins,
                                        isClaimed = partyClaimed,
                                        testTag = "reward_party_mission_button",
                                        onClick = {
                                            if (dailyPartyMins >= reqMins && !partyClaimed) {
                                                onClaimReward("PARTY")
                                            } else if (!partyClaimed) {
                                                onGoToLiveSetup()
                                            }
                                        }
                                    )
                                }

                                if (selectedRegularFilter in listOf("Daily", "PK Mission")) {
                                    RewardMissionActionRow(
                                        icon = Icons.Filled.Bolt,
                                        title = "Daily PK Mission (15+ min live PK)",
                                        progressText = "(${dailyLiveMins.coerceAtMost(15)}/15)",
                                        rewardCoinsText = "+${numberFmt.format(settings.pkMissionRewardCoins)}",
                                        isReadyToClaim = dailyLiveMins >= 15L,
                                        isClaimed = pkClaimed,
                                        testTag = "reward_pk_mission_button",
                                        onClick = {
                                            if (dailyLiveMins >= 15L && !pkClaimed) {
                                                onClaimReward("PK")
                                            } else if (!pkClaimed) {
                                                onGoToLiveSetup()
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // 7. Activity / $25 Refer Link Section
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(22.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reward_refer_card")
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(RewardPurpleSoft)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CardGiftcard,
                                            contentDescription = "Referral Bonus",
                                            tint = RewardPurplePrimary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Invite & Earn $${settings.referralBonusUsd.toInt()} USD",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = RewardInkPrimary,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = "Friend signs up via your link & streams LIVE for ${settings.referralRequiredMonths} month(s) (${settings.referralMinLiveHoursPerMonth}h+/mo)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = RewardInkMuted
                                        )
                                    }
                                }

                                Surface(
                                    color = RewardCanvasBg,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        Text(
                                            text = "Your Invite Code: ${currentUser.starId}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = RewardPurplePrimary,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = inviteLink,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = RewardInkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    clipboard.setText(AnnotatedString(inviteLink))
                                                    copiedBannerMsg = "Referral link copied!"
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("copy_referral_link_button")
                                            ) {
                                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Copy Link")
                                            }
                                            Button(
                                                onClick = {
                                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(
                                                            Intent.EXTRA_TEXT,
                                                            "Join me on Live Star & go LIVE for ${settings.referralRequiredMonths} month(s) to unlock $${settings.referralBonusUsd.toInt()} bonus! Use code ${currentUser.starId} or link: $inviteLink"
                                                        )
                                                    }
                                                    context.startActivity(Intent.createChooser(sendIntent, "Share $${settings.referralBonusUsd.toInt()} Invite Link"))
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = RewardPurplePrimary),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("share_referral_link_button")
                                            ) {
                                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Share $${settings.referralBonusUsd.toInt()}")
                                            }
                                        }
                                        if (copiedBannerMsg != null) {
                                            Text(
                                                text = copiedBannerMsg ?: "",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldLive,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // Bind Friend's Referral Link/Code OR Show Active Referred Milestone Progress
                                if (!settings.referralsEnabled) {
                                    Surface(
                                        color = CoralPulse.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "The $${settings.referralBonusUsd.toInt()} Referral Bonus program is currently paused by the Super Admin.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CoralPulse,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                } else if (currentUser.referredByUserId.isBlank()) {
                                    Text(
                                        text = "Have a Friend's Referral Code or Link?",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = RewardInkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = referralInput,
                                            onValueChange = { referralInput = it },
                                            label = { Text("Enter LS-XXXXXX or link") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("apply_referral_input")
                                        )
                                        Button(
                                            onClick = {
                                                onApplyReferralCode(referralInput)
                                                referralInput = ""
                                            },
                                            enabled = referralInput.trim().length >= 3,
                                            colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                                            modifier = Modifier
                                                .height(52.dp)
                                                .testTag("apply_referral_submit_button")
                                        ) {
                                            Text("Bind", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                } else {
                                    val rec = myReferredStatus
                                    Surface(
                                        color = Color(0xFFECE6FF),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Text(
                                                text = "Referred by ${rec?.referrerName ?: currentUser.referredByStarId} (${rec?.status ?: "TRACKING"})",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = RewardPurplePrimary,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            val reqM = rec?.requiredMonths ?: settings.referralRequiredMonths
                                            val doneM = rec?.completedMonths ?: currentUser.activeLiveMonthsCompleted
                                            val minsThisMo = rec?.currentMonthLiveMinutes ?: currentUser.monthlyLiveMinutes
                                            val targetMins = (rec?.minMonthlyLiveHours ?: settings.referralMinLiveHoursPerMonth) * 60L
                                            Text(
                                                text = "Active Months: $doneM / $reqM • This month live: ${minsThisMo / 60}h ${minsThisMo % 60}m / ${targetMins / 60}h",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = RewardInkPrimary
                                            )
                                            LinearProgressIndicator(
                                                progress = { (minsThisMo.toFloat() / targetMins.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f) },
                                                color = RewardPurplePrimary,
                                                trackColor = Color.White,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(7.dp)
                                                    .clip(RoundedCornerShape(50))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Invited Friends List
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "Invited Friends ($${settings.referralBonusUsd.toInt()} Trackers)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RewardInkPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                if (myReferrals.isEmpty()) {
                                    Text(
                                        text = "No referred hosts yet. Share your link so friends sign up and go LIVE for ${settings.referralRequiredMonths} month(s)!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RewardInkMuted
                                    )
                                } else {
                                    myReferrals.forEach { rec ->
                                        val reqMinsMonth = (rec.minMonthlyLiveHours * 60L).coerceAtLeast(60L)
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(RewardCanvasBg)
                                                .padding(10.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${rec.referredUserName} (${rec.referredUserStarId})",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = RewardInkPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Months: ${rec.completedMonths}/${rec.requiredMonths} • Live: ${rec.currentMonthLiveMinutes}/${reqMinsMonth}m",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = RewardInkMuted
                                                )
                                            }
                                            Surface(
                                                color = when (rec.status) {
                                                    "PAID" -> EmeraldLive
                                                    "ELIGIBLE" -> StarGold
                                                    "REJECTED" -> CoralPulse
                                                    else -> RewardPurpleSoft
                                                },
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    text = "${rec.status} • $${rec.rewardUsd.toInt()}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (rec.status == "TRACKING") RewardPurplePrimary else Color(0xFF151022),
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom-Left Floating Reset Countdown Pill (Matching Screenshot)
        Surface(
            color = Color(0xFFDCD3FC),
            shape = RoundedCornerShape(topEnd = 50.dp, bottomEnd = 50.dp, topStart = 50.dp, bottomStart = 50.dp),
            shadowElevation = 3.dp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Timer,
                    contentDescription = "Daily reset countdown",
                    tint = Color(0xFF474DF5),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = formatClockHms(remainingTodaySeconds),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF474DF5),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showRulesDialog) {
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            title = { Text("Host Reward & Referral Rules") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Live Room (${settings.rewardRequiredMinutes} min daily): +${numberFmt.format(settings.liveHourlyRewardCoins)} Coins")
                    Text("• Party Room (${settings.rewardRequiredMinutes} min daily): +${numberFmt.format(settings.partyHourlyRewardCoins)} Coins")
                    Text("• PK Challenge Mission (15+ min live PK): +${numberFmt.format(settings.pkMissionRewardCoins)} Coins")
                    Text("• Invite Referral Link: Share your link! When a referred host streams LIVE for ${settings.referralRequiredMonths} month(s) (${settings.referralMinLiveHoursPerMonth}h+/month), earn $${settings.referralBonusUsd.toInt()} USD Host Earnings!")
                    Text("All coin rates and referral months are live-configured in the Admin Panel.", style = MaterialTheme.typography.labelSmall)
                }
            },
            confirmButton = {
                TextButton(onClick = { showRulesDialog = false }) { Text("Got it") }
            }
        )
    }
}

@Composable
private fun RewardMissionActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    progressText: String,
    rewardCoinsText: String,
    isReadyToClaim: Boolean,
    isClaimed: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(RewardPurpleSoft)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(RewardPurplePrimary)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = RewardInkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = progressText,
                    style = MaterialTheme.typography.bodySmall,
                    color = RewardInkMuted
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PinkDollarBadge(size = 16.dp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = rewardCoinsText,
                        style = MaterialTheme.typography.labelLarge,
                        color = RewardInkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        val pillBg = when {
            isClaimed -> Color(0xFFDFF7EA)
            isReadyToClaim -> RewardPurplePrimary
            else -> RewardPurpleSoft
        }
        val pillFg = when {
            isClaimed -> Color(0xFF0E7C4B)
            isReadyToClaim -> Color.White
            else -> RewardPurplePrimary
        }

        Surface(
            color = pillBg,
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable(enabled = !isClaimed, onClick = onClick)
                .testTag(testTag)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                if (isClaimed) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = pillFg, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Claimed", style = MaterialTheme.typography.labelLarge, color = pillFg, fontWeight = FontWeight.ExtraBold)
                } else if (isReadyToClaim) {
                    Text("Claim", style = MaterialTheme.typography.labelLarge, color = pillFg, fontWeight = FontWeight.ExtraBold)
                } else {
                    Text("GO", style = MaterialTheme.typography.labelLarge, color = pillFg, fontWeight = FontWeight.ExtraBold)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = pillFg, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun PinkDollarBadge(size: androidx.compose.ui.unit.Dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFFFFC2D2))
            .padding(2.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(RewardCoinPink)
        ) {
            Text(
                text = "$",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.5f).sp
            )
        }
    }
}

@Composable
private fun GoldStarBadge(size: androidx.compose.ui.unit.Dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(StarGold)
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.65f)
        )
    }
}

private fun secondsUntilMidnight(): Long {
    val now = Calendar.getInstance()
    val midnight = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return ((midnight.timeInMillis - now.timeInMillis) / 1000L).coerceAtLeast(0L)
}

private fun formatClockHms(totalSeconds: Long): String {
    val h = (totalSeconds / 3600L).coerceIn(0L, 99L)
    val m = ((totalSeconds % 3600L) / 60L).coerceIn(0L, 59L)
    val s = (totalSeconds % 60L).coerceIn(0L, 59L)
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}
