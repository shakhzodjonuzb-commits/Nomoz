package com.example.data.model

enum class PostureType {
    NIYAT,
    TAKBIR,
    QIYAM,
    RUKU,
    QAVMAH, // stand up from ruku
    SAJDAH,
    JALSAH, // sitting between sajdahs
    QADAH, // final sitting
    SALAM
}

data class TahoratStep(
    val id: Int,
    val titleLatin: String,
    val titleCyrillic: String,
    val descLatin: String,
    val descCyrillic: String,
    val iconName: String
)

data class NamozStep(
    val stepNo: Int,
    val posture: PostureType,
    val titleLatin: String,
    val titleCyrillic: String,
    val arabic: String,
    val translitLatin: String,
    val translitCyrillic: String,
    val descLatin: String,
    val descCyrillic: String
)

data class PrayerTypeInfo(
    val id: String,
    val nameLatin: String,
    val nameCyrillic: String,
    val rakatsLatin: String,
    val rakatsCyrillic: String,
    val steps: List<NamozStep>
)

object StaticPrayerData {

    val tahoratSteps = listOf(
        TahoratStep(
            1,
            "1. Niyyat va qo'llarni yuvish",
            "1. Ният ва қўлларни ювиш",
            "Niyyat qilinadi: 'Tahorat olmoqlikni niyat qildim'. Qo'llar tirsakgacha 3 marta yaxshilab yuviladi.",
            "Ният қилинади: 'Таҳорат олмоқликни ният қилдим'. Қўллар тирсакгача 3 марта яхшилаб ювилади.",
            "hands"
        ),
        TahoratStep(
            2,
            "2. Og'iz chayqash",
            "2. Оғиз чайқаш",
            "O'ng qo'l bilan og'izga suv solib, 3 marta og'iz tozalab chayqaladi.",
            "Ўнг қўл билан оғизга сув солиб, 3 марта оғиз тозалаб чайқалади.",
            "mouth"
        ),
        TahoratStep(
            3,
            "3. Burun chayqash",
            "3. Бурун чайқаш",
            "O'ng qo'l bilan burunga 3 marta suv tortib, chap qo'l bilan burun qoqiladi.",
            "Ўнг қўл билан бурунга 3 марта сув тортиб, чап қўл билан бурун қоқилади.",
            "nose"
        ),
        TahoratStep(
            4,
            "4. Yuzni yuvish",
            "4. Юзни ювиш",
            "Yuz peshona soch boshlangan joyidan boshlab, dahan ostigacha va ikki quloq yumshog'igacha 3 marta yuviladi.",
            "Юз пешона соч бошланган жойидан бошлаб, даҳан остигача ва икки қулоқ юмшоғигача 3 марта ювилади.",
            "face"
        ),
        TahoratStep(
            5,
            "5. Qo'llarni chiganoq bilan qo'shib yuvish",
            "5. Қўлларни чиганоқ билан қўшиб ювиш",
            "Avval o'ng qo'l, so'ngra chap qo'l chiganoqlari (tirsaklar) bilan qo'shib 3 marta yuviladi.",
            "Аввал ўнг қўл, сўнгра чап қўл чиганоқлари (тирсаклар) билан қўшиб 3 марта ювилади.",
            "arms"
        ),
        TahoratStep(
            6,
            "6. Boshga masx tortish",
            "6. Бошга масҳ тортиш",
            "Qo'llar ho'llanib, boshning to'rtdan bir qismiga yoki hammasiga 1 marta masx tortiladi.",
            "Қўллар ҳўлланиб, бошнинг тўртдан бир қисмига ёки ҳаммасига 1 марта масҳ тортилади.",
            "head"
        ),
        TahoratStep(
            7,
            "7. Quloqlarga masx tortish",
            "7. Қулоқларга масҳ тортиш",
            "Ho'l ko'rsatkich barmoq bilan quloq ichi, bosh barmoq bilan esa quloq orqasi masx qilinadi.",
            "Ҳўл кўрсаткич бармоқ билан қулоқ ичи, бош бармоқ билан эса қулоқ орқаси масҳ қилинади.",
            "ears"
        ),
        TahoratStep(
            8,
            "8. Oyoqlarni yuvish",
            "8. Оёқларни ювиш",
            "Avval o'ng oyoq, keyin chap oyoq to'piqlari bilan birga barmoqlar orasini ishqalab 3 marta yuviladi.",
            "Аввал ўнг оёқ, кейин чап оёқ тўпиқлари билан бирга бармоқлар орасини ишқалаб 3 марта ювилади.",
            "feet"
        )
    )

