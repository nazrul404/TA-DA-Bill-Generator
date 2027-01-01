// বিল প্রিভিউ, প্রিন্ট ও PDF। ব্রাউজারের নিজস্ব প্রিন্ট ইঞ্জিন বাংলা যুক্তাক্ষর সঠিকভাবে সাজায়
// এবং PDF-এ ফন্ট এমবেড করে। সব মান Kotlin (core/pdf) থেকে তৈরি হয়ে আসে।
(function (root) {
  const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

  const CSS = `
@font-face { font-family: 'Hind Siliguri'; src: url('fonts/HindSiliguri-Regular.ttf'); font-weight: 400; }
@font-face { font-family: 'Hind Siliguri'; src: url('fonts/HindSiliguri-Bold.ttf'); font-weight: 700; }
@page { size: 8.5in 14in; margin: 0.6in 0.55in 0.75in;
  @bottom-center { content: "পৃষ্ঠা " counter(page, bengali) " / " counter(pages, bengali); font-family: 'Hind Siliguri'; font-size: 9pt; } }
* { box-sizing: border-box; }
body { margin: 0; font-family: 'Hind Siliguri', 'Noto Sans Bengali', sans-serif; font-size: 11pt; color: #000; line-height: 1.4; overflow-wrap: anywhere; }
h1 { font-size: 16pt; margin: 0; text-align: center; }
h2 { font-size: 13pt; margin: 4px 0 10px; text-align: center; text-decoration: underline; }
h3 { font-size: 11.5pt; margin: 12px 0 4px; break-after: avoid; }
.meta { display: flex; justify-content: space-between; gap: 12px; }
.draft { text-align: center; font-weight: 700; }
table { width: 100%; border-collapse: collapse; table-layout: fixed; }
th, td { border: 1px solid #000; padding: 3px 4px; vertical-align: top; }
th { background: #e9ecf1; text-align: left; }
thead { display: table-header-group; }
tr { break-inside: avoid; }
.info th { width: 27%; font-weight: 700; }
.costs { font-size: 10pt; }
.costs th { text-align: center; }
.num { text-align: right; }
.summary { width: 62%; margin-left: auto; margin-top: 10px; break-inside: avoid; }
.keep { break-inside: avoid; }
.signs { display: flex; gap: 0.3in; margin-top: 0.95in; }
.signs div { flex: 1; border-top: 1px solid #000; padding-top: 4px; text-align: center; min-height: 0.9in; }
.signs span { display: block; text-align: left; margin-top: 8px; font-size: 10pt; }
@media screen { html { background: #8a93a3; } body { width: 8.5in; margin: 12px auto; padding: 0.6in 0.55in; background: #fff; box-shadow: 0 2px 12px #0006; } }
@media print { body { zoom: 1 !important; } th { -webkit-print-color-adjust: exact; print-color-adjust: exact; } }
`;

  function html(m, base) {
    const info = list => '<table class="info"><tbody>' + list.filter(r => r[1] !== '')
      .map(r => `<tr><th>${esc(r[0])}</th><td>${esc(r[1])}</td></tr>`).join('') + '</tbody></table>';
    const widths = [6, 12, 21, 11, 12, 12, 11, 15];
    const heads = ['ক্রমিক', 'তারিখ', 'বিবরণ', 'যাতায়াতের মাধ্যম', 'যাতায়াত ভাড়া', 'দৈনিক ভাতা', 'অন্যান্য খরচ', 'মোট টাকা'];
    const rows = m.rows.length
      ? m.rows.map(r => '<tr>' + r.map((c, i) => `<td${i > 3 ? ' class="num"' : ''}>${esc(c)}</td>`).join('') + '</tr>').join('')
      : '<tr><td colspan="8">কোনো খরচ যোগ করা হয়নি</td></tr>';
    const totalRow = '<tr><th colspan="4">মোট</th>' + m.columnTotals.map(c => `<th class="num">${esc(c)}</th>`).join('') + '</tr>';
    const sum = (k, v) => `<tr><th>${esc(k)}</th><td class="num">${esc(v)}</td></tr>`;
    const sign = t => `<div>${t}<span>নাম ও সিল:</span><span>তারিখ:</span></div>`;

    return `<!DOCTYPE html><html lang="bn"><head><meta charset="utf-8">${base ? `<base href="${esc(base)}">` : ''}<title>${esc(m.fileName)}</title><style>${CSS}</style></head><body>
<h1>${esc(m.office)}</h1>
<h2>ভ্রমণ ভাতা (TA) ও দৈনিক ভাতা (DA) বিল</h2>
${m.draft ? '<div class="draft">(খসড়া)</div>' : ''}
<div class="meta"><span>বিল নম্বর: ${esc(m.billNo)}</span><span>তারিখ: ${esc(m.billDate)}</span></div>
<h3>কর্মকর্তার তথ্য</h3>${info(m.employee)}
<h3>সফরের তথ্য</h3>${info(m.tour)}
<h3>খরচের বিবরণ (টাকায়)</h3>
<table class="costs"><colgroup>${widths.map(w => `<col style="width:${w}%">`).join('')}</colgroup>
<thead><tr>${heads.map(h => `<th>${h}</th>`).join('')}</tr></thead><tbody>${rows}${totalRow}</tbody></table>
<table class="summary"><tbody>
${sum('সর্বমোট দাবিকৃত অর্থ', m.claimed)}${sum('বাদ: অগ্রিম গ্রহণ', m.advance)}${sum('বাদ: কর্তন' + (m.deductionNote ? ' (' + m.deductionNote + ')' : ''), m.deduction)}
<tr><th>${esc(m.netLabel)}</th><th class="num">${esc(m.net)}</th></tr></tbody></table>
<p class="keep"><b>কথায়:</b> ${esc(m.words)}</p>
<div class="keep"><h3>ঘোষণা</h3>
<p>আমি প্রত্যয়ন করছি যে, উপরে বর্ণিত সফর সরকারি কাজে সম্পন্ন করা হয়েছে, বিলে উল্লিখিত তথ্য ও ব্যয় সত্য এবং এই দাবির অর্থ আগে গ্রহণ করা হয়নি।</p>
<div class="signs">${sign('বিল প্রস্তুতকারীর স্বাক্ষর')}${sign('হিসাব শাখার স্বাক্ষর')}${sign('অনুমোদনকারী কর্তৃপক্ষের স্বাক্ষর')}</div></div>
</body></html>`;
  }

  function open(json) {
    const model = JSON.parse(json);
    document.getElementById('bill-preview')?.remove();
    const box = document.createElement('div');
    box.id = 'bill-preview';
    box.style.cssText = 'position:fixed;inset:0;z-index:1000;display:flex;flex-direction:column;background:#8a93a3';
    const bar = document.createElement('div');
    bar.style.cssText = 'display:flex;flex-wrap:wrap;gap:8px;padding:8px;background:#14315c;color:#fff;font:14px sans-serif;align-items:center';
    const frame = document.createElement('iframe');
    frame.style.cssText = 'flex:1;border:0;width:100%';
    const title = document.title;
    const print = async () => {
      const win = frame.contentWindow;
      await win.document.fonts.ready;
      document.title = model.fileName; // PDF-এর প্রস্তাবিত ফাইল নাম
      win.focus();
      win.print();
      setTimeout(() => { document.title = title; }, 1000);
    };
    const button = (text, action) => {
      const b = document.createElement('button');
      b.textContent = text;
      b.style.cssText = 'padding:8px 14px;border:0;border-radius:6px;cursor:pointer;font:inherit';
      b.onclick = action;
      bar.appendChild(b);
    };
    button('← ফিরে যান', () => box.remove());
    button('PDF সংরক্ষণ করুন', print);
    button('প্রিন্ট করুন', print);
    const note = document.createElement('span');
    note.textContent = 'PDF-এর জন্য প্রিন্ট জানালায় "Save as PDF" বাছুন; কাগজ Legal।';
    bar.appendChild(note);
    frame.onload = () => {
      const fit = Math.min(1, frame.clientWidth / 840);
      if (frame.contentDocument.body) frame.contentDocument.body.style.zoom = fit;
    };
    frame.srcdoc = html(model, new URL('.', document.baseURI).href);
    box.append(bar, frame);
    document.body.appendChild(box);
  }

  root.TadaPrint = { html, open };
})(typeof window !== 'undefined' ? window : globalThis);
