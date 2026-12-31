package com.quran.arabic.bangla.data

import androidx.compose.runtime.Immutable

enum class MasnoonDuaCategory(val id: String, val labelBn: String) {
    ALL("all", "সবগুলো"),
    MORNING_EVENING("morning_evening", "সকাল-সন্ধ্যা"),
    SLEEP("sleep", "ঘুম ও জাগরণ"),
    FOOD("food", "খাবার ও পানীয়"),
    TRAVEL("travel", "সফর"),
    MOSQUE("mosque", "মসজিদ ও ওজু"),
    DISTRESS("distress", "বিপদ ও আরোগ্য"),
    FAVORITE("favorite", "প্রিয়")
}

@Immutable
data class MasnoonDua(
    val id: String,
    val category: MasnoonDuaCategory,
    val titleBn: String,
    val arabic: String,
    val pronunciationBn: String,
    val meaningBn: String,
    val referenceBn: String,
    val recommendedCount: Int = 1
)

@Immutable
data class QuranTopic(
    val id: String,
    val titleBn: String,
    val subtitleBn: String,
    val refs: List<Pair<Int, Int>>
)

@Immutable
data class JummaItem(
    val id: String,
    val titleBn: String,
    val detailBn: String,
    val referenceBn: String,
    val openSurah: Int = 0,
    val openAyah: Int = 1
)

object IslamicFeaturesData {

