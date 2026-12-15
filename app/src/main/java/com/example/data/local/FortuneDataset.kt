package com.example.data.local

import com.example.data.model.DivinationItem
import com.example.data.model.FortuneCategory
import com.example.data.model.FortuneMode
import com.example.data.model.GeneratedReading
import kotlin.random.Random

object FortuneDataset {

    val categories: List<FortuneCategory> = listOf(
        FortuneCategory(
            id = "tarot",
            titleFa = "فال تاروت",
            shortDescFa = "تفسیر عمیق کارت‌های آرکانای کبیر",
            defaultMode = FortuneMode.INTERACTIVE,
            accentTag = "محبوب‌ترین",
        ),
        FortuneCategory(
            id = "coffee",
            titleFa = "فال قهوه",
            shortDescFa = "خوانش نمادها و نشانه‌های فنجان",
            defaultMode = FortuneMode.AUTOMATIC,
            accentTag = "سنتی",
        ),
        FortuneCategory(
            id = "hafez",
            titleFa = "فال حافظ",
            shortDescFa = "نیت کن و پیام غزل لسان‌الغیب را بخوان",
            defaultMode = FortuneMode.DAILY,
            accentTag = "اصیل",
        ),
        FortuneCategory(
            id = "lenormand",
            titleFa = "فال لنورماند",
            shortDescFa = "نشانه‌های روشن و دقیق برای تصمیم‌ها",
            defaultMode = FortuneMode.THREE_CARD,
            accentTag = "تخصصی",
        ),
        FortuneCategory(
            id = "oracle",
            titleFa = "فال اوراکل",
            shortDescFa = "۴۴ کارت الهام‌بخش، جملات تأکیدی و شفا",
            defaultMode = FortuneMode.LOVE,
            accentTag = "نورانی",
        ),
        FortuneCategory(
            id = "pasoor",
            titleFa = "فال پاسور",
            shortDescFa = "پیش‌بینی رویدادهای پیش‌رو با خال‌ها",
            defaultMode = FortuneMode.AUTOMATIC,
            accentTag = "کلاسیک",
        ),
        FortuneCategory(
            id = "love",
            titleFa = "فال عشق",
            shortDescFa = "بازتاب احساسات، دلدادگی و پیوند قلبی",
            defaultMode = FortuneMode.LOVE,
            accentTag = "عاطفی",
        ),
        FortuneCategory(
            id = "daily",
            titleFa = "فال روزانه",
            shortDescFa = "یک کارت الهام‌بخش برای انرژی امروز",
            defaultMode = FortuneMode.DAILY,
            accentTag = "روزانه",
        ),
    )

