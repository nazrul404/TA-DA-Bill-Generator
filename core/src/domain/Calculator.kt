package tada.core.domain

import tada.core.models.Bill
import tada.core.models.Expense
import tada.core.utilities.parseDay
import tada.core.utilities.parsePaisa

data class Totals(
    val fare: Long,
    val da: Long,
    val other: Long,
    val advance: Long,
    val deduction: Long,
) {
    val claimed: Long get() = fare + da + other
    val net: Long get() = claimed - advance - deduction
}

private fun money(s: String): Long = parsePaisa(s) ?: 0

fun rowTotal(e: Expense): Long = money(e.fare) + money(e.da) + money(e.other)

fun totals(b: Bill): Totals = Totals(
    fare = b.expenses.sumOf { money(it.fare) },
    da = b.expenses.sumOf { money(it.da) },
    other = b.expenses.sumOf { money(it.other) },
    advance = money(b.advance),
    deduction = money(b.deduction),
)

/** শুরু ও শেষের তারিখসহ ক্যালেন্ডার দিন। */
fun calendarDays(b: Bill): Int? {
    val s = parseDay(b.startDate) ?: return null
    val e = parseDay(b.endDate) ?: return null
    val n = e.epochDay() - s.epochDay() + 1
    return if (n >= 1) n.toInt() else null
}
