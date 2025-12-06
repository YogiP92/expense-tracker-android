package com.expensetracker.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    var showExportDialog by remember { mutableStateOf(false) }
    var showClearDataDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var enableNotifications by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Category Management Section
            item {
                SettingsSectionHeader("Categories")
            }
            item {
                SettingsItem(
                    icon = Icons.Filled.Category,
                    title = "Manage Categories",
                    subtitle = "Add, edit or delete expense categories",
                    onClick = { /* TODO: Navigate to category management */ }
                )
            }

            // SMS & Parsing Section
            item {
                SettingsSectionHeader("SMS Parsing")
            }
            item {
                SettingsItem(
                    icon = Icons.Filled.Sms,
                    title = "SMS Patterns",
                    subtitle = "View and manage transaction SMS patterns",
                    onClick = { /* TODO: Navigate to SMS patterns */ }
                )
            }
            item {
                SettingsSwitchItem(
                    icon = Icons.Filled.Notifications,
                    title = "SMS Notifications",
                    subtitle = "Enable automatic transaction detection from SMS",
                    checked = enableNotifications,
                    onCheckedChange = { enableNotifications = it }
                )
            }

            // Currency Section
            item {
                SettingsSectionHeader("Currency")
            }
            item {
                SettingsItem(
                    icon = Icons.Filled.CurrencyRupee,
                    title = "Default Currency",
                    subtitle = "INR (₹)",
                    onClick = { /* TODO: Navigate to currency selection */ }
                )
            }

            // Data Management Section
            item {
                SettingsSectionHeader("Data Management")
            }
            item {
                SettingsItem(
                    icon = Icons.Filled.FileDownload,
                    title = "Export Data",
                    subtitle = "Export transactions as Excel or CSV",
                    onClick = { showExportDialog = true }
                )
            }
            item {
                SettingsItem(
                    icon = Icons.Filled.Backup,
                    title = "Backup & Restore",
                    subtitle = "Backup or restore your transaction data",
                    onClick = { /* TODO: Navigate to backup/restore */ }
                )
            }
            item {
                SettingsItem(
                    icon = Icons.Filled.DeleteForever,
                    title = "Clear All Data",
                    subtitle = "Delete all transactions and reset the app",
                    onClick = { showClearDataDialog = true },
                    isDestructive = true
                )
            }

            // App Info Section
            item {
                SettingsSectionHeader("About")
            }
            item {
                SettingsItem(
                    icon = Icons.Filled.Info,
                    title = "App Information",
                    subtitle = "Version 1.0.0",
                    onClick = { showAboutDialog = true }
                )
            }
            item {
                SettingsItem(
                    icon = Icons.Filled.Description,
                    title = "Open Source Licenses",
                    subtitle = "View third-party licenses",
                    onClick = { /* TODO: Navigate to licenses */ }
                )
            }
            item {
                SettingsItem(
                    icon = Icons.Filled.Code,
                    title = "GitHub Repository",
                    subtitle = "View source code and contribute",
                    onClick = { /* TODO: Open GitHub */ }
                )
            }

            // Add bottom spacing
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Export Dialog
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Export Data") },
            text = { Text("Choose export format for your transaction data.") },
            confirmButton = {
                TextButton(onClick = {
                    // TODO: Export as Excel
                    showExportDialog = false
                }) {
                    Text("Export Excel")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    // TODO: Export as CSV
                    showExportDialog = false
                }) {
                    Text("Export CSV")
                }
            }
        )
    }

    // Clear Data Dialog
    if (showClearDataDialog) {
        AlertDialog(
            onDismissRequest = { showClearDataDialog = false },
            title = { Text("Clear All Data?") },
            text = { Text("This will permanently delete all your transactions and settings. This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        // TODO: Clear all data
                        showClearDataDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Clear All Data")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDataDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // About Dialog
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("Expense Tracker") },
            text = {
                Column {
                    Text("Version: 1.0.0")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("A privacy-focused offline expense tracking app that automatically parses transaction SMS messages.")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Features:")
                    Text("• 100% Offline - No internet required")
                    Text("• Automatic SMS parsing")
                    Text("• Smart categorization")
                    Text("• Detailed analytics")
                    Text("• Excel/CSV export")
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isDestructive) MaterialTheme.colorScheme.error
                   else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isDestructive) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
