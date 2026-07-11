package com.example.data

import kotlinx.coroutines.flow.Flow

class MedicalRepository(private val appointmentDao: AppointmentDao) {

    // Database Actions
    val allAppointments: Flow<List<Appointment>> = appointmentDao.getAllAppointments()

    suspend fun insertAppointment(appointment: Appointment): Long {
        return appointmentDao.insertAppointment(appointment)
    }

    suspend fun updateAppointment(appointment: Appointment) {
        appointmentDao.updateAppointment(appointment)
    }

    suspend fun deleteAppointment(appointment: Appointment) {
        appointmentDao.deleteAppointment(appointment)
    }

    suspend fun deleteAppointmentById(id: Int) {
        appointmentDao.deleteAppointmentById(id)
    }

    // Static Data Sources
    val specialties = listOf(
        Specialty(
            id = "cardiology",
            name = "قسم القلب والأوعية الدموية",
            description = "تشخيص وعلاج أمراض القلب والأوعية الدموية وتخطيط القلب وقسطرة الشرايين بأحدث الأجهزة.",
            iconName = "favorite"
        ),
        Specialty(
            id = "pediatrics",
            name = "قسم طب الأطفال",
            description = "رعاية طبية شاملة للأطفال وحديثي الولادة، بما في ذلك التطعيمات ومتابعة النمو والتطور.",
            iconName = "child_care"
        ),
        Specialty(
            id = "ophthalmology",
            name = "قسم جراحة العيون",
            description = "علاج مشاكل الإبصار، جراحات الماء الأبيض، تصحيح النظر بالليزر، وعلاج أمراض الشبكية.",
            iconName = "visibility"
        ),
        Specialty(
            id = "dentistry",
            name = "قسم طب وجراحة الأسنان",
            description = "علاجات الأسنان المتكاملة، تجميل وزراعة الأسنان، تركيبات الزيركون، وتقويم الأسنان.",
            iconName = "medical_services"
        ),
        Specialty(
            id = "orthopedics",
            name = "قسم جراحة العظام والمفاصل",
            description = "علاج الكسور، مناظير المفاصل، جراحات تغيير المفاصل، والعمود الفقري وإصابات الملاعب.",
            iconName = "accessibility"
        ),
        Specialty(
            id = "gynecology",
            name = "قسم أمراض النساء والتوليد",
            description = "متابعة الحمل والولادة، علاج العقم وتأخر الإنجاب، وتشخيص أمراض النساء بأحدث السونار.",
            iconName = "pregnant_woman"
        ),
        Specialty(
            id = "internal",
            name = "قسم الأمراض الباطنية والغدد الصم",
            description = "علاج ومتابعة الأمراض المزمنة مثل السكري وضغط الدم وأمراض الجهاز الهضمي والغدد.",
            iconName = "health_and_safety"
        ),
        Specialty(
            id = "surgery",
            name = "قسم الجراحة العامة والمناظير",
            description = "عمليات الجراحة العامة الصغرى والكبرى، وجراحات المناظير المتطورة وعلاج الأورام.",
            iconName = "healing"
        )
    )

    val doctors = listOf(
        Doctor(
            id = "doc1",
            name = "د. كمال أحمد الرنتيسي",
            title = "استشاري أول أمراض وجراحة القلب والأوعية الدموية",
            specialtyId = "cardiology",
            specialtyName = "قسم القلب والأوعية الدموية",
            experience = 20,
            availability = listOf("الأحد: 10:00 ص - 01:00 م", "الثلاثاء: 10:00 ص - 01:00 م"),
            imageResName = "doc_cardiology",
            rating = 4.9f,
            price = 150
        ),
        Doctor(
            id = "doc2",
            name = "د. سارة محمود الخطيب",
            title = "أخصائية طب الأطفال وحديثي الولادة",
            specialtyId = "pediatrics",
            specialtyName = "قسم طب الأطفال",
            experience = 12,
            availability = listOf("السبت: 09:00 ص - 12:00 م", "الاثنين: 09:00 ص - 12:00 م", "الأربعاء: 09:00 ص - 12:00 م"),
            imageResName = "doc_pediatrics",
            rating = 4.8f,
            price = 100
        ),
        Doctor(
            id = "doc3",
            name = "د. محمد علي الجعبري",
            title = "استشاري طب وجراحة العيون والشبكية",
            specialtyId = "ophthalmology",
            specialtyName = "قسم جراحة العيون",
            experience = 18,
            availability = listOf("الأحد: 11:00 ص - 02:00 م", "الخميس: 11:00 ص - 02:00 م"),
            imageResName = "doc_ophthalmology",
            rating = 4.9f,
            price = 120
        ),
        Doctor(
            id = "doc4",
            name = "د. رانية يوسف المصري",
            title = "أخصائية تجميل وزراعة وجراحة الأسنان",
            specialtyId = "dentistry",
            specialtyName = "قسم طب وجراحة الأسنان",
            experience = 8,
            availability = listOf("يومياً عدا الجمعة: 04:00 م - 08:00 م"),
            imageResName = "doc_dentistry",
            rating = 4.7f,
            price = 80
        ),
        Doctor(
            id = "doc5",
            name = "د. طارق زياد العالول",
            title = "أخصائي جراحة العظام والمفاصل والعمود الفقري",
            specialtyId = "orthopedics",
            specialtyName = "قسم جراحة العظام والمفاصل",
            experience = 15,
            availability = listOf("السبت: 02:00 م - 05:00 م", "الاثنين: 02:00 م - 05:00 م", "الخميس: 02:00 م - 05:00 م"),
            imageResName = "doc_orthopedics",
            rating = 4.8f,
            price = 130
        ),
        Doctor(
            id = "doc6",
            name = "د. ليلى حسن البرغوثي",
            title = "استشارية أمراض النساء والتوليد وعلاج العقم",
            specialtyId = "gynecology",
            specialtyName = "قسم أمراض النساء والتوليد",
            experience = 16,
            availability = listOf("الأحد: 09:00 ص - 01:00 م", "الثلاثاء: 09:00 ص - 01:00 م", "الأربعاء: 09:00 ص - 01:00 م"),
            imageResName = "doc_gynecology",
            rating = 4.9f,
            price = 140
        ),
        Doctor(
            id = "doc7",
            name = "د. أحمد سمير الشرفا",
            title = "أخصائي الأمراض الباطنية والغدد الصماء والسكري",
            specialtyId = "internal",
            specialtyName = "قسم الأمراض الباطنية والغدد الصم",
            experience = 10,
            availability = listOf("السبت: 01:00 م - 04:00 م", "الاثنين: 01:00 م - 04:00 م", "الأربعاء: 01:00 م - 04:00 م"),
            imageResName = "doc_internal",
            rating = 4.6f,
            price = 100
        ),
        Doctor(
            id = "doc8",
            name = "د. رائد جميل العرعير",
            title = "استشاري الجراحة العامة وجراحات المناظير المتطورة",
            specialtyId = "surgery",
            specialtyName = "قسم الجراحة العامة والمناظير",
            experience = 22,
            availability = listOf("الأحد: 03:00 م - 06:00 م", "الثلاثاء: 03:00 م - 06:00 م"),
            imageResName = "doc_surgery",
            rating = 5.0f,
            price = 160
        )
    )

