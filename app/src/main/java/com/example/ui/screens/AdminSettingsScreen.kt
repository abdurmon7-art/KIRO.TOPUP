package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Api
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AdminSettingsEntity
import com.example.data.model.FreeFireApiConfigEntity
import com.example.data.model.FreeFireRegionEntity
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BrandPurplePrimary
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusSuccessGreen
import com.example.ui.theme.TextGrayMuted
import com.example.ui.viewmodel.TopUpViewModel

@Composable
fun AdminSettingsScreen(
    viewModel: TopUpViewModel,
    onBack: () -> Unit
) {
    val settingsState by viewModel.adminSettings.collectAsState()
    val currentSettings = settingsState ?: AdminSettingsEntity()

    val ffConfigState by viewModel.freeFireConfig.collectAsState()
    val currentFfConfig = ffConfigState ?: FreeFireApiConfigEntity()

    val allRegions by viewModel.allRegions.collectAsState()
    val apiTestResult by viewModel.apiTestResult.collectAsState()
    val isTestingApi by viewModel.isTestingApi.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }

    // System Settings States
    var bKashNumber by remember(currentSettings) { mutableStateOf(currentSettings.bKashNumber) }
    var nagadNumber by remember(currentSettings) { mutableStateOf(currentSettings.nagadNumber) }
    var whatsappNumber by remember(currentSettings) { mutableStateOf(currentSettings.whatsappNumber) }
    var telegramChannel by remember(currentSettings) { mutableStateOf(currentSettings.telegramLink) }
    var instructionBn by remember(currentSettings) { mutableStateOf(currentSettings.paymentInstructionBn) }
    var noticeBanner by remember(currentSettings) { mutableStateOf(currentSettings.noticeBanner) }
    var adminPin by remember(currentSettings) { mutableStateOf(currentSettings.adminPin) }
    var maintenanceMode by remember(currentSettings) { mutableStateOf(currentSettings.maintenanceMode) }

    // Free Fire API States
    var providerName by remember(currentFfConfig) { mutableStateOf(currentFfConfig.providerName) }
    var baseUrl by remember(currentFfConfig) { mutableStateOf(currentFfConfig.baseUrl) }
    var playerInfoEndpoint by remember(currentFfConfig) { mutableStateOf(currentFfConfig.playerInfoEndpoint) }
    var topUpEndpoint by remember(currentFfConfig) { mutableStateOf(currentFfConfig.topUpEndpoint) }
    var apiKey by remember(currentFfConfig) { mutableStateOf(currentFfConfig.apiKey) }
    var apiSecret by remember(currentFfConfig) { mutableStateOf(currentFfConfig.apiSecret) }
    var defaultRegionCode by remember(currentFfConfig) { mutableStateOf(currentFfConfig.defaultRegionCode) }
    var timeoutStr by remember(currentFfConfig) { mutableStateOf(currentFfConfig.requestTimeoutMs.toString()) }
    var apiEnabled by remember(currentFfConfig) { mutableStateOf(currentFfConfig.apiEnabled) }
    var isMockMode by remember(currentFfConfig) { mutableStateOf(currentFfConfig.isMockMode) }
    var skipUidValidation by remember(currentFfConfig) { mutableStateOf(currentFfConfig.skipUidValidation) }

    var showApiKey by remember { mutableStateOf(false) }
    var showApiSecret by remember { mutableStateOf(false) }

    // Test API Box States
    var testUid by remember { mutableStateOf("192837465") }
    var testRegion by remember { mutableStateOf("BD") }

    // Add Region States
    var newRegionName by remember { mutableStateOf("") }
    var newRegionCode by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0F172A))
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "Admin System & API Settings",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        // Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color(0xFF0F172A),
            contentColor = Color.White,
            indicator = { tabPositions ->
                TabRowDefaults.Indicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = DiamondCyan,
                    height = 3.dp
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("General & Payment", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Api, contentDescription = null, modifier = Modifier.size(16.dp), tint = DiamondCyan)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Free Fire API & Regions", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DiamondCyan)
                    }
                }
            )
        }

        if (selectedTab == 0) {
            // Tab 0: General System Settings
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp)
            ) {
                // 1. Payment Numbers Card
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF243048)),
                        modifier = Modifier.fillMaxWidth().testTag("admin_settings_payment_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Merchant Payment Numbers (Dynamic)",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "These numbers appear across all customer deposit & checkout cards dynamically.",
                                color = TextGrayMuted,
                                fontSize = 11.sp
                            )

                            OutlinedTextField(
                                value = bKashNumber,
                                onValueChange = { bKashNumber = it },
                                label = { Text("Official bKash Send Money Number", color = BkashPink) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("admin_bkash_number_input")
                            )

                            OutlinedTextField(
                                value = nagadNumber,
                                onValueChange = { nagadNumber = it },
                                label = { Text("Official Nagad Send Money Number", color = NagadOrange) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("admin_nagad_number_input")
                            )
                        }
                    }
                }

                // 2. Bangla Instruction & Notice Banner
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF243048)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Customer Instructions & Notice Banner",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )

                            OutlinedTextField(
                                value = instructionBn,
                                onValueChange = { instructionBn = it },
                                label = { Text("Payment Card Instruction (Bangla)", color = TextGrayMuted) },
                                minLines = 2,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = noticeBanner,
                                onValueChange = { noticeBanner = it },
                                label = { Text("Global Notice / Announcement Banner", color = TextGrayMuted) },
                                minLines = 2,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // 3. Social & Security
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF243048)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Support Channels & Admin Security",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )

                            OutlinedTextField(
                                value = whatsappNumber,
                                onValueChange = { whatsappNumber = it },
                                label = { Text("Support WhatsApp Number", color = TextGrayMuted) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = telegramChannel,
                                onValueChange = { telegramChannel = it },
                                label = { Text("Telegram Channel Link", color = TextGrayMuted) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = adminPin,
                                onValueChange = { newValue ->
                                    if (newValue.length <= 5 && newValue.all { it.isDigit() }) {
                                        adminPin = newValue
                                    }
                                },
                                label = { Text("Admin Dashboard Access PIN (5 digits)", color = DiamondCyan) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                visualTransformation = PasswordVisualTransformation(),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Divider(color = Color(0xFF243048))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = "Maintenance Mode", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(text = "Temporarily disable top-up orders for updates", color = TextGrayMuted, fontSize = 11.sp)
                                }
                                Switch(
                                    checked = maintenanceMode,
                                    onCheckedChange = { maintenanceMode = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = StatusSuccessGreen)
                                )
                            }
                        }
                    }
                }

                // Save Settings Button
                item {
                    Button(
                        onClick = {
                            val updated = currentSettings.copy(
                                bKashNumber = bKashNumber,
                                nagadNumber = nagadNumber,
                                whatsappNumber = whatsappNumber,
                                telegramLink = telegramChannel,
                                paymentInstructionBn = instructionBn,
                                noticeBanner = noticeBanner,
                                adminPin = adminPin,
                                maintenanceMode = maintenanceMode,
                                updatedAt = System.currentTimeMillis()
                            )
                            viewModel.saveAdminSettings(updated)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_save_settings_btn")
                    ) {
                        Icon(imageVector = Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Save All System Settings",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        } else {
            // Tab 1: Free Fire API & Region Settings
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp)
            ) {
                // Provider Status Indicator Header
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isMockMode || baseUrl.isBlank()) Color(0xFF1E293B) else Color(0xFF064E3B).copy(alpha = 0.4f)
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isMockMode || baseUrl.isBlank()) GoldCoin.copy(alpha = 0.5f) else StatusSuccessGreen
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (isMockMode || baseUrl.isBlank()) GoldCoin.copy(alpha = 0.2f) else StatusSuccessGreen.copy(alpha = 0.2f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isMockMode || baseUrl.isBlank()) Icons.Filled.Info else Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = if (isMockMode || baseUrl.isBlank()) GoldCoin else StatusSuccessGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isMockMode || baseUrl.isBlank()) "Test / Mock Mode Active" else "Live Authorized Gateway",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = if (isMockMode || baseUrl.isBlank()) "Simulating Free Fire player lookups & instant orders safely" else "Connected to: ${baseUrl.take(30)}...",
                                        color = TextGrayMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // 1. API Gateway Configuration Card
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF243048)),
                        modifier = Modifier.fillMaxWidth().testTag("admin_ff_api_config_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Free Fire API Gateway Configuration",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Keys and secrets are protected and handled only by the secure repository layer.",
                                color = TextGrayMuted,
                                fontSize = 11.sp
                            )

                            OutlinedTextField(
                                value = providerName,
                                onValueChange = { providerName = it },
                                label = { Text("Provider Name (e.g. Authorized FF Partner, SmileOne)", color = DiamondCyan) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = baseUrl,
                                onValueChange = { baseUrl = it },
                                label = { Text("API Base URL (e.g. https://api.topupgateway.com)", color = TextGrayMuted) },
                                placeholder = { Text("Leave blank to use smart Mock Mode", color = TextGrayMuted, fontSize = 12.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = playerInfoEndpoint,
                                    onValueChange = { playerInfoEndpoint = it },
                                    label = { Text("Player Info Endpoint", color = TextGrayMuted, fontSize = 11.sp) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = topUpEndpoint,
                                    onValueChange = { topUpEndpoint = it },
                                    label = { Text("Top-Up Endpoint", color = TextGrayMuted, fontSize = 11.sp) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // API Key (Masked)
                            OutlinedTextField(
                                value = apiKey,
                                onValueChange = { apiKey = it },
                                label = { Text("API Key / Bearer Token", color = TextGrayMuted) },
                                singleLine = true,
                                visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showApiKey = !showApiKey }) {
                                        Icon(
                                            imageVector = if (showApiKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = "Toggle Key Visibility",
                                            tint = TextGrayMuted
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // API Secret (Masked)
                            OutlinedTextField(
                                value = apiSecret,
                                onValueChange = { apiSecret = it },
                                label = { Text("API Secret (Optional)", color = TextGrayMuted) },
                                singleLine = true,
                                visualTransformation = if (showApiSecret) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showApiSecret = !showApiSecret }) {
                                        Icon(
                                            imageVector = if (showApiSecret) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = "Toggle Secret Visibility",
                                            tint = TextGrayMuted
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = defaultRegionCode,
                                    onValueChange = { defaultRegionCode = it },
                                    label = { Text("Default Region Code", color = TextGrayMuted, fontSize = 11.sp) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = timeoutStr,
                                    onValueChange = { timeoutStr = it },
                                    label = { Text("Timeout (ms)", color = TextGrayMuted, fontSize = 11.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Divider(color = Color(0xFF243048), modifier = Modifier.padding(vertical = 4.dp))

                            // Switch: Enable Free Fire API
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Enable Free Fire API Check", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Customers can check Player UIDs before top-up", color = TextGrayMuted, fontSize = 11.sp)
                                }
                                Switch(
                                    checked = apiEnabled,
                                    onCheckedChange = { apiEnabled = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = StatusSuccessGreen)
                                )
                            }

                            // Switch: Test / Mock Mode
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Test / Mock Mode Simulation", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Safe realistic player nicknames without connecting external API", color = TextGrayMuted, fontSize = 11.sp)
                                }
                                Switch(
                                    checked = isMockMode,
                                    onCheckedChange = { isMockMode = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = GoldCoin)
                                )
                            }

                            // Switch: Skip UID Validation
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Emergency: Skip UID Validation", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Allow orders even if player check API is experiencing downtime", color = TextGrayMuted, fontSize = 11.sp)
                                }
                                Switch(
                                    checked = skipUidValidation,
                                    onCheckedChange = { skipUidValidation = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = StatusErrorRed)
                                )
                            }
                        }
                    }
                }

                // Save Free Fire API Settings Button
                item {
                    Button(
                        onClick = {
                            val updated = currentFfConfig.copy(
                                providerName = providerName.trim(),
                                baseUrl = baseUrl.trim(),
                                playerInfoEndpoint = playerInfoEndpoint.trim(),
                                topUpEndpoint = topUpEndpoint.trim(),
                                apiKey = apiKey.trim(),
                                apiSecret = apiSecret.trim(),
                                defaultRegionCode = defaultRegionCode.trim().uppercase(),
                                requestTimeoutMs = timeoutStr.toLongOrNull() ?: 15000L,
                                apiEnabled = apiEnabled,
                                isMockMode = isMockMode,
                                skipUidValidation = skipUidValidation,
                                updatedAt = System.currentTimeMillis()
                            )
                            viewModel.saveFreeFireConfig(updated)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_save_ff_api_btn")
                    ) {
                        Icon(imageVector = Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Save Free Fire API Configuration",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                // 2. Test Connection Box
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DiamondCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().testTag("admin_api_test_connection_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Filled.Speed, contentDescription = null, tint = DiamondCyan, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Test Connection & Player Lookup",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                            Text(
                                text = "Verify that the player lookup adapter returns proper nickname and server response.",
                                color = TextGrayMuted,
                                fontSize = 11.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = testUid,
                                    onValueChange = { testUid = it },
                                    label = { Text("Test Player UID", color = TextGrayMuted, fontSize = 11.sp) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1.5f).testTag("admin_test_uid_input")
                                )
                                OutlinedTextField(
                                    value = testRegion,
                                    onValueChange = { testRegion = it },
                                    label = { Text("Region (e.g. BD)", color = TextGrayMuted, fontSize = 11.sp) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).testTag("admin_test_region_input")
                                )
                            }

                            Button(
                                onClick = {
                                    viewModel.testAdminApiConnection(testUid, testRegion)
                                },
                                enabled = !isTestingApi,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("admin_test_api_btn")
                            ) {
                                if (isTestingApi) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Testing API Provider...", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(imageVector = Icons.Filled.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Test Player API Connection", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Result Display
                            if (apiTestResult != null) {
                                val res = apiTestResult!!
                                Surface(
                                    color = if (res.success) Color(0xFF064E3B).copy(alpha = 0.5f) else StatusErrorRed.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (res.success) StatusSuccessGreen else StatusErrorRed
                                    ),
                                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (res.success) "✓ Connection Success" else "✗ API Check Failed",
                                                color = if (res.success) StatusSuccessGreen else StatusErrorRed,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                            Text(
                                                text = "${res.responseTimeMs} ms",
                                                color = DiamondCyan,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }

                                        if (res.success) {
                                            Text(text = "Player UID: ${res.uid}", color = Color.White, fontSize = 12.sp)
                                            Text(text = "Player Name: ${res.playerName}", color = StatusSuccessGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(text = "Region: ${res.region}", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                                            Text(text = "Provider: ${res.provider} (${if (res.isMock) "Mock Mode" else "Live HTTP"})", color = TextGrayMuted, fontSize = 11.sp)
                                        } else {
                                            Text(text = "Error: ${res.error ?: "PLAYER_NOT_FOUND"}", color = StatusErrorRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text(text = "Raw Status: ${res.rawStatus}", color = TextGrayMuted, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Server / Region Management
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF243048)),
                        modifier = Modifier.fillMaxWidth().testTag("admin_regions_management_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Filled.Public, contentDescription = null, tint = DiamondCyan, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Free Fire Server / Region Management",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                            Text(
                                text = "Active regions appear in the customer checkout dropdown/chips.",
                                color = TextGrayMuted,
                                fontSize = 11.sp
                            )

                            // Region List
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                allRegions.forEach { region ->
                                    Surface(
                                        color = Color(0xFF0F172A),
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF243048)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(text = region.displayName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text(text = "Provider Code: ${region.providerCode}", color = DiamondCyan, fontSize = 11.sp)
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Switch(
                                                    checked = region.isActive,
                                                    onCheckedChange = { viewModel.toggleRegionActive(region.id, it) },
                                                    colors = SwitchDefaults.colors(checkedThumbColor = StatusSuccessGreen)
                                                )
                                                IconButton(
                                                    onClick = { viewModel.deleteRegion(region.id) }
                                                ) {
                                                    Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete", tint = StatusErrorRed, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Divider(color = Color(0xFF243048), modifier = Modifier.padding(vertical = 4.dp))

                            // Add New Region
                            Text(text = "Add New Region", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = newRegionName,
                                    onValueChange = { newRegionName = it },
                                    label = { Text("Name (e.g. Malaysia)", color = TextGrayMuted, fontSize = 11.sp) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1.5f)
                                )
                                OutlinedTextField(
                                    value = newRegionCode,
                                    onValueChange = { newRegionCode = it },
                                    label = { Text("Code (MY)", color = TextGrayMuted, fontSize = 11.sp) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Button(
                                onClick = {
                                    viewModel.addRegion(newRegionName, newRegionCode)
                                    newRegionName = ""
                                    newRegionCode = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Server Region", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
