package com.sokkarmama.app.data

enum class Verdict { GREEN, AMBER, RED }

enum class Category(val darija: String) {
    FRUIT("الفواكه"), VEG("الخضرة"), LEGUME("القطاني"), DISH("الماكلة"), DRINK("الشراب")
}

/**
 * One food Mom can ask about.
 * [aliases] are written WITHOUT the leading "ال" so they also match "الدلاح", "بالدلاح", etc.
 * [gi] is the glycemic index (glucose = 100) from published tables (Harvard Health / University of Sydney),
 * or null when there is no single reliable value (mixed Moroccan dishes).
 *
 * IMPORTANT: every verdict, reason and tip here is general guidance and must be reviewed by
 * Mom's doctor or a dietitian before the app is used for real.
 */
data class Food(
    val id: String,
    val name: String,
    val french: String,
    val aliases: List<String>,
    val category: Category,
    val verdict: Verdict,
    val gi: Int?,
    val reason: String,
    val tip: String
)

/** The verdict Mom sees: the caregiver's override if one is set, otherwise the default. */
fun Food.verdictNow(): Verdict =
    Store.data.value.foodOverrides[id]?.let { runCatching { Verdict.valueOf(it) }.getOrNull() } ?: verdict

object Foods {
    val all: List<Food> = listOf(
        // ---- Fruits ----
        Food("apple", "التفاح", "Pomme", listOf("تفاح", "تفاحه"), Category.FRUIT, Verdict.GREEN, 36,
            "التفاح كيطلّع السكر بشوية، وفيه الألياف.", "تفاحة وحدة صغيرة، كوليها بقشرتها."),
        Food("pear", "البوعويد", "Poire", listOf("بوعويد", "انجاص", "لنجاص"), Category.FRUIT, Verdict.GREEN, 33,
            "البوعويد كيطلّع السكر بشوية.", "وحدة صغيرة فالنهار."),
        Food("orange", "الليمون (اللتشين)", "Orange", listOf("ليمون", "لتشين", "برتقال"), Category.FRUIT, Verdict.GREEN, 43,
            "الليمون كامل مزيان، فيه الألياف.", "كوليه حبة، وماشي عصير."),
        Food("peach", "الخوخ", "Pêche", listOf("خوخ", "خوخه"), Category.FRUIT, Verdict.GREEN, 42,
            "الخوخ كيطلّع السكر بشوية.", "حبة وحدة فالمرة."),
        Food("grapes", "العنب", "Raisin", listOf("عنب"), Category.FRUIT, Verdict.AMBER, 46,
            "العنب حلو، والناس كياكلو منو بزاف بلا ما يحسّو.", "شي 10 حبات برك، ماشي العنقود كامل."),
        Food("banana", "البنان", "Banane", listOf("بنان", "موز", "بانان"), Category.FRUIT, Verdict.AMBER, 51,
            "البنان فيه سكر أكثر من فواكه أخرى، خصوصاً ملي كيكون طايب بزاف.", "نص بنانة، وماشي طايبة بزاف."),
        Food("mango", "المانگا", "Mangue", listOf("مانكا", "مانجا", "منكا"), Category.FRUIT, Verdict.AMBER, 51,
            "المانگا حلوة بزاف.", "شي طرف صغير برك."),
        Food("pineapple", "الأناناس", "Ananas", listOf("اناناس", "انناس"), Category.FRUIT, Verdict.AMBER, 59,
            "الأناناس متوسط فالسكر.", "شي طرفين صغار، من بعد الماكلة."),
        Food("dates", "التمر", "Dattes", listOf("تمر", "تمرات", "تمره"), Category.FRUIT, Verdict.AMBER, 42,
            "التمر حلو بزاف، والمؤشر ديالو كيتبدّل على حساب النوع وواش يابس.", "جوج تمرات برك، ماشي بوحدهم."),
        Food("watermelon", "الدلاح", "Pastèque", listOf("دلاح", "دلاحه"), Category.FRUIT, Verdict.AMBER, 76,
            "المؤشر عالي، ولكن الدلاح فيه بزاف ديال الما، داكشي علاش طرف صغير ما كيطلّعش السكر بزاف.",
            "طرف واحد قد الكف، من بعد الماكلة، ماشي بوحدو."),
        Food("figs_dry", "الكرموس اليابس", "Figues sèches", listOf("كرموس يابس", "شريحه"), Category.FRUIT, Verdict.RED, null,
            "الكرموس اليابس فيه السكر بزاف ومجموع.", "إلا بغيتي، حبة وحدة برك."),

        // ---- Vegetables ----
        Food("tomato", "مطيشة", "Tomate", listOf("مطيشه", "طماطم"), Category.VEG, Verdict.GREEN, null,
            "المطيشة ما كتطلّعش السكر.", "كوليها بلا خوف، فالشلاضة ولا الطاجين."),
        Food("cucumber", "الخيار", "Concombre", listOf("خيار"), Category.VEG, Verdict.GREEN, null,
            "الخيار فيه غير الما والألياف.", "مزيان فالشلاضة."),
        Food("zucchini", "القرعة", "Courgette", listOf("قرعه", "كرعه", "قرع"), Category.VEG, Verdict.GREEN, null,
            "القرعة خضرة خفيفة على السكر.", "زيديها فالطاجين والكسكسو."),
        Food("eggplant", "الدنجال", "Aubergine", listOf("دنجال", "بادنجان", "زعلوك"), Category.VEG, Verdict.GREEN, null,
            "الدنجال خفيف على السكر.", "الزعلوك مزيان، غير بشوية ديال الزيت."),
        Food("lettuce", "الخص", "Laitue", listOf("شلاضه", "سلاطه", "خص ديال"), Category.VEG, Verdict.GREEN, null,
            "الخص والشلاضة ما كيطلّعوش السكر.", "بداي بيها الماكلة."),
        Food("carrot", "خيزو", "Carotte", listOf("خيزو", "جزر"), Category.VEG, Verdict.GREEN, 39,
            "خيزو كيطلّع السكر بشوية.", "مزيان طايب ولا مبشور فالشلاضة."),
        Food("onion", "البصلة", "Oignon", listOf("بصله", "بصل"), Category.VEG, Verdict.GREEN, null,
            "البصلة ما كتطلّعش السكر.", "زيديها فالماكلة كيف بغيتي."),
        Food("pepper", "الفلفلة", "Poivron", listOf("فلفله", "فلفل"), Category.VEG, Verdict.GREEN, null,
            "الفلفلة خفيفة على السكر.", "مزيانة فالشلاضة المشوية."),
        Food("pumpkin", "القرعة الحمرا", "Potiron", listOf("قرعه حمرا", "كرعه حمرا", "قرع احمر"), Category.VEG, Verdict.AMBER, null,
            "القرعة الحمرا فيها شوية ديال الحلاوة.", "طرف صغير مع الخضرة الأخرى."),
        Food("potato", "البطاطا", "Pomme de terre", listOf("بطاطا", "بطاطس"), Category.VEG, Verdict.AMBER, 78,
            "البطاطا المسلوقة كتطلّع السكر بالزربة.", "شوية برك، ومع الخضرة الخضرا. بلاش المقلية."),

        // ---- Legumes ----
        Food("lentils", "العدس", "Lentilles", listOf("عدس"), Category.LEGUME, Verdict.GREEN, null,
            "العدس فيه البروتين والألياف، كيطلّع السكر بشوية.", "صحن صغير مع الخضرة، بلا خبز بزاف."),
        Food("chickpeas", "الحمص", "Pois chiches", listOf("حمص"), Category.LEGUME, Verdict.GREEN, 28,
            "الحمص كيطلّع السكر بشوية بزاف.", "مزيان فالحريرة والطاجين."),
        Food("beans", "اللوبيا", "Haricots blancs", listOf("لوبيا"), Category.LEGUME, Verdict.GREEN, null,
            "اللوبيا فيها البروتين والألياف.", "صحن صغير، وقللي الخبز معاها."),
        Food("fava", "الفول", "Fèves", listOf("فول", "بيصاره"), Category.LEGUME, Verdict.GREEN, null,
            "الفول والبيصارة مزيانين ليك.", "البيصارة بزيت الزيتون والكمون."),

        // ---- Moroccan dishes, bread, sweets ----
        Food("msemen_honey", "المسمّن بالعسل", "Msemen au miel", listOf("مسمن بالعسل", "مسمن والعسل", "مسمن بعسل"), Category.DISH, Verdict.RED, null,
            "العسل والفارينة البيضا بجوج كيطلّعو ليك السكر دغيا.", "نص مسمّن بلا عسل، مع بيضة، وكاس ديال أتاي بلا سكر."),
        Food("msemen", "المسمّن", "Msemen", listOf("مسمن", "رغايف", "ملوي"), Category.DISH, Verdict.AMBER, null,
            "المسمّن ديال الفارينة البيضا كيطلّع السكر.", "نص مسمّن، بلا عسل، مع بيضة."),
        Food("baghrir", "البغرير", "Baghrir", listOf("بغرير"), Category.DISH, Verdict.AMBER, null,
            "البغرير ديال السميدة، وغالباً كيتاكل بالعسل.", "وحدة صغيرة بلا عسل."),
        Food("couscous", "الكسكسو", "Couscous", listOf("كسكسو", "كسكس", "سكسو"), Category.DISH, Verdict.AMBER, null,
            "الكسكسو فيه بزاف ديال النشا، ولكن صحن صغير مع الخضرة ما فيه باس.",
            "قدّ الكف ديالك من الكسكسو، وكمّلي بالخضرة واللحم. ولا كسكسو بلبولة."),
        Food("belboula", "كسكسو بلبولة", "Couscous d'orge", listOf("بلبوله", "دشيشه"), Category.DISH, Verdict.GREEN, null,
            "بلبولة ديال الشعير خفيفة على السكر من الكسكسو البيض.", "مع الخضرة بزاف."),
        Food("harira", "الحريرة", "Harira", listOf("حريره"), Category.DISH, Verdict.AMBER, null,
            "الحريرة فيها العدس والحمص، ولكن حتى الفارينة والشعرية.", "زلافة وحدة، بلا شباكية وبلا تمر بزاف."),
        Food("tajine_veg", "طاجين الخضرة", "Tajine de légumes", listOf("طاجين خضره", "طاجين ديال خضره", "طاجين بخضره", "طاجين خضرة"), Category.DISH, Verdict.GREEN, null,
            "الخضرة والدجاج ولا الحوت ما كيطلّعوش السكر بزاف.", "كوليه بنص خبزة ديال الشعير، ماشي الخبز البيض."),
        Food("tajine", "الطاجين", "Tajine", listOf("طاجين"), Category.DISH, Verdict.GREEN, null,
            "الطاجين مزيان إلا كان فيه الخضرة بزاف.", "قللي البطاطا والخبز معاه."),
        Food("bread_barley", "خبز الشعير", "Pain d'orge", listOf("خبز شعير", "خبز ديال شعير", "خبز دشعير"), Category.DISH, Verdict.GREEN, null,
            "خبز الشعير خفيف على السكر من الخبز البيض.", "نص خبزة فالماكلة."),
        Food("bread", "الخبز", "Pain", listOf("خبز", "كوميرا", "خبزه"), Category.DISH, Verdict.AMBER, null,
            "الخبز البيض كيطلّع السكر.", "طرف صغير، والأحسن خبز الشعير ولا القمح الكامل."),
        Food("eggs", "البيض", "Œufs", listOf("بيض", "بيضه"), Category.DISH, Verdict.GREEN, null,
            "البيض ما كيطلّعش السكر.", "مسلوق ولا بشوية ديال زيت الزيتون."),
        Food("fish", "الحوت", "Poisson", listOf("حوت", "سردين"), Category.DISH, Verdict.GREEN, null,
            "الحوت مزيان ليك.", "مشوي ولا فالطاجين، ماشي مقلي."),
        Food("chicken", "الدجاج", "Poulet", listOf("دجاج", "فروج"), Category.DISH, Verdict.GREEN, null,
            "الدجاج ما كيطلّعش السكر.", "حيدي الجلدة."),
        Food("olives", "الزيتون", "Olives", listOf("زيتون"), Category.DISH, Verdict.GREEN, null,
            "الزيتون ما كيطلّعش السكر.", "غير ردّي البال للملحة."),
        Food("rice", "الروز", "Riz", listOf("روز", "ارز"), Category.DISH, Verdict.AMBER, null,
            "الروز الأبيض كيطلّع السكر.", "شوية صغيرة مع الخضرة."),
        Food("pasta", "المقارونية", "Pâtes", listOf("مقارونيه", "معكرونه", "شعريه"), Category.DISH, Verdict.AMBER, null,
            "المقارونية والشعرية فيهم النشا.", "صحن صغير مع الخضرة."),
        Food("chebakia", "الشباكية", "Chebakia", listOf("شباكيه"), Category.DISH, Verdict.RED, null,
            "الشباكية مقلية وفيها العسل بزاف.", "بلاش. إلا بغيتي حاجة حلوة، طرف ديال الفاكهة."),
        Food("sellou", "السلّو", "Sellou", listOf("سلو", "سفوف"), Category.DISH, Verdict.RED, null,
            "السلّو فيه السكر والزبدة بزاف.", "معلقة صغيرة برك، فالمناسبات."),
        Food("sweets", "الحلويات", "Pâtisseries", listOf("حلويات", "حلوى", "كيك", "كاطو", "غريبه", "كعب غزال"), Category.DISH, Verdict.RED, null,
            "الحلويات فيهم السكر والفارينة البيضا.", "بلاشهم. بدّليهم بطرف ديال الفاكهة."),
        Food("honey", "العسل", "Miel", listOf("عسل"), Category.DISH, Verdict.RED, null,
            "العسل سكر، كيطلّع ليك السكر دغيا.", "إلا بغيتي، نص معلقة صغيرة برك."),

        // ---- Drinks ----
        Food("tea_nosugar", "أتاي بلا سكر", "Thé sans sucre", listOf("اتاي بلا سكر", "اتاي بلا سكار", "اتاي مسوس", "تاي بلا سكر"), Category.DRINK, Verdict.GREEN, null,
            "أتاي بلا سكر ما فيه حتى مشكل.", "زيدي النعناع والشيبة باش يبان ليك بنين."),
        Food("tea", "أتاي بالسكر", "Thé sucré", listOf("اتاي", "تاي", "براد"), Category.DRINK, Verdict.RED, null,
            "أتاي بالسكر هو اللي كيطلّع السكر بزاف فالنهار.", "نقّصي السكر بشوية بشوية، وتابعيه فـ «أتاي ديالك»."),
        Food("juice", "العصير", "Jus", listOf("عصير", "جوس", "عصير ليمون"), Category.DRINK, Verdict.RED, null,
            "العصير فيه سكر الفاكهة بلا الألياف، كيطلّع السكر دغيا.", "كولي الفاكهة كاملة بلاصة العصير."),
        Food("soda", "المونادا", "Soda", listOf("مونادا", "كوكا", "ليموناضه", "مشروب غازي"), Category.DRINK, Verdict.RED, null,
            "المونادا فيها السكر بزاف.", "بلاش. شربي الما ولا أتاي بلا سكر."),
        Food("lben", "اللبن", "Lben", listOf("لبن", "رايب"), Category.DRINK, Verdict.GREEN, null,
            "اللبن بلا سكر مزيان ليك.", "كاس صغير، بلا سكر."),
        Food("coffee", "القهوة", "Café", listOf("قهوه", "نص نص"), Category.DRINK, Verdict.GREEN, null,
            "القهوة بلا سكر ما فيها مشكل.", "بلا سكر، ولا بشوية ديال الحليب."),
        Food("water", "الما", "Eau", listOf("كاس ديال الما", "نشرب الما", "شرب الما", "ماء"), Category.DRINK, Verdict.GREEN, null,
            "الما هو الأحسن ليك.", "شربي 6 حتى 8 ديال الكيسان فالنهار.")
    )

