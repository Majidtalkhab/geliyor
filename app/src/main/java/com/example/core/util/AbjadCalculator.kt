package com.example.core.util

enum class AbjadElement(
    val titleFa: String,
    val natureFa: String,
    val planetFa: String,
    val symbolEmoji: String,
    val adviceFa: String,
) {
    FIRE(
        titleFa = "آتش",
        natureFa = "گرم و خشک",
        planetFa = "شمس / مریخ",
        symbolEmoji = "🔥",
        adviceFa = "انرژی بالا، اراده قوی، شجاعت در آغاز مسیرهای تازه و اشتیاق قلبی. مراقب شتاب‌زدگی در تصمیم‌ها باشید.",
    ),
    AIR(
        titleFa = "باد (هوا)",
        natureFa = "گرم و تر",
        planetFa = "مشتری / زهره",
        symbolEmoji = "🌬️",
        adviceFa = "ذهن خلاق، قدرت بیان، ارتباطات مؤثر و انعطاف‌پذیری فکری. برای شکوفایی، تمرکز روی یک هدف اصلی توصیه می‌شود.",
    ),
    WATER(
        titleFa = "آب",
        natureFa = "سرد و تر",
        planetFa = "قمر / ناهید",
        symbolEmoji = "💧",
        adviceFa = "شهود عمیق، احساسات لطیف، مهربانی و هوش هیجانی بالا. حفظ مرزهای عاطفی و آرامش درونی برایتان کلیدی است.",
    ),
    EARTH(
        titleFa = "خاک",
        natureFa = "سرد و خشک",
        planetFa = "زحل / عطارد",
        symbolEmoji = "🌿",
        adviceFa = "ثبات، پشتکار، وفاداری و دیدگاه واقع‌بینانه. گام‌های پیوسته و برنامه‌ریزی بلندمدت شما را به نتیجه مطمئن می‌رساند.",
    ),
}

data class AbjadLetterEntry(
    val letter: Char,
    val value: Int,
)

data class AbjadResult(
    val inputText: String,
    val letters: List<AbjadLetterEntry>,
    val abjadKabir: Int,
    val abjadSaghir: Int,
    val digitalRoot: Int,
    val element: AbjadElement,
    val interpretationFa: String,
)

data class AbjadPairResult(
    val first: AbjadResult,
    val second: AbjadResult,
    val combinedTotal: Int,
    val combinedElement: AbjadElement,
    val harmonyScoreMod5: Int,
    val compatibilityTitleFa: String,
    val compatibilityDescriptionFa: String,
)

object AbjadCalculator {

    private val letterValues: Map<Char, Int> = mapOf(
        'ا' to 1, 'آ' to 1, 'أ' to 1, 'إ' to 1, 'ء' to 1,
        'ب' to 2, 'پ' to 2,
        'ج' to 3, 'چ' to 3,
        'د' to 4,
        'ه' to 5, 'ة' to 5,
        'و' to 6, 'ؤ' to 6,
        'ز' to 7, 'ژ' to 7,
        'ح' to 8,
        'ط' to 9,
        'ی' to 10, 'ي' to 10, 'ئ' to 10, 'ى' to 10,
        'ک' to 20, 'ك' to 20, 'گ' to 20,
        'ل' to 30,
        'م' to 40,
        'ن' to 50,
        'س' to 60,
        'ع' to 70,
        'ف' to 80,
        'ص' to 90,
        'ق' to 100,
        'ر' to 200,
        'ش' to 300,
        'ت' to 400,
        'ث' to 500,
        'خ' to 600,
        'ذ' to 700,
        'ض' to 800,
        'ظ' to 900,
        'غ' to 1000,
    )

    fun calculate(rawInput: String): AbjadResult {
        val entries = mutableListOf<AbjadLetterEntry>()
        for (ch in rawInput.trim()) {
            val value = letterValues[ch]
            if (value != null) {
                entries.add(AbjadLetterEntry(letter = ch, value = value))
            }
        }
        val kabir = entries.sumOf { it.value }
        val saghir = if (kabir == 0) 0 else {
            val mod12 = kabir % 12
            if (mod12 == 0) 12 else mod12
        }
        val root = computeDigitalRoot(kabir)
        val element = elementFromKabir(kabir)

        return AbjadResult(
            inputText = rawInput.trim(),
            letters = entries,
            abjadKabir = kabir,
            abjadSaghir = saghir,
            digitalRoot = root,
            element = element,
            interpretationFa = buildInterpretation(kabir, saghir, root, element),
        )
    }

