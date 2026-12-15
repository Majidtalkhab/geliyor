package com.example.data.local

import kotlin.random.Random

enum class LearningTrackId(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val badgeEmoji: String,
) {
    TAROT("tarot", "آموزش جامع تاروت (۷۸ کارت)", "آرکانای کبیر، خال‌های صغیر و خوانش مستقیم/معکوس", "🔮"),
    LENORMAND("lenormand", "آموزش تخصصی لنورماند (۴۴ کارت)", "کارت‌های کلاسیک، جفت‌خوانی و ۸ کارت توسعه‌یافته", "🧭"),
    ORACLE("oracle", "آموزش اوراکل الهام (۴۴ کارت)", "شهود، جملات تأکیدی و چیدمان شفا و روابط", "🌸");

    companion object {
        fun fromId(id: String?): LearningTrackId = entries.firstOrNull { it.id == id } ?: TAROT
    }
}

enum class LearningLevel(val titleFa: String) {
    BEGINNER("مقدماتی"),
    INTERMEDIATE("متوسط"),
    ADVANCED("پیشرفته"),
}

data class LessonQuestion(
    val topicId: String,
    val topicTitleFa: String,
    val promptFa: String,
    val optionsFa: List<String>,
    val correctIndex: Int,
    val explanationFa: String,
    val cardEmoji: String = "✨",
    val tarotAssetUri: String? = null,
    val isTarotReversedVisual: Boolean = false,
)

data class CurriculumLesson(
    val id: String,
    val track: LearningTrackId,
    val level: LearningLevel,
    val chapterTitleFa: String,
    val orderNumber: Int,
    val titleFa: String,
    val summaryFa: String,
    val keyConceptsFa: List<String>,
    val exampleCardTitleFa: String,
    val exampleExplanationFa: String,
    val checkQuestion: LessonQuestion,
    val requiredLessonId: String?,
)

data class LearningBadge(
    val id: String,
    val titleFa: String,
    val descFa: String,
    val emoji: String,
    val isUnlocked: Boolean,
)

object LearningCurriculumRepository {

