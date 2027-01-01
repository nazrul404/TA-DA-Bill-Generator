// CI স্মোক টেস্ট: বিল্ড হওয়া সাইট সাব-পাথে চালিয়ে দেখে অ্যাপ লোড, সংরক্ষিত ডেটা, অফলাইন ও প্রিন্ট কাজ করে কি না।
const http = require('http'), fs = require('fs'), path = require('path');
const { chromium } = require('playwright');

const root = path.resolve('site');
const types = { '.html': 'text/html', '.js': 'text/javascript', '.mjs': 'text/javascript', '.wasm': 'application/wasm', '.ttf': 'font/ttf' };
const server = http.createServer((req, res) => {
  const url = decodeURIComponent(req.url.split('?')[0]);
  if (!url.startsWith('/repo/')) { res.writeHead(404); return res.end(); }
  const file = path.join(root, url.slice(6) || 'index.html');
  fs.readFile(file, (err, data) => {
    if (err) { res.writeHead(404); return res.end(); }
    res.writeHead(200, { 'Content-Type': types[path.extname(file)] || 'application/octet-stream' });
    res.end(data);
  });
});

const check = (ok, name) => { console.log((ok ? 'PASS ' : 'FAIL ') + name); if (!ok) process.exitCode = 1; };

server.listen(8099, async () => {
  const browser = await chromium.launch({ channel: 'chrome', args: ['--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist'] });
  try {
    const context = await browser.newContext({ viewport: { width: 1366, height: 900 } });
    const page = await context.newPage();
    const errors = [];
    page.on('pageerror', e => errors.push(String(e)));
    context.on('response', r => { if (r.status() >= 400) errors.push(r.status() + ' ' + r.url()); });
    page.on('console', m => { if (m.type() === 'error') errors.push(m.text()); });
    const url = 'http://localhost:8099/repo/';
    const loaded = () => page.waitForSelector('#loading', { state: 'detached', timeout: 60000 });
    await page.goto(url);
    await loaded();
    check(true, 'app starts under a repository subpath');

    const sample = JSON.parse(fs.readFileSync('samples/sample-backup.json', 'utf8'));
    sample.activeBillId = sample.bills[0].id;
    await page.evaluate(d => localStorage.setItem('tada.v1', d), JSON.stringify(sample));
    await page.reload();
    await loaded();
    await page.waitForTimeout(3000);
    check(await page.evaluate(() => !localStorage.getItem('tada.v1.corrupt')), 'stored bill is read back');

    await page.evaluate(() => navigator.serviceWorker.ready);
    await context.setOffline(true);
    await page.reload();
    await loaded();
    check(true, 'reloads while offline');
    await context.setOffline(false);
    check(errors.length === 0, 'no page errors ' + errors.join(' | '));

    const print = await context.newPage();
    await print.goto(url);
    await print.waitForSelector('#loading', { state: 'detached', timeout: 60000 });
    const model = { office: 'দপ্তর', draft: false, billNo: '১', billDate: '', fileName: 'x', employee: [], tour: [],
      rows: Array(90).fill(['1', '2', 'চট্টগ্রাম', 'বাস', '1', '1', '1', '3']), columnTotals: ['1', '1', '1', '3'],
      claimed: '3', advance: '0', deduction: '0', deductionNote: '', netLabel: 'নিট', net: '3', words: 'তিন' };
    await print.evaluate(m => window.TadaPrint.open(JSON.stringify(m)), model);
    const frame = await (await print.waitForSelector('#bill-preview iframe')).contentFrame();
    await frame.waitForSelector('table.costs');
    const fonts = await frame.evaluate(async () => { await document.fonts.ready; return [...document.fonts].filter(f => f.status === 'loaded').length; });
    check(fonts >= 2, 'Bangla fonts load in bill preview');
    const doc = await context.newPage();
    await doc.goto(url);
    await doc.setContent(await frame.content(), { waitUntil: 'networkidle' });
    const pdf = (await doc.pdf({ preferCSSPageSize: true })).toString('latin1');
    const pages = (pdf.match(/\/Type\s*\/Page\b/g) || []).length;
    check(pages > 1, 'multi-page PDF, pages=' + pages);
    check(/\/MediaBox\s*\[\s*0 0 612 1008/.test(pdf), 'PDF paper is Legal');
    check(/HindSiliguri/.test(pdf), 'Bangla font embedded in PDF');
  } catch (e) {
    check(false, String(e));
  } finally {
    await browser.close();
    server.close();
  }
});
