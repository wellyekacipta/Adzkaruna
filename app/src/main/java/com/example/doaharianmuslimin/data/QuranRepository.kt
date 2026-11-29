package com.example.doaharianmuslimin.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.doaharianmuslimin.data.model.MushafLine
import com.example.doaharianmuslimin.data.model.MushafPageData
import com.example.doaharianmuslimin.data.model.MushafWord
import com.example.doaharianmuslimin.data.model.QcfVerse
import com.example.doaharianmuslimin.data.model.QuranAyat
import com.example.doaharianmuslimin.data.model.QuranSurah
import com.example.doaharianmuslimin.data.model.SurahLine
import com.example.doaharianmuslimin.util.QcfFontManager
import com.example.doaharianmuslimin.util.TajweedHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

object QuranRepository {

    // In-memory cache for loaded surahs
    private val surahCache = mutableMapOf<Int, QuranSurah>()

    // Complete catalog of all 114 Surahs in Al-Qur'an
    val allSurahMeta: List<QuranSurah> = listOf(
        QuranSurah(1, "Al-Fatihah", "الفاتحة", "Pembukaan", 7, "Makkiyah", emptyList()),
        QuranSurah(2, "Al-Baqarah", "البقرة", "Sapi Betina", 286, "Madaniyyah", emptyList()),
        QuranSurah(3, "Ali 'Imran", "آل عمران", "Keluarga Imran", 200, "Madaniyyah", emptyList()),
        QuranSurah(4, "An-Nisa'", "النساء", "Wanita", 176, "Madaniyyah", emptyList()),
        QuranSurah(5, "Al-Ma'idah", "المائدة", "Hidangan", 120, "Madaniyyah", emptyList()),
        QuranSurah(6, "Al-An'am", "الأنعام", "Binatang Ternak", 165, "Makkiyah", emptyList()),
        QuranSurah(7, "Al-A'raf", "الأعراف", "Tempat Tertinggi", 206, "Makkiyah", emptyList()),
        QuranSurah(8, "Al-Anfal", "الأنفال", "Rampasan Perang", 75, "Madaniyyah", emptyList()),
        QuranSurah(9, "At-Taubah", "التوبة", "Pengampunan", 129, "Madaniyyah", emptyList()),
        QuranSurah(10, "Yunus", "يونس", "Nabi Yunus", 109, "Makkiyah", emptyList()),
        QuranSurah(11, "Hud", "هود", "Nabi Hud", 123, "Makkiyah", emptyList()),
        QuranSurah(12, "Yusuf", "يوسف", "Nabi Yusuf", 111, "Makkiyah", emptyList()),
        QuranSurah(13, "Ar-Ra'd", "الرعد", "Guruh", 43, "Madaniyyah", emptyList()),
        QuranSurah(14, "Ibrahim", "إبراهيم", "Nabi Ibrahim", 52, "Makkiyah", emptyList()),
        QuranSurah(15, "Al-Hijr", "الحجر", "Gunung Al-Hijr", 99, "Makkiyah", emptyList()),
        QuranSurah(16, "An-Nahl", "النحل", "Lebah", 128, "Makkiyah", emptyList()),
        QuranSurah(17, "Al-Isra'", "الإسراء", "Memperjalankan Malam", 111, "Makkiyah", emptyList()),
        QuranSurah(18, "Al-Kahf", "الكهف", "Gua", 110, "Makkiyah", emptyList()),
        QuranSurah(19, "Maryam", "مريم", "Maryam", 98, "Makkiyah", emptyList()),
        QuranSurah(20, "Taha", "طه", "Thaahaa", 135, "Makkiyah", emptyList()),
        QuranSurah(21, "Al-Anbiya'", "الأنبياء", "Nabi-Nabi", 112, "Makkiyah", emptyList()),
        QuranSurah(22, "Al-Hajj", "الحج", "Haji", 78, "Madaniyyah", emptyList()),
        QuranSurah(23, "Al-Mu'minun", "المؤمنون", "Orang Mukmin", 118, "Makkiyah", emptyList()),
        QuranSurah(24, "An-Nur", "النور", "Cahaya", 64, "Madaniyyah", emptyList()),
        QuranSurah(25, "Al-Furqan", "الفرقان", "Pembeda", 77, "Makkiyah", emptyList()),
        QuranSurah(26, "Asy-Syu'ara'", "الشعراء", "Para Penyair", 227, "Makkiyah", emptyList()),
        QuranSurah(27, "An-Naml", "النمل", "Semut", 93, "Makkiyah", emptyList()),
        QuranSurah(28, "Al-Qasas", "القصص", "Kisah-Kisah", 88, "Makkiyah", emptyList()),
        QuranSurah(29, "Al-'Ankabut", "العنكبوت", "Laba-Laba", 69, "Makkiyah", emptyList()),
        QuranSurah(30, "Ar-Rum", "الروم", "Bangsa Romawi", 60, "Makkiyah", emptyList()),
        QuranSurah(31, "Luqman", "لقمان", "Keluarga Luqman", 34, "Makkiyah", emptyList()),
        QuranSurah(32, "As-Sajdah", "السجدة", "Sujud", 30, "Makkiyah", emptyList()),
        QuranSurah(33, "Al-Ahzab", "الأحزاب", "Golongan Bersekutu", 73, "Madaniyyah", emptyList()),
        QuranSurah(34, "Saba'", "سبأ", "Kaum Saba'", 54, "Makkiyah", emptyList()),
        QuranSurah(35, "Fatir", "فاطر", "Pencipta", 45, "Makkiyah", emptyList()),
        QuranSurah(36, "Yasin", "يس", "Yaasiin", 83, "Makkiyah", emptyList()),
        QuranSurah(37, "As-Saffat", "الصافات", "Barisan-Barisan", 182, "Makkiyah", emptyList()),
        QuranSurah(38, "Sad", "ص", "Shaad", 88, "Makkiyah", emptyList()),
        QuranSurah(39, "Az-Zumar", "الزمر", "Rombongan", 75, "Makkiyah", emptyList()),
        QuranSurah(40, "Ghafir", "غافر", "Maha Pengampun", 85, "Makkiyah", emptyList()),
        QuranSurah(41, "Fussilat", "فصلت", "Yang Dijelaskan", 54, "Makkiyah", emptyList()),
        QuranSurah(42, "Asy-Syura", "الشورى", "Musyawarah", 53, "Makkiyah", emptyList()),
        QuranSurah(43, "Az-Zukhruf", "الزخرف", "Perhiasan", 89, "Makkiyah", emptyList()),
        QuranSurah(44, "Ad-Dukhan", "الدخان", "Kabut", 59, "Makkiyah", emptyList()),
        QuranSurah(45, "Al-Jasiyah", "الجاثية", "Berlutut", 37, "Makkiyah", emptyList()),
        QuranSurah(46, "Al-Ahqaf", "الأحقاف", "Bukit Pasir", 35, "Makkiyah", emptyList()),
        QuranSurah(47, "Muhammad", "محمد", "Nabi Muhammad", 38, "Madaniyyah", emptyList()),
        QuranSurah(48, "Al-Fath", "الفتح", "Kemenangan", 29, "Madaniyyah", emptyList()),
        QuranSurah(49, "Al-Hujurat", "الحجرات", "Kamar-Kamar", 18, "Madaniyyah", emptyList()),
        QuranSurah(50, "Qaf", "ق", "Qaaf", 45, "Makkiyah", emptyList()),
        QuranSurah(51, "Az-Zariyat", "الذاريات", "Angin Menerbangkan", 60, "Makkiyah", emptyList()),
        QuranSurah(52, "At-Tur", "الطور", "Bukit Thur", 49, "Makkiyah", emptyList()),
        QuranSurah(53, "An-Najm", "النجم", "Bintang", 62, "Makkiyah", emptyList()),
        QuranSurah(54, "Al-Qamar", "القمر", "Bulan", 55, "Makkiyah", emptyList()),
        QuranSurah(55, "Ar-Rahman", "الرحمن", "Maha Pemurah", 78, "Madaniyyah", emptyList()),
        QuranSurah(56, "Al-Waqi'ah", "الواقعة", "Hari Kiamat", 96, "Makkiyah", emptyList()),
        QuranSurah(57, "Al-Hadid", "الحديد", "Besi", 29, "Madaniyyah", emptyList()),
        QuranSurah(58, "Al-Mujadilah", "المجادلة", "Wanita Menggugat", 22, "Madaniyyah", emptyList()),
        QuranSurah(59, "Al-Hasyr", "الحشر", "Pengusiran", 24, "Madaniyyah", emptyList()),
        QuranSurah(60, "Al-Mumtahanah", "الممتحنة", "Wanita Diuji", 13, "Madaniyyah", emptyList()),
        QuranSurah(61, "As-Saff", "الصف", "Barisan", 14, "Madaniyyah", emptyList()),
        QuranSurah(62, "Al-Jumu'ah", "الجمعة", "Hari Jum'at", 11, "Madaniyyah", emptyList()),
        QuranSurah(63, "Al-Munafiqun", "المنافقون", "Orang Munafik", 11, "Madaniyyah", emptyList()),
        QuranSurah(64, "At-Tagabun", "التغابن", "Hari Kerugian & Keuntungan", 18, "Madaniyyah", emptyList()),
        QuranSurah(65, "At-Talaq", "الطلاق", "Perceraian", 12, "Madaniyyah", emptyList()),
        QuranSurah(66, "At-Tahrim", "التحريم", "Mengharamkan", 12, "Madaniyyah", emptyList()),
        QuranSurah(67, "Al-Mulk", "الملك", "Kerajaan", 30, "Makkiyah", emptyList()),
        QuranSurah(68, "Al-Qalam", "القلم", "Pena", 52, "Makkiyah", emptyList()),
        QuranSurah(69, "Al-Haqqah", "الحاقة", "Hari Kiamat Pasti", 52, "Makkiyah", emptyList()),
        QuranSurah(70, "Al-Ma'arij", "المعارج", "Tempat-Tempat Naik", 44, "Makkiyah", emptyList()),
        QuranSurah(71, "Nuh", "نوح", "Nabi Nuh", 28, "Makkiyah", emptyList()),
        QuranSurah(72, "Al-Jinn", "الجن", "Bangsa Jin", 28, "Makkiyah", emptyList()),
        QuranSurah(73, "Al-Muzzammil", "المزمل", "Orang Berselimut", 20, "Makkiyah", emptyList()),
        QuranSurah(74, "Al-Muddassir", "المدثر", "Orang Berkemul", 56, "Makkiyah", emptyList()),
        QuranSurah(75, "Al-Qiyamah", "القيامة", "Hari Kiamat", 40, "Makkiyah", emptyList()),
        QuranSurah(76, "Al-Insan", "الإنسان", "Manusia", 31, "Madaniyyah", emptyList()),
        QuranSurah(77, "Al-Mursalat", "المرسلات", "Malaikat-Malaikat Diutus", 50, "Makkiyah", emptyList()),
        QuranSurah(78, "An-Naba'", "النبأ", "Berita Besar", 40, "Makkiyah", emptyList()),
        QuranSurah(79, "An-Nazi'at", "النازعات", "Malaikat Mencabut", 46, "Makkiyah", emptyList()),
        QuranSurah(80, "'Abasa", "عبس", "Bermuka Masam", 42, "Makkiyah", emptyList()),
        QuranSurah(81, "At-Takwir", "التكوير", "Menggulung Matahari", 29, "Makkiyah", emptyList()),
        QuranSurah(82, "Al-Infitar", "الانفطار", "Terbelah", 19, "Makkiyah", emptyList()),
        QuranSurah(83, "Al-Mutaffifin", "المطففين", "Orang-Orang Curang", 36, "Makkiyah", emptyList()),
        QuranSurah(84, "Al-Insyiqaq", "الانشقاق", "Terbelah", 25, "Makkiyah", emptyList()),
        QuranSurah(85, "Al-Buruj", "البروج", "Gugusan Bintang", 22, "Makkiyah", emptyList()),
        QuranSurah(86, "At-Tariq", "الطارق", "Bintang Pagi", 17, "Makkiyah", emptyList()),
        QuranSurah(87, "Al-A'la", "الأعلى", "Maha Tinggi", 19, "Makkiyah", emptyList()),
        QuranSurah(88, "Al-Gasyiyah", "الغاشية", "Hari Pembalasan", 26, "Makkiyah", emptyList()),
        QuranSurah(89, "Al-Fajr", "الفجر", "Waktu Fajar", 30, "Makkiyah", emptyList()),
        QuranSurah(90, "Al-Balad", "البلد", "Negeri", 20, "Makkiyah", emptyList()),
        QuranSurah(91, "Asy-Syams", "الشمس", "Matahari", 15, "Makkiyah", emptyList()),
        QuranSurah(92, "Al-Lail", "الليل", "Malam", 21, "Makkiyah", emptyList()),
        QuranSurah(93, "Ad-Duha", "الضحى", "Waktu Dhuha", 11, "Makkiyah", emptyList()),
        QuranSurah(94, "Al-Insyirah", "الشرح", "Kelapangan Dada", 8, "Makkiyah", emptyList()),
        QuranSurah(95, "At-Tin", "التين", "Buah Tin", 8, "Makkiyah", emptyList()),
        QuranSurah(96, "Al-'Alaq", "العلق", "Segumpal Darah", 19, "Makkiyah", emptyList()),
        QuranSurah(97, "Al-Qadr", "القدر", "Malam Kemuliaan", 5, "Makkiyah", emptyList()),
        QuranSurah(98, "Al-Bayyinah", "البينة", "Bukti yang Nyata", 8, "Madaniyyah", emptyList()),
        QuranSurah(99, "Az-Zalzalah", "الزلزلة", "Guncangan Dahsyat", 8, "Madaniyyah", emptyList()),
        QuranSurah(100, "Al-'Adiyat", "العاديات", "Kuda Perang", 11, "Makkiyah", emptyList()),
        QuranSurah(101, "Al-Qari'ah", "القارعة", "Hari Kiamat", 11, "Makkiyah", emptyList()),
        QuranSurah(102, "At-Takasur", "التكاثر", "Bermegah-Megahan", 8, "Makkiyah", emptyList()),
        QuranSurah(103, "Al-'Asr", "العصر", "Demi Masa", 3, "Makkiyah", emptyList()),
        QuranSurah(104, "Al-Humazah", "الهمزة", "Pengumpat", 9, "Makkiyah", emptyList()),
        QuranSurah(105, "Al-Fil", "الفيل", "Pasukan Gajah", 5, "Makkiyah", emptyList()),
        QuranSurah(106, "Quraisy", "قريش", "Suku Quraisy", 4, "Makkiyah", emptyList()),
        QuranSurah(107, "Al-Ma'un", "الماعون", "Bantuan Bermanfaat", 7, "Makkiyah", emptyList()),
        QuranSurah(108, "Al-Kausar", "الكوثر", "Nikmat Berlimpah", 3, "Makkiyah", emptyList()),
        QuranSurah(109, "Al-Kafirun", "الكافرون", "Orang-Orang Kafir", 6, "Makkiyah", emptyList()),
        QuranSurah(110, "An-Nasr", "النصر", "Pertolongan Allah", 3, "Madaniyyah", emptyList()),
        QuranSurah(111, "Al-Lahab", "اللهب", "Gejolak Api", 5, "Makkiyah", emptyList()),
        QuranSurah(112, "Al-Ikhlas", "الإخلاص", "Kemurnian Keesaan Allah", 4, "Makkiyah", emptyList()),
        QuranSurah(113, "Al-Falaq", "الفلق", "Waktu Fajar", 5, "Madaniyyah", emptyList()),
        QuranSurah(114, "An-Nas", "الناس", "Umat Manusia", 6, "Madaniyyah", emptyList())
    )

