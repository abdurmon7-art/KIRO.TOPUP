package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import com.example.data.model.AdminSettingsEntity
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BrandPurplePrimary
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.NagadOrange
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

    var bKashNumber by remember(currentSettings) { mutableStateOf(currentSettings.bKashNumber) }
    var nagadNumber by remember(currentSettings) { mutableStateOf(currentSettings.nagadNumber) }
    var whatsappNumber by remember(currentSettings) { mutableStateOf(currentSettings.whatsappNumber) }
    var telegramChannel by remember(currentSettings) { mutableStateOf(currentSettings.telegramLink) }
    var instructionBn by remember(currentSettings) { mutableStateOf(currentSettings.paymentInstructionBn) }
    var noticeBanner by remember(currentSettings) { mutableStateOf(currentSettings.noticeBanner) }
    var adminPin by remember(currentSettings) { mutableStateOf(currentSettings.adminPin) }
    var maintenanceMode by remember(currentSettings) { mutableStateOf(currentSettings.maintenanceMode) }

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
                text = "Payment Numbers & System Settings",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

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
                            onValueChange = { adminPin = it },
                            label = { Text("Admin Dashboard Access PIN", color = DiamondCyan) },
                            singleLine = true,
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
    }
}
