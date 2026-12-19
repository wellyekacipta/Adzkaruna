package com.example.doaharianmuslimin.data

import androidx.compose.runtime.Immutable

enum class DzikirWaktu(val title: String) {
    PAGI("Dzikir Pagi"),
    PETANG("Dzikir Petang")
}

@Immutable
data class DzikirSequenceItem(
    val id: String,
    val waktu: DzikirWaktu,
    val title: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    val source: String,
    val fadhilah: String,
    val repeatCount: Int
)

object DzikirPagiPetangRepository {

    val pagiItems: List<DzikirSequenceItem> = listOf(
        DzikirSequenceItem(
            id = "pagi_1",
            waktu = DzikirWaktu.PAGI,
            title = "Ayat Kursi",
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            latin = "allāhu lā ilāha illā huwal-ḥayyul-qayyūm, lā ta’khużuhū sinatun wa lā naum, lahū mā fis-samāwāti wa mā fil-arḍ, man żallażī yasyfa‘u ‘indahū illā bi’iżnih, ya‘lamu mā baina aidīhim wa mā khalfahum, wa lā yuḥīṭūna bisyai’in min ‘ilmihī illā bimā syā’a, wasi‘a kursiyyuhus-samāwāti wal-arḍ, wa lā ya’ūduhū ḥifẓuhumā, wa huwal-‘aliyyul-‘aẓīm.",
            translation = "Allah, tidak ada sesembahan yang berhak disembah melainkan Dia Yang Hidup kekal lagi terus menerus mengurus makhluk-Nya...",
            source = "QS. Al-Baqarah: 255 (HR. Al-Hakim 1/562)",
            fadhilah = "Barangsiapa membacanya ketika pagi, ia dilindungi dari gangguan jin hingga petang.",
            repeatCount = 1
        ),
        DzikirSequenceItem(
            id = "pagi_2",
            waktu = DzikirWaktu.PAGI,
            title = "Al-Ikhlas, Al-Falaq, An-Naas",
            arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ ... قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ... قُلْ أَعُوذُ بِرَبِّ النَّاسِ ...",
            latin = "Membaca Surah Al-Ikhlas, Al-Falaq, dan An-Naas masing-masing 3 kali.",
            translation = "Katakanlah: Dialah Allah Yang Maha Esa... Katakanlah: Aku berlindung kepada Rabb yang menguasai Subuh... Katakanlah: Aku berlindung kepada Rabb manusia...",
            source = "HR. Abu Dawud no. 5082, Tirmidzi no. 3575",
            fadhilah = "Membaca ketiga surah ini 3x di pagi dan petang hari mencukupi dari segala sesuatu.",
            repeatCount = 3
        ),
        DzikirSequenceItem(
            id = "pagi_3",
            waktu = DzikirWaktu.PAGI,
            title = "Dzikir Memasuki Waktu Pagi",
            arabic = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَـٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            latin = "aṣbaḥnā wa aṣbaḥal-mulku lillāh, wal-ḥamdu lillāh, lā ilāha illallāhu waḥdahū lā syarīka lah, lahul-mulku wa lahul-ḥamdu wa huwa ‘alā kulli syai’in qadīr.",
            translation = "Kami telah memasuki waktu pagi dan kerajaan hanya milik Allah, segala puji bagi Allah. Tidak ada sesembahan yang berhak disembah kecuali Allah semata...",
            source = "HR. Muslim no. 2723",
            fadhilah = "Memohon kebaikan hari ini dan perlindungan dari keburukan hari ini dan setelahnya.",
            repeatCount = 1
        ),
        DzikirSequenceItem(
            id = "pagi_4",
            waktu = DzikirWaktu.PAGI,
            title = "Sayyidul Istighfar",
            arabic = "اَللَّهُمَّ أَنْتَ رَبِّي لَا إِلَـٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            latin = "allāhumma anta rabbī lā ilāha illā anta, khalaqtanī wa ana ‘abduka, wa ana ‘alā ‘ahdika wa wa‘dika mastaṭa‘tu, a‘ūżu bika min syarri mā ṣana‘tu, abū’u laka bini‘matika ‘alayya, wa abū’u biżanbī faghfir lī fa’innahū lā yaghfiruż-żunūba illā anta.",
            translation = "Ya Allah, Engkau adalah Rabbku, tidak ada sesembahan yang berhak disembah kecuali Engkau. Engkaulah yang menciptakanku dan aku adalah hamba-Mu...",
            source = "HR. Bukhari no. 6306",
            fadhilah = "Barangsiapa membacanya di waktu pagi dengan penuh keyakinan lalu wafat hari itu, ia termasuk penghuni surga.",
            repeatCount = 1
        ),
        DzikirSequenceItem(
            id = "pagi_5",
            waktu = DzikirWaktu.PAGI,
            title = "Doa Perlindungan dari Segala Bahaya",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            latin = "bismillāhillażī lā yaḍurru ma‘asmihī syai’un fil-arḍi wa lā fis-samā’i wa huwas-samī‘ul-‘alīm.",
            translation = "Dengan nama Allah yang bila disebut, segala sesuatu di bumi dan langit tidak akan membahayakan. Dialah Yang Maha Mendengar lagi Maha Mengetahui.",
            source = "HR. Abu Dawud no. 5088, Tirmidzi no. 3388",
            fadhilah = "Dibaca 3x di waktu pagi, tidak akan ada sesuatu pun yang memudaratkannya hingga petang.",
            repeatCount = 3
        ),
        DzikirSequenceItem(
            id = "pagi_6",
            waktu = DzikirWaktu.PAGI,
            title = "Ridha dengan Allah, Islam, dan Nabi Muhammad SAW",
            arabic = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            latin = "raḍītu billāhi rabbā, wa bil-islāmi dīnā, wa bimuḥammadin ṣallallāhu ‘alaihi wa sallama nabiyyā.",
            translation = "Aku ridha Allah sebagai Rabbku, Islam sebagai agamaku, dan Muhammad SAW sebagai nabiku.",
            source = "HR. Ahmad 4/337, Abu Dawud no. 5072",
            fadhilah = "Allah pasti meridhai orang yang membacanya 3x di pagi dan petang pada hari kiamat.",
            repeatCount = 3
        ),
        DzikirSequenceItem(
            id = "pagi_7",
            waktu = DzikirWaktu.PAGI,
            title = "Tasbih & Tahmid Pagi",
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            latin = "subḥānallāhi wa biḥamdih.",
            translation = "Maha Suci Allah, aku memuji-Nya.",
            source = "HR. Muslim no. 2692",
            fadhilah = "Dibaca 10x (atau hingga 100x). Menghapus kesalahan meski sebanyak buih di lautan.",
            repeatCount = 10
        )
    )

