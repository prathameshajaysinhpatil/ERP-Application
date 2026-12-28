package com.example.balaji_earthmovers.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DriveEta
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.balaji_earthmovers.data.local.entity.PaymentMode
import com.example.balaji_earthmovers.ui.theme.ExpenseRed
import com.example.balaji_earthmovers.ui.theme.ProfitGreen
import com.example.balaji_earthmovers.ui.viewmodel.BalajiViewModel
import com.example.balaji_earthmovers.ui.util.DatePickerField
import com.example.balaji_earthmovers.ui.util.DropdownOption
import com.example.balaji_earthmovers.ui.util.ProfessionalDropdownField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkEntryDialog(
    viewModel: BalajiViewModel,
    initialDateMillis: Long = System.currentTimeMillis(),
    onDismiss: () -> Unit
) {
    val formState by viewModel.workFormState.collectAsState()
    val vehicles by viewModel.allVehicles.collectAsState()
    val drivers by viewModel.allDrivers.collectAsState()
    val customers by viewModel.allCustomers.collectAsState()

    var vehicleExpanded by remember { mutableStateOf(false) }
    var driverExpanded by remember { mutableStateOf(false) }
    var customerExpanded by remember { mutableStateOf(false) }
    var paymentModeExpanded by remember { mutableStateOf(false) }

    var showOcrScanner by remember { mutableStateOf(false) }
    var workDate by remember(initialDateMillis) { mutableStateOf(initialDateMillis) }

    var currentSpeechTarget by remember { mutableStateOf<String?>(null) }
    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.trim() ?: ""
            if (spoken.isNotBlank()) {
                when (currentSpeechTarget) {
                    "workName" -> viewModel.updateWorkForm { s -> s.copy(workName = spoken) }
                    "newCustomerName" -> viewModel.updateWorkForm { s -> s.copy(newCustomerName = spoken) }
                    "hours" -> {
                        val digits = spoken.filter { it.isDigit() || it == '.' }
                        viewModel.updateWorkForm { s -> s.copy(totalHours = digits) }
                    }
                    "rate" -> {
                        val digits = spoken.filter { it.isDigit() || it == '.' }
                        viewModel.updateWorkForm { s -> s.copy(hourlyRate = digits) }
                    }
                    "fixedAmount" -> {
                        val digits = spoken.filter { it.isDigit() || it == '.' }
                        viewModel.updateWorkForm { s -> s.copy(fixedAmount = digits) }
                    }
                    "settledAmount" -> {
                        val digits = spoken.filter { it.isDigit() || it == '.' }
                        viewModel.updateWorkForm { s -> s.copy(finalSettledAmount = digits) }
                    }
                    "paidAmount" -> {
                        val digits = spoken.filter { it.isDigit() || it == '.' }
                        viewModel.updateWorkForm { s -> s.copy(initialPaidAmount = digits) }
                    }
                    "auto_workName" -> {
                        viewModel.updateWorkForm { s -> s.copy(workName = spoken) }
                        currentSpeechTarget = if (formState.isFixedAmount) "auto_fixedAmount" else "auto_hours"
                    }
                    "auto_hours" -> {
                        val digits = spoken.filter { it.isDigit() || it == '.' }
                        viewModel.updateWorkForm { s -> s.copy(totalHours = digits) }
                        currentSpeechTarget = "auto_rate"
                    }
                    "auto_rate" -> {
                        val digits = spoken.filter { it.isDigit() || it == '.' }
                        viewModel.updateWorkForm { s -> s.copy(hourlyRate = digits) }
                        currentSpeechTarget = "auto_paidAmount"
                    }
                    "auto_fixedAmount" -> {
                        val digits = spoken.filter { it.isDigit() || it == '.' }
                        viewModel.updateWorkForm { s -> s.copy(fixedAmount = digits) }
                        currentSpeechTarget = "auto_paidAmount"
                    }
                    "auto_paidAmount" -> {
                        val digits = spoken.filter { it.isDigit() || it == '.' }
                        viewModel.updateWorkForm { s -> s.copy(initialPaidAmount = digits) }
                        currentSpeechTarget = null
                    }
                }
            }
        }
    }

    LaunchedEffect(currentSpeechTarget) {
        when (currentSpeechTarget) {
            "auto_workName" -> {
                try {
                    speechLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "पायरी १: कामाचे नाव सांगा (Step 1: Speak Work Title / Site)")
                    })
                } catch (_: Exception) { currentSpeechTarget = null }
            }
            "auto_hours" -> {
                try {
                    speechLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "पायरी २: कामाचे तास सांगा (Step 2: Speak Hours Worked)")
                    })
                } catch (_: Exception) { currentSpeechTarget = null }
            }
            "auto_rate" -> {
                try {
                    speechLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "पायरी ३: ताशी दर सांगा (Step 3: Speak Hourly Rate)")
                    })
                } catch (_: Exception) { currentSpeechTarget = null }
            }
            "auto_fixedAmount" -> {
                try {
                    speechLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "पायरी २: ठरलेली रक्कम सांगा (Step 2: Speak Fixed Work Amount)")
                    })
                } catch (_: Exception) { currentSpeechTarget = null }
            }
            "auto_paidAmount" -> {
                try {
                    speechLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "पायरी ४: जमा झालेली रक्कम सांगा (Step 4: Speak Amount Paid)")
                    })
                } catch (_: Exception) { currentSpeechTarget = null }
            }
        }
    }

    if (showOcrScanner) {
        DocumentScanDialog(
            targetType = "Work",
            onDismiss = { showOcrScanner = false },
            onDataExtracted = { scanned ->
                viewModel.updateWorkForm { s ->
                    // Match vehicle from scanned vehicleNumber or text
                    val matchedVehicle = vehicles.find { v ->
                        scanned.vehicleNumber.isNotBlank() &&
                        (v.vehicleNumber.contains(scanned.vehicleNumber, ignoreCase = true) ||
                         scanned.vehicleNumber.contains(v.vehicleNumber.replace("-", ""), ignoreCase = true))
                    }
                    val vehicleId = matchedVehicle?.id ?: s.selectedVehicleId
                    val driverId = matchedVehicle?.currentDriverId ?: s.selectedDriverId

                    // Match customer from scanned name
                    val matchedCust = customers.find { c ->
                        (scanned.name.isNotBlank() && c.name.contains(scanned.name, ignoreCase = true)) ||
                        (scanned.mobileNumber.isNotBlank() && c.mobileNumber == scanned.mobileNumber)
                    }
                    val custId = matchedCust?.id ?: s.selectedCustomerId

                    s.copy(
                        workName = if (scanned.name.isNotBlank()) "Site - ${scanned.name}" else s.workName,
                        selectedVehicleId = vehicleId,
                        selectedDriverId = driverId,
                        selectedCustomerId = custId,
                        isNewCustomer = if (matchedCust != null) false else s.isNewCustomer,
                        totalHours = if (scanned.hours.isNotBlank()) scanned.hours else s.totalHours,
                        hourlyRate = if (scanned.rate.isNotBlank()) scanned.rate else s.hourlyRate,
                        fixedAmount = if (scanned.amount.isNotBlank()) scanned.amount else s.fixedAmount,
                        initialPaidAmount = if (scanned.amount.isNotBlank() && s.isFixedAmount) scanned.amount else s.initialPaidAmount
                    )
                }
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        ),
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .imePadding(),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Add Work Entry", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { currentSpeechTarget = "auto_workName" },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = "Voice Fill", modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Voice", fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = { showOcrScanner = true },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Scan", fontSize = 11.sp)
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Assign vehicle, driver & customer. Enter hours/rate or fixed amount and the exact payment received.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                DatePickerField(
                    label = "Work Date",
                    dateMillis = workDate,
                    onDateSelected = { workDate = it },
                    modifier = Modifier.fillMaxWidth()
                )

                // Work Name
                OutlinedTextField(
                    value = formState.workName,
                    onValueChange = { viewModel.updateWorkForm { s -> s.copy(workName = it) } },
                    label = { Text("Work Title / Site Name *") },
                    trailingIcon = {
                        IconButton(onClick = {
                            currentSpeechTarget = "workName"
                            try {
                                speechLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "कामाचे नाव सांगा (Speak Work Title)")
                                })
                            } catch (_: Exception) {}
                        }) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Input", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    isError = formState.workNameError != null,
                    supportingText = formState.workNameError?.let { { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )

                // Vehicle Selector Dropdown
                val vehicleOptions = remember(vehicles) {
                    vehicles.map { v ->
                        DropdownOption(
                            value = v.id,
                            label = v.vehicleName,
                            subtitle = v.vehicleNumber
                        )
                    }
                }
                val selectedVehicle = vehicles.find { it.id == formState.selectedVehicleId }
                ProfessionalDropdownField(
                    label = "Assigned Vehicle *",
                    options = vehicleOptions,
                    selectedValue = formState.selectedVehicleId.ifBlank { null },
                    displayText = selectedVehicle?.let { "${it.vehicleName} (${it.vehicleNumber})" },
                    leadingIcon = Icons.Default.DriveEta,
                    isError = formState.vehicleError != null,
                    supportingText = formState.vehicleError,
                    onOptionSelected = { vehicleId ->
                        val vehicle = vehicles.find { it.id == vehicleId }
                        viewModel.updateWorkForm { s ->
                            s.copy(
                                selectedVehicleId = vehicleId,
                                vehicleError = null,
                                selectedDriverId = vehicle?.currentDriverId ?: s.selectedDriverId,
                                driverError = if (vehicle?.currentDriverId != null) null else s.driverError
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Driver Selector Dropdown (auto-assigned from vehicle)
                val driverOptions = remember(drivers) {
                    drivers.map { d ->
                        DropdownOption(
                            value = d.id,
                            label = d.driverName,
                            subtitle = d.mobileNumber.ifBlank { null }
                        )
                    }
                }
                val selectedDriver = drivers.find { it.id == formState.selectedDriverId }
                ProfessionalDropdownField(
                    label = "Operating Driver *",
                    options = driverOptions,
                    selectedValue = formState.selectedDriverId.ifBlank { null },
                    displayText = selectedDriver?.let {
                        if (it.mobileNumber.isNotBlank()) "${it.driverName} (${it.mobileNumber})" else it.driverName
                    },
                    leadingIcon = Icons.Default.Person,
                    isError = formState.driverError != null,
                    supportingText = formState.driverError,
                    onOptionSelected = { driverId ->
                        viewModel.updateWorkForm { s -> s.copy(selectedDriverId = driverId, driverError = null) }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Customer Selector: Existing Dropdown or Quick Add New Customer (Name Only)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !formState.isNewCustomer,
                        onClick = {
                            viewModel.updateWorkForm { s ->
                                s.copy(isNewCustomer = false)
                            }
                        },
                        label = { Text("Existing Customer", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = formState.isNewCustomer,
                        onClick = {
                            viewModel.updateWorkForm { s ->
                                s.copy(isNewCustomer = true, selectedCustomerId = "", customerError = null)
                            }
                        },
                        label = { Text("+ New Customer", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (formState.isNewCustomer) {
                    OutlinedTextField(
                        value = formState.newCustomerName,
                        onValueChange = { viewModel.updateWorkForm { s -> s.copy(newCustomerName = it) } },
                        label = { Text("New Customer Name *") },
                        placeholder = { Text("Enter customer name (phone not required)") },
                        leadingIcon = { Icon(Icons.Default.PersonAdd, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        trailingIcon = {
                            IconButton(onClick = {
                                currentSpeechTarget = "newCustomerName"
                                try {
                                    speechLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "नवीन ग्राहकाचे नाव सांगा (Speak New Customer Name)")
                                    })
                                } catch (_: Exception) {}
                            }) {
                                Icon(Icons.Default.Mic, contentDescription = "Voice Input", tint = MaterialTheme.colorScheme.primary)
                            }
                        },
                        supportingText = {
                            Text(
                                "Customer will be saved automatically with this work (no phone required).",
                                fontSize = 11.sp
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    val customerOptions = remember(customers) {
                        customers.map { c ->
                            DropdownOption(
                                value = c.id,
                                label = c.name,
                                subtitle = c.mobileNumber.ifBlank { null },
                                badge = if (c.pendingBalance > 0) "Due ₹${"%.0f".format(c.pendingBalance)}" else null
                            )
                        }
                    }
                    val selectedCustomer = customers.find { it.id == formState.selectedCustomerId }
                    ProfessionalDropdownField(
                        label = "Customer / Client *",
                        options = customerOptions,
                        selectedValue = formState.selectedCustomerId.ifBlank { null },
                        displayText = selectedCustomer?.let {
                            if (it.mobileNumber.isNotBlank()) "${it.name} (${it.mobileNumber})" else it.name
                        },
                        leadingIcon = Icons.Default.Business,
                        actionLabel = "+ Add New Customer (फक्त नाव)",
                        actionIcon = Icons.Default.PersonAdd,
                        onActionClick = {
                            viewModel.updateWorkForm { s ->
                                s.copy(
                                    isNewCustomer = true,
                                    selectedCustomerId = "",
                                    customerError = null
                                )
                            }
                        },
                        onOptionSelected = { customerId ->
                            viewModel.updateWorkForm { s ->
                                s.copy(
                                    selectedCustomerId = customerId,
                                    customerError = null,
                                    isNewCustomer = false
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Pricing Option: Hourly Work vs Fixed Amount
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !formState.isFixedAmount,
                        onClick = { viewModel.updateWorkForm { s -> s.copy(isFixedAmount = false) } },
                        label = { Text("Hourly Work") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = formState.isFixedAmount,
                        onClick = { viewModel.updateWorkForm { s -> s.copy(isFixedAmount = true) } },
                        label = { Text("Fixed Amount") },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (formState.isFixedAmount) {
                    // Fixed Amount Input
                    OutlinedTextField(
                        value = formState.fixedAmount,
                        onValueChange = { viewModel.updateWorkForm { s -> s.copy(fixedAmount = it) } },
                        label = { Text("Fixed Work Amount (₹) *") },
                        trailingIcon = {
                            IconButton(onClick = {
                                currentSpeechTarget = "fixedAmount"
                                try {
                                    speechLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "रक्कम सांगा (Speak Fixed Amount)")
                                    })
                                } catch (_: Exception) {}
                            }) {
                                Icon(Icons.Default.Mic, contentDescription = "Voice Input", tint = MaterialTheme.colorScheme.primary)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = formState.fixedAmountError != null,
                        supportingText = formState.fixedAmountError?.let { { Text(it) } },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Optional Hours Input
                    OutlinedTextField(
                        value = formState.totalHours,
                        onValueChange = { viewModel.updateWorkForm { s -> s.copy(totalHours = it) } },
                        label = { Text("Hours Worked (Optional)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    // Hours & Rate Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = formState.totalHours,
                            onValueChange = { viewModel.updateWorkForm { s -> s.copy(totalHours = it) } },
                            label = { Text("Hours *") },
                            trailingIcon = {
                                IconButton(onClick = {
                                    currentSpeechTarget = "hours"
                                    try {
                                        speechLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                            putExtra(RecognizerIntent.EXTRA_PROMPT, "तास सांगा (Speak Hours)")
                                        })
                                    } catch (_: Exception) {}
                                }) {
                                    Icon(Icons.Default.Mic, contentDescription = "Voice Input", tint = MaterialTheme.colorScheme.primary)
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            isError = formState.totalHoursError != null,
                            supportingText = formState.totalHoursError?.let { { Text(it) } },
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = formState.hourlyRate,
                            onValueChange = { viewModel.updateWorkForm { s -> s.copy(hourlyRate = it) } },
                            label = { Text("Rate (₹/hr) *") },
                            trailingIcon = {
                                IconButton(onClick = {
                                    currentSpeechTarget = "rate"
                                    try {
                                        speechLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                            putExtra(RecognizerIntent.EXTRA_PROMPT, "दर सांगा (Speak Hourly Rate)")
                                        })
                                    } catch (_: Exception) {}
                                }) {
                                    Icon(Icons.Default.Mic, contentDescription = "Voice Input", tint = MaterialTheme.colorScheme.primary)
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            isError = formState.hourlyRateError != null,
                            supportingText = formState.hourlyRateError?.let { { Text(it) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // ==================== WORK PAYMENT (EXACT AMOUNT PAID & FINAL SETTLED AMOUNT) ====================
                // Prominently placed directly below both Fixed & Hourly payment modes
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Work Payment & Final Settlement:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Final Negotiated / Settled Amount Field (Bargain/Discounted Total)
                        OutlinedTextField(
                            value = formState.finalSettledAmount,
                            onValueChange = { viewModel.updateWorkForm { s -> s.copy(finalSettledAmount = it) } },
                            label = { Text("Final Settled Amount (₹) / ठरलेली अंतिम रक्कम") },
                            placeholder = { Text("Calculated: ₹${"%.0f".format(formState.totalAmount)} (Enter if bargained)") },
                            trailingIcon = {
                                IconButton(onClick = {
                                    currentSpeechTarget = "settledAmount"
                                    try {
                                        speechLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                            putExtra(RecognizerIntent.EXTRA_PROMPT, "अंतिम रक्कम सांगा (Speak Settled Amount)")
                                        })
                                    } catch (_: Exception) {}
                                }) {
                                    Icon(Icons.Default.Mic, contentDescription = "Voice Input", tint = MaterialTheme.colorScheme.primary)
                                }
                            },
                            supportingText = {
                                Text(
                                    if (formState.finalSettledAmount.isNotBlank())
                                        "Negotiated final amount will be billed instead of ₹${"%.0f".format(formState.totalAmount)}"
                                    else
                                        "Leave blank to use calculated amount (₹${"%.0f".format(formState.totalAmount)})",
                                    fontSize = 11.sp
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = formState.initialPaidAmount,
                                onValueChange = { viewModel.updateWorkForm { s -> s.copy(initialPaidAmount = it) } },
                                label = { Text("Amount Paid (₹) *") },
                                trailingIcon = {
                                    IconButton(onClick = {
                                        currentSpeechTarget = "paidAmount"
                                        try {
                                            speechLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                                putExtra(RecognizerIntent.EXTRA_PROMPT, "जमा रक्कम सांगा (Speak Paid Amount)")
                                            })
                                        } catch (_: Exception) {}
                                    }) {
                                        Icon(Icons.Default.Mic, contentDescription = "Voice Input", tint = MaterialTheme.colorScheme.primary)
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1.2f)
                            )

                            // Payment Mode Dropdown
                            val paymentModeOptions = remember {
                                PaymentMode.entries.map { mode -> DropdownOption(value = mode, label = mode.name) }
                            }
                            ProfessionalDropdownField(
                                label = "Mode",
                                options = paymentModeOptions,
                                selectedValue = formState.paymentMode,
                                onOptionSelected = { mode ->
                                    viewModel.updateWorkForm { s -> s.copy(paymentMode = mode) }
                                },
                                searchable = false,
                                sheetTitle = "Payment Mode",
                                modifier = Modifier.weight(0.95f)
                            )
                        }

                        // Real-time Calculated Pending Balance using Effective Billed Amount
                        val calcTotal = formState.effectiveBilledAmount
                        val paid = formState.initialPaidAmount.toDoubleOrNull() ?: 0.0
                        val pending = (calcTotal - paid).coerceAtLeast(0.0)

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (pending > 0.0) ExpenseRed.copy(alpha = 0.08f) else ProfitGreen.copy(alpha = 0.08f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Billed Amount", style = MaterialTheme.typography.labelSmall)
                                    Text("₹${"%.2f".format(calcTotal)}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Paid", style = MaterialTheme.typography.labelSmall)
                                    Text("₹${"%.2f".format(paid)}", fontWeight = FontWeight.Bold, color = ProfitGreen, fontSize = 13.sp)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Remaining Pending", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        "₹${"%.2f".format(pending)}",
                                        fontWeight = FontWeight.Bold,
                                        color = if (pending > 0.0) ExpenseRed else ProfitGreen,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        if (paid > 0.0) {
                            OutlinedTextField(
                                value = formState.transactionRef,
                                onValueChange = { viewModel.updateWorkForm { s -> s.copy(transactionRef = it) } },
                                label = { Text("Reference ID / UTR / Cheque No.") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Location / GPS
                OutlinedTextField(
                    value = formState.location,
                    onValueChange = { viewModel.updateWorkForm { s -> s.copy(location = it) } },
                    label = { Text("Site Location (Text / Coordinates)") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.submitWorkEntry(dateMillis = workDate) {
                        onDismiss()
                    }
                },
                enabled = formState.isValid
            ) {
                Text("Save Work")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
