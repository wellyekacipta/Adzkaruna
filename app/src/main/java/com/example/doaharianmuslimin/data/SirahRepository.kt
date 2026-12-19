package com.example.doaharianmuslimin.data

import androidx.compose.runtime.Immutable

@Immutable
data class SirahChapter(
    val id: String,
    val orderNumber: Int,
    val title: String,
    val periodLabel: String,
    val summary: String,
    val paragraphs: List<String>,
    val ibrah: String,
    val source: String
)

object SirahRepository {

    val chapters: List<SirahChapter> = listOf(
        SirahChapter(
            id = "sirah_01_kelahiran",
            orderNumber = 1,
            title = "Kelahiran Nabi Muhammad SAW & Tahun Gajah",
            periodLabel = "570 M • Makkah",
            summary = "Kisah kelahiran manusia terbaik di Makkah pada Tahun Gajah dan pemeliharaan Allah atas Ka'bah.",
            paragraphs = listOf(
                "Rasulullah Muhammad bin Abdullah bin Abdul Muthalib shallallahu 'alaihi wa sallam dilahirkan di Makkah pada hari Senin bulan Rabiul Awal pada Tahun Gajah (sekitar 570 M), bertepatan dengan peristiwa gagalnya pasukan bergajah Abrahah menghancurkan Ka'bah sebagaimana diabadikan dalam Surah Al-Fil.",
                "Ayah beliau, Abdullah, wafat sebelum beliau dilahirkan ketika dalam perjalanan dagang. Ibunda beliau, Aminah binti Wahb, menamai beliau Muhammad yang berarti 'orang yang terpuji'. Kakek beliau, Abdul Muthalib, menyambut kelahirannya dengan penuh syukur di sisi Ka'bah.",
                "Sesuai tradisi mulia bangsa Arab saat itu, bayi Muhammad disusui dan diasuh oleh Halimah As-Sa'diyah dari Bani Sa'd di pedalaman yang udaranya bersih dan bahasanya fasih. Selama diasuh di Bani Sa'd, keberkahan melimpahi keluarga Halimah hingga masa penyapihan."
            ),
            ibrah = "Allah menjaga dan mempersiapkan kekasih-Nya sejak sebelum kelahiran dalam kemuliaan akhlak dan lingkungan yang suci.",
            source = "Sirah Nabawiyah Ibnu Hisyam & Ar-Rahiq Al-Makhtum"
        ),
        SirahChapter(
            id = "sirah_02_al_amin",
            orderNumber = 2,
            title = "Masa Muda & Gelar Al-Amin",
            periodLabel = "576–609 M • Makkah",
            summary = "Keteladanan kejujuran, kerja keras sebagai penggembala dan pedagang, hingga dipercaya meletakkan Hajar Aswad.",
            paragraphs = listOf(
                "Setelah wafatnya sang ibu di Abwa pada usia 6 tahun dan sang kakek pada usia 8 tahun, Muhammad diasuh oleh pamannya, Abu Thalib, yang sangat menyayangi dan melindunginya.",
                "Di masa muda, beliau bekerja sebagai penggembala kambing dan kemudian berniaga dengan penuh kejujuran. Karena kejujuran, amanah, dan akhlak mulianya, masyarakat Quraisy memberi beliau gelar Al-Amin (yang sangat terpercaya).",
                "Ketika Ka'bah direnovasi dan terjadi perselisihan antar kabilah mengenai siapa yang berhak meletakkan Hajar Aswad ke tempatnya, seluruh pemimpin Quraisy sepakat menerima keputusan Muhammad Al-Amin. Beliau membentangkan kain selendang, meletakkan Hajar Aswad di tengahnya, lalu meminta setiap perwakilan kabilah memegang ujung kain tersebut bersama-sama sebelum beliau sendiri meletakkannya di sudut Ka'bah."
            ),
            ibrah = "Integritas, kejujuran, dan kebijaksanaan membangun kepercayaan masyarakat jauh sebelum dakwah dimulai.",
            source = "Shahih Sirah Nabawiyah & Ar-Rahiq Al-Makhtum"
        ),
        SirahChapter(
            id = "sirah_03_wahyu_pertama",
            orderNumber = 3,
            title = "Turunnya Wahyu Pertama di Gua Hira",
            periodLabel = "610 M • Jabal Nur",
            summary = "Detik-detik bersejarah turunnya Surah Al-'Alaq ayat 1-5 melalui Malaikat Jibril dan peran peneguh Khadijah RA.",
            paragraphs = listOf(
                "Menjelang usia 40 tahun, Rasulullah SAW sering berkhalwat (menyendiri beribadah dan bertafakur) di Gua Hira di Jabal Nur, menjauhi penyembahan berhala masyarakat Quraisy.",
                "Pada bulan Ramadhan, Malaikat Jibril datang membawa wahyu pertama: 'Iqra' bismi rabbikalladzi khalaq' (Bacalah dengan menyebut nama Tuhanmu yang menciptakan), yakni Surah Al-'Alaq ayat 1 hingga 5.",
                "Beliau pulang dalam keadaan gemetar menemui istri tercinta, Khadijah binti Khuwailid radhiyallahu 'anha. Khadijah menenangkan beliau dengan kesaksian akhlak mulia: 'Demi Allah, Allah tidak akan pernah menghinakanmu selamanya, karena engkau senantiasa menyambung silaturahim, jujur dalam berkata, menolong yang lemah, dan memuliakan tamu.'"
            ),
            ibrah = "Ilmu yang dimulai dengan nama Allah dan dukungan keluarga yang shalih merupakan fondasi utama perjuangan Islam.",
            source = "HR. Bukhari no. 3 & Muslim no. 160"
        ),
        SirahChapter(
            id = "sirah_04_dakwah_makkah",
            orderNumber = 4,
            title = "Dakwah Sirriyah & Kesabaran di Makkah",
            periodLabel = "610–619 M • Makkah",
            summary = "Pembinaan generasi awal Islam di Darul Arqam dan keteguhan menghadapi boikot serta penentangan Quraisy.",
            paragraphs = listOf(
                "Pada tiga tahun pertama, dakwah dilakukan secara rahasia (sirriyah) kepada keluarga dan sahabat terdekat. Orang-orang pertama yang beriman antara lain Khadijah RA, Ali bin Abi Thalib, Zaid bin Haritsah, Abu Bakar Ash-Shiddiq, Utsman bin Affan, Abdurrahman bin Auf, dan Bilal bin Rabah.",
                "Setelah turun perintah berdakwah secara terang-terangan, para pemuka Quraisy menentang keras karena dakwah tauhid menggugat berhala dan tatanan sosial jahiliyah. Kaum muslimin yang lemah mengalami penyiksaan berat, namun tetap teguh memegang kalimat tauhid.",
                "Tahun ke-10 kenabian dikenal sebagai 'Amul Huzni (Tahun Kesedihan) karena wafatnya dua pembela utama beliau: Khadijah RA dan paman beliau Abu Thalib, yang kemudian disusul perjalanan penuh ujian ke Thaif."
            ),
            ibrah = "Keteguhan di atas kebenaran dan kesabaran menghadapi ujian berat adalah kunci lahirnya generasi terbaik umat.",
            source = "Ar-Rahiq Al-Makhtum & Sirah Ibnu Hisyam"
        ),
        SirahChapter(
            id = "sirah_05_isra_miraj",
            orderNumber = 5,
            title = "Isra Mi'raj & Perintah Shalat Lima Waktu",
            periodLabel = "620–621 M • Makkah - Yerusalem",
            summary = "Perjalanan agung malam hari menuju Masjidil Aqsa dan Sidratul Muntaha serta turunnya kewajiban shalat 5 waktu.",
            paragraphs = listOf(
                "Sebagai penghiburan dan pemuliaan bagi Rasulullah SAW setelah Tahun Kesedihan, Allah memperjalankan beliau pada suatu malam dari Masjidil Haram di Makkah ke Masjidil Aqsa di Baitul Maqdis (Isra), di mana beliau menjadi imam shalat bagi para nabi.",
                "Kemudian beliau diangkat menembus tujuh lapis langit hingga Sidratul Muntaha (Mi'raj). Pada malam agung inilah Allah secara langsung mewajibkan shalat lima waktu sehari semalam atas umat Islam—lima waktu yang bernilai pahala lima puluh waktu.",
                "Ketika kabar ini disampaikan di Makkah, kaum Quraisy mendustakan, sementara Abu Bakar Ash-Shiddiq langsung membenarkan tanpa ragu sehingga beliau digelari Ash-Shiddiq."
            ),
            ibrah = "Shalat lima waktu adalah ibadah paling agung yang diterima langsung tanpa perantara di langit tertinggi.",
            source = "QS. Al-Isra: 1, HR. Bukhari no. 349 & Muslim no. 162"
        ),
        SirahChapter(
            id = "sirah_06_hijrah",
            orderNumber = 6,
            title = "Hijrah ke Madinah & Awal Penanggalan Islam",
            periodLabel = "622 M • Makkah - Madinah",
            summary = "Strategi hijrah penuh tawakal bersama Abu Bakar Ash-Shiddiq menuju Yatsrib yang berubah menjadi Madinah Al-Munawwarah.",
            paragraphs = listOf(
                "Setelah Bai'at Aqabah Pertama dan Kedua bersama penduduk Yatsrib (kaum Anshar), Allah mengizinkan kaum muslimin berhijrah ke Madinah untuk menyelamatkan akidah dan membangun masyarakat Islam yang aman.",
                "Rasulullah SAW berangkat bersama Abu Bakar Ash-Shiddiq. Ketika pasukan Quraisy mengepung Gua Tsur, Rasulullah SAW menenangkan sahabatnya dengan keyakinan tauhid: 'La tahzan innallaha ma'ana' (Jangan bersedih, sesungguhnya Allah bersama kita).",
                "Sesampainya di Quba dan kemudian Madinah, penduduk Anshar menyambut beliau dengan penuh kegembiraan. Peristiwa agung Hijrah ini kemudian dijadikan titik awal kalender Hijriah pada masa Khalifah Umar bin Khattab RA."
            ),
            ibrah = "Hijrah memadukan ikhtiar perencanaan yang matang dengan tawakal penuh kepada pertolongan Allah.",
            source = "QS. At-Taubah: 40, HR. Bukhari no. 3905"
        ),
        SirahChapter(
            id = "sirah_07_masjid_piagam",
            orderNumber = 7,
            title = "Pembangunan Masjid Nabawi & Piagam Madinah",
            periodLabel = "1 H / 622 M • Madinah",
            summary = "Fondasi masyarakat Madani: membangun masjid sebagai pusat ibadah, mempersaudarakan Muhajirin-Anshar, dan Piagam Madinah.",
            paragraphs = listOf(
                "Langkah pertama Rasulullah SAW setibanya di Madinah adalah membangun Masjid Nabawi sebagai pusat ibadah, pendidikan, musyawarah, dan penguatan ukhuwah umat Islam.",
                "Selanjutnya, beliau mempersaudarakan kaum Muhajirin yang meninggalkan harta benda di Makkah dengan kaum Anshar di Madinah dalam ikatan persaudaraan iman yang tulus dan saling menolong.",
                "Beliau juga menyusun Piagam Madinah (Shahifah Madinah), perjanjian tertulis yang mengatur hak, kewajiban, keadilan sosial, dan hidup berdampingan secara tertib di antara seluruh elemen penduduk Madinah."
            ),
            ibrah = "Peradaban Islam dibangun di atas masjid, persaudaraan yang tulus, dan keadilan hukum bagi seluruh warga.",
            source = "Sirah Ibnu Hisyam & Ar-Rahiq Al-Makhtum"
        ),
        SirahChapter(
            id = "sirah_08_badar_uhud",
            orderNumber = 8,
            title = "Perang Badar Kubra & Pelajaran Uhud",
            periodLabel = "2–3 H • Badar & Uhud",
            summary = "Kemenangan 313 pasukan mukmin di Badar dan pelajaran penting tentang ketaatan pada pimpinan di Bukit Uhud.",
            paragraphs = listOf(
                "Pada 17 Ramadhan tahun ke-2 Hijriah, terjadi Perang Badar Kubra. Dengan jumlah sekitar 313 sahabat dan perlengkapan terbatas, kaum muslimin menghadapi sekitar 1.000 pasukan Quraisy. Rasulullah SAW berdoa dengan khusyuk memohon pertolongan Allah hingga Allah menurunkan bala bantuan para malaikat dan kemenangan gemilang.",
                "Setahun kemudian pada tahun ke-3 Hijriah, Perang Uhud memberi pelajaran sangat berharga bagi umat Islam. Awalnya kaum muslimin unggul, namun ketika sebagian pasukan pemanah meninggalkan pos atas bukit karena mengira perang usai, pasukan musuh melakukan serangan balik.",
                "Meskipun terluka di Uhud, Rasulullah SAW tetap membimbing para sahabat dengan penuh kasih sayang dan keteguhan hingga kaum muslimin kembali bangkit menjaga Madinah."
            ),
            ibrah = "Kemenangan datang dari ketaatan kepada Allah dan Rasul-Nya serta kedisiplinan terhadap amanah tugas.",
            source = "QS. Ali Imran: 123-155, Ar-Rahiq Al-Makhtum"
        ),
        SirahChapter(
            id = "sirah_09_hudaibiyah_fathu",
            orderNumber = 9,
            title = "Perjanjian Hudaibiyah & Fathu Makkah",
            periodLabel = "6–8 H • Hudaibiyah - Makkah",
            summary = "Diplomasi damai Hudaibiyah yang membuka jalan bagi pembebasan Makkah tanpa pertumpahan darah.",
            paragraphs = listOf(
                "Pada tahun ke-6 Hijriah, Rasulullah SAW menandatangani Perjanjian Hudaibiyah dengan Quraisy. Meski sebagian syarat tampak berat di mata manusia, Allah menamainya sebagai 'Fathan Mubina' (kemenangan yang nyata) karena masa damai membuat dakwah Islam tersebar luas hingga ribuan orang masuk Islam dalam dua tahun.",
                "Ketika pihak Quraisy melanggar perjanjian damai, pada Ramadhan tahun ke-8 Hijriah Rasulullah SAW memimpin 10.000 pasukan menuju Makkah. Kota suci itu dibebaskan dengan damai (Fathu Makkah).",
                "Beliau membersihkan 360 berhala di sekitar Ka'bah sambil membacakan ayat kebenaran, dan memaafkan penduduk Makkah dengan ucapan terkenal: 'Pergilah kalian, sesungguhnya kalian bebas.' Sikap pemaaf itu membuat penduduk Makkah berbondong-bondong memeluk Islam."
            ),
            ibrah = "Kemenangan sejati adalah menaklukkan hati manusia dengan akhlak mulia, keadilan, dan keluasan maaf.",
            source = "QS. Al-Fath: 1, HR. Bukhari no. 4287"
        ),
        SirahChapter(
            id = "sirah_10_haji_wada",
            orderNumber = 10,
            title = "Haji Wada' & Wafatnya Rasulullah SAW",
            periodLabel = "10–11 H • Arafah - Madinah",
            summary = "Khutbah perpisahan di Padang Arafah, kesempurnaan agama Islam, dan wasiat terakhir menjelang wafat.",
            paragraphs = listOf(
                "Pada tahun ke-10 Hijriah, Rasulullah SAW menunaikan Haji Wada' (Haji Perpisahan) bersama lebih dari seratus ribu kaum muslimin. Di Padang Arafah, beliau menyampaikan khutbah agung tentang kesucian jiwa dan harta, persamaan derajat manusia tanpa memandang suku atau warna kulit, pemuliaan kaum wanita, serta kewajiban berpegang teguh pada Al-Qur'an dan Sunnah.",
                "Pada hari Arafah tersebut turun firman Allah Surah Al-Maidah ayat 3: 'Pada hari ini telah Kusempurnakan untuk kalian agama kalian, dan telah Kucukupkan kepada kalian nikmat-Ku, dan telah Kuridhai Islam itu jadi agama bagi kalian.'",
                "Pada hari Senin 12 Rabiul Awal tahun 11 Hijriah, setelah berwasiat agar umat senantiasa menjaga shalat dan berbuat baik kepada sesama, Rasulullah SAW wafat di pangkuan Aisyah RA di Madinah, meninggalkan warisan abadi berupa Al-Qur'an dan Sunnah."
            ),
            ibrah = "Tugas kita sebagai umatnya adalah menjaga warisan Al-Qur'an, Sunnah, dan shalat dengan penuh keistiqamahan.",
            source = "QS. Al-Maidah: 3, HR. Muslim no. 1218 & Bukhari no. 4449"
        )
    )
}