    val allLessons: List<CurriculumLesson> = listOf(
        // ==================== TAROT PATH ====================
        CurriculumLesson(
            id = "tarot_b_1", track = LearningTrackId.TAROT, level = LearningLevel.BEGINNER,
            chapterTitleFa = "فصل ۱: شناخت ساختار ۷۸ کارت تاروت", orderNumber = 1,
            titleFa = "تفاوت آرکانای کبیر (۲۲) و صغیر (۵۶)",
            summaryFa = "دسته استاندارد تاروت شامل ۷۸ کارت است: ۲۲ کارت آرکانای کبیر نقاط عطف بزرگ زندگی و تحولات عمیق روحی را نشان می‌دهند، در حالی که ۵۶ کارت آرکانای صغیر رویدادها، احساسات و تصمیم‌های روزمره را تصویر می‌کنند.",
            keyConceptsFa = listOf(
                "۲۲ کارت از ابله (۰) تا جهان (۲۱) مربوط به آرکانای کبیر است",
                "۵۶ کارت صغیر به چهار خال ۱۴ کارتی تقسیم می‌شوند",
                "حضور چند کارت کبیر در یک فال نشانه سرنوشت‌ساز بودن موضوع است",
            ),
            exampleCardTitleFa = "ابله (۰ • The Fool) و جادوگر (I)",
            exampleExplanationFa = "ابله نمایانگر پتانسیل خام و قدم اول سفر قهرمان است و جادوگر نشان‌دهنده بهره‌گیری آگاهانه از چهار عنصر برای تحقق هدف.",
            checkQuestion = LessonQuestion(
                topicId = "tarot_structure", topicTitleFa = "ساختار تاروت",
                promptFa = "در یک چیدمان، چند کارت به آرکانای کبیر و چند کارت به آرکانای صغیر تعلق دارد؟",
                optionsFa = listOf("۲۲ کبیر و ۵۶ صغیر (مجموع ۷۸)", "۳۶ کبیر و ۴۲ صغیر", "۲۴ کبیر و ۴۰ صغیر"),
                correctIndex = 0,
                explanationFa = "مجموعه کامل تاروت رایدر-وایت دقیقاً ۲۲ کارت آرکانای کبیر و ۵۶ کارت آرکانای صغیر در ۴ خال ۱۴ تایی دارد.",
                cardEmoji = "🔮",
            ),
            requiredLessonId = null,
        ),
        CurriculumLesson(
            id = "tarot_b_2", track = LearningTrackId.TAROT, level = LearningLevel.BEGINNER,
            chapterTitleFa = "فصل ۱: شناخت ساختار ۷۸ کارت تاروت", orderNumber = 2,
            titleFa = "رمزگشایی چهار عنصر: چوبدستی، جام، شمشیر، سکه",
            summaryFa = "چهار خال آرکانای صغیر بازتاب چهار عنصر طبیعت هستند: چوبدستی‌ها (آتش/انگیزه و عمل)، جام‌ها (آب/احساس و عشق)، شمشیرها (باد/ذهن و تحلیل) و سکه‌ها (خاک/کار، سلامت و ماده).",
            keyConceptsFa = listOf(
                "چوبدستی (Wands): خلاقیت، اشتیاق، جسارت",
                "جام (Cups): محبت، شهود، پیوند عاطفی",
                "شمشیر (Swords): منطق، کلام، چالش ذهنی",
                "سکه (Pentacles): درآمد، ملک، صبر و نتیجه ملموس",
            ),
            exampleCardTitleFa = "آس جام در برابر آس سکه",
            exampleExplanationFa = "آس جام سرآغاز عشق و لبریزی احساس است، اما آس سکه فرصت مالی ملموس یا قرارداد پرسود را نوید می‌دهد.",
            checkQuestion = LessonQuestion(
                topicId = "tarot_elements", topicTitleFa = "عناصر چهارگانه",
                promptFa = "کدام خال تاروت صغیر مستقیماً به امور احساسی، همدلی و عشق مرتبط است؟",
                optionsFa = listOf("شمشیرها (باد)", "جام‌ها (آب)", "چوبدستی‌ها (آتش)"),
                correctIndex = 1,
                explanationFa = "جام‌ها (Cups) با عنصر آب به قلب، روابط و جریان عاطفی اشاره دارند.",
                cardEmoji = "🏆",
            ),
            requiredLessonId = "tarot_b_1",
        ),
        CurriculumLesson(
            id = "tarot_i_1", track = LearningTrackId.TAROT, level = LearningLevel.INTERMEDIATE,
            chapterTitleFa = "فصل ۲: خوانش مستقیم و معکوس + دربار", orderNumber = 3,
            titleFa = "هنر تفسیر کارت‌های معکوس (Reversed)",
            summaryFa = "کارت معکوس لزوماً «بد» نیست؛ بلکه نشانگر انرژی مسدود، تأخیر زمانی، نگاه درونی یا افراط و تفریط در معنای اصلی همان کارت است. خواننده حرفه‌ای همیشه با احترام و راه‌حل معکوس را تفسیر می‌کند.",
            keyConceptsFa = listOf(
                "انرژی معکوس می‌تواند نشانه تأخیر یا نیاز به بازنگری باشد",
                "کارت مثبت در حالت معکوس ممکن است تنها کمرنگ‌تر یا دیرتر رخ دهد",
                "کارت چالشی در حالت معکوس گاهی خبر از پایان یا کاهش بحران می‌دهد",
            ),
            exampleCardTitleFa = "خورشید معکوس در برابر برج معکوس",
            exampleExplanationFa = "خورشید معکوس یعنی شادی یا موفقیت کمی با تأخیر می‌رسد، اما برج معکوس گاهی یعنی از سقوط بزرگ جان سالم به در برده‌اید.",
            checkQuestion = LessonQuestion(
                topicId = "tarot_reversed", topicTitleFa = "مستقیم و معکوس",
                promptFa = "بهترین رویکرد هنگام دیدن «خورشید معکوس» در یک فال عاطفی یا شغلی چیست؟",
                optionsFa = listOf(
                    "موفقیت ممکن است کمی با تأخیر یا درخشش کمتر بیاید و نیاز به صبر دارد",
                    "نشانگر شکست ابدی و غیرقابل تغییر است",
                    "باید بلافاصله کل فال را لغو کرد",
                ),
                correctIndex = 0,
                explanationFa = "کارت معکوس انرژی کارت را مسدود یا آهسته‌تر می‌کند، نه نابود!",
                cardEmoji = "☀️",
            ),
            requiredLessonId = "tarot_b_2",
        ),
        CurriculumLesson(
            id = "tarot_a_1", track = LearningTrackId.TAROT, level = LearningLevel.ADVANCED,
            chapterTitleFa = "فصل ۳: چیدمان‌های پیشرفته و ترکیب", orderNumber = 4,
            titleFa = "ترکیب جایگاه‌ها در ستاره ۵ کارتی و سلتیک ۱۰ کارتی",
            summaryFa = "در چیدمان‌های چندکارتی نباید هر کارت را جداگانه بخوانید؛ کارت مانع در برابر کارت راهنما و تعداد کارت‌های هر عنصر داستان منسجمی از گذشته تا نتیجه می‌سازند.",
            keyConceptsFa = listOf(
                "تکرار عنصر باد (شمشیر) یعنی مسئله بیشتر ذهنی و نیازمند شفافیت است",
                "ارتباط جایگاه چالش (۲) با نتیجه نهایی (۱۰) در سلتیک کلیدی است",
                "پاسخ نهایی باید پرسش اصلی کاربر را مستقیم پاسخ دهد",
            ),
            exampleCardTitleFa = "کاهنه اعظم کنار سه‌شمشیر و ستاره",
            exampleExplanationFa = "سکوت و رنجش گذشته (سه‌شمشیر) با گوش‌سپردن به شهود (کاهنه) به شفا و امید (ستاره) ختم می‌شود.",
            checkQuestion = LessonQuestion(
                topicId = "tarot_spreads", topicTitleFa = "چیدمان پیشرفته",
                promptFa = "در چیدمان ۱۰ کارتی سلتیک، اگر ۵ کارت از یک خال جام ظاهر شود چه معنایی دارد؟",
                optionsFa = listOf(
                    "محوریت عمیق احساسات، قلب و پیوندهای عاطفی در ماجرا",
                    "تمرکز صرف بر امور فنی و حسابداری",
                    "عدم وجود هیچ‌گونه تغییر احساسی",
                ),
                correctIndex = 0,
                explanationFa = "فراوانی جام‌ها غلبه احساس و روابط را در کانون پرسش نشان می‌دهد.",
                cardEmoji = "🌟",
            ),
            requiredLessonId = "tarot_i_1",
        ),

        // ==================== LENORMAND PATH ====================
        CurriculumLesson(
            id = "len_b_1", track = LearningTrackId.LENORMAND, level = LearningLevel.BEGINNER,
            chapterTitleFa = "فصل ۱: مبانی سیستم ۴۴ کارتی لنورماند", orderNumber = 1,
            titleFa = "تفاوت لنورماند و تاروت: عینیت و صراحت",
            summaryFa = "برخلاف تاروت که نمادپردازی روان‌شناختی دارد، لنورماند زبانی بسیار دقیق، روزمره و واقع‌گرا دارد. کارت‌ها به خودی خود خبر، خانه، کلید، قرارداد یا سفر عینی را نشان می‌دهند.",
            keyConceptsFa = listOf(
                "لنورماند معکوس ندارد و جهت‌گیری فقط به کارت‌های مجاور وابسته است",
                "مجموعه استاندارد گیلد شامل ۳۶ کارت کلاسیک و ۸ کارت توسعه‌یافته (۴۴ کارت) است",
                "هر کارت یک نقش دستوری (فاعل، فعل یا توصیف) بازی می‌کند",
            ),
            exampleCardTitleFa = "۱. سوارکار + ۲۷. نامه + ۲۵. حلقه",
            exampleExplanationFa = "این زنجیره به‌سادگی می‌گوید: «خبر سریعِ یک سند یا قرارداد رسمی در راه است.»",
            checkQuestion = LessonQuestion(
                topicId = "len_basics", topicTitleFa = "مبانی لنورماند",
                promptFa = "ویژگی متمایز خوانش لنورماند در مقایسه با تاروت چیست؟",
                optionsFa = listOf(
                    "عینیت مستقیم و خواندن کارت‌ها به صورت جفت و زنجیره‌ای",
                    "استفاده مداوم از کارت‌های معکوس در همه چیدمان‌ها",
                    "تکیه انحصاری بر رویاپردازی بدون ساختار",
                ),
                correctIndex = 0,
                explanationFa = "لنورماند جمله‌سازی عینی و دقیق از ترکیب جفت کارت‌هاست و کارت معکوس ندارد.",
                cardEmoji = "🧭",
            ),
            requiredLessonId = null,
        ),
        CurriculumLesson(
            id = "len_i_1", track = LearningTrackId.LENORMAND, level = LearningLevel.INTERMEDIATE,
            chapterTitleFa = "فصل ۲: جفت‌خوانی و کارت‌های توسعه‌یافته", orderNumber = 2,
            titleFa = "کاربرد ۸ کارت توسعه‌یافته گیلد (۳۷ تا ۴۴)",
            summaryFa = "هشت کارت توسعه‌یافته شامل ساعت زمان (۳۷)، پل‌ها (۳۸)، تاس (۳۹)، نقاب (۴۰)، چاه (۴۱)، قطب‌نما (۴۲)، هزارتو (۴۳) و ذره‌بین (۴۴) ظرافت زمان‌بندی، پنهان‌کاری و راهبرد را به خوانش می‌افزایند.",
            keyConceptsFa = listOf(
                "ذره‌بین (۴۴) به اهمیت بررسی جزئیات کارت کناری اشاره می‌کند",
                "پل‌ها (۳۸) بر آشتی و اتصال میان دو سوی فاصله تاکید دارد",
                "ساعت زمان (۳۷) سرعت یا مهلت دقیق رویداد را مشخص می‌سازد",
            ),
            exampleCardTitleFa = "کوه (۲۱) + پل‌ها (۳۸) + کلید (۳۳)",
            exampleExplanationFa = "با وجود مانع بزرگ (کوه)، ساخت ارتباط و آشتی (پل‌ها) به راه‌حل قطعی (کلید) می‌رسد.",
            checkQuestion = LessonQuestion(
                topicId = "len_gilded", topicTitleFa = "کارت‌های گیلد",
                promptFa = "در لنورماند ۴۴ کارتی، ترکیب «پل‌ها + نامه» معمولاً بیانگر چیست؟",
                optionsFa = listOf(
                    "پیام آشتی‌جویانه یا نامه ارتباطی برای رفع فاصله",
                    "قطع کامل گفتگوها",
                    "سفر طولانی دریایی بدون بازگشت",
                ),
                correctIndex = 0,
                explanationFa = "کارت پل‌ها اتصال و آشتی می‌آورد و در کنار نامه خبر ارتباط دوباره است.",
                cardEmoji = "🌉",
            ),
            requiredLessonId = "len_b_1",
        ),
        CurriculumLesson(
            id = "len_a_1", track = LearningTrackId.LENORMAND, level = LearningLevel.ADVANCED,
            chapterTitleFa = "فصل ۳: تابلوی ۹ کارتی و آینه‌خوانی", orderNumber = 3,
            titleFa = "تحلیل کارت مرکزی و ستون‌ها در تابلوی ۳×۳",
            summaryFa = "در تابلوی ۹ کارتی، کارت شماره ۵ (مرکز) قلب موضوع است. سطر بالا ذهن و نیت، سطر وسط واقعیت کنونی، و ستون راست آینده نزدیک را تصویر می‌کنند.",
            keyConceptsFa = listOf(
                "کارت پنجم (مرکز) تم اصلی کل تابلو است",
                "گوشه‌ها چهارچوب بیرونی موقعیت را تشکیل می‌دهند",
                "جفت کردن متقاطع (کارت ۱ با ۹ و ۳ با ۷) زوایای پنهان را نشان می‌دهد",
            ),
            exampleCardTitleFa = "خانه (۴) در مرکز تابلو با ماهی (۳۴) و قلب (۲۴)",
            exampleExplanationFa = "کانون مسئله آرامش خانواده است که با جریان مالی (ماهی) و محبت قلبی (قلب) پشتیبانی می‌شود.",
            checkQuestion = LessonQuestion(
                topicId = "len_tableau", topicTitleFa = "تابلوی ۹ کارتی",
                promptFa = "در چیدمان ۹ کارتی (۳×۳) لنورماند، مهم‌ترین جایگاه نشان‌دهنده قلب موضوع کدام است؟",
                optionsFa = listOf("جایگاه مرکزی (کارت پنجم)", "فقط کارت اول", "فقط کارت نهم"),
                correctIndex = 0,
                explanationFa = "کارت پنجم در مرکز مربع ۳×۳ هسته اصلی ماجرا را نمایش می‌دهد.",
                cardEmoji = "🗝️",
            ),
            requiredLessonId = "len_i_1",
        ),

        // ==================== ORACLE PATH ====================
        CurriculumLesson(
            id = "ora_b_1", track = LearningTrackId.ORACLE, level = LearningLevel.BEGINNER,
            chapterTitleFa = "فصل ۱: فلسفه اوراکل الهام ۴۴ کارتی", orderNumber = 1,
            titleFa = "شناخت چهار ساحت اوراکل گلیور",
            summaryFa = "کارت‌های اوراکل دارای قوانین سفت عددی مانند تاروت نیستند؛ آن‌ها مستقیماً با شهود، آرامش، پیام عشق و جملات تأکیدی صحبت می‌کنند و چهار ساحت عشق روحی، شهود کیهانی، شفا و رسالت را پوشش می‌دهند.",
            keyConceptsFa = listOf(
                "اوراکل ۴۴ کارت مستقل با جملات تأکیدی اختصاصی دارد",
                "هدف اوراکل توانمندسازی ذهنی، التیام و یافتن گام عملی است",
                "برخلاف تاروت و لنورماند، ترتیب و قانون معکوس اجباری ندارد",
            ),
            exampleCardTitleFa = "باغ خوددوستی (۳) و پناهگاه امن (۲۵)",
            exampleExplanationFa = "هر دو پیام بر مرزبندی سالم و احترام به آرامش قلب قبل از انتخاب‌های عاطفی تاکید دارند.",
            checkQuestion = LessonQuestion(
                topicId = "ora_basics", topicTitleFa = "مبانی اوراکل",
                promptFa = "کارکرد اصلی «جمله تأکیدی» در کنار هر کارت اوراکل چیست؟",
                optionsFa = listOf(
                    "هم‌راستاسازی ذهن و احساس با پیام توانمندساز و اقدام آرام روزانه",
                    "جایگزینی کامل ساختار ۷۸ کارتی تاروت",
                    "پیش‌بینی صرف اعداد تاریخی",
                ),
                correctIndex = 0,
                explanationFa = "اوراکل برای بازتنظیم ارتعاش درونی، الهام مستقیم و اقدام آگاهانه طراحی شده است.",
                cardEmoji = "🌸",
            ),
            requiredLessonId = null,
        ),
        CurriculumLesson(
            id = "ora_i_1", track = LearningTrackId.ORACLE, level = LearningLevel.INTERMEDIATE,
            chapterTitleFa = "فصل ۲: هدایت عاطفی و شفا", orderNumber = 2,
            titleFa = "خوانش سه‌گانه ذهن، قلب و روح + اوراکل عشق",
            summaryFa = "در چیدمان ذهن-قلب-روح بررسی می‌کنیم آیا تحلیل ذهنی با نیاز قلبی در تضاد است یا هماهنگ. این روش بهترین ابزار برای حل سردرگمی عاطفی و تصمیم‌های شخصی است.",
            keyConceptsFa = listOf(
                "جایگاه ذهن: افکار، نگرانی‌ها یا باورهای فعلی",
                "جایگاه قلب: احساس واقعی و نیاز عاطفی ناگفته",
                "جایگاه روح: حکمت کلان و جهت آرام‌بخش مسیر",
            ),
            exampleCardTitleFa = "پرده خیال در ذهن + نجوای صداقت در قلب",
            exampleExplanationFa = "ذهن درگیر تردیدهای ترس‌محور است، اما قلب برای رفع آن به یک گفتگوی صادقانه نیاز دارد.",
            checkQuestion = LessonQuestion(
                topicId = "ora_spreads", topicTitleFa = "چیدمان اوراکل",
                promptFa = "اگر در جایگاه «ذهن» کارت استرس‌زا اما در جایگاه «قلب» کارت صداقت و پذیرش بیاید، راهنمایی چیست؟",
                optionsFa = listOf(
                    "نگرانی ساخته ذهن است و بیان مهربانانه احساس گره را باز می‌کند",
                    "باید از گفتگو به کلی فرار کرد",
                    "هرگز به احساس قلبی توجه نکنید",
                ),
                correctIndex = 0,
                explanationFa = "مقایسه ذهن و قلب در اوراکل نشان می‌دهد ترس ذهنی چگونه با صداقت قلبی التیام می‌یابد.",
                cardEmoji = "💞",
            ),
            requiredLessonId = "ora_b_1",
        ),
    )

