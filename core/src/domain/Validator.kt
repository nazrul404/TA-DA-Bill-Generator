package tada.core.domain

import tada.core.models.Bill
import tada.core.utilities.*

data class Issue(val field: String, val message: String)

fun validate(b: Bill): List<Issue> {
    val out = mutableListOf<Issue>()
    listOf(
        Triple("office", "দপ্তরের নাম", b.office),
        Triple("name", "কর্মকর্তার নাম", b.name),
        Triple("designation", "পদবি", b.designation),
        Triple("billNo", "বিল নম্বর", b.billNo),
        Triple("billDate", "বিলের তারিখ", b.billDate),
        Triple("purpose", "সফরের উদ্দেশ্য", b.purpose),
        Triple("tourPlace", "সফরের স্থান", b.tourPlace),
        Triple("startPlace", "সফর শুরুর স্থান", b.startPlace),
        Triple("startDate", "সফর শুরুর তারিখ", b.startDate),
        Triple("endPlace", "সফর সমাপ্তির স্থান", b.endPlace),
        Triple("endDate", "সফর সমাপ্তির তারিখ", b.endDate),
    ).forEach { (field, label, value) -> if (value.isBlank()) out += Issue(field, "$label লিখুন") }

    listOf("billDate" to b.billDate, "orderDate" to b.orderDate, "startDate" to b.startDate, "endDate" to b.endDate)
        .forEach { (field, value) ->
            if (value.isNotBlank() && parseDay(value) == null) out += Issue(field, "তারিখ দিন-মাস-বছর আকারে লিখুন")
        }
    listOf("startTime" to b.startTime, "endTime" to b.endTime).forEach { (field, value) ->
        if (value.isNotBlank() && parseTime(value) == null) out += Issue(field, "সময় ঘণ্টা:মিনিট (২৪ ঘণ্টা) আকারে লিখুন")
    }

    val s = parseDay(b.startDate)
    val e = parseDay(b.endDate)
    if (s != null && e != null) {
        if (e.epochDay() < s.epochDay()) out += Issue("endDate", "সমাপ্তির তারিখ শুরুর আগে হতে পারে না")
        val st = parseTime(b.startTime)
        val et = parseTime(b.endTime)
        if (e == s && st != null && et != null && et < st) out += Issue("endTime", "সমাপ্তির সময় শুরুর আগে হতে পারে না")
    }
    if (b.daysOverride.isNotBlank() && (parsePaisa(b.daysOverride) ?: 0) <= 0) {
        out += Issue("daysOverride", "মোট দিন শূন্যের বেশি হতে হবে")
    }

    if (b.expenses.isEmpty()) out += Issue("expenses", "অন্তত একটি খরচের সারি যোগ করুন")
    b.expenses.forEachIndexed { i, x ->
        val row = toBanglaDigits((i + 1).toString())
        if (parseDay(x.date) == null) out += Issue("expenses", "সারি $row: সঠিক তারিখ দিন")
        if (x.description.isBlank()) out += Issue("expenses", "সারি $row: বিবরণ লিখুন")
        if (listOf(x.fare, x.da, x.other).any { parsePaisa(it) == null }) out += Issue("expenses", "সারি $row: টাকার পরিমাণ সঠিক নয়")
    }
    if (listOf(b.advance, b.deduction).any { parsePaisa(it) == null }) out += Issue("advance", "অগ্রিম/কর্তনের পরিমাণ সঠিক নয়")
    return out
}

/** বাধা দেয় না, শুধু সতর্ক করে। */
fun warnings(b: Bill): List<String> {
    val out = mutableListOf<String>()
    val s = parseDay(b.startDate)?.epochDay()
    val e = parseDay(b.endDate)?.epochDay()
    if (s != null && e != null) {
        b.expenses.forEachIndexed { i, x ->
            val d = parseDay(x.date)?.epochDay()
            if (d != null && (d < s || d > e)) out += "সারি ${toBanglaDigits((i + 1).toString())}-এর তারিখ সফরকালের বাইরে"
        }
    }
    if (totals(b).net < 0) out += "অগ্রিম ও কর্তন দাবির চেয়ে বেশি; অতিরিক্ত অর্থ ফেরতযোগ্য"
    return out
}