    val healthTips = listOf(
        HealthTip(
            id = "tip1",
            title = "شرب الماء ودوره في الحفاظ على النشاط والتركيز",
            category = "نصائح عامة",
            content = "يحتاج جسم الإنسان البالغ إلى ما يقارب 2 إلى 3 لترات من الماء يومياً. يساعد شرب الماء بانتظام على تحسين كفاءة الكليتين، طرد السموم، الحفاظ على نضارة البشرة، وتنشيط الدورة الدموية مما يمنع الشعور بالخمول والتعب الصباحي.",
            iconName = "water_drop",
            readTime = "دقيقتان"
        ),
        HealthTip(
            id = "tip2",
            title = "لماذا يجب عدم إهمال الفحوصات الطبية الدورية؟",
            category = "الوقاية والتشخيص",
            content = "الفحوصات الدورية تساهم في الاكتشاف المبكر للعديد من الأمراض المزمنة مثل ارتفاع ضغط الدم، السكري، واضطرابات الكوليسترول. التدخل العلاجي المبكر يزيد من فرص الشفاء التام ويقلل من حدوث مضاعفات لا قدر الله.",
            iconName = "assignment",
            readTime = "3 دقائق"
        ),
        HealthTip(
            id = "tip3",
            title = "تغذية الطفل السليمة لتقوية المناعة الطبيعية",
            category = "صحة الطفل",
            content = "تعتمد مناعة الطفل بشكل رئيسي على التغذية السليمة الغنية بالخضروات والفواكه التي تحتوي على فيتامين C ومضادات الأكسدة. تجنب السكريات المكررة والأغذية المصنعة، واحرص على توفير وجبة إفطار متوازنة وصحية يومياً.",
            iconName = "apple",
            readTime = "4 دقائق"
        ),
        HealthTip(
            id = "tip4",
            title = "نصائح فعالة للحفاظ على سلامة العين أمام الشاشات",
            category = "سلامة العيون",
            content = "طبق قاعدة 20-20-20: كل 20 دقيقة انظر بعيداً عن الشاشة لمسافة 20 قدماً (حوالي 6 أمتار) لمدة 20 ثانية. احرص على ضبط إضاءة الغرفة، ووضع الشاشة على مسافة مريحة للعين لتجنب الجفاف والإجهاد البصري.",
            iconName = "remove_red_eye",
            readTime = "دقيقتان"
        )
    )

    val medicalCenterInfo = MedicalCenterDetails(
        name = "مركز 7 أكتوبر الطبي",
        slogan = "رعايتك.. أولويتنا",
        address = "غزة، شارع الجلاء، بجوار مجمع المحاكم الرئيسي",
        phone = "+970-8-2821070",
        whatsapp = "+970599123456",
        email = "info@october7medical.ps",
        workingHours = "يومياً عدا الجمعة: من 08:00 صباحاً وحتى 08:00 مساءً",
        description = "تأسس مركز 7 أكتوبر الطبي لتقديم خدمات رعاية صحية متطورة وشاملة بمعايير عالمية على أيدي نخبة من كبار الاستشاريين والأخصائيين. يضم المركز عيادات تخصصية متكاملة، وقسم مجهز للتشخيص بالأشعة، ومختبر تحاليل مجهز بأحدث الأجهزة المخبرية لضمان دقة وسرعة النتائج."
    )
}

data class MedicalCenterDetails(
    val name: String,
    val slogan: String,
    val address: String,
    val phone: String,
    val whatsapp: String,
    val email: String,
    val workingHours: String,
    val description: String
)