    fun lessonsForTrack(track: LearningTrackId): List<CurriculumLesson> =
        allLessons.filter { it.track == track }.sortedBy { it.orderNumber }

    fun findLesson(lessonId: String): CurriculumLesson? = allLessons.firstOrNull { it.id == lessonId }

    fun isLessonUnlocked(lesson: CurriculumLesson, completedIds: Set<String>): Boolean {
        val req = lesson.requiredLessonId ?: return true
        return req in completedIds
    }

    fun computeBadges(progress: LearningProgressState): List<LearningBadge> {
        val completed = progress.completedLessonIds
        val tarotDone = lessonsForTrack(LearningTrackId.TAROT).all { it.id in completed }
        val lenDone = lessonsForTrack(LearningTrackId.LENORMAND).all { it.id in completed }
        val oraDone = lessonsForTrack(LearningTrackId.ORACLE).all { it.id in completed }
        val hasHighQuiz = progress.quizHistory.any { it.percentage >= 80 }
        return listOf(
            LearningBadge("first_step", "نخستین گام", "تکمیل اولین درس آموزشی", "🌱", completed.isNotEmpty()),
            LearningBadge("tarot_scholar", "استاد تاروت", "اتمام تمام درس‌های تاروت ۷۸ کارت", "🔮", tarotDone),
            LearningBadge("lenormand_pro", "راوی لنورماند", "اتمام مسیر ۴۴ کارتی لنورماند", "🧭", lenDone),
            LearningBadge("oracle_guide", "هم‌نوای اوراکل", "اتمام تمام درس‌های اوراکل ۴۴ کارت", "🌸", oraDone),
            LearningBadge("quiz_ace", "آزمون‌گر برتر", "کسب نمره بالای ۸۰٪ در آزمون", "🏆", hasHighQuiz),
            LearningBadge("xp_master", "کاوشگر پرانرژی", "رسیدن به امتیاز ۱۰۰ XP یا بیشتر", "⭐", progress.totalXp >= 100),
        )
    }

