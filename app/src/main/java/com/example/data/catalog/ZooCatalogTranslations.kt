package com.example.data.catalog

// Localized zone titles, category titles, and short subtitles across all 10 supported languages.
fun ZooZone.localizedName(lang: AppLanguage): String = when (lang) {
    AppLanguage.ENGLISH -> defaultName
    AppLanguage.SPANISH -> when (id) {
        "dino_valley" -> "Valle Prehistórico"
        "savanna_plains" -> "Sabana Africana"
        "rainforest" -> "Selva Esmeralda"
        "deep_ocean" -> "Océano de Coral"
        "arctic_tundra" -> "Tundra Ártica"
        else -> "Casa Nocturna de Reptiles"
    }
    AppLanguage.FRENCH -> when (id) {
        "dino_valley" -> "Vallée des Dinosaures"
        "savanna_plains" -> "Savane Africaine"
        "rainforest" -> "Forêt Émeraude"
        "deep_ocean" -> "Océan Corallien"
        "arctic_tundra" -> "Toundra Arctique"
        else -> "Vivarium Nocturne"
    }
    AppLanguage.HINDI -> when (id) {
        "dino_valley" -> "डायनासोर घाटी"
        "savanna_plains" -> "अफ्रीकी सवाना"
        "rainforest" -> "हरा-भरा वर्षावन"
        "deep_ocean" -> "मूंगा महासागर"
        "arctic_tundra" -> "आर्कटिक टुंड्रा"
        else -> "सरीसृप गृह"
    }
    AppLanguage.JAPANESE -> when (id) {
        "dino_valley" -> "恐竜の渓谷"
        "savanna_plains" -> "アフリカン・サバンナ"
        "rainforest" -> "エメラルド熱帯雨林"
        "deep_ocean" -> "サンゴの深海館"
        "arctic_tundra" -> "北極ツンドラ"
        else -> "夜行性爬虫類館"
    }
    AppLanguage.MANDARIN -> when (id) {
        "dino_valley" -> "史前恐龙谷"
        "savanna_plains" -> "非洲大草原"
        "rainforest" -> "翡翠热带雨林"
        "deep_ocean" -> "深海珊瑚馆"
        "arctic_tundra" -> "冰封北极苔原"
        else -> "夜行爬行馆"
    }
    AppLanguage.ARABIC -> when (id) {
        "dino_valley" -> "وادي الديناصورات"
        "savanna_plains" -> "سهول السافانا"
        "rainforest" -> "الغابة الزمردية"
        "deep_ocean" -> "محيط الشعاب المرجانية"
        "arctic_tundra" -> "التندرا القطبية"
        else -> "بيت الزواحف الليلي"
    }
    AppLanguage.GERMAN -> when (id) {
        "dino_valley" -> "Urzeit-Dinosauriertal"
        "savanna_plains" -> "Afrikanische Savanne"
        "rainforest" -> "Smaragd-Regenwald"
        "deep_ocean" -> "Korallen-Ozean"
        "arctic_tundra" -> "Arktische Tundra"
        else -> "Nacht-Reptilienhaus"
    }
    AppLanguage.PORTUGUESE -> when (id) {
        "dino_valley" -> "Vale Pré-Histórico"
        "savanna_plains" -> "Savana Africana"
        "rainforest" -> "Floresta Esmeralda"
        "deep_ocean" -> "Oceano de Corais"
        "arctic_tundra" -> "Tundra Ártica"
        else -> "Casa dos Répteis"
    }
    AppLanguage.ITALIAN -> when (id) {
        "dino_valley" -> "Valle dei Dinosauri"
        "savanna_plains" -> "Savana Africana"
        "rainforest" -> "Foresta Smeraldo"
        "deep_ocean" -> "Oceano Corallino"
        "arctic_tundra" -> "Tundra Artica"
        else -> "Casa dei Rettili"
    }
}

