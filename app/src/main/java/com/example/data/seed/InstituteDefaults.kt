package com.example.data.seed

import com.example.data.model.*

object InstituteDefaults {

    val settings = InstituteSettings(
        id = "main",
        publicFlag = true,
        instituteName = "SUCCESS COMPUTER INSTITUTE",
        chairmanName = "Rahul SK",
        chairmanQualification = "B.Pharm",
        chairmanDesignation = "Chairman",
        chairmanMessage = "At SUCCESS COMPUTER INSTITUTE, we believe practical digital literacy and career-focused vocational guidance empower students from every background to build confident futures. Our mission in Bhagwangola, Murshidabad is to deliver hands-on training, structured assessments, and lifetime computer practice support.",
        address = "Kalukhali Bypass More, Bhagwangola, Murshidabad, West Bengal - 742135, India",
        phone = "6369026191",
        whatsapp = "6369026191",
        email = "scircsm@gmail.com",
        officeHours = "Monday - Saturday: 7:00 AM to 8:00 PM | Sunday: Practice Lab 9:00 AM - 1:00 PM",
        admissionBannerText = "Admission Open 2027 • Scholarship & Lifetime Computer Practice Card Available"
    )

    val whyChooseUsFeatures = listOf(
        "Practical Computer Training" to "Hands-on lab sessions on individual desktops for every learner.",
        "Experienced Guidance" to "Structured mentorship from dedicated instructors and academic advisors.",
        "Modern Learning Environment" to "Clean, organized classrooms and updated digital lab workstations.",
        "Individual Student Support" to "Personalized doubt clearing and pace-friendly practical mentoring.",
        "Lifetime Computer Practice Facility" to "Practice Card holders continue refining skills even after completion.",
        "Free Wi-Fi Facility" to "High-speed campus internet access for research, portals, and cloud projects.",
        "Affordable Course Fees" to "Transparent installment plans and merit scholarship fee concessions.",
        "Career-Oriented Education" to "Curriculum aligned with office automation, accounting, design, and tech jobs.",
        "Online Student Portal" to "Track attendance, routine, fees, exams, and certificates digitally.",
        "Regular Examinations" to "Weekly practice tests, module MCQs, and verified final assessments."
    )

