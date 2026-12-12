package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.util.PrintPdfHelper
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun ExamAndResultsScreen(
    exams: List<Exam>,
    myAttempts: List<ExamAttempt>,
    myResults: List<ResultRecord>,
    onStartExam: (Exam, Int) -> Unit,
    onSearchResults: (String, String, String, (List<ResultRecord>, String?) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Exams, 1=Result Search, 2=My Attempts
    var customCountText by remember { mutableStateOf("35") }
    var chosenCountPreset by remember { mutableIntStateOf(25) }

    // Result search state
    var queryStudentCode by remember { mutableStateOf("") }
    var queryRoll by remember { mutableStateOf("") }
    var queryExamId by remember { mutableStateOf("") }
    var searchedResults by remember { mutableStateOf<List<ResultRecord>>(emptyList()) }
    var hasSearched by remember { mutableStateOf(false) }
    var searchErr by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Online Exams") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Result Portal") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("My Attempts") })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selectedTab == 0) {
                item {
                    SectionHeader(
                        title = "Online Examination Portal",
                        subtitle = "Choose 25, 50, 100 or custom MCQ sets with live timer & instant grading"
                    )
                    Spacer(Modifier.height(8.dp))
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Question Count Mode", fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(25, 50, 100, -1).forEach { count ->
                                    FilterChip(
                                        selected = chosenCountPreset == count,
                                        onClick = { chosenCountPreset = count },
                                        label = { Text(if (count == -1) "Custom" else "$count Qs") }
                                    )
                                }
                            }
                            if (chosenCountPreset == -1) {
                                OutlinedTextField(
                                    value = customCountText,
                                    onValueChange = { customCountText = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Custom Questions (5 - 150)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                items(exams, key = { it.id }) { exam ->
                    val effectiveCount = when (chosenCountPreset) {
                        -1 -> (customCountText.toIntOrNull() ?: exam.questionCount).coerceIn(5, 150)
                        else -> chosenCountPreset
                    }
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                StatusBadge(exam.examType, CyanDeep)
                                Text("${exam.durationMinutes} min • Neg: -${exam.negativeMarks}", style = MaterialTheme.typography.labelSmall)
                            }
                            Text(exam.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${exam.courseName} • Subject: ${exam.subject}", style = MaterialTheme.typography.bodySmall)
                            Text("Pass Marks: ${exam.passingMarks}/${exam.totalMarks} • Active Set: $effectiveCount Questions", style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = { onStartExam(exam, effectiveCount) },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_exam_${exam.id}")
                            ) {
                                Icon(Icons.Default.PlayArrow, null)
                                Spacer(Modifier.width(6.dp))
                                Text("Start Exam ($effectiveCount Qs)")
                            }
                        }
                    }
                }
            } else if (selectedTab == 1) {
                item {
                    SectionHeader(
                        title = "Published Result & Marksheet Portal",
                        subtitle = "Search published results by Student ID, Roll Number, or Exam ID"
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = queryStudentCode,
                        onValueChange = { queryStudentCode = it },
                        label = { Text("Student ID (e.g. SCI-1001)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = queryRoll, onValueChange = { queryRoll = it },
                            label = { Text("Roll Number") }, singleLine = true, modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = queryExamId, onValueChange = { queryExamId = it },
                            label = { Text("Exam ID (optional)") }, singleLine = true, modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onSearchResults(queryStudentCode, queryRoll, queryExamId) { list, err ->
                                searchedResults = list
                                searchErr = err
                                hasSearched = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("search_results_button")
                    ) {
                        Icon(Icons.Default.Search, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Search Published Results")
                    }
                }

                if (searchErr != null) {
                    item { Text(searchErr!!, color = DangerRed) }
                }

                val displayResults = if (hasSearched) searchedResults else myResults.filter { it.published }
                if (hasSearched && displayResults.isEmpty()) {
                    item {
                        Card { Text("No published marksheet found for those credentials.", modifier = Modifier.padding(16.dp)) }
                    }
                }
                items(displayResults, key = { it.id }) { res ->
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(res.examName, fontWeight = FontWeight.Bold)
                                StatusBadge(if (res.passed) "PASSED (${res.grade})" else "FAILED", if (res.passed) EmeraldSuccess else DangerRed)
                            }
                            Text("Student: ${res.studentName} • ID: ${res.studentCode} • Roll: ${res.rollNumber}")
                            Text("Course: ${res.courseName} • Subject: ${res.subject}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "Score: ${res.obtainedMarks}/${res.totalMarks} (${String.format(Locale.US, "%.1f", res.percentage)}%)",
                                style = MaterialTheme.typography.titleSmall,
                                color = NavyPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Exam Date: ${res.examDate} • Published: ${res.publishedDate}", style = MaterialTheme.typography.labelSmall)
                            OutlinedButton(
                                onClick = {
                                    PrintPdfHelper.printDocument(
                                        context = context,
                                        jobName = "SCI_Marksheet_${res.studentCode}",
                                        title = "OFFICIAL EXAM MARKSHEET",
                                        subtitle = "Student ID: ${res.studentCode} • Roll: ${res.rollNumber}",
                                        lines = listOf(
                                            "Student Name" to res.studentName,
                                            "Course Name" to res.courseName,
                                            "Exam Name" to res.examName,
                                            "Subject" to res.subject,
                                            "Total / Obtained Marks" to "${res.obtainedMarks} / ${res.totalMarks}",
                                            "Percentage" to "${String.format(Locale.US, "%.1f", res.percentage)}%",
                                            "Grade" to res.grade,
                                            "Result Status" to if (res.passed) "PASSED" else "FAILED",
                                            "Exam Date" to res.examDate
                                        )
                                    )
                                }
                            ) {
                                Icon(Icons.Default.Print, null)
                                Spacer(Modifier.width(6.dp))
                                Text("Print / Download Marksheet")
                            }
                        }
                    }
                }
            } else {
                if (myAttempts.isEmpty()) {
                    item { Card { Text("No online exam attempts recorded yet.", Modifier.padding(18.dp)) } }
                } else {
                    items(myAttempts, key = { it.id }) { att ->
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(att.examTitle, fontWeight = FontWeight.Bold)
                                    StatusBadge(if (att.passed) "PASS (${att.grade})" else "FAIL", if (att.passed) EmeraldSuccess else DangerRed)
                                }
                                Text("Correct: ${att.correctCount} | Wrong: ${att.wrongCount} | Skipped: ${att.unansweredCount}")
                                Text("Marks: ${att.obtainedMarks}/${att.totalMarks} (${String.format(Locale.US, "%.1f", att.percentage)}%)")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExamPlayerScreen(
    exam: Exam,
    questions: List<ExamQuestion>,
    studentName: String,
    studentCode: String,
    onSubmitAttempt: (ExamAttempt, () -> Unit) -> Unit,
    onExit: () -> Unit
) {
    BackHandler(onBack = onExit)
    var currentIndex by remember { mutableIntStateOf(0) }
    val answers = remember(questions) { mutableStateMapOf<Int, Int>() }
    val markedForReview = remember(questions) { mutableStateMapOf<Int, Boolean>() }
    var remainingSeconds by remember(exam) { mutableIntStateOf((exam.durationMinutes.coerceAtLeast(1)) * 60) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var resultSummary by remember { mutableStateOf<ExamAttempt?>(null) }
    var showPalette by remember { mutableStateOf(false) }

    fun finishExam() {
        if (resultSummary != null) return
        var correct = 0
        var wrong = 0
        var unanswered = 0
        var obtained = 0.0
        var total = 0.0
        questions.forEachIndexed { idx, q ->
            total += q.marks.toDouble()
            val picked = answers[idx]
            when {
                picked == null -> unanswered++
                picked == q.correctIndex -> {
                    correct++
                    obtained += q.marks.toDouble()
                }
                else -> {
                    wrong++
                    obtained -= exam.negativeMarks
                }
            }
        }
        val finalObtained = obtained.coerceAtLeast(0.0)
        val pct = if (total > 0) (finalObtained / total) * 100.0 else 0.0
        val grade = when {
            pct >= 85 -> "A+"
            pct >= 70 -> "A"
            pct >= 55 -> "B"
            pct >= 40 -> "C"
            else -> "F"
        }
        val attempt = ExamAttempt(
            studentCode = studentCode,
            studentName = studentName,
            examId = exam.id,
            examTitle = exam.title,
            courseName = exam.courseName,
            subject = exam.subject,
            totalQuestions = questions.size,
            correctCount = correct,
            wrongCount = wrong,
            unansweredCount = unanswered,
            totalMarks = total,
            obtainedMarks = finalObtained,
            percentage = pct,
            grade = grade,
            passed = pct >= 40.0
        )
        resultSummary = attempt
        onSubmitAttempt(attempt) {}
    }

    LaunchedEffect(exam.id, resultSummary) {
        if (resultSummary == null) {
            while (remainingSeconds > 0 && resultSummary == null) {
                delay(1000L)
                remainingSeconds--
            }
            if (remainingSeconds == 0 && resultSummary == null) {
                finishExam()
            }
        }
    }

    val summary = resultSummary
    if (summary != null) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (summary.passed) EmeraldSuccess.copy(alpha = 0.12f) else DangerRed.copy(alpha = 0.12f)
                )
            ) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge(if (summary.passed) "PASSED • GRADE ${summary.grade}" else "NEEDS IMPROVEMENT", if (summary.passed) EmeraldSuccess else DangerRed)
                    Text(summary.examTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Candidate: ${summary.studentName}")
                    HorizontalDivider()
                    Text("Total Questions: ${summary.totalQuestions}")
                    Text("Correct Answers: ${summary.correctCount}", color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                    Text("Wrong Answers: ${summary.wrongCount}", color = DangerRed)
                    Text("Unanswered: ${summary.unansweredCount}")
                    Text(
                        "Obtained Marks: ${summary.obtainedMarks} / ${summary.totalMarks} (${String.format(Locale.US, "%.1f", summary.percentage)}%)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Button(onClick = onExit, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text("Back to Exam Portal")
            }
        }
        return
    }

    val question = questions.getOrNull(currentIndex) ?: return
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Timer & Progress bar
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Q ${currentIndex + 1} of ${questions.size}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { showPalette = !showPalette }) {
                    Text(if (showPalette) "Hide Grid" else "Palette")
                }
                Surface(
                    color = if (remainingSeconds < 120) DangerRed.copy(alpha = 0.15f) else CyanAccent.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        String.format(Locale.US, "%02d:%02d", mins, secs),
                        fontWeight = FontWeight.Bold,
                        color = if (remainingSeconds < 120) DangerRed else CyanDeep,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { (currentIndex + 1f) / questions.size.coerceAtLeast(1) },
            modifier = Modifier.fillMaxWidth()
        )

        if (showPalette) {
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.heightIn(max = 170.dp)) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(42.dp),
                    contentPadding = PaddingValues(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(questions) { idx, _ ->
                        val bg = when {
                            idx == currentIndex -> CyanDeep
                            markedForReview[idx] == true -> AmberGold
                            answers.containsKey(idx) -> EmeraldSuccess
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val fg = if (idx == currentIndex || answers.containsKey(idx) || markedForReview[idx] == true) Color.White else MaterialTheme.colorScheme.onSurface
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(bg)
                                .clickable { currentIndex = idx; showPalette = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${idx + 1}", color = fg, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.weight(1f)) {
            Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(question.questionText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                question.options.forEachIndexed { optIdx, optText ->
                    val selected = answers[currentIndex] == optIdx
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) CyanAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) CyanDeep else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { answers[currentIndex] = optIdx }
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selected, onClick = { answers[currentIndex] = optIdx })
                            Spacer(Modifier.width(8.dp))
                            Text(optText, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    OutlinedButton(onClick = {
                        markedForReview[currentIndex] = !(markedForReview[currentIndex] ?: false)
                    }) {
                        Icon(Icons.Default.Bookmark, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (markedForReview[currentIndex] == true) "Marked" else "Review")
                    }
                    TextButton(onClick = { answers.remove(currentIndex) }) {
                        Text("Clear")
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { if (currentIndex > 0) currentIndex-- },
                enabled = currentIndex > 0,
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("Previous") }
            if (currentIndex < questions.lastIndex) {
                Button(
                    onClick = { currentIndex++ },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Next") }
            } else {
                Button(
                    onClick = { showConfirmDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("submit_exam_button")
                ) { Text("Submit Exam") }
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Submit Online Exam?") },
            text = { Text("Answered: ${answers.size} of ${questions.size}. Submit now to view your instant score?") },
            confirmButton = {
                Button(onClick = { showConfirmDialog = false; finishExam() }) { Text("Confirm Submit") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) { Text("Continue Exam") }
            }
        )
    }
}