    val MASNOON_DUAS: List<MasnoonDua> = listOf(
        // সকাল-সন্ধ্যা
        MasnoonDua(
            id = "sayyidul_istighfar",
            category = MasnoonDuaCategory.MORNING_EVENING,
            titleBn = "সাইয়্যিদুল ইস্তিগফার (শ্রেষ্ঠ ক্ষমা প্রার্থনা)",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            pronunciationBn = "আল্লাহুম্মা আনতা রাব্বী লা ইলাহা ইল্লা আনতা, খালাকতানী ওয়া আনা আবদুকা, ওয়া আনা আলা আহদিকা ওয়া ওয়া’দিকা মাস্তাতা’তু, আউজুবিকা মিন শাররি মা সানা’তু, আবুউ লাকা বিনি’মাতিকা আলাইয়্যা ওয়া আবুউ বিজাম্বী ফাগফিরলী ফাইন্নাহু লা ইয়াগফিরুজ জুনুবা ইল্লা আনতা।",
            meaningBn = "হে আল্লাহ! আপনিই আমার প্রতিপালক, আপনি ছাড়া কোনো সত্য উপাস্য নেই। আপনি আমাকে সৃষ্টি করেছেন এবং আমি আপনার বান্দা। আমি সাধ্যমতো আপনার প্রতিশ্রুতি ও অঙ্গীকারের ওপর আছি। আমার কৃতকর্মের অনিষ্ট থেকে আপনার আশ্রয় চাই। আমার ওপর আপনার নিয়ামত স্বীকার করছি এবং আমার গুনাহও স্বীকার করছি। আমাকে ক্ষমা করুন, নিশ্চয় আপনি ছাড়া কেউ গুনাহ ক্ষমা করতে পারে না।",
            referenceBn = "সহীহ বুখারী ৬৩০৬ (সকাল ও সন্ধ্যায় ১ বার)",
            recommendedCount = 1
        ),
        MasnoonDua(
            id = "morning_protection",
            category = MasnoonDuaCategory.MORNING_EVENING,
            titleBn = "সব ধরনের ক্ষতি থেকে নিরাপত্তার দোয়া",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            pronunciationBn = "বিসমিল্লাহিল্লাজী লা ইয়াদুররু মাআসমিহী শাইয়ুন ফিল আরদি ওয়ালা ফিস সামায়ি ওয়া হুয়াস সামীউল আলীম।",
            meaningBn = "আল্লাহর নামে শুরু করছি, যাঁর নামের বরকতে আসমান ও জমিনের কোনো কিছুই ক্ষতি করতে পারে না; আর তিনি সর্বশ্রোতা, সর্বজ্ঞ।",
            referenceBn = "সুনান আবু দাউদ ৫০৮৮, তিরমিযী ৩৩৮৮ (সকাল ও সন্ধ্যায় ৩ বার)",
            recommendedCount = 3
        ),
        MasnoonDua(
            id = "morning_tasbih",
            category = MasnoonDuaCategory.MORNING_EVENING,
            titleBn = "আল্লাহর প্রশংসা ও পবিত্রতা ঘোষণা",
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            pronunciationBn = "সুবহানাল্লাহি ওয়া বিহামদিহী।",
            meaningBn = "আমি আল্লাহর প্রশংসাসহ তাঁর পবিত্রতা ঘোষণা করছি।",
            referenceBn = "সহীহ মুসলিম ২৬৯২ (সকাল ও সন্ধ্যায় ১০০ বার)",
            recommendedCount = 100
        ),
        MasnoonDua(
            id = "morning_pleased",
            category = MasnoonDuaCategory.MORNING_EVENING,
            titleBn = "ইসলামের ওপর সন্তুষ্টির দোয়া",
            arabic = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            pronunciationBn = "রাদীতু বিল্লাহি রাব্বাও ওয়াবিল ইসলামি দ্বীনাও ওয়াবি মুহাম্মাদিন সাল্লাল্লাহু আলাইহি ওয়াসাল্লাম নাবিয়্যা।",
            meaningBn = "আমি রব হিসেবে আল্লাহর ওপর, দ্বীন হিসেবে ইসলামের ওপর এবং নবী হিসেবে মুহাম্মদ (সা.)-এর ওপর সন্তুষ্ট।",
            referenceBn = "সুনান আবু দাউদ ৫০৭২ (সকাল ও সন্ধ্যায় ৩ বার)",
            recommendedCount = 3
        ),
        MasnoonDua(
            id = "beneficial_knowledge",
            category = MasnoonDuaCategory.MORNING_EVENING,
            titleBn = "উপকারী জ্ঞান ও হালাল রিজিকের দোয়া",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            pronunciationBn = "আল্লাহুম্মা ইন্নী আসআলুকা ইলমান নাফিআও ওয়া রিযকান তায়্যিবাও ওয়া আমালান মুতাকাব্বালা।",
            meaningBn = "হে আল্লাহ! আমি আপনার কাছে উপকারী জ্ঞান, পবিত্র ও হালাল রিজিক এবং কবুলযোগ্য নেক আমল প্রার্থনা করছি।",
            referenceBn = "সুনান ইবনে মাজাহ ৯২৫ (ফজরের পর)",
            recommendedCount = 1
        ),

        // ঘুম ও জাগরণ
        MasnoonDua(
            id = "before_sleep",
            category = MasnoonDuaCategory.SLEEP,
            titleBn = "ঘুমানোর আগে দোয়া",
            arabic = "اللَّهُمَّ بِاسْمِكَ أَمُوتُ وَأَحْيَا",
            pronunciationBn = "আল্লাহুম্মা বিসমিকা আমূতু ওয়া আহইয়া।",
            meaningBn = "হে আল্লাহ! আপনার নামেই আমি মৃত্যুবরণ করি (ঘুমাই) এবং আপনার নামেই জীবিত হই (জাগ্রত হই)।",
            referenceBn = "সহীহ বুখারী ৬৩২৪",
            recommendedCount = 1
        ),
        MasnoonDua(
            id = "after_waking",
            category = MasnoonDuaCategory.SLEEP,
            titleBn = "ঘুম থেকে জেগে ওঠার দোয়া",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            pronunciationBn = "আলহামদু লিল্লাহিল্লাজী আহইয়ানা বা’দা মা আমাতানা ওয়া ইলাইহিন নুশূর।",
            meaningBn = "সমস্ত প্রশংসা সেই আল্লাহর, যিনি আমাদের মৃত্যুর (ঘুমের) পর পুনরায় জীবিত করলেন; আর তাঁর কাছেই আমাদের পুনরুত্থান।",
            referenceBn = "সহীহ বুখারী ৬৩১২",
            recommendedCount = 1
        ),
        MasnoonDua(
            id = "sleep_fatimiyah",
            category = MasnoonDuaCategory.SLEEP,
            titleBn = "ঘুমানোর আগে তাসবীহে ফাতিমী",
            arabic = "سُبْحَانَ اللَّهِ (٣٣) · الْحَمْدُ لِلَّهِ (٣٣) · اللَّهُ أَكْبَرُ (٣٤)",
            pronunciationBn = "সুবহানাল্লাহ ৩৩ বার, আলহামদুলিল্লাহ ৩৩ বার, আল্লাহু আকবার ৩৪ বার।",
            meaningBn = "আল্লাহ পবিত্র (৩৩), সকল প্রশংসা আল্লাহর (৩৩), আল্লাহ সর্বশ্রেষ্ঠ (৩৪)।",
            referenceBn = "সহীহ বুখারী ৩৭০৫, মুসলিম ২৭২৭",
            recommendedCount = 34
        ),

        // খাবার ও পানীয়
        MasnoonDua(
            id = "before_meal",
            category = MasnoonDuaCategory.FOOD,
            titleBn = "খাবার শুরুর দোয়া",
            arabic = "بِسْمِ اللَّهِ",
            pronunciationBn = "বিসমিল্লাহ (ভুলে গেলে: বিসমিল্লাহি ফী আওয়ালিহী ওয়া আখিরিহী)।",
            meaningBn = "আল্লাহর নামে শুরু করছি।",
            referenceBn = "সহীহ বুখারী ৫৩৭৬, আবু দাউদ ৩৭৬৭",
            recommendedCount = 1
        ),
        MasnoonDua(
            id = "after_meal",
            category = MasnoonDuaCategory.FOOD,
            titleBn = "খাবার শেষের দোয়া",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِينَ",
            pronunciationBn = "আলহামদু লিল্লাহিল্লাজী আতআমানা ওয়া সাকানা ওয়া জাআলানা মুসলিমীন।",
            meaningBn = "সকল প্রশংসা আল্লাহর, যিনি আমাদের খাইয়েছেন, পান করিয়েছেন এবং আমাদের মুসলিম করেছেন।",
            referenceBn = "সুনান আবু দাউদ ৩৮৫০, তিরমিযী ৩৪৫৭",
            recommendedCount = 1
        ),

        // সফর
        MasnoonDua(
            id = "leaving_home",
            category = MasnoonDuaCategory.TRAVEL,
            titleBn = "ঘর থেকে বের হওয়ার দোয়া",
            arabic = "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            pronunciationBn = "বিসমিল্লাহি তাওয়াক্কালতু আলাল্লাহি ওয়ালা হাওলা ওয়ালা কুওয়াতা ইল্লা বিল্লাহ।",
            meaningBn = "আল্লাহর নামে, আমি আল্লাহর ওপর ভরসা করলাম। আল্লাহ ছাড়া কোনো উপায় ও শক্তি নেই।",
            referenceBn = "সুনান আবু দাউদ ৫০৯৫, তিরমিযী ৩৪২৬",
            recommendedCount = 1
        ),
        MasnoonDua(
            id = "travel_dua",
            category = MasnoonDuaCategory.TRAVEL,
            titleBn = "যানবাহন ও সফরের দোয়া",
            arabic = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ",
            pronunciationBn = "সুবহানাল্লাজী সাখখারা লানা হাজা ওয়ামা কুন্না লাহু মুকরিনীন ওয়া ইন্না ইলা রাব্বিনা লামুনকালিবুন।",
            meaningBn = "পবিত্র তিনি, যিনি এ বাহনকে আমাদের অধীন করে দিয়েছেন, অথচ আমরা তা করতে সক্ষম ছিলাম না। আর নিশ্চয়ই আমরা আমাদের রবের কাছে ফিরে যাব।",
            referenceBn = "সূরা যুখরুফ ৪৩:১৩-১৪, সহীহ মুসলিম ১৩৪২",
            recommendedCount = 1
        ),

        // মসজিদ ও ওজু
        MasnoonDua(
            id = "enter_mosque",
            category = MasnoonDuaCategory.MOSQUE,
            titleBn = "মসজিদে প্রবেশের দোয়া",
            arabic = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            pronunciationBn = "আল্লাহুম্মাফতাহলী আবওয়াবা রাহমাতিকা।",
            meaningBn = "হে আল্লাহ! আমার জন্য আপনার রহমতের দরজাগুলো খুলে দিন।",
            referenceBn = "সহীহ মুসলিম ৭১৩",
            recommendedCount = 1
        ),
        MasnoonDua(
            id = "exit_mosque",
            category = MasnoonDuaCategory.MOSQUE,
            titleBn = "মসজিদ থেকে বের হওয়ার দোয়া",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            pronunciationBn = "আল্লাহুম্মা ইন্নী আসআলুকা মিন ফাদলিকা।",
            meaningBn = "হে আল্লাহ! আমি আপনার কাছে আপনার অনুগ্রহ প্রার্থনা করছি।",
            referenceBn = "সহীহ মুসলিম ৭১৩",
            recommendedCount = 1
        ),
        MasnoonDua(
            id = "after_wudu",
            category = MasnoonDuaCategory.MOSQUE,
            titleBn = "ওজু শেষের দোয়া",
            arabic = "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
            pronunciationBn = "আশহাদু আল লা ইলাহা ইল্লাল্লাহু ওয়াহদাহু লা শারীকা লাহু ওয়া আশহাদু আন্না মুহাম্মাদান আবদুহু ওয়া রাসূলুহু।",
            meaningBn = "আমি সাক্ষ্য দিচ্ছি যে আল্লাহ ছাড়া কোনো সত্য ইলাহ নেই, তিনি একক, তাঁর কোনো শরীক নেই এবং আমি সাক্ষ্য দিচ্ছি যে মুহাম্মদ (সা.) তাঁর বান্দা ও রাসূল।",
            referenceBn = "সহীহ মুসলিম ২৩৪",
            recommendedCount = 1
        ),

        // বিপদ ও আরোগ্য
        MasnoonDua(
            id = "dua_yunus",
            category = MasnoonDuaCategory.DISTRESS,
            titleBn = "দুঃখ ও বিপদ মুক্তির দোয়া (দোয়ায়ে ইউনুস)",
            arabic = "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            pronunciationBn = "লা ইলাহা ইল্লা আনতা সুবহানাকা ইন্নী কুনতু মিনাজ জালিমীন।",
            meaningBn = "আপনি ছাড়া কোনো উপাস্য নেই, আপনি পবিত্র। নিশ্চয়ই আমি জালিমদের অন্তর্ভুক্ত।",
            referenceBn = "সূরা আম্বিয়া ২১:৮৭, তিরমিযী ৩৫০৫",
            recommendedCount = 3
        ),
        MasnoonDua(
            id = "anxiety_dua",
            category = MasnoonDuaCategory.DISTRESS,
            titleBn = "দুশ্চিন্তা ও ঋণমুক্তির দোয়া",
            arabic = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْبُخْلِ وَالْجُبْنِ، وَضَلَعِ الدَّيْنِ، وَغَلَبَةِ الرِّجَالِ",
            pronunciationBn = "আল্লাহুম্মা ইন্নী আউজুবিকা মিনাল হাম্মি ওয়াল হাযানি, ওয়াল আজযি ওয়াল কাসালি, ওয়াল বুখলি ওয়াল জুবনি, ওয়া দালা’ইদ দাইনি ওয়া গালাবাতির রিজাল।",
            meaningBn = "হে আল্লাহ! আমি আপনার কাছে দুশ্চিন্তা, দুঃখ, অক্ষমতা, অলসতা, কৃপণতা, ভীরুতা, ঋণের বোঝা এবং মানুষের চাপ থেকে আশ্রয় চাই।",
            referenceBn = "সহীহ বুখারী ৬৩৬৯",
            recommendedCount = 1
        ),
        MasnoonDua(
            id = "healing_dua",
            category = MasnoonDuaCategory.DISTRESS,
            titleBn = "রোগমুক্তি ও আরোগ্যের দোয়া",
            arabic = "أَذْهِبِ الْبَاسَ رَبَّ النَّاسِ، اشْفِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا",
            pronunciationBn = "আজহিবিল বা’সা রাব্বান নাস, ইশফি ওয়া আনতাশ শাফী, লা শিফাআ ইল্লা শিফাউকা, শিফাআন লা ইউগাদিরু সাকামা।",
            meaningBn = "হে মানুষের প্রতিপালক! কষ্ট দূর করুন, আরোগ্য দান করুন; আপনিই আরোগ্যদাতা। আপনার আরোগ্য ছাড়া কোনো আরোগ্য নেই—এমন আরোগ্য দিন যা কোনো রোগ বাকি রাখে না।",
            referenceBn = "সহীহ বুখারী ৫৭৪৩",
            recommendedCount = 1
        )
    )

