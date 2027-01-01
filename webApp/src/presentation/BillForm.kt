@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package tada.web.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import tada.core.domain.*
import tada.core.utilities.*
import tada.web.components.*

@Composable
fun BillForm(state: AppState) {
    val b = state.editing ?: return
    val on = !b.finalized
    val issues = if (state.showErrors) validate(b) else emptyList()
    fun err(field: String) = issues.firstOrNull { it.field == field }?.message
    val t = totals(b)

    if (b.finalized) {
        Section("চূড়ান্ত বিল") {
            Text("সম্পাদনা করতে প্রথমে খসড়ায় ফেরান।")
            OutlinedButton({ state.update(b.copy(finalized = false)) }) { Text("খসড়ায় ফেরান") }
        }
    } else {
        Text("প্রতিটি পরিবর্তন স্বয়ংক্রিয়ভাবে খসড়া হিসেবে সংরক্ষিত হয়। * চিহ্নিত ঘর আবশ্যক।")
    }

    Section("ব্যক্তিগত ও দাপ্তরিক তথ্য") {
        FieldGrid(
            { TextInput("কর্মকর্তার নাম", b.name, { state.update(b.copy(name = it)) }, required = true, error = err("name"), enabled = on) },
            { TextInput("পদবি", b.designation, { state.update(b.copy(designation = it)) }, required = true, error = err("designation"), enabled = on) },
            { TextInput("কর্মস্থল/দপ্তর", b.office, { state.update(b.copy(office = it)) }, required = true, error = err("office"), enabled = on) },
            { TextInput("কর্মচারী আইডি", b.employeeId, { state.update(b.copy(employeeId = it)) }, enabled = on) },
            { TextInput("বেতন গ্রেড", b.payGrade, { state.update(b.copy(payGrade = it)) }, enabled = on) },
            { AmountInput("বেসিক বেতন", b.basicPay, { state.update(b.copy(basicPay = it)) }, enabled = on) },
            { TextInput("ব্যাংক হিসাব (ঐচ্ছিক)", b.bankAccount, { state.update(b.copy(bankAccount = it)) }, enabled = on) },
            { TextInput("বিল নম্বর", b.billNo, { state.update(b.copy(billNo = it)) }, required = true, error = err("billNo"), enabled = on) },
            { DateInput("বিলের তারিখ", b.billDate, { state.update(b.copy(billDate = it)) }, required = true, error = err("billDate"), enabled = on) },
        )
    }

    Section("সফরের তথ্য") {
        TextInput("সফরের উদ্দেশ্য", b.purpose, { state.update(b.copy(purpose = it)) }, required = true, error = err("purpose"), enabled = on)
        FieldGrid(
            { TextInput("সফরের আদেশ নম্বর", b.orderNo, { state.update(b.copy(orderNo = it)) }, enabled = on) },
            { DateInput("আদেশের তারিখ", b.orderDate, { state.update(b.copy(orderDate = it)) }, error = err("orderDate"), enabled = on) },
            { TextInput("সফরের স্থান", b.tourPlace, { state.update(b.copy(tourPlace = it)) }, required = true, error = err("tourPlace"), enabled = on) },
            { TextInput("সফর শুরুর স্থান", b.startPlace, { state.update(b.copy(startPlace = it)) }, required = true, error = err("startPlace"), enabled = on) },
            { DateInput("সফর শুরুর তারিখ", b.startDate, { state.update(b.copy(startDate = it)) }, required = true, error = err("startDate"), enabled = on) },
            { TextInput("শুরুর সময় (যেমন ০৮:৩০)", b.startTime, { state.update(b.copy(startTime = it)) }, error = err("startTime"), enabled = on) },
            { TextInput("সফর সমাপ্তির স্থান", b.endPlace, { state.update(b.copy(endPlace = it)) }, required = true, error = err("endPlace"), enabled = on) },
            { DateInput("সফর সমাপ্তির তারিখ", b.endDate, { state.update(b.copy(endDate = it)) }, required = true, error = err("endDate"), enabled = on) },
            { TextInput("সমাপ্তির সময় (যেমন ১৮:০০)", b.endTime, { state.update(b.copy(endTime = it)) }, error = err("endTime"), enabled = on) },
            {
                val auto = calendarDays(b)?.let { toBanglaDigits(it.toString()) } ?: "—"
                TextInput("সফরের মোট দিন (হাতে সংশোধন)", b.daysOverride, { state.update(b.copy(daysOverride = filterAmount(it))) },
                    error = err("daysOverride"), hint = "ফাঁকা রাখলে স্বয়ংক্রিয়: $auto", enabled = on)
            },
        )
        TextInput("সফরের বিবরণ", b.tourDetails, { state.update(b.copy(tourDetails = it)) }, lines = 3, enabled = on)
    }

    Section("TA/DA খরচের বিবরণ") {
        ExpenseTable(b.expenses, state.data.settings.rates, on) { state.update(b.copy(expenses = it)) }
    }

    Section("হিসাব") {
        FieldGrid(
            { AmountInput("অগ্রিম গ্রহণ", b.advance, { state.update(b.copy(advance = it)) }, enabled = on) },
            { AmountInput("কর্তন", b.deduction, { state.update(b.copy(deduction = it)) }, enabled = on) },
        )
        TextInput("কর্তনের কারণ", b.deductionNote, { state.update(b.copy(deductionNote = it)) }, enabled = on)
        AmountLine("মোট যাতায়াত ভাড়া", formatTaka(t.fare))
        AmountLine("মোট দৈনিক ভাতা", formatTaka(t.da))
        AmountLine("অন্যান্য খরচ", formatTaka(t.other))
        AmountLine("সর্বমোট দাবিকৃত অর্থ", formatTaka(t.claimed), strong = true)
        AmountLine("অগ্রিম গ্রহণ", formatTaka(t.advance))
        AmountLine("কর্তন", formatTaka(t.deduction))
        AmountLine("নিট প্রাপ্য অর্থ", formatTaka(t.net), strong = true)
        Text("কথায়: " + (if (t.net < 0) "(ফেরতযোগ্য) " else "") + takaInWords(t.net))
    }

    val notes = issues.map { it.message } + warnings(b)
    if (notes.isNotEmpty()) {
        Section("লক্ষ করুন") { notes.forEach { Text("• $it", color = MaterialTheme.colorScheme.error) } }
    }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (on) {
            Button({ state.save() }) { Text("সংরক্ষণ করুন") }
            Button({ state.finalize() }) { Text("চূড়ান্ত করুন") }
        }
        OutlinedButton({ state.preview(b) }) { Text("প্রিভিউ / PDF / প্রিন্ট") }
        OutlinedButton({ state.duplicate(b) }) { Text("অনুলিপি") }
        TextButton({ state.askDelete(b) }) { Text("মুছুন", color = MaterialTheme.colorScheme.error) }
    }
}
