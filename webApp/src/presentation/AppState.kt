package tada.web.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import tada.core.data.BackupCodec
import tada.core.domain.validate
import tada.core.models.*
import tada.core.pdf.printModel
import tada.web.storage.*

private const val KEY = "tada.v1"

enum class Screen(val title: String) {
    DASHBOARD("ড্যাশবোর্ড"), BILLS("সংরক্ষিত বিলসমূহ"), DRAFTS("খসড়া বিল"),
    FINAL("চূড়ান্ত বিল"), SETTINGS("সেটিংস ও ব্যাকআপ"), EDIT("বিল ফরম"),
}

class Confirm(val title: String, val text: String, val action: () -> Unit)

class AppState {
    var data by mutableStateOf(load())
        private set
    var screen by mutableStateOf(Screen.DASHBOARD)
        private set
    /** নতুন কিন্তু এখনও কিছু লেখা হয়নি এমন বিল সংরক্ষণ করা হয় না। */
    private var pending by mutableStateOf<Bill?>(null)
    private var editingId by mutableStateOf<String?>(null)
    var message by mutableStateOf("")
    var confirm by mutableStateOf<Confirm?>(null)
    var showErrors by mutableStateOf(false)

    val editing: Bill? get() = data.bills.firstOrNull { it.id == editingId } ?: pending

    init {
        // রিফ্রেশের পরে যে বিলে কাজ চলছিল সেটি আবার খোলে।
        data.activeBillId?.let { id -> if (data.bills.any { it.id == id }) { editingId = id; screen = Screen.EDIT } }
    }

    private fun load(): AppData {
        val raw = storageGet(KEY) ?: return AppData()
        return try {
            BackupCodec.decode(raw)
        } catch (e: Exception) {
            storageSet("$KEY.corrupt", raw) // নষ্ট ডেটা মুছে না ফেলে আলাদা রাখা
            AppData()
        }
    }

    private fun persist(next: AppData) {
        data = next
        if (!storageSet(KEY, BackupCodec.encode(next))) {
            message = "সংরক্ষণ ব্যর্থ: ব্রাউজারের স্টোরেজ পূর্ণ বা বন্ধ। এখনই JSON ব্যাকআপ নিন।"
        }
    }

    fun go(target: Screen) {
        screen = target
        if (target != Screen.EDIT) {
            editingId = null; pending = null
            persist(data.copy(activeBillId = null))
        }
    }

    fun newBill() {
        val s = data.settings
        val now = nowMillis().toLong()
        val bill = Bill(
            id = newId("TD"), createdAt = now, updatedAt = now, billDate = today(),
            office = s.office, name = s.name, designation = s.designation, employeeId = s.employeeId,
            payGrade = s.payGrade, basicPay = s.basicPay, bankAccount = s.bankAccount,
        )
        pending = bill; editingId = bill.id; showErrors = false; screen = Screen.EDIT
    }

    fun open(id: String) {
        pending = null; editingId = id; showErrors = false; screen = Screen.EDIT
        persist(data.copy(activeBillId = id))
    }

    /** প্রতিটি পরিবর্তন সঙ্গে সঙ্গে খসড়া হিসেবে সংরক্ষিত হয়। */
    fun update(bill: Bill) {
        val next = bill.copy(updatedAt = nowMillis().toLong())
        val exists = data.bills.any { it.id == next.id }
        val bills = if (exists) data.bills.map { if (it.id == next.id) next else it } else data.bills + next
        pending = null; editingId = next.id
        persist(data.copy(bills = bills, activeBillId = if (screen == Screen.EDIT) next.id else null))
    }

    fun save() {
        editing?.let { update(it); message = "বিল সংরক্ষণ করা হয়েছে" }
    }

    fun finalize() {
        val bill = editing ?: return
        showErrors = true
        if (validate(bill).isNotEmpty()) { message = "চিহ্নিত ভুলগুলো ঠিক করুন"; return }
        update(bill.copy(finalized = true)); message = "বিল চূড়ান্ত করা হয়েছে"
    }

    fun preview(bill: Bill) = openPrintPreview(printModel(bill))

    fun duplicate(bill: Bill) {
        val now = nowMillis().toLong()
        val copy = bill.copy(
            id = newId("TD"), finalized = false, createdAt = now, updatedAt = now, billNo = "", billDate = today(),
            expenses = bill.expenses.map { it.copy(id = newId("R")) },
        )
        persist(data.copy(bills = data.bills + copy))
        open(copy.id); message = "বিলের অনুলিপি তৈরি হয়েছে"
    }

    fun askDelete(bill: Bill) {
        confirm = Confirm("বিল মুছবেন?", "এই বিলটি স্থায়ীভাবে মুছে যাবে।") {
            persist(data.copy(bills = data.bills.filterNot { it.id == bill.id }, activeBillId = null))
            if (editingId == bill.id) go(Screen.BILLS)
            message = "বিল মুছে ফেলা হয়েছে"
        }
    }

    fun saveSettings(settings: Settings) = persist(data.copy(settings = settings))

    fun export() = downloadText("tada-backup-${today()}.json", BackupCodec.encode(data.copy(activeBillId = null)))

    fun importBackup() = pickTextFile { text ->
        try {
            val incoming = BackupCodec.decode(text)
            confirm = Confirm("ব্যাকআপ পুনরুদ্ধার করবেন?", "ফাইলের বিলগুলো যুক্ত হবে। একই বিলের ক্ষেত্রে নতুনতর সংস্করণ থাকবে।") {
                persist(BackupCodec.merge(data, incoming)); message = "ব্যাকআপ পুনরুদ্ধার হয়েছে"
            }
        } catch (e: Exception) {
            message = "ফাইলটি সঠিক ব্যাকআপ নয়"
        }
    }

    fun askClear() {
        confirm = Confirm("সব তথ্য মুছবেন?", "সব বিল ও সেটিংস স্থায়ীভাবে মুছে যাবে। আগে ব্যাকআপ নিন।") {
            persist(AppData()); storageSet("$KEY.corrupt", ""); go(Screen.DASHBOARD); message = "সব তথ্য মুছে ফেলা হয়েছে"
        }
    }
}
