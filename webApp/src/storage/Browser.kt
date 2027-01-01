@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package tada.web.storage

// ব্রাউজার API-এর সঙ্গে সব যোগাযোগ এই ফাইলে।

fun storageGet(key: String): String? = js("window.localStorage.getItem(key)")

fun storageSet(key: String, value: String): Boolean =
    js("{ try { window.localStorage.setItem(key, value); return true; } catch (e) { return false; } }")

fun nowMillis(): Double = js("Date.now()")

fun today(): String =
    js("(() => { const d = new Date(), p = n => String(n).padStart(2, '0'); return p(d.getDate()) + '-' + p(d.getMonth() + 1) + '-' + d.getFullYear(); })()")

fun randomSuffix(): String = js("Math.random().toString(36).slice(2, 8)")

fun newId(prefix: String): String = "$prefix-${nowMillis().toLong().toString(36)}-${randomSuffix()}"

fun downloadText(fileName: String, text: String): Unit = js(
    "{ const a = document.createElement('a'); a.href = URL.createObjectURL(new Blob([text], {type: 'application/json'})); a.download = fileName; document.body.appendChild(a); a.click(); a.remove(); setTimeout(() => URL.revokeObjectURL(a.href), 1000); }"
)

fun pickTextFile(onText: (String) -> Unit): Unit = js(
    "{ const i = document.createElement('input'); i.type = 'file'; i.accept = '.json,application/json'; i.onchange = () => { const f = i.files[0]; if (f) f.text().then(t => onText(t)); }; i.click(); }"
)

/** ফাইল base64 আকারে; ব্যর্থ হলে ফাঁকা স্ট্রিং। */
fun fetchBase64(url: String, onDone: (String) -> Unit): Unit = js(
    "{ fetch(url).then(r => { if (!r.ok) throw new Error(r.status); return r.blob(); }).then(b => new Promise((ok, no) => { const f = new FileReader(); f.onload = () => ok(f.result.split(',')[1]); f.onerror = no; f.readAsDataURL(b); })).then(s => onDone(s), () => onDone('')); }"
)

fun hideLoading(): Unit = js("{ const e = document.getElementById('loading'); if (e) e.remove(); }")

fun openPrintPreview(model: String): Unit = js("{ window.TadaPrint.open(model); }")
