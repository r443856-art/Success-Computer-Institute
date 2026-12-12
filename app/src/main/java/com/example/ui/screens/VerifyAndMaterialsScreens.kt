package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Certificate
import com.example.data.model.StudyMaterial
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.util.PrintPdfHelper
import com.example.util.QrCodeView

@Composable
fun CertificateVerifyScreen(
    prefillCert: String,
    onVerify: (String, (Certificate?, String?) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var query by remember(prefillCert) { mutableStateOf(prefillCert) }
    var isLoading by remember { mutableStateOf(false) }
    var hasSearched by remember { mutableStateOf(false) }
    var foundCert by remember { mutableStateOf<Certificate?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Certificate Verification Portal",
                subtitle = "Verify official certificates issued by SUCCESS COMPUTER INSTITUTE"
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Certificate Number or Student ID") },
                placeholder = { Text("e.g. SCI-CERT-10245 or SCI-1001") },
                leadingIcon = { Icon(Icons.Default.VerifiedUser, null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("verify_cert_input")
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    if (query.isBlank()) {
                        errorMsg = "Please enter a Certificate Number or Student ID."
                    } else {
                        errorMsg = null
                        isLoading = true
                        onVerify(query.trim()) { cert, err ->
                            isLoading = false
                            hasSearched = true
                            foundCert = cert
                            if (err != null) errorMsg = err
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("verify_cert_button")
            ) {
                Text(if (isLoading) "Verifying..." else "Verify Certificate")
            }
            if (errorMsg != null) {
                Spacer(Modifier.height(6.dp))
                Text(errorMsg!!, color = DangerRed, style = MaterialTheme.typography.bodySmall)
            }
        }

        if (hasSearched) {
            item {
                val cert = foundCert
                if (cert == null) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DangerRed.copy(alpha = 0.1f))
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusBadge("NOT FOUND", DangerRed)
                            Text("No matching certificate found in official records.", fontWeight = FontWeight.Bold)
                            Text(
                                "Ensure you entered the exact Certificate Number or Student ID printed on the certificate.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                } else {
                    val isValid = cert.status.equals("VALID", ignoreCase = true)
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = (if (isValid) EmeraldSuccess else DangerRed).copy(alpha = 0.08f)
                        )
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                StatusBadge(
                                    if (isValid) "VERIFIED VALID" else "REVOKED / INVALID",
                                    if (isValid) EmeraldSuccess else DangerRed
                                )
                                Text(cert.certificateNumber, fontWeight = FontWeight.Bold)
                            }
                            Text("Student Name: ${cert.studentName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Student ID: ${cert.studentCode}")
                            Text("Course: ${cert.courseName} (${cert.courseDuration})")
                            Text("Issue Date: ${cert.issueDate}")
                            Text("Exam Grade / Result: ${cert.examResult}")
                            Text("Issuing Authority: SUCCESS COMPUTER INSTITUTE", style = MaterialTheme.typography.labelMedium, color = CyanDeep)
                            HorizontalDivider()
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                QrCodeView(
                                    payload = "SCI|CERT:${cert.certificateNumber}|ID:${cert.studentCode}|NAME:${cert.studentName}|STATUS:${cert.status}",
                                    size = 110.dp
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Official Verification QR", fontWeight = FontWeight.Bold)
                                    Text(
                                        "QR encodes certificate authenticity & student identity.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    OutlinedButton(onClick = {
                                        PrintPdfHelper.printDocument(
                                            context = context,
                                            jobName = "SCI_Cert_Verify_${cert.certificateNumber}",
                                            title = "CERTIFICATE VERIFICATION REPORT",
                                            subtitle = "Status: ${cert.status} • Cert No: ${cert.certificateNumber}",
                                            lines = listOf(
                                                "Certificate Number" to cert.certificateNumber,
                                                "Student ID" to cert.studentCode,
                                                "Student Name" to cert.studentName,
                                                "Course" to cert.courseName,
                                                "Duration" to cert.courseDuration,
                                                "Issue Date" to cert.issueDate,
                                                "Exam Result" to cert.examResult,
                                                "Verification Status" to cert.status
                                            )
                                        )
                                    }) {
                                        Icon(Icons.Default.Print, null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Print Report")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudyMaterialsScreen(
    materials: List<StudyMaterial>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var expandedId by remember { mutableStateOf<String?>(null) }

    val categories = remember(materials) {
        listOf("All") + materials.map { it.category }.distinct().sorted()
    }
    val filtered = remember(materials, search, selectedCategory) {
        materials.filter { m ->
            val catMatch = selectedCategory == "All" || m.category == selectedCategory
            val qMatch = search.isBlank() ||
                m.title.contains(search, ignoreCase = true) ||
                m.courseName.contains(search, ignoreCase = true) ||
                m.subject.contains(search, ignoreCase = true)
            catMatch && qMatch
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        SectionHeader(
            title = "Study Materials & Notes",
            subtitle = "Downloadable PDFs, theory guides, practical notes & syllabus"
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search course notes, Tally, Excel, Electrician...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.id }) { m ->
                val isExpanded = expandedId == m.id
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            StatusBadge("${m.materialType} • ${m.category}", CyanDeep)
                            Text(m.subject, style = MaterialTheme.typography.labelSmall)
                        }
                        Text(m.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Course: ${m.courseName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        Text(m.description, style = MaterialTheme.typography.bodySmall)
                        if (isExpanded && m.contentSummary.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(m.contentSummary, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { expandedId = if (isExpanded) null else m.id }) {
                                Text(if (isExpanded) "Hide Notes" else "Read Notes")
                            }
                            if (m.resourceUrl.isNotBlank()) {
                                Button(onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(m.resourceUrl)))
                                    }
                                }) {
                                    Icon(Icons.Default.OpenInNew, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Open Resource")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