    fun calculatePair(firstText: String, secondText: String): AbjadPairResult {
        val first = calculate(firstText)
        val second = calculate(secondText)
        val total = first.abjadKabir + second.abjadKabir
        val combinedElement = elementFromKabir(total)
        val mod5 = if (total == 0) 0 else {
            val r = total % 5
            if (r == 0) 5 else r
        }

        val (title, desc) = when (mod5) {
            1 -> "پیوند پرشور و پویا (طالع ۱)" to
                "ارتباطی سرشار از انگیزه و انرژی تازه. گفتگوی شفاف و احترام متقابل این پیوند را پایدارتر می‌کند."
            2 -> "هماهنگی و تعادل عاطفی (طالع ۲)" to
                "همدلی، صمیمیت و درک متقابل در این دو نام موج می‌زند. هر دو طرف به آرامش یکدیگر کمک می‌کنند."
            3 -> "بخت مبارک و پیوند عمیق (طالع ۳)" to
                "یکی از خوش‌یمن‌ترین نسبت‌های ابجدی برای همکاری، دوستی و روابط قلبی با چشم‌انداز رشد و برکت."
            4 -> "پیوند نیازمند صبوری (طالع ۴)" to
                "تفاوت طبع‌ها می‌تواند باعث چالش‌های مقطعی شود، اما با صبوری و شنیدن دیدگاه هم به ثبات عالی می‌رسد."
            5 -> "پیوند سرنوشت‌ساز و پرنور (طالع ۵)" to
                "نسبتی ممتاز با ارتعاش معنوی و وفاداری بالا؛ حس اعتماد و پشتیبانی مشترک در این نام‌ها بسیار قوی است."
            else -> "در انتظار ورود هر دو نام" to "برای محاسبه هماهنگی، هر دو نام را وارد کنید."
        }

        return AbjadPairResult(
            first = first,
            second = second,
            combinedTotal = total,
            combinedElement = combinedElement,
            harmonyScoreMod5 = mod5,
            compatibilityTitleFa = title,
            compatibilityDescriptionFa = desc,
        )
    }

    private fun elementFromKabir(kabir: Int): AbjadElement {
        if (kabir <= 0) return AbjadElement.FIRE
        return when (kabir % 4) {
            1 -> AbjadElement.FIRE
            2 -> AbjadElement.AIR
            3 -> AbjadElement.WATER
            else -> AbjadElement.EARTH
        }
    }

    private fun computeDigitalRoot(number: Int): Int {
        if (number <= 0) return 0
        val mod = number % 9
        return if (mod == 0) 9 else mod
    }

    private fun buildInterpretation(
        kabir: Int,
        saghir: Int,
        root: Int,
        element: AbjadElement,
    ): String {
        if (kabir == 0) {
            return "لطفاً یک نام یا عبارت فارسی وارد کنید تا عدد ابجد کبیر، صغیر و عنصر آن محاسبه شود."
        }
        val rootMeaning = when (root) {
            1 -> "عدد پایه ۱ نماد رهبری، استقلال و آغازهای بزرگ است."
            2 -> "عدد پایه ۲ نماد همکاری، لطافت عاطفی و دیپلماسی است."
            3 -> "عدد پایه ۳ نماد خلاقیت، خوش‌اقبالی و بیان الهام‌بخش است."
            4 -> "عدد پایه ۴ نماد نظم، استحکام و پایه‌گذاری مطمئن است."
            5 -> "عدد پایه ۵ نماد تغییر، سفر، کنجکاوی و آزادی عمل است."
            6 -> "عدد پایه ۶ نماد عشق، خانواده، مسئولیت‌پذیری و هنر است."
            7 -> "عدد پایه ۷ نماد حکمت، شهود معنوی و جستجوی حقیقت است."
            8 -> "عدد پایه ۸ نماد قدرت، مدیریت مالی و دستاوردهای بلندمدت است."
            else -> "عدد پایه ۹ نماد کمال، بخشش و نگاه کل‌نگر انسانی است."
        }
        return "$rootMeaning طبع این نام «${element.titleFa}» (${element.natureFa}) است و ابجد صغیر آن در چرخه ۱۲گانه برابر ${saghir.toPersianDigits()} می‌باشد."
    }
}