    val rulesLatin = listOf(
        "Tahoratli bo'lish (poklik)",
        "Badan, kiyim va namoz o'qiladigan joyning najosatdan pok bo'lishi",
        "Avratni berkitish (Erkaklar kindikdan tizza ostigacha, Ayollar yuz, ikki qo'l panjasi va oyoq panjasidan tashqari butun badan)",
        "Qiblaga yuzlanib turish",
        "Vaqtning kirishi",
        "Niyyat qilish"
    )

    val rulesCyrillic = listOf(
        "Таҳоратли бўлиш (поклик)",
        "Бадан, кийим ва намоз ўқиладиган жойнинг нажосатдан пок бўлиши",
        "Авратни беркитиш (Еркаклар киндикдан тизза остигача, Аёллар юз, икки қўл панжаси ва оёқ панжасидан ташқари бутун бадан)",
        "Қиблага юзланиб туриш",
        "Вақтнинг кириши",
        "Ният қилиш"
    )

    // Selection of daily Offline verses
    val offlineVersesLatin = listOf(
        "\"Albatta, namoz mo'minlarga vaqtida farz qilingandir.\" (Niso surasi, 103-oyat)",
        "\"Sizga kitobdan vahiy qilingan narsani tilovat qiling va namozni komil ado eting.\" (Ankabut surasi, 45-oyat)",
        "\"Sajda qil va yaqinlash.\" (Alaq surasi, 19-oyat)",
        "\"Sabr va namoz ila sadoqat ko'rsatib yordam so'rang.\" (Baqara surasi, 45-oyat)"
    )

    val offlineVersesCyrillic = listOf(
        "\"Албатта, намоз мўминларга вақтида фарз қилингандир.\" (Низо сураси, 103-оят)",
        "\"Сизга китобдан ваҳий қилинган нарсани тиловат қилинг ва намозни комил адо этинг.\" (Анкабут сураси, 45-оят)",
        "\"Сажда қил ва яқинлаш.\" (Алақ сураси, 19-оят)",
        "\"Сабр ва намоз ила садоқат кўрсатиб ёрдам сўранг.\" (Бақара сураси, 45-оят)"
    )

    val regularDuas = listOf(
        Triple(
            "Sano duosi (Subhanaka)",
            "Сано дуоси (Субҳанака)",
            "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ وَتَبَارَكَ اسْمُكَ وَتَعَالَى جَدُّكَ وَلَا إِلَهَ غَيْرُكَ\n\n\"Subhanakallahumma va bihamdika va tabarokas mukashaf va ta'ala jadduka va la ilaha g'oyruk.\"\n\nMa'nosi: \"Allohim, seni poklab yod etaman, senga hamd aytaman, Isming barakotlidir...\""
        ),
        Triple(
            "Attahiyyat duosi",
            "Аттаҳийят дуоси",
            "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ\n\n\"Attahiyyatu lillahi vas-solavatu vat-toyyibat, assalamu alayka ayyuhan-nabiyyu va rohmatullohi va borokatuh...\"\n\nMa'nosi: \"Butun hurmat, ibodat va pokiza so'zlar Alloh uchundir. Ey Rasululloh, senga salom, Allohning rahmat va barakoti bo'lsin...\""
        )
    )

