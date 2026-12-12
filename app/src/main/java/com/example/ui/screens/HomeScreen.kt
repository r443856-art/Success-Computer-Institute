package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.*
import com.example.data.seed.InstituteDefaults
import com.example.ui.components.InstituteFooter
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.navigation.AppDestination
import com.example.ui.theme.*
import com.example.util.AppLanguage
import com.example.util.AppStrings

@Composable
fun HomeScreen(
    language: AppLanguage,
    settings: InstituteSettings,
    courses: List<Course>,
    scholarships: List<Scholarship>,
    achievements: List<Achievement>,
    notices: List<Notice>,
    gallery: List<GalleryItem>,
    reviews: List<StudentReview>,
    userName: String,
    onNavigate: (AppDestination) -> Unit,
    onSubmitReview: (StudentReview, () -> Unit, (String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var showReviewDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. HERO SECTION
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(NavyDeep, NavyPrimary, Color(0xFF0E3E66))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 800.dp).align(Alignment.Center),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = CyanAccent.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                text = AppStrings.get(language, "admission_open").uppercase(),
                                color = CyanBright,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                text = "Bhagwangola • Murshidabad",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Text(
                        text = AppStrings.get(language, "tagline").uppercase(),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = AppStrings.get(language, "hero_sub"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.86f)
                    )

                    Image(
                        painter = painterResource(id = R.drawable.img_hero_campus_1797069711608),
                        contentDescription = "Success Computer Institute Digital Learning Lab",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(18.dp)),
                        contentScale = ContentScale.Crop
                    )

                    // Hero Highlights chips
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "Professional Computer Training",
                            "Practical Learning",
                            "Career Development",
                            "Experienced Teachers",
                            "Student Support"
                        ).forEach { tag ->
                            Surface(
                                color = Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, tint = CyanBright, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(tag, color = Color.White, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    // 4 Hero Buttons
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onNavigate(AppDestination.OnlineAdmission()) },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("hero_apply_admission"),
                                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = NavyDeep),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(AppStrings.get(language, "apply_admission"), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = { onNavigate(AppDestination.AllCourses("ALL")) },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("hero_explore_courses"),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CyanBright),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(AppStrings.get(language, "explore_courses"), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilledTonalButton(
                                onClick = { onNavigate(AppDestination.StudentPortal) },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("hero_student_portal"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Person, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(AppStrings.get(language, "student_portal"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            FilledTonalButton(
                                onClick = { onNavigate(AppDestination.ContactUs) },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("hero_contact_us"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Phone, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(AppStrings.get(language, "contact_us"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        // 2. WELCOME SECTION
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge("WELCOME", CyanDeep)
                    Text(
                        text = AppStrings.get(language, "welcome_title"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = AppStrings.get(language, "welcome_desc"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = { onNavigate(AppDestination.AboutUs) },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Meet Chairman ${settings.chairmanName} (${settings.chairmanQualification}) & Read Vision →")
                    }
                }
            }
        }

        // 3. QUICK UTILITY LAUNCHPAD (Exams, Verification, Typing, Practice, Materials, Downloads)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader("Digital Learning Tools", "Instant access to institute utilities")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickTile("Online Exams", Icons.Default.Quiz, NavyPrimary) { onNavigate(AppDestination.ExamAndResults) }
                    QuickTile("Verify Certificate", Icons.Default.Verified, SuccessGreen) { onNavigate(AppDestination.CertificateVerify()) }
                    QuickTile("Typing Practice", Icons.Default.Keyboard, CyanDeep) { onNavigate(AppDestination.TypingPractice) }
                    QuickTile("Computer Practice", Icons.Default.Computer, Color(0xFF2563EB)) { onNavigate(AppDestination.ComputerPractice) }
                    QuickTile("Study Materials", Icons.Default.LibraryBooks, Color(0xFF7C3AED)) { onNavigate(AppDestination.StudyMaterials) }
                    QuickTile("Downloads", Icons.Default.Download, WarningAmber) { onNavigate(AppDestination.DownloadCenter) }
                }
            }
        }

        // 4. COURSE CATEGORIES
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = AppStrings.get(language, "course_categories"),
                    subtitle = "${courses.size} Career & Technical Programs",
                    actionLabel = "View All",
                    onActionClick = { onNavigate(AppDestination.AllCourses("ALL")) }
                )
                CategoryCard(
                    title = "Computer Courses",
                    subtitle = "CCA, DCA, ADCA, Tally with GST, Web Design, Programming, AI & Digital Tech (21 Programs)",
                    drawableRes = R.drawable.img_hero_campus_1797069711608,
                    onExplore = { onNavigate(AppDestination.AllCourses("COMPUTER")) }
                )
                CategoryCard(
                    title = "Electrician Training",
                    subtitle = "Domestic wiring, MCB & fuse, series-parallel circuits, multimeter & practical safety lab",
                    drawableRes = R.drawable.img_electrician_lab_1797069712307,
                    onExplore = { onNavigate(AppDestination.ElectricianCourse) }
                )
                CategoryCard(
                    title = "Others & Professional Career Education",
                    subtitle = "Hotel Management, D.Pharm, B.Pharm (PCI/University rules), Class 10 & Class 12",
                    drawableRes = R.drawable.img_career_education_1797069711075,
                    onExplore = { onNavigate(AppDestination.AllCourses("OTHERS")) }
                )
            }
        }

        // 5. WHY CHOOSE US? (10 feature cards)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(AppStrings.get(language, "why_choose_us"), "10 pillars of quality practical education")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InstituteDefaults.whyChooseUsFeatures.forEachIndexed { idx, (title, desc) ->
                        Card(
                            modifier = Modifier.width(220.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge("#${idx + 1}", CyanDeep)
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // 6. ADMISSION OPEN 2027 PROMO
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = NavyPrimary)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatusBadge("ADMISSION OPEN 2027", CyanBright)
                    Text(
                        "Start Your Career Journey Today",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Morning, Afternoon & Evening batches open for CCA, DCA, ADCA, Tally GST, Electrician & Career Courses with Scholarship opportunities.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.84f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onNavigate(AppDestination.OnlineAdmission()) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = NavyDeep),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Apply Online", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/91${settings.whatsapp}"))
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CyanBright),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("WhatsApp Us")
                        }
                    }
                }
            }
        }

        // 7. SCHOLARSHIP HIGHLIGHTS
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = AppStrings.get(language, "scholarship_highlights"),
                    subtitle = "Fee concessions & free admission opportunities",
                    actionLabel = "All Programs",
                    onActionClick = { onNavigate(AppDestination.Scholarship) }
                )
                scholarships.take(2).forEach { sch ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onNavigate(AppDestination.Scholarship) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusBadge(sch.category, SuccessGreen)
                            Text(sch.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(sch.prizeDetails, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
                            Text("Eligibility: ${sch.eligibility}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // 8. STUDENT ACHIEVEMENTS
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = AppStrings.get(language, "student_achievements"),
                    actionLabel = "See All",
                    onActionClick = { onNavigate(AppDestination.Achievements) }
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    achievements.take(4).forEach { ach ->
                        Card(
                            modifier = Modifier.width(250.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.EmojiEvents, null, tint = WarningAmber, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(6.dp))
                                    StatusBadge(ach.badgeLabel.ifBlank { ach.category }, WarningAmber)
                                }
                                Text(ach.studentName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(ach.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        // 9. NOTICE BOARD PREVIEW
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = AppStrings.get(language, "notice_board"),
                    actionLabel = "All Notices",
                    onActionClick = { onNavigate(AppDestination.NoticeBoard) }
                )
                notices.take(3).forEach { notice ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onNavigate(AppDestination.NoticeBoard) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (notice.pinned) CyanAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Campaign, null, tint = MaterialTheme.colorScheme.secondary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusBadge(notice.category, CyanDeep)
                                    if (notice.pinned) StatusBadge("PINNED", WarningAmber)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(notice.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("Published: ${notice.publishDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // 10. GALLERY PREVIEW
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = AppStrings.get(language, "gallery"),
                    actionLabel = "Open Gallery",
                    onActionClick = { onNavigate(AppDestination.Gallery) }
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    gallery.take(4).forEach { item ->
                        Card(
                            modifier = Modifier.width(210.dp).clickable { onNavigate(AppDestination.Gallery) },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column {
                                GalleryImageThumb(item.mediaUrl, Modifier.fillMaxWidth().height(120.dp))
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(item.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(item.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 11. STUDENT REVIEWS
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = AppStrings.get(language, "student_reviews"),
                    subtitle = "Verified testimonials approved by administration",
                    actionLabel = "Write Review",
                    onActionClick = { showReviewDialog = true }
                )
                if (reviews.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.RateReview, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.height(6.dp))
                            Text("Be the first student to submit a verified review!", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = { showReviewDialog = true }) { Text("Submit Student Review") }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        reviews.forEach { rev ->
                            Card(
                                modifier = Modifier.width(260.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row {
                                        repeat(rev.rating.coerceIn(1, 5)) {
                                            Icon(Icons.Default.Star, null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Text("\"${rev.comment}\"", style = MaterialTheme.typography.bodySmall, maxLines = 4, overflow = TextOverflow.Ellipsis)
                                    Text(rev.studentName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(rev.courseName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 12. FRANCHISE BANNER
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0A324D))
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatusBadge("FRANCHISE OPPORTUNITY", CyanBright)
                    Text(
                        text = AppStrings.get(language, "franchise_headline"),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Launch your own computer training center with academic curriculum, digital portal support, examination system, and branding guidance.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Button(
                        onClick = { onNavigate(AppDestination.Franchise) },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = NavyDeep),
                        modifier = Modifier.height(48.dp).testTag("home_franchise_button")
                    ) {
                        Text(AppStrings.get(language, "become_partner"), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // 13. CONTACT CTA & FOOTER
        item {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Ready to Enroll at SUCCESS COMPUTER INSTITUTE?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Visit us at ${settings.address} or call ${settings.phone}.", style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onNavigate(AppDestination.OnlineAdmission()) },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Enroll Now") }
                            OutlinedButton(
                                onClick = { onNavigate(AppDestination.ContactUs) },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Contact Us") }
                        }
                    }
                }
                InstituteFooter(settings = settings, onNavigate = onNavigate)
            }
        }
    }

    if (showReviewDialog) {
        ReviewSubmitDialog(
            defaultName = userName,
            courses = courses,
            onDismiss = { showReviewDialog = false },
            onSubmit = { rev ->
                onSubmitReview(rev, { showReviewDialog = false }, {})
            }
        )
    }
}

@Composable
private fun QuickTile(title: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(126.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier.size(42.dp).clip(CircleShape).background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = color)
            }
            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun CategoryCard(
    title: String,
    subtitle: String,
    drawableRes: Int,
    onExplore: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onExplore),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = title,
                modifier = Modifier.size(86.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                TextButton(onClick = onExplore, contentPadding = PaddingValues(0.dp)) {
                    Text("Explore →", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun GalleryImageThumb(mediaUrl: String, modifier: Modifier = Modifier) {
    val resId = when {
        mediaUrl.contains("img_electrician_lab") -> R.drawable.img_electrician_lab_1797069712307
        mediaUrl.contains("img_career_education") -> R.drawable.img_career_education_1797069711075
        mediaUrl.contains("img_chairman_portrait") -> R.drawable.img_chairman_portrait_1797069710408
        else -> R.drawable.img_hero_campus_1797069711608
    }
    Image(
        painter = painterResource(id = resId),
        contentDescription = "Gallery image",
        modifier = modifier,
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun ReviewSubmitDialog(
    defaultName: String,
    courses: List<Course>,
    onDismiss: () -> Unit,
    onSubmit: (StudentReview) -> Unit
) {
    var name by remember { mutableStateOf(defaultName) }
    var course by remember { mutableStateOf(courses.firstOrNull()?.title ?: "DCA") }
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Submit Student Review") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Student Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = course, onValueChange = { course = it }, label = { Text("Course") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Rating: ", style = MaterialTheme.typography.bodyMedium)
                    (1..5).forEach { star ->
                        IconButton(onClick = { rating = star }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Star, null, tint = if (star <= rating) WarningAmber else Color.Gray)
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Your Review") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) Text(error!!, color = DangerRed, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isBlank() || comment.trim().length < 3) {
                    error = "Please enter your name and review."
                } else {
                    onSubmit(StudentReview(studentName = name, courseName = course, rating = rating, comment = comment, reviewDate = "2026-12-12"))
                }
            }) { Text("Submit") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
