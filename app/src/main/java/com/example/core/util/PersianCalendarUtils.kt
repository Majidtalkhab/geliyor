package com.example.core.util

import java.util.Calendar

enum class DayAuspiciousStatus(
    val labelFa: String,
    val shortBadgeFa: String,
) {
    SAAD_AKBAR("سعد اکبر (بسیار مبارک)", "سعد اکبر"),
    SAAD("سعد (مبارک و مناسب)", "سعد"),
    MOMTAZEJ("ممتزج (میانه و مناسب امور علمی)", "ممتزج"),
    NAHS_CAUTION("نحس / نیازمند احتیاط و صدقه", "نحس و احتیاط"),
}

data class ShamsiDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val monthNameFa: String,
    val dayOfWeekFa: String,
    val dayOfWeekIndexSaturdayZero: Int, // 0=Saturday .. 6=Friday
) {
    fun formattedFa(): String =
        "$dayOfWeekFa، ${day.toPersianDigits()} $monthNameFa ${year.toPersianDigits()}"
}

data class HijriQamariDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val monthNameFa: String,
) {
    fun formattedFa(): String =
        "${day.toPersianDigits()} $monthNameFa ${year.toPersianDigits()}"
}

data class DayGuidance(
    val offsetFromToday: Int,
    val shamsi: ShamsiDate,
    val hijri: HijriQamariDate,
    val status: DayAuspiciousStatus,
    val planetFa: String,
    val recommendedFa: List<String>,
    val cautionFa: List<String>,
    val lunarNoteFa: String,
    val zekrFa: String,
    val bestHoursFa: String,
)

object PersianCalendarUtils {