    val tarotCards: List<DivinationItem> = listOf(
        DivinationItem(
            id = "tarot_0",
            titleFa = "دیوانه (آغاز سفر)",
            subtitleEn = "The Fool • 0",
            symbolEmoji = "🦋",
            keywordsFa = listOf("شروع تازه", "شجاعت", "رهایی"),
            uprightMeaningFa = "زمان آن رسیده که با ذهنی باز و بدون ترس از قضاوت، قدم در مسیر جدیدی بگذاری. فرصتی غیرمنتظره در حال شکل‌گیری است.",
            loveMeaningFa = "آشنایی تازه یا بازگشت طراوت و هیجان به رابطه؛ لحظه‌ها را بدون سخت‌گیری تجربه کن.",
            dailyAdviceFa = "امروز به جای نگرانی از نتیجه، اولین قدم کوچک را با اشتیاق بردار.",
            yesNoAnswerFa = "بله — با ریسک آگاهانه و دل روشن پیش برو.",
            deckCategory = "tarot",
        ),
        DivinationItem(
            id = "tarot_1",
            titleFa = "جادوگر (قدرت اراده)",
            subtitleEn = "The Magician • I",
            symbolEmoji = "✨",
            keywordsFa = listOf("خلاقیت", "مهارت", "توانمندی"),
            uprightMeaningFa = "تمام ابزارهای لازم برای ساختن آرزویت اکنون در دستان توست. تمرکز و گفتار روشن، ایده‌هایت را به واقعیت تبدیل می‌کند.",
            loveMeaningFa = "جذابیت ارتباطی تو بالاست؛ گفتگویی صادقانه می‌تواند گره عاطفی را باز کند.",
            dailyAdviceFa = "امروز بر یک هدف مشخص تمرکز کن و مهارتت را به نمایش بگذار.",
            yesNoAnswerFa = "بله — اراده و ابزار لازم در اختیار توست.",
            deckCategory = "tarot",
        ),
        DivinationItem(
            id = "tarot_2",
            titleFa = "کاهنه اعظم (شهود درون)",
            subtitleEn = "The High Priestess • II",
            symbolEmoji = "🌙",
            keywordsFa = listOf("شهود", "راز", "آرامش"),
            uprightMeaningFa = "پاسخی که به دنبالش هستی در سکوت و صدای قلبت نهفته است. پیش از تصمیم‌گیری، نشانه‌های پنهان را با صبر مشاهده کن.",
            loveMeaningFa = "احساسی عمیق و ناگفته در جریان است؛ به حس ششم خود اعتماد کن.",
            dailyAdviceFa = "امروز پیش از واکنش نشان دادن، لحظه‌ای درنگ کن و بشنو.",
            yesNoAnswerFa = "صبر کن — هنوز تمام حقیقت آشکار نشده است.",
            deckCategory = "tarot",
        ),
        DivinationItem(
            id = "tarot_3",
            titleFa = "ملکه (فراوانی و مهر)",
            subtitleEn = "The Empress • III",
            symbolEmoji = "🌸",
            keywordsFa = listOf("فراوانی", "زیبایی", "رشد"),
            uprightMeaningFa = "دوره‌ای سرشار از برکت، خلاقیت و آرامش در حال شکوفایی است. به خودت و داشته‌هایت با مهربانی رسیدگی کن.",
            loveMeaningFa = "گرمی، امنیت عاطفی و توجه متقابل در رابطه تقویت می‌شود.",
            dailyAdviceFa = "امروز زمانی را به زیبایی، طبیعت یا مراقبت از خودت اختصاص بده.",
            yesNoAnswerFa = "بله — نشانه‌ای بسیار فرخنده از رشد و برکت.",
            deckCategory = "tarot",
        ),
        DivinationItem(
            id = "tarot_6",
            titleFa = "عشاق (انتخاب قلبی)",
            subtitleEn = "The Lovers • VI",
            symbolEmoji = "💞",
            keywordsFa = listOf("همدلی", "انتخاب", "تعادل"),
            uprightMeaningFa = "دوراهی مهمی پیش رو داری که باید با ارزش‌های اصیل قلبت هماهنگ باشد. هماهنگی در همکاری‌ها و روابط دیده می‌شود.",
            loveMeaningFa = "پیوندی پرمعنا و کشش قلبی عمیق؛ انتخابی مشترک آینده را روشن‌تر می‌کند.",
            dailyAdviceFa = "امروز تصمیمی بگیر که با صداقت درونی‌ات هم‌خوان باشد.",
            yesNoAnswerFa = "بله — اگر انتخابت از سر عشق و صداقت باشد.",
            deckCategory = "tarot",
        ),
        DivinationItem(
            id = "tarot_7",
            titleFa = "ارابه (پیروزی با استقامت)",
            subtitleEn = "The Chariot • VII",
            symbolEmoji = "🏆",
            keywordsFa = listOf("پیشرفت", "عزم", "موفقیت"),
            uprightMeaningFa = "با کنترل احساسات متضاد و حفظ جهت، از موانع عبور می‌کنی و به پیروزی ملموس می‌رسی.",
            loveMeaningFa = "تلاش آگاهانه برای پیشبرد رابطه نتیجه می‌دهد و ابهام‌ها برطرف می‌شود.",
            dailyAdviceFa = "امروز با قاطعیت مسیرت را ادامه بده و حواس‌پرتی‌ها را کنار بگذار.",
            yesNoAnswerFa = "بله — با پایداری و تمرکز به هدف می‌رسی.",
            deckCategory = "tarot",
        ),
        DivinationItem(
            id = "tarot_8",
            titleFa = "قدرت (نرمیِ شکست‌ناپذیر)",
            subtitleEn = "Strength • VIII",
            symbolEmoji = "🦁",
            keywordsFa = listOf("صبوری", "شکیبایی", "شجاعت"),
            uprightMeaningFa = "قدرت واقعی تو در آرامش و مهربانی استوار است، نه در شتاب یا خشونت. بر چالش درونی غلبه می‌کنی.",
            loveMeaningFa = "درک متقابل و صبوری، پیوند شما را از هر سوءتفاهمی قوی‌تر می‌سازد.",
            dailyAdviceFa = "امروز با لطافت اما استواری با شرایط روبه‌رو شو.",
            yesNoAnswerFa = "بله — با بردباری و اعتمادبه‌نفس نتیجه از آنِ توست.",
            deckCategory = "tarot",
        ),
        DivinationItem(
            id = "tarot_10",
            titleFa = "چرخ سرنوشت (چرخش خوش‌یمن)",
            subtitleEn = "Wheel of Fortune • X",
            symbolEmoji = "🎡",
            keywordsFa = listOf("تغییر", "فرصت", "سرنوشت"),
            uprightMeaningFa = "چرخش مثبت شرایط آغاز شده و رویدادی غیرمنتظره می‌تواند مسیر را به سود تو تغییر دهد.",
            loveMeaningFa = "اتفاقی تازه یا دیدار خوشایندی فضای رابطه را دگرگون می‌کند.",
            dailyAdviceFa = "امروز پذیرای تغییرات ناگهانی باش و فرصت تازه را دریاب.",
            yesNoAnswerFa = "بله — زمان به سود تو در حال گردش است.",
            deckCategory = "tarot",
        ),
        DivinationItem(
            id = "tarot_17",
            titleFa = "ستاره (امید و الهام)",
            subtitleEn = "The Star • XVII",
            symbolEmoji = "🌟",
            keywordsFa = listOf("امید", "شفا", "الهام"),
            uprightMeaningFa = "پس از دوره‌ای پرچالش، نور آرامش و امید به زندگیت بازمی‌گردد. مسیر آینده روشن‌تر از آن چیزی است که می‌پنداری.",
            loveMeaningFa = "التیام دل و گشوده‌شدن قلب به روی محبت صادقانه.",
            dailyAdviceFa = "امروز با امیدواری به آینده بنگر و رویایت را باور داشته باش.",
            yesNoAnswerFa = "قطعاً بله — نشانه‌ای سرشار از امید و روشنایی.",
            deckCategory = "tarot",
        ),
        DivinationItem(
            id = "tarot_18",
            titleFa = "ماه (عبور از ابهام)",
            subtitleEn = "The Moon • XVIII",
            symbolEmoji = "🌒",
            keywordsFa = listOf("رؤیا", "تردید", "کشف"),
            uprightMeaningFa = "برخی جزئیات هنوز در سایه هستند؛ از قضاوت عجولانه پرهیز کن تا مه کنار برود و واقعیت نمایان شود.",
            loveMeaningFa = "نیاز به گفتگوی شفاف برای زدودن سوءبرداشت‌ها وجود دارد.",
            dailyAdviceFa = "امروز به جای حدس زدن، پرسش روشن بپرس و آرام بمان.",
            yesNoAnswerFa = "فعلاً نه — ابتدا ابهام‌ها را روشن کن.",
            deckCategory = "tarot",
        ),
        DivinationItem(
            id = "tarot_19",
            titleFa = "خورشید (شادی و درخشش)",
            subtitleEn = "The Sun • XIX",
            symbolEmoji = "☀️",
            keywordsFa = listOf("شادی", "وضوح", "موفقیت"),
            uprightMeaningFa = "نور شفافیت، موفقیت و سرزندگی بر کار و زندگی‌ات می‌تابد. زمانی عالی برای دیده شدن و جشن گرفتن پیشرفت‌هاست.",
            loveMeaningFa = "رابطه‌ای گرم، صمیمی و سرشار از لبخند و صداقت.",
            dailyAdviceFa = "امروز شادی‌ات را با دیگران شریک شو و بدرخش.",
            yesNoAnswerFa = "بله، با درخشش کامل — روشن‌ترین کارت موفقیت.",
            deckCategory = "tarot",
        ),
        DivinationItem(
            id = "tarot_21",
            titleFa = "جهان (تکامل و گشایش)",
            subtitleEn = "The World • XXI",
            symbolEmoji = "🪐",
            keywordsFa = listOf("تکمیل", "دستاورد", "گشایش"),
            uprightMeaningFa = "یک چرخه مهم با موفقیت به پایان می‌رسد و آماده ورود به مرحله‌ای والاتر و پربارتر می‌شوی.",
            loveMeaningFa = "احساس کامل بودن و هماهنگی عمیق در پیوند عاطفی.",
            dailyAdviceFa = "امروز بابت مسیری که پیموده‌ای قدردان خودت باش.",
            yesNoAnswerFa = "بله — گشایش و به ثمر نشستن کامل انتظار توست.",
            deckCategory = "tarot",
        ),
    )

