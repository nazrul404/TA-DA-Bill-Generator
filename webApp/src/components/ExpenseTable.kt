package tada.web.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import tada.core.domain.rowTotal
import tada.core.models.*
import tada.core.utilities.formatTaka
import tada.core.utilities.toBanglaDigits
import tada.web.storage.newId

@Composable
fun ExpenseTable(expenses: List<Expense>, rates: List<RateRule>, enabled: Boolean, onChange: (List<Expense>) -> Unit) {
    fun replace(e: Expense) = onChange(expenses.map { if (it.id == e.id) e else it })

    if (expenses.isEmpty()) Text("এখনও কোনো খরচ যোগ করা হয়নি।")

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val wide = maxWidth > 900.dp
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (wide && expenses.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("ক্রমিক" to 0.45f, "তারিখ" to 1.5f, "বিবরণ" to 1.8f, "মাধ্যম" to 1f, "ভাড়া" to 1f,
                        "দৈনিক ভাতা" to 1f, "অন্যান্য" to 1f, "মোট টাকা" to 1.1f, "" to 0.8f)
                        .forEach { (title, w) -> Text(title, Modifier.weight(w), fontWeight = FontWeight.Bold) }
                }
            }
            expenses.forEachIndexed { index, e ->
                key(e.id) {
                    val serial = toBanglaDigits((index + 1).toString())
                    val delete = @Composable {
                        TextButton({ onChange(expenses.filterNot { it.id == e.id }) }, enabled = enabled) {
                            Text("মুছুন", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    if (wide) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(serial, Modifier.weight(0.45f).padding(top = 20.dp))
                            DateInput("", e.date, { replace(e.copy(date = it)) }, Modifier.weight(1.5f), enabled = enabled)
                            TextInput("", e.description, { replace(e.copy(description = it)) }, Modifier.weight(1.8f), enabled = enabled)
                            TextInput("", e.mode, { replace(e.copy(mode = it)) }, Modifier.weight(1f), enabled = enabled)
                            AmountInput("", e.fare, { replace(e.copy(fare = it)) }, Modifier.weight(1f), enabled)
                            AmountInput("", e.da, { replace(e.copy(da = it)) }, Modifier.weight(1f), enabled)
                            AmountInput("", e.other, { replace(e.copy(other = it)) }, Modifier.weight(1f), enabled)
                            Text(formatTaka(rowTotal(e)), Modifier.weight(1.1f).padding(top = 20.dp))
                            Box(Modifier.weight(0.8f).padding(top = 8.dp)) { delete() }
                        }
                    } else {
                        OutlinedCard {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("ক্রমিক $serial", fontWeight = FontWeight.Bold)
                                DateInput("তারিখ", e.date, { replace(e.copy(date = it)) }, enabled = enabled)
                                TextInput("বিবরণ", e.description, { replace(e.copy(description = it)) }, enabled = enabled)
                                TextInput("যাতায়াতের মাধ্যম", e.mode, { replace(e.copy(mode = it)) }, enabled = enabled)
                                AmountInput("যাতায়াত ভাড়া", e.fare, { replace(e.copy(fare = it)) }, enabled = enabled)
                                AmountInput("দৈনিক ভাতা (DA)", e.da, { replace(e.copy(da = it)) }, enabled = enabled)
                                AmountInput("অন্যান্য খরচ", e.other, { replace(e.copy(other = it)) }, enabled = enabled)
                                AmountLine("মোট টাকা", formatTaka(rowTotal(e)), strong = true)
                                delete()
                            }
                        }
                    }
                    if (enabled && rates.isNotEmpty()) {
                        RateChooser(rates) { replace(e.copy(da = it)) }
                    }
                }
            }
        }
    }
    Button({ onChange(expenses + Expense(newId("R"))) }, enabled = enabled) { Text("+ সারি যোগ করুন") }
}

@Composable
private fun RateChooser(rates: List<RateRule>, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        TextButton({ open = true }) { Text("নির্ধারিত DA হার বসান") }
        DropdownMenu(open, { open = false }) {
            rates.forEach { r ->
                DropdownMenuItem(text = { Text("${r.label}: ৳ ${toBanglaDigits(r.da)}") }, onClick = { onPick(r.da); open = false })
            }
        }
    }
}
