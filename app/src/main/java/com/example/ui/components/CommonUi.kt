package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.InstituteSettings
import com.example.ui.navigation.AppDestination
import com.example.ui.theme.*
import com.example.util.AppLanguage
import com.example.util.AppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstituteTopBar(
    title: String,
    canNavigateBack: Boolean,
    onNavigateBack: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    unreadCount: Int,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    logoUri: String
) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(CyanAccent.copy(alpha = 0.2f))
                ) {
                    if (logoUri.isNotBlank()) {
                        AsyncImage(
                            model = Uri.parse(logoUri),
                            contentDescription = "Institute Logo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.ic_institute_mark_1797069711133),
                            contentDescription = "Institute Logo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "SUCCESS COMPUTER INSTITUTE",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("nav_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            } else {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier.testTag("nav_drawer_button")
                ) {
                    Icon(Icons.Default.Menu, contentDescription = "Open Menu")
                }
            }
        },
        actions = {
            TextButton(
                onClick = onToggleLanguage,
                modifier = Modifier.testTag("language_toggle_button"),
                contentPadding = PaddingValues(horizontal = 6.dp)
            ) {
                Text(
                    text = if (language == AppLanguage.EN) "বাংলা" else "EN",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = CyanAccent
                )
            }
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("theme_toggle_button")
            ) {
                Icon(
                    imageVector = if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = "Toggle Theme"
                )
            }
            IconButton(
                onClick = onOpenSearch,
                modifier = Modifier.testTag("global_search_button")
            ) {
                Icon(Icons.Default.Search, contentDescription = "Search")
            }
            IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier.testTag("notifications_button")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadCount > 0) {
                            Badge(containerColor = DangerRed) {
                                Text(unreadCount.coerceAtMost(99).toString(), color = Color.White)
                            }
                        }
                    }
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = NavyDeep,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White
        )
    )
}

@Composable
fun InstituteNavigationBar(
    current: AppDestination,
    language: AppLanguage,
    onNavigate: (AppDestination) -> Unit
) {
    NavigationBar(
        windowInsets = WindowInsets.navigationBars,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp
    ) {
        val items = listOf(
            Triple(AppDestination.Home, Icons.Default.Home, AppStrings.get(language, "home")),
            Triple(AppDestination.AllCourses("ALL"), Icons.Default.School, "Courses"),
            Triple(AppDestination.ExamAndResults, Icons.Default.Assignment, "Exams"),
            Triple(AppDestination.StudentPortal, Icons.Default.Person, "Portal"),
            Triple(AppDestination.OnlineAdmission(), Icons.Default.HowToReg, "Admission")
        )
        items.forEach { (dest, icon, label) ->
            val selected = current::class == dest::class
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(dest) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("bottom_nav_${dest.route.substringBefore("/")}")
            )
        }
    }
}

@Composable
fun InstituteDrawerContent(
    current: AppDestination,
    language: AppLanguage,
    isAdmin: Boolean,
    isStaff: Boolean,
    userEmail: String,
    userName: String,
    onNavigate: (AppDestination) -> Unit,
    onSignOut: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(310.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(NavyDeep, NavyPrimary)))
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_institute_mark_1797069711133),
                    contentDescription = "Logo",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "SUCCESS COMPUTER INSTITUTE",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        userName.ifBlank { userEmail },
                        style = MaterialTheme.typography.bodySmall,
                        color = CyanBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp, horizontal = 10.dp)
        ) {
            DrawerSectionLabel("Main Navigation")
            DrawerNavItem(AppStrings.get(language, "home"), Icons.Default.Home, current is AppDestination.Home) { onNavigate(AppDestination.Home) }
            DrawerNavItem(AppStrings.get(language, "about_us"), Icons.Default.Info, current is AppDestination.AboutUs) { onNavigate(AppDestination.AboutUs) }
            DrawerNavItem(AppStrings.get(language, "all_courses"), Icons.Default.MenuBook, current is AppDestination.AllCourses) { onNavigate(AppDestination.AllCourses("ALL")) }
            DrawerNavItem(AppStrings.get(language, "electrician_course"), Icons.Default.ElectricalServices, current is AppDestination.ElectricianCourse) { onNavigate(AppDestination.ElectricianCourse) }
            DrawerNavItem(AppStrings.get(language, "online_admission"), Icons.Default.AppRegistration, current is AppDestination.OnlineAdmission) { onNavigate(AppDestination.OnlineAdmission()) }
            DrawerNavItem(AppStrings.get(language, "scholarship"), Icons.Default.WorkspacePremium, current is AppDestination.Scholarship) { onNavigate(AppDestination.Scholarship) }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            DrawerSectionLabel("Academics & Verification")
            DrawerNavItem(AppStrings.get(language, "exam_results"), Icons.Default.Quiz, current is AppDestination.ExamAndResults) { onNavigate(AppDestination.ExamAndResults) }
            DrawerNavItem(AppStrings.get(language, "certificate_verify"), Icons.Default.Verified, current is AppDestination.CertificateVerify) { onNavigate(AppDestination.CertificateVerify()) }
            DrawerNavItem(AppStrings.get(language, "typing_practice"), Icons.Default.Keyboard, current is AppDestination.TypingPractice) { onNavigate(AppDestination.TypingPractice) }
            DrawerNavItem(AppStrings.get(language, "study_materials"), Icons.Default.LibraryBooks, current is AppDestination.StudyMaterials) { onNavigate(AppDestination.StudyMaterials) }
            DrawerNavItem(AppStrings.get(language, "computer_practice"), Icons.Default.Computer, current is AppDestination.ComputerPractice) { onNavigate(AppDestination.ComputerPractice) }
            DrawerNavItem(AppStrings.get(language, "downloads"), Icons.Default.Download, current is AppDestination.DownloadCenter) { onNavigate(AppDestination.DownloadCenter) }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            DrawerSectionLabel("Campus & Updates")
            DrawerNavItem(AppStrings.get(language, "notice_board"), Icons.Default.Campaign, current is AppDestination.NoticeBoard) { onNavigate(AppDestination.NoticeBoard) }
            DrawerNavItem(AppStrings.get(language, "gallery"), Icons.Default.PhotoLibrary, current is AppDestination.Gallery) { onNavigate(AppDestination.Gallery) }
            DrawerNavItem(AppStrings.get(language, "achievements"), Icons.Default.EmojiEvents, current is AppDestination.Achievements) { onNavigate(AppDestination.Achievements) }
            DrawerNavItem(AppStrings.get(language, "franchise"), Icons.Default.BusinessCenter, current is AppDestination.Franchise) { onNavigate(AppDestination.Franchise) }
            DrawerNavItem(AppStrings.get(language, "faq"), Icons.Default.HelpOutline, current is AppDestination.Faq) { onNavigate(AppDestination.Faq) }
            DrawerNavItem(AppStrings.get(language, "contact_us"), Icons.Default.ContactPhone, current is AppDestination.ContactUs) { onNavigate(AppDestination.ContactUs) }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            DrawerSectionLabel("Portals")
            DrawerNavItem("Student Portal", Icons.Default.AccountCircle, current is AppDestination.StudentPortal) { onNavigate(AppDestination.StudentPortal) }
            if (isAdmin || isStaff) {
                DrawerNavItem(
                    label = if (isAdmin) "Admin Dashboard" else "Teacher Academic Panel",
                    icon = Icons.Default.AdminPanelSettings,
                    selected = current is AppDestination.AdminDashboard
                ) { onNavigate(AppDestination.AdminDashboard) }
            }
            Spacer(Modifier.height(8.dp))
            NavigationDrawerItem(
                label = { Text("Sign Out", color = DangerRed, fontWeight = FontWeight.SemiBold) },
                selected = false,
                onClick = onSignOut,
                icon = { Icon(Icons.Default.Logout, null, tint = DangerRed) },
                modifier = Modifier.testTag("drawer_sign_out")
            )
            Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars))
        }
    }
}

