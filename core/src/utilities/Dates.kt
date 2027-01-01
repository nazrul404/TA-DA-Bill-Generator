package tada.core.utilities

data class Day(val year: Int, val month: Int, val day: Int) {
    /** ১৯৭০-০১-০১ থেকে দিনের সংখ্যা। */
    fun epochDay(): Long {
        val y = (if (month <= 2) year - 1 else year).toLong()
        val era = y / 400
        val yoe = y - era * 400
        val mp = (month + 9) % 12
        val doy = (153 * mp + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    /** ০ = রবিবার */
    fun weekday(): Int = ((epochDay() + 4) % 7).toInt()

    fun text(): String =
        "${day.toString().padStart(2, '0')}-${month.toString().padStart(2, '0')}-$year"
}

fun daysInMonth(year: Int, month: Int): Int = when (month) {
    2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
    4, 6, 9, 11 -> 30
    else -> 31
}

/** দিন-মাস-বছর (বাংলা বা ইংরেজি অঙ্ক)। */
fun parseDay(input: String): Day? {
    val p = toAsciiDigits(input.trim()).split('-', '/', '.')
    if (p.size != 3 || p[2].length != 4) return null
    val d = p[0].toIntOrNull() ?: return null
    val m = p[1].toIntOrNull() ?: return null
    val y = p[2].toIntOrNull() ?: return null
    if (y !in 1900..2200 || m !in 1..12 || d !in 1..daysInMonth(y, m)) return null
    return Day(y, m, d)
}

/** HH:MM (২৪ ঘণ্টা); মধ্যরাত থেকে মিনিট। */
fun parseTime(input: String): Int? {
    val p = toAsciiDigits(input.trim()).split(':')
    if (p.size != 2 || p[1].length != 2) return null
    val h = p[0].toIntOrNull() ?: return null
    val m = p[1].toIntOrNull() ?: return null
    return if (h in 0..23 && m in 0..59) h * 60 + m else null
}