    fun generatePracticalDrill(
        track: LearningTrackId,
        mode: String,
        random: Random = Random(System.currentTimeMillis()),
    ): List<LessonQuestion> {
        return when {
            mode == "upright_reversed" -> generateTarotReversedDrill(random)
            mode == "scenario" -> generateScenarioDrill(track, random)
            else -> when (track) {
                LearningTrackId.TAROT -> generateTarotMeaningDrill(random)
                LearningTrackId.LENORMAND -> generateLenormandMeaningDrill(random)
                LearningTrackId.ORACLE -> generateOracleMeaningDrill(random)
            }
        }
    }

    private fun generateTarotMeaningDrill(random: Random): List<LessonQuestion> {
        val pool = TarotDeckDataset.allCards
        val picked = pool.shuffled(random).take(5)
        return picked.map { target ->
            val distractors = pool.filter { it.id != target.id }.shuffled(random).take(2)
            val opts = (listOf(target) + distractors).shuffled(random)
            LessonQuestion(
                topicId = "tarot_${target.arcana.id}",
                topicTitleFa = "تاروت: ${target.arcana.titleFa}",
                promptFa = "کدام کارت تاروت بیانگر این مفهوم است:\n«${target.uprightMeaningFa}»",
                optionsFa = opts.map { "${it.symbolEmoji} ${it.titleFa} (${it.titleEn})" },
                correctIndex = opts.indexOfFirst { it.id == target.id },
                explanationFa = "${target.titleFa}: ${target.symbolismFa}",
                cardEmoji = target.symbolEmoji,
                tarotAssetUri = target.assetUri,
            )
        }
    }

