package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.*
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun AboutUsScreen(
    settings: InstituteSettings,
    achievements: List<Achievement>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavyDeep)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatusBadge("INSTITUTE PROFILE", CyanBright)
                    Text(settings.instituteName, style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        "Founded to bridge the digital skill gap in Bhagwangola and Murshidabad, SUCCESS COMPUTER INSTITUTE delivers structured computer training, electrical practical training, and career guidance with transparent student support.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Chairman Profile
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Chairman Profile & Message", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (settings.chairmanPhotoUri.isNotBlank()) {
                            AsyncImage(
                                model = Uri.parse(settings.chairmanPhotoUri),
                                contentDescription = settings.chairmanName,
                                modifier = Modifier.size(84.dp).clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_chairman_portrait_1797069710408),
                                contentDescription = settings.chairmanName,
                                modifier = Modifier.size(84.dp).clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(settings.chairmanName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Qualification: ${settings.chairmanQualification}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
                            Text("${settings.chairmanDesignation}, ${settings.instituteName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Text(settings.chairmanMessage, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            InfoSectionCard("Vision, Mission & Educational Philosophy", listOf(
                "Vision: Empowering youth in rural and semi-urban Bengal with practical technology, digital fluency, and self-reliant vocational skills.",
                "Mission: Provide affordable, lab-intensive training with regular evaluations, verified certification, and lifetime computer practice access.",
                "Teaching Method: 70% practical execution + 30% core conceptual clarity with individual desktop guidance.",
                "Facilities: Modern Computer Lab, Free High-Speed Wi-Fi, Lifetime Practice Card, Electrician Practical Workbench, Online Student Portal."
            ))
        }

        item {
            InfoSectionCard("Institute Milestones & Achievements", achievements.map { "${it.studentName} — ${it.title} (${it.achievementDate})" })
        }
    }
}

