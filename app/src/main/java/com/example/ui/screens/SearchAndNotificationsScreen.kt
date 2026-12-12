package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.navigation.AppDestination
import com.example.ui.theme.*

@Composable
fun GlobalSearchScreen(
    courses: List<Course>,
    notices: List<Notice>,
    studyMaterials: List<StudyMaterial>,
    faqs: List<FaqItem>,
    downloads: List<DownloadItem>,
    achievements: List<Achievement>,
    onNavigate: (AppDestination) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var query by remember { mutableStateOf("") }
    val q = query.trim()

    val matchedCourses = remember(courses, q) {
        if (q.isEmpty()) courses.take(6) else courses.filter {
            it.title.contains(q, true) || it.shortDescription.contains(q, true) || it.code.contains(q, true)
        }
    }
    val matchedNotices = remember(notices, q) {
        if (q.isEmpty()) emptyList() else notices.filter { it.title.contains(q, true) || it.description.contains(q, true) }
    }
    val matchedMaterials = remember(studyMaterials, q) {
        if (q.isEmpty()) emptyList() else studyMaterials.filter { it.title.contains(q, true) || it.subject.contains(q, true) }
    }
    val matchedFaqs = remember(faqs, q) {
        if (q.isEmpty()) emptyList() else faqs.filter { it.question.contains(q, true) || it.answer.contains(q, true) }
    }
    val matchedDownloads = remember(downloads, q) {
        if (q.isEmpty()) emptyList() else downloads.filter { it.title.contains(q, true) || it.category.contains(q, true) }
    }
    val matchedAchievements = remember(achievements, q) {
        if (q.isEmpty()) emptyList() else achievements.filter { it.title.contains(q, true) || it.studentName.contains(q, true) }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search courses, notices, notes, FAQs, downloads...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("global_search_input")
        )
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (matchedCourses.isNotEmpty()) {
                item { Text("Courses (${matchedCourses.size})", fontWeight = FontWeight.Bold, color = CyanDeep) }
                items(matchedCourses, key = { "c_${it.id}" }) { c ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().clickable { onNavigate(AppDestination.CourseDetail(c.id)) }
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(c.title, fontWeight = FontWeight.Bold)
                            Text("${c.category} • ${c.duration}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            if (matchedNotices.isNotEmpty()) {
                item { Text("Notices (${matchedNotices.size})", fontWeight = FontWeight.Bold, color = CyanDeep) }
                items(matchedNotices, key = { "n_${it.id}" }) { n ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().clickable { onNavigate(AppDestination.NoticeBoard) }
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(n.title, fontWeight = FontWeight.Bold)
                            Text(n.publishDate, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            if (matchedMaterials.isNotEmpty()) {
                item { Text("Study Materials (${matchedMaterials.size})", fontWeight = FontWeight.Bold, color = CyanDeep) }
                items(matchedMaterials, key = { "m_${it.id}" }) { m ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().clickable { onNavigate(AppDestination.StudyMaterials) }
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(m.title, fontWeight = FontWeight.Bold)
                            Text(m.courseName, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            if (matchedFaqs.isNotEmpty()) {
                item { Text("FAQs (${matchedFaqs.size})", fontWeight = FontWeight.Bold, color = CyanDeep) }
                items(matchedFaqs, key = { "f_${it.id}" }) { f ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().clickable { onNavigate(AppDestination.Faq) }
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(f.question, fontWeight = FontWeight.Bold)
                            Text(f.answer, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            if (matchedDownloads.isNotEmpty()) {
                item { Text("Downloads (${matchedDownloads.size})", fontWeight = FontWeight.Bold, color = CyanDeep) }
                items(matchedDownloads, key = { "d_${it.id}" }) { d ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().clickable { onNavigate(AppDestination.DownloadCenter) }
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(d.title, fontWeight = FontWeight.Bold)
                            Text(d.category, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            if (matchedAchievements.isNotEmpty()) {
                item { Text("Achievements (${matchedAchievements.size})", fontWeight = FontWeight.Bold, color = CyanDeep) }
                items(matchedAchievements, key = { "a_${it.id}" }) { a ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().clickable { onNavigate(AppDestination.Achievements) }
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(a.title, fontWeight = FontWeight.Bold)
                            Text(a.studentName, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<NotificationItem>,
    onMarkRead: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionHeader("Notifications Center", "Admissions, Exam dates, Results, Fees & Notices") }
        if (notifications.isEmpty()) {
            item {
                Card { Text("You're all caught up! No new notifications.", modifier = Modifier.padding(18.dp)) }
            }
        } else {
            items(notifications, key = { it.id }) { n ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(
                        Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusBadge(n.category.ifBlank { "Update" }, CyanDeep)
                                if (!n.readFlag) StatusBadge("NEW", AmberGold)
                            }
                            Text(n.title, fontWeight = FontWeight.Bold)
                            Text(n.message, style = MaterialTheme.typography.bodySmall)
                        }
                        if (!n.readFlag) {
                            TextButton(onClick = { onMarkRead(n.id) }) { Text("Read") }
                        }
                    }
                }
            }
        }
    }
}