    private val shamsiMonths = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
    )

    private val hijriMonths = listOf(
        "محرم", "صفر", "ربیع‌الاول", "ربیع‌الثانی", "جمادی‌الاول", "جمادی‌الثانی",
        "رجب", "شعبان", "رمضان", "شوال", "ذی‌القعده", "ذی‌الحجه",
    )

    private val weekDaysSaturdayZero = listOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه",
    )

    // Traditional Nahs days in Hijri Qamari month (ایام نحس مشهور قمری)
    private val traditionalNahsQamariDays = setOf(3, 5, 13, 16, 21, 24, 25)
    private val traditionalSaadQamariDays = setOf(1, 2, 4, 6, 7, 8, 10, 12, 14, 15, 17, 19, 20, 22, 27, 29)

    fun guidanceForOffset(offsetDays: Int): DayGuidance {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, offsetDays)
        }
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)

        val satZeroDow = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> 0
            Calendar.SUNDAY -> 1
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            else -> 6
        }

        val shamsi = gregorianToShamsi(gy, gm, gd, satZeroDow)
        val hijri = gregorianToHijriQamari(gy, gm, gd)

        val (planet, weeklyStatus, rec, cau, zekr, hours) = weeklyProfile(satZeroDow)

        val isQamariNahs = hijri.day in traditionalNahsQamariDays || hijri.day >= 29 && hijri.month == 2
        val isQamariSaad = hijri.day in traditionalSaadQamariDays

        val combinedStatus = when {
            weeklyStatus == DayAuspiciousStatus.SAAD_AKBAR && !isQamariNahs -> DayAuspiciousStatus.SAAD_AKBAR
            weeklyStatus == DayAuspiciousStatus.NAHS_CAUTION && isQamariNahs -> DayAuspiciousStatus.NAHS_CAUTION
            isQamariNahs && weeklyStatus != DayAuspiciousStatus.SAAD_AKBAR -> DayAuspiciousStatus.NAHS_CAUTION
            weeklyStatus == DayAuspiciousStatus.SAAD_AKBAR && isQamariNahs -> DayAuspiciousStatus.MOMTAZEJ
            else -> weeklyStatus
        }

        val lunarNote = when {
            isQamariNahs ->
                "امروز ${hijri.day.toPersianDigits()} ${hijri.monthNameFa} جزو ایام نیازمند احتیاط در تقویم قمری است؛ پیش از امور مهم صدقه بدهید و کارهای بزرگ را با توکل یا در روز سعدتر انجام دهید."
            isQamariSaad ->
                "روز ${hijri.day.toPersianDigits()} ${hijri.monthNameFa} در تقویم قمری از ایام سعد و خوش‌یمن برای نیت‌های خیر، عقد، سفر و گشایش کارها به‌شمار می‌آید."
            else ->
                "روز ${hijri.day.toPersianDigits()} ${hijri.monthNameFa} وضعیت قمری متعادل دارد و کیفیت اصلی روز بر پایه کوکب حاکم (${planet}) ارزیابی می‌شود."
        }

        return DayGuidance(
            offsetFromToday = offsetDays,
            shamsi = shamsi,
            hijri = hijri,
            status = combinedStatus,
            planetFa = planet,
            recommendedFa = rec,
            cautionFa = cau,
            lunarNoteFa = lunarNote,
            zekrFa = zekr,
            bestHoursFa = hours,
        )
    }

    fun isQamariDayNahs(qamariDay: Int): Boolean = qamariDay in traditionalNahsQamariDays

    fun isQamariDaySaad(qamariDay: Int): Boolean = qamariDay in traditionalSaadQamariDays

    private data class WeeklyProfile(
        val planet: String,
        val status: DayAuspiciousStatus,
        val recommended: List<String>,
        val caution: List<String>,
        val zekr: String,
        val bestHours: String,
    )

    private fun weeklyProfile(satZeroDow: Int): WeeklyProfile = when (satZeroDow) {
        0 -> WeeklyProfile(
            planet = "زحل (کیوان)",
            status = DayAuspiciousStatus.NAHS_CAUTION,
            recommended = listOf("نظم‌بخشی به کارهای ناتمام", "برنامه‌ریزی بلندمدت و بایگانی", "امور کشاورزی و ساختمانی"),
            caution = listOf("پرهیز از آغاز پروژه‌های شتاب‌زده", "احتیاط در معاملات پرریسک", "پیشنهاد صدقه صبحگاهی"),
            zekr = "یا رَبَّ العالَمین (۱۰۰ مرتبه)",
            bestHours = "ساعت ۱۰ تا ۱۲ و ۱۶ تا ۱۷",
        )
        1 -> WeeklyProfile(
            planet = "شمس (خورشید)",
            status = DayAuspiciousStatus.SAAD,
            recommended = listOf("شروع کارهای جدید و هدفمند", "دیدار با مدیران و بزرگان", "پیگیری امور شغلی و اداری"),
            caution = listOf("پرهیز از غرور و لجاجت", "دقت در تعهدات مالی سنگین"),
            zekr = "یا ذَاالجَلالِ وَالاِکرام (۱۰۰ مرتبه)",
            bestHours = "ساعت ۸ تا ۱۱ صبح",
        )
        2 -> WeeklyProfile(
            planet = "قمر (ماه)",
            status = DayAuspiciousStatus.SAAD,
            recommended = listOf("سفر و جابجایی", "امور عاطفی، خانوادگی و خانه", "خرید و فروش و نوشتن نامه یا پیام مهم"),
            caution = listOf("پرهیز از تصمیم‌گیری در حالت هیجان", "حفظ آرامش در گفتگوهای حساس"),
            zekr = "یا قاضِیَ الحاجات (۱۰۰ مرتبه)",
            bestHours = "ساعت ۹ تا ۱۲ و غروب تا ۲۱",
        )
        3 -> WeeklyProfile(
            planet = "مریخ (بهرام)",
            status = DayAuspiciousStatus.NAHS_CAUTION,
            recommended = listOf("ورزش و فعالیت بدنی", "پیگیری کارهایی که نیاز به شجاعت دارند", "تعمیر و اصلاح امور فنی"),
            caution = listOf("پرهیز جدی از مشاجره و تندخویی", "تعویق عقد یا امضای قراردادهای حساس در صورت امکان"),
            zekr = "یا اَرحَمَ الرّاحِمین (۱۰۰ مرتبه)",
            bestHours = "ساعت ۹ تا ۱۱ صبح",
        )
        4 -> WeeklyProfile(
            planet = "عطارد (تیر)",
            status = DayAuspiciousStatus.MOMTAZEJ,
            recommended = listOf("آموزش، مطالعه و یادگیری", "نگارش، حسابداری و برنامه‌ریزی", "معاملات تجاری و مذاکره"),
            caution = listOf("دقت مضاعف در جزئیات قراردادها", "پرهیز از پراکنده‌کاری ذهنی"),
            zekr = "یا حَیُّ یا قَیّوم (۱۰۰ مرتبه)",
            bestHours = "ساعت ۸:۳۰ تا ۱۱:۳۰ و ۱۵ تا ۱۷",
        )
        5 -> WeeklyProfile(
            planet = "مشتری (برجیس)",
            status = DayAuspiciousStatus.SAAD_AKBAR,
            recommended = listOf("عقد، خواستگاری و آشتی", "شروع کسب‌وکار و امضای قرارداد مهم", "سفر، کارهای خیر و نیت‌های معنوی"),
            caution = listOf("از فرصت پرنور امروز با نیت پاک بهره ببرید و در امور حق تردید نکنید"),
            zekr = "لا اِلٰهَ اِلّا اللهُ المَلِکُ الحَقُّ المُبین (۱۰۰ مرتبه)",
            bestHours = "ساعت ۸ تا ۱۲ و عصر ۱۶ تا ۱۹",
        )
        else -> WeeklyProfile(
            planet = "زهره (ناهید)",
            status = DayAuspiciousStatus.SAAD,
            recommended = listOf("دیدارهای عاطفی و پیوندهای قلبی", "امور هنری، زیبایی و آراستگی", "صلح و آشتی و صله رحم"),
            caution = listOf("پرهیز از اسراف مالی", "اختصاص زمان به آرامش و معنویت"),
            zekr = "اللّهم صَلِّ عَلی مُحَمَّدٍ وَ آلِ مُحَمَّد (۱۰۰ مرتبه)",
            bestHours = "ساعت ۹ تا ۱۱ و ۱۸ تا ۲۱",
        )
    }

    private fun gregorianToShamsi(gy: Int, gm: Int, gd: Int, satZeroDow: Int): ShamsiDate {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
            ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return ShamsiDate(
            year = jy,
            month = jm,
            day = jd,
            monthNameFa = shamsiMonths.getOrElse(jm - 1) { "" },
            dayOfWeekFa = weekDaysSaturdayZero.getOrElse(satZeroDow) { "" },
            dayOfWeekIndexSaturdayZero = satZeroDow,
        )
    }

    private fun gregorianToHijriQamari(gy: Int, gm: Int, gd: Int): HijriQamariDate {
        val a = (14 - gm) / 12
        val y = gy + 4800 - a
        val m = gm + 12 * a - 3
        val jdn = gd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045

        var l = jdn - 1948440 + 10632
        val n = (l - 1) / 10631
        l = l - 10631 * n + 354
        val j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238)
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val hm = (24 * l) / 709
        val hd = l - (709 * hm) / 24
        val hy = 30 * n + j - 30
        return HijriQamariDate(
            year = hy,
            month = hm,
            day = hd,
            monthNameFa = hijriMonths.getOrElse(hm - 1) { "" },
        )
    }
}