    val courses: List<Course> = listOf(
        // --- Category A: Computer Courses (21) ---
        computerCourse("cca", "CCA – Certificate in Computer Application", "CCA", "3 Months", "Class 8 / Madhyamik Appeared", 2400, true,
            "Foundational computer literacy, operating systems, MS Office, and internet productivity.",
            listOf("Computer Fundamentals & Windows", "MS Word Document Design", "MS Excel Basics", "MS PowerPoint", "Internet, Email & Digital Safety")),
        computerCourse("ccco", "CCCO – Certificate in Computer Concept & Operation", "CCCO", "3 Months", "Class 8 Pass", 2200, false,
            "Essential digital concept mastery and everyday office computer operations.",
            listOf("Hardware & OS Navigation", "File Management", "Word Processing", "Spreadsheet Calculations", "Online Forms & Cloud Tools")),
        computerCourse("basic_computer", "CCA / Basic Computer", "BASIC", "2 Months", "Open to All Learners", 1800, false,
            "Beginner-friendly practical course covering keyboard, mouse, Windows, and Office basics.",
            listOf("Computer Hardware Overview", "Typing & Shortcuts", "MS Paint & Notepad", "MS Word Essentials", "Email & Web Browsing")),
        computerCourse("dca", "DCA – Diploma in Computer Application", "DCA", "6 Months", "Class 10 (Madhyamik) Pass", 4500, true,
            "Comprehensive 6-month diploma for office administration, spreadsheets, presentations, and internet.",
            listOf("Computer Architecture & OS", "MS Word Professional", "MS Excel & Formulas", "MS PowerPoint", "MS Access Database", "Internet & Cloud Collaboration")),
        computerCourse("adca", "ADCA – Advanced Diploma in Computer Application", "ADCA", "12 Months", "Class 10 / 12 Pass", 8500, true,
            "Complete 1-year career diploma covering Office, Tally Prime with GST, DTP, and Web Design.",
            listOf("MS Office Suite Mastery", "Tally Prime with GST", "Photoshop & CorelDraw DTP", "HTML5 & CSS3 Web Design", "Internet & Cyber Security", "Live Practical Project")),
        computerCourse("dcba", "DCBA – Diploma in Computerized Business Accounting", "DCBA", "6 Months", "Class 10 / Commerce Background Preferred", 5200, false,
            "Specialized business accounting, inventory management, payroll, and GST compliance.",
            listOf("Accounting Fundamentals", "Tally Prime Ledgers & Vouchers", "GST Return Concepts", "Advanced Excel Financial Reports", "Payroll & Inventory")),
        computerCourse("cdtp", "CDTP – Certificate in Desktop Publishing", "CDTP", "6 Months", "Class 10 Pass", 4800, false,
            "Print media layout, Bengali & English typesetting, banner design, and photo editing.",
            listOf("PageMaker Layout", "CorelDraw Vector Design", "Adobe Photoshop Retouching", "Bengali & English DTP", "Print Pre-Press Preparation")),
        computerCourse("dcht", "DCHT – Diploma in Computer Hardware & Networking", "DCHT", "6 Months", "Class 10 Pass", 5500, false,
            "PC assembling, troubleshooting, OS installation, BIOS setup, and LAN networking.",
            listOf("PC Components & Assembling", "BIOS & OS Installation", "Driver & Software Diagnostics", "Printer & Peripheral Setup", "LAN Cabling & Router Config")),
        computerCourse("dcm", "DCM – Diploma in Computer Management", "DCM", "6 Months", "Class 10 Pass", 4600, false,
            "Office supervision, MIS reporting, data management, and business communication tools.",
            listOf("Management Information Systems", "Advanced Word & Mail Merge", "Excel Pivot & Dashboards", "Presentation Strategy", "Digital Documentation")),
        computerCourse("doam", "DOAM – Diploma in Office Automation & Management", "DOAM", "6 Months", "Class 10 Pass", 4400, false,
            "End-to-end automated office workflows, documentation, data entry, and scheduling.",
            listOf("Modern Office Workflows", "MS Word & Official Letters", "Excel Data Management", "PowerPoint Reports", "Cloud Docs & Email Etiquette")),
        computerCourse("tally_gst", "Tally with GST", "TALLY", "3 Months", "Class 10 / 12 Pass", 3500, true,
            "Job-ready practical accounting on Tally Prime with CGST, SGST, IGST, TDS, and inventory.",
            listOf("Company Creation & Ledgers", "Day-to-Day Vouchers", "GST Billing & E-Way Concepts", "Inventory & Godown Tracking", "Balance Sheet & P&L")),
        computerCourse("computer_typing", "Computer Typing (English & Bengali)", "TYPING", "2 Months", "Open to All", 1500, false,
            "Touch typing mastery for government exams and data entry careers in English and Bengali.",
            listOf("Home Row & Finger Placement", "Accuracy Drills", "Speed Building 30–50+ WPM", "Bengali Bijoy/Avro Layout", "Timed Mock Typing Tests")),
        computerCourse("ms_office", "MS Office Complete", "OFFICE", "3 Months", "Class 8 Pass", 2500, false,
            "Complete mastery of Microsoft Word, Excel, PowerPoint, and Outlook.",
            listOf("MS Word Formatting & Mail Merge", "MS Excel Formulas & Charts", "MS PowerPoint Animations", "PDF Export & Printing")),
        computerCourse("ms_word", "MS Word Specialist", "WORD", "1 Month", "Basic Computer Knowledge", 1000, false,
            "Focused training on professional resumes, official letters, tables, and formatting.",
            listOf("Page Layout & Styles", "Tables & SmartArt", "Headers, Footers & TOC", "Mail Merge Automation")),
        computerCourse("ms_excel", "MS Excel", "EXCEL", "2 Months", "Basic Computer Knowledge", 1800, false,
            "Essential spreadsheet formulas, conditional formatting, charts, and data sorting.",
            listOf("Cell Referencing & Functions", "IF, SUMIF, COUNTIF", "VLOOKUP & Data Validation", "Charts & Print Setup")),
        computerCourse("ms_powerpoint", "MS PowerPoint", "PPT", "1 Month", "Basic Computer Knowledge", 1000, false,
            "Create impactful academic and business slide decks with visual storytelling.",
            listOf("Slide Master & Themes", "Infographics & SmartArt", "Transitions & Animations", "Presenter View & Video Export")),
        computerCourse("advanced_excel", "Advanced Excel", "ADVXLS", "3 Months", "MS Excel Basics", 3200, true,
            "Corporate MIS analytics: XLOOKUP, Pivot Tables, Macros, Power Query, and Dashboards.",
            listOf("Nested Logical & Lookup Formulas", "PivotTables & Slicers", "Interactive MIS Dashboards", "Data Cleaning & Power Query", "Intro to VBA Macros")),
        computerCourse("graphic_design", "Graphic Design", "DESIGN", "6 Months", "Class 10 Pass", 5500, true,
            "Creative visual communication using Adobe Photoshop, Illustrator, and CorelDraw.",
            listOf("Design Principles & Color Theory", "Adobe Photoshop Manipulation", "CorelDraw Branding & Print", "Logo & Social Media Kits", "Portfolio Projects")),
        computerCourse("web_design", "Web Design", "WEB", "6 Months", "Class 10 Pass", 6000, true,
            "Build responsive, modern websites with HTML5, CSS3, JavaScript, and UI layout.",
            listOf("HTML5 Semantic Structure", "CSS3 Flexbox & Grid", "Responsive Mobile Design", "JavaScript Interactivity", "Hosting & Portfolio Launch")),
        computerCourse("programming", "Programming (C, C++, Python & Java)", "CODE", "6 Months", "Class 10 / 12 Pass", 6500, true,
            "Strong logic building, data structures basics, and real-world software programming.",
            listOf("Logic & Flowcharts", "C & C++ OOP Fundamentals", "Python Scripting & Automation", "Java Core Concepts", "Mini Console & App Projects")),
        computerCourse("ai_digital_tech", "AI & Digital Technology", "AIDIG", "3 Months", "Class 10 Pass", 3800, true,
            "Practical digital productivity, modern AI workplace tools, prompt literacy, and cloud workflows.",
            listOf("Modern Digital Ecosystem", "AI Productivity & Research Tools", "Data Literacy & Automation", "Digital Ethics & Cyber Hygiene", "Capstone Productivity Workflow")),

        // --- Category B: Others Courses (5) ---
        Course(
            id = "hotel_management",
            title = "Hotel Management",
            code = "HM",
            category = "OTHERS",
            shortDescription = "Hospitality operations, front office, food & beverage service, and guest relations.",
            overview = "Career-focused hospitality guidance preparing students for hotel front-office, housekeeping, food service, and tourism management roles.",
            duration = "12 Months",
            eligibility = "Class 10 / 12 Pass (per institutional admission rules)",
            fee = 18000,
            modules = listOf("Front Office Operations", "Food & Beverage Service", "Housekeeping Management", "Hospitality Communication", "Guest Relations & Etiquette"),
            outcomes = listOf("Hospitality service readiness", "Professional communication", "Operational supervision skills"),
            careers = listOf("Front Desk Executive", "Hospitality Supervisor", "Guest Relations Associate"),
            certificateInfo = "Course completion details subject to verified institutional assessment records.",
            featured = false,
            published = true
        ),
        Course(
            id = "d_pharm",
            title = "D.Pharm – Diploma in Pharmacy",
            code = "DPHARM",
            category = "OTHERS",
            shortDescription = "2-Year Pharmacy Diploma guidance. Admission strictly depends on PCI, university & board rules.",
            overview = "Academic counseling and structured preparation guidance for Diploma in Pharmacy. Important Notice: Eligibility and admission strictly depend on applicable Pharmacy Council of India (PCI), university, state board, and institutional admission rules. Students who do not meet mandatory eligibility criteria are not guaranteed admission.",
            duration = "2 Years",
            eligibility = "10+2 Science (Physics, Chemistry, Biology/Mathematics) strictly per applicable PCI, university, board, and institutional admission rules.",
            fee = 45000,
            modules = listOf("Pharmaceutics", "Pharmaceutical Chemistry", "Pharmacognosy", "Human Anatomy & Physiology", "Pharmacology & Hospital Pharmacy"),
            outcomes = listOf("Foundational pharmaceutical knowledge", "Dispensing & community pharmacy awareness"),
            careers = listOf("Registered Pharmacist (subject to PCI registration)", "Hospital Pharmacy Assistant", "Pharma Sales & Operations"),
            certificateInfo = "Subject to applicable PCI, university, board, and institutional regulations.",
            featured = true,
            published = true
        ),
        Course(
            id = "b_pharm",
            title = "B.Pharm – Bachelor of Pharmacy",
            code = "BPHARM",
            category = "OTHERS",
            shortDescription = "4-Year Pharmacy Degree guidance. Eligibility strictly depends on PCI, university & board rules.",
            overview = "Comprehensive academic guidance for Bachelor of Pharmacy aspirants. Important Notice: Eligibility, entrance requirements, and admission strictly depend on applicable PCI, university, board, and institutional admission rules. No admission is promised to applicants who do not satisfy official eligibility requirements.",
            duration = "4 Years (8 Semesters)",
            eligibility = "10+2 Science (PCB/PCM) with qualifying marks & entrance criteria strictly per PCI, university, board, and institutional admission rules.",
            fee = 85000,
            modules = listOf("Pharmaceutical Analysis", "Medicinal Chemistry", "Pharmacology", "Pharmaceutics & Industrial Pharmacy", "Clinical Research & Regulatory Affairs"),
            outcomes = listOf("Undergraduate pharmaceutical competency", "Quality control and formulation fundamentals"),
            careers = listOf("Quality Assurance / QC Analyst", "Clinical Research Coordinator", "Community & Hospital Pharmacist"),
            certificateInfo = "Governed strictly by applicable PCI, university, and institutional norms.",
            featured = true,
            published = true
        ),
        Course(
            id = "secondary_class_10",
            title = "Secondary Education – Class 10",
            code = "CLASS10",
            category = "OTHERS",
            shortDescription = "Structured Class 10 board academic coaching, mock exams, and study guidance.",
            overview = "Guided Secondary (Class 10) academic preparation covering core board subjects, regular chapter tests, and exam readiness.",
            duration = "12 Months",
            eligibility = "Class 9 Completed / Eligible Board Candidate per board rules",
            fee = 6000,
            modules = listOf("Mathematics & Quantitative Practice", "Physical & Life Sciences", "English & Bengali", "History & Geography", "Board Mock Test Series"),
            outcomes = listOf("Strong conceptual clarity", "Improved board exam speed and accuracy"),
            careers = listOf("Higher Secondary Foundation", "Competitive Scholarship Readiness"),
            certificateInfo = "Board examination subject to respective recognized board rules.",
            featured = false,
            published = true
        ),
        Course(
            id = "hs_class_12",
            title = "Higher Secondary Education – Class 12",
            code = "CLASS12",
            category = "OTHERS",
            shortDescription = "Class 12 Arts, Commerce & Science academic coaching and career guidance.",
            overview = "Structured Higher Secondary (Class 12) academic mentoring, practical exam preparation, and university entrance orientation.",
            duration = "12 Months",
            eligibility = "Class 10 / 11 Passed per recognized board admission rules",
            fee = 7500,
            modules = listOf("Core Stream Subjects", "Laboratory & Practical Viva Prep", "Previous Year Paper Analysis", "Weekly Mock Assessments"),
            outcomes = listOf("Higher Secondary readiness", "College & professional course eligibility preparation"),
            careers = listOf("Undergraduate Degree Pathway", "Vocational & Technical Careers"),
            certificateInfo = "Board examination subject to respective recognized board rules.",
            featured = false,
            published = true
        ),

        // --- Electrician Course ---
        Course(
            id = "electrician_training",
            title = "Professional Electrician Training",
            code = "ELEC",
            category = "ELECTRICIAN",
            shortDescription = "Hands-on domestic wiring, MCB/fuse, series-parallel circuits, tools & electrical safety.",
            overview = "Practical, workshop-driven Electrician Training program covering foundational electrical theory, safety protocols, insulated tools, domestic house wiring, switches & sockets, MCB distribution boards, and fault diagnosis.",
            duration = "6 Months",
            eligibility = "Class 8 / 10 Pass",
            fee = 6500,
            modules = listOf(
                "Basic Electrical Knowledge (Voltage, Current, Resistance, Ohm's Law)",
                "Electrical Tools & Measuring Instruments (Multimeter, Tester, Pliers)",
                "Electrical Components (Resistors, Capacitors, Relays, Switches)",
                "Domestic Wiring Systems & Concealed/Casing-Capping Layout",
                "Switches, Sockets, Regulator & Distribution Boards",
                "Circuit Connections & Load Calculation",
                "Series and Parallel Circuits Practical Lab",
                "Fuse, MCB, RCCB & Earthing Protection",
                "Electrical Safety & Shock Prevention",
                "Live Practical Wiring Demonstrations"
            ),
            outcomes = listOf("Independent domestic wiring installation", "Safe fault troubleshooting with multimeter", "MCB & distribution panel setup"),
            careers = listOf("Domestic & Commercial Electrician", "Maintenance Technician", "Self-Employed Electrical Contractor"),
            certificateInfo = "Verified Institute Practical Completion Certificate upon passing theory and workshop tests.",
            featured = true,
            published = true
        )
    )

