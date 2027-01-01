@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package tada.web.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import tada.core.domain.totals
import tada.core.models.*
import tada.core.utilities.*
import tada.web.components.*
import tada.web.storage.newId

@Composable
fun Dashboard(state: AppState) {
    val bills = state.data.bills
    Button({ state.newBill() }) { Text("+ নতুন বিল তৈরি") }
    FieldGrid(
        { Stat("মোট বিলের সংখ্যা", toBanglaDigits(bills.size.toString())) },
        { Stat("মোট দাবিকৃত অর্থ", formatTaka(bills.sumOf { totals(it).claimed })) },
        { Stat("খসড়া বিল", toBanglaDigits(bills.count { !it.finalized }.toString())) { state.go(Screen.DRAFTS) } },
        { Stat("চূড়ান্ত বিল", toBanglaDigits(bills.count { it.finalized }.toString())) { state.go(Screen.FINAL) } },
    )
    bills.maxByOrNull { it.createdAt }?.let {
        Text("সর্বশেষ তৈরি করা বিল", fontWeight = FontWeight.Bold)
        BillCard(state, it)
    }
    OutlinedButton({ state.go(Screen.BILLS) }) { Text("সংরক্ষিত বিলসমূহ খুঁজুন") }
}

@Composable
private fun Stat(label: String, value: String, onClick: (() -> Unit)? = null) {
    Section(label) {
        Text(value, style = MaterialTheme.typography.headlineMedium)
        if (onClick != null) TextButton(onClick) { Text("দেখুন") }
    }
}

@Composable
fun BillList(state: AppState, finalized: Boolean?) {
    var name by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    fun matches(value: String, query: String) =
        query.isBlank() || toAsciiDigits(value).contains(toAsciiDigits(query.trim()), ignoreCase = true)

    FieldGrid(
        { TextInput("কর্মকর্তার নাম দিয়ে খুঁজুন", name, { name = it }) },
        { TextInput("বিল নম্বর দিয়ে খুঁজুন", number, { number = it }) },
        { TextInput("তারিখ দিয়ে খুঁজুন (দিন-মাস-বছর)", date, { date = it }) },
    )
    val shown = state.data.bills
        .filter { finalized == null || it.finalized == finalized }
        .filter { matches(it.name, name) && matches(it.billNo, number) && matches(it.billDate, date) }
        .sortedByDescending { it.updatedAt }
    if (shown.isEmpty()) Text("কোনো বিল পাওয়া যায়নি।")
    shown.forEach { key(it.id) { BillCard(state, it) } }
}

@Composable
private fun BillCard(state: AppState, b: Bill) {
    Section("${b.name.ifBlank { "নামবিহীন" }} — ${toBanglaDigits(b.billNo.ifBlank { "নম্বরবিহীন" })}") {
        Text("${toBanglaDigits(b.billDate)} · ${b.tourPlace} · ${if (b.finalized) "চূড়ান্ত" else "খসড়া"}")
        AmountLine("দাবিকৃত অর্থ", formatTaka(totals(b).claimed), strong = true)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button({ state.open(b.id) }) { Text(if (b.finalized) "খুলুন" else "সম্পাদনা") }
            OutlinedButton({ state.preview(b) }) { Text("প্রিভিউ") }
            OutlinedButton({ state.duplicate(b) }) { Text("অনুলিপি") }
            TextButton({ state.askDelete(b) }) { Text("মুছুন", color = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
fun SettingsScreen(state: AppState) {
    val s = state.data.settings
    fun set(next: Settings) = state.saveSettings(next)

    Section("নতুন বিলে যা আগে থেকে বসবে") {
        FieldGrid(
            { TextInput("কর্মকর্তার নাম", s.name, { set(s.copy(name = it)) }) },
            { TextInput("পদবি", s.designation, { set(s.copy(designation = it)) }) },
            { TextInput("কর্মস্থল/দপ্তর", s.office, { set(s.copy(office = it)) }) },
            { TextInput("কর্মচারী আইডি", s.employeeId, { set(s.copy(employeeId = it)) }) },
            { TextInput("বেতন গ্রেড", s.payGrade, { set(s.copy(payGrade = it)) }) },
            { AmountInput("বেসিক বেতন", s.basicPay, { set(s.copy(basicPay = it)) }) },
            { TextInput("ব্যাংক হিসাব", s.bankAccount, { set(s.copy(bankAccount = it)) }) },
        )
    }
    Section("নিজস্ব DA হার") {
        Text("প্রযোজ্য সরকারি বিধি অনুযায়ী হার লিখুন। অ্যাপে কোনো হার আগে থেকে বসানো নেই।")
        s.rates.forEach { r ->
            key(r.id) {
                fun put(next: RateRule) = set(s.copy(rates = s.rates.map { if (it.id == next.id) next else it }))
                FieldGrid(
                    { TextInput("নাম (যেমন: ঢাকার বাইরে)", r.label, { put(r.copy(label = it)) }) },
                    { AmountInput("দৈনিক হার (৳)", r.da, { put(r.copy(da = it)) }) },
                )
                TextButton({ set(s.copy(rates = s.rates.filterNot { it.id == r.id })) }) { Text("হার মুছুন") }
            }
        }
        Button({ set(s.copy(rates = s.rates + RateRule(newId("H")))) }) { Text("+ হার যোগ করুন") }
    }
    Section("ব্যাকআপ ও তথ্য") {
        Text("সব তথ্য শুধু এই ব্রাউজারে থাকে। ব্রাউজারের ডেটা মুছলে বিলও মুছে যাবে, তাই নিয়মিত ব্যাকআপ নিন।")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button({ state.export() }) { Text("JSON ব্যাকআপ নামান") }
            OutlinedButton({ state.importBackup() }) { Text("ব্যাকআপ পুনরুদ্ধার") }
            TextButton({ state.askClear() }) { Text("সব তথ্য মুছুন", color = MaterialTheme.colorScheme.error) }
        }
    }
    Spacer(Modifier.height(24.dp))
}
