package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.util.PrintPdfHelper
import com.example.util.QrCodeView

fun LazyListScope.adminCertificatesPanel(
    certificates: List<Certificate>,
    onIssue: (Certificate) -> Unit,
    onDelete: (String) -> Unit
) {
    item {
        var studentCode by remember { mutableStateOf("") }
        var studentName by remember { mutableStateOf("") }
        var courseName by remember { mutableStateOf("") }
        var duration by remember { mutableStateOf("12 Months") }
        var examResult by remember { mutableStateOf("Grade A+ (92%)") }
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Issue Official Certificate (Auto QR)", fontWeight = FontWeight.Bold)
                OutlinedTextField(studentCode, { studentCode = it }, label = { Text("Student ID (e.g. SCI-1001) *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(studentName, { studentName = it }, label = { Text("Student Name *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(courseName, { courseName = it }, label = { Text("Course Name *") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(duration, { duration = it }, label = { Text("Duration") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(examResult, { examResult = it }, label = { Text("Result / Grade") }, modifier = Modifier.weight(1f))
                }
                Button(
                    onClick = {
                        if (studentCode.isNotBlank() && studentName.isNotBlank() && courseName.isNotBlank()) {
                            onIssue(
                                Certificate(
                                    studentCode = studentCode.trim(),
                                    studentName = studentName.trim(),
                                    courseName = courseName.trim(),
                                    courseDuration = duration.trim(),
                                    examResult = examResult.trim(),
                                    issueDate = "2026-12-12",
                                    status = "VALID",
                                    publicVerifiable = true
                                )
                            )
                            studentCode = ""; studentName = ""; courseName = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("admin_issue_cert_button")
                ) { Text("Issue Certificate") }
            }
        }
    }
    items(certificates, key = { it.id }) { cert ->
        Card(shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(cert.certificateNumber, fontWeight = FontWeight.Bold)
                    StatusBadge(cert.status, if (cert.status == "VALID") EmeraldSuccess else DangerRed)
                }
                Text("${cert.studentName} (${cert.studentCode}) • ${cert.courseName}")
                QrCodeView("SCI|CERT:${cert.certificateNumber}|ID:${cert.studentCode}", size = 72.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        onIssue(cert.copy(status = if (cert.status == "VALID") "REVOKED" else "VALID"))
                    }) { Text(if (cert.status == "VALID") "Revoke" else "Restore VALID") }
                    TextButton(onClick = { onDelete(cert.id) }) { Text("Delete", color = DangerRed) }
                }
            }
        }
    }
}

fun LazyListScope.adminFeesPanel(
    fees: List<FeeRecord>,
    onSaveFee: (FeeRecord) -> Unit,
    onDelete: (String) -> Unit
) {
    item {
        var studentCode by remember { mutableStateOf("") }
        var studentName by remember { mutableStateOf("") }
        var courseName by remember { mutableStateOf("") }
        var admFee by remember { mutableStateOf("500") }
        var courseFee by remember { mutableStateOf("4500") }
        var paidFee by remember { mutableStateOf("1500") }
        var method by remember { mutableStateOf("UPI") }
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add / Record Fee Payment", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(studentCode, { studentCode = it }, label = { Text("Student ID") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(studentName, { studentName = it }, label = { Text("Student Name *") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(courseName, { courseName = it }, label = { Text("Course Name *") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(admFee, { admFee = it.filter(Char::isDigit) }, label = { Text("Adm Fee") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(courseFee, { courseFee = it.filter(Char::isDigit) }, label = { Text("Course Fee") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(paidFee, { paidFee = it.filter(Char::isDigit) }, label = { Text("Paid Now") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(method, { method = it }, label = { Text("Payment Method (Cash / UPI / Bank)") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (studentName.isNotBlank() && courseName.isNotBlank()) {
                            onSaveFee(
                                FeeRecord(
                                    studentCode = studentCode.trim().ifBlank { "SCI-1001" },
                                    studentName = studentName.trim(),
                                    courseName = courseName.trim(),
                                    admissionFee = admFee.toIntOrNull() ?: 0,
                                    courseFee = courseFee.toIntOrNull() ?: 0,
                                    paidFee = paidFee.toIntOrNull() ?: 0,
                                    lastPaymentDate = "2026-12-12",
                                    paymentMethod = method
                                )
                            )
                            studentName = ""; courseName = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save Fee Receipt") }
            }
        }
    }
    items(fees, key = { it.id }) { fee ->
        val context = LocalContext.current
        Card(shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${fee.studentName} (${fee.studentCode})", fontWeight = FontWeight.Bold)
                    StatusBadge(fee.status, if (fee.status == "PAID") EmeraldSuccess else WarningAmber)
                }
                Text("${fee.courseName} • Paid ₹${fee.paidFee} / Total ₹${fee.totalFee} • Due ₹${fee.dueFee}")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        PrintPdfHelper.printDocument(
                            context = context,
                            jobName = "SCI_Fee_${fee.receiptNumber}",
                            title = "FEE PAYMENT RECEIPT",
                            subtitle = "Receipt: ${fee.receiptNumber}",
                            lines = listOf(
                                "Student" to "${fee.studentName} (${fee.studentCode})",
                                "Course" to fee.courseName,
                                "Total" to "INR ${fee.totalFee}",
                                "Paid" to "INR ${fee.paidFee}",
                                "Due" to "INR ${fee.dueFee}",
                                "Status" to fee.status
                            )
                        )
                    }) { Text("Print Receipt") }
                    TextButton(onClick = { onDelete(fee.id) }) { Text("Delete", color = DangerRed) }
                }
            }
        }
    }
}

