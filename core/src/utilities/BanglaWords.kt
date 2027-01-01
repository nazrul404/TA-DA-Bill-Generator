package tada.core.utilities

private val WORDS = (
    "শূন্য এক দুই তিন চার পাঁচ ছয় সাত আট নয় দশ " +
    "এগারো বারো তেরো চৌদ্দ পনেরো ষোলো সতেরো আঠারো উনিশ বিশ " +
    "একুশ বাইশ তেইশ চব্বিশ পঁচিশ ছাব্বিশ সাতাশ আটাশ ঊনত্রিশ ত্রিশ " +
    "একত্রিশ বত্রিশ তেত্রিশ চৌত্রিশ পঁয়ত্রিশ ছত্রিশ সাঁইত্রিশ আটত্রিশ ঊনচল্লিশ চল্লিশ " +
    "একচল্লিশ বিয়াল্লিশ তেতাল্লিশ চুয়াল্লিশ পঁয়তাল্লিশ ছেচল্লিশ সাতচল্লিশ আটচল্লিশ ঊনপঞ্চাশ পঞ্চাশ " +
    "একান্ন বায়ান্ন তিপ্পান্ন চুয়ান্ন পঞ্চান্ন ছাপ্পান্ন সাতান্ন আটান্ন ঊনষাট ষাট " +
    "একষট্টি বাষট্টি তেষট্টি চৌষট্টি পঁয়ষট্টি ছেষট্টি সাতষট্টি আটষট্টি ঊনসত্তর সত্তর " +
    "একাত্তর বাহাত্তর তিয়াত্তর চুয়াত্তর পঁচাত্তর ছিয়াত্তর সাতাত্তর আটাত্তর ঊনআশি আশি " +
    "একাশি বিরাশি তিরাশি চুরাশি পঁচাশি ছিয়াশি সাতাশি আটাশি ঊননব্বই নব্বই " +
    "একানব্বই বিরানব্বই তিরানব্বই চুরানব্বই পঁচানব্বই ছিয়ানব্বই সাতানব্বই আটানব্বই নিরানব্বই"
    ).split(" ")

fun numberInWords(n: Long): String {
    require(n >= 0)
    if (n < 100) return WORDS[n.toInt()]
    val parts = mutableListOf<String>()
    var rest = n
    if (rest >= 10_000_000) { parts += numberInWords(rest / 10_000_000) + " কোটি"; rest %= 10_000_000 }
    if (rest >= 100_000) { parts += WORDS[(rest / 100_000).toInt()] + " লক্ষ"; rest %= 100_000 }
    if (rest >= 1_000) { parts += WORDS[(rest / 1_000).toInt()] + " হাজার"; rest %= 1_000 }
    if (rest >= 100) { parts += WORDS[(rest / 100).toInt()] + " শত"; rest %= 100 }
    if (rest > 0) parts += WORDS[rest.toInt()]
    return parts.joinToString(" ")
}

fun takaInWords(paisa: Long): String {
    val abs = if (paisa < 0) -paisa else paisa
    val poisha = abs % 100
    val tail = if (poisha > 0) " ${numberInWords(poisha)} পয়সা" else ""
    return "${numberInWords(abs / 100)} টাকা$tail মাত্র"
}