    private fun generateTarotReversedDrill(random: Random): List<LessonQuestion> {
        val pool = TarotDeckDataset.allCards.shuffled(random).take(5)
        return pool.mapIndexed { idx, card ->
            val testReversed = idx % 2 == 1
            val distractors = TarotDeckDataset.allCards.filter { it.id != card.id }.shuffled(random).take(1)
            val correctText = if (testReversed) {
                "معکوس: ${card.reversedMeaningFa}"
            } else {
                "مستقیم: ${card.uprightMeaningFa}"
            }
            val wrongSameCard = if (testReversed) {
                "مستقیم: ${card.uprightMeaningFa}"
            } else {
                "معکوس: ${card.reversedMeaningFa}"
            }
            val thirdOption = distractors.first().uprightMeaningFa
            val paired = listOf(correctText to true, wrongSameCard to false, thirdOption to false).shuffled(random)
            LessonQuestion(
                topicId = "tarot_orientation",
                topicTitleFa = "تشخیص مستقیم و معکوس تاروت",
                promptFa = if (testReversed) {
                    "کارت «${card.titleFa}» به صورت وارونه (معکوس) ظاهر شده است. تفسیر صحیح چیست؟"
                } else {
                    "کارت «${card.titleFa}» در حالت ایستاده (مستقیم) ظاهر شده است. تفسیر دقیق چیست؟"
                },
                optionsFa = paired.map { it.first },
                correctIndex = paired.indexOfFirst { it.second },
                explanationFa = "مستقیم: ${card.uprightMeaningFa}\nمعکوس: ${card.reversedMeaningFa}",
                cardEmoji = card.symbolEmoji,
                tarotAssetUri = card.assetUri,
                isTarotReversedVisual = testReversed,
            )
        }
    }

