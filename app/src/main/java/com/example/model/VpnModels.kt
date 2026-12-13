package com.example.model

enum class ConnectionStatus(
    val englishLabel: String,
    val persianLabel: String,
    val subHint: String
) {
    DISCONNECTED(
        englishLabel = "Disconnected",
        persianLabel = "اتصال برقرار نیست",
        subHint = "برای اتصال امن به سرور انتخابی روی دکمه استیل لمس کنید"
    ),
    CONNECTING(
        englishLabel = "Connecting",
        persianLabel = "در حال اتصال به سرور...",
        subHint = "آماده‌سازی config و برقراری تونل رمزنگاری‌شده"
    ),
    CONNECTED(
        englishLabel = "Connected",
        persianLabel = "متصل و ایمن‌شده",
        subHint = "ترافیک شما با رمزنگاری متالیک محافظت می‌شود"
    )
}

enum class ScreenDestination {
    SPLASH,
    HOME,
    SPEED_TEST,
    SETTINGS
}

enum class SpeedTestPhase(val labelFa: String, val labelEn: String) {
    IDLE(labelFa = "آماده شروع تست سرعت", labelEn = "READY"),
    PING(labelFa = "در حال سنجش پینگ و تاخیر...", labelEn = "PING"),
    DOWNLOAD(labelFa = "در حال تست سرعت دانلود...", labelEn = "DOWNLOAD"),
    UPLOAD(labelFa = "در حال تست سرعت آپلود...", labelEn = "UPLOAD"),
    COMPLETED(labelFa = "تست سرعت با موفقیت تکمیل شد", labelEn = "COMPLETED"),
    ERROR(labelFa = "خطا در انجام تست سرعت", labelEn = "ERROR")
}

enum class ServerFilterTab(val titleFa: String, val badgeText: String) {
    FREE_ONLY(titleFa = "سرورهای رایگان", badgeText = "Free"),
    ALL_SERVERS(titleFa = "همه سرورها", badgeText = "All")
}

data class VpnServer(
    val id: String,
    val serverName: String,
    val countryNameFa: String,
    val countryNameEn: String,
    val cityNameFa: String,
    val flagEmoji: String,
    val pingMs: Int,
    val protocol: String,
    val config: String,
    val loadPercent: Int = 28,
    val ipPreview: String = "185.220.101.44",
    val isFree: Boolean = true,
    val tierLabel: String = "رایگان / Free",
    val endpointHost: String = ""
) {
    val name: String get() = serverName
    val country: String get() = countryNameFa
    val ping: Int get() = pingMs
}

data class ServerPingTestResult(
    val isTesting: Boolean = false,
    val serverId: String? = null,
    val serverName: String? = null,
    val measuredPingMs: Int? = null,
    val statusSummaryFa: String? = null
)

data class TunnelApp(
    val id: String,
    val name: String,
    val packageName: String,
    val categoryFa: String,
    val isSelected: Boolean
)

data class SpeedTestState(
    val isRunning: Boolean = false,
    val phase: SpeedTestPhase = SpeedTestPhase.IDLE,
    val progress: Float = 0f,
    val stageLabel: String = "آماده سنجش پینگ، دانلود و آپلود",
    val liveSpeedMbps: Float = 0f,
    val peakSpeedMbps: Float = 0f,
    val downloadMbps: Float? = null,
    val uploadMbps: Float? = null,
    val pingMs: Int? = null,
    val jitterMs: Int? = null,
    val speedSamples: List<Float> = emptyList(),
    val errorMessage: String? = null,
    val testedServerLabel: String = "Cloudflare Edge / Global CDN",
    val lastTestedServerName: String? = null
)

enum class InfoDialogType(
    val titleFa: String,
    val subtitleEn: String,
    val badgeText: String,
    val bulletPoints: List<String>,
    val footerNote: String
) {
    GUIDE(
        titleFa = "راهنمای استفاده از DaniVpn",
        subtitleEn = "USER GUIDE & QUICK TIPS",
        badgeText = "SteelGuard v2.4",
        bulletPoints = listOf(
            "اتصال تک‌لمسی: با لمس دکمه دایره‌ای مرکزی در صفحه اصلی، رشته config سرور منتخب آماده و اتصال در کمتر از ۲ ثانیه برقرار می‌شود.",
            "سرورهای رایگان (Free): لیست سرورها و پیام اطلاع‌رسانی بالای صفحه به صورت خودکار از SERVERS_JSON_URL دریافت و در حافظه محلی ذخیره می‌شوند.",
            "تست سریع اتصال: دکمه «تست سریع اتصال» پینگ لحظه‌ای، نوسان (Jitter) و سرعت دانلود/آپلود مسیر فعلی را شبیه‌سازی و بررسی می‌کند.",
            "قابلیت Split Tunneling: از بخش تنظیمات می‌توانید مشخص کنید کدام اپلیکیشن‌ها از تونل DaniVpn عبور کنند و کدام برنامه‌ها مستقیم به اینترنت متصل شوند."
        ),
        footerNote = "نکته: برای کمترین تاخیر در بازی‌ها، سرورهای رایگان آلمان، فنلاند یا امارات را انتخاب کنید."
    ),
    ABOUT(
        titleFa = "درباره DaniVpn",
        subtitleEn = "ABOUT DANIVPN ARCHITECTURE",
        badgeText = "Metallic Dark Edition",
        bulletPoints = listOf(
            "هویت بصری: طراحی‌شده با الهام از استیل ضدزنگ و مشکی متالیک (Metallic Black & Brushed Steel) برای تمرکز، خوانایی بالا و حداقل مصرف باتری در نمایشگرهای OLED.",
            "معماری هسته: پشتیبانی از دریافت JSON آنلاین (شامل announcement و آرایه servers با فیلد config) و آماده تحویل مستقیم config به سرویس اندروید VpnService.",
            "شفافیت و سرعت: بدون ذخیره لاگ فعالیت‌ها (Zero-Log Architecture) و مجهز به کش هوشمند آفلاین."
        ),
        footerNote = "نسخه ۱.۰.۰ — طراحی و توسعه‌یافته اختصاصی با رابط کاربری کاملاً تعاملی."
    ),
    SUPPORT(
        titleFa = "پشتیبانی و ارتباط با تیم فنی",
        subtitleEn = "24/7 TECHNICAL SUPPORT",
        badgeText = "پاسخگویی ۲۴ ساعته",
        bulletPoints = listOf(
            "وضعیت شبکه: تمامی نودهای رایگان اروپا، آسیا و آمریکا به صورت خودکار پایش می‌شوند.",
            "تلگرام پشتیبانی: @DaniVpn_Support (پاسخگویی سریع در کمتر از ۱۰ دقیقه)",
            "ایمیل تیم فنی: support@danivpn.io",
            "رفع اشکال سریع: در صورت اختلال روی یک اپراتور، کافیست در بخش سرورها دکمه «بروزرسانی لیست سرورها» را بزنید تا آخرین کانفیگ‌ها دریافت شوند."
        ),
        footerNote = "تیم فنی DaniVpn همواره آماده دریافت پیشنهادات شما برای بهبود تجربه کاربری است."
    )
}
