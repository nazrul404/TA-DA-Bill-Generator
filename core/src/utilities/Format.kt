package tada.core.utilities

private const val BN = "০১২৩৪৫৬৭৮৯"

/** বাংলা অঙ্ককে ইংরেজি অঙ্কে রূপান্তর। */
fun toAsciiDigits(s: String): String =
    s.map { c -> val i = BN.indexOf(c); if (i >= 0) '0' + i else c }.joinToString("")

fun toBanglaDigits(s: String): String =
    s.map { c -> if (c in '0'..'9') BN[c - '0'] else c }.joinToString("")

/** টাকার ইনপুট থেকে অবৈধ অক্ষর (ঋণাত্মক চিহ্নসহ) বাদ দেয়। */
fun filterAmount(input: String): String {
    val out = StringBuilder()
    var dot = false
    var whole = 0
    var fraction = 0
    for (c in input) {
        val a = toAsciiDigits(c.toString())[0]
        if (a in '0'..'9') {
            if (dot) { if (fraction < 2) { out.append(c); fraction++ } }
            else if (whole < 11) { out.append(c); whole++ }
        } else if (c == '.' && !dot) {
            out.append(c); dot = true
        }
    }
    return out.toString()
}

/** পয়সায় মান; ফাঁকা হলে ০, অবৈধ হলে null। */
fun parsePaisa(input: String): Long? {
    val s = toAsciiDigits(input).replace(",", "").trim()
    if (s.isEmpty() || s == ".") return 0
    if (s.any { it !in '0'..'9' && it != '.' } || s.count { it == '.' } > 1) return null
    val whole = s.substringBefore('.')
    val fraction = if ('.' in s) s.substringAfter('.') else ""
    if (whole.length > 11 || fraction.length > 2) return null
    return (whole.ifEmpty { "0" }).toLong() * 100 + fraction.padEnd(2, '0').toLong()
}

/** ভারতীয়/বাংলাদেশি কমা বিন্যাস: ১২,৩৪,৫৬৭.৫০ */
fun formatAmount(paisa: Long): String {
    val negative = paisa < 0
    val abs = if (negative) -paisa else paisa
    val whole = (abs / 100).toString()
    val grouped = if (whole.length <= 3) whole else {
        val head = whole.dropLast(3)
        head.reversed().chunked(2).joinToString(",").reversed() + "," + whole.takeLast(3)
    }
    val result = grouped + "." + (abs % 100).toString().padStart(2, '0')
    return toBanglaDigits(if (negative) "-$result" else result)
}

fun formatTaka(paisa: Long): String = "৳ " + formatAmount(paisa)