    private fun generateLenormandMeaningDrill(random: Random): List<LessonQuestion> {
        val pool = LenormandDeckDataset.allCards
        val picked = pool.shuffled(random).take(5)
        return picked.map { target ->
            val distractors = pool.filter { it.id != target.id }.shuffled(random).take(2)
            val opts = (listOf(target) + distractors).shuffled(random)
            LessonQuestion(
                topicId = "len_${target.edition.id}",
                topicTitleFa = "لنورماند: ${target.edition.titleFa}",
                promptFa = "نشان «${target.coreMeaningFa}» مربوط به کدام کارت از مجموعه ۴۴ تایی لنورماند است؟",
                optionsFa = opts.map { "${it.symbolEmoji} ${it.number}. ${it.titleFa}" },
                correctIndex = opts.indexOfFirst { it.id == target.id },
                explanationFa = "کارت ${target.number}. ${target.titleFa}: ${target.combinationHintFa}",
                cardEmoji = target.symbolEmoji,
            )
        }
    }

    private fun generateOracleMeaningDrill(random: Random): List<LessonQuestion> {
        val pool = OracleDeckDataset.allCards
        val picked = pool.shuffled(random).take(5)
        return picked.map { target ->
            val distractors = pool.filter { it.id != target.id }.shuffled(random).take(2)
            val opts = (listOf(target) + distractors).shuffled(random)
            LessonQuestion(
                topicId = "ora_${target.theme.id}",
                topicTitleFa = "اوراکل: ${target.theme.titleFa}",
                promptFa = "جمله تأکیدی «${target.affirmationFa}» متعلق به کدام کارت اوراکل است؟",
                optionsFa = opts.map { "${it.symbolEmoji} ${it.titleFa}" },
                correctIndex = opts.indexOfFirst { it.id == target.id },
                explanationFa = "${target.titleFa}: ${target.practicalAdviceFa}",
                cardEmoji = target.symbolEmoji,
            )
        }
    }

