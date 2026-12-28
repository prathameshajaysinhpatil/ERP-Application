package com.example.balaji_earthmovers.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.DriveEta
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.balaji_earthmovers.R
import com.example.balaji_earthmovers.data.local.entity.CustomerEntity
import com.example.balaji_earthmovers.data.local.entity.VehicleEntity
import com.example.balaji_earthmovers.data.local.entity.WorkWithDetails
import com.example.balaji_earthmovers.ui.theme.AmberPrimary
import com.example.balaji_earthmovers.ui.theme.ExpenseRed
import com.example.balaji_earthmovers.ui.theme.InfoBlue
import com.example.balaji_earthmovers.ui.theme.ProfitGreen
import com.example.balaji_earthmovers.ui.util.CustomerShareUtils
import com.example.balaji_earthmovers.ui.util.LocalStrings
import com.example.balaji_earthmovers.ui.viewmodel.BalajiViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: BalajiViewModel,
    onNavigateToWork: () -> Unit,
    onNavigateToFleet: () -> Unit,
    onNavigateToAging: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNewWorkDialog: () -> Unit,
    onOpenExpenseDialog: () -> Unit,
    onOpenLedger: () -> Unit = {},
    onOpenQuickAdd: () -> Unit = onOpenNewWorkDialog,
    onNavigateToCalendar: () -> Unit = {}
) {
    val strings = LocalStrings.current
    val netProfit by viewModel.netProfit.collectAsState()
    val totalRevenue by viewModel.totalCollectedIncome.collectAsState()
    val totalExpenses by viewModel.totalExpenses.collectAsState()
    val totalBilled by viewModel.totalWorkBilled.collectAsState()
    val pendingReceivables by viewModel.totalPendingReceivables.collectAsState()
    val vehicles by viewModel.allVehicles.collectAsState()
    val vehiclesDueForService by viewModel.vehiclesDueForService.collectAsState()
    val recentWorks by viewModel.allWorks.collectAsState()
    val allIncomes by viewModel.allIncomes.collectAsState()
    val allExpenseList by viewModel.allExpenses.collectAsState()
    val allDriverTx by viewModel.allDriverTransactions.collectAsState()
    val allCustomers by viewModel.allCustomers.collectAsState()
    val highPendingCustomers = remember(allCustomers) {
        allCustomers.filter { it.pendingBalance > 5000.0 }.sortedByDescending { it.pendingBalance }
    }
    val activeDaysInCurrentMonth = remember(recentWorks, allIncomes, allExpenseList, allDriverTx) {
        val now = Calendar.getInstance()
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH)
        val days = mutableSetOf<Int>()
        fun addIfCurrentMonth(millis: Long) {
            val c = Calendar.getInstance().apply { timeInMillis = millis }
            if (c.get(Calendar.YEAR) == year && c.get(Calendar.MONTH) == month) {
                days.add(c.get(Calendar.DAY_OF_MONTH))
            }
        }
        recentWorks.forEach { addIfCurrentMonth(it.work.date) }
        allIncomes.forEach { addIfCurrentMonth(it.date) }
        allExpenseList.forEach { addIfCurrentMonth(it.date) }
        allDriverTx.forEach { addIfCurrentMonth(it.date) }
        days
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenQuickAdd,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Quick Add")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Service Alert if overdue
            if (vehiclesDueForService.isNotEmpty()) {
                item {
                    ServiceAlertBanner(
                        vehicles = vehiclesDueForService,
                        onMarkServiced = { vehicleId ->
                            viewModel.markVehicleServiced(vehicleId)
                        },
                        onViewFleet = onNavigateToFleet
                    )
                }
            }

            // Current Month Calendar Preview directly above Quick Actions
            item {
                CurrentMonthCalendarPreviewCard(
                    activeDays = activeDaysInCurrentMonth,
                    onClick = onNavigateToCalendar
                )
            }

            // Quick Operations / Quick Apps - Aligned in uniform equal height and width
            item {
                Text(
                    strings.quickActions,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Row 1
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionCard(
                            title = strings.newWork,
                            subtitle = strings.tabWork,
                            icon = Icons.Default.Add,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .weight(1f)
                                .height(78.dp),
                            onClick = onOpenNewWorkDialog
                        )

                        QuickActionCard(
                            title = strings.addExpense,
                            subtitle = strings.tabExpense,
                            icon = Icons.Default.MoneyOff,
                            color = ExpenseRed,
                            modifier = Modifier
                                .weight(1f)
                                .height(78.dp),
                            onClick = onOpenExpenseDialog
                        )
                    }

                    // Row 2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionCard(
                            title = strings.pendingToCollect,
                            subtitle = strings.agingAnalysis,
                            icon = Icons.Default.Payment,
                            color = AmberPrimary,
                            modifier = Modifier
                                .weight(1f)
                                .height(78.dp),
                            onClick = onNavigateToAging
                        )

                        QuickActionCard(
                            title = strings.tabVehicles,
                            subtitle = "${vehicles.size} ${strings.tabVehicles}",
                            icon = Icons.Default.DriveEta,
                            color = InfoBlue,
                            modifier = Modifier
                                .weight(1f)
                                .height(78.dp),
                            onClick = onNavigateToFleet
                        )
                    }
                }
            }

            // Single Combined Dashboard Overview Card
            item {
                Text(
                    strings.navDashboard,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Net Balance Header Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Net Balance (${strings.netEarnings})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "₹${"%.2f".format(netProfit)}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "${vehicles.size} ${strings.tabVehicles}",
                                    modifier = Modifier
                                        .clickable(onClick = onNavigateToFleet)
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                        // Row 1: Gross Earnings | Total Received
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DashboardMetricCell(
                                label = "Gross Earnings",
                                value = "₹${"%.2f".format(totalBilled)}",
                                subtitle = "Total Work Billed",
                                modifier = Modifier.weight(1f),
                                onClick = onNavigateToWork
                            )
                            DashboardMetricCell(
                                label = strings.totalReceived,
                                value = "₹${"%.2f".format(totalRevenue)}",
                                subtitle = "Incomes Received",
                                modifier = Modifier.weight(1f),
                                onClick = onOpenLedger
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                        // Row 2: Pending from Clients | Total Spend
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DashboardMetricCell(
                                label = strings.pendingToCollect,
                                value = "₹${"%.2f".format(pendingReceivables)}",
                                subtitle = "Client Outstanding",
                                modifier = Modifier.weight(1f),
                                onClick = onNavigateToAging
                            )
                            DashboardMetricCell(
                                label = strings.totalSpent,
                                value = "₹${"%.2f".format(totalExpenses)}",
                                subtitle = "Expenses & Spares",
                                modifier = Modifier.weight(1f),
                                onClick = onOpenLedger
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                        // Fleet Status Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onNavigateToFleet),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.tabVehicles,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (vehiclesDueForService.isNotEmpty()) {
                                    "${vehicles.size} total • ${vehiclesDueForService.size} ${strings.serviceAlert}"
                                } else {
                                    "${vehicles.size} total • ${strings.statusCompleted}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Recent Work
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        strings.recentWork,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        strings.viewAll,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { onNavigateToWork() }
                    )
                }
            }

            if (recentWorks.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                            Text(strings.noRecentWork)
                        }
                    }
                }
            } else {
                items(recentWorks.take(5), key = { it.work.id }) { workWithDetails ->
                    RecentWorkItemCard(workWithDetails)
                }
            }

            // High Outstanding Receivables Alert (> ₹5,000)
            if (highPendingCustomers.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = ExpenseRed, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Pending to Collect > ₹5,000",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ExpenseRed
                            )
                        }
                        Text(
                            strings.viewAll,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { onNavigateToAging() }
                        )
                    }
                }

                items(highPendingCustomers.take(5), key = { it.id }) { cust ->
                    HighPendingCustomerCard(
                        customer = cust,
                        onOpenAging = onNavigateToAging
                    )
                }
            }
        }
    }
}

