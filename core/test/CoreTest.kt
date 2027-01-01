import tada.core.data.BackupCodec
import tada.core.domain.*
import tada.core.models.*
import tada.core.utilities.*
import kotlin.test.*

class CoreTest {
    private val bill = Bill(
        id = "a", startDate = "30-12-2026", endDate = "০২-০১-২০২৭", advance = "1000", deduction = "50.50",
        expenses = listOf(
            Expense("1", fare = "৮৫০", da = "1400", other = "0.10"),
            Expense("2", fare = "0.20", da = "", other = "100"),
        ),
    )

    @Test fun totalsAreExact() {
        val t = totals(bill)
        assertEquals(235030, t.claimed)
        assertEquals(129980, t.net)
    }

    @Test fun amounts() {
        assertEquals(12550, parsePaisa("১২৫.৫"))
        assertNull(parsePaisa("-5"))
        assertNull(parsePaisa("1.234"))
        assertEquals("12", filterAmount("-12"))
        assertEquals("১২,৩৪,৫৬৭.০৫", formatAmount(123456705))
    }

    @Test fun words() {
        assertEquals("এক হাজার দুই শত নিরানব্বই টাকা আশি পয়সা মাত্র", takaInWords(129980))
        assertEquals("এক কোটি পাঁচ লক্ষ", numberInWords(10_500_000))
        assertEquals("শূন্য টাকা মাত্র", takaInWords(0))
    }

    @Test fun durationAcrossYear() = assertEquals(4, calendarDays(bill))

    @Test fun dates() {
        assertNull(parseDay("29-02-2027"))
        assertEquals(5, parseDay("01-01-2027")!!.weekday()) // শুক্রবার
    }

    @Test fun endBeforeStartIsRejected() {
        val bad = bill.copy(endDate = "01-12-2026")
        assertTrue(validate(bad).any { it.field == "endDate" })
    }

    @Test fun backupRoundTripAndRejection() {
        val data = AppData(bills = listOf(bill))
        assertEquals(data, BackupCodec.decode(BackupCodec.encode(data)))
        assertFails { BackupCodec.decode("{}") }
        assertFails { BackupCodec.decode(BackupCodec.encode(data.copy(bills = listOf(bill.copy(advance = "-1"))))) }
    }
}