    private fun generateScenarioDrill(track: LearningTrackId, random: Random): List<LessonQuestion> {
        val scenarios = when (track) {
            LearningTrackId.TAROT -> listOf(
                LessonQuestion(
                    topicId = "tarot_scenario", topicTitleFa = "سناریوی واقعی تاروت",
                    promptFa = "کاربری درباره شغلی تازه پرسیده و سه کارت «آس سکه + ارابه + هشت سکه» کشیده است. بهترین جمع‌بندی کدام است؟",
                    optionsFa = listOf(
                        "فرصت مالی نو، حرکت رو به جلو و نیاز به مهارت‌آموزی و پشتکار مستمر موفقیت می‌آورد",
                        "هیچ تغییر شغلی در پیش نیست و باید کار را متوقف کند",
                        "فقط مربوط به مسائل عاطفی است و ربطی به شغل ندارد",
                    ),
                    correctIndex = 0,
                    explanationFa = "آس سکه آغاز مادی، ارابه شتاب و هشت سکه کوشش تخصصی است.",
                    cardEmoji = "🪙",
                ),
                LessonQuestion(
                    topicId = "tarot_scenario", topicTitleFa = "سناریوی واقعی تاروت",
                    promptFa = "در فال عشق «دوجام + خورشید» دیده می‌شود. پیام دقیق برای مراجع چیست؟",
                    optionsFa = listOf(
                        "همدلی عاطفی متقابل و شفافیت و شادی مشترک در رابطه",
                        "سوءظن و جدایی فوری",
                        "نیاز به پنهان‌کاری و سکوت مطلق",
                    ),
                    correctIndex = 0,
                    explanationFa = "دوجام و خورشید از هماهنگ‌ترین زوج‌های پیوند قلبی روشن در تاروت هستند.",
                    cardEmoji = "💞",
                ),
            )
            LearningTrackId.LENORMAND -> listOf(
                LessonQuestion(
                    topicId = "len_scenario", topicTitleFa = "سناریوی واقعی لنورماند",
                    promptFa = "در چیدمان لنورماند ترکیب «نامه (۲۷) + حلقه (۲۵) + ماهی‌ها (۳۴)» آمده است. تعبیر عینی چیست؟",
                    optionsFa = listOf(
                        "قرارداد یا سند مالی مکتوب و سودآور امضا می‌شود",
                        "گم شدن مدارک و لغو کامل همکاری",
                        "نگرانی بی‌مورد بدون هیچ اتفاق واقعی",
                    ),
                    correctIndex = 0,
                    explanationFa = "نامه (سند مکتوب) + حلقه (قرارداد) + ماهی (جریان پول) مستقیماً به قرارداد مالی اشاره دارد.",
                    cardEmoji = "💍",
                ),
                LessonQuestion(
                    topicId = "len_scenario", topicTitleFa = "سناریوی واقعی لنورماند",
                    promptFa = "کارت‌های «سوارکار (۱) + دسته‌گل (۹) + خانه (۴)» در پرسش خانوادگی چگونه خوانده می‌شوند؟",
                    optionsFa = listOf(
                        "خبر خوش یا مهمانی دلپذیری به منزل و جمع خانواده می‌رسد",
                        "اسباب‌کشی اجباری و تلخ",
                        "تنش اداری با سازمان‌های دولتی",
                    ),
                    correctIndex = 0,
                    explanationFa = "سوارکار (آمدن خبر یا مهمان) + دسته‌گل (شادی و هدیه) + خانه (منزل).",
                    cardEmoji = "💐",
                ),
            )
            LearningTrackId.ORACLE -> listOf(
                LessonQuestion(
                    topicId = "ora_scenario", topicTitleFa = "سناریوی واقعی اوراکل",
                    promptFa = "شخصی مضطرب کارت «نفس آرام (۲۳)» و «گشودن دستان (۱۰)» را می‌کشد. توصیه اوراکل چیست؟",
                    optionsFa = listOf(
                        "کاهش تنش با مکث آرام و اجازه دادن به دریافت حمایت اطرافیان",
                        "افزایش فشار کاری بدون استراحت",
                        "قطع ارتباط با تمام حامیان",
                    ),
                    correctIndex = 0,
                    explanationFa = "اوراکل ابتدا به بازیابی آرامش جسم و سپس پذیرش خیر و حمایت دعوت می‌کند.",
                    cardEmoji = "🌬️",
                ),
                LessonQuestion(
                    topicId = "ora_scenario", topicTitleFa = "سناریوی واقعی اوراکل",
                    promptFa = "در نیت شغلی دو کارت «نظم سازنده (۳۹)» و «استاد هنر خویش (۳۶)» آمده است. پیام چیست؟",
                    optionsFa = listOf(
                        "برنامه‌ریزی دقیق روزانه و ارتقای کیفیت تخصص عامل اصلی تمایز و درآمد خواهد بود",
                        "رهایش مطلق بدون هیچ برنامه‌ای",
                        "تغییر هفتگی شغل بدون یادگیری عمیق",
                    ),
                    correctIndex = 0,
                    explanationFa = "ساختار منظم و تمرکز بر مهارت اصیل، هسته برکت در این پیام است.",
                    cardEmoji = "💎",
                ),
            )
        }
        return scenarios.shuffled(random)
    }
}
