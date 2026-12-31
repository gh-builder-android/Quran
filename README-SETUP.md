# সেটআপ নিয়ম
1. এই zip-এর `page/` ও `.github/workflows/deploy-page.yml` Quran রিপোর রুটে রেখে `main` ব্রাঞ্চে push করুন।
2. রিপোর Settings → Pages → Source: **GitHub Actions** বেছে নিন।
3. made-in.app-এ `banglaquran` নাম অনুমোদন করান (CNAME → `gh-builder-android.github.io`)।
4. Settings → Pages → Custom domain: `banglaquran.made-in.app`, তারপর **Enforce HTTPS**।
5. Actions → Deploy Landing Page → Run workflow।
6. Google Search Console ও Bing Webmaster-এ সাইট যোগ করে `sitemap.xml` জমা দিন।

নোট:
- ডোমেইন চালু হওয়ার আগে `github.io/Quran` ঠিকানায় ডিজাইন ও ছবি লোড হবে না।
- অ্যাপের ৪টি স্ক্রিনশট দেওয়া আছে, ব্যানার বিল্ডের সময় নামে। নিজের ছবি দিতে চাইলে `page/public/shots/`-এ shot1.webp, shot2.webp, shot3.webp রাখুন। ব্যানারের জন্য banner.webp।