    val QURAN_TOPICS: List<QuranTopic> = listOf(
        QuranTopic(
            id = "sabr",
            titleBn = "ধৈর্য ও সবর",
            subtitleBn = "কঠিন সময়ে আল্লাহর ওপর আস্থা ও দৃঢ়তা",
            refs = listOf(2 to 45, 2 to 153, 2 to 155, 2 to 156, 3 to 200, 16 to 127, 39 to 10, 94 to 5, 94 to 6, 103 to 3)
        ),
        QuranTopic(
            id = "tawbah",
            titleBn = "তাওবা ও ক্ষমা",
            subtitleBn = "গুনাহ মাফ ও আল্লাহর অসীম রহমতের আশা",
            refs = listOf(2 to 222, 3 to 135, 4 to 110, 11 to 3, 20 to 82, 39 to 53, 66 to 8, 71 to 10)
        ),
        QuranTopic(
            id = "rizq",
            titleBn = "রিজিক ও বরকত",
            subtitleBn = "হালাল জীবিকা ও তাকওয়ার প্রতিদান",
            refs = listOf(2 to 172, 7 to 96, 11 to 6, 17 to 30, 51 to 58, 65 to 2, 65 to 3, 67 to 15)
        ),
        QuranTopic(
            id = "dua",
            titleBn = "দোয়া ও মোনাজাত",
            subtitleBn = "আল্লাহর কাছে চাওয়ার শ্রেষ্ঠ আয়াতসমূহ",
            refs = listOf(2 to 186, 2 to 201, 3 to 8, 3 to 193, 7 to 23, 14 to 40, 20 to 114, 25 to 74, 40 to 60)
        ),
        QuranTopic(
            id = "parents",
            titleBn = "পিতামাতা ও পরিবার",
            subtitleBn = "মা-বাবার প্রতি সদ্ব্যবহার ও পারিবারিক শান্তি",
            refs = listOf(2 to 83, 14 to 41, 17 to 23, 17 to 24, 29 to 8, 31 to 14, 46 to 15)
        ),
        QuranTopic(
            id = "jannah",
            titleBn = "জান্নাত ও প্রতিদান",
            subtitleBn = "মুমিনদের চিরস্থায়ী নেয়ামতের সুসংবাদ",
            refs = listOf(2 to 25, 3 to 133, 9 to 72, 13 to 23, 18 to 107, 41 to 30, 43 to 70, 56 to 15, 76 to 12)
        ),
        QuranTopic(
            id = "akhirah",
            titleBn = "আখিরাত ও সতর্কতা",
            subtitleBn = "দুনিয়ার ক্ষণস্থায়িত্ব ও পরকালের প্রস্তুতি",
            refs = listOf(2 to 281, 3 to 185, 21 to 1, 29 to 57, 59 to 18, 99 to 7, 99 to 8, 102 to 1)
        ),
        QuranTopic(
            id = "salah",
            titleBn = "নামাজ ও যিকির",
            subtitleBn = "অন্তরের প্রশান্তি ও আল্লাহর স্মরণ",
            refs = listOf(2 to 43, 2 to 152, 13 to 28, 17 to 78, 20 to 14, 29 to 45, 33 to 41, 62 to 9)
        ),
        QuranTopic(
            id = "charity",
            titleBn = "দান ও সাদাকাহ",
            subtitleBn = "অন্যের পাশে দাঁড়ানো ও সম্পদের পবিত্রতা",
            refs = listOf(2 to 177, 2 to 261, 2 to 274, 3 to 92, 9 to 103, 57 to 18, 63 to 10)
        ),
        QuranTopic(
            id = "comfort",
            titleBn = "শান্তি ও সান্ত্বনা",
            subtitleBn = "হতাশা ও ভয় দূর করার আশ্বাসের বাণী",
            refs = listOf(2 to 286, 9 to 40, 16 to 97, 28 to 7, 48 to 4, 93 to 3, 93 to 5, 94 to 1)
        )
    )