    private fun computerCourse(
        id: String,
        title: String,
        code: String,
        duration: String,
        eligibility: String,
        fee: Int,
        featured: Boolean,
        shortDesc: String,
        modules: List<String>
    ) = Course(
        id = id,
        title = title,
        code = code,
        category = "COMPUTER",
        shortDescription = shortDesc,
        overview = "$title at SUCCESS COMPUTER INSTITUTE focuses on 70% practical computer lab execution and 30% core conceptual clarity, supported by our Lifetime Computer Practice facility.",
        duration = duration,
        eligibility = eligibility,
        fee = fee,
        modules = modules,
        outcomes = listOf(
            "Hands-on lab confidence on modern Windows workstations",
            "Portfolio assignments & module exam readiness",
            "Lifetime computer practice access eligibility"
        ),
        careers = listOf("Computer Operator", "Office Executive", "Data Entry Specialist", "Technical Assistant"),
        certificateInfo = "Verified Institute Certificate issued upon completing modules and passing final assessment.",
        featured = featured,
        published = true
    )

    val scholarships: List<Scholarship> = listOf(
        Scholarship(
            id = "merit_2027",
            title = "SCI Merit Scholarship 2027",
            category = "Merit Scholarship",
            eligibility = "Students scoring 75%+ in Madhyamik or Higher Secondary, or top performers in SCI entrance test.",
            prizeDetails = "Up to 50% Tuition Fee Discount + Free Study Kit",
            rules = "Applicable for DCA, ADCA, Tally with GST, Web Design & Electrician courses. Valid once per student.",
            deadline = "2027-03-31",
            examDate = "2027-04-12",
            winnersNote = "2026 Top Scholars: Farhan Ali (94%), Moumita Roy (91%), Suman Mondal (89%).",
            published = true
        ),
        Scholarship(
            id = "madhyamik_2027",
            title = "Madhyamik Special Scholarship",
            category = "Madhyamik Scholarship",
            eligibility = "Students who appeared or passed Class 10 (Madhyamik) in 2026–2027.",
            prizeDetails = "Up to 40% Fee Concession + Free Lifetime Practice Card",
            rules = "Submit Madhyamik admit/marksheet details during admission verification.",
            deadline = "2027-05-15",
            examDate = "Direct Merit Verification",
            winnersNote = "Over 45 students benefited in the previous academic session.",
            published = true
        ),
        Scholarship(
            id = "free_admission_drive",
            title = "Economically Weak Free Admission Opportunity",
            category = "Free Admission Opportunities",
            eligibility = "Meritorious students from economically modest families scoring 65%+ in last board exam.",
            prizeDetails = "100% Admission Fee Waiver + Monthly Tuition Discount",
            rules = "Selection based on Scholarship Exam score and Chairman committee review.",
            deadline = "2027-04-20",
            examDate = "2027-04-27",
            winnersNote = "10 full-waiver seats available per batch.",
            published = true
        )
    )