    val coffeeSymbols: List<DivinationItem> = listOf(
        DivinationItem(
            id = "coffee_bird",
            titleFa = "پرنده خوش‌خبر در لبه فنجان",
            subtitleEn = "نشان پیغام تازه",
            symbolEmoji = "🕊️",
            keywordsFa = listOf("خبر خوش", "نامه", "دیدار"),
            uprightMeaningFa = "پیامی که مدت‌ها منتظرش بودی از سوی دوستی دور یا همکار به دستت می‌رسد و دلگرم می‌شوی.",
            loveMeaningFa = "تماس یا پیام محبت‌آمیزی که دلتنگی را برطرف می‌کند.",
            dailyAdviceFa = "امروز گوش به زنگ خبرهای تازه و گفتگوهای گرم باش.",
            yesNoAnswerFa = "بله — خبر خوش در راه است.",
            deckCategory = "coffee",
        ),
        DivinationItem(
            id = "coffee_key",
            titleFa = "کلید طلایی در میانه فنجان",
            subtitleEn = "گشایش درهای بسته",
            symbolEmoji = "🗝️",
            keywordsFa = listOf("راه‌حل", "گشایش", "فرصت"),
            uprightMeaningFa = "گره‌ای که به نظرت پیچیده می‌آمد با یک ایده هوشمندانه یا کمک شخصی آگاه باز می‌شود.",
            loveMeaningFa = "کلید نزدیک شدن به قلب مقابل در صراحت و احترام است.",
            dailyAdviceFa = "امروز از زاویه‌ای تازه به مسئله نگاه کن؛ راه‌حل نزدیک است.",
            yesNoAnswerFa = "بله — کلید گشایش در دست توست.",
            deckCategory = "coffee",
        ),
        DivinationItem(
            id = "coffee_sunburst",
            titleFa = "خورشید و هلال در بن فنجان",
            subtitleEn = "اقبال و آرامش",
            symbolEmoji = "🌅",
            keywordsFa = listOf("روشنایی", "امید", "آرامش"),
            uprightMeaningFa = "تردیدهای اخیر جای خود را به اطمینان خاطر می‌دهند و پروژه‌ای مالی یا شخصی رونق می‌گیرد.",
            loveMeaningFa = "روزهایی پر از آرامش و تفاهم پیش رو دارید.",
            dailyAdviceFa = "با ذهنی آرام و قلبی مطمئن روزت را آغاز کن.",
            yesNoAnswerFa = "بله — روشنایی و گشایش همراه توست.",
            deckCategory = "coffee",
        ),
        DivinationItem(
            id = "coffee_tree",
            titleFa = "درخت پرشاخه در دیواره فنجان",
            subtitleEn = "ریشه‌داری و رشد",
            symbolEmoji = "🌳",
            keywordsFa = listOf("ثبات", "خانواده", "پیشرفت"),
            uprightMeaningFa = "پشتکار تو به ثمر می‌نشیند و جایگاهت در کار و خانواده استوارتر می‌شود.",
            loveMeaningFa = "پیوندی ریشه‌دار و آینده‌دار که بر پایه اعتماد ساخته می‌شود.",
            dailyAdviceFa = "روی کارهای ماندگار و روابط اصیل سرمایه‌گذاری کن.",
            yesNoAnswerFa = "بله — پایه‌های محکمی در حال شکل‌گیری است.",
            deckCategory = "coffee",
        ),
    )

