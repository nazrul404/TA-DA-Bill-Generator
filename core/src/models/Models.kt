package tada.core.models

import kotlinx.serialization.Serializable

/** টাকার ঘরগুলো ব্যবহারকারীর লেখা হিসেবেই রাখা হয়; হিসাবের সময় পয়সায় (Long) রূপান্তর করা হয়। */
@Serializable
data class Expense(
    val id: String,
    val date: String = "",
    val description: String = "",
    val mode: String = "",
    val fare: String = "",
    val da: String = "",
    val other: String = "",
)

@Serializable
data class Bill(
    val id: String,
    val finalized: Boolean = false,
    val updatedAt: Long = 0,
    val createdAt: Long = 0,
    val office: String = "",
    val name: String = "",
    val designation: String = "",
    val employeeId: String = "",
    val payGrade: String = "",
    val basicPay: String = "",
    val bankAccount: String = "",
    val billNo: String = "",
    val billDate: String = "",
    val purpose: String = "",
    val orderNo: String = "",
    val orderDate: String = "",
    val tourPlace: String = "",
    val startPlace: String = "",
    val startDate: String = "",
    val startTime: String = "",
    val endPlace: String = "",
    val endDate: String = "",
    val endTime: String = "",
    val daysOverride: String = "",
    val tourDetails: String = "",
    val expenses: List<Expense> = emptyList(),
    val advance: String = "",
    val deduction: String = "",
    val deductionNote: String = "",
)

@Serializable
data class RateRule(val id: String, val label: String = "", val da: String = "")

@Serializable
data class Settings(
    val office: String = "",
    val name: String = "",
    val designation: String = "",
    val employeeId: String = "",
    val payGrade: String = "",
    val basicPay: String = "",
    val bankAccount: String = "",
    val rates: List<RateRule> = emptyList(),
)

@Serializable
data class AppData(
    val version: Int = 1,
    val bills: List<Bill> = emptyList(),
    val settings: Settings = Settings(),
    val activeBillId: String? = null,
)
