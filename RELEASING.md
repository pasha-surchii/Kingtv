# چۆنیەتی بڵاوکردنەوەی وەشانی نوێ

1. ئەپەکە build بکە (`assembleDebug` یان `assembleRelease`).
   لە کۆتایی build دا ئەمە دەنووسێت: `>>> Built versionCode = N` — ئەو ژمارەیە بەکاربهێنە.
2. APK بکە بە ناوی **KingTV.apk** (ناوەکە دەبێت وەک خۆی بێت).
3. لە GitHub: **Releases → Draft a new release** → Tag: `v1.N` → فایلی `KingTV.apk` ببە (attach) → **Publish release**.
4. فایلی `update.json` لە ڕووتی repo بگۆڕە:
   - `versionCode` = N
   - `versionName` = `"1.N"`
   - `message` = تێبینی نوێکردنەوە
   - `force` = `true` ئەگەر دەتەوێت ناچار بن نوێ بکەنەوە
   Commit بکە بۆ `main`.
5. تەواو. هەموو وەشانە کۆنەکان (لە ماوەی چەند خولەکێک) ئاگادارکردنەوە دەبینن و دەتوانن لە ناو ئەپەکە نوێ بکەنەوە.

> گرنگ: هەمیشە بە هەمان keystore واژۆی APK بکە، ئەگینا ئەندرۆید نایەڵێت وەک نوێکردنەوە دابمەزرێت.