@Composable
private fun DrawerSectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
    )
}

@Composable
private fun DrawerNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = label) },
        modifier = Modifier.height(48.dp)
    )
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(actionLabel, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun StatusBadge(text: String, tone: Color = CyanDeep) {
    Surface(
        color = tone.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50.dp)
    ) {
        Text(
            text = text,
            color = tone,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun InstituteFooter(
    settings: InstituteSettings,
    onNavigate: (AppDestination) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavyDeep)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = settings.instituteName,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Practical computer education, electrician training, career-oriented learning, and digital student management in Bhagwangola, Murshidabad.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.78f)
        )
        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("QUICK LINKS", style = MaterialTheme.typography.labelSmall, color = CyanBright)
                FooterLink("Home") { onNavigate(AppDestination.Home) }
                FooterLink("About Us") { onNavigate(AppDestination.AboutUs) }
                FooterLink("All Courses") { onNavigate(AppDestination.AllCourses("ALL")) }
                FooterLink("Online Admission") { onNavigate(AppDestination.OnlineAdmission()) }
                FooterLink("Scholarship") { onNavigate(AppDestination.Scholarship) }
                FooterLink("Notice Board") { onNavigate(AppDestination.NoticeBoard) }
                FooterLink("Exam & Results") { onNavigate(AppDestination.ExamAndResults) }
                FooterLink("Certificate Verification") { onNavigate(AppDestination.CertificateVerify()) }
                FooterLink("Franchise") { onNavigate(AppDestination.Franchise) }
                FooterLink("Contact Us") { onNavigate(AppDestination.ContactUs) }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("COURSES & LEGAL", style = MaterialTheme.typography.labelSmall, color = CyanBright)
                FooterLink("Computer Courses") { onNavigate(AppDestination.AllCourses("COMPUTER")) }
                FooterLink("Others Courses") { onNavigate(AppDestination.AllCourses("OTHERS")) }
                FooterLink("Electrician Course") { onNavigate(AppDestination.ElectricianCourse) }
                FooterLink("Hotel Management") { onNavigate(AppDestination.CourseDetail("hotel_management")) }
                FooterLink("D.Pharm / B.Pharm") { onNavigate(AppDestination.CourseDetail("d_pharm")) }
                FooterLink("Privacy Policy") { onNavigate(AppDestination.LegalPolicy("privacy")) }
                FooterLink("Terms & Conditions") { onNavigate(AppDestination.LegalPolicy("terms")) }
                FooterLink("Admission Policy") { onNavigate(AppDestination.LegalPolicy("admission_policy")) }
                FooterLink("Refund Policy") { onNavigate(AppDestination.LegalPolicy("refund_policy")) }
                FooterLink("Data Protection") { onNavigate(AppDestination.LegalPolicy("data_protection")) }
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
        Text(
            text = "Phone / WhatsApp: ${settings.phone} • Email: ${settings.email}\n${settings.address}",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.78f)
        )
        Text(
            text = "© 2027 SUCCESS COMPUTER INSTITUTE. All Rights Reserved.",
            style = MaterialTheme.typography.labelSmall,
            color = CyanAccent
        )
    }
}

@Composable
private fun FooterLink(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = Color.White.copy(alpha = 0.86f),
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
    )
}
