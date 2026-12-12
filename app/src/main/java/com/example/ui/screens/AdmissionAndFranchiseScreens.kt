package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.Admission
import com.example.data.model.Course
import com.example.data.model.FranchiseApplication
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.util.PrintPdfHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnlineAdmissionScreen(
    courses: List<Course>,
    preselectedCourse: String,
    myAdmissions: List<Admission>,
    userEmail: String,
    userName: String,
    onSubmitAdmission: (Admission, (String) -> Unit, (String) -> Unit) -> Unit,
    onLookupAdmission: (String, String, (Admission?) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) } // 0 = Apply, 1 = Track Status, 2 = My Applications

    // Form state (23 fields)
    var fullName by remember { mutableStateOf(userName) }
    var fatherName by remember { mutableStateOf("") }
    var motherName by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var mobile by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(userEmail) }
    var photoUri by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var postOffice by remember { mutableStateOf("") }
    var policeStation by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("Murshidabad") }
    var state by remember { mutableStateOf("West Bengal") }
    var pinCode by remember { mutableStateOf("742135") }
    var qualification by remember { mutableStateOf("") }
    var previousSchool by remember { mutableStateOf("") }
    val initialCourse = courses.firstOrNull {
        it.title.equals(preselectedCourse, ignoreCase = true) || it.id == preselectedCourse
    } ?: courses.firstOrNull()
    var selectedCourse by remember(preselectedCourse, courses) { mutableStateOf(initialCourse) }
    var courseDropdownExpanded by remember { mutableStateOf(false) }
    var batch by remember { mutableStateOf("Morning (8:00 AM - 10:00 AM)") }
    var batchExpanded by remember { mutableStateOf(false) }
    var admissionDate by remember { mutableStateOf("2027-01-10") }
    var notes by remember { mutableStateOf("") }
    var termsAccepted by remember { mutableStateOf(false) }

    var isSubmitting by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }
    var submittedAppNumber by remember { mutableStateOf<String?>(null) }
    var lastSubmittedAdmission by remember { mutableStateOf<Admission?>(null) }

    // Lookup state
    var lookupAppNo by remember { mutableStateOf("") }
    var lookupMobile by remember { mutableStateOf("") }
    var lookupResult by remember { mutableStateOf<Admission?>(null) }
    var lookupSearched by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) photoUri = uri.toString()
    }

    val batchOptions = listOf(
        "Morning (8:00 AM - 10:00 AM)",
        "Mid-Morning (10:00 AM - 12:00 PM)",
        "Afternoon (2:00 PM - 4:00 PM)",
        "Evening (5:00 PM - 7:00 PM)"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Admission Form") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Track Status") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("My Forms (${myAdmissions.size})") })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (tab == 0) {
                item {
                    SectionHeader(
                        title = "Online Admission Form 2027",
                        subtitle = "SUCCESS COMPUTER INSTITUTE • Bhagwangola, Murshidabad"
                    )
                }

                if (submittedAppNumber != null && lastSubmittedAdmission != null) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = EmeraldSuccess.copy(alpha = 0.12f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, null, tint = EmeraldSuccess)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Admission Application Submitted!",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldSuccess
                                    )
                                }
                                Text(
                                    "Application Number: $submittedAppNumber",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Student: ${lastSubmittedAdmission!!.fullName} • Course: ${lastSubmittedAdmission!!.courseName}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = {
                                            val adm = lastSubmittedAdmission!!
                                            PrintPdfHelper.printDocument(
                                                context = context,
                                                jobName = "SCI_Admission_$submittedAppNumber",
                                                title = "ADMISSION APPLICATION CONFIRMATION",
                                                subtitle = "Application No: $submittedAppNumber",
                                                lines = listOf(
                                                    "Application Number" to submittedAppNumber!!,
                                                    "Student Name" to adm.fullName,
                                                    "Father's Name" to adm.fatherName,
                                                    "Mother's Name" to adm.motherName,
                                                    "DOB / Gender" to "${adm.dob} • ${adm.gender}",
                                                    "Mobile / WhatsApp" to "${adm.mobile} / ${adm.whatsapp}",
                                                    "Selected Course" to adm.courseName,
                                                    "Preferred Batch" to adm.batch,
                                                    "Qualification" to adm.qualification,
                                                    "Address" to "${adm.village}, ${adm.postOffice}, ${adm.district} - ${adm.pinCode}",
                                                    "Status" to "SUBMITTED"
                                                )
                                            )
                                        },
                                        modifier = Modifier.testTag("print_admission_confirmation_button")
                                    ) {
                                        Icon(Icons.Default.Print, null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Print / Save PDF")
                                    }
                                    OutlinedButton(onClick = { submittedAppNumber = null }) {
                                        Text("Submit Another")
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    // Photo Upload card using zero-permission Photo Picker
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                if (photoUri.isNotBlank()) {
                                    AsyncImage(
                                        model = Uri.parse(photoUri),
                                        contentDescription = "Applicant Photo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(Icons.Default.AccountBox, null, modifier = Modifier.size(34.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Student Passport Photo", fontWeight = FontWeight.Bold)
                                Text(
                                    "Select photo from gallery (uses secure Android Photo Picker)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier.testTag("pick_admission_photo_button")
                                ) {
                                    Icon(Icons.Default.PhotoLibrary, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (photoUri.isBlank()) "Upload Photo" else "Change Photo")
                                }
                            }
                        }
                    }
                }

                item {
                    AdmissionTextField("Full Name *", fullName) { fullName = it }
                    Spacer(Modifier.height(8.dp))
                    AdmissionTextField("Father's Name *", fatherName) { fatherName = it }
                    Spacer(Modifier.height(8.dp))
                    AdmissionTextField("Mother's Name", motherName) { motherName = it }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdmissionTextField("Date of Birth (YYYY-MM-DD)", dob, Modifier.weight(1f)) { dob = it }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Gender", style = MaterialTheme.typography.labelSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Male", "Female", "Other").forEach { g ->
                                    FilterChip(
                                        selected = gender == g,
                                        onClick = { gender = g },
                                        label = { Text(g, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdmissionTextField(
                            "Mobile Number *", mobile, Modifier.weight(1f), KeyboardType.Phone
                        ) { mobile = it }
                        AdmissionTextField(
                            "WhatsApp Number", whatsapp, Modifier.weight(1f), KeyboardType.Phone
                        ) { whatsapp = it }
                    }
                    Spacer(Modifier.height(8.dp))
                    AdmissionTextField("Email Address", email, keyboardType = KeyboardType.Email) { email = it }
                }

                item {
                    Text("Address & Academic Background", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    AdmissionTextField("Full Address *", address) { address = it }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdmissionTextField("Village / Town", village, Modifier.weight(1f)) { village = it }
                        AdmissionTextField("Post Office", postOffice, Modifier.weight(1f)) { postOffice = it }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdmissionTextField("Police Station", policeStation, Modifier.weight(1f)) { policeStation = it }
                        AdmissionTextField("District", district, Modifier.weight(1f)) { district = it }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdmissionTextField("State", state, Modifier.weight(1f)) { state = it }
                        AdmissionTextField("PIN Code", pinCode, Modifier.weight(1f), KeyboardType.Number) { pinCode = it }
                    }
                    Spacer(Modifier.height(8.dp))
                    AdmissionTextField("Last Educational Qualification", qualification) { qualification = it }
                    Spacer(Modifier.height(8.dp))
                    AdmissionTextField("School / College Name", previousSchool) { previousSchool = it }
                }

                item {
                    Text("Course & Batch Selection", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    ExposedDropdownMenuBox(
                        expanded = courseDropdownExpanded,
                        onExpandedChange = { courseDropdownExpanded = !courseDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCourse?.title ?: "Select Course",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Selected Course *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = courseDropdownExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = courseDropdownExpanded,
                            onDismissRequest = { courseDropdownExpanded = false }
                        ) {
                            courses.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text("${c.title} (${c.duration})") },
                                    onClick = {
                                        selectedCourse = c
                                        courseDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    if (selectedCourse?.id == "d_pharm" || selectedCourse?.id == "b_pharm") {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            color = WarningAmber.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                "Eligibility Notice: D.Pharm / B.Pharm admission strictly depends on meeting applicable PCI, university, board, and institutional eligibility rules.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    ExposedDropdownMenuBox(
                        expanded = batchExpanded,
                        onExpandedChange = { batchExpanded = !batchExpanded }
                    ) {
                        OutlinedTextField(
                            value = batch,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Preferred Batch Timing") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = batchExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = batchExpanded,
                            onDismissRequest = { batchExpanded = false }
                        ) {
                            batchOptions.forEach { b ->
                                DropdownMenuItem(
                                    text = { Text(b) },
                                    onClick = { batch = b; batchExpanded = false }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    AdmissionTextField("Preferred Admission Date (YYYY-MM-DD)", admissionDate) { admissionDate = it }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Additional Notes / Questions") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { termsAccepted = !termsAccepted }
                    ) {
                        Checkbox(checked = termsAccepted, onCheckedChange = { termsAccepted = it })
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "I declare that the above information is accurate and agree to SUCCESS COMPUTER INSTITUTE admission & discipline rules.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (formError != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(formError!!, color = DangerRed, style = MaterialTheme.typography.bodySmall)
                    }

                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val chosen = selectedCourse
                            when {
                                fullName.isBlank() -> formError = "Please enter Student Full Name."
                                fatherName.isBlank() -> formError = "Please enter Father's Name."
                                mobile.trim().length < 10 -> formError = "Please enter a valid 10-digit Mobile Number."
                                chosen == null -> formError = "Please select a Course."
                                !termsAccepted -> formError = "Please accept the admission declaration."
                                else -> {
                                    formError = null
                                    isSubmitting = true
                                    val adm = Admission(
                                        fullName = fullName.trim(),
                                        fatherName = fatherName.trim(),
                                        motherName = motherName.trim(),
                                        dob = dob.trim(),
                                        gender = gender,
                                        mobile = mobile.trim(),
                                        whatsapp = whatsapp.trim().ifBlank { mobile.trim() },
                                        email = email.trim(),
                                        photoUri = photoUri,
                                        address = address.trim(),
                                        village = village.trim(),
                                        postOffice = postOffice.trim(),
                                        policeStation = policeStation.trim(),
                                        district = district.trim(),
                                        state = state.trim(),
                                        pinCode = pinCode.trim(),
                                        qualification = qualification.trim(),
                                        previousSchool = previousSchool.trim(),
                                        courseId = chosen.id,
                                        courseName = chosen.title,
                                        batch = batch,
                                        admissionDate = admissionDate.trim(),
                                        notes = notes.trim()
                                    )
                                    onSubmitAdmission(
                                        adm,
                                        { appNum ->
                                            isSubmitting = false
                                            submittedAppNumber = appNum
                                            lastSubmittedAdmission = adm.copy(applicationNumber = appNum)
                                        },
                                        { err ->
                                            isSubmitting = false
                                            formError = err
                                        }
                                    )
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_admission_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Send, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Submit Admission Form", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else if (tab == 1) {
                item {
                    SectionHeader(
                        title = "Track Admission Status",
                        subtitle = "Enter your Application Number and registered Mobile Number"
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = lookupAppNo,
                        onValueChange = { lookupAppNo = it },
                        label = { Text("Application Number (e.g. SCI-ADM-123456)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = lookupMobile,
                        onValueChange = { lookupMobile = it },
                        label = { Text("Registered Mobile Number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onLookupAdmission(lookupAppNo, lookupMobile) { res ->
                                lookupResult = res
                                lookupSearched = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("track_admission_button")
                    ) {
                        Text("Check Application Status")
                    }
                    if (lookupSearched) {
                        Spacer(Modifier.height(12.dp))
                        val found = lookupResult
                        if (found != null) {
                            AdmissionSummaryCard(found)
                        } else {
                            Card(colors = CardDefaults.cardColors(containerColor = DangerRed.copy(alpha = 0.1f))) {
                                Text(
                                    "No matching application found under your account for that Application Number & Mobile.",
                                    modifier = Modifier.padding(14.dp),
                                    color = DangerRed
                                )
                            }
                        }
                    }
                }
            } else {
                if (myAdmissions.isEmpty()) {
                    item {
                        Card {
                            Text(
                                "You have not submitted any admission applications yet.",
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(myAdmissions, key = { it.id }) { adm ->
                        AdmissionSummaryCard(adm)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdmissionSummaryCard(adm: Admission) {
    val tone = when (adm.status) {
        "APPROVED", "ADMITTED" -> EmeraldSuccess
        "REJECTED" -> DangerRed
        else -> AmberGold
    }
    Card(shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(adm.applicationNumber, fontWeight = FontWeight.Bold)
                StatusBadge(adm.status, tone)
            }
            Text("${adm.fullName} (S/O ${adm.fatherName})", style = MaterialTheme.typography.titleSmall)
            Text("Course: ${adm.courseName} • Batch: ${adm.batch}", style = MaterialTheme.typography.bodySmall)
            Text("Mobile: ${adm.mobile} • District: ${adm.district}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun AdmissionTextField(
    label: String,
    value: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier
    )
}

@Composable
fun FranchiseScreen(
    myFranchises: List<FranchiseApplication>,
    userEmail: String,
    userName: String,
    onSubmitFranchise: (FranchiseApplication, () -> Unit, (String) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var applicantName by remember { mutableStateOf(userName) }
    var fatherName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(userEmail) }
    var address by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var postOffice by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("West Bengal") }
    var pinCode by remember { mutableStateOf("") }
    var qualification by remember { mutableStateOf("") }
    var occupation by remember { mutableStateOf("") }
    var centerName by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var rooms by remember { mutableStateOf("2") }
    var computers by remember { mutableStateOf("5") }
    var infrastructure by remember { mutableStateOf("") }
    var investment by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var agreement by remember { mutableStateOf(false) }

    var isSubmitting by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var submittedSuccess by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavyDeep)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge("PARTNER WITH US", CyanBright)
                    Text(
                        "BUILD YOUR OWN EDUCATIONAL CENTER WITH SUCCESS COMPUTER INSTITUTE",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Launch an authorized Computer Training & Career Center in your locality with complete academic curriculum, exam portal, and certificate verification support.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Franchise Benefits & Requirements", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("• Minimum 300-500 sq. ft. space with 1 theory + 1 practical lab room")
                    Text("• At least 5 working desktop/laptop computers & broadband internet")
                    Text("• Standardized syllabus, MCQ exam support & QR-verified certificates")
                    Text("• Dedicated center portal onboarding & promotional guidance")
                }
            }
        }

        if (myFranchises.isNotEmpty()) {
            item { Text("My Franchise Applications", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(myFranchises, key = { it.id }) { fr ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(fr.proposedCenterName, fontWeight = FontWeight.Bold)
                            StatusBadge(fr.status, if (fr.status == "APPROVED") EmeraldSuccess else CyanDeep)
                        }
                        Text("Location: ${fr.proposedLocation} • Computers: ${fr.computersCount}")
                        if (fr.franchiseId.isNotBlank()) {
                            Text("Assigned Franchise ID: ${fr.franchiseId}", color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                        }
                        if (fr.internalNotes.isNotBlank()) {
                            Text("Admin Note: ${fr.internalNotes}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        item {
            SectionHeader("Franchise Application Form", "Submit your center details for evaluation")
            Spacer(Modifier.height(8.dp))
            if (submittedSuccess) {
                Card(colors = CardDefaults.cardColors(containerColor = EmeraldSuccess.copy(alpha = 0.14f))) {
                    Text(
                        "Franchise application submitted successfully! Our Chairman office will review and contact you.",
                        modifier = Modifier.padding(14.dp),
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
            AdmissionTextField("Applicant Full Name *", applicantName) { applicantName = it }
            Spacer(Modifier.height(8.dp))
            AdmissionTextField("Father's Name", fatherName) { fatherName = it }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdmissionTextField("Mobile Number *", mobile, Modifier.weight(1f), KeyboardType.Phone) { mobile = it }
                AdmissionTextField("WhatsApp Number", whatsapp, Modifier.weight(1f), KeyboardType.Phone) { whatsapp = it }
            }
            Spacer(Modifier.height(8.dp))
            AdmissionTextField("Email Address", email, keyboardType = KeyboardType.Email) { email = it }
            Spacer(Modifier.height(8.dp))
            AdmissionTextField("Full Address", address) { address = it }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdmissionTextField("Village / Town", village, Modifier.weight(1f)) { village = it }
                AdmissionTextField("Post Office", postOffice, Modifier.weight(1f)) { postOffice = it }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdmissionTextField("District", district, Modifier.weight(1f)) { district = it }
                AdmissionTextField("State", state, Modifier.weight(1f)) { state = it }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdmissionTextField("PIN Code", pinCode, Modifier.weight(1f), KeyboardType.Number) { pinCode = it }
                AdmissionTextField("Qualification", qualification, Modifier.weight(1f)) { qualification = it }
            }
            Spacer(Modifier.height(8.dp))
            AdmissionTextField("Current Occupation", occupation) { occupation = it }
            Spacer(Modifier.height(8.dp))
            AdmissionTextField("Proposed Center Name *", centerName) { centerName = it }
            Spacer(Modifier.height(8.dp))
            AdmissionTextField("Proposed Center Location *", location) { location = it }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdmissionTextField("Available Rooms", rooms, Modifier.weight(1f), KeyboardType.Number) { rooms = it }
                AdmissionTextField("Available Computers", computers, Modifier.weight(1f), KeyboardType.Number) { computers = it }
            }
            Spacer(Modifier.height(8.dp))
            AdmissionTextField("Infrastructure / Lab Details", infrastructure) { infrastructure = it }
            Spacer(Modifier.height(8.dp))
            AdmissionTextField("Investment Capacity (INR)", investment) { investment = it }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Why do you want to partner with SUCCESS COMPUTER INSTITUTE?") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { agreement = !agreement }) {
                Checkbox(checked = agreement, onCheckedChange = { agreement = it })
                Spacer(Modifier.width(6.dp))
                Text("I confirm all submitted center details are genuine.", style = MaterialTheme.typography.bodySmall)
            }
            if (errorMsg != null) {
                Text(errorMsg!!, color = DangerRed, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    when {
                        applicantName.isBlank() -> errorMsg = "Applicant name is required."
                        mobile.trim().length < 10 -> errorMsg = "Valid 10-digit mobile is required."
                        centerName.isBlank() || location.isBlank() -> errorMsg = "Center name and location are required."
                        !agreement -> errorMsg = "Please check the confirmation box."
                        else -> {
                            errorMsg = null
                            isSubmitting = true
                            onSubmitFranchise(
                                FranchiseApplication(
                                    applicantName = applicantName.trim(),
                                    fatherName = fatherName.trim(),
                                    mobile = mobile.trim(),
                                    whatsapp = whatsapp.trim().ifBlank { mobile.trim() },
                                    email = email.trim(),
                                    address = address.trim(),
                                    village = village.trim(),
                                    postOffice = postOffice.trim(),
                                    district = district.trim(),
                                    state = state.trim(),
                                    pinCode = pinCode.trim(),
                                    qualification = qualification.trim(),
                                    occupation = occupation.trim(),
                                    proposedCenterName = centerName.trim(),
                                    proposedLocation = location.trim(),
                                    roomsCount = rooms.toIntOrNull() ?: 0,
                                    computersCount = computers.toIntOrNull() ?: 0,
                                    infrastructure = infrastructure.trim(),
                                    investmentCapacity = investment.trim(),
                                    reason = reason.trim()
                                ),
                                {
                                    isSubmitting = false
                                    submittedSuccess = true
                                },
                                { err ->
                                    isSubmitting = false
                                    errorMsg = err
                                }
                            )
                        }
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_franchise_button")
            ) {
                Text(if (isSubmitting) "Submitting..." else "Submit Franchise Application")
            }
        }
    }
}
