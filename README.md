# Quran

Ad-free Arabic–Bangla Quran Android app built with Kotlin, Jetpack Compose, Material 3, and Gradle (Kotlin DSL).

## Features

- All 114 surahs (6,236 ayahs) with Arabic Uthmani script (Amiri Quran font), Bangla translation (Muhiuddin Khan), and optional English translation (Saheeh International)
- Surah, Juz (পারা), and Bookmark tabs
- Search by surah name (Bangla, English, or Arabic), ayah reference (e.g., `২:২৫৫` or `2:255`), or keyword
- Resume last-read position automatically
- Ayah-by-ayah audio recitation (Mishary Rashid Alafasy via everyayah.com) with active ayah highlighting and keep-screen-on support
- Offline surah audio download to app storage
- Copy and share ayahs
- Jump to ayah dialog
- Adjustable Arabic and translation font sizes, translation toggles, and dark mode (persisted in SharedPreferences using the original keys)
- Attribution and licenses dialog (`app/src/main/assets/licenses.txt`)

## Data & Licenses

All original assets (`amiri_quran.ttf`, `quran.tsv`, `surahs.tsv`, `licenses.txt`) are preserved unchanged under `app/src/main/assets/`.