    val JUMMA_CHECKLIST: List<JummaItem> = listOf(
        JummaItem(
            id = "kahf",
            titleBn = "সূরা আল-কাহফ তিলাওয়াত",
            detailBn = "বৃহস্পতিবার সূর্যাস্ত থেকে শুক্রবার সূর্যাস্তের মধ্যে সূরা কাহফ পড়লে আগামী জুমা পর্যন্ত নূর আলোকিত হবে।",
            referenceBn = "মুসতাদরাক হাকিম ২/৩৯৯ (সহীহ)",
            openSurah = 18,
            openAyah = 1
        ),
        JummaItem(
            id = "ghusl",
            titleBn = "গোসল করা ও পবিত্রতা অর্জন",
            detailBn = "জুমার দিন গোসল করা, মিসওয়াক করা এবং ভালোভাবে পরিচ্ছন্ন হওয়া সুন্নাহ।",
            referenceBn = "সহীহ বুখারী ৮৭৭, ৮৮০"
        ),
        JummaItem(
            id = "attire",
            titleBn = "পরিচ্ছন্ন পোশাক ও সুগন্ধি ব্যবহার",
            detailBn = "সম্ভব হলে উত্তম ও পরিষ্কার পোশাক পরিধান করুন এবং পুরুষরা সুগন্ধি (আতর) ব্যবহার করুন।",
            referenceBn = "সহীহ বুখারী ৮৮৩, আবু দাউদ ৩৪৩"
        ),
        JummaItem(
            id = "early_mosque",
            titleBn = "আগে আগে মসজিদে উপস্থিত হওয়া",
            detailBn = "আগে আগে মসজিদে গিয়ে খুতবা মনোযোগ দিয়ে শোনা ও সামনের কাতারে বসার চেষ্টা করুন।",
            referenceBn = "সহীহ বুখারী ৮৮১"
        ),
        JummaItem(
            id = "durood",
            titleBn = "বেশি বেশি দরূদ শরীফ পাঠ",
            detailBn = "নবী করীম (সা.)-এর ওপর জুমার দিনে ও রাতে অধিক পরিমাণে দরূদ পাঠ করুন।",
            referenceBn = "সুনান আবু দাউদ ১০৪৭"
        ),
        JummaItem(
            id = "friday_dua",
            titleBn = "আসরের পর দোয়া কবুলের মুহূর্তে দোয়া",
            detailBn = "শুক্রবারের শেষ সময়ে (বিশেষ করে আসর থেকে মাগরিবের আগে) বেশি বেশি দোয়া ও ইস্তিগফার করুন।",
            referenceBn = "সহীহ বুখারী ৯৩৫, আবু দাউদ ১০৪৮"
        )
    )
}
