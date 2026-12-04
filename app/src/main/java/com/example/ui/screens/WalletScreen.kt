package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.DepositRequest
import com.example.data.model.PlatformSettings
import com.example.data.model.RechargePackage
import com.example.data.model.UserPrivateInfo
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.ui.components.EmptyStateCard
import com.example.ui.localization.AppStrings
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold
import java.io.File
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private fun formatCoinNumber(amount: Long): String =
    NumberFormat.getNumberInstance(Locale.US).format(amount)

private fun copyDepositScreenshotToAppStorage(context: Context, uri: Uri): String {
    return runCatching {
        val dir = File(context.filesDir, "deposits").apply { mkdirs() }
        val file = File(dir, "deposit_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        Uri.fromFile(file).toString()
    }.getOrElse { uri.toString().take(480) }
}

private fun receiverWalletForMethod(settings: PlatformSettings, method: String): String {
    return when (method) {
        "JazzCash" -> settings.depositJazzCashNumber.trim()
        "EasyPaisa" -> settings.depositEasyPaisaNumber.trim()
        "Bank Account" -> settings.depositBankAccountNumber.trim()
        "Binance USDT" -> settings.depositBinanceUsdtAddress.trim()
        else -> ""
    }
}

private fun receiverMerchantIdForMethod(settings: PlatformSettings, method: String): String {
    return when (method) {
        "JazzCash" -> settings.depositJazzCashMerchantId.trim()
        "EasyPaisa" -> settings.depositEasyPaisaMerchantId.trim()
        "Bank Account" -> settings.depositBankMerchantId.trim()
        else -> ""
    }
}

private fun launchMerchantPaymentApp(
    context: Context,
    method: String,
    merchantId: String,
    accountNumber: String,
    copyToClipboard: (String) -> Unit
) {
    val payTarget = merchantId.ifBlank { accountNumber }
    if (payTarget.isNotBlank()) {
        copyToClipboard(payTarget)
    }
    val candidatePackages = when (method) {
        "JazzCash" -> listOf("com.techlogix.mobilinkcustomer")
        "EasyPaisa" -> listOf("pk.com.telenor.microfinancebank", "com.telenor.easypaisa")
        else -> emptyList()
    }
    val launchIntent = candidatePackages.firstNotNullOfOrNull { pkg ->
        context.packageManager.getLaunchIntentForPackage(pkg)
    }
    if (launchIntent != null) {
        context.startActivity(launchIntent)
    }
    val msg = if (merchantId.isNotBlank()) {
        "Merchant ID ($merchantId) copied! Complete payment in $method & submit CID/Screenshot."
    } else if (accountNumber.isNotBlank()) {
        "Account ($accountNumber) copied! Complete payment in $method & submit CID/Screenshot."
    } else {
        "$method Merchant ID or account not configured yet by Admin."
    }
    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    strings: AppStrings,
    currentUser: UserProfile,
    privateInfo: UserPrivateInfo?,
    packages: List<RechargePackage>,
    deposits: List<DepositRequest> = emptyList(),
    transactions: List<WalletTransaction>,
    withdrawals: List<WithdrawalRequest>,
    platformSettings: PlatformSettings,
    initialTab: Int = 0,
    onOpenProfilePayoutSetup: () -> Unit = {},
    onSubmitDeposit: (
        pkg: RechargePackage,
        paymentMethod: String,
        cidNumber: String,
        senderPhone: String,
        screenshotUrl: String
    ) -> Unit = { _, _, _, _, _ -> },
    onRequestWithdrawal: (diamondsAmount: Long, payoutMethod: String, payoutAccount: String) -> Unit
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val depositMethods = listOf("JazzCash", "EasyPaisa", "Bank Account", "Binance USDT")
    var selectedDepositMethod by remember { mutableStateOf("JazzCash") }
    var depositDialogPkg by remember { mutableStateOf<RechargePackage?>(null) }
    var zoomedScreenshotUri by remember { mutableStateOf<String?>(null) }

    var diamondsInput by remember { mutableStateOf("") }
    var payoutMethod by remember(privateInfo?.payoutMethod) {
        mutableStateOf(privateInfo?.payoutMethod?.ifBlank { "JazzCash" } ?: "JazzCash")
    }
    var payoutAccount by remember(privateInfo) {
        val initialMethod = privateInfo?.payoutMethod?.ifBlank { "JazzCash" } ?: "JazzCash"
        val resolved = privateInfo?.withdrawalAccountStringFor(initialMethod).orEmpty()
            .ifBlank { privateInfo?.payoutAccount.orEmpty() }
        mutableStateOf(resolved)
    }

    val holderName = platformSettings.depositHolderName.ifBlank { "Nash" }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(strings.wallet, fontWeight = FontWeight.Bold) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Balance Hero Cards
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Card(
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(Color(0xFF3E2400), Color(0xFF704200))))
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.coins, style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = formatCoinNumber(currentUser.coins),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = StarGold
                            )
                            Text("Sent gifts: ${currentUser.totalGiftsSent}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFE599))
                        }
                    }
                }

                Card(
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(Color(0xFF0A2E47), Color(0xFF28165B))))
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = StarGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.diamonds, style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = formatCoinNumber(currentUser.diamonds),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = CyanGlow
                            )
                            val usdRate = platformSettings.usdToInrRate.coerceAtLeast(1L)
                            val earnedUsd = currentUser.diamonds / 10_000.0
                            val earnedInr = (earnedUsd * usdRate).roundToInt()
                            Text(
                                text = "≈ ₹${formatCoinNumber(earnedInr.toLong())} ($${"%.2f".format(earnedUsd)})",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFC2F0FF)
                            )
                        }
                    }
                }
            }

            SecondaryTabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(strings.recharge) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(strings.withdraw) })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("History") })
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wallet_deposit_accounts_card")
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = StarGold)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "Deposit via JazzCash • EasyPaisa • Bank • Binance USDT",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Account Name: $holderName • Send payment & submit CID/TxID + Screenshot",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CyanGlow
                                            )
                                        }
                                    }

                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(depositMethods) { method ->
                                            FilterChip(
                                                selected = selectedDepositMethod == method,
                                                onClick = { selectedDepositMethod = method },
                                                label = { Text(method) },
                                                modifier = Modifier.testTag("wallet_deposit_method_$method")
                                            )
                                        }
                                    }

                                    val activeWalletNum = receiverWalletForMethod(platformSettings, selectedDepositMethod)
                                    val activeMerchantId = receiverMerchantIdForMethod(platformSettings, selectedDepositMethod)
                                    val hasConfiguredDestination = activeWalletNum.isNotBlank() || activeMerchantId.isNotBlank()
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    val methodTitle = when {
                                                        selectedDepositMethod == "Bank Account" && platformSettings.depositBankName.isNotBlank() ->
                                                            "Bank (${platformSettings.depositBankName})"
                                                        selectedDepositMethod == "Binance USDT" ->
                                                            "Binance USDT (${platformSettings.depositBinanceUsdtNetwork.ifBlank { "TRC20" }})"
                                                        else -> selectedDepositMethod
                                                    }
                                                    Text(
                                                        text = "$methodTitle • Holder: $holderName",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = StarGold,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = when {
                                                            activeWalletNum.isNotBlank() -> activeWalletNum
                                                            activeMerchantId.isNotBlank() -> "Pay via Merchant ID below"
                                                            else -> "Wallet/Merchant ID not added yet ($holderName)"
                                                        },
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (hasConfiguredDestination) EmeraldLive else CoralPulse
                                                    )
                                                }
                                                if (activeWalletNum.isNotBlank()) {
                                                    IconButton(
                                                        onClick = { clipboard.setText(AnnotatedString(activeWalletNum)) },
                                                        modifier = Modifier.testTag("copy_deposit_wallet_button")
                                                    ) {
                                                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy wallet address or number", tint = CyanGlow)
                                                    }
                                                }
                                            }

                                            if (activeMerchantId.isNotBlank()) {
                                                Surface(
                                                    color = StarGold.copy(alpha = 0.14f),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .border(1.dp, StarGold.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = "MERCHANT ID / TILL ID",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = StarGold,
                                                                fontWeight = FontWeight.ExtraBold
                                                            )
                                                            Text(
                                                                text = activeMerchantId,
                                                                style = MaterialTheme.typography.titleSmall,
                                                                color = Color.White,
                                                                fontWeight = FontWeight.ExtraBold
                                                            )
                                                        }
                                                        IconButton(
                                                            onClick = { clipboard.setText(AnnotatedString(activeMerchantId)) },
                                                            modifier = Modifier.testTag("copy_deposit_merchant_id_button")
                                                        ) {
                                                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Merchant ID", tint = StarGold)
                                                        }
                                                    }
                                                }
                                            }

                                            if (selectedDepositMethod != "Binance USDT" && hasConfiguredDestination) {
                                                OutlinedButton(
                                                    onClick = {
                                                        launchMerchantPaymentApp(
                                                            context = context,
                                                            method = selectedDepositMethod,
                                                            merchantId = activeMerchantId,
                                                            accountNumber = activeWalletNum,
                                                            copyToClipboard = { text -> clipboard.setText(AnnotatedString(text)) }
                                                        )
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("wallet_pay_via_merchant_app_button")
                                                ) {
                                                    Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (activeMerchantId.isNotBlank()) {
                                                            "Pay via $selectedDepositMethod Merchant ID"
                                                        } else {
                                                            "Open $selectedDepositMethod to Pay"
                                                        },
                                                        color = CyanGlow,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (!platformSettings.paymentGatewayEnabled) {
                                        Text(
                                            text = "Deposits are currently paused by Admin.",
                                            color = CoralPulse,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }

                        if (packages.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    title = "No recharge packages",
                                    subtitle = "Admin has not published packages yet.",
                                    icon = Icons.Filled.AccountBalanceWallet
                                )
                            }
                        } else {
                            items(packages, key = { it.id }) { pkg ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(pkg.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                if (pkg.badge.isNotBlank()) {
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Surface(color = CoralPulse, shape = RoundedCornerShape(50)) {
                                                        Text(
                                                            text = pkg.badge,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Color.White,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            val priceRs = ((pkg.priceUsd / 0.99) * 300.0).roundToInt()
                                            val coinSummary = if (pkg.bonusCoins > 0L) {
                                                "${formatCoinNumber(pkg.coins)} Coins + ${formatCoinNumber(pkg.bonusCoins)} Bonus"
                                            } else {
                                                "${formatCoinNumber(pkg.coins)} Coins"
                                            }
                                            Text(
                                                text = coinSummary,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = StarGold,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = if (selectedDepositMethod == "Binance USDT") {
                                                    "$${"%.2f".format(pkg.priceUsd)} USDT (≈ ₹${formatCoinNumber(priceRs.toLong())}) • Total ${formatCoinNumber(pkg.coins + pkg.bonusCoins)} Coins"
                                                } else {
                                                    "₹${formatCoinNumber(priceRs.toLong())} (≈ $${"%.2f".format(pkg.priceUsd)} USDT) • Total ${formatCoinNumber(pkg.coins + pkg.bonusCoins)} Coins"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CyanGlow
                                            )
                                        }
                                        val buyRs = ((pkg.priceUsd / 0.99) * 300.0).roundToInt()
                                        Button(
                                            onClick = { depositDialogPkg = pkg },
                                            enabled = platformSettings.paymentGatewayEnabled,
                                            colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                                            modifier = Modifier.testTag("recharge_pkg_${pkg.id}")
                                        ) {
                                            Text(
                                                text = if (selectedDepositMethod == "Binance USDT") {
                                                    "$${"%.2f".format(pkg.priceUsd)}"
                                                } else {
                                                    "₹${formatCoinNumber(buyRs.toLong())}"
                                                },
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (deposits.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("My Deposit Requests (${deposits.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            items(deposits, key = { it.id }) { dep ->
                                DepositStatusCard(
                                    deposit = dep,
                                    onTapScreenshot = { uri -> zoomedScreenshotUri = uri }
                                )
                            }
                        }
                    }
                }
                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Payments, contentDescription = null, tint = CyanGlow)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Host Earnings & Withdrawal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    }
                                    val usdRate = platformSettings.usdToInrRate.coerceAtLeast(1L)
                                    val minCoins = platformSettings.minWithdrawalDiamonds.coerceAtLeast(100L)
                                    val maxCoins = platformSettings.maxWithdrawalDiamonds.coerceAtLeast(minCoins)
                                    val maxInr = ((maxCoins / 10_000.0) * usdRate).roundToInt()
                                    val feeUsd = platformSettings.withdrawalFeeUsd.coerceAtLeast(0.0)
                                    val feeInr = (feeUsd * usdRate).roundToInt()

                                    Text(
                                        text = "Rate: 10,000 Coins = $1.00 = ₹$usdRate • 100,000 Coins = ₹${formatCoinNumber(10L * usdRate)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StarGold,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Min: ${formatCoinNumber(minCoins)} Coins • Max: ₹${formatCoinNumber(maxInr.toLong())} (${formatCoinNumber(maxCoins)} Coins) • Fee: $${"%.2f".format(feeUsd)} (₹$feeInr)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        item {
                                            FilterChip(
                                                selected = diamondsInput == minCoins.toString(),
                                                onClick = { diamondsInput = minCoins.toString() },
                                                label = { Text("${formatCoinNumber(minCoins)} Coins (₹${formatCoinNumber(maxInr.toLong())})") }
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = diamondsInput,
                                        onValueChange = { diamondsInput = it.filter { ch -> ch.isDigit() } },
                                        label = { Text("Coins to Withdraw") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    val enteredCoins = diamondsInput.toLongOrNull() ?: 0L
                                    if (enteredCoins > 0L) {
                                        val grossUsd = enteredCoins / 10_000.0
                                        val grossInr = (grossUsd * usdRate).roundToInt()
                                        val netUsd = (grossUsd - feeUsd).coerceAtLeast(0.0)
                                        val netInr = (netUsd * usdRate).roundToInt()
                                        Surface(
                                            color = Color(0x2200E5FF),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                                modifier = Modifier.padding(10.dp)
                                            ) {
                                                Text(
                                                    text = "Gross: $${"%.2f".format(grossUsd)} (₹${formatCoinNumber(grossInr.toLong())}) • Fee: -$${"%.2f".format(feeUsd)} (₹$feeInr)",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = if (payoutMethod.contains("Binance", ignoreCase = true) || payoutMethod.contains("USDT", ignoreCase = true)) {
                                                        "Net Payout: $${"%.2f".format(netUsd)} USDT (₹${formatCoinNumber(netInr.toLong())})"
                                                    } else {
                                                        "Net Payout: $${"%.2f".format(netUsd)} (₹${formatCoinNumber(netInr.toLong())})"
                                                    },
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = EmeraldLive
                                                )
                                                if (enteredCoins < minCoins || enteredCoins > maxCoins) {
                                                    Text(
                                                        text = "Allowed range: ${formatCoinNumber(minCoins)} – ${formatCoinNumber(maxCoins)} Coins (Max ₹${formatCoinNumber(maxInr.toLong())})",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = CoralPulse
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    val hasSavedForSelectedMethod = privateInfo?.hasSavedMethod(payoutMethod) == true
                                    val resolvedAccountForMethod = privateInfo?.withdrawalAccountStringFor(payoutMethod).orEmpty()
                                    if (hasSavedForSelectedMethod && privateInfo != null) {
                                        Surface(
                                            color = EmeraldLive.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("wallet_verified_payout_banner")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.padding(10.dp)
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(Icons.Filled.VerifiedUser, contentDescription = "Saved", tint = EmeraldLive, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = "Saved $payoutMethod Account",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = EmeraldLive,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                    Text(
                                                        text = resolvedAccountForMethod,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                                TextButton(
                                                    onClick = {
                                                        payoutAccount = resolvedAccountForMethod
                                                    }
                                                ) {
                                                    Text("Auto-Fill")
                                                }
                                            }
                                        }
                                    } else {
                                        Surface(
                                            color = StarGold.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.padding(10.dp)
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = StarGold, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = "Add $payoutMethod in Profile",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = StarGold,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                    Text(
                                                        text = "Save JazzCash, EasyPaisa, Bank & Binance separately in Profile.",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = onOpenProfilePayoutSetup,
                                                    modifier = Modifier.testTag("wallet_verify_in_profile_button")
                                                ) {
                                                    Text("Add")
                                                }
                                            }
                                        }
                                    }

                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(listOf("JazzCash", "EasyPaisa", "Bank Account", "Binance USDT")) { quickMethod ->
                                            val isSavedChip = privateInfo?.hasSavedMethod(quickMethod) == true
                                            FilterChip(
                                                selected = payoutMethod.equals(quickMethod, ignoreCase = true),
                                                onClick = {
                                                    payoutMethod = quickMethod
                                                    payoutAccount = privateInfo?.withdrawalAccountStringFor(quickMethod).orEmpty()
                                                },
                                                label = { Text(if (isSavedChip) "$quickMethod ✓" else quickMethod) },
                                                modifier = Modifier.testTag("wallet_withdraw_method_$quickMethod")
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = payoutMethod,
                                        onValueChange = { payoutMethod = it },
                                        label = { Text("Payout Method (JazzCash / EasyPaisa / Bank / Binance USDT)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = payoutAccount,
                                        onValueChange = { payoutAccount = it },
                                        label = {
                                            Text(
                                                if (payoutMethod.equals("Binance USDT", ignoreCase = true)) {
                                                    "Binance USDT Wallet (TRC20 / BEP20) or Pay ID"
                                                } else {
                                                    "Account Number / IBAN / Mobile Wallet"
                                                }
                                            )
                                        },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            val amount = diamondsInput.toLongOrNull() ?: 0L
                                            onRequestWithdrawal(amount, payoutMethod, payoutAccount)
                                            diamondsInput = ""
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("submit_withdrawal_button")
                                    ) {
                                        Text("Request Payout")
                                    }
                                }
                            }
                        }

                        item {
                            Text("Withdrawal Requests", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        items(withdrawals, key = { it.id }) { wd ->
                            val usdRate = platformSettings.usdToInrRate.coerceAtLeast(1L)
                            val netInr = if (wd.payoutInr > 0.0) wd.payoutInr.roundToInt() else (wd.payoutUsd * usdRate).roundToInt()
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${formatCoinNumber(wd.diamondsAmount)} Coins → ₹${formatCoinNumber(netInr.toLong())} ($${"%.2f".format(wd.payoutUsd)} net)", fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "Fee: $${"%.2f".format(wd.feeUsd)} (₹${(wd.feeUsd * usdRate).roundToInt()}) • ${wd.payoutMethod} • ${wd.payoutAccount}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        if (wd.adminNote.isNotBlank()) {
                                            Text("Note: ${wd.adminNote}", style = MaterialTheme.typography.labelSmall, color = CyanGlow)
                                        }
                                    }
                                    Surface(
                                        color = when (wd.status) {
                                            "APPROVED" -> EmeraldLive.copy(alpha = 0.2f)
                                            "REJECTED" -> CoralPulse.copy(alpha = 0.2f)
                                            else -> StarGold.copy(alpha = 0.2f)
                                        },
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = wd.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    var txFilter by remember { mutableStateOf("ALL") }
                    val filters = listOf("ALL" to "All", "RECHARGE" to "Deposits", "GIFT_SENT" to "Gifts Sent", "GIFT_RECEIVED" to "Earnings")
                    Column(modifier = Modifier.fillMaxSize()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            items(filters) { (key, label) ->
                                FilterChip(
                                    selected = txFilter == key,
                                    onClick = { txFilter = key },
                                    label = { Text(label) }
                                )
                            }
                        }
                        val shown = transactions.filter { txFilter == "ALL" || it.type == txFilter }
                        if (shown.isEmpty() && deposits.isEmpty()) {
                            Box(modifier = Modifier.padding(16.dp)) {
                                EmptyStateCard("No transactions yet", "Deposits, gifts sent, and host earnings appear here.")
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(shown, key = { it.id }) { tx ->
                                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(tx.description, fontWeight = FontWeight.SemiBold)
                                                Text(tx.type, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                if (tx.coinsDelta != 0L) {
                                                    Text(
                                                        text = "${if (tx.coinsDelta > 0) "+" else ""}${formatCoinNumber(tx.coinsDelta)} Coins",
                                                        color = if (tx.coinsDelta > 0) StarGold else CoralPulse,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                if (tx.diamondsDelta != 0L) {
                                                    Text(
                                                        text = "+${formatCoinNumber(tx.diamondsDelta)} Earned Coins",
                                                        color = CyanGlow,
                                                        fontWeight = FontWeight.Bold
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
        }
    }

    depositDialogPkg?.let { pkg ->
        val amountInr = ((pkg.priceUsd / 0.99) * 300.0).roundToInt()
        val totalCoins = pkg.coins + pkg.bonusCoins

        var method by remember(pkg.id) { mutableStateOf(selectedDepositMethod) }
        var cidNumber by remember(pkg.id) { mutableStateOf("") }
        var senderPhone by remember(pkg.id) { mutableStateOf(privateInfo?.verifiedPhoneNumber.orEmpty()) }
        var screenshotUri by remember(pkg.id) { mutableStateOf("") }

        val screenshotPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                screenshotUri = copyDepositScreenshotToAppStorage(context, uri)
            }
        }

        val receiverAccount = receiverWalletForMethod(platformSettings, method)
        val receiverMerchantId = receiverMerchantIdForMethod(platformSettings, method)
        val hasDestination = receiverAccount.isNotBlank() || receiverMerchantId.isNotBlank()
        val isBinance = method == "Binance USDT"
        val canSubmit = hasDestination &&
            cidNumber.trim().length >= 3 &&
            (if (isBinance) senderPhone.trim().length >= 4 else senderPhone.filter { it.isDigit() }.length >= 10) &&
            screenshotUri.isNotBlank()

        AlertDialog(
            onDismissRequest = { depositDialogPkg = null },
            title = {
                Column {
                    Text("Deposit for ${pkg.title}", fontWeight = FontWeight.Bold)
                    Text(
                        text = if (isBinance) {
                            "${formatCoinNumber(totalCoins)} Coins • Pay $${"%.2f".format(pkg.priceUsd)} USDT (≈ ₹${formatCoinNumber(amountInr.toLong())})"
                        } else {
                            "${formatCoinNumber(totalCoins)} Coins • Pay ₹${formatCoinNumber(amountInr.toLong())} ($${"%.2f".format(pkg.priceUsd)} USDT)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = StarGold
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .testTag("deposit_dialog")
                ) {
                    Text("1. Select Deposit Method", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(depositMethods) { m ->
                            FilterChip(
                                selected = method == m,
                                onClick = { method = m },
                                label = { Text(m) },
                                modifier = Modifier.testTag("deposit_dialog_method_$m")
                            )
                        }
                    }

                    Surface(
                        color = if (hasDestination) EmeraldLive.copy(alpha = 0.14f) else CoralPulse.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val methodLabel = when {
                                        method == "Bank Account" && platformSettings.depositBankName.isNotBlank() ->
                                            "Bank • ${platformSettings.depositBankName}"
                                        method == "Binance USDT" ->
                                            "Binance USDT • ${platformSettings.depositBinanceUsdtNetwork.ifBlank { "TRC20" }}"
                                        else -> method
                                    }
                                    Text(
                                        text = "Send Payment To $holderName ($methodLabel)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (hasDestination) CyanGlow else CoralPulse,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = when {
                                            receiverAccount.isNotBlank() -> receiverAccount
                                            receiverMerchantId.isNotBlank() -> "Pay via Merchant ID below"
                                            else -> "Admin $holderName has not added a $method wallet or Merchant ID yet"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (hasDestination) EmeraldLive else CoralPulse
                                    )
                                }
                                if (receiverAccount.isNotBlank()) {
                                    IconButton(onClick = { clipboard.setText(AnnotatedString(receiverAccount)) }) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy account", tint = CyanGlow)
                                    }
                                }
                            }

                            if (receiverMerchantId.isNotBlank()) {
                                Surface(
                                    color = StarGold.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, StarGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "$method Merchant ID",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = StarGold,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Text(
                                                text = receiverMerchantId,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        IconButton(
                                            onClick = { clipboard.setText(AnnotatedString(receiverMerchantId)) },
                                            modifier = Modifier.testTag("deposit_dialog_copy_merchant_id")
                                        ) {
                                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Merchant ID", tint = StarGold)
                                        }
                                    }
                                }
                            }

                            if (!isBinance && hasDestination) {
                                OutlinedButton(
                                    onClick = {
                                        launchMerchantPaymentApp(
                                            context = context,
                                            method = method,
                                            merchantId = receiverMerchantId,
                                            accountNumber = receiverAccount,
                                            copyToClipboard = { text -> clipboard.setText(AnnotatedString(text)) }
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("deposit_dialog_open_payment_app")
                                ) {
                                    Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (receiverMerchantId.isNotBlank()) {
                                            "Copy Merchant ID & Pay in $method"
                                        } else {
                                            "Copy Account & Pay in $method"
                                        },
                                        color = CyanGlow,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = cidNumber,
                        onValueChange = { cidNumber = it.take(60) },
                        label = {
                            Text(if (isBinance) "2. Binance TxID / Order ID *" else "2. CID / TID Transaction Number *")
                        },
                        placeholder = {
                            Text(if (isBinance) "Enter TxID / Binance Order ID" else "Enter Transaction / CID Number")
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("deposit_cid_input")
                    )

                    OutlinedTextField(
                        value = senderPhone,
                        onValueChange = { senderPhone = it.take(40) },
                        label = {
                            Text(if (isBinance) "3. Your Binance Pay ID / UID / Phone *" else "3. Your Phone Number *")
                        },
                        placeholder = {
                            Text(if (isBinance) "Binance UID, Pay ID, or 03XXXXXXXXX" else "03XXXXXXXXX")
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (isBinance) KeyboardType.Text else KeyboardType.Phone
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("deposit_phone_input")
                    )

                    Text("4. Payment Screenshot *", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    if (screenshotUri.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.5.dp, EmeraldLive, RoundedCornerShape(12.dp))
                        ) {
                            AsyncImage(
                                model = screenshotUri,
                                contentDescription = "Deposit payment screenshot",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            screenshotPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("deposit_screenshot_button")
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = StarGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (screenshotUri.isBlank()) "Upload Payment Screenshot" else "Change Screenshot")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitDeposit(
                            pkg,
                            method,
                            cidNumber.trim(),
                            senderPhone.trim(),
                            screenshotUri
                        )
                        depositDialogPkg = null
                    },
                    enabled = canSubmit,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                    modifier = Modifier.testTag("submit_deposit_button")
                ) {
                    Text("Submit Deposit", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { depositDialogPkg = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    zoomedScreenshotUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { zoomedScreenshotUri = null },
            title = { Text("Payment Screenshot", fontWeight = FontWeight.Bold) },
            text = {
                AsyncImage(
                    model = uri,
                    contentDescription = "Full payment screenshot",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            },
            confirmButton = {
                TextButton(onClick = { zoomedScreenshotUri = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun DepositStatusCard(
    deposit: DepositRequest,
    onTapScreenshot: (String) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            if (deposit.screenshotUrl.isNotBlank()) {
                AsyncImage(
                    model = deposit.screenshotUrl,
                    contentDescription = "Deposit screenshot",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onTapScreenshot(deposit.screenshotUrl) }
                )
            } else {
                Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = StarGold, modifier = Modifier.size(36.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (deposit.paymentMethod == "Binance USDT") {
                        "${deposit.packageTitle} • $${"%.2f".format(deposit.priceUsd)} USDT"
                    } else {
                        "${deposit.packageTitle} • ₹${formatCoinNumber(deposit.amountInr)}"
                    },
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${formatCoinNumber(deposit.coins + deposit.bonusCoins)} Coins • ${deposit.paymentMethod}",
                    style = MaterialTheme.typography.labelMedium,
                    color = StarGold
                )
                if (deposit.receiverMerchantId.isNotBlank()) {
                    Text(
                        text = "Merchant ID: ${deposit.receiverMerchantId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldLive,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = if (deposit.paymentMethod == "Binance USDT") {
                        "TxID: ${deposit.cidNumber} • ID: ${deposit.senderPhone}"
                    } else {
                        "CID: ${deposit.cidNumber} • Ph: ${deposit.senderPhone}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanGlow
                )
                if (deposit.adminNote.isNotBlank()) {
                    Text(
                        text = "Note: ${deposit.adminNote}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Surface(
                color = when (deposit.status) {
                    "APPROVED" -> EmeraldLive.copy(alpha = 0.2f)
                    "REJECTED" -> CoralPulse.copy(alpha = 0.2f)
                    else -> StarGold.copy(alpha = 0.2f)
                },
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = deposit.status,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
