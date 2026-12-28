package com.example.balaji_earthmovers.ui.util

import com.example.balaji_earthmovers.data.local.entity.ExpenseType
import java.util.Locale

sealed interface VoiceAiIntent {
    // Navigation intents
    data object OpenDashboard : VoiceAiIntent
    data object OpenWork : VoiceAiIntent
    data object OpenVehicles : VoiceAiIntent
    data object OpenCustomers : VoiceAiIntent
    data object OpenDrivers : VoiceAiIntent
    data object OpenExpenses : VoiceAiIntent
    data object OpenIncome : VoiceAiIntent
    data object OpenCalendar : VoiceAiIntent
    data object OpenReports : VoiceAiIntent
    data object OpenSettings : VoiceAiIntent
    data object OpenAlerts : VoiceAiIntent
    data object LockApp : VoiceAiIntent

    // Add / Create intents
    data object ShowAddWorkDialog : VoiceAiIntent
    data object ShowAddVehicleDialog : VoiceAiIntent
    data object ShowAddDriverDialog : VoiceAiIntent
    data object ShowAddCustomerDialog : VoiceAiIntent
    data object ShowAddExpenseDialog : VoiceAiIntent
    data object ShowAddIncomeDialog : VoiceAiIntent
    data class QuickAddCustomer(val name: String) : VoiceAiIntent
    data class QuickAddExpense(val amount: Double, val title: String, val type: ExpenseType) : VoiceAiIntent

    // Live data query intents
    data object QueryNetBalance : VoiceAiIntent
    data object QueryPendingDues : VoiceAiIntent
    data object QueryTopPendingCustomer : VoiceAiIntent
    data object QueryFleetStatus : VoiceAiIntent
    data object QueryCustomerCount : VoiceAiIntent
    data object QueryDriverCount : VoiceAiIntent
    data object QuerySummary : VoiceAiIntent
    data object Help : VoiceAiIntent
    data class Unknown(val rawText: String) : VoiceAiIntent
}

/**
 * Rule-based natural language command parser supporting English, Hinglish, and Marathi
 * phrases for hands-free Siri-style ERP actions and live database queries.
 */