    val hafezGhazals: List<DivinationItem> = listOf(
        DivinationItem(
            id = "hafez_1",
            titleFa = "شب تاریک و بیم موج و گردابی چنین هایل...",
            subtitleEn = "غزل اول • دل قوی دار",
            symbolEmoji = "📜",
            keywordsFa = listOf("گذر از سختی", "همراهی", "گشایش"),
            uprightMeaningFa = "لسان‌الغیب می‌فرماید: اگرچه آغاز مسیر دشوار می‌نماید، با توکل و همت بلند، سختی‌ها می‌گذرند و به ساحل آرامش می‌رسی.",
            loveMeaningFa = "عشق اصیل در آزمون شکیبایی پخته‌تر می‌شود؛ دلت را محکم نگاه دار.",
            dailyAdviceFa = "امروز از بزرگی کار نهراس و با امید قدم بردار.",
            yesNoAnswerFa = "بله — پس از صبوری، گشایش قطعی است.",
            deckCategory = "hafez",
        ),
        DivinationItem(
            id = "hafez_2",
            titleFa = "در ازل پرتو حسنت ز تجلی دم زد...",
            subtitleEn = "غزل صفا • نور و محبت",
            symbolEmoji = "🕯️",
            keywordsFa = listOf("عشق", "الهام", "صفای دل"),
            uprightMeaningFa = "پرتو امید و ذوق در دلت روشن شده است. نیت تو از سر صداقت است و نتیجه آن موجب شادی خاطر خواهد شد.",
            loveMeaningFa = "پاسخ محبت تو با گرمی و صداقت بازمی‌گردد.",
            dailyAdviceFa = "امروز با نگاهی پر از مهر با اطرافیان سخن بگو.",
            yesNoAnswerFa = "بله — نیتت پاک و فرخنده است.",
            deckCategory = "hafez",
        ),
        DivinationItem(
            id = "hafez_3",
            titleFa = "یوسف گمگشته بازآید به کنعان غم مخور...",
            subtitleEn = "غزل بشارت • غم مخور",
            symbolEmoji = "🌺",
            keywordsFa = listOf("بشارت", "امید", "بازگشت آرامش"),
            uprightMeaningFa = "دوران انتظار به سر می‌رسد و کلبه احزان روزی گلستان می‌شود. دل به اندوه مسپار که حالِ خوب در راه است.",
            loveMeaningFa = "آشتی، بازگشت صمیمیت و دلگرمی تازه در انتظار است.",
            dailyAdviceFa = "امروز اندوه دیروز را رها کن و به بشارت فردا لبخند بزن.",
            yesNoAnswerFa = "قطعاً بله — پیام روشن امید و گشایش.",
            deckCategory = "hafez",
        ),
        DivinationItem(
            id = "hafez_4",
            titleFa = "مژده ای دل که مسیحا نفسی می‌آید...",
            subtitleEn = "غزل نسیم • خبر خوش",
            symbolEmoji = "✨",
            keywordsFa = listOf("مژده", "نفس تازه", "شادی"),
            uprightMeaningFa = "نسیم خوشی در زندگی‌ات می‌وزد که خستگی‌های گذشته را می‌شوید و فصل تازه‌ای از نشاط را آغاز می‌کند.",
            loveMeaningFa = "سخنی دلنشین یا دیداری امیدبخش قلبت را زنده می‌کند.",
            dailyAdviceFa = "درهای دلت را به روی خبرهای خوب باز بگذار.",
            yesNoAnswerFa = "بله — مژده‌ای خوش نزدیک است.",
            deckCategory = "hafez",
        ),
    )

