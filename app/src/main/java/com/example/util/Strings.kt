package com.example.util

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "EN"),
    BN("bn", "বাংলা")
}

object AppStrings {
    fun get(lang: AppLanguage, key: String): String = when (lang) {
        AppLanguage.EN -> en[key] ?: key
        AppLanguage.BN -> bn[key] ?: en[key] ?: key
    }

    private val en = mapOf(
        "institute_name" to "SUCCESS COMPUTER INSTITUTE",
        "tagline" to "Build Your Future With Digital Skills",
        "hero_sub" to "Learn Computer Technology, Professional Skills and Career-Oriented Courses with SUCCESS COMPUTER INSTITUTE.",
        "admission_open" to "Admission Open 2027",
        "apply_admission" to "Apply for Admission",
        "explore_courses" to "Explore Courses",
        "student_portal" to "Student Portal",
        "contact_us" to "Contact Us",
        "welcome_title" to "Welcome to Success Computer Institute",
        "welcome_desc" to "An education-focused center in Bhagwangola, Murshidabad dedicated to practical computer training, digital technology, electrician training, and career-oriented skill development.",
        "course_categories" to "Course Categories",
        "why_choose_us" to "Why Choose Us?",
        "scholarship_highlights" to "Scholarship Highlights",
        "student_achievements" to "Student Achievements",
        "notice_board" to "Notice Board",
        "gallery" to "Campus Gallery",
        "student_reviews" to "Student Reviews",
        "franchise_headline" to "START YOUR OWN EDUCATION CENTER WITH SUCCESS COMPUTER INSTITUTE",
        "become_partner" to "Become a Franchise Partner",
        "home" to "Home",
        "about_us" to "About Us",
        "all_courses" to "All Courses",
        "electrician_course" to "Electrician Course",
        "online_admission" to "Online Admission",
        "scholarship" to "Scholarship",
        "exam_results" to "Exam & Results",
        "certificate_verify" to "Certificate Verification",
        "typing_practice" to "Typing Practice",
        "study_materials" to "Study Materials",
        "computer_practice" to "Computer Practice",
        "franchise" to "Franchise / Partner",
        "admin_dashboard" to "Admin Dashboard",
        "faq" to "FAQ",
        "downloads" to "Download Center",
        "achievements" to "Achievements",
        "search" to "Search",
        "notifications" to "Notifications"
    )

    private val bn = mapOf(
        "institute_name" to "সাকসেস কম্পিউটার ইনস্টিটিউট",
        "tagline" to "ডিজিটাল দক্ষতায় আপনার ভবিষ্যৎ গড়ুন",
        "hero_sub" to "সাকসেস কম্পিউটার ইনস্টিটিউটের সাথে কম্পিউটার প্রযুক্তি, পেশাদার দক্ষতা এবং ক্যারিয়ারমুখী কোর্স শিখুন।",
        "admission_open" to "ভর্তি চলছে ২০২৭",
        "apply_admission" to "ভর্তির আবেদন করুন",
        "explore_courses" to "কোর্স দেখুন",
        "student_portal" to "স্টুডেন্ট পোর্টাল",
        "contact_us" to "যোগাযোগ করুন",
        "welcome_title" to "সাকসেস কম্পিউটার ইনস্টিটিউটে স্বাগতম",
        "welcome_desc" to "মুর্শিদাবাদের ভগবানগোলায় অবস্থিত একটি আধুনিক শিক্ষাপ্রতিষ্ঠান, যেখানে ব্যবহারিক কম্পিউটার প্রশিক্ষণ, ডিজিটাল প্রযুক্তি এবং ক্যারিয়ারমুখী শিক্ষা প্রদান করা হয়।",
        "course_categories" to "কোর্স বিভাগসমূহ",
        "why_choose_us" to "কেন আমাদের বেছে নেবেন?",
        "scholarship_highlights" to "স্কলারশিপ সুযোগ",
        "student_achievements" to "শিক্ষার্থীদের সাফল্য",
        "notice_board" to "নোটিশ বোর্ড",
        "gallery" to "গ্যালারি",
        "student_reviews" to "শিক্ষার্থীদের মতামত",
        "franchise_headline" to "সাকসেস কম্পিউটার ইনস্টিটিউটের সাথে আপনার নিজস্ব শিক্ষা কেন্দ্র শুরু করুন",
        "become_partner" to "ফ্র্যাঞ্চাইজি পার্টনার হন",
        "home" to "হোম",
        "about_us" to "আমাদের সম্পর্কে",
        "all_courses" to "সকল কোর্স",
        "electrician_course" to "ইলেকট্রিশিয়ান কোর্স",
        "online_admission" to "অনলাইন ভর্তি",
        "scholarship" to "স্কলারশিপ",
        "exam_results" to "পরীক্ষা ও ফলাফল",
        "certificate_verify" to "সার্টিফিকেট যাচাই",
        "typing_practice" to "টাইপিং অনুশীলন",
        "study_materials" to "স্টাডি ম্যাটেরিয়ালস",
        "computer_practice" to "কম্পিউটার প্র্যাকটিস",
        "franchise" to "ফ্র্যাঞ্চাইজি / পার্টনার",
        "admin_dashboard" to "অ্যাডমিন ড্যাশবোর্ড",
        "faq" to "সাধারণ জিজ্ঞাসা",
        "downloads" to "ডাউনলোড সেন্টার",
        "achievements" to "কৃতিত্ব ও সাফল্য",
        "search" to "অনুসন্ধান",
        "notifications" to "বিজ্ঞপ্তি"
    )
}