@Composable
fun ElectricianCourseScreen(
    course: Course?,
    onApply: () -> Unit,
    onEnquire: (ContactMessage, () -> Unit, (String) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Interested in Electrician Training batch details.") }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Image(
                painter = painterResource(id = R.drawable.img_electrician_lab_1797069712307),
                contentDescription = "Electrician Training Lab",
                modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(18.dp)),
                contentScale = ContentScale.Crop
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusBadge("HANDS-ON TECHNICAL COURSE", WarningAmber)
                Text(course?.title ?: "Professional Electrician Training", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    course?.overview ?: "Complete practical training in domestic electrical wiring, tools, MCB/fuse systems, series & parallel circuits, and safety protocols.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatusBadge("Duration: ${course?.duration ?: "6 Months"}", CyanDeep)
                    StatusBadge("Eligibility: ${course?.eligibility ?: "Class 8/10 Pass"}", NavyPrimary)
                }
                Button(onClick = onApply, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                    Text("Apply Now for Electrician Batch", fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            InfoSectionCard(
                "Practical Training Curriculum",
                course?.modules ?: listOf(
                    "Basic Electrical Knowledge",
                    "Electrical Tools & Multimeter",
                    "Electrical Components",
                    "Domestic Wiring & Switches/Sockets",
                    "Series & Parallel Circuits",
                    "Fuse, MCB & Earthing Safety",
                    "Live Wiring Demonstrations"
                )
            )
        }
        item {
            InfoSectionCard(
                "Career Opportunities",
                course?.careers ?: listOf("Domestic & Commercial Electrician", "Electrical Maintenance Technician", "Self-Employed Wiring Contractor")
            )
        }
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Quick Electrician Course Enquiry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Your Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Question / Batch Preference") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (name.isNotBlank() && mobile.length >= 6) {
                                onEnquire(
                                    ContactMessage(name = name, mobile = mobile, subject = "Electrician Course Enquiry", message = message),
                                    { statusMsg = "Enquiry submitted! We will call you shortly."; name = ""; mobile = "" },
                                    { statusMsg = it }
                                )
                            } else {
                                statusMsg = "Enter valid name and mobile number."
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Send Enquiry") }
                    if (statusMsg != null) Text(statusMsg!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
fun NoticeBoardScreen(notices: List<Notice>, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val categories = remember(notices) { listOf("All") + notices.map { it.category }.distinct() }
    var selectedCat by remember { mutableStateOf("All") }
    val filtered = remember(notices, selectedCat) {
        if (selectedCat == "All") notices else notices.filter { it.category == selectedCat }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Notice Board", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { cat ->
                    FilterChip(selected = selectedCat == cat, onClick = { selectedCat = cat }, label = { Text(cat) })
                }
            }
        }
        items(filtered, key = { it.id }) { n ->
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge(n.category, CyanDeep)
                        if (n.pinned) StatusBadge("PINNED", WarningAmber)
                    }
                    Text(n.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(n.description, style = MaterialTheme.typography.bodyMedium)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Published: ${n.publishDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (n.importantDate.isNotBlank()) {
                            Text("Important Date: ${n.importantDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                    if (n.attachmentLabel.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AttachFile, null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(4.dp))
                            Text(n.attachmentLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GalleryScreen(itemsList: List<GalleryItem>, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val categories = remember(itemsList) { listOf("All") + itemsList.map { it.category }.distinct() }
    var selectedCat by remember { mutableStateOf("All") }
    var previewItem by remember { mutableStateOf<GalleryItem?>(null) }

    val filtered = remember(itemsList, selectedCat) {
        if (selectedCat == "All") itemsList else itemsList.filter { it.category == selectedCat }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Campus Photo & Video Gallery", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { cat ->
                    FilterChip(selected = selectedCat == cat, onClick = { selectedCat = cat }, label = { Text(cat) })
                }
            }
        }
        items(filtered, key = { it.id }) { g ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { previewItem = g },
                shape = RoundedCornerShape(16.dp)
            ) {
                Column {
                    GalleryImageThumb(g.mediaUrl, Modifier.fillMaxWidth().height(180.dp))
                    Column(modifier = Modifier.padding(14.dp)) {
                        StatusBadge(g.category, CyanDeep)
                        Spacer(Modifier.height(4.dp))
                        Text(g.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (g.caption.isNotBlank()) Text(g.caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    previewItem?.let { item ->
        AlertDialog(
            onDismissRequest = { previewItem = null },
            title = { Text(item.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GalleryImageThumb(item.mediaUrl, Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp)))
                    Text(item.caption, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = { TextButton(onClick = { previewItem = null }) { Text("Close") } }
        )
    }
}

@Composable
fun ContactUsScreen(
    settings: InstituteSettings,
    onSendMessage: (ContactMessage, () -> Unit, (String) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = NavyDeep)) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(settings.instituteName, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Address: ${settings.address}", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                    Text("Phone / WhatsApp: ${settings.phone}", style = MaterialTheme.typography.bodyMedium, color = CyanBright)
                    Text("Email: ${settings.email}", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                    Text("Hours: ${settings.officeHours}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.75f))
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${settings.phone}"))) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = NavyDeep),
                            modifier = Modifier.weight(1f)
                        ) { Text("Call Now", fontWeight = FontWeight.Bold) }
                        OutlinedButton(
                            onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/91${settings.whatsapp}"))) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.weight(1f)
                        ) { Text("WhatsApp") }
                        OutlinedButton(
                            onClick = {
                                val geo = Uri.parse("geo:0,0?q=" + Uri.encode(settings.address))
                                context.startActivity(Intent(Intent.ACTION_VIEW, geo))
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.weight(1f)
                        ) { Text("Directions") }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Send Us a Message", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (name.isBlank() || mobile.length < 6 || subject.isBlank() || message.isBlank()) {
                                feedback = "Please fill all required (*) fields."
                            } else {
                                onSendMessage(
                                    ContactMessage(name = name, mobile = mobile, email = email, subject = subject, message = message),
                                    {
                                        feedback = "Message saved! Our team will respond shortly."
                                        name = ""; mobile = ""; email = ""; subject = ""; message = ""
                                    },
                                    { feedback = it }
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) { Text("Send Message", fontWeight = FontWeight.Bold) }
                    if (feedback != null) Text(feedback!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
fun FaqScreen(faqs: List<FaqItem>, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val topics = remember(faqs) { listOf("All") + faqs.map { it.topic }.distinct() }
    var selectedTopic by remember { mutableStateOf("All") }
    var expandedId by remember { mutableStateOf<String?>(null) }

    val filtered = remember(faqs, selectedTopic) {
        if (selectedTopic == "All") faqs else faqs.filter { it.topic == selectedTopic }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Frequently Asked Questions", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                topics.forEach { t ->
                    FilterChip(selected = selectedTopic == t, onClick = { selectedTopic = t }, label = { Text(t) })
                }
            }
        }
        items(filtered, key = { it.id }) { faq ->
            val open = expandedId == faq.id
            Card(
                modifier = Modifier.fillMaxWidth().clickable { expandedId = if (open) null else faq.id },
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            StatusBadge(faq.topic, CyanDeep)
                            Spacer(Modifier.height(4.dp))
                            Text(faq.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Icon(if (open) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null)
                    }
                    if (open) {
                        HorizontalDivider()
                        Text(faq.answer, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsScreen(achievements: List<Achievement>, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Achievements & Student Success Stories", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        items(achievements, key = { it.id }) { a ->
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge(a.category, WarningAmber)
                        if (a.badgeLabel.isNotBlank()) StatusBadge(a.badgeLabel, SuccessGreen)
                    }
                    Text(a.studentName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(a.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                    Text(a.description, style = MaterialTheme.typography.bodyMedium)
                    Text("Date: ${a.achievementDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun DownloadCenterScreen(downloads: List<DownloadItem>, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Download Center", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        items(downloads, key = { it.id }) { item ->
            Card(shape = RoundedCornerShape(16.dp)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PictureAsPdf, null, tint = DangerRed, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        StatusBadge("${item.category} • ${item.fileFormat}", CyanDeep)
                        Spacer(Modifier.height(4.dp))
                        Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = {
                        com.example.util.PrintPdfHelper.printDocument(
                            context = context,
                            jobName = item.title.replace(" ", "_"),
                            title = item.title,
                            subtitle = "Category: ${item.category}",
                            lines = listOf(
                                "Document" to item.title,
                                "Category" to item.category,
                                "Format" to item.fileFormat,
                                "Description" to item.description,
                                "Institute" to "SUCCESS COMPUTER INSTITUTE",
                                "Address" to "Kalukhali Bypass More, Bhagwangola, WB - 742135"
                            )
                        )
                    }) {
                        Icon(Icons.Default.Download, contentDescription = "Download PDF")
                    }
                }
            }
        }
    }
}

@Composable
fun LegalPolicyScreen(
    legalPages: List<LegalPage>,
    selectedSlug: String,
    onSelectSlug: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val page = legalPages.firstOrNull { it.slug == selectedSlug || it.id == selectedSlug } ?: legalPages.firstOrNull()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Legal & Institutional Policies", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                legalPages.forEach { lp ->
                    FilterChip(selected = lp.slug == page?.slug, onClick = { onSelectSlug(lp.slug) }, label = { Text(lp.title) })
                }
            }
        }
        if (page != null) {
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(page.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        HorizontalDivider()
                        Text(page.content, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
