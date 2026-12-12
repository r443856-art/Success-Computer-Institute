package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.navigation.AppDestination
import com.example.ui.theme.*
import com.example.util.PrintPdfHelper
import com.example.util.QrCodeView

@Composable
fun StudentPortalScreen(
    settings: InstituteSettings,
    userName: String,
    userEmail: String,
    userPhotoUrl: String,
    studentRecords: List<StudentRecord>,
    myAdmissions: List<Admission>,
    myAttendance: List<AttendanceRecord>,
    myFees: List<FeeRecord>,
    myResults: List<ResultRecord>,
    myCertificates: List<Certificate>,
    myExamAttempts: List<ExamAttempt>,
    myTypingScores: List<TypingScore>,
    routines: List<ClassRoutine>,
    notices: List<Notice>,
    onNavigate: (AppDestination) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var section by remember { mutableStateOf("Dashboard") }
    val primaryStudent = studentRecords.firstOrNull()

    val sections = listOf(
        "Dashboard", "Profile", "My Course", "Attendance", "Class Routine",
        "Results", "Certificate", "Fees & Receipts", "ID Card", "Notices"
    )

    val presentCount = myAttendance.count { it.status == "PRESENT" }
    val attendancePct = if (myAttendance.isEmpty()) 0 else (presentCount * 100) / myAttendance.size
    val totalFee = myFees.sumOf { it.totalFee }
    val paidFee = myFees.sumOf { it.paidFee }
    val dueFee = myFees.sumOf { it.dueFee }

    Column(modifier = Modifier.fillMaxSize()) {
        // Horizontal section switcher covering all Student Portal areas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sections.forEach { sec ->
                FilterChip(
                    selected = section == sec,
                    onClick = { section = sec },
                    label = { Text(sec) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (section) {
                "Dashboard" -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = NavyDeep)
                        ) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    val photo = primaryStudent?.photoUri?.ifBlank { userPhotoUrl } ?: userPhotoUrl
                                    Box(
                                        modifier = Modifier.size(64.dp).clip(CircleShape).background(CyanAccent.copy(alpha = 0.25f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (photo.isNotBlank()) {
                                            AsyncImage(
                                                model = Uri.parse(photo),
                                                contentDescription = "Student Photo",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(32.dp))
                                        }
                                    }
                                    Column(Modifier.weight(1f)) {
                                        StatusBadge(if (primaryStudent?.active != false) "STUDENT PORTAL" else "INACTIVE", CyanBright)
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            primaryStudent?.fullName ?: userName.ifBlank { "Student" },
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "ID: ${primaryStudent?.studentCode ?: "Pending Enrollment"} • Adm: ${primaryStudent?.admissionNumber ?: (myAdmissions.firstOrNull()?.applicationNumber ?: "-")}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CyanBright
                                        )
                                    }
                                }
                                if (primaryStudent != null) {
                                    Text(
                                        "Course: ${primaryStudent.courseName} • Batch: ${primaryStudent.batch}",
                                        color = Color.White.copy(alpha = 0.9f),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        "Start: ${primaryStudent.startDate} • Expiry: ${primaryStudent.expiryDate} • Teacher: ${primaryStudent.teacherName}",
                                        color = Color.White.copy(alpha = 0.78f),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    LinearProgressIndicator(
                                        progress = { primaryStudent.progressPercent / 100f },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                        color = CyanAccent
                                    )
                                    Text("Course Progress: ${primaryStudent.progressPercent}%", color = CyanBright, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PortalStatTile("Attendance", "$attendancePct%", EmeraldSuccess, Modifier.weight(1f))
                            PortalStatTile("Fees Paid", "₹$paidFee", CyanDeep, Modifier.weight(1f))
                            PortalStatTile("Due Fee", "₹$dueFee", if (dueFee > 0) DangerRed else EmeraldSuccess, Modifier.weight(1f))
                        }
                    }

                    item {
                        SectionHeader("Quick Portal Tools")
                        Spacer(Modifier.height(8.dp))
                        val quickLinks = listOf(
                            Triple("Study Materials", Icons.Default.LibraryBooks, AppDestination.StudyMaterials),
                            Triple("Online Exams (${myExamAttempts.size})", Icons.Default.Quiz, AppDestination.ExamAndResults),
                            Triple("Typing Lab (${myTypingScores.maxOfOrNull { it.wpm } ?: 0} WPM)", Icons.Default.Keyboard, AppDestination.TypingPractice),
                            Triple("Practice Center Card", Icons.Default.Computer, AppDestination.ComputerPractice),
                            Triple("Download Center", Icons.Default.Download, AppDestination.DownloadCenter),
                            Triple("Online Admission", Icons.Default.AppRegistration, AppDestination.OnlineAdmission())
                        )
                        quickLinks.forEach { (label, icon, dest) ->
                            Card(
                                onClick = { onNavigate(dest) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                            ) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(icon, null, tint = MaterialTheme.colorScheme.secondary)
                                    Spacer(Modifier.width(12.dp))
                                    Text(label, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    Icon(Icons.Default.ChevronRight, null)
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("portal_sign_out_button")
                        ) {
                            Icon(Icons.Default.Logout, null, tint = DangerRed)
                            Spacer(Modifier.width(6.dp))
                            Text("Sign Out", color = DangerRed)
                        }
                    }
                }

                "Profile" -> {
                    item {
                        SectionHeader("My Profile", userEmail)
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Name: ${primaryStudent?.fullName ?: userName}")
                                Text("Email: $userEmail")
                                Text("Mobile: ${primaryStudent?.mobile ?: (myAdmissions.firstOrNull()?.mobile ?: "Not submitted")}")
                                Text("Father's Name: ${primaryStudent?.fatherName ?: (myAdmissions.firstOrNull()?.fatherName ?: "-")}")
                                Text("Student ID: ${primaryStudent?.studentCode ?: "Assigned after admission"}")
                            }
                        }
                    }
                }

                "My Course" -> {
                    if (studentRecords.isEmpty()) {
                        item { Card { Text("No enrolled course assigned yet. Apply via Online Admission!", Modifier.padding(18.dp)) } }
                    } else {
                        items(studentRecords, key = { it.id }) { st ->
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusBadge(if (st.active) "ACTIVE ENROLLMENT" else "COMPLETED", EmeraldSuccess)
                                    Text(st.courseName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("Batch: ${st.batch} • Teacher: ${st.teacherName}")
                                    Text("Admission Date: ${st.admissionDate} | Start: ${st.startDate} | Expiry: ${st.expiryDate}")
                                    LinearProgressIndicator(progress = { st.progressPercent / 100f }, modifier = Modifier.fillMaxWidth())
                                    Text("Progress: ${st.progressPercent}%", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }

                "Attendance" -> {
                    item { SectionHeader("Attendance History", "Total Classes: ${myAttendance.size} • Present: $presentCount ($attendancePct%)") }
                    if (myAttendance.isEmpty()) {
                        item { Card { Text("No attendance records marked yet.", Modifier.padding(18.dp)) } }
                    } else {
                        items(myAttendance, key = { it.id }) { att ->
                            Card(shape = RoundedCornerShape(14.dp)) {
                                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text("${att.classDate} • ${att.courseName}", fontWeight = FontWeight.Bold)
                                        Text("Batch: ${att.batch} • Marked by: ${att.markedBy}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    StatusBadge(att.status, if (att.status == "PRESENT") EmeraldSuccess else DangerRed)
                                }
                            }
                        }
                    }
                }

                "Class Routine" -> {
                    item { SectionHeader("Class Routine & Schedule") }
                    items(routines, key = { it.id }) { r ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    StatusBadge("${r.dayOfWeek} • ${r.startTime} - ${r.endTime}", CyanDeep)
                                    Text(r.room, style = MaterialTheme.typography.labelSmall)
                                }
                                Text("${r.subject} (${r.courseName})", fontWeight = FontWeight.Bold)
                                Text("Batch: ${r.batch} • Teacher: ${r.teacherName}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                "Results" -> {
                    item { SectionHeader("My Published Results") }
                    if (myResults.isEmpty()) {
                        item { Card { Text("No result records found under your account.", Modifier.padding(18.dp)) } }
                    } else {
                        items(myResults, key = { it.id }) { res ->
                            Card(shape = RoundedCornerShape(14.dp)) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(res.examName, fontWeight = FontWeight.Bold)
                                        StatusBadge("${res.grade} (${res.obtainedMarks}/${res.totalMarks})", if (res.passed) EmeraldSuccess else DangerRed)
                                    }
                                    Text("${res.courseName} • ${res.examDate}")
                                }
                            }
                        }
                    }
                }

                "Certificate" -> {
                    item { SectionHeader("My Certificates") }
                    if (myCertificates.isEmpty()) {
                        item { Card { Text("No certificates issued yet.", Modifier.padding(18.dp)) } }
                    } else {
                        items(myCertificates, key = { it.id }) { cert ->
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(cert.certificateNumber, fontWeight = FontWeight.Bold)
                                        StatusBadge(cert.status, if (cert.status == "VALID") EmeraldSuccess else DangerRed)
                                    }
                                    Text("${cert.studentName} • ${cert.courseName}")
                                    Text("Issued: ${cert.issueDate} • Grade: ${cert.examResult}")
                                    QrCodeView("SCI|CERT:${cert.certificateNumber}|ID:${cert.studentCode}", size = 100.dp)
                                }
                            }
                        }
                    }
                }

                "Fees & Receipts" -> {
                    item { SectionHeader("Fee Summary", "Total: ₹$totalFee • Paid: ₹$paidFee • Due: ₹$dueFee") }
                    if (myFees.isEmpty()) {
                        item { Card { Text("No fee records added yet.", Modifier.padding(18.dp)) } }
                    } else {
                        items(myFees, key = { it.id }) { fee ->
                            Card(shape = RoundedCornerShape(14.dp)) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Receipt: ${fee.receiptNumber}", fontWeight = FontWeight.Bold)
                                        StatusBadge(fee.status, if (fee.status == "PAID") EmeraldSuccess else WarningAmber)
                                    }
                                    Text("${fee.courseName} • Student ID: ${fee.studentCode}")
                                    Text("Admission: ₹${fee.admissionFee} + Course: ₹${fee.courseFee} = Total ₹${fee.totalFee}")
                                    Text("Paid: ₹${fee.paidFee} • Due: ₹${fee.dueFee} (${fee.paymentMethod} • ${fee.lastPaymentDate})")
                                    OutlinedButton(onClick = {
                                        PrintPdfHelper.printDocument(
                                            context = context,
                                            jobName = "SCI_Fee_Receipt_${fee.receiptNumber}",
                                            title = "OFFICIAL FEE PAYMENT RECEIPT",
                                            subtitle = "Receipt No: ${fee.receiptNumber}",
                                            lines = listOf(
                                                "Student Name" to fee.studentName,
                                                "Student ID" to fee.studentCode,
                                                "Course" to fee.courseName,
                                                "Admission Fee" to "INR ${fee.admissionFee}",
                                                "Course Fee" to "INR ${fee.courseFee}",
                                                "Total Fee" to "INR ${fee.totalFee}",
                                                "Amount Paid" to "INR ${fee.paidFee}",
                                                "Balance Due" to "INR ${fee.dueFee}",
                                                "Payment Method" to fee.paymentMethod,
                                                "Date" to fee.lastPaymentDate,
                                                "Status" to fee.status
                                            )
                                        )
                                    }) {
                                        Icon(Icons.Default.Print, null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Print Fee Receipt")
                                    }
                                }
                            }
                        }
                    }
                }

                "ID Card" -> {
                    item {
                        val stName = primaryStudent?.fullName ?: userName.ifBlank { "Student Name" }
                        val stCode = primaryStudent?.studentCode ?: "SCI-PENDING"
                        val stCourse = primaryStudent?.courseName ?: "Computer Course"
                        val stBatch = primaryStudent?.batch ?: "Morning"
                        val stValid = primaryStudent?.expiryDate?.ifBlank { "2027-12-31" } ?: "2027-12-31"
                        val qrPayload = "SCI|ID:$stCode|NAME:$stName|COURSE:$stCourse"

                        SectionHeader("Digital Student ID Card", "Front & Back PVC Card View • QR Verification")
                        Spacer(Modifier.height(8.dp))

                        // FRONT SIDE PVC CARD
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = NavyDeep)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.linearGradient(listOf(NavyDeep, NavyPrimary, CyanDeep)))
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(settings.instituteName, color = CyanBright, fontWeight = FontWeight.Bold)
                                Text("STUDENT IDENTITY CARD (FRONT)", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
                                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    Box(
                                        modifier = Modifier.size(68.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(38.dp))
                                    }
                                    Column {
                                        Text(stName, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("ID: $stCode", color = CyanBright, fontWeight = FontWeight.SemiBold)
                                        Text(stCourse, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall)
                                        Text("Batch: $stBatch • Valid Till: $stValid", color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // BACK SIDE PVC CARD
                        Card(shape = RoundedCornerShape(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                QrCodeView(payload = qrPayload, size = 96.dp)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("STUDENT IDENTITY CARD (BACK)", style = MaterialTheme.typography.labelSmall, color = CyanDeep, fontWeight = FontWeight.Bold)
                                    Text("Phone: ${primaryStudent?.mobile ?: settings.phone}", style = MaterialTheme.typography.bodySmall)
                                    Text("Campus: ${settings.address}", style = MaterialTheme.typography.bodySmall)
                                    Text("Authority: ${settings.chairmanName} (${settings.chairmanDesignation})", style = MaterialTheme.typography.labelSmall)
                                    Text("Scan QR to verify enrollment status.", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                PrintPdfHelper.printDocument(
                                    context = context,
                                    jobName = "SCI_ID_Card_$stCode",
                                    title = "STUDENT IDENTITY CARD",
                                    subtitle = "Student ID: $stCode",
                                    lines = listOf(
                                        "Student Name" to stName,
                                        "Student ID" to stCode,
                                        "Course" to stCourse,
                                        "Batch" to stBatch,
                                        "Valid Until" to stValid,
                                        "Institute Address" to settings.address,
                                        "Helpline" to settings.phone,
                                        "Authorized Signatory" to "${settings.chairmanName} (${settings.chairmanQualification})"
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("print_student_id_card_button")
                        ) {
                            Icon(Icons.Default.Print, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Print / Save ID Card PDF")
                        }
                    }
                }

                "Notices" -> {
                    item { SectionHeader("Institute Notices") }
                    items(notices, key = { it.id }) { n ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                StatusBadge(n.category, CyanDeep)
                                Text(n.title, fontWeight = FontWeight.Bold)
                                Text(n.description, style = MaterialTheme.typography.bodySmall)
                                Text("Date: ${n.publishDate}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PortalStatTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}
