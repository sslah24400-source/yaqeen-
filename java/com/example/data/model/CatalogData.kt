package com.example.data.model

import com.example.R

object CatalogData {
    val products: List<Product> = listOf(
        // ==================== سكليترات (Throttles) ====================
        Product(
            id = "thr_01",
            nameAr = "سكليتر ديجيتال بشاشة فولت ومفتاح",
            subtitleAr = "مقبض سرعة كامل مع قراءة البطارية الفورية",
            category = PartCategory.THROTTLES,
            priceUsd = 24000.0,
            oldPriceUsd = 29000.0,
            voltageTag = "12V-84V",
            specHighlight = "شاشة LCD + سويتش",
            compatibility = "متوافق مع 36V / 48V / 60V",
            warrantyMonths = 6,
            rating = 4.9,
            reviewCount = 84,
            stockCount = 14,
            descriptionAr = "سكليتر عملي عالي الدقة مزود بشاشة رقمية واضحة لقياس فولتية البطارية بدقة لحظية مع مفتاح تشغيل مدمج ومقبض مانع للانزلاق.",
            specs = listOf(
                "الجهد المدعوم" to "تلقائي 12V إلى 84V",
                "طول الكابل" to "1.6 متر مقاوم للماء",
                "الفيشة" to "3 أسلاك + خط سويتش",
                "قطر المقود" to "22.2 ملم قياسي"
            ),
            imageRes = R.drawable.img_cat_throttle,
            isFeatured = true
        ),
        Product(
            id = "thr_02",
            nameAr = "نصف سكليتر رياضي مع زر سرعات",
            subtitleAr = "نصف قبضة + 3 مستويات سرعة (L/M/H)",
            category = PartCategory.THROTTLES,
            priceUsd = 18000.0,
            voltageTag = "36V-60V",
            specHighlight = "3 سرعات + زر رجوع",
            compatibility = "دراجات شحن وسكوتر كهربائي",
            warrantyMonths = 6,
            rating = 4.7,
            reviewCount = 52,
            stockCount = 9,
            descriptionAr = "نصف سكليتر مريح للقيادة الطويلة يمنع تسارع اليد غير المقصود، مزود بزر تبديل ثلاثي السرعات لترشيد استهلاك البطارية.",
            specs = listOf(
                "النوع" to "نصف قبضة (Half-Twist)",
                "الجهد" to "5V إشارة هول قياسية",
                "الأزرار" to "تبديل 3 سرعات",
                "الخامة" to "مطاط مقوى + ألمنيوم"
            ),
            imageRes = R.drawable.img_cat_throttle,
            isFeatured = false
        ),
        Product(
            id = "thr_03",
            nameAr = "سكليتر إبهامي مع شاشة LED مدمجة",
            subtitleAr = "تحكم بالإبهام دقيق وسريع الاستجابة",
            category = PartCategory.THROTTLES,
            priceUsd = 21000.0,
            voltageTag = "48V",
            specHighlight = "تحكم بالإبهام 48V",
            compatibility = "مخصص لدراجات الشحن والسكوترات 48V",
            warrantyMonths = 6,
            rating = 4.8,
            reviewCount = 41,
            stockCount = 3,
            descriptionAr = "سكليتر إبهامي احترافي يترك مساحة كاملة لقبضة اليد على المقود، مع مؤشر شحن LED ثلاثي الألوان وزاوية ضغط مريحة.",
            specs = listOf(
                "التثبيت" to "جهة اليمين أو اليسار",
                "الجهد المعاير" to "48V (يعمل حتى 54.6V)",
                "الموصل" to "SM 5-Pin / مضاد للرطوبة",
                "المستشعر" to "Hall Effect عالي الحساسية"
            ),
            imageRes = R.drawable.img_cat_throttle,
            isFeatured = false
        ),
        Product(
            id = "thr_04",
            nameAr = "سكليتر برو معدني مقاوم للصدمات",
            subtitleAr = "هيكل CNC مع فيشة ووتر بروف 3 بن",
            category = PartCategory.THROTTLES,
            priceUsd = 32000.0,
            oldPriceUsd = 38000.0,
            voltageTag = "36V-72V",
            specHighlight = "مقاوم للماء IP65",
            compatibility = "دراجات السباق والشحن الثقيل",
            warrantyMonths = 12,
            rating = 4.9,
            reviewCount = 67,
            stockCount = 7,
            descriptionAr = "سكليتر مخصص للأجواء الصعبة والاستخدام اليومي المكثف، بفيشة ووتر بروف محكمة الإغلاق ومغناطيس داخلي سريع الاستجابة.",
            specs = listOf(
                "العزل" to "IP65 مقاوم للمطر والغبار",
                "الفيشة" to "Julet 3-Pin Waterproof",
                "الهيكل" to "سبائك ألمنيوم CNC",
                "العمر الافتراضي" to "+100,000 دورة"
            ),
            imageRes = R.drawable.img_cat_throttle,
            isFeatured = true
        ),

        // ==================== تايرات (Tires) ====================
        Product(
            id = "tir_01",
            nameAr = "تاير توبلس جبلي مقاس 10×2.50",
            subtitleAr = "نقشة عميقة مانعة للانزلاق والتآكل",
            category = PartCategory.TIRES,
            priceUsd = 34000.0,
            oldPriceUsd = 42000.0,
            voltageTag = "10 إنش",
            specHighlight = "توبلس مقوى 4 طبقات",
            compatibility = "سكوترات ودراجات 10 إنش",
            warrantyMonths = 6,
            rating = 4.8,
            reviewCount = 112,
            stockCount = 18,
            descriptionAr = "تاير توبلس سميك 4 طبقات يوفر ثباتاً ممتازاً على الأسفلت والطرق الوعرة مع مقاومة عالية للثقوب والمطبات.",
            specs = listOf(
                "المقاس" to "10 × 2.50 (60/70-6.5)",
                "النوع" to "Tubeless (بدون تيب داخلي)",
                "ضغط الهواء" to "45 - 50 PSI",
                "الحمولة القصوى" to "120 كغم"
            ),
            imageRes = R.drawable.img_cat_tire,
            isFeatured = true
        ),
        Product(
            id = "tir_02",
            nameAr = "تاير دراجة شحن مقاس 14×2.50",
            subtitleAr = "مقوى لتحمل الأوزان العالية والسرعات",
            category = PartCategory.TIRES,
            priceUsd = 39000.0,
            voltageTag = "14 إنش",
            specHighlight = "حمل ثقيل + عزل ثقوب",
            compatibility = "دراجات الشحن الكهربائية 14 إنش",
            warrantyMonths = 6,
            rating = 4.9,
            reviewCount = 95,
            stockCount = 11,
            descriptionAr = "مصمم خصيصاً لدراجات الشحن الكهربائية والتوصيل، بجدار جانبي مدعم ومطاط طبيعي يقلل الاهتزاز ويوفر مدى قيادة أطول.",
            specs = listOf(
                "المقاس" to "14 × 2.50 (64-254)",
                "الطبقات" to "6 PR شديدة التحمل",
                "النقشة" to "طرق معبدة ومبللة",
                "التوافق" to "توبلس أو مع تيب"
            ),
            imageRes = R.drawable.img_cat_tire,
            isFeatured = true
        ),
        Product(
            id = "tir_03",
            nameAr = "تاير صلب خلية نحل مقاس 8.5×2.0",
            subtitleAr = "ضد البنشر نهائياً بدون هواء",
            category = PartCategory.TIRES,
            priceUsd = 29000.0,
            voltageTag = "8.5 إنش",
            specHighlight = "لا ينثقب أبداً",
            compatibility = "سكوترات شاومي وفئتها 8.5 إنش",
            warrantyMonths = 12,
            rating = 4.6,
            reviewCount = 74,
            stockCount = 20,
            descriptionAr = "تاير مطاطي صلب بتصميم خلية النحل الداخلي لامتصاص الصدمات دون الحاجة لتعبئة الهواء أو القلق من المسامير والزجاج.",
            specs = listOf(
                "المقاس" to "8.5 × 2.0",
                "النظام" to "Solid Honeycomb",
                "الوزن" to "680 غرام",
                "مقاومة الثقب" to "100% ضد البنشر"
            ),
            imageRes = R.drawable.img_cat_tire,
            isFeatured = false
        ),
        Product(
            id = "tir_04",
            nameAr = "تاير عريض فات بايك مقاس 20×4.0",
            subtitleAr = "ثبات فائق للرمل والأسفلت والطرق الوعرة",
            category = PartCategory.TIRES,
            priceUsd = 58000.0,
            oldPriceUsd = 68000.0,
            voltageTag = "20 إنش",
            specHighlight = "عريض 4.0 إنش",
            compatibility = "دراجات الفات بايك الكهربائية",
            warrantyMonths = 6,
            rating = 4.9,
            reviewCount = 38,
            stockCount = 4,
            descriptionAr = "تاير فات بايك عريض بقبضة جانبية قوية يمنحك توازناً مذهلاً في المنعطفات وعلى الطرق غير الممهدة.",
            specs = listOf(
                "المقاس" to "20 × 4.0",
                "الكثافة" to "60 TPI",
                "الضغط الموصى به" to "20 - 30 PSI",
                "الطبقة الواقية" to "حزام مضاد للثقوب"
            ),
            imageRes = R.drawable.img_cat_tire,
            isFeatured = false
        ),

        // ==================== بطاريات (Batteries) ====================
        Product(
            id = "bat_01",
            nameAr = "بطارية ليثيوم 48V 20Ah أصلية",
            subtitleAr = "خلايا 18650 عالية الكثافة + نظام حماية BMS",
            category = PartCategory.BATTERIES,
            priceUsd = 240000.0,
            oldPriceUsd = 280000.0,
            voltageTag = "48V",
            specHighlight = "مدى 65-80 كم",
            compatibility = "محركات 500W حتى 1200W",
            warrantyMonths = 12,
            rating = 4.9,
            reviewCount = 136,
            stockCount = 6,
            descriptionAr = "بطارية ليثيوم أيون قوية 48 فولت بسعة 20 أمبير ساعة مزودة بلوحة BMS ذكية 30A للحماية من الشحن الزائد والقصر الكهربائي.",
            specs = listOf(
                "الجهد الاسمي" to "48V (شحن كامل 54.6V)",
                "السعة" to "20Ah (960Wh)",
                "أقصى تفريغ" to "30A مستمر",
                "الفيشة" to "XT60 + منفذ شحن"
            ),
            imageRes = R.drawable.img_cat_battery,
            isFeatured = true
        ),
        Product(
            id = "bat_02",
            nameAr = "بطارية ليثيوم 36V 15Ah مدمجة",
            subtitleAr = "خفيفة الوزن مع قفل ومؤشر طاقة LED",
            category = PartCategory.BATTERIES,
            priceUsd = 175000.0,
            voltageTag = "36V",
            specHighlight = "مدى 45-55 كم",
            compatibility = "محركات 250W حتى 500W",
            warrantyMonths = 12,
            rating = 4.8,
            reviewCount = 64,
            stockCount = 8,
            descriptionAr = "بطارية 36 فولت عملية وخفيفة الوزن مثالية لدراجات التنقل اليومي والسكوترات، تدوم حتى 1000 دورة شحن كاملة.",
            specs = listOf(
                "الجهد الاسمي" to "36V (شحن كامل 42V)",
                "السعة" to "15Ah (540Wh)",
                "BMS مدمج" to "20A ذكي",
                "الوزن" to "3.2 كغم"
            ),
            imageRes = R.drawable.img_cat_battery,
            isFeatured = false
        ),
        Product(
            id = "bat_03",
            nameAr = "بطارية فائقة 60V 25Ah للشحن الثقيل",
            subtitleAr = "أداء جبار للمحركات القوية والطرق الصاعدة",
            category = PartCategory.BATTERIES,
            priceUsd = 345000.0,
            oldPriceUsd = 385000.0,
            voltageTag = "60V",
            specHighlight = "مدى 85-100 كم",
            compatibility = "محركات 1000W حتى 2500W",
            warrantyMonths = 12,
            rating = 5.0,
            reviewCount = 49,
            stockCount = 2,
            descriptionAr = "بطارية احترافية بجهد 60 فولت وسعة 25 أمبير ساعة مصممة لدراجات الأداء العالي والتوصيل التجاري مع تبريد محسن للخلايا.",
            specs = listOf(
                "الجهد الاسمي" to "60V (شحن كامل 67.2V)",
                "السعة" to "25Ah (1500Wh)",
                "BMS" to "50A عالي التحمل",
                "العزل" to "غلاف مقاوم للصدمات والماء"
            ),
            imageRes = R.drawable.img_cat_battery,
            isFeatured = true
        ),
        Product(
            id = "bat_04",
            nameAr = "بطارية 48V 12Ah هيكل حديد قابل للفك",
            subtitleAr = "سهلة الحمل للشحن داخل المنزل أو العمل",
            category = PartCategory.BATTERIES,
            priceUsd = 195000.0,
            voltageTag = "48V",
            specHighlight = "سهلة الفك + قفل أمان",
            compatibility = "دراجات 48V القابلة للطي والشحن",
            warrantyMonths = 12,
            rating = 4.7,
            reviewCount = 44,
            stockCount = 5,
            descriptionAr = "تصميم عملي مع مقبض حمل وقفل مفتاح لمنع السرقة، يمكنك فك البطارية وشحنها في أي مكان بسهولة تامة.",
            specs = listOf(
                "الجهد" to "48V (54.6V max)",
                "السعة" to "12Ah",
                "الأمان" to "قفل مفتاح + فيوز حماية",
                "منفذ USB" to "5V 2A لشحن الهاتف"
            ),
            imageRes = R.drawable.img_cat_battery,
            isFeatured = false
        ),

        // ==================== شواحن (Chargers) ====================
        Product(
            id = "chg_01",
            nameAr = "شاحن ذكي سريع 54.6V 3A لبطاريات 48V",
            subtitleAr = "هيكل ألمنيوم بمروحة تبريد وفصل تلقائي",
            category = PartCategory.CHARGERS,
            priceUsd = 36000.0,
            oldPriceUsd = 45000.0,
            voltageTag = "48V",
            specHighlight = "شحن سريع 3A + مروحة",
            compatibility = "جميع بطاريات الليثيوم 48V (13S)",
            warrantyMonths = 12,
            rating = 4.9,
            reviewCount = 128,
            stockCount = 16,
            descriptionAr = "شاحن ذكي عالي الكفاءة لبطاريات 48 فولت، يفصل الشحن تلقائياً عند الامتلاء (تحول اللمبة من الأحمر للأخضر) مع حماية من الحرارة.",
            specs = listOf(
                "الخرج" to "54.6V — 3.0A",
                "البطارية المناسبة" to "48V ليثيوم (13S)",
                "الفيشة" to "3-Pin GX16 / DC 5.5mm",
                "الحماية" to "فصل تلقائي + حماية قصر"
            ),
            imageRes = R.drawable.img_cat_charger,
            isFeatured = true
        ),
        Product(
            id = "chg_02",
            nameAr = "شاحن ألمنيوم 42V 2A لبطاريات 36V",
            subtitleAr = "آمن ومستقر لسكوترات ودراجات 36 فولت",
            category = PartCategory.CHARGERS,
            priceUsd = 25000.0,
            voltageTag = "36V",
            specHighlight = "42V 2A آمن ومستقر",
            compatibility = "بطاريات الليثيوم 36V (10S)",
            warrantyMonths = 12,
            rating = 4.8,
            reviewCount = 89,
            stockCount = 22,
            descriptionAr = "شاحن قياسي موثوق لبطاريات 36 فولت يحافظ على عمر الخلايا ويمنع الانتفاخ بفضل نظام تنظيم الفولتية الدقيق.",
            specs = listOf(
                "الخرج" to "42.0V — 2.0A",
                "البطارية المناسبة" to "36V ليثيوم (10S)",
                "المدخل" to "AC 110-240V",
                "المؤشر" to "LED أحمر/أخضر"
            ),
            imageRes = R.drawable.img_cat_charger,
            isFeatured = false
        ),
        Product(
            id = "chg_03",
            nameAr = "شاحن توربو 67.2V 5A لبطاريات 60V",
            subtitleAr = "يشحن البطارية الكبيرة في نصف الوقت",
            category = PartCategory.CHARGERS,
            priceUsd = 58000.0,
            oldPriceUsd = 72000.0,
            voltageTag = "60V",
            specHighlight = "شحن فائق 5A + شاشة",
            compatibility = "بطاريات الليثيوم 60V (16S)",
            warrantyMonths = 12,
            rating = 4.9,
            reviewCount = 33,
            stockCount = 4,
            descriptionAr = "شاحن توربو قوي بقدرة 5 أمبير لبطاريات 60 فولت الكبيرة، مزود بمروحة تبريد عالية السرعة وهيكل معدني مشتت للحرارة.",
            specs = listOf(
                "الخرج" to "67.2V — 5.0A",
                "البطارية المناسبة" to "60V ليثيوم (16S)",
                "القدرة" to "336 واط",
                "الفيشة" to "3-Pin GX16 طيران"
            ),
            imageRes = R.drawable.img_cat_charger,
            isFeatured = true
        ),
        Product(
            id = "chg_04",
            nameAr = "شاحن رصاص/جل ذكي 48V 20Ah (59V)",
            subtitleAr = "مخصص لبطاريات الجل والأسيد التقليدية",
            category = PartCategory.CHARGERS,
            priceUsd = 28000.0,
            voltageTag = "48V",
            specHighlight = "خاص ببطاريات الجل",
            compatibility = "دراجات الشحن ببطاريات جل 48V",
            warrantyMonths = 6,
            rating = 4.7,
            reviewCount = 61,
            stockCount = 12,
            descriptionAr = "شاحن متعدد المراحل مخصص لبطاريات الجل (Lead-Acid / Gel) بقدرة 48 فولت، مزود بفلتر لمنع تذبذب الكهرباء وحماية ضد عكس الأقطاب.",
            specs = listOf(
                "الخرج" to "59.0V — 2.8A (Gel)",
                "البطارية المناسبة" to "4 بطاريات جل 12V 20Ah",
                "الموصل" to "T-Port ثلاثي",
                "نظام الشحن" to "3 مراحل أوتوماتيكية"
            ),
            imageRes = R.drawable.img_cat_charger,
            isFeatured = false
        )
    )

    fun findById(id: String): Product? = products.firstOrNull { it.id == id }
}
