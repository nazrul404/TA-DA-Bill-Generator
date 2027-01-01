package tada.core.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import tada.core.models.AppData
import tada.core.utilities.parsePaisa

object BackupCodec {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true; encodeDefaults = true }

    fun encode(data: AppData): String = json.encodeToString(AppData.serializer(), data)

    /** অবৈধ ফাইলে IllegalArgumentException। */
    fun decode(text: String): AppData {
        val root = json.parseToJsonElement(text)
        require(root is JsonObject && "bills" in root && "version" in root) { "not a backup" }
        val data = json.decodeFromJsonElement(AppData.serializer(), root)
        require(data.version == 1) { "unsupported version" }
        data.bills.forEach { b ->
            require(b.id.isNotBlank()) { "missing id" }
            val amounts = b.expenses.flatMap { listOf(it.fare, it.da, it.other) } + b.advance + b.deduction
            require(amounts.all { parsePaisa(it) != null }) { "invalid amount" }
        }
        return data
    }

    /** একই আইডির ক্ষেত্রে নতুনতর সংস্করণটি থাকে। */
    fun merge(current: AppData, incoming: AppData): AppData {
        val byId = current.bills.associateBy { it.id }.toMutableMap()
        incoming.bills.forEach { b ->
            val old = byId[b.id]
            if (old == null || b.updatedAt >= old.updatedAt) byId[b.id] = b
        }
        val settings = if (current.settings == AppData().settings) incoming.settings else current.settings
        return current.copy(bills = byId.values.toList(), settings = settings)
    }
}
