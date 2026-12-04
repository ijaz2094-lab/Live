package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AdminActivityLog
import com.example.data.model.AdminRecord
import com.example.data.model.Agency
import com.example.data.model.DepositRequest
import com.example.data.model.PlatformSettings
import com.example.data.model.ReferralRecord
import com.example.data.model.ReportTicket
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold

@Composable
fun AdminFinanceAndSettingsTab(
    deposits: List<DepositRequest> = emptyList(),
    withdrawals: List<WithdrawalRequest>,
    transactions: List<WalletTransaction>,
    settings: PlatformSettings,
    onResolveDeposit: (DepositRequest, Boolean, String) -> Unit = { _, _, _ -> },
    onResolveWithdrawal: (WithdrawalRequest, Boolean, String) -> Unit,
    onSaveSettings: (PlatformSettings) -> Unit
) {
    var holderNameInput by remember(settings.depositHolderName) { mutableStateOf(settings.depositHolderName.ifBlank { "Nash" }) }
    var jazzCashInput by remember(settings.depositJazzCashNumber) { mutableStateOf(settings.depositJazzCashNumber) }
    var jazzCashMerchantIdInput by remember(settings.depositJazzCashMerchantId) { mutableStateOf(settings.depositJazzCashMerchantId) }
    var easyPaisaInput by remember(settings.depositEasyPaisaNumber) { mutableStateOf(settings.depositEasyPaisaNumber) }
    var easyPaisaMerchantIdInput by remember(settings.depositEasyPaisaMerchantId) { mutableStateOf(settings.depositEasyPaisaMerchantId) }
    var bankAccountInput by remember(settings.depositBankAccountNumber) { mutableStateOf(settings.depositBankAccountNumber) }
    var bankNameInput by remember(settings.depositBankName) { mutableStateOf(settings.depositBankName) }
    var bankMerchantIdInput by remember(settings.depositBankMerchantId) { mutableStateOf(settings.depositBankMerchantId) }
    var binanceUsdtInput by remember(settings.depositBinanceUsdtAddress) { mutableStateOf(settings.depositBinanceUsdtAddress) }
    var binanceNetworkInput by remember(settings.depositBinanceUsdtNetwork) {
        mutableStateOf(settings.depositBinanceUsdtNetwork.ifBlank { "TRC20" })
    }

    var commission by remember(settings) { mutableStateOf(settings.defaultAgencyCommissionPercent.toString()) }
    var platformFee by remember(settings) { mutableStateOf(settings.platformFeePercent.toString()) }
    var minWithdraw by remember(settings) { mutableStateOf(settings.minWithdrawalDiamonds.toString()) }
    var maxWithdraw by remember(settings) { mutableStateOf(settings.maxWithdrawalDiamonds.toString()) }
    var usdToInrRate by remember(settings) { mutableStateOf(settings.usdToInrRate.toString()) }
    var withdrawalFeeUsd by remember(settings) { mutableStateOf(settings.withdrawalFeeUsd.toString()) }
    var gatewayLabel by remember(settings) { mutableStateOf(settings.paymentGatewayLabel) }
    var gatewayEnabled by remember(settings) { mutableStateOf(settings.paymentGatewayEnabled) }
    var maintenanceMode by remember(settings) { mutableStateOf(settings.maintenanceMode) }
    var maintenanceMessageInput by remember(settings) {
        mutableStateOf(settings.maintenanceMessage.ifBlank { "Live Star is currently under scheduled maintenance. Please check back shortly." })
    }
    var gamesEnabled by remember(settings) { mutableStateOf(settings.gamesEnabled) }
    var gamesMinStakeInput by remember(settings) { mutableStateOf(settings.gamesMinStakeCoins.toString()) }
    var gamesMaxStakeInput by remember(settings) { mutableStateOf(settings.gamesMaxStakeCoins.toString()) }
    var agenciesEnabled by remember(settings) { mutableStateOf(settings.agenciesEnabled) }
    var referralsEnabled by remember(settings) { mutableStateOf(settings.referralsEnabled) }
    var rewardsEnabled by remember(settings) { mutableStateOf(settings.rewardsEnabled) }
    var luckyPlayEnabled by remember(settings) { mutableStateOf(settings.luckyPlayEnabled) }
    var luckyBackGiftEnabled by remember(settings) { mutableStateOf(settings.luckyBackGiftEnabled) }
    var luckyWinChanceInput by remember(settings) { mutableStateOf(settings.luckyWinChancePercent.toString()) }
    var luckyBackGiftChanceInput by remember(settings) { mutableStateOf(settings.luckyBackGiftChancePercent.toString()) }
    var luckyTargetInput by remember(settings) { mutableStateOf(settings.luckyGiftTasksTargetCoins.toString()) }
    var luckyRewardInput by remember(settings) { mutableStateOf(settings.luckyGiftTasksRewardCoins.toString()) }
    var luckyMaxMultInput by remember(settings) { mutableStateOf(settings.luckyMaxMultiplier.toString()) }
    var welcomeCoins by remember(settings) { mutableStateOf(settings.welcomeCoins.toString()) }

    var depositFilter by remember { mutableStateOf("ALL") }
    var withdrawalFilter by remember { mutableStateOf("ALL") }
    var txTypeFilter by remember { mutableStateOf("ALL") }
    var previewScreenshotUri by remember { mutableStateOf<String?>(null) }

    val filteredDeposits = remember(deposits, depositFilter) {
        if (depositFilter == "ALL") deposits else deposits.filter { it.status == depositFilter }
    }
    val filteredWithdrawals = remember(withdrawals, withdrawalFilter) {
        if (withdrawalFilter == "ALL") withdrawals else withdrawals.filter { it.status == withdrawalFilter }
    }
    val filteredTransactions = remember(transactions, txTypeFilter) {
        if (txTypeFilter == "ALL") transactions else transactions.filter { it.type == txTypeFilter }
    }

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
                    .testTag("admin_deposit_wallets_card")
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = StarGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Deposit Wallets & Merchant IDs",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            color = EmeraldLive.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Name: ${holderNameInput.ifBlank { "Nash" }}",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldLive,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = "Edit account holder name & JazzCash, EasyPaisa, Bank & Binance USDT details below:",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanGlow
                    )
                    OutlinedTextField(
                        value = holderNameInput,
                        onValueChange = { holderNameInput = it.take(50) },
                        label = { Text("Deposit Account Holder Name") },
                        placeholder = { Text("Nash") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_deposit_holder_input")
                    )
                    OutlinedTextField(
                        value = jazzCashInput,
                        onValueChange = { jazzCashInput = it.take(40) },
                        label = { Text("JazzCash Number") },
                        placeholder = { Text("03XXXXXXXXX") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_deposit_jazzcash_input")
                    )
                    OutlinedTextField(
                        value = jazzCashMerchantIdInput,
                        onValueChange = { jazzCashMerchantIdInput = it.take(80) },
                        label = { Text("JazzCash Merchant ID / Till ID") },
                        placeholder = { Text("e.g. JC-MERCHANT-9081 or Till ID") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_deposit_jazzcash_merchant_input")
                    )
                    OutlinedTextField(
                        value = easyPaisaInput,
                        onValueChange = { easyPaisaInput = it.take(40) },
                        label = { Text("EasyPaisa Number") },
                        placeholder = { Text("03XXXXXXXXX") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_deposit_easypaisa_input")
                    )
                    OutlinedTextField(
                        value = easyPaisaMerchantIdInput,
                        onValueChange = { easyPaisaMerchantIdInput = it.take(80) },
                        label = { Text("EasyPaisa Merchant ID / Till ID") },
                        placeholder = { Text("e.g. EP-MERCHANT-4412 or Till ID") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_deposit_easypaisa_merchant_input")
                    )
                    OutlinedTextField(
                        value = bankAccountInput,
                        onValueChange = { bankAccountInput = it.take(64) },
                        label = { Text("Bank Account / IBAN Number") },
                        placeholder = { Text("Bank account or IBAN") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_deposit_bank_input")
                    )
                    OutlinedTextField(
                        value = bankNameInput,
                        onValueChange = { bankNameInput = it.take(60) },
                        label = { Text("Bank Name (Optional)") },
                        placeholder = { Text("e.g. HBL, Meezan Bank, UBL") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_deposit_bank_name_input")
                    )
                    OutlinedTextField(
                        value = bankMerchantIdInput,
                        onValueChange = { bankMerchantIdInput = it.take(80) },
                        label = { Text("Bank Merchant ID / Raast / Pay ID") },
                        placeholder = { Text("e.g. BANK-MERCH-7710 or Raast Merchant ID") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_deposit_bank_merchant_input")
                    )
                    Text(
                        text = "Binance USDT Wallet",
                        style = MaterialTheme.typography.labelLarge,
                        color = StarGold,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("TRC20", "BEP20", "ERC20", "Binance Pay ID")) { network ->
                            FilterChip(
                                selected = binanceNetworkInput.equals(network, ignoreCase = true),
                                onClick = { binanceNetworkInput = network },
                                label = { Text(network) },
                                modifier = Modifier.testTag("admin_binance_network_$network")
                            )
                        }
                    }
                    OutlinedTextField(
                        value = binanceNetworkInput,
                        onValueChange = { binanceNetworkInput = it.take(30) },
                        label = { Text("Binance USDT Network") },
                        placeholder = { Text("TRC20 / BEP20 / Binance Pay ID") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_deposit_binance_network_input")
                    )
                    OutlinedTextField(
                        value = binanceUsdtInput,
                        onValueChange = { binanceUsdtInput = it.take(120) },
                        label = { Text("Binance USDT Address / Pay ID") },
                        placeholder = { Text("T... (TRC20) / 0x... (BEP20) / Binance Pay ID") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_deposit_binance_input")
                    )
                    Button(
                        onClick = {
                            val resolvedHolder = holderNameInput.trim().ifBlank { "Nash" }
                            onSaveSettings(
                                settings.copy(
                                    depositHolderName = resolvedHolder,
                                    depositJazzCashNumber = jazzCashInput.trim(),
                                    depositJazzCashMerchantId = jazzCashMerchantIdInput.trim(),
                                    depositEasyPaisaNumber = easyPaisaInput.trim(),
                                    depositEasyPaisaMerchantId = easyPaisaMerchantIdInput.trim(),
                                    depositBankAccountNumber = bankAccountInput.trim(),
                                    depositBankName = bankNameInput.trim(),
                                    depositBankMerchantId = bankMerchantIdInput.trim(),
                                    depositBinanceUsdtAddress = binanceUsdtInput.trim(),
                                    depositBinanceUsdtNetwork = binanceNetworkInput.trim().ifBlank { "TRC20" }
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_save_deposit_wallets_button")
                    ) {
                        Text("Save ${holderNameInput.ifBlank { "Nash" }} Wallets & Merchant IDs", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Deposit Requests (${deposits.count { it.status == "PENDING" }} Pending / ${deposits.size} Total)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                items(listOf("ALL", "PENDING", "APPROVED", "REJECTED")) { f ->
                    FilterChip(selected = depositFilter == f, onClick = { depositFilter = f }, label = { Text(f) })
                }
            }
        }
        if (filteredDeposits.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Text(
                        text = "No deposit requests matching '$depositFilter'.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(filteredDeposits, key = { it.id }) { dep ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (dep.screenshotUrl.isNotBlank()) {
                                AsyncImage(
                                    model = dep.screenshotUrl,
                                    contentDescription = "Deposit screenshot",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, CyanGlow.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                        .clickable { previewScreenshotUri = dep.screenshotUrl }
                                )
                            } else {
                                Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = StarGold, modifier = Modifier.size(40.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${dep.userName} (${dep.userStarId})",
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = dep.status,
                                        color = when (dep.status) {
                                            "APPROVED" -> EmeraldLive
                                            "REJECTED" -> CoralPulse
                                            else -> StarGold
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (dep.paymentMethod == "Binance USDT") {
                                        "${dep.packageTitle} • ${dep.coins + dep.bonusCoins} Coins • $${"%.2f".format(dep.priceUsd)} USDT (₹${dep.amountInr})"
                                    } else {
                                        "${dep.packageTitle} • ${dep.coins + dep.bonusCoins} Coins • ₹${dep.amountInr}"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = StarGold
                                )
                                Text(
                                    text = "${dep.paymentMethod} → ${dep.receiverName}: ${dep.receiverAccount}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                if (dep.receiverMerchantId.isNotBlank()) {
                                    Text(
                                        text = "Merchant ID: ${dep.receiverMerchantId}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StarGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (dep.paymentMethod == "Binance USDT") {
                                        "TxID: ${dep.cidNumber} • Pay ID/Phone: ${dep.senderPhone}"
                                    } else {
                                        "CID: ${dep.cidNumber} • Phone: ${dep.senderPhone}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanGlow,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (dep.status == "PENDING") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { onResolveDeposit(dep, true, "Approved by ${holderNameInput.ifBlank { "Nash" }}") },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_approve_deposit_${dep.id}")
                                ) { Text("Approve & Add Coins") }
                                Button(
                                    onClick = { onResolveDeposit(dep, false, "Rejected by Admin") },
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                                    modifier = Modifier.testTag("admin_reject_deposit_${dep.id}")
                                ) { Text("Reject") }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Withdrawal Management (${withdrawals.count { it.status == "PENDING" }} Pending)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                items(listOf("ALL", "PENDING", "APPROVED", "REJECTED")) { f ->
                    FilterChip(selected = withdrawalFilter == f, onClick = { withdrawalFilter = f }, label = { Text(f) })
                }
            }
        }
        items(filteredWithdrawals, key = { it.id }) { wd ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val netInr = if (wd.payoutInr > 0.0) wd.payoutInr.toLong() else (wd.payoutUsd * settings.usdToInrRate).toLong()
                        Text("${wd.userName} • ${wd.diamondsAmount} Coins → ₹$netInr ($${"%.2f".format(wd.payoutUsd)})", fontWeight = FontWeight.Bold)
                        Text(wd.status, color = StarGold, fontWeight = FontWeight.Bold)
                    }
                    Text("Fee: $${"%.2f".format(wd.feeUsd)} • ${wd.payoutMethod}: ${wd.payoutAccount}", style = MaterialTheme.typography.bodyMedium)
                    if (wd.status == "PENDING") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onResolveWithdrawal(wd, true, "Approved by Super Admin") },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive)
                            ) { Text("Approve") }
                            Button(
                                onClick = { onResolveWithdrawal(wd, false, "Rejected by Super Admin") },
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPulse)
                            ) { Text("Reject") }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text("Commission, Payment & App Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                    OutlinedTextField(value = commission, onValueChange = { commission = it.filter { c -> c.isDigit() } }, label = { Text("Agency Commission %") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = platformFee, onValueChange = { platformFee = it.filter { c -> c.isDigit() } }, label = { Text("Platform Fee %") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = minWithdraw, onValueChange = { minWithdraw = it.filter { c -> c.isDigit() } }, label = { Text("Min Withdrawal Coins") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = maxWithdraw, onValueChange = { maxWithdraw = it.filter { c -> c.isDigit() } }, label = { Text("Max Withdrawal Coins") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = usdToInrRate, onValueChange = { usdToInrRate = it.filter { c -> c.isDigit() } }, label = { Text("$1 Exchange Rate (₹)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = withdrawalFeeUsd, onValueChange = { withdrawalFeeUsd = it }, label = { Text("Withdrawal Fee ($ USD)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = welcomeCoins, onValueChange = { welcomeCoins = it.filter { c -> c.isDigit() } }, label = { Text("Welcome Bonus Coins") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = gatewayLabel, onValueChange = { gatewayLabel = it }, label = { Text("Deposit Label") }, modifier = Modifier.fillMaxWidth())

                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Deposits Gateway Enabled")
                        Switch(checked = gatewayEnabled, onCheckedChange = { gatewayEnabled = it })
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("5 Coins Game Arena Enabled")
                        Switch(checked = gamesEnabled, onCheckedChange = { gamesEnabled = it })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = gamesMinStakeInput,
                            onValueChange = { gamesMinStakeInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Min Game Stake") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = gamesMaxStakeInput,
                            onValueChange = { gamesMaxStakeInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Max Game Stake") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Talent Agencies Enabled")
                        Switch(checked = agenciesEnabled, onCheckedChange = { agenciesEnabled = it })
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Host Rewards Enabled")
                        Switch(checked = rewardsEnabled, onCheckedChange = { rewardsEnabled = it })
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("$25 Referral Program Enabled")
                        Switch(checked = referralsEnabled, onCheckedChange = { referralsEnabled = it })
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Lucky Play & Return Awards")
                        Switch(
                            checked = luckyPlayEnabled,
                            onCheckedChange = { luckyPlayEnabled = it },
                            modifier = Modifier.testTag("admin_lucky_play_switch")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Back-Gift Awards to Bag")
                        Switch(
                            checked = luckyBackGiftEnabled,
                            onCheckedChange = { luckyBackGiftEnabled = it },
                            modifier = Modifier.testTag("admin_back_gift_switch")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = luckyWinChanceInput,
                            onValueChange = { luckyWinChanceInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Win Chance %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = luckyBackGiftChanceInput,
                            onValueChange = { luckyBackGiftChanceInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Back-Gift %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = luckyTargetInput,
                            onValueChange = { luckyTargetInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Lucky Task Target Coins") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("admin_lucky_target_input")
                        )
                        OutlinedTextField(
                            value = luckyRewardInput,
                            onValueChange = { luckyRewardInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Daily Reward Coins") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("admin_lucky_reward_input")
                        )
                    }
                    OutlinedTextField(
                        value = luckyMaxMultInput,
                        onValueChange = { luckyMaxMultInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Max Lucky Return Multiplier (x)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_lucky_max_mult_input")
                    )
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Maintenance Mode (Locks Non-Admin App)", color = if (maintenanceMode) CoralPulse else MaterialTheme.colorScheme.onSurface)
                        Switch(checked = maintenanceMode, onCheckedChange = { maintenanceMode = it })
                    }
                    OutlinedTextField(
                        value = maintenanceMessageInput,
                        onValueChange = { maintenanceMessageInput = it },
                        label = { Text("Maintenance Screen Message") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val minW = (minWithdraw.toLongOrNull() ?: 100_000L).coerceAtLeast(100L)
                            val maxW = (maxWithdraw.toLongOrNull() ?: minW).coerceAtLeast(minW)
                            val minStake = (gamesMinStakeInput.toLongOrNull() ?: 10L).coerceIn(1L, 100_000L)
                            val maxStake = (gamesMaxStakeInput.toLongOrNull() ?: 1000L).coerceIn(minStake, 1_000_000L)
                            val luckyTarget = (luckyTargetInput.toLongOrNull() ?: 10_000L).coerceIn(100L, 10_000_000L)
                            val luckyReward = (luckyRewardInput.toLongOrNull() ?: 5550L).coerceIn(0L, 1_000_000L)
                            val luckyMaxMult = (luckyMaxMultInput.toLongOrNull() ?: 50L).coerceIn(2L, 500L)
                            val winPct = (luckyWinChanceInput.toLongOrNull() ?: 85L).coerceIn(1L, 100L)
                            val backGiftPct = (luckyBackGiftChanceInput.toLongOrNull() ?: 70L).coerceIn(0L, 100L)
                            onSaveSettings(
                                settings.copy(
                                    defaultAgencyCommissionPercent = (commission.toLongOrNull() ?: 10L).coerceIn(0L, 50L),
                                    platformFeePercent = (platformFee.toLongOrNull() ?: 20L).coerceIn(0L, 60L),
                                    minWithdrawalDiamonds = minW,
                                    maxWithdrawalDiamonds = maxW,
                                    usdToInrRate = (usdToInrRate.toLongOrNull() ?: 270L).coerceIn(1L, 10000L),
                                    withdrawalFeeUsd = (withdrawalFeeUsd.toDoubleOrNull() ?: 1.0).coerceIn(0.0, 1000.0),
                                    paymentGatewayLabel = gatewayLabel.ifBlank { "JazzCash • EasyPaisa • Bank • Binance USDT" },
                                    depositHolderName = holderNameInput.trim().ifBlank { "Nash" },
                                    depositJazzCashNumber = jazzCashInput.trim(),
                                    depositJazzCashMerchantId = jazzCashMerchantIdInput.trim(),
                                    depositEasyPaisaNumber = easyPaisaInput.trim(),
                                    depositEasyPaisaMerchantId = easyPaisaMerchantIdInput.trim(),
                                    depositBankAccountNumber = bankAccountInput.trim(),
                                    depositBankName = bankNameInput.trim(),
                                    depositBankMerchantId = bankMerchantIdInput.trim(),
                                    depositBinanceUsdtAddress = binanceUsdtInput.trim(),
                                    depositBinanceUsdtNetwork = binanceNetworkInput.trim().ifBlank { "TRC20" },
                                    paymentGatewayEnabled = gatewayEnabled,
                                    gamesEnabled = gamesEnabled,
                                    gamesMinStakeCoins = minStake,
                                    gamesMaxStakeCoins = maxStake,
                                    agenciesEnabled = agenciesEnabled,
                                    referralsEnabled = referralsEnabled,
                                    rewardsEnabled = rewardsEnabled,
                                    luckyPlayEnabled = luckyPlayEnabled,
                                    luckyBackGiftEnabled = luckyBackGiftEnabled,
                                    luckyWinChancePercent = winPct,
                                    luckyBackGiftChancePercent = backGiftPct,
                                    luckyGiftTasksTargetCoins = luckyTarget,
                                    luckyGiftTasksRewardCoins = luckyReward,
                                    luckyMaxMultiplier = luckyMaxMult,
                                    maintenanceMode = maintenanceMode,
                                    maintenanceMessage = maintenanceMessageInput.trim().ifBlank {
                                        "Live Star is currently under scheduled maintenance. Please check back shortly."
                                    },
                                    welcomeCoins = (welcomeCoins.toLongOrNull() ?: 250L).coerceIn(0L, 100000L)
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_save_all_settings_button")
                    ) { Text("Save All Platform Settings") }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text("Transaction Ledger (${filteredTransactions.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                items(
                    listOf(
                        "ALL",
                        "RECHARGE",
                        "GIFT_SENT",
                        "BAG_GIFT_SENT",
                        "GIFT_RECEIVED",
                        "LUCKY_GIFT_REWARD",
                        "LUCKY_TASK_REWARD",
                        "GAME_PLAY",
                        "REWARD_CLAIM",
                        "REFERRAL_BONUS",
                        "ADMIN_ADJUST"
                    )
                ) { t ->
                    FilterChip(selected = txTypeFilter == t, onClick = { txTypeFilter = t }, label = { Text(t) })
                }
            }
        }
        items(filteredTransactions.take(40), key = { it.id }) { tx ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tx.description, fontWeight = FontWeight.SemiBold)
                        Text("${tx.type} • User ${tx.userId.take(8)}", style = MaterialTheme.typography.labelSmall)
                    }
                    Text(
                        text = if (tx.amountUsd > 0.0) "$${"%.2f".format(tx.amountUsd)}" else "${tx.coinsDelta + tx.diamondsDelta} Coins",
                        color = CyanGlow,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    previewScreenshotUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { previewScreenshotUri = null },
            title = { Text("Deposit Screenshot", fontWeight = FontWeight.Bold) },
            text = {
                AsyncImage(
                    model = uri,
                    contentDescription = "Full deposit screenshot",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            },
            confirmButton = {
                TextButton(onClick = { previewScreenshotUri = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminSupportAgenciesRolesTab(
    agencies: List<Agency>,
    reports: List<ReportTicket>,
    users: List<UserProfile>,
    admins: List<AdminRecord>,
    logs: List<AdminActivityLog>,
    onToggleAgency: (String, Boolean) -> Unit,
    onSaveAgency: (String?, UserProfile?, String, String, Long, String) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteAgency: (String) -> Unit = {},
    onResolveTicket: (String, String, String) -> Unit,
    onDeleteTicket: (String) -> Unit = {},
    onBroadcastNotification: (String, String, String) -> Unit,
    onGrantAdminRole: (String, String, String, List<String>) -> Unit,
    onRevokeAdminRole: (String) -> Unit
) {
    var notifRecipientId by remember { mutableStateOf("ALL") }
    var notifTitle by remember { mutableStateOf("") }
    var notifBody by remember { mutableStateOf("") }
    var ticketFilter by remember { mutableStateOf("ALL") }

    var showCreateAgencyDialog by remember { mutableStateOf(false) }
    var editingAgency by remember { mutableStateOf<Agency?>(null) }
    var confirmDeleteAgency by remember { mutableStateOf<Agency?>(null) }

    var adminTargetUid by remember { mutableStateOf("") }
    var adminRoleType by remember { mutableStateOf("MODERATOR") }

    val filteredReports = remember(reports, ticketFilter) {
        if (ticketFilter == "ALL") reports else reports.filter { it.status == ticketFilter }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Send Push / In-App Notification", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                    Text("Recipient Target", style = MaterialTheme.typography.labelSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = notifRecipientId == "ALL",
                                onClick = { notifRecipientId = "ALL" },
                                label = { Text("ALL USERS") }
                            )
                        }
                        items(users.take(20), key = { "notif_user_${it.userId}" }) { u ->
                            FilterChip(
                                selected = notifRecipientId == u.userId,
                                onClick = { notifRecipientId = u.userId },
                                label = { Text(u.displayName) }
                            )
                        }
                    }
                    OutlinedTextField(value = notifTitle, onValueChange = { notifTitle = it }, label = { Text("Notification Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = notifBody,
                        onValueChange = { notifBody = it },
                        label = { Text(if (notifRecipientId == "ALL") "Broadcast Message to All Users" else "Direct Message") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (notifTitle.isNotBlank() && notifBody.isNotBlank()) {
                                onBroadcastNotification(notifRecipientId, notifTitle, notifBody)
                                notifTitle = ""
                                notifBody = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                        modifier = Modifier.fillMaxWidth().testTag("admin_send_notification_button")
                    ) { Text(if (notifRecipientId == "ALL") "Broadcast to All Users" else "Send to Selected User") }
                }
            }
        }

        item {
            Text("Reports & Customer Support (${filteredReports.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                items(listOf("ALL", "OPEN", "RESOLVED", "DISMISSED")) { f ->
                    FilterChip(selected = ticketFilter == f, onClick = { ticketFilter = f }, label = { Text(f) })
                }
            }
        }
        items(filteredReports, key = { it.id }) { ticket ->
            var reply by remember(ticket.id) { mutableStateOf(ticket.adminReply) }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(14.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("${ticket.targetType}: ${ticket.reason}", fontWeight = FontWeight.Bold)
                        Text(ticket.status, color = StarGold, fontWeight = FontWeight.Bold)
                    }
                    Text("From: ${ticket.reporterName} — ${ticket.details}", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = reply,
                        onValueChange = { reply = it },
                        label = { Text("Admin Reply") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Button(
                            onClick = { onResolveTicket(ticket.id, "RESOLVED", reply.ifBlank { "Resolved by support" }) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive)
                        ) { Text("Resolve") }
                        OutlinedButton(onClick = { onResolveTicket(ticket.id, "DISMISSED", reply.ifBlank { "Dismissed" }) }) { Text("Dismiss") }
                        OutlinedButton(
                            onClick = { onDeleteTicket(ticket.id) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPulse)
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete ticket", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agency Management (${agencies.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Button(
                    onClick = { showCreateAgencyDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    modifier = Modifier.testTag("admin_create_agency_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Create")
                }
            }
        }
        items(agencies, key = { it.id }) { agency ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(agency.name, fontWeight = FontWeight.Bold)
                            Text(
                                "Owner: ${agency.ownerName} • ${agency.commissionRatePercent}% comm • ${agency.hostCount} hosts • ${agency.status}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanGlow
                            )
                        }
                        Switch(
                            checked = agency.status == "ACTIVE",
                            onCheckedChange = { onToggleAgency(agency.id, it) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { editingAgency = agency }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit agency", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = { confirmDeleteAgency = agency },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPulse)
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete agency", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete")
                        }
                    }
                }
            }
        }

        item {
            Text("Admin Roles & Permissions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                    Text("Pick User or Enter UID", style = MaterialTheme.typography.labelSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(users.take(20), key = { "role_pick_${it.userId}" }) { u ->
                            FilterChip(
                                selected = adminTargetUid == u.userId,
                                onClick = { adminTargetUid = u.userId },
                                label = { Text("${u.displayName} (${u.starId})") }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = adminTargetUid,
                        onValueChange = { adminTargetUid = it },
                        label = { Text("User UID to Grant Admin Role") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("SUPER_ADMIN", "MODERATOR", "FINANCE").forEach { role ->
                            FilterChip(selected = adminRoleType == role, onClick = { adminRoleType = role }, label = { Text(role) })
                        }
                    }
                    Button(
                        onClick = {
                            if (adminTargetUid.isNotBlank()) {
                                val matched = users.firstOrNull { it.userId == adminTargetUid.trim() }
                                onGrantAdminRole(
                                    adminTargetUid.trim(),
                                    matched?.displayName ?: "Admin Staff",
                                    adminRoleType,
                                    listOf("MANAGE_USERS", "MANAGE_ROOMS", "MANAGE_FINANCE")
                                )
                                adminTargetUid = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Grant Admin Role") }
                }
            }
        }
        items(admins, key = { it.id }) { admin ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Column {
                        Text(admin.displayName, fontWeight = FontWeight.Bold)
                        Text("${admin.adminRole} • ${admin.adminUid.take(10)}", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(onClick = { onRevokeAdminRole(admin.adminUid) }) { Text("Revoke") }
                }
            }
        }

        item {
            Text("Full Admin Audit Logs (${logs.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(logs.take(25), key = { it.id }) { log ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("${log.action} • ${log.adminName}", fontWeight = FontWeight.SemiBold, color = CyanGlow)
                    Text(log.details, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }

    if (showCreateAgencyDialog || editingAgency != null) {
        val current = editingAgency
        var selectedOwner by remember(current?.id) { mutableStateOf(users.firstOrNull()) }
        var agencyName by remember(current?.id) { mutableStateOf(current?.name.orEmpty()) }
        var agencyDesc by remember(current?.id) { mutableStateOf(current?.description.orEmpty()) }
        var commissionInput by remember(current?.id) { mutableStateOf((current?.commissionRatePercent ?: 10L).toString()) }
        var status by remember(current?.id) { mutableStateOf(current?.status ?: "ACTIVE") }

        AlertDialog(
            onDismissRequest = {
                showCreateAgencyDialog = false
                editingAgency = null
            },
            title = { Text(if (current == null) "Create Agency" else "Edit Agency: ${current.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (current == null) {
                        Text("Select Agency Owner", style = MaterialTheme.typography.labelSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(users.take(15), key = { "ag_owner_${it.userId}" }) { u ->
                                FilterChip(
                                    selected = selectedOwner?.userId == u.userId,
                                    onClick = { selectedOwner = u },
                                    label = { Text(u.displayName) }
                                )
                            }
                        }
                    }
                    OutlinedTextField(value = agencyName, onValueChange = { agencyName = it }, label = { Text("Agency Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = agencyDesc, onValueChange = { agencyDesc = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = commissionInput,
                        onValueChange = { commissionInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Commission Rate % (0-50)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ACTIVE", "SUSPENDED").forEach { st ->
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveAgency(
                            current?.id,
                            selectedOwner,
                            agencyName,
                            agencyDesc,
                            (commissionInput.toLongOrNull() ?: 10L).coerceIn(0L, 50L),
                            status
                        )
                        showCreateAgencyDialog = false
                        editingAgency = null
                    },
                    enabled = agencyName.isNotBlank() && (current != null || selectedOwner != null)
                ) { Text("Save Agency") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCreateAgencyDialog = false
                    editingAgency = null
                }) { Text("Cancel") }
            }
        )
    }

    confirmDeleteAgency?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmDeleteAgency = null },
            title = { Text("Delete Agency?") },
            text = { Text("Remove agency '${target.name}' (${target.ownerName})?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAgency(target.id)
                        confirmDeleteAgency = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteAgency = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AdminRewardsAndReferralsTab(
    settings: PlatformSettings,
    users: List<UserProfile>,
    referrals: List<ReferralRecord>,
    onSaveSettings: (PlatformSettings) -> Unit,
    onAdjustHostMinutes: (String, Long, Long) -> Unit,
    onVerifyReferralMonth: (ReferralRecord) -> Unit,
    onResolveReferralPayout: (ReferralRecord, Boolean, String) -> Unit
) {
    var rewardsEnabled by remember(settings.rewardsEnabled) { mutableStateOf(settings.rewardsEnabled) }
    var liveRewardInput by remember(settings.liveHourlyRewardCoins) { mutableStateOf(settings.liveHourlyRewardCoins.toString()) }
    var partyRewardInput by remember(settings.partyHourlyRewardCoins) { mutableStateOf(settings.partyHourlyRewardCoins.toString()) }
    var pkRewardInput by remember(settings.pkMissionRewardCoins) { mutableStateOf(settings.pkMissionRewardCoins.toString()) }
    var requiredMinutesInput by remember(settings.rewardRequiredMinutes) { mutableStateOf(settings.rewardRequiredMinutes.toString()) }
    var bannerTitleInput by remember(settings.rewardBannerTitle) { mutableStateOf(settings.rewardBannerTitle) }
    var bannerSubtitleInput by remember(settings.rewardBannerSubtitle) { mutableStateOf(settings.rewardBannerSubtitle) }

    var referralBonusInput by remember(settings.referralBonusUsd) { mutableStateOf(settings.referralBonusUsd.toString()) }
    var referralMonths by remember(settings.referralRequiredMonths) { mutableStateOf(settings.referralRequiredMonths.coerceIn(1L, 2L)) }
    var referralHoursInput by remember(settings.referralMinLiveHoursPerMonth) { mutableStateOf(settings.referralMinLiveHoursPerMonth.toString()) }

    var targetUid by remember { mutableStateOf(users.firstOrNull()?.userId.orEmpty()) }
    var testLiveMinutes by remember { mutableStateOf("60") }
    var testPartyMinutes by remember { mutableStateOf("60") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = StarGold)
                Text("Host Hourly Rewards & Banner Control", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Enable Host Reward Center", fontWeight = FontWeight.SemiBold)
                        Switch(checked = rewardsEnabled, onCheckedChange = { rewardsEnabled = it })
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = liveRewardInput,
                            onValueChange = { liveRewardInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Live 1-Hr Coins") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_live_reward_input")
                        )
                        OutlinedTextField(
                            value = partyRewardInput,
                            onValueChange = { partyRewardInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Party 1-Hr Coins") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_party_reward_input")
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = pkRewardInput,
                            onValueChange = { pkRewardInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("PK Mission Coins") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = requiredMinutesInput,
                            onValueChange = { requiredMinutesInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Required Minutes") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = bannerTitleInput,
                        onValueChange = { bannerTitleInput = it },
                        label = { Text("Reward Banner Headline (Urdu / Custom)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bannerSubtitleInput,
                        onValueChange = { bannerSubtitleInput = it },
                        label = { Text("Reward Banner Subtitle") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(18.dp))
                        Text("$25 Referral Bonus Rules", fontWeight = FontWeight.Bold)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = referralBonusInput,
                            onValueChange = { referralBonusInput = it },
                            label = { Text("Refer Bonus (USD)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_referral_bonus_input")
                        )
                        OutlinedTextField(
                            value = referralHoursInput,
                            onValueChange = { referralHoursInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Min Live Hrs / Mo") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text("Active Live Months Needed for Referral Bonus", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = referralMonths == 1L,
                            onClick = { referralMonths = 1L },
                            label = { Text("1 Month Live") }
                        )
                        FilterChip(
                            selected = referralMonths == 2L,
                            onClick = { referralMonths = 2L },
                            label = { Text("2 Months Live") }
                        )
                    }

                    Button(
                        onClick = {
                            onSaveSettings(
                                settings.copy(
                                    rewardsEnabled = rewardsEnabled,
                                    liveHourlyRewardCoins = (liveRewardInput.toLongOrNull() ?: 2000L).coerceIn(0L, 500_000L),
                                    partyHourlyRewardCoins = (partyRewardInput.toLongOrNull() ?: 1000L).coerceIn(0L, 500_000L),
                                    pkMissionRewardCoins = (pkRewardInput.toLongOrNull() ?: 500L).coerceIn(0L, 500_000L),
                                    rewardRequiredMinutes = (requiredMinutesInput.toLongOrNull() ?: 60L).coerceIn(1L, 360L),
                                    rewardBannerTitle = bannerTitleInput.trim().ifBlank { "لائیو ٹاسک لیول کی تفصیلات" },
                                    rewardBannerSubtitle = bannerSubtitleInput.trim().ifBlank { "تفصیلات کے لیے یہاں کلک کریں۔" },
                                    referralBonusUsd = (referralBonusInput.toDoubleOrNull() ?: 25.0).coerceIn(1.0, 5000.0),
                                    referralRequiredMonths = referralMonths,
                                    referralMinLiveHoursPerMonth = (referralHoursInput.toLongOrNull() ?: 20L).coerceIn(1L, 300L)
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_save_reward_settings_button")
                    ) {
                        Text("Save Reward & Referral Settings", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("Grant / Adjust Host Daily Live Minutes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(users.take(15), key = { "reward_user_${it.userId}" }) { user ->
                            FilterChip(
                                selected = targetUid == user.userId,
                                onClick = { targetUid = user.userId },
                                label = { Text("${user.displayName} (${user.dailyLiveMinutes}m/${user.dailyPartyMinutes}m)") }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = targetUid,
                        onValueChange = { targetUid = it },
                        label = { Text("Host User ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = testLiveMinutes,
                            onValueChange = { testLiveMinutes = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Today Live Mins") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = testPartyMinutes,
                            onValueChange = { testPartyMinutes = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Today Party Mins") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            if (targetUid.isNotBlank()) {
                                onAdjustHostMinutes(
                                    targetUid.trim(),
                                    (testLiveMinutes.toLongOrNull() ?: 60L).coerceIn(0L, 1440L),
                                    (testPartyMinutes.toLongOrNull() ?: 60L).coerceIn(0L, 1440L)
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_adjust_minutes_button")
                    ) {
                        Text("Update Host Daily Minutes", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("$25 Referral Verification & Payout Queue (${referrals.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (referrals.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Text(
                        text = "No referred hosts yet. Invitees appear here once they bind a referrer Star ID or invite link.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(referrals, key = { it.id }) { ref ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(14.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${ref.referrerName} -> ${ref.referredUserName}",
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Months: ${ref.completedMonths}/${ref.requiredMonths} • $${ref.rewardUsd.toInt()} Bonus",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanGlow
                                )
                            }
                            Surface(color = StarGold.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                                Text(
                                    text = ref.status,
                                    color = StarGold,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (ref.adminNote.isNotBlank()) {
                            Text(ref.adminNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (ref.status != "PAID" && ref.status != "REJECTED") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (ref.completedMonths < ref.requiredMonths) {
                                    OutlinedButton(
                                        onClick = { onVerifyReferralMonth(ref) },
                                        modifier = Modifier.testTag("admin_verify_month_${ref.id}")
                                    ) {
                                        Text("+1 Verify Month")
                                    }
                                }
                                Button(
                                    onClick = { onResolveReferralPayout(ref, true, "Active monthly streaming verified") },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                                    modifier = Modifier.testTag("admin_pay_referral_${ref.id}")
                                ) {
                                    Text("Pay $${ref.rewardUsd.toInt()}")
                                }
                                OutlinedButton(
                                    onClick = { onResolveReferralPayout(ref, false, "Monthly live requirement not met") }
                                ) {
                                    Text("Reject")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

