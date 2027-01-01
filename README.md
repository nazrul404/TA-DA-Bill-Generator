# TD/DA বিল জেনারেটর

বাংলা ভাষার TA/DA বিল তৈরির স্ট্যাটিক ওয়েব অ্যাপ। Kotlin + Compose Multiplatform (Wasm), **Gradle ছাড়া** (Kotlin Toolchain)। কোনো সার্ভার বা ডেটাবেস নেই; তথ্য থাকে ব্রাউজারের localStorage-এ।

## অবস্থা

Kotlin 2.5.0, Compose Multiplatform 1.13.0, Kotlin Toolchain। GitHub Actions প্রতিটি push-এ ইউনিট টেস্ট, release build ও ব্রাউজার স্মোক টেস্ট (`ci/smoke.js`) চালায়। ফরমে হাতে লেখা, বোতাম চাপা, মোবাইল লেআউট ও PDF-এ যুক্তাক্ষর চোখে দেখে পরীক্ষা করা বাকি।

## স্থাপত্য

| অংশ | কাজ |
|---|---|
| `core/src/models` | ডেটা মডেল |
| `core/src/domain` | হিসাব ও যাচাই |
| `core/src/utilities` | টাকা, বাংলা অঙ্ক/কথা, তারিখ |
| `core/src/data` | JSON ব্যাকআপ |
| `core/src/pdf` | বিলের প্রিন্ট মডেল |
| `core/test` | ইউনিট টেস্ট |
| `webApp/src/presentation` | পর্দা ও অবস্থা (state) |
| `webApp/src/components` | ফরম ফিল্ড, তারিখ বাছাই, খরচের টেবিল |
| `webApp/src/storage` | ব্রাউজার API |
| `webApp/resources/print.js` | প্রিভিউ, প্রিন্ট, PDF |

## GitHub Pages-এ ডিপ্লয়

1. GitHub-এ একটি নতুন repository তৈরি করুন।
2. এই ফোল্ডারের সব ফাইল (লুকানো `.github` ফোল্ডারসহ) `main` branch-এ তুলুন:
   ```sh
   git init -b main
   git add .
   git commit -m "TD/DA bill generator"
   git remote add origin https://github.com/<user>/<repo>.git
   git push -u origin main
   ```
3. Repository → **Settings → Pages → Source: GitHub Actions**। ফ্রি GitHub অ্যাকাউন্টে Pages-এর জন্য repository **Public** হতে হবে।
4. **Actions** ট্যাবে build শেষ হলে সাইট: `https://<user>.github.io/<repo>/`

## নিজের কম্পিউটারে চালানো

JDK 21 লাগবে।

1. Kotlin Toolchain: `curl -fsSL https://kotl.in/install.sh | sh` (Windows: `powershell -ExecutionPolicy ByPass -c "irm 'https://kotl.in/install.ps1' | iex"`)
2. `HindSiliguri-Regular.ttf` ও `HindSiliguri-Bold.ttf` [Google Fonts](https://fonts.google.com/specimen/Hind+Siliguri) থেকে `webApp/resources/fonts/`-এ রাখুন।
3. টেস্ট: `kotlin test -m core --platform jvm`
4. চালানো: `kotlin run -m webApp`

## PDF ও প্রিন্ট

"প্রিভিউ / PDF / প্রিন্ট" → "PDF সংরক্ষণ করুন" → প্রিন্ট জানালায় **Save as PDF**, কাগজ **Legal**, Margins **Default**, Scale **100**।

- এক ক্লিকে সরাসরি ডাউনলোড হয় না। ব্রাউজারের প্রিন্ট ইঞ্জিন ব্যবহার করা হয়েছে, কারণ এটি বাংলা যুক্তাক্ষর ঠিকভাবে সাজায় এবং লেখা ভেক্টর হিসেবে রাখে।
- পৃষ্ঠা নম্বর Chrome/Edge 131+ এ CSS থেকে আসে। Firefox-এ প্রিন্ট জানালার header/footer চালু করুন।
- পর্দার প্রিভিউতে পৃষ্ঠা বিভাজন দেখায় না; প্রিন্ট জানালায় দেখা যায়।

## নমুনা ডেটা

সেটিংস → **ব্যাকআপ পুনরুদ্ধার** → `samples/sample-backup.json`। এতে কাল্পনিক তথ্য আছে; টাকার অঙ্ক কোনো সরকারি হার নয়।

## ডিপ্লয়ের পর পরীক্ষা

- [ ] নতুন বিল, একাধিক সারি যোগ/সম্পাদনা/মোছা, যোগফল মেলানো
- [ ] বাংলা কিবোর্ডে লেখা, বিশেষত মোবাইলে
- [ ] রিফ্রেশ ও ব্রাউজার বন্ধ করে খুললে তথ্য থাকে কি না
- [ ] JSON ব্যাকআপ ও পুনরুদ্ধার
- [ ] Legal PDF-এ বাংলা যুক্তাক্ষর, মার্জিন, বহু পৃষ্ঠায় টেবিলের শিরোনাম
- [ ] একবার লোডের পর ইন্টারনেট বন্ধ করে রিফ্রেশ
- [ ] মোবাইল, ট্যাবলেট, ডেস্কটপ

## সীমাবদ্ধতা

- দুটি ট্যাবে একসঙ্গে সম্পাদনা করবেন না; শেষের পরিবর্তনটি আগেরটিকে ঢেকে দেবে।
- Wasm GC সমর্থিত হালনাগাদ ব্রাউজার লাগবে।
- হালনাগাদ ডিপ্লয়ের পর নতুন সংস্করণ পেতে অ্যাপের সব ট্যাব একবার বন্ধ করুন।
