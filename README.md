# Quran (com.quran.arabic.bangla.app)

বিজ্ঞাপনহীন, ফ্রি আরবি-বাংলা কুরআন অ্যাপ। Android 7+

## প্রথম build

1. GitHub-এ repository বানান।
2. **Add file → Upload files**: `quran-app.zip` ফাইলটি **zip অবস্থাতেই** আপলোড করুন।
3. **Add file → Create new file**: নাম `.github/workflows/build.yml`, ভেতরে `COPY-build.yml`-এর সব লেখা পেস্ট করুন।
4. **Settings → Secrets and variables → Actions → New repository secret**
   - নাম `KEYSTORE_PASSWORD`, মান: ২০+ অক্ষরের এলোমেলো password (আলাদা জায়গায় লিখে রাখুন)
5. **Actions → Build Quran APK → Run workflow**, `first_build` টিক দিন।
6. run শেষে দুটি ফাইল নামান: `Quran-1.0.apk` এবং `KEYSTORE_BASE64.txt`
7. আরেকটি secret বানান: নাম `KEYSTORE_BASE64`, মান: txt ফাইলের পুরো লেখা।
8. txt ফাইলটি নিরাপদ জায়গায় রাখুন, তারপর ওই run-টি **delete** করুন।

## পরের ভার্সন

নতুন `quran-app.zip` আপলোড করে Run workflow দিন, `version_name` বাড়ান, `first_build` টিক দেবেন **না**।

> **Keystore বা password হারালে আগের অ্যাপের আপডেট আর দেওয়া যাবে না।** Public repo-তে অন্যরা Artifact নামাতে পারে, তাই password শক্ত রাখুন এবং প্রথম run মুছে দিন।

## ফিচার

সূরা ও পারা তালিকা, আরবি + বাংলা (ইংরেজি ঐচ্ছিক), আয়াত/শব্দ খোঁজা, বুকমার্ক, শেষ পড়া, ডার্ক মোড, ফন্ট সাইজ, কপি/শেয়ার, আয়াত ধরে তেলাওয়াত ও অফলাইন ডাউনলোড।

অডিও শুধু অ্যাপ খোলা থাকলে চলে। অডিও ছাড়া সবকিছু অফলাইনে।

## প্রকাশের আগে

- কুরআন জানা কাউকে দিয়ে ফোনে আরবি লেখা ছাপানো মুসহাফের সাথে মিলিয়ে দেখান।
- তথ্যসূত্রের লাইসেন্স দেখুন (`assets/licenses.txt`)।
- Play Store-এ দিতে AAB লাগে, এই build শুধু APK বানায়।