    val notices: List<Notice> = listOf(
        Notice(
            id = "n_adm_2027",
            title = "Admission Open 2027 — Computer, Electrician & Career Courses",
            category = "Admission",
            description = "Online and campus admissions are now open for Morning, Afternoon, and Evening batches at Kalukhali Bypass More, Bhagwangola.",
            publishDate = "2026-12-10",
            importantDate = "2027-01-15",
            attachmentLabel = "Admission_Prospectus_2027.pdf",
            pinned = true,
            published = true
        ),
        Notice(
            id = "n_exam_jan",
            title = "Monthly Practical & MCQ Assessment Schedule",
            category = "Examination",
            description = "DCA, ADCA, Tally with GST, and Electrician batch students must appear for the module MCQ test via the Student Portal.",
            publishDate = "2026-12-08",
            importantDate = "2026-12-22",
            attachmentLabel = "Exam_Routine_Dec.pdf",
            pinned = true,
            published = true
        ),
        Notice(
            id = "n_schol_2027",
            title = "SCI Merit Scholarship Exam Registration Started",
            category = "Scholarship",
            description = "Apply online under the Scholarship section to avail up to 50% fee concession on computer diplomas.",
            publishDate = "2026-12-05",
            importantDate = "2027-03-31",
            attachmentLabel = "Scholarship_Rules.pdf",
            pinned = false,
            published = true
        ),
        Notice(
            id = "n_practice_card",
            title = "Lifetime Computer Practice Lab Extended Hours",
            category = "Class Schedule",
            description = "Sunday practice lab is open 9:00 AM – 1:00 PM with free Wi-Fi for all Lifetime Practice Card holders.",
            publishDate = "2026-12-01",
            importantDate = "2026-12-14",
            attachmentLabel = "",
            pinned = false,
            published = true
        )
    )