    val petangItems: List<DzikirSequenceItem> = listOf(
        DzikirSequenceItem(
            id = "petang_1",
            waktu = DzikirWaktu.PETANG,
            title = "Ayat Kursi",
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            latin = "allāhu lā ilāha illā huwal-ḥayyul-qayyūm, lā ta’khużuhū sinatun wa lā naum, lahū mā fis-samāwāti wa mā fil-arḍ, man żallażī yasyfa‘u ‘indahū illā bi’iżnih, ya‘lamu mā baina aidīhim wa mā khalfahum, wa lā yuḥīṭūna bisyai’in min ‘ilmihī illā bimā syā’a, wasi‘a kursiyyuhus-samāwāti wal-arḍ, wa lā ya’ūduhū ḥifẓuhumā, wa huwal-‘aliyyul-‘aẓīm.",
            translation = "Allah, tidak ada sesembahan yang berhak disembah melainkan Dia Yang Hidup kekal lagi terus menerus mengurus makhluk-Nya...",
            source = "QS. Al-Baqarah: 255 (HR. Al-Hakim 1/562)",
            fadhilah = "Barangsiapa membacanya ketika petang, ia dilindungi dari gangguan jin hingga pagi.",
            repeatCount = 1
        ),
        DzikirSequenceItem(
            id = "petang_2",
            waktu = DzikirWaktu.PETANG,
            title = "Al-Ikhlas, Al-Falaq, An-Naas",
            arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ ... قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ... قُلْ أَعُوذُ بِرَبِّ النَّاسِ ...",
            latin = "Membaca Surah Al-Ikhlas, Al-Falaq, dan An-Naas masing-masing 3 kali.",
            translation = "Katakanlah: Dialah Allah Yang Maha Esa... Katakanlah: Aku berlindung kepada Rabb yang menguasai Subuh... Katakanlah: Aku berlindung kepada Rabb manusia...",
            source = "HR. Abu Dawud no. 5082, Tirmidzi no. 3575",
            fadhilah = "Membaca ketiga surah ini 3x di petang hari mencukupi dari segala sesuatu.",
            repeatCount = 3
        ),
        DzikirSequenceItem(
            id = "petang_3",
            waktu = DzikirWaktu.PETANG,
            title = "Dzikir Memasuki Waktu Petang",
            arabic = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَـٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            latin = "amsainā wa amsal-mulku lillāh, wal-ḥamdu lillāh, lā ilāha illallāhu waḥdahū lā syarīka lah, lahul-mulku wa lahul-ḥamdu wa huwa ‘alā kulli syai’in qadīr.",
            translation = "Kami telah memasuki waktu petang dan kerajaan hanya milik Allah, segala puji bagi Allah. Tidak ada sesembahan yang berhak disembah kecuali Allah semata...",
            source = "HR. Muslim no. 2723",
            fadhilah = "Memohon kebaikan malam ini dan perlindungan dari keburukan malam ini dan setelahnya.",
            repeatCount = 1
        ),
        DzikirSequenceItem(
            id = "petang_4",
            waktu = DzikirWaktu.PETANG,
            title = "Sayyidul Istighfar",
            arabic = "اَللَّهُمَّ أَنْتَ رَبِّي لَا إِلَـٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            latin = "allāhumma anta rabbī lā ilāha illā anta, khalaqtanī wa ana ‘abduka, wa ana ‘alā ‘ahdika wa wa‘dika mastaṭa‘tu, a‘ūżu bika min syarri mā ṣana‘tu, abū’u laka bini‘matika ‘alayya, wa abū’u biżanbī faghfir lī fa’innahū lā yaghfiruż-żunūba illā anta.",
            translation = "Ya Allah, Engkau adalah Rabbku, tidak ada sesembahan yang berhak disembah kecuali Engkau. Engkaulah yang menciptakanku dan aku adalah hamba-Mu...",
            source = "HR. Bukhari no. 6306",
            fadhilah = "Barangsiapa membacanya di waktu petang dengan penuh keyakinan lalu wafat malam itu, ia termasuk penghuni surga.",
            repeatCount = 1
        ),
        DzikirSequenceItem(
            id = "petang_5",
            waktu = DzikirWaktu.PETANG,
            title = "Perlindungan dari Keburukan Makhluk",
            arabic = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            latin = "a‘ūżu bikalimātillāhit-tāmmāti min syarri mā khalaq.",
            translation = "Aku berlindung dengan kalimat-kalimat Allah yang sempurna dari kejahatan makhluk yang diciptakan-Nya.",
            source = "HR. Muslim no. 2709",
            fadhilah = "Dibaca 3x di waktu petang untuk perlindungan dari bahaya dan gangguan malam.",
            repeatCount = 3
        ),
        DzikirSequenceItem(
            id = "petang_6",
            waktu = DzikirWaktu.PETANG,
            title = "Doa Perlindungan dari Segala Bahaya",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            latin = "bismillāhillażī lā yaḍurru ma‘asmihī syai’un fil-arḍi wa lā fis-samā’i wa huwas-samī‘ul-‘alīm.",
            translation = "Dengan nama Allah yang bila disebut, segala sesuatu di bumi dan langit tidak akan membahayakan. Dialah Yang Maha Mendengar lagi Maha Mengetahui.",
            source = "HR. Abu Dawud no. 5088, Tirmidzi no. 3388",
            fadhilah = "Dibaca 3x di waktu petang, tidak akan ada sesuatu pun yang memudaratkannya hingga pagi.",
            repeatCount = 3
        ),
        DzikirSequenceItem(
            id = "petang_7",
            waktu = DzikirWaktu.PETANG,
            title = "Tasbih & Tahmid Petang",
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            latin = "subḥānallāhi wa biḥamdih.",
            translation = "Maha Suci Allah, aku memuji-Nya.",
            source = "HR. Muslim no. 2692",
            fadhilah = "Dibaca 10x (atau hingga 100x). Menghapus kesalahan meski sebanyak buih di lautan.",
            repeatCount = 10
        )
    )
}