@Composable
fun HighPendingCustomerCard(
    customer: CustomerEntity,
    onOpenAging: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var showContactMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenAging() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.5.dp),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = customer.name,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge
                )
                if (customer.mobileNumber.isNotBlank()) {
                    Text(
                        text = customer.mobileNumber,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Pending",
                        style = MaterialTheme.typography.labelSmall,
                        color = ExpenseRed
                    )
                    Text(
                        text = "₹${"%.0f".format(customer.pendingBalance)}",
                        fontWeight = FontWeight.Bold,
                        color = ExpenseRed,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box {
                    IconButton(
                        onClick = { showContactMenu = true },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Contact Options",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showContactMenu,
                        onDismissRequest = { showContactMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Call (${customer.mobileNumber})") },
                            leadingIcon = { Icon(Icons.Default.Call, contentDescription = null, tint = ProfitGreen) },
                            onClick = {
                                showContactMenu = false
                                CustomerShareUtils.makeCall(context, customer.mobileNumber)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("WhatsApp Bill") },
                            leadingIcon = { Icon(Icons.Default.ChatBubble, contentDescription = null, tint = ProfitGreen) },
                            onClick = {
                                showContactMenu = false
                                CustomerShareUtils.openWhatsApp(
                                    context = context,
                                    mobileNumber = customer.mobileNumber,
                                    customerName = customer.name,
                                    totalAmount = customer.totalBilled,
                                    pendingAmount = customer.pendingBalance
                                )
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("SMS Bill") },
                            leadingIcon = { Icon(Icons.Default.Sms, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            onClick = {
                                showContactMenu = false
                                CustomerShareUtils.openSms(
                                    context = context,
                                    mobileNumber = customer.mobileNumber,
                                    customerName = customer.name,
                                    totalAmount = customer.totalBilled,
                                    pendingAmount = customer.pendingBalance
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        ),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.Transparent,
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                ),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    title,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ServiceAlertBanner(
    vehicles: List<VehicleEntity>,
    onMarkServiced: (String) -> Unit,
    onViewFleet: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ExpenseRed.copy(alpha = 0.12f)),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, ExpenseRed)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = ExpenseRed, modifier = Modifier.size(20.dp))
                    Text(
                        "Service Alert (${vehicles.size} Due)",
                        fontWeight = FontWeight.Bold,
                        color = ExpenseRed,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Text(
                    "View All",
                    style = MaterialTheme.typography.labelMedium,
                    color = ExpenseRed,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onViewFleet() }
                )
            }

            Text(
                "These machines have reached 250 work hours and need service:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            vehicles.take(2).forEach { vehicle ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column {
                        Text(
                            "${vehicle.vehicleName} (${vehicle.vehicleNumber})",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "${"%.1f".format(vehicle.hoursSinceLastService)} hrs since last service (Limit: 250h)",
                            style = MaterialTheme.typography.labelSmall,
                            color = ExpenseRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = { onMarkServiced(vehicle.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Reset 250h Service", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier.then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = CircleShape,
                    color = color.copy(alpha = 0.12f),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )

            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun RecentWorkItemCard(workWithDetails: WorkWithDetails) {
    val work = workWithDetails.work
    val dateStr = remember(work.date) {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(work.date))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(work.workName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                Text(
                    "Customer: ${workWithDetails.customer.name} | Vehicle: ${workWithDetails.vehicle.vehicleName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Driver: ${workWithDetails.driver.driverName} • $dateStr",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "₹${"%.2f".format(work.totalWorkAmount)}",
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium,
                    color = ProfitGreen
                )
                Text(
                    "${work.totalTimeHours} hrs @ ₹${work.hourlyRate}/h",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DashboardMetricCell(
    label: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
fun CurrentMonthCalendarPreviewCard(
    activeDays: Set<Int>,
    onClick: () -> Unit
) {
    val now = remember { Calendar.getInstance() }
    val today = now.get(Calendar.DAY_OF_MONTH)
    val monthTitle = remember {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(now.time)
    }
    val calendarCells = remember {
        val firstDay = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val daysInMonth = firstDay.getActualMaximum(Calendar.DAY_OF_MONTH)
        val firstDayOffset = (firstDay.get(Calendar.DAY_OF_WEEK) + 5) % 7
        buildList<Int?> {
            repeat(firstDayOffset) { add(null) }
            for (day in 1..daysInMonth) add(day)
        }.chunked(7)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Open Calendar",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach { label ->
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            calendarCells.forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (i in 0 until 7) {
                        val day = week.getOrNull(i)
                        if (day == null) {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(26.dp)
                            )
                        } else {
                            val isToday = day == today
                            val hasEntry = day in activeDays
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(26.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isToday) MaterialTheme.colorScheme.primary
                                            else Color.Transparent
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = day.toString(),
                                        fontSize = 11.sp,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isToday) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                if (hasEntry) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .size(3.5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isToday) MaterialTheme.colorScheme.onPrimary
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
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
