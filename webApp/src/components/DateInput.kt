package tada.web.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import tada.core.utilities.*
import tada.web.storage.today

private val MONTHS = listOf("জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই",
    "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর")
private val WEEKDAYS = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")

@Composable
fun DateInput(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    required: Boolean = false,
    error: String? = null,
    enabled: Boolean = true,
) {
    var open by remember { mutableStateOf(false) }
    val invalid = value.isNotBlank() && parseDay(value) == null
    TextInput(
        label, value, onChange, modifier, required,
        error = error ?: if (invalid) "দিন-মাস-বছর" else null,
        enabled = enabled,
        trailing = { TextButton(onClick = { open = true }, enabled = enabled) { Text("বাছুন") } },
    )
    if (open) CalendarDialog(parseDay(value) ?: parseDay(today())!!, { open = false }) { onChange(it.text()); open = false }
}

@Composable
private fun CalendarDialog(initial: Day, onClose: () -> Unit, onPick: (Day) -> Unit) {
    var year by remember { mutableStateOf(initial.year) }
    var month by remember { mutableStateOf(initial.month) }
    fun move(delta: Int) {
        val index = (year * 12 + month - 1 + delta).coerceIn(1900 * 12, 2200 * 12 + 11)
        year = index / 12; month = index % 12 + 1
    }
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = { TextButton(onClick = onClose) { Text("বন্ধ করুন") } },
        title = { Text("${MONTHS[month - 1]} ${toBanglaDigits(year.toString())}") },
        text = {
            Column {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    TextButton({ move(-12) }) { Text("« বছর") }
                    TextButton({ move(-1) }) { Text("‹ মাস") }
                    TextButton({ move(1) }) { Text("মাস ›") }
                    TextButton({ move(12) }) { Text("বছর »") }
                }
                Row { WEEKDAYS.forEach { Cell(it, false, null) } }
                val lead = Day(year, month, 1).weekday()
                val cells = List(lead) { 0 } + (1..daysInMonth(year, month)).toList()
                cells.chunked(7).forEach { week ->
                    Row {
                        week.forEach { d ->
                            if (d == 0) Cell("", false, null)
                            else Cell(toBanglaDigits(d.toString()), Day(year, month, d) == initial) { onPick(Day(year, month, d)) }
                        }
                        repeat(7 - week.size) { Cell("", false, null) }
                    }
                }
            }
        },
    )
}

@Composable
private fun RowScope.Cell(text: String, selected: Boolean, onClick: (() -> Unit)?) {
    val base = Modifier.weight(1f).height(36.dp)
    Box(if (onClick != null) base.clickable(onClick = onClick) else base, contentAlignment = Alignment.Center) {
        Text(text, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
    }
}