    val otherSymbols: List<DivinationItem> = listOf(
        DivinationItem(
            id = "len_clover",
            titleFa = "شبدر چهارپر (لنورماند)",
            subtitleEn = "The Clover • 2",
            symbolEmoji = "🍀",
            keywordsFa = listOf("خوش‌شانسی", "فرصت کوتاه", "لبخند"),
            uprightMeaningFa = "شانس کوچک اما بسیار دلنشینی در کوتاه‌مدت نصیبت می‌شود. فرصت پیش‌آمده را سریع غنیمت بشمار.",
            loveMeaningFa = "لحظه‌ای شاد و بی‌تکلف که روحیه هر دو نفر را تازه می‌کند.",
            dailyAdviceFa = "امروز نشانه‌های کوچک خوش‌یمنی را قدر بدان.",
            yesNoAnswerFa = "بله — زمان مناسبی برای اقدام است.",
            deckCategory = "lenormand",
        ),
        DivinationItem(
            id = "len_compass",
            titleFa = "ستاره راهنما (لنورماند)",
            subtitleEn = "The Stars • 16",
            symbolEmoji = "🧭",
            keywordsFa = listOf("وضوح", "مسیر درست", "پیشرفت"),
            uprightMeaningFa = "جهت‌گیری تو کاملاً درست است؛ برنامه‌ریزی روشن تو را دقیقاً به مقصدی که می‌خواهی می‌رساند.",
            loveMeaningFa = "هم‌راستایی در خواسته‌ها و تصویر مشترک از آینده.",
            dailyAdviceFa = "به قطب‌نمای درونی و برنامه اصلی خود پایبند بمان.",
            yesNoAnswerFa = "بله — مسیر روشنی در پیش داری.",
            deckCategory = "lenormand",
        ),
        DivinationItem(
            id = "pasoor_hearts_ace",
            titleFa = "تک دل (پاسور)",
            subtitleEn = "Ace of Hearts",
            symbolEmoji = "♥️",
            keywordsFa = listOf("خانه دل", "محبت", "آغاز احساسی"),
            uprightMeaningFa = "خبر خوش خانوادگی، آرامش در خانه و گرمای روابط دوستانه در پیش است.",
            loveMeaningFa = "صمیمیت عمیق و نشانه‌ای زیبا از عشق واقعی.",
            dailyAdviceFa = "امروز برای عزیزانت وقت بگذار و محبتت را ابراز کن.",
            yesNoAnswerFa = "بله — با گرمای قلب و رضایت خاطر.",
            deckCategory = "pasoor",
        ),
        DivinationItem(
            id = "pasoor_diamonds_king",
            titleFa = "شاه خشت (پاسور)",
            subtitleEn = "King of Diamonds",
            symbolEmoji = "♦️",
            keywordsFa = listOf("موفقیت مالی", "مدیریت", "حمایت"),
            uprightMeaningFa = "تصمیم‌های هوشمندانه مالی یا حمایت فردی با تجربه، جایگاه شغلی و مادی تو را تقویت می‌کند.",
            loveMeaningFa = "ثبات، وفاداری و احساس امنیت در کنار شریک زندگی.",
            dailyAdviceFa = "امروز با منطق روشن و حساب‌شده تصمیم مالی بگیر.",
            yesNoAnswerFa = "بله — با تدبیر و برنامه‌ریزی موفق می‌شوی.",
            deckCategory = "pasoor",
        ),
        DivinationItem(
            id = "pasoor_spades_ace",
            titleFa = "تک پیک (پاسور)",
            subtitleEn = "Ace of Spades",
            symbolEmoji = "♠️",
            keywordsFa = listOf("تصمیم قاطع", "گذار", "قدرت"),
            uprightMeaningFa = "زمان برش تردیدها و تصمیم قطعی فرا رسیده؛ تغییری جدی به نفع شفافیت رخ می‌دهد.",
            loveMeaningFa = "روشن‌شدن مرزها و گفتگوی صریح برای عبور از ابهام.",
            dailyAdviceFa = "امروز یک تصمیم معوق را با شجاعت نهایی کن.",
            yesNoAnswerFa = "تنها با قاطعیت و کنار گذاشتن تردید.",
            deckCategory = "pasoor",
        ),
        DivinationItem(
            id = "pasoor_clubs_queen",
            titleFa = "بی‌بی گشنیز (پاسور)",
            subtitleEn = "Queen of Clubs",
            symbolEmoji = "♣️",
            keywordsFa = listOf("همکاری", "دوست حامی", "پیشرفت"),
            uprightMeaningFa = "بانویی باهوش و خوش‌فکر یا همکاری دوستانه در کار به کمک شما می‌آید.",
            loveMeaningFa = "گفتگوی گرم و مشاوره‌ای دلگرم‌کننده از سوی دوستی نزدیک.",
            dailyAdviceFa = "امروز از مشورت و هم‌افزایی تیمی بهره ببر.",
            yesNoAnswerFa = "بله — همراهی مثبت در کنار توست.",
            deckCategory = "pasoor",
        ),
        DivinationItem(
            id = "pasoor_hearts_queen",
            titleFa = "بی‌بی دل (پاسور)",
            subtitleEn = "Queen of Hearts",
            symbolEmoji = "♥️",
            keywordsFa = listOf("مهربانی", "وفاداری", "آرامش خانه"),
            uprightMeaningFa = "محبت بی‌پرده، دلسوزی و خبر خوش عاطفی فضای پیرامون شما را گرم می‌کند.",
            loveMeaningFa = "احساس عمیق متقابل و وفاداری قلبی.",
            dailyAdviceFa = "با نرمی و لبخند با اطرافیان برخورد کن.",
            yesNoAnswerFa = "بله — بسیار خوش‌یمن در روابط.",
            deckCategory = "pasoor",
        ),
        DivinationItem(
            id = "pasoor_diamonds_ten",
            titleFa = "ده خشت (پاسور)",
            subtitleEn = "Ten of Diamonds",
            symbolEmoji = "♦️",
            keywordsFa = listOf("برکت مالی", "گشایش", "دستاورد"),
            uprightMeaningFa = "گشایش مالی ملموس، تسویه حساب خوشایند یا سفر سودآور در پیش است.",
            loveMeaningFa = "احساس امنیت و رفاه مشترک در زندگی.",
            dailyAdviceFa = "قدر فرصت مالی امروز را بدان و پس‌انداز هوشمندانه داشته باش.",
            yesNoAnswerFa = "قطعاً بله — نشانه روشنی از فراوانی.",
            deckCategory = "pasoor",
        ),
    )

