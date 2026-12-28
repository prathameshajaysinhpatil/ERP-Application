package com.example.balaji_earthmovers.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.balaji_earthmovers.data.local.entity.DriverTransactionEntity
import com.example.balaji_earthmovers.data.local.entity.ExpenseEntity
import com.example.balaji_earthmovers.data.local.entity.IncomeEntity
import com.example.balaji_earthmovers.data.local.entity.WorkWithDetails
import com.example.balaji_earthmovers.ui.viewmodel.BalajiViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class CalendarRecordType(val label: String) {
    WORK("Work"),
    INCOME("Payment"),
    EXPENSE("Expense"),
    DRIVER("Driver")
}

private data class CalendarRecord(
    val date: Long,
    val type: CalendarRecordType,
    val title: String,
    val detail: String,
    val amount: Double
)

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun CalendarScreen(
    viewModel: BalajiViewModel,
    onRecordWork: (Long) -> Unit
) {
    val works by viewModel.allWorks.collectAsState()
    val incomes by viewModel.allIncomes.collectAsState()
    val expenses by viewModel.allExpenses.collectAsState()
    val driverTransactions by viewModel.allDriverTransactions.collectAsState()
    val customers by viewModel.allCustomers.collectAsState()
    val drivers by viewModel.allDrivers.collectAsState()

    var selectedFilter by remember { mutableStateOf<CalendarRecordType?>(null) }
    var selectedDate by remember {
        mutableLongStateOf(Calendar.getInstance().startOfDay())
    }
    var displayedMonth by remember {
        mutableLongStateOf(Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis)
    }

    val records = remember(works, incomes, expenses, driverTransactions, customers, drivers) {
        buildList {
            works.forEach { add(it.toCalendarRecord()) }
            incomes.forEach { income -> add(income.toCalendarRecord(customers)) }
            expenses.forEach { add(it.toCalendarRecord()) }
            driverTransactions.filter { it.expenseId == null }.forEach { transaction ->
                add(transaction.toCalendarRecord(drivers))
            }
        }.sortedByDescending { it.date }
    }
    val filteredRecords = remember(records, selectedFilter) {
        if (selectedFilter == null) records
        else records.filter { it.type == selectedFilter }
    }
    val recordsForSelectedDate = remember(filteredRecords, selectedDate) {
        filteredRecords.filter { it.date.isSameCalendarDay(selectedDate) }
    }

    val displayCalendar = Calendar.getInstance().apply { timeInMillis = displayedMonth }
    val daysInMonth = displayCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOffset = (displayCalendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
    val calendarCells = buildList<Int?> {
        repeat(firstDayOffset) { add(null) }
        for (day in 1..daysInMonth) add(day)
        while (size % 7 != 0) add(null)
    }.chunked(7)
    val recordDayKeys = remember(filteredRecords, displayedMonth) {
        filteredRecords.map { it.date.calendarDayKey() }.toSet()
    }

    fun changeMonth(monthOffset: Int) {
        val selectedDay = Calendar.getInstance().apply { timeInMillis = selectedDate }
            .get(Calendar.DAY_OF_MONTH)
        val nextMonth = Calendar.getInstance().apply {
            timeInMillis = displayedMonth
            add(Calendar.MONTH, monthOffset)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        displayedMonth = nextMonth.timeInMillis
        selectedDate = Calendar.getInstance().apply {
            timeInMillis = displayedMonth
            set(Calendar.DAY_OF_MONTH, minOf(selectedDay, getActualMaximum(Calendar.DAY_OF_MONTH)))
        }.startOfDay()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null)
                        Text("Calendar", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { selectedFilter = null },
                    label = { Text("All") }
                )
                CalendarRecordType.entries.forEach { type ->
                    FilterChip(
                        selected = selectedFilter == type,
                        onClick = {
                            selectedFilter = if (selectedFilter == type) null else type
                        },
                        label = { Text(type.label) }
                    )
                }
            }

            var dragAccumulator by remember { mutableFloatStateOf(0f) }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(displayedMonth, selectedDate) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragAccumulator = 0f },
                            onDragCancel = { dragAccumulator = 0f },
                            onDragEnd = {
                                when {
                                    dragAccumulator < -90f -> changeMonth(-1) // Swipe left -> previous month
                                    dragAccumulator > 90f -> changeMonth(1)   // Swipe right -> next month
                                }
                                dragAccumulator = 0f
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                dragAccumulator += dragAmount
                            }
                        )
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { changeMonth(-1) }
                        ) {
                            Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Previous month")
                        }
                        Text(
                            SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(displayedMonth)),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { changeMonth(1) }
                        ) {
                            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Next month")
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { day ->
                            Text(
                                text = day,
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }

                    calendarCells.forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            week.forEach { day ->
                                if (day == null) {
                                    Spacer(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(2.dp)
                                    )
                                } else {
                                    val cellDate = Calendar.getInstance().apply {
                                        timeInMillis = displayedMonth
                                        set(Calendar.DAY_OF_MONTH, day)
                                    }.timeInMillis
                                    val isSelected = cellDate.isSameCalendarDay(selectedDate)
                                    val hasRecords = cellDate.calendarDayKey() in recordDayKeys
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(2.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary
                                                else Color.Transparent
                                            )
                                            .clickable {
                                                selectedDate = cellDate.startOfDay()
                                                displayedMonth = Calendar.getInstance().apply {
                                                    timeInMillis = selectedDate
                                                    set(Calendar.DAY_OF_MONTH, 1)
                                                }.timeInMillis
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = day.toString(),
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSurface,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                        if (hasRecords) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .padding(bottom = 5.dp)
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                        else MaterialTheme.colorScheme.primary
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

            Button(
                onClick = { onRecordWork(selectedDate) },
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    "Record Work on ${
                        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(selectedDate))
                    }"
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(Date(selectedDate)),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (recordsForSelectedDate.isNotEmpty()) {
                        val total = recordsForSelectedDate.sumOf { it.amount }
                        "${recordsForSelectedDate.size} record(s) • ₹${"%.2f".format(total)}"
                    } else {
                        "0 records"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider()

                if (recordsForSelectedDate.isEmpty()) {
                    Text(
                        selectedFilter?.let {
                            "No ${it.label.lowercase(Locale.getDefault())} records for this day."
                        } ?: "No work, payment, expense, or driver transactions for this day.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    recordsForSelectedDate.forEach { record ->
                        CalendarRecordCard(record)
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarRecordCard(record: CalendarRecord) {
    val accentColor = MaterialTheme.colorScheme.onSurface
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(record.title, fontWeight = FontWeight.SemiBold)
                Text(
                    "${record.type.label} • ${record.detail}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                "₹${"%.2f".format(record.amount)}",
                color = accentColor,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun WorkWithDetails.toCalendarRecord() = CalendarRecord(
    date = work.date,
    type = CalendarRecordType.WORK,
    title = work.workName,
    detail = "${customer.name} • ${vehicle.vehicleName} • ${"%.1f".format(work.totalTimeHours)} h",
    amount = work.totalWorkAmount
)

private fun IncomeEntity.toCalendarRecord(
    customers: List<com.example.balaji_earthmovers.data.local.entity.CustomerEntity>
) = CalendarRecord(
    date = date,
    type = CalendarRecordType.INCOME,
    title = "Payment received",
    detail = customers.firstOrNull { it.id == customerId }?.name ?: "Customer",
    amount = paidAmount
)

private fun ExpenseEntity.toCalendarRecord() = CalendarRecord(
    date = date,
    type = CalendarRecordType.EXPENSE,
    title = expenseName,
    detail = expenseType.name,
    amount = amount
)

private fun DriverTransactionEntity.toCalendarRecord(
    drivers: List<com.example.balaji_earthmovers.data.local.entity.DriverEntity>
) = CalendarRecord(
    date = date,
    type = CalendarRecordType.DRIVER,
    title = transactionType.name,
    detail = drivers.firstOrNull { it.id == driverId }?.driverName ?: "Driver",
    amount = amount
)

private fun Calendar.startOfDay(): Long = apply {
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun Long.startOfDay(): Long =
    Calendar.getInstance().apply { timeInMillis = this@startOfDay }.startOfDay()

private fun Long.isSameCalendarDay(other: Long): Boolean =
    calendarDayKey() == other.calendarDayKey()

private fun Long.calendarDayKey(): Int =
    Calendar.getInstance().apply { timeInMillis = this@calendarDayKey }
        .let { it.get(Calendar.YEAR) * 1000 + it.get(Calendar.DAY_OF_YEAR) }
