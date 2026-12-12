package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Course
import com.example.ui.components.StatusBadge
import com.example.ui.navigation.AppDestination
import com.example.ui.theme.*

@Composable
fun AllCoursesScreen(
    courses: List<Course>,
    initialCategory: String,
    onOpenCourse: (Course) -> Unit,
    onApplyCourse: (Course) -> Unit,
    onEnquireCourse: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(courses, selectedCategory, searchQuery) {
        courses.filter { c ->
            val catMatch = when (selectedCategory) {
                "COMPUTER" -> c.category == "COMPUTER"
                "OTHERS" -> c.category == "OTHERS"
                "ELECTRICIAN" -> c.category == "ELECTRICIAN"
                else -> true
            }
            val qMatch = searchQuery.isBlank() ||
                c.title.contains(searchQuery, ignoreCase = true) ||
                c.code.contains(searchQuery, ignoreCase = true) ||
                c.shortDescription.contains(searchQuery, ignoreCase = true)
            catMatch && qMatch
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (selectedCategory == "OTHERS") "Explore More Career Opportunities with Success Computer Institute"
                    else "All Courses & Career Programs",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search courses by name or code (DCA, Tally, D.Pharm...)") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("courses_search_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "ALL" to "All Courses (${courses.size})",
                        "COMPUTER" to "Computer Courses (${courses.count { it.category == "COMPUTER" }})",
                        "OTHERS" to "Others Courses (${courses.count { it.category == "OTHERS" }})",
                        "ELECTRICIAN" to "Electrician"
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = selectedCategory == key,
                            onClick = { selectedCategory = key },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.height(8.dp))
                        Text("No matching courses found for \"$searchQuery\"", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { course ->
                CourseCard(
                    course = course,
                    onViewDetails = { onOpenCourse(course) },
                    onApply = { onApplyCourse(course) },
                    onEnquire = onEnquireCourse
                )
            }
        }
    }
}

@Composable
private fun CourseCard(
    course: Course,
    onViewDetails: () -> Unit,
    onApply: () -> Unit,
    onEnquire: () -> Unit
) {
    val thumbRes = when (course.category) {
        "ELECTRICIAN" -> R.drawable.img_electrician_lab_1797069712307
        "OTHERS" -> R.drawable.img_career_education_1797069711075
        else -> R.drawable.img_hero_campus_1797069711608
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onViewDetails),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Image(
                painter = painterResource(id = thumbRes),
                contentDescription = course.title,
                modifier = Modifier.fillMaxWidth().height(130.dp),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = when (course.category) {
                            "OTHERS" -> "Career / Others"
                            "ELECTRICIAN" -> "Electrician"
                            else -> "Computer"
                        },
                        tone = CyanDeep
                    )
                    Text(
                        text = "₹${course.fee}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen
                    )
                }
                Text(course.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(course.shortDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(4.dp))
                        Text(course.duration, style = MaterialTheme.typography.labelSmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.School, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(4.dp))
                        Text(course.eligibility, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onViewDetails,
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) { Text("View Details", maxLines = 1) }
                    Button(
                        onClick = onApply,
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) { Text("Apply Now", maxLines = 1) }
                }
                TextButton(onClick = onEnquire, modifier = Modifier.align(Alignment.End), contentPadding = PaddingValues(0.dp)) {
                    Text("Enquire Now →")
                }
            }
        }
    }
}

@Composable
fun CourseDetailScreen(
    course: Course?,
    onApply: (Course) -> Unit,
    onEnquire: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    if (course == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Course not found", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Button(onClick = onBack) { Text("Back to Courses") }
            }
        }
        return
    }

    val isPharmacy = course.code.contains("PHARM", ignoreCase = true) || course.title.contains("Pharm", ignoreCase = true)
    val thumbRes = when (course.category) {
        "ELECTRICIAN" -> R.drawable.img_electrician_lab_1797069712307
        "OTHERS" -> R.drawable.img_career_education_1797069711075
        else -> R.drawable.img_hero_campus_1797069711608
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Image(
                painter = painterResource(id = thumbRes),
                contentDescription = course.title,
                modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(18.dp)),
                contentScale = ContentScale.Crop
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge(course.code, NavyPrimary)
                    StatusBadge(course.duration, CyanDeep)
                    StatusBadge("Fee: ₹${course.fee}", SuccessGreen)
                }
                Text(course.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(course.overview.ifBlank { course.shortDescription }, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (isPharmacy) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = WarningContainer),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.Warning, null, tint = Color(0xFF92400E))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Eligibility Notice: Admission and eligibility for ${course.title} strictly depend on applicable PCI (Pharmacy Council of India), university, board, and institutional admission rules. SUCCESS COMPUTER INSTITUTE does not promise admission to candidates who do not meet mandatory eligibility criteria.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF78350F),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
        item {
            InfoSectionCard("Eligibility & Admission Details", listOf(
                "Eligibility: ${course.eligibility}",
                "Duration: ${course.duration}",
                "Course Fee: ₹${course.fee} (Installment options available)",
                "Certificate: ${course.certificateInfo.ifBlank { "Verified Certificate upon successful completion" }}"
            ))
        }
        if (course.modules.isNotEmpty()) {
            item { InfoSectionCard("Subjects / Modules", course.modules) }
        }
        if (course.outcomes.isNotEmpty()) {
            item { InfoSectionCard("Learning Outcomes", course.outcomes) }
        }
        if (course.careers.isNotEmpty()) {
            item { InfoSectionCard("Career Opportunities", course.careers) }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onApply(course) },
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text("Apply Now", fontWeight = FontWeight.Bold) }
                OutlinedButton(
                    onClick = onEnquire,
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text("Enquire Now") }
            }
        }
    }
}

@Composable
fun InfoSectionCard(title: String, bullets: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            bullets.forEach { line ->
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(line, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