fun parseVoiceAiCommand(rawInput: String): VoiceAiIntent {
    val trimmed = rawInput.trim()
    val text = trimmed.lowercase(Locale.getDefault())
    if (text.isBlank()) return VoiceAiIntent.Help

    // 1. Direct Quick Add Customer: "add customer Ramesh Patil" / "new customer Ajay"
    Regex("""(?:add|create|new|save)\s+(?:a\s+)?(?:new\s+)?customer\s+(?:named?\s+)?(.+)""")
        .find(trimmed.replace(Regex("(?i)^hey\\s+balaji[,\\s]*"), ""))
        ?.let { match ->
            val candidate = match.groupValues[1]
                .replace(Regex("(?i)\\b(please|pls|now|to list)\\b"), "")
                .trim()
                .trim(',', '.', ' ')
            if (candidate.isNotBlank()) {
                return VoiceAiIntent.QuickAddCustomer(candidate)
            }
        }

    // 2. Direct Quick Add Expense: "add expense 500 for diesel" / "log expense 1200 fuel"
    if (text.containsAny("add expense", "log expense", "record expense", "spent ", "kharch ", "खर्च")) {
        val amountMatch = Regex("""(\d+(?:\.\d{1,2})?)""").find(text)
        val amount = amountMatch?.groupValues?.get(1)?.toDoubleOrNull()
        if (amount != null && amount > 0.0) {
            val type = when {
                text.containsAny("diesel", "petrol", "fuel", "डिझेल", "पेट्रोल", "इंधन") -> ExpenseType.FUEL
                text.containsAny("salary", "advance", "driver", "पगार", "अॅडव्हान्स") -> ExpenseType.SALARY
                text.containsAny("repair", "service", "oil", "tyre", "maintenance", "spare", "दुरुस्ती", "ऑइल") -> ExpenseType.MAINTENANCE
                text.containsAny("gift", "bonus", "भेट") -> ExpenseType.GIFTS
                text.containsAny("purchase", "buy", "bought", "खरेदी") -> ExpenseType.PURCHASE
                text.containsAny("loss", "damage", "नुकसान") -> ExpenseType.LOSS
                else -> ExpenseType.OTHER
            }
            val cleanedTitle = text
                .replace(Regex("""\b(add|log|record|new|an|a|expense|spent|rupees|rs|inr|for|on|kharch|please)\b"""), " ")
                .replace(Regex("""\d+(?:\.\d{1,2})?"""), " ")
                .replace(Regex("""\s+"""), " ")
                .trim()
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            val title = if (cleanedTitle.length >= 2) cleanedTitle else when (type) {
                ExpenseType.FUEL -> "Diesel / Fuel"
                ExpenseType.SALARY -> "Driver Salary"
                ExpenseType.MAINTENANCE -> "Vehicle Maintenance"
                ExpenseType.GIFTS -> "Gift"
                ExpenseType.PURCHASE -> "Purchase"
                ExpenseType.LOSS -> "Loss"
                ExpenseType.OTHER -> "General Expense"
            }
            return VoiceAiIntent.QuickAddExpense(amount = amount, title = title, type = type)
        }
        return VoiceAiIntent.ShowAddExpenseDialog
    }

    // 3. Help
    if (text.containsAny("help", "what can you do", "commands", "मदत")) {
        return VoiceAiIntent.Help
    }

    // 4. Lock app
    if (text.containsAny("lock app", "lock screen", "lock now", "लॉक")) {
        return VoiceAiIntent.LockApp
    }

    // 5. Add dialogs (without inline arguments)
    if (text.containsAny("add work", "new work", "record work", "create work", "add job", "नवीन काम", "काम नोंद")) {
        return VoiceAiIntent.ShowAddWorkDialog
    }
    if (text.containsAny("add vehicle", "new vehicle", "add machine", "add jcb", "नवीन गाडी", "गाडी नोंद")) {
        return VoiceAiIntent.ShowAddVehicleDialog
    }
    if (text.containsAny("add driver", "new driver", "नवीन चालक", "चालक नोंद")) {
        return VoiceAiIntent.ShowAddDriverDialog
    }
    if (text.containsAny("add customer", "new customer", "नवीन ग्राहक", "ग्राहक नोंद")) {
        return VoiceAiIntent.ShowAddCustomerDialog
    }
    if (text.containsAny("add income", "record payment", "receive payment", "new payment", "जमा नोंद", "पेमेंट नोंद")) {
        return VoiceAiIntent.ShowAddIncomeDialog
    }

    // 6. Live data queries
    if (text.containsAny("who owes", "top pending", "highest pending", "biggest due", "सर्वात जास्त बाकी")) {
        return VoiceAiIntent.QueryTopPendingCustomer
    }
    if (text.containsAny("pending", "dues", "receivable", "owe", "बाकी", "येणे बाकी")) {
        return VoiceAiIntent.QueryPendingDues
    }
    if (text.containsAny("net balance", "balance", "profit", "earning", "income total", "नफा", "शिल्लक")) {
        return VoiceAiIntent.QueryNetBalance
    }
    if (text.containsAny("summary", "status", "overview", "today", "सारांश")) {
        return VoiceAiIntent.QuerySummary
    }
    if (text.containsAny("service alert", "how many vehicle", "vehicle count", "fleet status", "service due", "किती गाड्या")) {
        return VoiceAiIntent.QueryFleetStatus
    }
    if (text.containsAny("how many customer", "customer count", "किती ग्राहक")) {
        return VoiceAiIntent.QueryCustomerCount
    }
    if (text.containsAny("how many driver", "driver count", "किती चालक")) {
        return VoiceAiIntent.QueryDriverCount
    }

    // 7. Navigation commands
    if (text.containsAny("alert", "notification", "warning", "सूचना", "अलर्ट")) {
        return VoiceAiIntent.OpenAlerts
    }
    if (text.containsAny("setting", "profile", "backup", "pin", "language", "theme", "सेटिंग")) {
        return VoiceAiIntent.OpenSettings
    }
    if (text.containsAny("calendar", "schedule", "date", "दिनदर्शिका", "कॅलेंडर")) {
        return VoiceAiIntent.OpenCalendar
    }
    if (text.containsAny("report", "statement", "export", "pdf", "csv", "अहवाल")) {
        return VoiceAiIntent.OpenReports
    }
    if (text.containsAny("expense", "spending", "spend", "खर्च")) {
        return VoiceAiIntent.OpenExpenses
    }
    if (text.containsAny("income", "ledger", "khata", "payment", "जमा", "खाते")) {
        return VoiceAiIntent.OpenIncome
    }
    if (text.containsAny("vehicle", "fleet", "machine", "jcb", "tractor", "गाड्या", "वाहन")) {
        return VoiceAiIntent.OpenVehicles
    }
    if (text.containsAny("driver", "staff", "operator", "चालक")) {
        return VoiceAiIntent.OpenDrivers
    }
    if (text.containsAny("customer", "client", "party", "ग्राहक")) {
        return VoiceAiIntent.OpenCustomers
    }
    if (text.containsAny("work", "job", "कामे", "काम")) {
        return VoiceAiIntent.OpenWork
    }
    if (text.containsAny("dashboard", "home", "main", "डॅशबोर्ड", "होम")) {
        return VoiceAiIntent.OpenDashboard
    }

    return VoiceAiIntent.Unknown(trimmed)
}

private fun String.containsAny(vararg keywords: String): Boolean =
    keywords.any { this.contains(it, ignoreCase = true) }