    // Pre-bundled offline popular surahs
    val bundledSurahs: Map<Int, QuranSurah> = mapOf(
        1 to QuranSurah(
            number = 1,
            name = "Al-Fatihah",
            arabicName = "الفاتحة",
            englishMeaning = "Pembukaan",
            totalAyat = 7,
            revelation = "Makkiyah",
            ayats = listOf(
                QuranAyat(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "Bismillaahir-rahmaanir-rahiim.", "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang."),
                QuranAyat(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "Al-hamdu lillaahi rabbil-'aalamiin.", "Segala puji bagi Allah, Tuhan seluruh alam."),
                QuranAyat(3, "الرَّحْمَٰنِ الرَّحِيمِ", "Ar-rahmaanir-rahiim.", "Yang Maha Pengasih, Maha Penyayang."),
                QuranAyat(4, "مَالِكِ يَوْمِ الدِّينِ", "Maaliki yaumid-diin.", "Pemilik hari pembalasan."),
                QuranAyat(5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "Iyyaaka na'budu wa iyyaaka nasta'iin.", "Hanya kepada Engkaulah kami menyembah dan hanya kepada Engkaulah kami memohon pertolongan."),
                QuranAyat(6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Ihdinash-shiraathal-mustaqiim.", "Tunjukilah kami jalan yang lurus,"),
                QuranAyat(7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "Shiraathal-ladziina an'amta 'alaihim ghairil-maghdhuubi 'alaihim wa ladh-dhaalliin.", "(yaitu) jalan orang-orang yang telah Engkau beri nikmat kepadanya; bukan (jalan) mereka yang dimurkai, dan bukan (pula jalan) mereka yang sesat.")
            )
        ),
        18 to QuranSurah(
            number = 18,
            name = "Al-Kahf",
            arabicName = "الكهف",
            englishMeaning = "Gua (Pelindung Fitnah Dajjal)",
            totalAyat = 110,
            revelation = "Makkiyah",
            ayats = listOf(
                QuranAyat(1, "الْحَمْدُ لِلَّهِ الَّذِي أَنزَلَ عَلَىٰ عَبْدِهِ الْكِتَابَ وَلَمْ يَجْعَل لَّهُ عِوَجًا", "Alhamdu lillaahil-ladzii anzala 'alaa 'abdihil-kitaaba wa lam yaj'al lahuu 'iwajaa.", "Segala puji bagi Allah yang telah menurunkan Kitab (Al-Qur'an) kepada hamba-Nya dan Dia tidak menjadikannya bengkok,"),
                QuranAyat(2, "قَيِّمًا لِّيُنذِرَ بَأْسًا شَدِيدًا مِّن لَّدُنْهُ وَيُبَشِّرَ الْمُؤْمِنِينَ الَّذِينَ يَعْمَلُونَ الصَّالِحَاتِ أَنَّ لَهُمْ أَجْرًا حَسَنًا", "Qayyimal liyundzira ba'san syadiidam mil ladunhu wa yubasysyiral-mu'miniinal-ladziina ya'maluunash-shaalihaati anna lahum ajran hasanaa.", "sebagai bimbingan yang lurus, untuk memperingatkan akan siksaan yang sangat pedih dari sisi-Nya dan memberikan kabar gembira kepada orang-orang mukmin yang mengerjakan kebajikan bahwa mereka akan mendapat balasan yang baik,"),
                QuranAyat(3, "مَّاكِثِينَ فِيهِ أَبَدًا", "Maakitsiina fiihi abadaa.", "mereka kekal di dalamnya untuk selama-lamanya,"),
                QuranAyat(4, "وَيُنذِرَ الَّذِينَ قَالُوا اتَّخَذَ اللَّهُ وَلَدًا", "Wa yundziral-ladziina qaalut-takhadzallaahu waladaa.", "dan untuk memperingatkan kepada orang yang berkata, 'Allah mengangkat seorang anak.'"),
                QuranAyat(5, "مَّا لَهُم بِهِ مِنْ عِلْمٍ وَلَا لِآبَائِهِمْ كَبُرَتْ كَلِمَةً تَخْرُجُ مِنْ أَفْوَاهِهِمْ إِن يَقُولُونَ إِلَّا كَذِبًا", "Maa lahum bihii min 'ilmiw wa laa li-aabaa-ihim, kaburat kalimatan takhruju min afwaahihim, iy yaquuluuna illaa kadzibaa.", "Mereka sama sekali tidak mempunyai pengetahuan tentang hal itu, begitu pula nenek moyang mereka. Alangkah besarnya perkataan bohong yang keluar dari mulut mereka."),
                QuranAyat(10, "إِذْ أَوَى الْفِتْيَةُ إِلَى الْكَهْفِ فَقَالُوا رَبَّنَا آتِنَا مِن لَّدُنكَ رَحْمَةً وَهَيِّئْ لَنَا مِنْ أَمْرِنَا رَشَدًا", "Idz awal-fityatu ilal-kahfi fa qaaluu rabbanaa aatinaa mil ladunka rahmatan wa hayyi' lanaa min amrinaa rasyadaa.", "(Ingatlah) tatkala para pemuda itu mencari tempat berlindung ke dalam gua, lalu mereka berdoa: 'Wahai Tuhan kami, berikanlah rahmat kepada kami dari sisi-Mu dan sempurnakanlah petunjuk bagi kami dalam urusan kami.'")
            )
        ),
        36 to QuranSurah(
            number = 36,
            name = "Yasin",
            arabicName = "يس",
            englishMeaning = "Yaasiin (Jantung Al-Qur'an)",
            totalAyat = 83,
            revelation = "Makkiyah",
            ayats = listOf(
                QuranAyat(1, "يس", "Yaa-Siiin.", "Ya Sin."),
                QuranAyat(2, "وَالْقُرْآنِ الْحَكِيمِ", "Wal-qur-aanil-hakiim.", "Demi Al-Qur'an yang penuh hikmah,"),
                QuranAyat(3, "إِنَّكَ لَمِنَ الْمُرْسَلِينَ", "Innaka laminal-mursaliin.", "sungguh, engkau (Muhammad) adalah salah seorang dari rasul-rasul,"),
                QuranAyat(4, "عَلَىٰ صِرَاطٍ مُّسْتَقِيمٍ", "'Alaa shiraathim mustaqiim.", "(yang berada) di atas jalan yang lurus,"),
                QuranAyat(5, "تَنزِيلَ الْعَزِيزِ الرَّحِيمِ", "Tanziilal-'aziizir-rahiim.", "(sebagai wahyu) yang diturunkan oleh (Allah) Yang Maha Perkasa, Maha Penyayang,")
            )
        ),
        67 to QuranSurah(
            number = 67,
            name = "Al-Mulk",
            arabicName = "الملك",
            englishMeaning = "Kerajaan (Penyelamat Siksa Kubur)",
            totalAyat = 30,
            revelation = "Makkiyah",
            ayats = listOf(
                QuranAyat(1, "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ", "Tabaarakal-ladzii biyadihil-mulku wa huwa 'alaa kulli syai-in qadiir.", "Maha Suci Allah yang di tangan-Nya lah segala kerajaan, dan Dia Maha Kuasa atas segala sesuatu,"),
                QuranAyat(2, "الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا وَهُوَ الْعَزِيزُ الْغَفُورُ", "Alladzii khalaqal-mauta wal-hayaata liyabluwakum ayyukum ahsanu 'amalan wa huwal-'aziizul-ghafuur.", "Yang menciptakan mati dan hidup, untuk menguji kamu, siapa di antara kamu yang lebih baik amalnya. Dan Dia Maha Perkasa, Maha Pengampun,"),
                QuranAyat(3, "الَّذِي خَلَقَ سَبْعَ سَمَاوَاتٍ طِبَاقًا مَّا تَرَىٰ فِي خَلْقِ الرَّحْمَٰنِ مِن تَفَاوُتٍ", "Alladzii khalaqa sab'a samaawaatin thibaaqan maa taraa fii khalqir-rahmaani min tafaawut.", "Yang menciptakan tujuh langit berlapis-lapis. Kamu sekali-kali tidak melihat pada ciptaan Tuhan Yang Maha Pemurah sesuatu yang tidak seimbang.")
            )
        ),
        108 to QuranSurah(
            number = 108,
            name = "Al-Kausar",
            arabicName = "الكوثر",
            englishMeaning = "Nikmat Berlimpah",
            totalAyat = 3,
            revelation = "Makkiyah",
            ayats = listOf(
                QuranAyat(1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "Innaa a'thainaakal-kautsar.", "Sungguh, Kami telah memberimu (Muhammad) nikmat yang banyak."),
                QuranAyat(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "Fashalli lirabbika wanhar.", "Maka laksanakanlah salat karena Tuhanmu, dan berkurbanlah."),
                QuranAyat(3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "Inna syaani-aka huwal-abtar.", "Sungguh, orang-orang yang membencimu dialah yang terputus (dari rahmat Allah).")
            )
        ),
        112 to QuranSurah(
            number = 112,
            name = "Al-Ikhlas",
            arabicName = "الإخلاص",
            englishMeaning = "Kemurnian Keesaan Allah",
            totalAyat = 4,
            revelation = "Makkiyah",
            ayats = listOf(
                QuranAyat(1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Qul huwallaahu ahad.", "Katakanlah (Muhammad): Dialah Allah, Yang Maha Esa."),
                QuranAyat(2, "اللَّهُ الصَّمَدُ", "Allaahush-shamad.", "Allah tempat meminta segala sesuatu."),
                QuranAyat(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "Lam yalid wa lam yuulad.", "(Allah) tidak beranak dan tidak pula diperanakkan,"),
                QuranAyat(4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Wa lam yakun lahuu kufuwan ahad.", "dan tidak ada sesuatu yang setara dengan Dia.")
            )
        ),
        113 to QuranSurah(
            number = 113,
            name = "Al-Falaq",
            arabicName = "الفلق",
            englishMeaning = "Waktu Subuh",
            totalAyat = 5,
            revelation = "Madaniyyah",
            ayats = listOf(
                QuranAyat(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Qul a'uudzu birabbil-falaq.", "Katakanlah, 'Aku berlindung kepada Tuhan yang menguasai subuh (fajar),'"),
                QuranAyat(2, "مِن شَرِّ مَا خَلَقَ", "Min syarri maa khalaq.", "dari kejahatan (makhluk yang) Dia ciptakan,"),
                QuranAyat(3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "Wa min syarri ghaasiqin idzaa waqab.", "dan dari kejahatan malam apabila telah gelap gulita,"),
                QuranAyat(4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "Wa min syarrin-naffaatsaati fil-'uqad.", "dan dari kejahatan (perempuan-perempuan) penyihir yang meniup pada buhul-buhul (talinya),"),
                QuranAyat(5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "Wa min syarri haasidin idzaa hasad.", "dan dari kejahatan orang yang dengki apabila dia dengki.")
            )
        ),
        114 to QuranSurah(
            number = 114,
            name = "An-Nas",
            arabicName = "الناس",
            englishMeaning = "Umat Manusia",
            totalAyat = 6,
            revelation = "Madaniyyah",
            ayats = listOf(
                QuranAyat(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Qul a'uudzu birabbin-naas.", "Katakanlah, 'Aku berlindung kepada Tuhannya manusia,'"),
                QuranAyat(2, "مَلِكِ النَّاسِ", "Malikin-naas.", "Raja manusia,"),
                QuranAyat(3, "إِلَٰهِ النَّاسِ", "Ilaahin-naas.", "sembahan manusia,"),
                QuranAyat(4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "Min syarril-waswaasil-khannaas.", "dari kejahatan (bisikan) setan yang bersembunyi,"),
                QuranAyat(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Alladzii yuwaswisu fii shuduurin-naas.", "yang membisikkan (kejahatan) ke dalam dada manusia,"),
                QuranAyat(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "Minal-jinnati wan-naas.", "dari (golongan) jin dan manusia.")
            )
        )
    )

    init {
        // Pre-fill cache with bundled surahs
        bundledSurahs.forEach { (number, surah) ->
            surahCache[number] = surah.copy(
                ayats = surah.ayats.map { it.copy(surahNumber = number) }
            )
        }
    }

    /**
     * Retrieve or fetch Surah details (Ayats, Latin, Kemenag Indonesian Translation)
     * Automatically loads and caches on IO thread.
     */
    suspend fun getSurahDetail(surahNumber: Int): QuranSurah? {
        // 1. Check in-memory cache
        val cached = surahCache[surahNumber]
        if (cached != null && cached.ayats.isNotEmpty()) {
            return cached
        }

        // 2. Fetch asynchronously from public equran API
        return withContext(Dispatchers.IO) {
            try {
                val url = URL("https://equran.id/api/v2/surat/$surahNumber")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 6000
                connection.readTimeout = 6000

                if (connection.responseCode == 200) {
                    val responseStr = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(responseStr)
                    val data = json.getJSONObject("data")

                    val number = data.getInt("nomor")
                    val name = data.getString("namaLatin")
                    val arabicName = data.getString("nama")
                    val meaning = data.getString("arti")
                    val totalAyat = data.getInt("jumlahAyat")
                    val revelation = if (data.getString("tempatTurun").equals("Mekah", ignoreCase = true)) "Makkiyah" else "Madaniyyah"

                    val ayatsList = mutableListOf<QuranAyat>()
                    val ayatsArray = data.getJSONArray("ayat")
                    for (i in 0 until ayatsArray.length()) {
                        val item = ayatsArray.getJSONObject(i)
                        val audioObj = item.optJSONObject("audio")
                        val audioUrl = audioObj?.optString("05", "")
                            ?: audioObj?.optString("01", "")
                            ?: ""

                        ayatsList.add(
                            QuranAyat(
                                number = item.getInt("nomorAyat"),
                                arabic = item.getString("teksArab"),
                                latin = item.optString("teksLatin", ""),
                                translation = item.getString("teksIndonesia"),
                                audioUrl = audioUrl,
                                surahNumber = number
                            )
                        )
                    }

                    val surah = QuranSurah(
                        number = number,
                        name = name,
                        arabicName = arabicName,
                        englishMeaning = meaning,
                        totalAyat = totalAyat,
                        revelation = revelation,
                        ayats = ayatsList
                    )

                    // Enrich with official Mushaf Al Madinah V2 Tajweed from Quran.com API v4
                    try {
                        val tajweedMap = getSurahTajweedMap(number)
                        val uthmaniMap = getSurahUthmaniMap(number)
                        if (tajweedMap.isNotEmpty() || uthmaniMap.isNotEmpty()) {
                            val enrichedAyats = ayatsList.map { ayat ->
                                ayat.copy(
                                    arabic = uthmaniMap[ayat.number] ?: ayat.arabic,
                                    arabicTajweed = tajweedMap[ayat.number] ?: ""
                                )
                            }
                            val enrichedSurah = surah.copy(ayats = enrichedAyats)
                            surahCache[number] = enrichedSurah
                            return@withContext enrichedSurah
                        }
                    } catch (_: Exception) {}

                    // Cache for instantaneous re-opening
                    surahCache[number] = surah
                    surah
                } else {
                    // Fallback to meta if network fails
                    allSurahMeta.find { it.number == surahNumber }
                }
            } catch (e: Exception) {
                // If offline and bundled exists, return it, else fallback
                bundledSurahs[surahNumber] ?: allSurahMeta.find { it.number == surahNumber }
            }
        }
    }

    // In-memory cache for loaded Tafsir Kemenag RI
    private val tafsirCache = mutableMapOf<Int, Map<Int, String>>()

    /**
     * Fetch complete Tafsir Kemenag RI for a specific surah and ayat
     */
    suspend fun getTafsir(surahNumber: Int, ayatNumber: Int): String {
        // 1. Check in-memory cache
        val cachedMap = tafsirCache[surahNumber]
        if (cachedMap != null && cachedMap.containsKey(ayatNumber)) {
            return cachedMap[ayatNumber] ?: "Tafsir Kemenag tidak ditemukan."
        }

        // 2. Fetch from Kemenag API asynchronously
        return withContext(Dispatchers.IO) {
            try {
                val url = URL("https://equran.id/api/v2/tafsir/$surahNumber")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 7000
                connection.readTimeout = 7000

                if (connection.responseCode == 200) {
                    val responseStr = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(responseStr)
                    val data = json.getJSONObject("data")
                    val tafsirArray = data.getJSONArray("tafsir")

                    val map = mutableMapOf<Int, String>()
                    for (i in 0 until tafsirArray.length()) {
                        val tObj = tafsirArray.getJSONObject(i)
                        map[tObj.getInt("ayat")] = tObj.getString("teks")
                    }
                    tafsirCache[surahNumber] = map
                    return@withContext map[ayatNumber] ?: "Tafsir ayat ini sedang dalam penyusunan Kemenag RI."
                }
            } catch (_: Exception) {}

            "Tafsir resmi Kementerian Agama RI (Kemenag) memerlukan koneksi internet untuk unduhan pertama. Silakan periksa koneksi internet Anda."
        }
    }

    // Mapping 114 Surah to Starting Page (Standard 604 Pages Mushaf)
    val surahStartPages: IntArray = intArrayOf(
        1, 2, 50, 77, 106, 128, 151, 177, 187, 208, 221, 235, 249, 255, 262, 267, 282, 293, 305, 312,
        322, 332, 342, 350, 359, 367, 377, 385, 396, 404, 411, 415, 418, 428, 434, 440, 446, 453, 458, 467,
        477, 483, 489, 496, 499, 502, 507, 511, 515, 518, 520, 523, 526, 528, 531, 534, 537, 542, 545, 549,
        551, 553, 554, 556, 558, 560, 562, 564, 566, 568, 570, 572, 574, 575, 577, 578, 580, 582, 583, 585,
        586, 587, 587, 589, 590, 591, 591, 592, 593, 594, 595, 595, 596, 596, 597, 597, 598, 598, 599, 599,
        600, 600, 601, 601, 601, 602, 602, 602, 603, 603, 603, 604, 604, 604
    )

    /**
     * Determines which Surah number corresponds to any given Mushaf page (1..604).
     */
    fun getSurahNumberForPage(page: Int): Int {
        val safePage = page.coerceIn(1, 604)
        for (i in surahStartPages.indices.reversed()) {
            if (safePage >= surahStartPages[i]) return i + 1
        }
        return 1
    }

    fun getStartPageForSurah(surahNumber: Int): Int {
        val idx = (surahNumber - 1).coerceIn(0, surahStartPages.size - 1)
        return surahStartPages[idx]
    }

    private val juzStartPages = intArrayOf(
        1, 22, 42, 62, 82, 102, 121, 142, 162, 182,
        201, 222, 242, 262, 282, 302, 322, 342, 362, 382,
        402, 422, 442, 462, 482, 502, 522, 542, 562, 582
    )

    fun getJuzForPage(pageNumber: Int): Int {
        for (i in juzStartPages.indices.reversed()) {
            if (pageNumber >= juzStartPages[i]) return i + 1
        }
        return 1
    }

    private val surahTajweedCache = mutableMapOf<Int, Map<Int, String>>()
    private val surahUthmaniCache = mutableMapOf<Int, Map<Int, String>>()

    /**
     * Mengambil data tajwid resmi Mushaf Al Madinah V2 per surah dari API Quran.com v4
     */
    suspend fun getSurahTajweedMap(surahNumber: Int): Map<Int, String> {
        surahTajweedCache[surahNumber]?.let { return it }
        return withContext(Dispatchers.IO) {
            try {
                val url = URL("https://api.quran.com/api/v4/quran/verses/uthmani_tajweed?chapter_number=$surahNumber")
                val conn = url.openConnection() as HttpURLConnection
                conn.connectTimeout = 6000
                conn.readTimeout = 6000
                if (conn.responseCode == 200) {
                    val str = conn.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(str)
                    val versesArr = json.getJSONArray("verses")
                    val map = mutableMapOf<Int, String>()
                    for (i in 0 until versesArr.length()) {
                        val vObj = versesArr.getJSONObject(i)
                        val vKey = vObj.getString("verse_key")
                        val aNum = vKey.split(":").getOrNull(1)?.toIntOrNull() ?: (i + 1)
                        val tajText = vObj.getString("text_uthmani_tajweed")
                        map[aNum] = tajText
                    }
                    surahTajweedCache[surahNumber] = map
                    map
                } else emptyMap()
            } catch (_: Exception) {
                emptyMap()
            }
        }
    }

    /**
     * Mengambil teks rasm Utsmani resmi Mushaf Al Madinah V2 per surah dari API Quran.com v4
     */
    suspend fun getSurahUthmaniMap(surahNumber: Int): Map<Int, String> {
        surahUthmaniCache[surahNumber]?.let { return it }
        return withContext(Dispatchers.IO) {
            try {
                val url = URL("https://api.quran.com/api/v4/quran/verses/uthmani?chapter_number=$surahNumber")
                val conn = url.openConnection() as HttpURLConnection
                conn.connectTimeout = 6000
                conn.readTimeout = 6000
                if (conn.responseCode == 200) {
                    val str = conn.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(str)
                    val versesArr = json.getJSONArray("verses")
                    val map = mutableMapOf<Int, String>()
                    for (i in 0 until versesArr.length()) {
                        val vObj = versesArr.getJSONObject(i)
                        val vKey = vObj.getString("verse_key")
                        val aNum = vKey.split(":").getOrNull(1)?.toIntOrNull() ?: (i + 1)
                        val uthText = vObj.getString("text_uthmani")
                        map[aNum] = uthText
                    }
                    surahUthmaniCache[surahNumber] = map
                    map
                } else emptyMap()
            } catch (_: Exception) {
                emptyMap()
            }
        }
    }

    private val surahQcfVersesCache = mutableMapOf<Int, List<QcfVerse>>()

    /**
     * Mengambil daftar ayat lengkap (1 ayat = 1 baris mandiri) dengan kumpulan kata,
     * kode kaligrafi QCF V2 (code_v2), teks rasm Utsmani, dan terjemahan Kemenag RI.
     */
    suspend fun getSurahQcfVerses(surahNumber: Int, context: Context?): List<QcfVerse> {
        val safeSurah = surahNumber.coerceIn(1, 114)
        surahQcfVersesCache[safeSurah]?.let { return it }

        return withContext(Dispatchers.IO) {
            val cacheFile = if (context != null) {
                val dir = File(context.cacheDir, "mushaf_surah_verses")
                if (!dir.exists()) dir.mkdirs()
                File(dir, "surah_${safeSurah}_qcf_v4_tajweed.json")
            } else null

            var jsonContent: String? = null
            if (cacheFile != null && cacheFile.exists() && cacheFile.length() > 500) {
                try {
                    val cached = cacheFile.readText()
                    if (cached.contains("text_uthmani_tajweed") && cached.contains("rule")) {
                        jsonContent = cached
                    } else {
                        cacheFile.delete()
                    }
                } catch (_: Exception) {}
            }
            if (context != null) {
                try {
                    val oldV2 = File(File(context.cacheDir, "mushaf_surah_verses"), "surah_${safeSurah}_qcf_v2.json")
                    if (oldV2.exists()) oldV2.delete()
                } catch (_: Exception) {}
            }

            if (jsonContent.isNullOrBlank()) {
                try {
                    val url = URL("https://api.quran.com/api/v4/verses/by_chapter/$safeSurah?words=true&mushaf=19&per_page=300&word_fields=code_v2,text_uthmani,text_uthmani_tajweed,line_number,page_number")
                    val conn = url.openConnection() as HttpURLConnection
                    conn.connectTimeout = 15000
                    conn.readTimeout = 25000
                    conn.setRequestProperty("Accept-Encoding", "gzip")
                    conn.setRequestProperty("User-Agent", "Adzkaruna-Android-App")
                    conn.instanceFollowRedirects = true
                    if (conn.responseCode == 200) {
                        val stream = if ("gzip".equals(conn.contentEncoding, ignoreCase = true)) {
                            java.util.zip.GZIPInputStream(conn.inputStream)
                        } else {
                            conn.inputStream
                        }
                        val str = stream.bufferedReader().use { it.readText() }
                        if (str.contains("text_uthmani_tajweed")) {
                            cacheFile?.writeText(str)
                            jsonContent = str
                        }
                    }
                } catch (_: Exception) {}
            }

            val surahDetail = getSurahDetail(safeSurah)
            val ayatsDetailMap = surahDetail?.ayats?.associateBy { it.number } ?: emptyMap()

            val versesList = mutableListOf<QcfVerse>()
            val pagesToPrefetch = mutableSetOf<Int>()

            if (!jsonContent.isNullOrBlank()) {
                try {
                    val json = JSONObject(jsonContent)
                    val versesArr = json.getJSONArray("verses")

                    for (v in 0 until versesArr.length()) {
                        val vObj = versesArr.getJSONObject(v)
                        val vKey = vObj.getString("verse_key")
                        val aNum = vObj.optInt("verse_number", v + 1)

                        val wordsArr = vObj.getJSONArray("words")
                        val wordList = mutableListOf<MushafWord>()
                        var versePage = 1

                        for (w in 0 until wordsArr.length()) {
                            val wObj = wordsArr.getJSONObject(w)
                            val pNum = wObj.optInt("page_number", 1)
                            versePage = pNum
                            pagesToPrefetch.add(pNum)

                            val word = MushafWord(
                                id = wObj.optInt("id", 0),
                                position = wObj.optInt("position", 0),
                                lineNumber = wObj.optInt("line_number", 1),
                                charTypeName = wObj.optString("char_type_name", "word"),
                                textUthmani = wObj.optString("text_uthmani", ""),
                                textUthmaniTajweed = wObj.optString("text_uthmani_tajweed", ""),
                                codeV2 = wObj.optString("code_v2", ""),
                                verseKey = vKey,
                                surahNumber = safeSurah,
                                verseNumber = aNum
                            )
                            wordList.add(word)
                        }

                        val detail = ayatsDetailMap[aNum]
                        val textUth = wordList.joinToString(" ") { it.textUthmani }
                        val textTaj = wordList.joinToString(" ") { it.textUthmaniTajweed.ifBlank { it.textUthmani } }

                        versesList.add(
                            QcfVerse(
                                surahNumber = safeSurah,
                                verseNumber = aNum,
                                verseKey = vKey,
                                pageNumber = versePage,
                                words = wordList,
                                textUthmani = textUth,
                                textTajweed = textTaj,
                                translation = detail?.translation ?: "",
                                latin = detail?.latin ?: "",
                                audioUrl = detail?.audioUrl ?: ""
                            )
                        )
                    }
                } catch (_: Exception) {}
            }

            if (context != null && pagesToPrefetch.isNotEmpty()) {
                CoroutineScope(Dispatchers.IO).launch {
                    for (page in pagesToPrefetch) {
                        QcfFontManager.getOrDownloadFont(context, page, isTajweed = true)
                    }
                }
            }

            if (versesList.isNotEmpty()) {
                surahQcfVersesCache[safeSurah] = versesList
                return@withContext versesList
            }

            val fallback = surahDetail?.ayats?.map { ayat ->
                QcfVerse(
                    surahNumber = safeSurah,
                    verseNumber = ayat.number,
                    verseKey = "$safeSurah:${ayat.number}",
                    pageNumber = getStartPageForSurah(safeSurah),
                    textUthmani = ayat.arabic,
                    textTajweed = ayat.arabicTajweed.ifBlank { ayat.arabic },
                    translation = ayat.translation,
                    latin = ayat.latin,
                    audioUrl = ayat.audioUrl
                )
            } ?: emptyList()

            surahQcfVersesCache[safeSurah] = fallback
            fallback
        }
    }

    private val surahLinesCache = mutableMapOf<Int, List<SurahLine>>()

    /**
     * Mengambil daftar baris teks Mushaf Madinah (QPC Hafs) per surah dari API Quran.com v4
     * disusun berdasarkan metadata line_number dan page_number asli dengan pewarnaan tajwid resmi.
     */
    suspend fun getSurahLines(surahNumber: Int, context: Context?): List<SurahLine> {
        val safeSurah = surahNumber.coerceIn(1, 114)
        surahLinesCache[safeSurah]?.let { return it }

        return withContext(Dispatchers.IO) {
            val cacheFile = if (context != null) {
                val dir = File(context.cacheDir, "mushaf_surah_lines")
                if (!dir.exists()) dir.mkdirs()
                File(dir, "surah_${safeSurah}_lines.json")
            } else null

            var jsonContent: String? = null
            if (cacheFile != null && cacheFile.exists() && cacheFile.length() > 500) {
                try {
                    jsonContent = cacheFile.readText()
                } catch (_: Exception) {}
            }

            if (jsonContent.isNullOrBlank()) {
                try {
                    val url = URL("https://api.quran.com/api/v4/verses/by_chapter/$safeSurah?words=true&mushaf=1&per_page=300&word_fields=line_number,text_uthmani,text_uthmani_tajweed")
                    val conn = url.openConnection() as HttpURLConnection
                    conn.connectTimeout = 10000
                    conn.readTimeout = 12000
                    if (conn.responseCode == 200) {
                        val str = conn.inputStream.bufferedReader().use { it.readText() }
                        cacheFile?.writeText(str)
                        jsonContent = str
                    }
                } catch (_: Exception) {}
            }

            val linesList = mutableListOf<SurahLine>()
            if (!jsonContent.isNullOrBlank()) {
                try {
                    val json = JSONObject(jsonContent)
                    val versesArr = json.getJSONArray("verses")

                    val groupedMap = linkedMapOf<Int, MutableList<MushafWord>>()
                    val pageByGroup = mutableMapOf<Int, Int>()
                    val lineByGroup = mutableMapOf<Int, Int>()

                    for (v in 0 until versesArr.length()) {
                        val vObj = versesArr.getJSONObject(v)
                        val vKey = vObj.getString("verse_key")
                        val parts = vKey.split(":")
                        val sNum = parts.getOrNull(0)?.toIntOrNull() ?: safeSurah
                        val aNum = parts.getOrNull(1)?.toIntOrNull() ?: (v + 1)

                        val wordsArr = vObj.getJSONArray("words")
                        for (w in 0 until wordsArr.length()) {
                            val wObj = wordsArr.getJSONObject(w)
                            val pNum = wObj.optInt("page_number", 1)
                            val lNum = wObj.optInt("line_number", 1)
                            val textUth = wObj.optString("text_uthmani", "")
                            val textTaj = if (wObj.has("text_uthmani_tajweed") && !wObj.isNull("text_uthmani_tajweed")) {
                                wObj.getString("text_uthmani_tajweed")
                            } else {
                                textUth
                            }
                            val word = MushafWord(
                                id = wObj.optInt("id", 0),
                                position = wObj.optInt("position", 0),
                                lineNumber = lNum,
                                charTypeName = wObj.optString("char_type_name", "word"),
                                textUthmani = textUth,
                                textUthmaniTajweed = textTaj,
                                codeV2 = wObj.optString("code_v2", ""),
                                verseKey = vKey,
                                surahNumber = sNum,
                                verseNumber = aNum
                            )
                            val groupKey = pNum * 100 + lNum
                            groupedMap.getOrPut(groupKey) { mutableListOf() }.add(word)
                            pageByGroup[groupKey] = pNum
                            lineByGroup[groupKey] = lNum
                        }
                    }

                    var isFirstLine = true
                    for ((groupKey, words) in groupedMap) {
                        val pNum = pageByGroup[groupKey] ?: 1
                        val lNum = lineByGroup[groupKey] ?: 1
                        val textUth = words.joinToString(" ") { it.textUthmani }
                        val textTaj = words.joinToString(" ") { it.textUthmaniTajweed.ifBlank { it.textUthmani } }
                        val verseNums = words.map { it.verseNumber }.distinct()
                        linesList.add(
                            SurahLine(
                                surahNumber = safeSurah,
                                pageNumber = pNum,
                                lineNumber = lNum,
                                textUthmani = textUth,
                                textUthmaniTajweed = textTaj,
                                words = words,
                                verseNumbers = verseNums,
                                isSurahStart = isFirstLine
                            )
                        )
                        isFirstLine = false
                    }
                } catch (_: Exception) {}
            }

            if (linesList.isNotEmpty()) {
                surahLinesCache[safeSurah] = linesList
                return@withContext linesList
            }

            // Fallback cerdas jika offline & belum ada cache: ambil dari ayat surah
            val fallbackSurah = getSurahDetail(safeSurah)
            val fallbackLines = fallbackSurah?.ayats?.mapIndexed { index, ayat ->
                SurahLine(
                    surahNumber = safeSurah,
                    pageNumber = getStartPageForSurah(safeSurah),
                    lineNumber = index + 1,
                    textUthmani = ayat.arabic,
                    textUthmaniTajweed = ayat.arabicTajweed.ifBlank { ayat.arabic },
                    verseNumbers = listOf(ayat.number),
                    isSurahStart = index == 0
                )
            } ?: emptyList()

            surahLinesCache[safeSurah] = fallbackLines
            fallbackLines
        }
    }

    private val pageSvgCache = android.util.LruCache<Int, String>(24)
    private val pageTajweedCssCache = android.util.LruCache<String, String>(48)

    /**
     * Mengambil konten raw SVG halaman Mushaf Madinah (1..604) resmi King Fahd Complex (KFGQPC 1441).
     * Format SVG decomposed letters resmi (v2.0.0) memuat elemen word & letter yang dapat diwarnai tajwid
     * serta path polygon setiap ayat (<path class="ayahPolygon" surah="..." ayah="...">) untuk interaksi tap/bottom sheet.
     */
    suspend fun getMushafPageSvg(context: Context, pageNumber: Int): String? {
        val safePage = pageNumber.coerceIn(1, 604)
        pageSvgCache.get(safePage)?.let { return it }

        return withContext(Dispatchers.IO) {
            val padded = String.format(Locale.US, "%03d", safePage)
            val dir = File(context.cacheDir, "mushaf_svg_pages")
            if (!dir.exists()) dir.mkdirs()
            val cacheFile = File(dir, "page_$padded.svg")

            if (cacheFile.exists() && cacheFile.length() > 500) {
                try {
                    val svgContent = cacheFile.readText()
                    if (svgContent.contains("<svg") && svgContent.contains("data-word-key")) {
                        pageSvgCache.put(safePage, svgContent)
                        return@withContext svgContent
                    }
                } catch (_: Exception) {}
            }

            // 1. Coba download format decomposed letters resmi KFGQPC v2.0.0
            var downloadedSvg: String? = null
            try {
                val lettersUrl = URL("https://cdn.quran.ws/svg/elements/v2.0.0/letters/pages/$padded.svg")
                val conn = lettersUrl.openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 12000
                conn.instanceFollowRedirects = true
                if (conn.responseCode == 200) {
                    val text = conn.inputStream.bufferedReader().use { it.readText() }
                    if (text.contains("<svg") && text.contains("data-word-key")) {
                        downloadedSvg = text
                    }
                }
            } catch (_: Exception) {}

            // Fallback ke format statis jika format decomposed gagal
            if (downloadedSvg == null) {
                val fallbackUrls = listOf(
                    "https://cdn.quran.ws/svg/pages/v1.1.1/hafs-kfqc/$padded.svg",
                    "https://raw.githubusercontent.com/quran-ws/quran-svg/main/dist/pages/hafs-kfqc/$padded.svg"
                )
                for (urlStr in fallbackUrls) {
                    try {
                        val conn = URL(urlStr).openConnection() as HttpURLConnection
                        conn.connectTimeout = 8000
                        conn.readTimeout = 12000
                        conn.instanceFollowRedirects = true
                        if (conn.responseCode == 200) {
                            val text = conn.inputStream.bufferedReader().use { it.readText() }
                            if (text.contains("<svg")) {
                                cacheFile.writeText(text)
                                pageSvgCache.put(safePage, text)
                                return@withContext text
                            }
                        }
                    } catch (_: Exception) {}
                }
                return@withContext null
            }

            // 2. Gabungkan poligon ayat (<path class="ayahPolygon">) untuk interaksi tap/bottom sheet jika belum ada
            if (!downloadedSvg.contains("ayahPolygon")) {
                try {
                    val polyUrl = URL("https://cdn.quran.ws/svg/pages/v1.1.1/hafs-kfqc/$padded.svg")
                    val polyConn = polyUrl.openConnection() as HttpURLConnection
                    polyConn.connectTimeout = 5000
                    polyConn.readTimeout = 8000
                    polyConn.instanceFollowRedirects = true
                    if (polyConn.responseCode == 200) {
                        val v1Text = polyConn.inputStream.bufferedReader().use { it.readText() }
                        val polyRegex = Regex("""<path class="ayahPolygon"[^>]+>""")
                        val polys = polyRegex.findAll(v1Text).map { it.value }.joinToString("\n")
                        if (polys.isNotBlank()) {
                            downloadedSvg = downloadedSvg.replace("</svg>", "$polys\n</svg>")
                        }
                    }
                } catch (_: Exception) {}
            }

            cacheFile.writeText(downloadedSvg)
            pageSvgCache.put(safePage, downloadedSvg)
            downloadedSvg
        }
    }

    /**
     * Mengambil dan mem-parsing aturan warna tajwid resmi Tajweed V4 dari API Quran.com
     * untuk halaman mushaf aktif, lalu dikonversi menjadi aturan CSS yang disuntikkan ke dokumen SVG.
     */
    suspend fun getMushafPageTajweedCss(context: Context, pageNumber: Int, isDark: Boolean): String {
        val safePage = pageNumber.coerceIn(1, 604)
        val cacheKey = "$safePage:$isDark"
        pageTajweedCssCache.get(cacheKey)?.let { return it }

        return withContext(Dispatchers.IO) {
            val padded = String.format(Locale.US, "%03d", safePage)
            val dir = File(context.cacheDir, "mushaf_tajweed_css")
            if (!dir.exists()) dir.mkdirs()
            val cacheFile = File(dir, "page_${padded}_${if (isDark) "dark" else "light"}.css")

            if (cacheFile.exists() && cacheFile.length() > 20) {
                try {
                    val css = cacheFile.readText()
                    if (css.isNotBlank()) {
                        pageTajweedCssCache.put(cacheKey, css)
                        return@withContext css
                    }
                } catch (_: Exception) {}
            }

            try {
                val url = URL("https://api.quran.com/api/v4/quran/verses/uthmani_tajweed?page_number=$safePage")
                val conn = url.openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 10000
                conn.instanceFollowRedirects = true
                if (conn.responseCode == 200) {
                    val jsonStr = conn.inputStream.bufferedReader().use { it.readText() }
                    val jsonObj = JSONObject(jsonStr)
                    val versesArr = jsonObj.optJSONArray("verses")
                    if (versesArr != null && versesArr.length() > 0) {
                        val list = mutableListOf<Pair<String, String>>()
                        for (i in 0 until versesArr.length()) {
                            val vObj = versesArr.getJSONObject(i)
                            val vKey = vObj.optString("verse_key")
                            val tajText = vObj.optString("text_uthmani_tajweed")
                            if (vKey.isNotBlank() && tajText.isNotBlank()) {
                                list.add(vKey to tajText)
                            }
                        }
                        val css = TajweedHelper.generateTajweedCssForPage(list, isDark)
                        if (css.isNotBlank()) {
                            cacheFile.writeText(css)
                            pageTajweedCssCache.put(cacheKey, css)
                            return@withContext css
                        }
                    }
                }
            } catch (_: Exception) {}

            ""
        }
    }

    fun preloadAdjacentSvgs(context: Context, currentPage: Int) {
        val next = (currentPage + 1).coerceAtMost(604)
        val prev = (currentPage - 1).coerceAtLeast(1)
        CoroutineScope(Dispatchers.IO).launch {
            if (next != currentPage && pageSvgCache.get(next) == null) {
                getMushafPageSvg(context, next)
            }
            if (prev != currentPage && pageSvgCache.get(prev) == null) {
                getMushafPageSvg(context, prev)
            }
        }
    }

    private val mushafPageCache = mutableMapOf<Int, MushafPageData>()
    private val crossPageWordBuffer = mutableMapOf<Int, MutableMap<Int, MutableList<MushafWord>>>()

    private fun extractWordsFromVersesJson(
        jsonStr: String,
        targetPage: Int,
        wordsByLine: MutableMap<Int, MutableList<MushafWord>>,
        surahNumbersOnPage: MutableSet<Int>,
        verseKeysOnPage: MutableList<String>
    ) {
        try {
            val json = JSONObject(jsonStr)
            val versesArray = json.getJSONArray("verses")
            for (i in 0 until versesArray.length()) {
                val vObj = versesArray.getJSONObject(i)
                val vKey = vObj.getString("verse_key")
                val parts = vKey.split(":")
                val sNum = parts.getOrNull(0)?.toIntOrNull() ?: 1
                val aNum = parts.getOrNull(1)?.toIntOrNull() ?: 1

                val wordsArr = vObj.getJSONArray("words")
                var verseBelongsToTargetPage = false
                for (w in 0 until wordsArr.length()) {
                    val wObj = wordsArr.getJSONObject(w)
                    val wordPage = wObj.optInt("page_number", targetPage)
                    val line = wObj.optInt("line_number", 1)
                    val textUth = wObj.optString("text_uthmani", "")
                    val textTaj = if (wObj.has("text_uthmani_tajweed") && !wObj.isNull("text_uthmani_tajweed")) {
                        wObj.getString("text_uthmani_tajweed")
                    } else {
                        textUth
                    }
                    val codeV2 = wObj.optString("code_v2", "")

                    val word = MushafWord(
                        id = wObj.optInt("id", 0),
                        position = wObj.optInt("position", 0),
                        lineNumber = line,
                        charTypeName = wObj.optString("char_type_name", "word"),
                        textUthmani = textUth,
                        textUthmaniTajweed = textTaj,
                        codeV2 = codeV2,
                        verseKey = vKey,
                        surahNumber = sNum,
                        verseNumber = aNum
                    )

                    if (wordPage == targetPage) {
                        wordsByLine.getOrPut(line) { mutableListOf() }.add(word)
                        verseBelongsToTargetPage = true
                    } else {
                        crossPageWordBuffer.getOrPut(wordPage) { mutableMapOf() }
                            .getOrPut(line) { mutableListOf() }
                            .add(word)
                    }
                }
                if (verseBelongsToTargetPage) {
                    surahNumbersOnPage.add(sNum)
                    if (!verseKeysOnPage.contains(vKey)) {
                        verseKeysOnPage.add(vKey)
                    }
                }
            }
        } catch (_: Exception) {}
    }

    private fun fetchOrReadPageJson(page: Int, context: Context?): String? {
        val safePage = page.coerceIn(1, 604)
        val cacheFile = if (context != null) {
            val dir = File(context.cacheDir, "mushaf_v2_json")
            if (!dir.exists()) dir.mkdirs()
            File(dir, "page_${safePage}_qcf_v4_tajweed.json")
        } else null

        if (cacheFile != null && cacheFile.exists() && cacheFile.length() > 500) {
            try {
                return cacheFile.readText()
            } catch (_: Exception) {}
        }

        try {
            val url = URL("https://api.quran.com/api/v4/verses/by_page/$safePage?words=true&mushaf=19&per_page=50&word_fields=line_number,text_uthmani,text_uthmani_tajweed,code_v2,page_number")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 8000
            connection.readTimeout = 8000

            if (connection.responseCode == 200) {
                val responseStr = connection.inputStream.bufferedReader().use { it.readText() }
                try {
                    cacheFile?.writeText(responseStr)
                } catch (_: Exception) {}
                return responseStr
            }
        } catch (_: Exception) {}
        return null
    }

    /**
     * Retrieve standard 15-lines Mushaf page layout with exact words and line numbers (1-604)
     * using official Quran.com API v4 (Mushaf Al Madinah V2, Tajweed Berwarna & Uthmani Polos).
     */
    suspend fun getMushafPage(pageNumber: Int, context: Context? = null): MushafPageData? {
        val safePage = pageNumber.coerceIn(1, 604)
        mushafPageCache[safePage]?.let { return it }

        return withContext(Dispatchers.IO) {
            try {
                val wordsByLine = mutableMapOf<Int, MutableList<MushafWord>>()
                val surahNumbersOnPage = mutableSetOf<Int>()
                val verseKeysOnPage = mutableListOf<String>()

                // 1. Tambahkan kata yang sudah tersimpan di buffer antar-halaman
                crossPageWordBuffer[safePage]?.let { bufferedMap ->
                    for ((line, wordList) in bufferedMap) {
                        wordsByLine.getOrPut(line) { mutableListOf() }.addAll(wordList)
                        wordList.forEach { w ->
                            surahNumbersOnPage.add(w.surahNumber)
                            if (!verseKeysOnPage.contains(w.verseKey)) {
                                verseKeysOnPage.add(w.verseKey)
                            }
                        }
                    }
                }

                // 2. Ambil data halaman aktif
                val responseStr = fetchOrReadPageJson(safePage, context)

                if (responseStr != null) {
                    val json = JSONObject(responseStr)
                    val versesArray = json.getJSONArray("verses")
                    val firstVerseObj = if (versesArray.length() > 0) versesArray.getJSONObject(0) else null
                    val hizbNumber = firstVerseObj?.optInt("hizb_number", 1) ?: 1

                    extractWordsFromVersesJson(responseStr, safePage, wordsByLine, surahNumbersOnPage, verseKeysOnPage)

                    // 3. Jika baris 1 kosong dan bukan halaman pembuka 1-2, periksa halaman sebelumnya untuk ayat bersambung
                    if (safePage > 2 && !wordsByLine.containsKey(1)) {
                        val prevJson = fetchOrReadPageJson(safePage - 1, context)
                        if (prevJson != null) {
                            extractWordsFromVersesJson(prevJson, safePage, wordsByLine, surahNumbersOnPage, verseKeysOnPage)
                        }
                    }

                    // 4. Jika baris 15 kosong dan bukan halaman terakhir 604, periksa halaman setelahnya
                    if (safePage < 604 && !wordsByLine.containsKey(15)) {
                        val nextJson = fetchOrReadPageJson(safePage + 1, context)
                        if (nextJson != null) {
                            extractWordsFromVersesJson(nextJson, safePage, wordsByLine, surahNumbersOnPage, verseKeysOnPage)
                        }
                    }

                    // Pastikan kata dalam setiap baris tidak duplikat dan berurutan sesuai posisi
                    for ((lineNum, list) in wordsByLine) {
                        val distinctWords = list.distinctBy { it.id }.sortedBy { it.position }
                        wordsByLine[lineNum] = distinctWords.toMutableList()
                    }

                    val primarySurah = surahNumbersOnPage.firstOrNull() ?: getSurahNumberForPage(safePage)
                    val surahMeta = allSurahMeta.find { it.number == primarySurah } ?: allSurahMeta[0]

                    val lines = mutableListOf<MushafLine>()
                    for (lNum in 1..15) {
                        val lineWords = wordsByLine[lNum]
                        if (!lineWords.isNullOrEmpty()) {
                            lines.add(
                                MushafLine(
                                    lineNumber = lNum,
                                    words = lineWords
                                )
                            )
                        } else {
                            // Find the next line with words to determine header vs bismillah
                            var nextNonEmpty = -1
                            for (nxt in (lNum + 1)..15) {
                                if (!wordsByLine[nxt].isNullOrEmpty()) {
                                    nextNonEmpty = nxt
                                    break
                                }
                            }

                            if (nextNonEmpty != -1) {
                                val firstWord = wordsByLine[nextNonEmpty]!!.first()
                                val diff = nextNonEmpty - lNum
                                val targetSurah = firstWord.surahNumber
                                val sInfo = allSurahMeta.find { it.number == targetSurah } ?: surahMeta

                                if (firstWord.verseNumber == 1) {
                                    if (diff == 2) {
                                        // 2 lines before verse 1: Surah Header
                                        lines.add(
                                            MushafLine(
                                                lineNumber = lNum,
                                                isSurahHeader = true,
                                                surahNumber = sInfo.number,
                                                surahNameArabic = sInfo.arabicName,
                                                surahNameLatin = sInfo.name,
                                                revelation = sInfo.revelation,
                                                totalAyat = sInfo.totalAyat
                                            )
                                        )
                                    } else if (diff == 1) {
                                        if (targetSurah == 9 || (safePage == 1 && targetSurah == 1)) {
                                            // At-Taubah (no bismillah) or Al-Fatihah
                                            lines.add(
                                                MushafLine(
                                                    lineNumber = lNum,
                                                    isSurahHeader = true,
                                                    surahNumber = sInfo.number,
                                                    surahNameArabic = sInfo.arabicName,
                                                    surahNameLatin = sInfo.name,
                                                    revelation = sInfo.revelation,
                                                    totalAyat = sInfo.totalAyat
                                                )
                                            )
                                        } else {
                                            // Bismillah line
                                            lines.add(
                                                MushafLine(
                                                    lineNumber = lNum,
                                                    isBismillah = true,
                                                    surahNumber = targetSurah
                                                )
                                            )
                                        }
                                    } else {
                                        lines.add(MushafLine(lineNumber = lNum))
                                    }
                                } else {
                                    lines.add(MushafLine(lineNumber = lNum))
                                }
                            } else {
                                lines.add(MushafLine(lineNumber = lNum))
                            }
                        }
                    }

                    // Preload translations for verses on this page in page order
                    val versesMap = linkedMapOf<String, QuranAyat>()
                    if (verseKeysOnPage.isNotEmpty()) {
                        for (vKey in verseKeysOnPage) {
                            val parts = vKey.split(":")
                            val sNum = parts.getOrNull(0)?.toIntOrNull() ?: continue
                            val aNum = parts.getOrNull(1)?.toIntOrNull() ?: continue
                            val sDetail = getSurahDetail(sNum)
                            val ayat = sDetail?.ayats?.find { it.number == aNum }
                            if (ayat != null) {
                                versesMap[vKey] = ayat.copy(surahNumber = sNum)
                            }
                        }
                    }
                    if (versesMap.isEmpty()) {
                        for (sNum in surahNumbersOnPage) {
                            val sDetail = getSurahDetail(sNum)
                            sDetail?.ayats?.forEach { ayat ->
                                val key = "$sNum:${ayat.number}"
                                versesMap[key] = ayat.copy(surahNumber = sNum)
                            }
                        }
                    }

                    val pageData = MushafPageData(
                        pageNumber = safePage,
                        juzNumber = getJuzForPage(safePage),
                        hizbNumber = hizbNumber,
                        mainSurahName = surahMeta.name,
                        mainSurahNumber = surahMeta.number,
                        lines = lines,
                        versesMap = versesMap
                    )

                    mushafPageCache[safePage] = pageData
                    return@withContext pageData
                }
            } catch (_: Exception) {}
            null
        }
    }

        /**
     * Asynchronously pre-fetch adjacent pages (data + font) from Quran.com API for instant swiping
     */
    fun preloadMushafAdjacentPages(context: Context, currentPage: Int, isTajweed: Boolean = true) {
        val targets = listOf(
            (currentPage + 1).coerceAtMost(604),
            (currentPage + 2).coerceAtMost(604),
            (currentPage - 1).coerceAtLeast(1)
        ).distinct().filter { it != currentPage }

        // Prefetch official QCF fonts for adjacent pages
        QcfFontManager.prefetchAdjacentFonts(context, currentPage, isTajweed)
        preloadAdjacentSvgs(context, currentPage)

        CoroutineScope(Dispatchers.IO).launch {
            for (target in targets) {
                getMushafPage(target, context)
            }
        }
    }

    fun isPageCached(context: Context, pageNumber: Int, isTajweed: Boolean = true): Boolean {
        val safePage = pageNumber.coerceIn(1, 604)
        val dir = File(context.cacheDir, "mushaf_v2_json")
        val cacheFile = File(dir, "page_${safePage}_v2.json")
        return cacheFile.exists() && cacheFile.length() > 500
    }

    fun countCachedPages(context: Context, isTajweed: Boolean = true): Int {
        val dir = File(context.cacheDir, "mushaf_v2_json")
        if (!dir.exists() || !dir.isDirectory) return 0
        val files = dir.listFiles { _, name -> name.startsWith("page_") && name.endsWith("_v2.json") }
        return files?.count { it.length() > 500 } ?: 0
    }

    suspend fun downloadAllMushafPages(
        context: Context,
        isTajweed: Boolean = true,
        onProgress: (downloaded: Int, total: Int) -> Unit
    ) = withContext(Dispatchers.IO) {
        val total = 604
        var currentCount = countCachedPages(context, isTajweed)
        onProgress(currentCount, total)

        for (page in 1..total) {
            getMushafPage(page, context)
            QcfFontManager.getOrDownloadFont(context, page, isTajweed)
            currentCount = countCachedPages(context, isTajweed)
            onProgress(currentCount, total)
        }
    }
}