    val achievements: List<Achievement> = listOf(
        Achievement(
            id = "ach_1",
            title = "ADCA Batch Topper — 96% Practical & Theory",
            studentName = "Ariful Islam",
            category = "Exam Toppers",
            description = "Secured 1st rank across Tally with GST, DTP, and Web Design practical assessments.",
            achievementDate = "2026-11-18",
            badgeLabel = "Gold Merit",
            published = true
        ),
        Achievement(
            id = "ach_2",
            title = "District Typing Speed Champion (54 WPM)",
            studentName = "Poulomi Mondal",
            category = "Competition Winners",
            description = "Achieved 54 WPM with 98% accuracy in English & Bengali bilingual typing challenge.",
            achievementDate = "2026-10-25",
            badgeLabel = "54 WPM",
            published = true
        ),
        Achievement(
            id = "ach_3",
            title = "Electrician Wiring Practical Excellence",
            studentName = "Subhajit Sarkar",
            category = "Student Success Stories",
            description = "Completed full 3-phase MCB & domestic wiring project with zero safety faults.",
            achievementDate = "2026-09-30",
            badgeLabel = "Top Practical",
            published = true
        )
    )

    val galleryItems: List<GalleryItem> = listOf(
        GalleryItem("gal_1", "Modern Computer Lab Session", "Computer Lab", "IMAGE", "drawable:img_hero_campus", "Students practicing MS Office and Programming on individual desktops.", true),
        GalleryItem("gal_2", "Electrician Practical Workbench", "Classroom", "IMAGE", "drawable:img_electrician_lab", "Hands-on domestic wiring, MCB, and multimeter demonstration.", true),
        GalleryItem("gal_3", "Career & Pharmacy Counseling Desk", "Seminars", "IMAGE", "drawable:img_career_education", "Guiding students on computer, hospitality, and pharmacy education rules.", true),
        GalleryItem("gal_4", "Chairman Academic Briefing", "Events", "IMAGE", "drawable:img_chairman_portrait", "Chairman Rahul SK (B.Pharm) addressing newly admitted students.", true)
    )

    val classRoutines: List<ClassRoutine> = listOf(
        ClassRoutine("rt_1", "DCA – Diploma in Computer Application", "Morning (8:00 AM)", "Monday", "Every Monday", "08:00 AM", "09:30 AM", "MS Excel & Formulas", "Rahul SK", "Lab 01", "Scheduled", true),
        ClassRoutine("rt_2", "ADCA – Advanced Diploma in Computer Application", "Morning (10:00 AM)", "Tuesday", "Every Tuesday", "10:00 AM", "11:30 AM", "Tally Prime with GST", "Anirban Sir", "Lab 02", "Scheduled", true),
        ClassRoutine("rt_3", "Professional Electrician Training", "Afternoon (2:00 PM)", "Wednesday", "Every Wednesday", "02:00 PM", "04:00 PM", "Domestic Wiring & MCB", "Tapas Sir", "Workshop A", "Scheduled", true),
        ClassRoutine("rt_4", "Web Design & Programming", "Evening (5:00 PM)", "Friday", "Every Friday", "05:00 PM", "06:30 PM", "HTML5, CSS3 & Python", "Rahul SK", "Lab 01", "Scheduled", true)
    )

