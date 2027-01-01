package tada.core.pdf

import kotlinx.serialization.json.*
import tada.core.domain.*
import tada.core.models.Bill
import tada.core.utilities.*

/** resources/print.js যে কাঠামো থেকে বিল আঁকে। সব হিসাব ও বিন্যাস এখানেই হয়। */
fun printModel(b: Bill): String {
    val t = totals(b)
    val bn = ::toBanglaDigits
    val days = b.daysOverride.ifBlank { calendarDays(b)?.toString() ?: "" }
    fun amount(s: String) = formatAmount(parsePaisa(s) ?: 0)
    fun join(vararg s: String) = bn(s.filter { it.isNotBlank() }.joinToString(", "))

    return buildJsonObject {
        put("office", b.office)
        put("draft", !b.finalized)
        put("billNo", bn(b.billNo))
        put("billDate", bn(b.billDate))
        put("fileName", "TADA-" + b.billNo.ifBlank { b.id }.replace(Regex("[\\\\/:*?\"<>|]"), "-"))
        putJsonArray("employee") {
            listOf(
                "কর্মকর্তার নাম" to b.name, "পদবি" to b.designation,
                "কর্মস্থল/দপ্তর" to b.office, "কর্মচারী আইডি" to b.employeeId,
                "বেতন গ্রেড" to bn(b.payGrade),
                "বেসিক বেতন" to if (b.basicPay.isBlank()) "" else "৳ " + amount(b.basicPay),
                "ব্যাংক হিসাব" to b.bankAccount,
            ).forEach { (k, v) -> addJsonArray { add(k); add(v) } }
        }
        putJsonArray("tour") {
            listOf(
                "সফরের উদ্দেশ্য" to b.purpose,
                "আদেশ নম্বর ও তারিখ" to join(b.orderNo, b.orderDate),
                "সফরের স্থান" to b.tourPlace,
                "যাত্রা শুরু" to join(b.startPlace, b.startDate, b.startTime),
                "যাত্রা সমাপ্তি" to join(b.endPlace, b.endDate, b.endTime),
                "মোট দিন" to bn(days),
                "সফরের বিবরণ" to b.tourDetails,
            ).forEach { (k, v) -> addJsonArray { add(k); add(v) } }
        }
        putJsonArray("rows") {
            b.expenses.forEachIndexed { i, x ->
                addJsonArray {
                    add(bn((i + 1).toString())); add(bn(x.date)); add(x.description); add(x.mode)
                    add(amount(x.fare)); add(amount(x.da)); add(amount(x.other))
                    add(formatAmount(rowTotal(x)))
                }
            }
        }
        putJsonArray("columnTotals") {
            add(formatAmount(t.fare)); add(formatAmount(t.da)); add(formatAmount(t.other)); add(formatAmount(t.claimed))
        }
        put("claimed", formatTaka(t.claimed))
        put("advance", formatTaka(t.advance))
        put("deduction", formatTaka(t.deduction))
        put("deductionNote", b.deductionNote)
        put("netLabel", if (t.net < 0) "ফেরতযোগ্য অর্থ" else "নিট প্রাপ্য অর্থ")
        put("net", formatTaka(if (t.net < 0) -t.net else t.net))
        put("words", takaInWords(t.net))
    }.toString()
}
