package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.util.PrintPdfHelper

@Composable
fun AdminDashboardScreen(
    isAdmin: Boolean,
    settings: InstituteSettings,
    courses: List<Course>,
    admissions: List<Admission>,
    students: List<StudentRecord>,
    franchises: List<FranchiseApplication>,
    fees: List<FeeRecord>,
    attendance: List<AttendanceRecord>,
    results: List<ResultRecord>,
    certificates: List<Certificate>,
    scholarshipsApps: List<ScholarshipApplication>,
    practiceRegs: List<PracticeRegistration>,
    messages: List<ContactMessage>,
    users: List<UserProfile>,
    notices: List<Notice>,
    materials: List<StudyMaterial>,
    gallery: List<GalleryItem>,
    reviews: List<StudentReview>,
    faqs: List<FaqItem>,
    achievements: List<Achievement>,
    routines: List<ClassRoutine>,
    exams: List<Exam>,
    onUpdateAdmission: (Admission, String) -> Unit,
    onSaveStudent: (StudentRecord) -> Unit,
    onDeleteDoc: (String, String) -> Unit,
    onUpdateFranchise: (FranchiseApplication, String, String) -> Unit,
    onMarkAttendance: (AttendanceRecord) -> Unit,
    onSaveRoutine: (ClassRoutine) -> Unit,
    onSaveExam: (Exam, List<ExamQuestion>) -> Unit,
    onSaveResult: (ResultRecord) -> Unit,
    onIssueCertificate: (Certificate) -> Unit,
    onSaveFee: (FeeRecord) -> Unit,
    onSaveCourse: (Course) -> Unit,
    onSaveNotice: (Notice) -> Unit,
    onSaveMaterial: (StudyMaterial) -> Unit,
    onSaveGallery: (GalleryItem) -> Unit,
    onApproveReview: (String, Boolean) -> Unit,
    onSaveFaq: (FaqItem) -> Unit,
    onSaveAchievement: (Achievement) -> Unit,
    onSendNotification: (String, String, String, String) -> Unit,
    onUpdateSettings: (InstituteSettings) -> Unit,
    onAssignRole: (UserProfile, String) -> Unit,
    onUpdateMessageStatus: (String, String) -> Unit,
    onUpdatePracticeStatus: (String, String) -> Unit,
    onUpdateScholarshipApp: (String, String) -> Unit,
    onSyncDefaults: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val availableTabs = remember(isAdmin) {
        if (isAdmin) {
            listOf("Analytics", "Admissions", "Students", "Franchises", "Attendance & Routine", "Exams & Results", "Certificates", "Fees", "Courses", "Notices & Content", "Settings & Roles")
        } else {
            listOf("Students", "Attendance & Routine", "Exams & Results", "Notices & Content")
        }
    }
    var selectedTab by remember(isAdmin) { mutableStateOf(availableTabs.first()) }
    var studentSearch by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableTabs.forEach { t ->
                FilterChip(
                    selected = selectedTab == t,
                    onClick = { selectedTab = t },
                    label = { Text(t) },
                    modifier = Modifier.testTag("admin_tab_${t.lowercase().replace(" ", "_")}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                "Analytics" -> {
                    item {
                        SectionHeader(
                            title = "Admin Analytics & Overview",
                            subtitle = "SUCCESS COMPUTER INSTITUTE • Live Cloud Operations"
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminMetricTile("Students", "${students.size}", NavyPrimary, Modifier.weight(1f))
                            AdminMetricTile("Admissions", "${admissions.size}", CyanDeep, Modifier.weight(1f))
                            AdminMetricTile("Certificates", "${certificates.size}", EmeraldSuccess, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(10.dp))
                        val collected = fees.sumOf { it.paidFee }
                        val due = fees.sumOf { it.dueFee }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminMetricTile("Fees Collected", "₹$collected", EmeraldSuccess, Modifier.weight(1f))
                            AdminMetricTile("Pending Due", "₹$due", if (due > 0) DangerRed else EmeraldSuccess, Modifier.weight(1f))
                            AdminMetricTile("Franchises", "${franchises.size}", AmberGold, Modifier.weight(1f))
                        }
                    }

                    // Canvas Analytics Charts (Bar Chart & Fee Donut Chart)
                    item {
                        val collected = fees.sumOf { it.paidFee }.toFloat()
                        val due = fees.sumOf { it.dueFee }.toFloat()
                        Card(shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Institute Operations Distribution", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                val barData = listOf(
                                    "Students" to students.size.toFloat() to NavyPrimary,
                                    "Adm." to admissions.size.toFloat() to CyanDeep,
                                    "Courses" to courses.size.toFloat() to EmeraldSuccess,
                                    "Certs" to certificates.size.toFloat() to AmberGold
                                )
                                val maxVal = barData.maxOfOrNull { it.first.second }?.coerceAtLeast(1f) ?: 1f
                                Canvas(modifier = Modifier.fillMaxWidth().height(130.dp)) {
                                    val slotW = size.width / barData.size
                                    barData.forEachIndexed { idx, entry ->
                                        val h = (entry.first.second / maxVal) * (size.height - 20f)
                                        drawRect(
                                            color = entry.second,
                                            topLeft = Offset(idx * slotW + slotW * 0.25f, size.height - h),
                                            size = Size(slotW * 0.5f, h.coerceAtLeast(8f))
                                        )
                                    }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                    barData.forEach { (pair, _) ->
                                        Text("${pair.first}: ${pair.second.toInt()}", style = MaterialTheme.typography.labelSmall)
                                    }
                                }

                                HorizontalDivider()
                                Text("Fee Collection Ratio", fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    val total = (collected + due).coerceAtLeast(1f)
                                    val paidSweep = (collected / total) * 360f
                                    Canvas(modifier = Modifier.size(90.dp)) {
                                        drawArc(
                                            color = DangerRed.copy(alpha = 0.7f),
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = Stroke(width = 20f)
                                        )
                                        drawArc(
                                            color = EmeraldSuccess,
                                            startAngle = -90f,
                                            sweepAngle = paidSweep,
                                            useCenter = false,
                                            style = Stroke(width = 20f)
                                        )
                                    }
                                    Column {
                                        Text("Collected: ₹${collected.toInt()}", color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                                        Text("Pending Due: ₹${due.toInt()}", color = DangerRed)
                                    }
                                }
                            }
                        }
                    }
                }

                "Admissions" -> {
                    item { SectionHeader("Admissions Management", "Review, Approve, Admit or Reject applicants") }
                    if (admissions.isEmpty()) {
                        item { Card { Text("No online admissions submitted yet.", Modifier.padding(18.dp)) } }
                    } else {
                        items(admissions, key = { it.id }) { adm ->
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${adm.fullName} (${adm.applicationNumber})", fontWeight = FontWeight.Bold)
                                        StatusBadge(adm.status, if (adm.status == "ADMITTED") EmeraldSuccess else CyanDeep)
                                    }
                                    Text("${adm.courseName} • Mobile: ${adm.mobile} • Batch: ${adm.batch}", style = MaterialTheme.typography.bodySmall)
                                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(onClick = { onUpdateAdmission(adm, "UNDER_REVIEW") }) { Text("Review") }
                                        Button(onClick = { onUpdateAdmission(adm, "ADMITTED") }, colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)) { Text("Admit Student") }
                                        TextButton(onClick = { onUpdateAdmission(adm, "REJECTED") }) { Text("Reject", color = DangerRed) }
                                    }
                                }
                            }
                        }
                    }
                }

                "Students" -> {
                    item {
                        var name by remember { mutableStateOf("") }
                        var code by remember { mutableStateOf("") }
                        var mobile by remember { mutableStateOf("") }
                        var course by remember { mutableStateOf("DCA – Diploma in Computer Application") }
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Add / Enroll Student", fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(code, { code = it }, label = { Text("Student ID") }, modifier = Modifier.weight(1f))
                                    OutlinedTextField(name, { name = it }, label = { Text("Full Name *") }, modifier = Modifier.weight(1f))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(mobile, { mobile = it }, label = { Text("Mobile") }, modifier = Modifier.weight(1f))
                                    OutlinedTextField(course, { course = it }, label = { Text("Course") }, modifier = Modifier.weight(1f))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = {
                                        if (name.isNotBlank()) {
                                            onSaveStudent(
                                                StudentRecord(
                                                    studentCode = code.trim(),
                                                    fullName = name.trim(),
                                                    mobile = mobile.trim(),
                                                    courseName = course.trim(),
                                                    admissionDate = "2026-12-12",
                                                    startDate = "2027-01-05",
                                                    expiryDate = "2027-12-31",
                                                    active = true
                                                )
                                            )
                                            name = ""; code = ""; mobile = ""
                                        }
                                    }, modifier = Modifier.weight(1f)) { Text("Save Student") }
                                    OutlinedButton(onClick = {
                                        val csv = buildString {
                                            appendLine("StudentID,FullName,Mobile,Course,Batch,Active")
                                            students.forEach { s ->
                                                appendLine("${s.studentCode},\"${s.fullName}\",${s.mobile},\"${s.courseName}\",${s.batch},${s.active}")
                                            }
                                        }
                                        PrintPdfHelper.shareExportText(context, "SCI_Students_CSV", csv)
                                    }, modifier = Modifier.weight(1f)) { Text("Export CSV") }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = studentSearch,
                            onValueChange = { studentSearch = it },
                            placeholder = { Text("Search students by name, ID, course...") },
                            leadingIcon = { Icon(Icons.Default.Search, null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    val filteredStudents = students.filter {
                        studentSearch.isBlank() || it.fullName.contains(studentSearch, true) || it.studentCode.contains(studentSearch, true)
                    }
                    items(filteredStudents, key = { it.id }) { st ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("${st.fullName} (${st.studentCode})", fontWeight = FontWeight.Bold)
                                    Text("${st.courseName} • ${st.mobile}", style = MaterialTheme.typography.bodySmall)
                                }
                                if (isAdmin) {
                                    IconButton(onClick = { onDeleteDoc("students", st.id) }) {
                                        Icon(Icons.Default.Delete, "Delete Student", tint = DangerRed)
                                    }
                                }
                            }
                        }
                    }
                }

                "Franchises" -> {
                    item { SectionHeader("Franchise Applications (${franchises.size})") }
                    items(franchises, key = { it.id }) { fr ->
                        var note by remember(fr.id) { mutableStateOf(fr.internalNotes) }
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(fr.proposedCenterName, fontWeight = FontWeight.Bold)
                                    StatusBadge(fr.status, if (fr.status == "APPROVED") EmeraldSuccess else AmberGold)
                                }
                                Text("${fr.applicantName} • ${fr.mobile} • ${fr.proposedLocation}")
                                OutlinedTextField(note, { note = it }, label = { Text("Internal Notes") }, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onUpdateFranchise(fr, "APPROVED", note) }, colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)) { Text("Approve & Assign ID") }
                                    OutlinedButton(onClick = { onUpdateFranchise(fr, "CONTACTED", note) }) { Text("Contacted") }
                                    TextButton(onClick = { onUpdateFranchise(fr, "REJECTED", note) }) { Text("Reject", color = DangerRed) }
                                }
                            }
                        }
                    }
                }

                "Attendance & Routine" -> {
                    item {
                        var stCode by remember { mutableStateOf("") }
                        var stName by remember { mutableStateOf("") }
                        var cName by remember { mutableStateOf("DCA") }
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Quick Attendance Marking (${attendance.size} logs)", fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(stCode, { stCode = it }, label = { Text("Student ID") }, modifier = Modifier.weight(1f))
                                    OutlinedTextField(stName, { stName = it }, label = { Text("Student Name *") }, modifier = Modifier.weight(1f))
                                }
                                OutlinedTextField(cName, { cName = it }, label = { Text("Course") }, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            if (stName.isNotBlank()) {
                                                onMarkAttendance(AttendanceRecord(studentCode = stCode.ifBlank { "SCI-1001" }, studentName = stName.trim(), courseName = cName, batch = "Morning", classDate = "2026-12-12", status = "PRESENT"))
                                                stName = ""
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Mark Present") }
                                    OutlinedButton(
                                        onClick = {
                                            if (stName.isNotBlank()) {
                                                onMarkAttendance(AttendanceRecord(studentCode = stCode.ifBlank { "SCI-1001" }, studentName = stName.trim(), courseName = cName, batch = "Morning", classDate = "2026-12-12", status = "ABSENT"))
                                                stName = ""
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Mark Absent") }
                                }
                            }
                        }
                    }
                    item {
                        var rSub by remember { mutableStateOf("") }
                        var rDay by remember { mutableStateOf("Monday") }
                        var rTime by remember { mutableStateOf("08:00 AM") }
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Add Class Routine (${routines.size})", fontWeight = FontWeight.Bold)
                                OutlinedTextField(rSub, { rSub = it }, label = { Text("Subject & Course *") }, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(rDay, { rDay = it }, label = { Text("Day") }, modifier = Modifier.weight(1f))
                                    OutlinedTextField(rTime, { rTime = it }, label = { Text("Start Time") }, modifier = Modifier.weight(1f))
                                }
                                Button(onClick = {
                                    if (rSub.isNotBlank()) {
                                        onSaveRoutine(ClassRoutine(courseName = rSub.trim(), batch = "Morning", dayOfWeek = rDay, startTime = rTime, endTime = "09:30 AM", subject = rSub.trim(), teacherName = "Rahul SK", room = "Lab 01", published = true))
                                        rSub = ""
                                    }
                                }, modifier = Modifier.fillMaxWidth()) { Text("Save Class Routine") }
                            }
                        }
                    }
                }

                "Exams & Results" -> {
                    item {
                        var exTitle by remember { mutableStateOf("") }
                        var exQCount by remember { mutableStateOf("25") }
                        var rCode by remember { mutableStateOf("") }
                        var rRoll by remember { mutableStateOf("") }
                        var rName by remember { mutableStateOf("") }
                        var rObt by remember { mutableStateOf("84") }
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Create Online Exam (${exams.size})", fontWeight = FontWeight.Bold)
                                OutlinedTextField(exTitle, { exTitle = it }, label = { Text("Exam Title *") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(exQCount, { exQCount = it.filter(Char::isDigit) }, label = { Text("Questions (25/50/100)") }, modifier = Modifier.fillMaxWidth())
                                Button(onClick = {
                                    if (exTitle.isNotBlank()) {
                                        val qc = (exQCount.toIntOrNull() ?: 25).coerceIn(5, 100)
                                        onSaveExam(
                                            Exam(title = exTitle.trim(), courseName = "DCA", subject = "Computer", questionCount = qc, durationMinutes = qc, totalMarks = qc * 2, passingMarks = qc, published = true),
                                            emptyList()
                                        )
                                        exTitle = ""
                                    }
                                }, modifier = Modifier.fillMaxWidth()) { Text("Create Exam") }
                                HorizontalDivider()
                                Text("Publish Student Result (${results.size})", fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(rCode, { rCode = it }, label = { Text("Student ID") }, modifier = Modifier.weight(1f))
                                    OutlinedTextField(rRoll, { rRoll = it }, label = { Text("Roll No") }, modifier = Modifier.weight(1f))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(rName, { rName = it }, label = { Text("Student Name *") }, modifier = Modifier.weight(1f))
                                    OutlinedTextField(rObt, { rObt = it.filter(Char::isDigit) }, label = { Text("Marks / 100") }, modifier = Modifier.weight(1f))
                                }
                                Button(onClick = {
                                    if (rName.isNotBlank()) {
                                        val obt = (rObt.toIntOrNull() ?: 80).coerceIn(0, 100)
                                        onSaveResult(
                                            ResultRecord(
                                                studentCode = rCode.trim().ifBlank { "SCI-1001" },
                                                rollNumber = rRoll.trim().ifBlank { "101" },
                                                studentName = rName.trim(),
                                                courseName = "DCA",
                                                examName = "Final Term Exam",
                                                subject = "Computer Practical & Theory",
                                                totalMarks = 100,
                                                obtainedMarks = obt,
                                                percentage = obt.toDouble(),
                                                grade = if (obt >= 85) "A+" else if (obt >= 70) "A" else "B",
                                                passed = obt >= 40,
                                                examDate = "2026-12-12",
                                                publishedDate = "2026-12-12",
                                                published = true
                                            )
                                        )
                                        rName = ""
                                    }
                                }, modifier = Modifier.fillMaxWidth()) { Text("Publish Result") }
                            }
                        }
                    }
                }

                "Certificates" -> adminCertificatesPanel(certificates, onIssueCertificate) { onDeleteDoc("certificates", it) }
                "Fees" -> adminFeesPanel(fees, onSaveFee) { onDeleteDoc("fees", it) }
                "Courses" -> adminCoursesPanel(courses, onSaveCourse) { onDeleteDoc("courses", it) }
                "Notices & Content" -> adminNoticesAndContentPanel(
                    notices, materials, gallery, reviews, faqs, achievements,
                    onSaveNotice, { onDeleteDoc("notices", it) },
                    onSaveMaterial, onSaveGallery, onApproveReview, onSaveFaq, onSaveAchievement, onSendNotification
                )
                "Settings & Roles" -> adminSettingsAndRolesPanel(
                    settings, users, messages, practiceRegs, scholarshipsApps, isAdmin,
                    onUpdateSettings, onAssignRole, onUpdateMessageStatus, onUpdatePracticeStatus, onUpdateScholarshipApp, onSyncDefaults
                ) {
                    val json = """{"institute":"${settings.instituteName}","students":${students.size},"admissions":${admissions.size},"courses":${courses.size},"fees":${fees.size},"certificates":${certificates.size}}"""
                    PrintPdfHelper.shareExportText(context, "SCI_Cloud_Backup_JSON", json)
                }
            }
        }
    }
}

@Composable
private fun AdminMetricTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}