    val studyMaterials: List<StudyMaterial> = listOf(
        StudyMaterial(
            id = "mat_1",
            title = "Computer Fundamentals & Architecture Complete Notes",
            category = "Computer Theory",
            courseName = "DCA – Diploma in Computer Application",
            subject = "Fundamentals",
            materialType = "PDF",
            description = "Hardware, CPU, Memory hierarchy, Input/Output devices, and Operating System concepts.",
            resourceUrl = "https://scircsm.edu/materials/fundamentals",
            contentSummary = "Unit 1: Evolution of Computers & Generations. Unit 2: ALU, Control Unit, RAM vs ROM, SSD/HDD storage. Unit 3: Binary, Octal, Hexadecimal conversions. Unit 4: Windows shortcuts & file systems.",
            published = true
        ),
        StudyMaterial(
            id = "mat_2",
            title = "Advanced Excel Formulas & PivotTable Workbook",
            category = "Advanced Excel",
            courseName = "Advanced Excel",
            subject = "Spreadsheets",
            materialType = "NOTES",
            description = "Step-by-step guide to VLOOKUP, XLOOKUP, INDEX-MATCH, IF/SUMIFS, and MIS Dashboards.",
            resourceUrl = "",
            contentSummary = "=VLOOKUP(lookup_value, table_array, col_index_num, FALSE) | =SUMIFS(sum_range, criteria_range1, criteria1). Always clean trailing spaces using TRIM() before matching IDs.",
            published = true
        ),
        StudyMaterial(
            id = "mat_3",
            title = "Tally Prime GST Voucher & Return Guide",
            category = "Tally & GST",
            courseName = "Tally with GST",
            subject = "Accounting",
            materialType = "NOTES",
            description = "F4 Contra, F5 Payment, F6 Receipt, F7 Journal, F8 Sales, F9 Purchase with CGST/SGST/IGST.",
            resourceUrl = "",
            contentSummary = "Intra-state supply attracts CGST + SGST (50%-50% split). Inter-state supply attracts IGST. Enable GST under F11 Features -> Taxation -> Enable Goods and Services Tax.",
            published = true
        ),
        StudyMaterial(
            id = "mat_4",
            title = "Domestic Wiring, Series/Parallel & MCB Safety Manual",
            category = "Electrician",
            courseName = "Professional Electrician Training",
            subject = "Wiring & Safety",
            materialType = "SYLLABUS",
            description = "Color coding (Red/Black/Green), MCB sizing, earthing resistance, and shock first-aid.",
            resourceUrl = "",
            contentSummary = "Always isolate main MCB before touching phase wire. Use insulated tester & rubber-soled footwear. Series circuit shares same current; parallel circuit maintains equal supply voltage (230V AC).",
            published = true
        ),
        StudyMaterial(
            id = "mat_5",
            title = "D.Pharm & B.Pharm PCI Syllabus Overview",
            category = "Pharmacy Education Materials",
            courseName = "D.Pharm – Diploma in Pharmacy",
            subject = "Pharmacy Guidance",
            materialType = "SYLLABUS",
            description = "Reference ER-2020 / PCI curriculum outline for eligible science stream students.",
            resourceUrl = "",
            contentSummary = "Includes Pharmaceutics, Pharmaceutical Chemistry, Pharmacognosy, Human Anatomy & Physiology, Social Pharmacy. Admission strictly follows PCI and university eligibility norms.",
            published = true
        )
    )

    val faqs: List<FaqItem> = listOf(
        FaqItem("faq_1", "Institute Information", "Where is SUCCESS COMPUTER INSTITUTE located?", "Kalukhali Bypass More, Bhagwangola, Murshidabad, West Bengal – 742135, India. Phone/WhatsApp: 6369026191.", true),
        FaqItem("faq_2", "Computer Courses", "Do computer courses include practical lab classes?", "Yes! Every computer course includes daily hands-on practical training on individual desktops with free Wi-Fi.", true),
        FaqItem("faq_3", "Lifetime Practice Facility", "What is the Lifetime Computer Practice Card?", "Students enrolled in eligible diploma courses receive a Lifetime Practice Card to continue practicing MS Office, Typing, Programming, and Internet in our lab after course completion.", true),
        FaqItem("faq_4", "D.Pharm", "Who is eligible for D.Pharm or B.Pharm?", "Eligibility and admission strictly depend on applicable PCI, university, board, and institutional admission rules (typically 10+2 Science PCB/PCM). We never promise admission without meeting official eligibility.", true),
        FaqItem("faq_5", "Electrician Course", "What will I learn in the Electrician Course?", "Basic electrical theory, tools, multimeter usage, domestic wiring, switches/sockets, series & parallel circuits, fuse & MCB, safety, and live wiring demonstrations.", true),
        FaqItem("faq_6", "Admission", "How can I apply for Admission 2027?", "Use the Online Admission form inside this app, upload your photo, select your course and batch, and get an instant Application Number.", true),
        FaqItem("faq_7", "Certificates", "How do employers verify certificates?", "Every issued certificate carries a unique Certificate Number and scannable QR code linked to our Certificate Verification portal.", true),
        FaqItem("faq_8", "Franchise", "How can I start a center with SUCCESS COMPUTER INSTITUTE?", "Visit the Franchise / Partner With Us page to review computer lab requirements and submit the online partnership application.", true)
    )

