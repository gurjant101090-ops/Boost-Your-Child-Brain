package com.example.physics

import com.example.model.SpellingCategory

data class SpellingEntry(
    val word: String,
    val emoji: String,
    val hindiMeaning: String,
    val category: SpellingCategory,
    val trickyWrongSpellings: List<String>
)

object SpellingWordBank {

    val allEntries: List<SpellingEntry> = listOf(
        // FRUITS
        SpellingEntry(
            word = "APPLE",
            emoji = "🍎",
            hindiMeaning = "सेब",
            category = SpellingCategory.FRUITS,
            trickyWrongSpellings = listOf("APLE", "APPEL", "APPPLE", "AAPPLE")
        ),
        SpellingEntry(
            word = "BANANA",
            emoji = "🍌",
            hindiMeaning = "केला",
            category = SpellingCategory.FRUITS,
            trickyWrongSpellings = listOf("BANANNA", "BANNANA", "BANNA", "BANENA")
        ),
        SpellingEntry(
            word = "MANGO",
            emoji = "🥭",
            hindiMeaning = "आम",
            category = SpellingCategory.FRUITS,
            trickyWrongSpellings = listOf("MANGOO", "MENGO", "MANNGO", "MAGO")
        ),
        SpellingEntry(
            word = "ORANGE",
            emoji = "🍊",
            hindiMeaning = "संतरा",
            category = SpellingCategory.FRUITS,
            trickyWrongSpellings = listOf("ORENGE", "ORANG", "ORINGE", "ORNGE")
        ),
        SpellingEntry(
            word = "GRAPES",
            emoji = "🍇",
            hindiMeaning = "अंगूर",
            category = SpellingCategory.FRUITS,
            trickyWrongSpellings = listOf("GRAPS", "GRAEPS", "GREPES", "GRAPEES")
        ),
        SpellingEntry(
            word = "CHERRY",
            emoji = "🍒",
            hindiMeaning = "चेरी",
            category = SpellingCategory.FRUITS,
            trickyWrongSpellings = listOf("CHERY", "CHARRY", "CHERIE", "CHERRRY")
        ),
        SpellingEntry(
            word = "PINEAPPLE",
            emoji = "🍍",
            hindiMeaning = "अनानास",
            category = SpellingCategory.FRUITS,
            trickyWrongSpellings = listOf("PINEAPLE", "PINAPPLE", "PINEAPPEL", "PYNEAPPLE")
        ),
        SpellingEntry(
            word = "STRAWBERRY",
            emoji = "🍓",
            hindiMeaning = "स्ट्रॉबेरी",
            category = SpellingCategory.FRUITS,
            trickyWrongSpellings = listOf("STRAWBERY", "STAWBERRY", "STRAWBARY", "STREWBERRY")
        ),
        SpellingEntry(
            word = "WATERMELON",
            emoji = "🍉",
            hindiMeaning = "तरबूज",
            category = SpellingCategory.FRUITS,
            trickyWrongSpellings = listOf("WATERMELEN", "WATERMELLON", "WATRMELON", "WATERMALON")
        ),
        SpellingEntry(
            word = "PAPAYA",
            emoji = "🍈",
            hindiMeaning = "पपीता",
            category = SpellingCategory.FRUITS,
            trickyWrongSpellings = listOf("PAPYA", "PAPPAYA", "PAPAIYA", "PEPAYA")
        ),

        // ANIMALS
        SpellingEntry(
            word = "ELEPHANT",
            emoji = "🐘",
            hindiMeaning = "हाथी",
            category = SpellingCategory.ANIMALS,
            trickyWrongSpellings = listOf("ELEPHENT", "ELIPHANT", "ELEFANT", "ELEPHNT")
        ),
        SpellingEntry(
            word = "LION",
            emoji = "🦁",
            hindiMeaning = "शेर",
            category = SpellingCategory.ANIMALS,
            trickyWrongSpellings = listOf("LIEN", "LIONN", "LYON", "LOIN")
        ),
        SpellingEntry(
            word = "TIGER",
            emoji = "🐯",
            hindiMeaning = "बाघ",
            category = SpellingCategory.ANIMALS,
            trickyWrongSpellings = listOf("TIGRE", "TIGAR", "TYGER", "TIGGER")
        ),
        SpellingEntry(
            word = "MONKEY",
            emoji = "🐒",
            hindiMeaning = "बंदर",
            category = SpellingCategory.ANIMALS,
            trickyWrongSpellings = listOf("MONKY", "MONKIE", "MANKEY", "MONKAY")
        ),
        SpellingEntry(
            word = "GIRAFFE",
            emoji = "🦒",
            hindiMeaning = "जिराफ़",
            category = SpellingCategory.ANIMALS,
            trickyWrongSpellings = listOf("GIRAFE", "GIRAFF", "JIRAFFE", "GERAFFE")
        ),
        SpellingEntry(
            word = "RABBIT",
            emoji = "🐇",
            hindiMeaning = "खरगोश",
            category = SpellingCategory.ANIMALS,
            trickyWrongSpellings = listOf("RABIT", "RABBITE", "RABBET", "RABIIT")
        ),
        SpellingEntry(
            word = "ZEBRA",
            emoji = "🦓",
            hindiMeaning = "ज़ेबरा",
            category = SpellingCategory.ANIMALS,
            trickyWrongSpellings = listOf("ZEBRAH", "ZEBERA", "ZIBRA", "ZEBBRA")
        ),
        SpellingEntry(
            word = "DOLPHIN",
            emoji = "🐬",
            hindiMeaning = "डॉल्फ़िन",
            category = SpellingCategory.ANIMALS,
            trickyWrongSpellings = listOf("DOLFIN", "DOLPHEN", "DOLPHINE", "DOPLHIN")
        ),
        SpellingEntry(
            word = "KANGAROO",
            emoji = "🦘",
            hindiMeaning = "कंगारू",
            category = SpellingCategory.ANIMALS,
            trickyWrongSpellings = listOf("KANGARO", "KANGEROO", "KANGROO", "KANGARRO")
        ),
        SpellingEntry(
            word = "TORTOISE",
            emoji = "🐢",
            hindiMeaning = "कछुआ",
            category = SpellingCategory.ANIMALS,
            trickyWrongSpellings = listOf("TORTOIS", "TORTIOSE", "TORTISE", "TORTOSE")
        ),

        // VEGETABLES
        SpellingEntry(
            word = "CARROT",
            emoji = "🥕",
            hindiMeaning = "गाजर",
            category = SpellingCategory.VEGETABLES,
            trickyWrongSpellings = listOf("CAROT", "CARROTT", "CARRET", "CAAROT")
        ),
        SpellingEntry(
            word = "POTATO",
            emoji = "🥔",
            hindiMeaning = "आलू",
            category = SpellingCategory.VEGETABLES,
            trickyWrongSpellings = listOf("POTATOE", "POTATOO", "PATATO", "POTTATO")
        ),
        SpellingEntry(
            word = "TOMATO",
            emoji = "🍅",
            hindiMeaning = "टमाटर",
            category = SpellingCategory.VEGETABLES,
            trickyWrongSpellings = listOf("TOMATOE", "TOMATOO", "TOMETTO", "TOMMATO")
        ),
        SpellingEntry(
            word = "ONION",
            emoji = "🧅",
            hindiMeaning = "प्याज़",
            category = SpellingCategory.VEGETABLES,
            trickyWrongSpellings = listOf("ONOIN", "ONIEN", "ONNION", "ONIUN")
        ),
        SpellingEntry(
            word = "BROCCOLI",
            emoji = "🥦",
            hindiMeaning = "ब्रोकली",
            category = SpellingCategory.VEGETABLES,
            trickyWrongSpellings = listOf("BROCOLI", "BROCCOLII", "BROCCALI", "BROCOLLI")
        ),
        SpellingEntry(
            word = "SPINACH",
            emoji = "🥬",
            hindiMeaning = "पालक",
            category = SpellingCategory.VEGETABLES,
            trickyWrongSpellings = listOf("SPINICH", "SPINCH", "SPINNACH", "SPINASH")
        ),
        SpellingEntry(
            word = "CUCUMBER",
            emoji = "🥒",
            hindiMeaning = "खीरा",
            category = SpellingCategory.VEGETABLES,
            trickyWrongSpellings = listOf("CUCUMBR", "CUCAMBER", "CUCUMBERR", "CUKUMBER")
        ),
        SpellingEntry(
            word = "PUMPKIN",
            emoji = "🎃",
            hindiMeaning = "कद्दू",
            category = SpellingCategory.VEGETABLES,
            trickyWrongSpellings = listOf("PUMKIN", "PUMPKEN", "PUMPKINN", "PAMPKIN")
        ),
        SpellingEntry(
            word = "EGGPLANT",
            emoji = "🍆",
            hindiMeaning = "बैंगन",
            category = SpellingCategory.VEGETABLES,
            trickyWrongSpellings = listOf("EGPLANT", "EGGPLENT", "EGGPLNT", "EGGPLANTT")
        ),
        SpellingEntry(
            word = "RADISH",
            emoji = "🫜",
            hindiMeaning = "मूली",
            category = SpellingCategory.VEGETABLES,
            trickyWrongSpellings = listOf("RADDISH", "RADESH", "REDISH", "RADISSH")
        ),

        // BIRDS
        SpellingEntry(
            word = "PEACOCK",
            emoji = "🦚",
            hindiMeaning = "मोर",
            category = SpellingCategory.BIRDS,
            trickyWrongSpellings = listOf("PEACOK", "PEECOCK", "PEACOC", "PEACOCKK")
        ),
        SpellingEntry(
            word = "PARROT",
            emoji = "🦜",
            hindiMeaning = "तोता",
            category = SpellingCategory.BIRDS,
            trickyWrongSpellings = listOf("PAROT", "PARROTT", "PERROT", "PARRUT")
        ),
        SpellingEntry(
            word = "EAGLE",
            emoji = "🦅",
            hindiMeaning = "बाज़",
            category = SpellingCategory.BIRDS,
            trickyWrongSpellings = listOf("EAGEL", "EEGLE", "EAGL", "EAGLEE")
        ),
        SpellingEntry(
            word = "PIGEON",
            emoji = "🕊️",
            hindiMeaning = "कबूतर",
            category = SpellingCategory.BIRDS,
            trickyWrongSpellings = listOf("PIGON", "PIGEAN", "PIDGEON", "PEGEON")
        ),
        SpellingEntry(
            word = "SPARROW",
            emoji = "🐦",
            hindiMeaning = "गौरैया",
            category = SpellingCategory.BIRDS,
            trickyWrongSpellings = listOf("SPAROW", "SPERROW", "SPARO", "SPARROWW")
        ),
        SpellingEntry(
            word = "PENGUIN",
            emoji = "🐧",
            hindiMeaning = "पेंगुइन",
            category = SpellingCategory.BIRDS,
            trickyWrongSpellings = listOf("PINGUIN", "PENGUEN", "PENGUN", "PENGGUIN")
        ),
        SpellingEntry(
            word = "FLAMINGO",
            emoji = "🦩",
            hindiMeaning = "राजहंस",
            category = SpellingCategory.BIRDS,
            trickyWrongSpellings = listOf("FLAMINGGO", "FLEMINGO", "FLAMNGO", "FLAMINGOE")
        ),
        SpellingEntry(
            word = "OSTRICH",
            emoji = "🦤",
            hindiMeaning = "शुतुरमुर्ग",
            category = SpellingCategory.BIRDS,
            trickyWrongSpellings = listOf("OSTRITCH", "OSTRCH", "OSTRESH", "OSTRICCH")
        ),
        SpellingEntry(
            word = "SWAN",
            emoji = "🦢",
            hindiMeaning = "हंस",
            category = SpellingCategory.BIRDS,
            trickyWrongSpellings = listOf("SWANN", "SWAAN", "SWEN", "SWON")
        ),
        SpellingEntry(
            word = "OWL",
            emoji = "🦉",
            hindiMeaning = "उल्लू",
            category = SpellingCategory.BIRDS,
            trickyWrongSpellings = listOf("OWLL", "OOWL", "OLW", "AWL")
        ),

        // DAYS OF THE WEEK
        SpellingEntry(
            word = "MONDAY",
            emoji = "📅",
            hindiMeaning = "सोमवार",
            category = SpellingCategory.DAYS,
            trickyWrongSpellings = listOf("MONDEY", "MUNDY", "MONNDAY", "MODAY")
        ),
        SpellingEntry(
            word = "TUESDAY",
            emoji = "📆",
            hindiMeaning = "मंगलवार",
            category = SpellingCategory.DAYS,
            trickyWrongSpellings = listOf("TEUSDAY", "TUSDAY", "TUESDEY", "TUSSDAY")
        ),
        SpellingEntry(
            word = "WEDNESDAY",
            emoji = "📅",
            hindiMeaning = "बुधवार",
            category = SpellingCategory.DAYS,
            trickyWrongSpellings = listOf("WENESDAY", "WEDNSDAY", "WEDNESDEY", "WEDENSDAY")
        ),
        SpellingEntry(
            word = "THURSDAY",
            emoji = "🗓️",
            hindiMeaning = "गुरुवार",
            category = SpellingCategory.DAYS,
            trickyWrongSpellings = listOf("THUSDAY", "THURSDY", "THIRSDAY", "THURSDEY")
        ),
        SpellingEntry(
            word = "FRIDAY",
            emoji = "📅",
            hindiMeaning = "शुक्रवार",
            category = SpellingCategory.DAYS,
            trickyWrongSpellings = listOf("FRIDEY", "FRYDAY", "FRIDAYY", "FRIEDAY")
        ),
        SpellingEntry(
            word = "SATURDAY",
            emoji = "📆",
            hindiMeaning = "शनिवार",
            category = SpellingCategory.DAYS,
            trickyWrongSpellings = listOf("SATURDEY", "SATRDAY", "SATARDAY", "SATERDAY")
        ),
        SpellingEntry(
            word = "SUNDAY",
            emoji = "☀️",
            hindiMeaning = "रविवार",
            category = SpellingCategory.DAYS,
            trickyWrongSpellings = listOf("SUNDEY", "SONDAY", "SUNNDAY", "SUNDAYY")
        ),

        // MONTHS OF THE YEAR
        SpellingEntry(
            word = "JANUARY",
            emoji = "❄️",
            hindiMeaning = "जनवरी",
            category = SpellingCategory.MONTHS,
            trickyWrongSpellings = listOf("JANURY", "JANURAY", "JANUERY", "JANARY")
        ),
        SpellingEntry(
            word = "FEBRUARY",
            emoji = "🗓️",
            hindiMeaning = "फरवरी",
            category = SpellingCategory.MONTHS,
            trickyWrongSpellings = listOf("FEBUARY", "FEBRUARYY", "FEBRURY", "FEBRARY")
        ),
        SpellingEntry(
            word = "MARCH",
            emoji = "🌸",
            hindiMeaning = "मार्च",
            category = SpellingCategory.MONTHS,
            trickyWrongSpellings = listOf("MARCHH", "MARSH", "MARHC", "MEARCH")
        ),
        SpellingEntry(
            word = "APRIL",
            emoji = "🌷",
            hindiMeaning = "अप्रैल",
            category = SpellingCategory.MONTHS,
            trickyWrongSpellings = listOf("APRILL", "APREL", "APPRIL", "APRILE")
        ),
        SpellingEntry(
            word = "MAY",
            emoji = "☀️",
            hindiMeaning = "मई",
            category = SpellingCategory.MONTHS,
            trickyWrongSpellings = listOf("MAYY", "MAE", "MEY", "MAAY")
        ),
        SpellingEntry(
            word = "JUNE",
            emoji = "🏖️",
            hindiMeaning = "जून",
            category = SpellingCategory.MONTHS,
            trickyWrongSpellings = listOf("JUNEE", "JOON", "JUNN", "JEUNE")
        ),
        SpellingEntry(
            word = "JULY",
            emoji = "☔",
            hindiMeaning = "जुलाई",
            category = SpellingCategory.MONTHS,
            trickyWrongSpellings = listOf("JULYY", "JULIE", "JULLY", "JULAI")
        ),
        SpellingEntry(
            word = "AUGUST",
            emoji = "🗓️",
            hindiMeaning = "अगस्त",
            category = SpellingCategory.MONTHS,
            trickyWrongSpellings = listOf("AUGEST", "AUGST", "AUGUEST", "AUGUSTT")
        ),
        SpellingEntry(
            word = "SEPTEMBER",
            emoji = "🍂",
            hindiMeaning = "सितंबर",
            category = SpellingCategory.MONTHS,
            trickyWrongSpellings = listOf("SEPTMBER", "SEPTEMBR", "SEPTAMBER", "SABTEMBER")
        ),
        SpellingEntry(
            word = "OCTOBER",
            emoji = "🎃",
            hindiMeaning = "अक्टूबर",
            category = SpellingCategory.MONTHS,
            trickyWrongSpellings = listOf("OCTOBAR", "OCTOBR", "OCTOMBER", "OKTOBER")
        ),
        SpellingEntry(
            word = "NOVEMBER",
            emoji = "🪔",
            hindiMeaning = "नवंबर",
            category = SpellingCategory.MONTHS,
            trickyWrongSpellings = listOf("NOVEMBR", "NOVAMBER", "NOVMBER", "NOVEMBERR")
        ),
        SpellingEntry(
            word = "DECEMBER",
            emoji = "🎄",
            hindiMeaning = "दिसंबर",
            category = SpellingCategory.MONTHS,
            trickyWrongSpellings = listOf("DECEMBR", "DESEMBER", "DECMBER", "DECAMBER")
        )
    )

    fun entriesFor(category: SpellingCategory): List<SpellingEntry> {
        return if (category == SpellingCategory.ALL_MIX) {
            allEntries
        } else {
            allEntries.filter { it.category == category }
        }
    }
}