fun LazyListScope.adminCoursesPanel(
    courses: List<Course>,
    onSaveCourse: (Course) -> Unit,
    onDeleteCourse: (String) -> Unit
) {
    item {
        var title by remember { mutableStateOf("") }
        var code by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("COMPUTER") }
        var duration by remember { mutableStateOf("6 Months") }
        var fee by remember { mutableStateOf("3500") }
        var desc by remember { mutableStateOf("") }
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add / Publish Course", fontWeight = FontWeight.Bold)
                OutlinedTextField(title, { title = it }, label = { Text("Course Title *") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(code, { code = it }, label = { Text("Code") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(duration, { duration = it }, label = { Text("Duration") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(fee, { fee = it.filter(Char::isDigit) }, label = { Text("Fee ₹") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("COMPUTER", "ELECTRICIAN", "OTHERS").forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                OutlinedTextField(desc, { desc = it }, label = { Text("Short Description") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onSaveCourse(
                                Course(
                                    title = title.trim(),
                                    code = code.trim().ifBlank { "SCI-C" },
                                    category = category,
                                    shortDescription = desc.trim().ifBlank { "Practical career training course." },
                                    overview = desc.trim(),
                                    duration = duration.trim(),
                                    fee = fee.toIntOrNull() ?: 0,
                                    published = true
                                )
                            )
                            title = ""; code = ""; desc = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save Course") }
            }
        }
    }
    items(courses, key = { it.id }) { c ->
        Card(shape = RoundedCornerShape(14.dp)) {
            Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(c.title, fontWeight = FontWeight.Bold)
                    Text("${c.category} • ${c.duration} • ₹${c.fee}", style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = { onDeleteCourse(c.id) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Course", tint = DangerRed)
                }
            }
        }
    }
}

fun LazyListScope.adminNoticesAndContentPanel(
    notices: List<Notice>,
    materials: List<StudyMaterial>,
    gallery: List<GalleryItem>,
    reviews: List<StudentReview>,
    faqs: List<FaqItem>,
    achievements: List<Achievement>,
    onSaveNotice: (Notice) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onSaveMaterial: (StudyMaterial) -> Unit,
    onSaveGallery: (GalleryItem) -> Unit,
    onApproveReview: (String, Boolean) -> Unit,
    onSaveFaq: (FaqItem) -> Unit,
    onSaveAchievement: (Achievement) -> Unit,
    onSendNotification: (String, String, String, String) -> Unit
) {
    item {
        var nTitle by remember { mutableStateOf("") }
        var nCat by remember { mutableStateOf("Admission") }
        var nDesc by remember { mutableStateOf("") }
        var nPinned by remember { mutableStateOf(false) }
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Publish Notice & Broadcast Notification", fontWeight = FontWeight.Bold)
                OutlinedTextField(nTitle, { nTitle = it }, label = { Text("Notice Title *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(nCat, { nCat = it }, label = { Text("Category (Admission / Exam / Scholarship)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(nDesc, { nDesc = it }, label = { Text("Description *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(nPinned, { nPinned = it })
                    Text("Pin to top of Notice Board")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (nTitle.isNotBlank() && nDesc.isNotBlank()) {
                                onSaveNotice(
                                    Notice(
                                        title = nTitle.trim(),
                                        category = nCat.trim(),
                                        description = nDesc.trim(),
                                        publishDate = "2026-12-12",
                                        pinned = nPinned,
                                        published = true
                                    )
                                )
                                nTitle = ""; nDesc = ""
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Post Notice") }
                    OutlinedButton(
                        onClick = {
                            if (nTitle.isNotBlank() && nDesc.isNotBlank()) {
                                onSendNotification(nTitle.trim(), nCat.trim(), nDesc.trim(), "ALL")
                                nTitle = ""; nDesc = ""
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Push Alert") }
                }
            }
        }
    }

    items(notices, key = { "adm_not_${it.id}" }) { n ->
        Card(shape = RoundedCornerShape(14.dp)) {
            Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(n.title, fontWeight = FontWeight.Bold)
                    Text("${n.category} • ${n.publishDate}", style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = { onDeleteNotice(n.id) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Notice", tint = DangerRed)
                }
            }
        }
    }

    item {
        var mTitle by remember { mutableStateOf("") }
        var mCourse by remember { mutableStateOf("DCA") }
        var mSummary by remember { mutableStateOf("") }
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Upload Study Material / Notes (${materials.size})", fontWeight = FontWeight.Bold)
                OutlinedTextField(mTitle, { mTitle = it }, label = { Text("Material Title *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(mCourse, { mCourse = it }, label = { Text("Course / Subject") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(mSummary, { mSummary = it }, label = { Text("Notes Summary / Content") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    if (mTitle.isNotBlank()) {
                        onSaveMaterial(
                            StudyMaterial(
                                title = mTitle.trim(),
                                category = "Computer Theory",
                                courseName = mCourse.trim(),
                                subject = mCourse.trim(),
                                materialType = "NOTES",
                                description = mTitle.trim(),
                                contentSummary = mSummary.trim(),
                                published = true
                            )
                        )
                        mTitle = ""; mSummary = ""
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Add Study Material") }
            }
        }
    }

    item {
        var gTitle by remember { mutableStateOf("") }
        var gUrl by remember { mutableStateOf("") }
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add Gallery Photo (${gallery.size})", fontWeight = FontWeight.Bold)
                OutlinedTextField(gTitle, { gTitle = it }, label = { Text("Photo Title *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(gUrl, { gUrl = it }, label = { Text("Image URL (or leave blank for campus asset)") }, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    if (gTitle.isNotBlank()) {
                        onSaveGallery(
                            GalleryItem(
                                title = gTitle.trim(),
                                category = "Computer Lab",
                                mediaType = "IMAGE",
                                mediaUrl = gUrl.trim().ifBlank { "drawable:img_hero_campus" },
                                caption = gTitle.trim(),
                                published = true
                            )
                        )
                        gTitle = ""; gUrl = ""
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Add Gallery Item") }
            }
        }
    }

    item {
        var faqQ by remember { mutableStateOf("") }
        var faqA by remember { mutableStateOf("") }
        var achTitle by remember { mutableStateOf("") }
        var achStu by remember { mutableStateOf("") }
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add FAQ (${faqs.size}) & Achievement (${achievements.size})", fontWeight = FontWeight.Bold)
                OutlinedTextField(faqQ, { faqQ = it }, label = { Text("FAQ Question") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(faqA, { faqA = it }, label = { Text("FAQ Answer") }, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    if (faqQ.isNotBlank() && faqA.isNotBlank()) {
                        onSaveFaq(FaqItem(topic = "Institute Information", question = faqQ.trim(), answer = faqA.trim(), published = true))
                        faqQ = ""; faqA = ""
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Save FAQ") }
                HorizontalDivider()
                OutlinedTextField(achTitle, { achTitle = it }, label = { Text("Achievement Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(achStu, { achStu = it }, label = { Text("Student Name") }, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    if (achTitle.isNotBlank() && achStu.isNotBlank()) {
                        onSaveAchievement(
                            Achievement(title = achTitle.trim(), studentName = achStu.trim(), category = "Topper Students", badgeLabel = "Award", achievementDate = "2026-12-12", published = true)
                        )
                        achTitle = ""; achStu = ""
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Add Achievement") }
            }
        }
    }

    if (reviews.isNotEmpty()) {
        item { Text("Student Reviews Moderation (${reviews.size})", fontWeight = FontWeight.Bold) }
        items(reviews, key = { "rev_${it.id}" }) { r ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${r.studentName} (${r.rating}★)", fontWeight = FontWeight.Bold)
                        StatusBadge(if (r.approved) "APPROVED" else "PENDING", if (r.approved) EmeraldSuccess else AmberGold)
                    }
                    Text(r.comment, style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = { onApproveReview(r.id, !r.approved) }) {
                        Text(if (r.approved) "Hide Review" else "Approve & Publish")
                    }
                }
            }
        }
    }
}

fun LazyListScope.adminSettingsAndRolesPanel(
    settings: InstituteSettings,
    users: List<UserProfile>,
    messages: List<ContactMessage>,
    practiceRegs: List<PracticeRegistration>,
    scholarshipApps: List<ScholarshipApplication>,
    isSuperAdmin: Boolean,
    onUpdateSettings: (InstituteSettings) -> Unit,
    onAssignRole: (UserProfile, String) -> Unit,
    onUpdateMessageStatus: (String, String) -> Unit,
    onUpdatePracticeStatus: (String, String) -> Unit,
    onUpdateScholarshipApp: (String, String) -> Unit,
    onSyncDefaults: () -> Unit,
    onExportJsonBackup: () -> Unit
) {
    item {
        val context = LocalContext.current
        var name by remember(settings) { mutableStateOf(settings.instituteName) }
        var chairman by remember(settings) { mutableStateOf(settings.chairmanName) }
        var phone by remember(settings) { mutableStateOf(settings.phone) }
        var email by remember(settings) { mutableStateOf(settings.email) }
        var banner by remember(settings) { mutableStateOf(settings.admissionBannerText) }
        var logoUri by remember(settings) { mutableStateOf(settings.logoUri) }
        var chairUri by remember(settings) { mutableStateOf(settings.chairmanPhotoUri) }

        val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
            if (uri != null) logoUri = uri.toString()
        }
        val chairPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
            if (uri != null) chairUri = uri.toString()
        }

        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Institute Settings & Media", fontWeight = FontWeight.Bold)
                OutlinedTextField(name, { name = it }, label = { Text("Institute Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(chairman, { chairman = it }, label = { Text("Chairman Name") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(phone, { phone = it }, label = { Text("Phone / WhatsApp") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(banner, { banner = it }, label = { Text("Admission Banner Text") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }, modifier = Modifier.weight(1f)) { Text("Pick Logo") }
                    OutlinedButton(onClick = {
                        chairPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }, modifier = Modifier.weight(1f)) { Text("Pick Chairman Photo") }
                }
                Button(
                    onClick = {
                        onUpdateSettings(
                            settings.copy(
                                instituteName = name,
                                chairmanName = chairman,
                                phone = phone,
                                whatsapp = phone,
                                email = email,
                                admissionBannerText = banner,
                                logoUri = logoUri,
                                chairmanPhotoUri = chairUri
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save Institute Settings") }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onSyncDefaults, modifier = Modifier.weight(1f)) { Text("Sync Defaults") }
                    OutlinedButton(onClick = onExportJsonBackup, modifier = Modifier.weight(1f)) { Text("Export JSON Backup") }
                }
                Text("Context ready: ${context.packageName}", style = MaterialTheme.typography.labelSmall)
            }
        }
    }

    if (practiceRegs.isNotEmpty()) {
        item { Text("Practice Center Registrations (${practiceRegs.size})", fontWeight = FontWeight.Bold) }
        items(practiceRegs, key = { "pr_${it.id}" }) { reg ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${reg.studentName} (${reg.cardNumber})", fontWeight = FontWeight.Bold)
                        Text("${reg.mobile} • ${reg.preferredSlot}", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusBadge(reg.status, if (reg.status == "ACTIVE") EmeraldSuccess else AmberGold)
                        TextButton(onClick = {
                            onUpdatePracticeStatus(reg.id, if (reg.status == "ACTIVE") "REVOKED" else "ACTIVE")
                        }) { Text(if (reg.status == "ACTIVE") "Revoke" else "Activate") }
                    }
                }
            }
        }
    }

    if (scholarshipApps.isNotEmpty()) {
        item { Text("Scholarship Applications (${scholarshipApps.size})", fontWeight = FontWeight.Bold) }
        items(scholarshipApps, key = { "sa_${it.id}" }) { app ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(app.applicantName, fontWeight = FontWeight.Bold)
                        StatusBadge(app.status, if (app.status == "APPROVED") EmeraldSuccess else AmberGold)
                    }
                    Text("${app.scholarshipTitle} • ${app.marksPercent}% • ${app.mobile}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onUpdateScholarshipApp(app.id, "APPROVED") }) { Text("Approve") }
                        OutlinedButton(onClick = { onUpdateScholarshipApp(app.id, "REJECTED") }) { Text("Reject") }
                    }
                }
            }
        }
    }

    if (messages.isNotEmpty()) {
        item { Text("Contact Messages (${messages.size})", fontWeight = FontWeight.Bold) }
        items(messages, key = { "msg_${it.id}" }) { m ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(m.subject, fontWeight = FontWeight.Bold)
                        StatusBadge(m.status, if (m.status == "REPLIED") EmeraldSuccess else CyanDeep)
                    }
                    Text("${m.name} (${m.mobile}) • ${m.message}", style = MaterialTheme.typography.bodySmall)
                    if (m.status != "REPLIED") {
                        TextButton(onClick = { onUpdateMessageStatus(m.id, "REPLIED") }) { Text("Mark Replied") }
                    }
                }
            }
        }
    }

    if (isSuperAdmin && users.isNotEmpty()) {
        item { SectionHeader("User & Role Management", "Assign Student, Teacher, or Admin access") }
        items(users, key = { "usr_${it.userId}" }) { u ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(u.displayName.ifBlank { u.email }, fontWeight = FontWeight.Bold)
                            Text(u.email, style = MaterialTheme.typography.bodySmall)
                        }
                        StatusBadge(u.role.uppercase(), CyanDeep)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("student", "teacher", "admin").forEach { roleOpt ->
                            FilterChip(
                                selected = u.role == roleOpt,
                                onClick = { onAssignRole(u, roleOpt) },
                                label = { Text(roleOpt.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }
            }
        }
    }
}