    val downloads: List<DownloadItem> = listOf(
        DownloadItem("dl_1", "Admission Application Form 2027", "Admission Forms", "Blank printable offline/online admission template for all batches.", "PDF", "", true),
        DownloadItem("dl_2", "ADCA & DCA Complete Syllabus", "Syllabus", "Module-by-module practical and theory syllabus for 6 & 12 month diplomas.", "PDF", "", true),
        DownloadItem("dl_3", "Electrician Practical Workshop Guide", "Study Materials", "Circuit diagrams, MCB chart, and electrical safety checklist.", "PDF", "", true),
        DownloadItem("dl_4", "SCI Merit Scholarship Rules & Form", "Scholarship Forms", "Eligibility, exam pattern, and fee concession terms for 2027.", "PDF", "", true),
        DownloadItem("dl_5", "Student Code of Conduct & Lab Rules", "Rules & Regulations", "Campus discipline, attendance minimum, and lab practice card rules.", "PDF", "", true)
    )

    val legalPages: List<LegalPage> = listOf(
        LegalPage("privacy", "privacy", "Privacy Policy", "SUCCESS COMPUTER INSTITUTE collects student and applicant information solely for academic admission, attendance, examination, certification, and communication purposes. Personal records are protected and never sold to third parties.", true),
        LegalPage("terms", "terms", "Terms & Conditions", "Use of the SUCCESS COMPUTER INSTITUTE platform is governed by institutional discipline guidelines. Students must provide accurate educational credentials during admission and examinations.", true),
        LegalPage("admission_policy", "admission_policy", "Admission Policy", "Admission to Computer, Electrician, and Others courses is subject to seat availability, batch timing, and verified eligibility criteria. Pharmacy (D.Pharm / B.Pharm) admissions strictly follow applicable PCI, university, and board norms.", true),
        LegalPage("refund_policy", "refund_policy", "Refund Policy", "Admission registration fees are non-refundable once seat allocation and study material issuance are completed. Special fee adjustments require written application to the Chairman.", true),
        LegalPage("student_rules", "student_rules", "Student Rules", "Students must maintain at least 75% attendance for final certification, care for computer lab and electrical workshop equipment, and carry their Student ID Card on campus.", true),
        LegalPage("certificate_disclaimer", "certificate_disclaimer", "Certificate Disclaimer", "Only certificates verified as VALID in the official Certificate Verification Portal with matching Certificate Number and Student ID are authentic. Any revoked or unfound record is invalid.", true),
        LegalPage("website_disclaimer", "website_disclaimer", "Website Disclaimer", "Information on this platform is updated by institute administration. We make no fabricated claims of unverified government affiliations; only verified credentials entered by administration apply.", true),
        LegalPage("data_protection", "data_protection", "Data Protection Policy", "All student portals, exam attempts, fee histories, and admission documents are protected with authenticated access control so students only view their own private records.", true)
    )

    val sampleExams: List<Exam> = listOf(
        Exam("exam_dca_25", "DCA Module Test (25 Questions)", "DCA – Diploma in Computer Application", "Computer & MS Office", "MCQ", 25, 50, 20, 0.0, 25, true, true),
        Exam("exam_tally_50", "Tally with GST Assessment (50 Questions)", "Tally with GST", "Accounting & GST", "Mock Test", 45, 100, 40, 0.25, 50, true, true),
        Exam("exam_elec_25", "Electrician Safety & Wiring Test (25 Questions)", "Professional Electrician Training", "Wiring & Safety", "Subject Exam", 25, 50, 20, 0.0, 25, true, true),
        Exam("exam_mega_100", "Grand Computer Mock Exam (100 Questions)", "ADCA – Advanced Diploma in Computer Application", "All Subjects", "Mock Test", 90, 200, 80, 0.5, 100, true, true)
    )