fun SpeciesCategory.localizedTitle(lang: AppLanguage): String = when (lang) {
    AppLanguage.ENGLISH -> defaultTitle
    AppLanguage.SPANISH -> when (id) {
        "dinosaurs" -> "Dinosaurios"
        "big_cats" -> "Grandes Felinos y Sabana"
        "rainforest_birds" -> "Aves Tropicales y Primates"
        "marine_ocean" -> "Maravillas Marinas"
        "arctic_explorers" -> "Exploradores del Ártico"
        else -> "Reptiles y Anfibios"
    }
    AppLanguage.FRENCH -> when (id) {
        "dinosaurs" -> "Dinosaures"
        "big_cats" -> "Grands Félins & Savane"
        "rainforest_birds" -> "Oiseaux Tropicaux & Primates"
        "marine_ocean" -> "Merveilles Marines"
        "arctic_explorers" -> "Explorateurs Arctiques"
        else -> "Reptiles & Amphibiens"
    }
    AppLanguage.HINDI -> when (id) {
        "dinosaurs" -> "डायनासोर"
        "big_cats" -> "बड़ी बिल्लियाँ व सवाना"
        "rainforest_birds" -> "वर्षावन पक्षी व वानर"
        "marine_ocean" -> "समुद्री जीव"
        "arctic_explorers" -> "आर्कटिक जीव"
        else -> "सरीसृप और उभयचर"
    }
    AppLanguage.JAPANESE -> when (id) {
        "dinosaurs" -> "恐竜ワールド"
        "big_cats" -> "大型ネコ科＆サバンナ"
        "rainforest_birds" -> "熱帯の鳥と霊長類"
        "marine_ocean" -> "海洋とサンゴ礁"
        "arctic_explorers" -> "北極の動物たち"
        else -> "爬虫類と両生類"
    }
    AppLanguage.MANDARIN -> when (id) {
        "dinosaurs" -> "恐龙世界"
        "big_cats" -> "大型猫科与草原"
        "rainforest_birds" -> "热带飞鸟与灵长类"
        "marine_ocean" -> "海洋与珊瑚奇观"
        "arctic_explorers" -> "极地探索者"
        else -> "爬行与两栖动物"
    }
    AppLanguage.ARABIC -> when (id) {
        "dinosaurs" -> "الديناصورات"
        "big_cats" -> "السنوريات الكبرى والسافانا"
        "rainforest_birds" -> "طيور الغابة والرئيسيات"
        "marine_ocean" -> "عجائب البحر والشعاب"
        "arctic_explorers" -> "مستكشفو القطب الشمالي"
        else -> "الزواحف والبرمائيات"
    }
    AppLanguage.GERMAN -> when (id) {
        "dinosaurs" -> "Dinosaurier"
        "big_cats" -> "Großkatzen & Savanne"
        "rainforest_birds" -> "Tropenvögel & Primaten"
        "marine_ocean" -> "Meeres- & Riffwunder"
        "arctic_explorers" -> "Arktis-Entdecker"
        else -> "Reptilien & Amphibien"
    }
    AppLanguage.PORTUGUESE -> when (id) {
        "dinosaurs" -> "Dinossauros"
        "big_cats" -> "Grandes Felinos e Savana"
        "rainforest_birds" -> "Aves Tropicais e Primatas"
        "marine_ocean" -> "Maravilhas Marinhas"
        "arctic_explorers" -> "Exploradores do Ártico"
        else -> "Répteis e Anfíbios"
    }
    AppLanguage.ITALIAN -> when (id) {
        "dinosaurs" -> "Dinosauri"
        "big_cats" -> "Grandi Felini e Savana"
        "rainforest_birds" -> "Uccelli Tropicali e Primati"
        "marine_ocean" -> "Meraviglie Marine"
        "arctic_explorers" -> "Esploratori Artici"
        else -> "Rettili e Anfibi"
    }
}

fun SpeciesCategory.localizedSubtitle(lang: AppLanguage): String = when (lang) {
    AppLanguage.ENGLISH -> defaultSubtitle
    AppLanguage.SPANISH -> "Explora ${localizedTitle(lang).lowercase()} con audio guía multilingüe, mapa en vivo y pase gratuito."
    AppLanguage.FRENCH -> "Découvrez ${localizedTitle(lang).lowercase()} avec guide vocal, carte en direct et pass gratuit."
    AppLanguage.HINDI -> "${localizedTitle(lang)} का आनंद लें लाइव मैप, आवाज़ गाइड और निःशुल्क पास के साथ।"
    AppLanguage.JAPANESE -> "${localizedTitle(lang)}を音声ガイド・ライブマップ・無料パスで体験しよう。"
    AppLanguage.MANDARIN -> "畅游${localizedTitle(lang)}，体验语音导览、实时地图与免费电子通行证。"
    AppLanguage.ARABIC -> "استكشف ${localizedTitle(lang)} مع الدليل الصوتي والخريطة الحية والتذكرة المجانية."
    AppLanguage.GERMAN -> "Erlebe ${localizedTitle(lang)} mit Sprachguide, Live-Karte und Gratis-Pass."
    AppLanguage.PORTUGUESE -> "Explore ${localizedTitle(lang).lowercase()} com áudio guia, mapa ao vivo e passe grátis."
    AppLanguage.ITALIAN -> "Esplora ${localizedTitle(lang).lowercase()} con audioguida, mappa live e pass gratuito."
}

fun ZooAnimal.localizedSummary(lang: AppLanguage): String = when (lang) {
    AppLanguage.ENGLISH -> "$defaultName. $defaultDescription"
    AppLanguage.SPANISH -> "$defaultName ($scientificName). Hábitat: $habitatLabel. Estado: $conservationStatus."
    AppLanguage.FRENCH -> "$defaultName ($scientificName). Habitat : $habitatLabel. Statut : $conservationStatus."
    AppLanguage.HINDI -> "$defaultName ($scientificName)। आवास: $habitatLabel।"
    AppLanguage.JAPANESE -> "$defaultName（$scientificName）。生息エリア：$habitatLabel。"
    AppLanguage.MANDARIN -> "$defaultName（$scientificName），栖息地：$habitatLabel。"
    AppLanguage.ARABIC -> "$defaultName ($scientificName). الموطن: $habitatLabel."
    AppLanguage.GERMAN -> "$defaultName ($scientificName). Lebensraum: $habitatLabel."
    AppLanguage.PORTUGUESE -> "$defaultName ($scientificName). Habitat: $habitatLabel."
    AppLanguage.ITALIAN -> "$defaultName ($scientificName). Habitat: $habitatLabel."
}