    fun itemsForCategory(categoryId: String): List<DivinationItem> {
        return when (categoryId) {
            "tarot", "love", "daily" -> TarotDeckDataset.allCards.map { it.toDivinationItem() }
            "coffee" -> coffeeSymbols
            "hafez" -> hafezGhazals
            "lenormand" -> LenormandDeckDataset.allCards.map { it.toDivinationItem() }
            "oracle" -> OracleDeckDataset.allCards.map { it.toDivinationItem() }
            "pasoor" -> otherSymbols.filter { it.deckCategory == "pasoor" }
            else -> TarotDeckDataset.allCards.map { it.toDivinationItem() }
        }
    }

    fun getCategory(categoryId: String): FortuneCategory {
        if (categoryId == "other") {
            return FortuneCategory(
                id = "other",
                titleFa = "بله یا خیر",
                shortDescFa = "پاسخ روشن به یک پرسش مشخص",
                defaultMode = FortuneMode.YES_NO,
                accentTag = "فوری",
            )
        }
        return categories.firstOrNull { it.id == categoryId } ?: categories.first()
    }

    fun dailyCardForDate(dateKey: String, savedCardId: String): DivinationItem {
        val fullDeck = TarotDeckDataset.allCards
        if (savedCardId.isNotBlank()) {
            fullDeck.firstOrNull { it.id == savedCardId }?.let { return it.toDivinationItem() }
            tarotCards.firstOrNull { it.id == savedCardId }?.let { fallback ->
                val matchingFull = fullDeck.firstOrNull {
                    fallback.subtitleEn.startsWith(it.titleEn, ignoreCase = true)
                }
                return matchingFull?.toDivinationItem() ?: fallback
            }
        }
        val seed = dateKey.hashCode()
        val idx = kotlin.math.abs(seed) % fullDeck.size
        return fullDeck[idx].toDivinationItem()
    }