    val prayerTypes = listOf(
        PrayerTypeInfo(
            id = "bomdod_sunnat",
            nameLatin = "Bomdod namozi (Sunnat)",
            nameCyrillic = "Бомдод намози (Суннат)",
            rakatsLatin = "2 rakat sunnat",
            rakatsCyrillic = "2 ракат суннат",
            steps = listOf(
                NamozStep(
                    1, PostureType.NIYAT,
                    "Niyyat qilish", "Ният қилиш",
                    "نَوَيْتُ أَنْ أُصَلِّيَ رَكْعَتَيْ صَلَاةِ الْفَجْرِ سُنَّةً لِلَّهِ تَعَالَى مُتَوَجِّهًا إِلَى الْقِبْلَةِ",
                    "Niyyat qildim: 'Alloh roziligi uchun qiblaga yuzlanib, bomdod namozining ikki rakat sunnatini o'qishlikni niyat qildim'.",
                    "Ният қилдим: 'Аллоҳ розилиги учун қиблага юзланиб, бомдод намозининг икки ракат суннатини ўқишликни ният қилдим'.",
                    "Niyyat dildan qilinadi va qiblaga qarab tik turiladi.",
                    "Ният дилдан қилинади ва қиблага қараб тик турилади."
                ),
                NamozStep(
                    2, PostureType.TAKBIR,
                    "Iftitoh takbiri", "Ифтитоҳ такбири",
                    "اللَّهُ أَكْبَرُ",
                    "Allahu Akbar",
                    "Аллоҳу Акбар",
                    "Erkaklar qo'llarni quloq qumshog'iga tekizadi, Ayollar esa ko'krak tekisligida panjalarni ochib tekizadi. So'ng 'Allahu Akbar' deb qo'llarni bog'laydi.",
                    "Еркаклар қўлларни қулоқ қумшоғига текизади, Аёллар еса кўкрак текислигида панжаларни очиб текизади. Сўнг 'Аллоҳу Акбар' деб қўлларни боғлайди."
                ),
                NamozStep(
                    3, PostureType.QIYAM,
                    "Qiyom va Qiroat", "Қиём ва Қироат",
                    "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ. الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ...",
                    "Sano, Fotiha surasi va bitta qo'shimcha sura (Ixlos, Kavsar yoki boshqa sura o'qiladi).",
                    "Сано, Фотиҳа сураси ва битта қўшимча сура (Ихлос, Кавсар ёки бошқа сура ўқилади).",
                    "Erkaklar qo'llarni kindik ostida bog'laydi (o'ng qo'lni chap ustiga qilib), Ayollar esa ko'krak ustida panjalarini tutadi. Ko'z sajda qilinadigan joyga qaratiladi.",
                    "Еркаклар қўлларни киндик остида боғлайди (ўнг қўлни чап устига қилиб), Аёллар еса кўкрак устида панжаларини тутади. Кўз сажда қилинадиган жойга қаратилади."
                ),
                NamozStep(
                    4, PostureType.RUKU,
                    "Ruku (Egilish)", "Руку (Эгилиш)",
                    "سُبْحَانَ رَبِّيَ الْعَظِيمِ",
                    "Subhana Robbiyal 'Azim (3 marta aytiladi)",
                    "Субҳана Роббиял 'Азим (3 марта айтилади)",
                    "Tirsaklar va orqa tekis burchak ostida egiladi. Ko'z oyoq barmoqlariga qaraladi. Ayollar ozgina egiladilar, tizzalarini bukmaydilar.",
                    "Тирсаклар ва орқа текис бурчак остида эгилади. Кўз оёқ бармоқларига қаралади. Аёллар озгина эгиладилар, тиззаларини букмайдилар."
                ),
                NamozStep(
                    5, PostureType.QAVMAH,
                    "Qavmah (Tik turish)", "Қавмаҳ (Тик туриш)",
                    "سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ. رَبَّنَا وَلَكَ الْحَمْدُ",
                    "Sami'allahu liman hamidah. Robbana va lakal hamd.",
                    "Сами'аллоҳу лиман ҳамидаҳ. Роббана ва лакал ҳамд.",
                    "Rukudan tik qaddini ko'taradi va bir muddat tik turadi.",
                    "Рукудан тик қаддини кўтаради ва бир муддат тик туради."
                ),
                NamozStep(
                    6, PostureType.SAJDAH,
                    "Birinchi Sajda", "Биринчи Сажда",
                    "سُبْحَانَ رَبِّيَ الْأَعْلَى",
                    "Subhana Robbiyal A'la (3 marta)",
                    "Субҳана Роббиял А'ла (3 марта)",
                    "Tiz cho'kib, peshona hamda burun sajda nuqtasiga tekkiziladi. Erkaklar tirsaklarini yerga tekizmaydi, Ayollar esa tirsaklarini tanaga yopishtiradilar.",
                    "Тиз чўкиб, пешона ҳамда бурун сажда нуқтасига теккизилади. Еркаклар тирсакларини ерга текизмайди, Аёллар еса тирсакларини танага ёпиштирадилар."
                ),
                NamozStep(
                    7, PostureType.JALSAH,
                    "Jalsah (O'tirish)", "Жалсаҳ (Ўтириш)",
                    "اللَّهُمَّ اغْفِرْ لِي",
                    "Allohummaghfirli (Allohim meni mag'firat qil)",
                    "Аллоҳуммағфирли (Аллоҳим мени мағфират қил)",
                    "Sajdadan qad ko'tarib tizzalar ustida qo'llarni tutgan holda biroz o'tiriladi.",
                    "Саждадан қад кўтариб тиззалар устида қўлларни тутган ҳолда бироз ўтирилади."
                ),
                NamozStep(
                    8, PostureType.SAJDAH,
                    "Ikkinchi Sajda", "Иккинчи Сажда",
                    "سُبْحَانَ رَبِّيَ الْأَعْلَى",
                    "Subhana Robbiyal A'la (3 marta aytiladi)",
                    "Субҳана Роббиял А'ла (3 марта айтилади)",
                    "Birinchi sajdadek bajariladi, so'ng ikkinchi rakatga turiladi (yoki turishdan oldin niyatga ko'ra davom etiladi).",
                    "Биринчи саждадек бажарилади, сўнг иккинчи ракатга турилади (ёки туришдан олдин ниятга кўра давом этилади)."
                ),
                NamozStep(
                    9, PostureType.QADAH,
                    "Tashahhud (Final o'tirish)", "Ташаҳҳуд (Финал ўтириш)",
                    "التَّحِيَّاتُ لِلَّهِ... اللَّهُمَّ صَلِّ عَلَى...",
                    "Attahiyyat, Salovat va Duo (Robbana atina) o'qiladi.",
                    "Аттаҳийят, Саловат ва Дуо (Роббана атина) ўқилади.",
                    "Chap oyoq ustiga o'tirib o'ng oyoq tik tutiladi (Erkaklar). Ayollar oyoqlarini o'ng tomonga chiqarib yerga o'tiradilar. Barmoqlar tizza ustida erkin qo'yiladi.",
                    "Чап оёқ устига ўтириб ўнг оёқ тик тутилади (Еркаклар). Аёллар оёқларини ўнг томонга чиқариб ерга ўтирадилар. Бармоқлар тизза устида эркин қўйилади."
                ),
                NamozStep(
                    10, PostureType.SALAM,
                    "Salam (O'ng va Chapga)", "Салом (Ўнг ва Чапга)",
                    "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
                    "Assalamu alaykum va rohmatulloh",
                    "Ассаламу алайкум ва роҳматуллоҳ",
                    "Avval boshni o'ng yelkaga qaratib 'Assalamu alaykum...' deyiladi, so'ngra chap tomonga bo'yin buriladi.",
                    "Аввал бошни ўнг елкага қаратиб 'Ассаламу алайкум...' дейилади, сўнгра чап томонга бўйин бурилади."
                )
            )
        )
    )
}