    fun byId(id: String): Food? = all.firstOrNull { it.id == id }

    fun inCategory(c: Category) = all.filter { it.category == c }.sortedBy { it.gi ?: 999 }

    /** Normalises Arabic text so spoken variants match: removes diacritics and unifies letters. */
    fun normalize(text: String): String {
        var s = text.lowercase()
        s = s.replace(Regex("[\\u064B-\\u0652\\u0670\\u0640]"), "")
        s = s.replace(Regex("[أإآٱ]"), "ا")
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace('گ', 'ك')
            .replace('ڭ', 'ك')
            .replace('ڤ', 'ف')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
        s = s.replace(Regex("[^\\p{L}\\p{N} ]"), " ")
        return s.replace(Regex("\\s+"), " ").trim()
    }

    /** Finds the food mentioned in any of the recognised sentences. Longest alias wins. */
    fun match(sentences: List<String>): Food? {
        var best: Food? = null
        var bestLen = 0
        for (sentence in sentences) {
            val text = " " + normalize(sentence) + " "
            for (food in all) {
                for (alias in food.aliases) {
                    val a = normalize(alias)
                    if (a.length < 2) continue
                    // "ما" (water) is too short to match inside other words, so require a whole word.
                    val hit = if (a.length <= 2) text.contains(" $a ") else text.contains(a)
                    if (hit && a.length > bestLen) {
                        best = food
                        bestLen = a.length
                    }
                }
            }
        }
        return best
    }
}