    fun buildReading(
        category: FortuneCategory,
        mode: FortuneMode,
        question: String,
        selectedItems: List<DivinationItem>,
    ): GeneratedReading {
        val positions = when (mode) {
            FortuneMode.THREE_CARD -> listOf("گذشته و ریشه", "وضعیت کنونی", "چشم‌انداز آینده")
            FortuneMode.LOVE -> listOf("احساس تو", "انرژی طرف مقابل", "مسیر پیوند شما")
            FortuneMode.DAILY -> listOf("پیام امروز")
            FortuneMode.YES_NO -> listOf("پاسخ نیت شما")
            else -> if (selectedItems.size == 1) listOf("نشان منتخب") else listOf("نیت و شروع", "جریان انرژی", "جمع‌بندی و توصیه")
        }

        val individualText = buildString {
            selectedItems.forEachIndexed { index, item ->
                val posLabel = positions.getOrElse(index) { "کارت ${index + 1}" }
                val meaning = when (mode) {
                    FortuneMode.LOVE -> item.loveMeaningFa
                    FortuneMode.DAILY -> item.dailyAdviceFa
                    FortuneMode.YES_NO -> item.yesNoAnswerFa
                    else -> item.uprightMeaningFa
                }
                append("• $posLabel — ${item.symbolEmoji} ${item.titleFa}:\n$meaning")
                if (index < selectedItems.lastIndex) append("\n\n")
            }
        }

        val keywordsCombined = selectedItems.flatMap { it.keywordsFa }.distinct().take(4).joinToString("، ")
        val combinedSummary = buildString {
            if (question.isNotBlank()) {
                append("برای نیت «${question.trim()}»، ")
            }
            when (mode) {
                FortuneMode.YES_NO -> {
                    val primary = selectedItems.firstOrNull()
                    append("${primary?.yesNoAnswerFa ?: "نشانه‌ای روشن پیش روست."}\n\n")
                    append("${primary?.uprightMeaningFa ?: ""}")
                }
                FortuneMode.DAILY -> {
                    val primary = selectedItems.firstOrNull()
                    append("کارت امروز شما «${primary?.titleFa ?: ""}» است. ")
                    append("${primary?.uprightMeaningFa ?: ""}\n\nتوصیه امروز: ${primary?.dailyAdviceFa ?: ""}")
                }
                else -> {
                    append("کلیدواژه‌های اصلی چیدمان شما: $keywordsCombined.\n")
                    append("پیوند میان نشانه‌های انتخاب‌شده نشان می‌دهد که با تلفیق آرامش درونی، نگاه روشن و گام‌های پیوسته، می‌توانید بهترین بهره را از این مرحله ببرید. به ندای قلب خود گوش دهید و فرصت پیش رو را با آگاهی در آغوش بگیرید.")
                }
            }
        }

        return GeneratedReading(
            category = category,
            mode = mode,
            question = question.trim(),
            items = selectedItems,
            positionLabels = positions,
            individualReadingsText = individualText,
            combinedSummaryText = combinedSummary,
        )
    }

    fun drawRandomItems(categoryId: String, count: Int): List<DivinationItem> {
        val pool = itemsForCategory(categoryId)
        return pool.shuffled(Random(System.currentTimeMillis())).take(count.coerceAtMost(pool.size))
    }
}
