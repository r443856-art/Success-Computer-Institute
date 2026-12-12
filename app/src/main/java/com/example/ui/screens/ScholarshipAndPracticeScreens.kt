package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.PracticeRegistration
import com.example.data.model.Scholarship
import com.example.data.model.ScholarshipApplication
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScholarshipScreen(
    scholarships: List<Scholarship>,
    myApps: List<ScholarshipApplication>,
    userName: String,
    userEmail: String,
    onSubmitApplication: (ScholarshipApplication, () -> Unit, (String) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedScholarship by remember(scholarships) { mutableStateOf(scholarships.firstOrNull()) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf(userName) }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(userEmail) }
    var qualification by remember { mutableStateOf("") }
    var marksPercent by remember { mutableStateOf("") }
    var statement by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Scholarships & Competitions",
                subtitle = "Merit concessions, Madhyamik rewards & talent exams"
            )
        }

        items(scholarships, key = { it.id }) { sc ->
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(sc.category, AmberGold)
                        Text("Deadline: ${sc.deadline}", style = MaterialTheme.typography.labelSmall)
                    }
                    Text(sc.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Eligibility: ${sc.eligibility}", style = MaterialTheme.typography.bodySmall)
                    Text("Prize / Concession: ${sc.prizeDetails}", color = EmeraldSuccess, fontWeight = FontWeight.SemiBold)
                    if (sc.rules.isNotBlank()) {
                        Text("Rules: ${sc.rules}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (sc.winnersNote.isNotBlank()) {
                        Text("Winners: ${sc.winnersNote}", style = MaterialTheme.typography.bodySmall, color = CyanDeep)
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Apply for Scholarship", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (submitted) {
                        Text("Scholarship application submitted successfully!", color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                    }
                    ExposedDropdownMenuBox(expanded = dropdownExpanded, onExpandedChange = { dropdownExpanded = !dropdownExpanded }) {
                        OutlinedTextField(
                            value = selectedScholarship?.title ?: "SCI Merit Scholarship",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Scholarship Program") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(dropdownExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false }) {
                            scholarships.forEach { sc ->
                                DropdownMenuItem(
                                    text = { Text(sc.title) },
                                    onClick = { selectedScholarship = sc; dropdownExpanded = false }
                                )
                            }
                        }
                    }
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Applicant Name *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = qualification, onValueChange = { qualification = it }, label = { Text("Qualification") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = marksPercent, onValueChange = { marksPercent = it }, label = { Text("Last Exam %") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = statement, onValueChange = { statement = it }, label = { Text("Statement / Remarks") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    if (errorMsg != null) Text(errorMsg!!, color = DangerRed, style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = {
                            if (name.isBlank() || mobile.trim().length < 10) {
                                errorMsg = "Enter valid name and 10-digit mobile number."
                            } else {
                                errorMsg = null
                                onSubmitApplication(
                                    ScholarshipApplication(
                                        scholarshipId = selectedScholarship?.id ?: "general",
                                        scholarshipTitle = selectedScholarship?.title ?: "SCI Merit Scholarship",
                                        applicantName = name.trim(),
                                        mobile = mobile.trim(),
                                        email = email.trim(),
                                        qualification = qualification.trim(),
                                        marksPercent = marksPercent.trim(),
                                        statement = statement.trim()
                                    ),
                                    { submitted = true },
                                    { errorMsg = it }
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_scholarship_button")
                    ) {
                        Text("Submit Scholarship Application")
                    }
                }
            }
        }

        if (myApps.isNotEmpty()) {
            item { Text("My Scholarship Applications", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(myApps, key = { it.id }) { app ->
                Card {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(app.scholarshipTitle, fontWeight = FontWeight.Bold)
                            Text("${app.applicantName} • ${app.marksPercent}%", style = MaterialTheme.typography.bodySmall)
                        }
                        StatusBadge(app.status, if (app.status == "APPROVED") EmeraldSuccess else AmberGold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComputerPracticeScreen(
    myPracticeRegs: List<PracticeRegistration>,
    userName: String,
    onRegisterPractice: (PracticeRegistration, (String) -> Unit, (String) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var studentName by remember { mutableStateOf(userName) }
    var mobile by remember { mutableStateOf("") }
    var courseName by remember { mutableStateOf("DCA – Diploma in Computer Application") }
    var slot by remember { mutableStateOf("Morning (9:00 AM - 11:00 AM)") }
    var focus by remember { mutableStateOf("MS Office, Typing & Tally Practice") }
    var slotExpanded by remember { mutableStateOf(false) }
    var issuedCardNo by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val slots = listOf(
        "Morning (9:00 AM - 11:00 AM)",
        "Midday (12:00 PM - 2:00 PM)",
        "Afternoon (3:00 PM - 5:00 PM)",
        "Evening (6:00 PM - 7:30 PM)"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavyDeep)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge("LIFETIME PRACTICE CARD", CyanBright)
                    Text(
                        "Free Computer Practice Center & High-Speed Wi-Fi Lab",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Eligible students enjoy lifetime hands-on lab access for MS Office, Typing (EN & বাংলা), Tally GST, Internet & Programming.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Lab Timings & Rules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("• Open Monday to Saturday: 8:00 AM – 7:30 PM")
                    Text("• Carry your Lifetime Practice Card / Student ID Card")
                    Text("• Dedicated desktop PC & high-speed Wi-Fi included")
                    Text("• Maintain lab discipline and hardware safety guidelines")
                }
            }
        }

        if (myPracticeRegs.isNotEmpty()) {
            item { Text("Your Practice Cards", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(myPracticeRegs, key = { it.id }) { reg ->
                Card(colors = CardDefaults.cardColors(containerColor = CyanAccent.copy(alpha = 0.1f))) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(reg.cardNumber, fontWeight = FontWeight.Bold)
                            Text("${reg.studentName} • ${reg.preferredSlot}", style = MaterialTheme.typography.bodySmall)
                            Text(reg.practiceFocus, style = MaterialTheme.typography.bodySmall)
                        }
                        StatusBadge(reg.status, if (reg.status == "ACTIVE") EmeraldSuccess else CyanDeep)
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Request Practice Card / Slot", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (issuedCardNo != null) {
                        Text("Practice Card Requested! Reference: $issuedCardNo", color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                    }
                    OutlinedTextField(value = studentName, onValueChange = { studentName = it }, label = { Text("Student Name *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = courseName, onValueChange = { courseName = it }, label = { Text("Course") }, modifier = Modifier.fillMaxWidth())
                    ExposedDropdownMenuBox(expanded = slotExpanded, onExpandedChange = { slotExpanded = !slotExpanded }) {
                        OutlinedTextField(
                            value = slot, onValueChange = {}, readOnly = true, label = { Text("Preferred Practice Slot") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(slotExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(expanded = slotExpanded, onDismissRequest = { slotExpanded = false }) {
                            slots.forEach { s ->
                                DropdownMenuItem(text = { Text(s) }, onClick = { slot = s; slotExpanded = false })
                            }
                        }
                    }
                    OutlinedTextField(value = focus, onValueChange = { focus = it }, label = { Text("Practice Focus (Office / Typing / Coding)") }, modifier = Modifier.fillMaxWidth())
                    if (errorMsg != null) Text(errorMsg!!, color = DangerRed, style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = {
                            if (studentName.isBlank() || mobile.trim().length < 10) {
                                errorMsg = "Enter valid name and 10-digit mobile number."
                            } else {
                                errorMsg = null
                                onRegisterPractice(
                                    PracticeRegistration(
                                        studentName = studentName.trim(),
                                        mobile = mobile.trim(),
                                        courseName = courseName.trim(),
                                        preferredSlot = slot,
                                        practiceFocus = focus.trim()
                                    ),
                                    { cardNo -> issuedCardNo = cardNo },
                                    { err -> errorMsg = err }
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_practice_card_button")
                    ) {
                        Text("Register for Practice Card")
                    }
                }
            }
        }
    }
}