    private val baseQuestionBank: List<ExamQuestion> = listOf(
        ExamQuestion("q1", "Which component is known as the brain of the computer?", listOf("RAM", "CPU", "Hard Disk", "Monitor"), 1, 2, true),
        ExamQuestion("q2", "What is the shortcut key to copy selected text in MS Word?", listOf("Ctrl + V", "Ctrl + X", "Ctrl + C", "Ctrl + Z"), 2, 2, true),
        ExamQuestion("q3", "In MS Excel, every formula must begin with which symbol?", listOf("#", "=", "@", "$"), 1, 2, true),
        ExamQuestion("q4", "Which key starts a PowerPoint slideshow from the beginning?", listOf("F2", "F5", "F7", "F12"), 1, 2, true),
        ExamQuestion("q5", "What does RAM stand for?", listOf("Read Access Memory", "Random Access Memory", "Rapid Action Module", "Remote Array Memory"), 1, 2, true),
        ExamQuestion("q6", "Which Tally shortcut opens the Payment voucher?", listOf("F4", "F5", "F6", "F8"), 1, 2, true),
        ExamQuestion("q7", "In HTML, which tag creates the largest heading?", listOf("<h6>", "<head>", "<h1>", "<title>"), 2, 2, true),
        ExamQuestion("q8", "In electrical wiring, which wire color is standard for Earthing?", listOf("Red", "Black", "Green", "Yellow"), 2, 2, true),
        ExamQuestion("q9", "What does MCB stand for in domestic wiring?", listOf("Main Control Box", "Miniature Circuit Breaker", "Metal Cable Board", "Motor Current Bus"), 1, 2, true),
        ExamQuestion("q10", "Which Excel function looks up a value vertically in the first column?", listOf("HLOOKUP", "SUMIF", "VLOOKUP", "COUNT"), 2, 2, true),
        ExamQuestion("q11", "1 Kilobyte (KB) equals how many bytes?", listOf("1000", "512", "1024", "2048"), 2, 2, true),
        ExamQuestion("q12", "Which protocol is used for secure web browsing?", listOf("FTP", "HTTP", "HTTPS", "SMTP"), 2, 2, true),
        ExamQuestion("q13", "In a parallel electrical circuit, what remains the same across all branches?", listOf("Current", "Voltage", "Resistance", "Wattage"), 1, 2, true),
        ExamQuestion("q14", "Which Tally feature tracks Cash and Bank transfers?", listOf("Journal (F7)", "Contra (F4)", "Sales (F8)", "Receipt (F6)"), 1, 2, true),
        ExamQuestion("q15", "What is the shortcut for Undo in Windows?", listOf("Ctrl + Y", "Ctrl + Z", "Ctrl + U", "Ctrl + A"), 1, 2, true),
        ExamQuestion("q16", "Which instrument measures Voltage, Current, and Resistance?", listOf("Tachometer", "Multimeter", "Barometer", "Hydrometer"), 1, 2, true),
        ExamQuestion("q17", "CSS is primarily used in Web Design for:", listOf("Database queries", "Server routing", "Styling and layout", "Hardware drivers"), 2, 2, true),
        ExamQuestion("q18", "In intra-state GST billing, which taxes apply?", listOf("Only IGST", "CGST + SGST", "UTGST only", "VAT + IGST"), 1, 2, true),
        ExamQuestion("q19", "Which Python keyword defines a function?", listOf("func", "function", "def", "define"), 2, 2, true),
        ExamQuestion("q20", "What is the standard single-phase domestic AC voltage in India?", listOf("110V", "230V", "440V", "12V"), 1, 2, true),
        ExamQuestion("q21", "Which MS Word feature sends personalized letters to many recipients?", listOf("Track Changes", "Mail Merge", "Macro", "WordArt"), 1, 2, true),
        ExamQuestion("q22", "What is the file extension of an Excel workbook?", listOf(".docx", ".pptx", ".xlsx", ".accdb"), 2, 2, true),
        ExamQuestion("q23", "Which device converts AC to DC?", listOf("Transformer", "Rectifier", "Alternator", "Inverter"), 1, 2, true),
        ExamQuestion("q24", "Which key opens File Explorer in Windows?", listOf("Win + E", "Win + R", "Win + D", "Win + L"), 0, 2, true),
        ExamQuestion("q25", "Good cyber hygiene includes:", listOf("Sharing passwords", "Using strong unique passwords & 2FA", "Disabling updates", "Opening unknown links"), 1, 2, true)
    )

    fun questionsForExam(count: Int): List<ExamQuestion> {
        if (count <= baseQuestionBank.size) return baseQuestionBank.take(count)
        return List(count) { idx ->
            val src = baseQuestionBank[idx % baseQuestionBank.size]
            val round = idx / baseQuestionBank.size + 1
            src.copy(
                id = "q_${idx + 1}",
                questionText = if (round == 1) src.questionText else "[Set $round] ${src.questionText}"
            )
        }
    }

    val englishTypingPassages: Map<String, List<String>> = mapOf(
        "Beginner" to listOf(
            "asdf jkl; sad dad lad fall all ask flask glass desk fast last task",
            "Success Computer Institute teaches practical digital skills for students and professionals every day."
        ),
        "Intermediate" to listOf(
            "Digital literacy empowers students in Murshidabad to master office automation, spreadsheets, accounting with Tally GST, and modern web design with confidence.",
            "Regular typing practice improves accuracy, speed, and focus for competitive government examinations and office careers."
        ),
        "Advanced" to listOf(
            "At SUCCESS COMPUTER INSTITUTE, Kalukhali Bypass More, Bhagwangola, learners combine 70% practical computer lab sessions with lifetime practice facilities, real-time MCQ assessments, and verified digital certification."
        )
    )

    val bengaliTypingPassages: Map<String, List<String>> = mapOf(
        "Beginner" to listOf(
            "আমাদের শিক্ষা আমাদের ভবিষ্যৎ ডিজিটাল কম্পিউটার জ্ঞান",
            "সাকসেস কম্পিউটার ইনস্টিটিউট ভগবানগোলা মুর্শিদাবাদ"
        ),
        "Intermediate" to listOf(
            "ডিজিটাল দক্ষতা অর্জনের মাধ্যমে শিক্ষার্থীরা আধুনিক কর্মক্ষেত্রে নিজেদের প্রতিষ্ঠিত করতে পারে এবং আত্মবিশ্বাস গড়ে তোলে।",
            "নিয়মিত বাংলা ও ইংরেজি টাইপিং অনুশীলন পরীক্ষার গতি ও নির্ভুলতা উল্লেখযোগ্যভাবে বৃদ্ধি করে।"
        ),
        "Advanced" to listOf(
            "সাকসেস কম্পিউটার ইনস্টিটিউটে ব্যবহারিক কম্পিউটার প্রশিক্ষণ, ট্যালি জিএসটি, ওয়েব ডিজাইন এবং ইলেকট্রিশিয়ান প্রশিক্ষণের মাধ্যমে ক্যারিয়ার গঠনের সুযোগ রয়েছে।"
        )
    )
}
