package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.model.TypingScore
import com.example.data.seed.InstituteDefaults
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun TypingPracticeScreen(
    leaderboard: List<TypingScore>,
    myScores: List<TypingScore>,
    studentName: String,
    onSaveScore: (TypingScore) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var tab by remember { mutableIntStateOf(0) } // 0 = Practice, 1 = Leaderboard
    var languageMode by remember { mutableStateOf("ENGLISH") } // ENGLISH, BENGALI
    var difficulty by remember { mutableStateOf("Beginner") }
    var practiceMode by remember { mutableStateOf("Paragraph") } // Paragraph, Word, Sentence
    var durationMinutes by remember { mutableIntStateOf(1) }
    var customSecondsText by remember { mutableStateOf("90") }
    var isCustomTime by remember { mutableStateOf(false) }

    val basePassages = if (languageMode == "ENGLISH") {
        InstituteDefaults.englishTypingPassages[difficulty].orEmpty()
    } else {
        InstituteDefaults.bengaliTypingPassages[difficulty].orEmpty()
    }
    var passageIdx by remember { mutableIntStateOf(0) }
    val rawPassage = basePassages.getOrNull(passageIdx % basePassages.size.coerceAtLeast(1))
        ?: "Practice digital typing daily at Success Computer Institute."

    val targetText = remember(rawPassage, practiceMode) {
        when (practiceMode) {
            "Word" -> rawPassage.split(" ").take(12).joinToString(" ")
            "Sentence" -> rawPassage.substringBefore(".").plus(".")
            else -> rawPassage
        }
    }

    var typedText by remember { mutableStateOf("") }
    var isRunning by remember { mutableStateOf(false) }
    var isFinished by remember { mutableStateOf(false) }
    val totalSeconds = if (isCustomTime) (customSecondsText.toIntOrNull() ?: 60).coerceIn(15, 1800) else durationMinutes * 60
    var remainingSeconds by remember(totalSeconds) { mutableIntStateOf(totalSeconds) }

    // Metrics computation
    val elapsedSeconds = (totalSeconds - remainingSeconds).coerceAtLeast(1)
    val typedWords = typedText.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    val targetWords = targetText.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    val correctWords = typedWords.indices.count { i -> i < targetWords.size && typedWords[i] == targetWords[i] }
    val wrongWords = (typedWords.size - correctWords).coerceAtLeast(0)
    val matchingChars = typedText.indices.count { i -> i < targetText.length && typedText[i] == targetText[i] }
    val mistakes = (typedText.length - matchingChars).coerceAtLeast(0)
    val accuracy = if (typedText.isEmpty()) 100 else ((matchingChars.toDouble() / typedText.length) * 100).toInt().coerceIn(0, 100)
    val minutesElapsed = elapsedSeconds / 60.0
    val wpm = if (typedText.isBlank()) 0 else ((typedWords.size / minutesElapsed).toInt()).coerceIn(0, 300)
    val cpm = if (typedText.isBlank()) 0 else ((typedText.length / minutesElapsed).toInt()).coerceIn(0, 1500)
    val finalScore = (wpm * accuracy) / 100

    fun finishAndSave() {
        if (isFinished) return
        isRunning = false
        isFinished = true
        onSaveScore(
            TypingScore(
                studentName = studentName.ifBlank { "Student" },
                language = languageMode,
                difficulty = difficulty,
                mode = practiceMode,
                durationSeconds = elapsedSeconds,
                wpm = wpm,
                cpm = cpm,
                accuracy = accuracy,
                correctWords = correctWords,
                wrongWords = wrongWords,
                score = finalScore,
                leaderboardPublic = true
            )
        )
    }

    fun resetTest() {
        isRunning = false
        isFinished = false
        typedText = ""
        remainingSeconds = totalSeconds
    }

    LaunchedEffect(isRunning, isFinished) {
        while (isRunning && !isFinished && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
        if (isRunning && remainingSeconds == 0) {
            finishAndSave()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Typing Lab") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Leaderboard") })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (tab == 0) {
                item {
                    SectionHeader(
                        title = "English & Bengali Typing Lab",
                        subtitle = "Live WPM, CPM, Accuracy % & Leaderboard Ranking"
                    )
                }

                item {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Language & Difficulty", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = languageMode == "ENGLISH",
                                    onClick = { languageMode = "ENGLISH"; resetTest() },
                                    label = { Text("English") }
                                )
                                FilterChip(
                                    selected = languageMode == "BENGALI",
                                    onClick = { languageMode = "BENGALI"; resetTest() },
                                    label = { Text("বাংলা (Bengali)") }
                                )
                            }
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Beginner", "Intermediate", "Advanced").forEach { d ->
                                    FilterChip(
                                        selected = difficulty == d,
                                        onClick = { difficulty = d; resetTest() },
                                        label = { Text(d) }
                                    )
                                }
                            }
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Paragraph", "Sentence", "Word").forEach { m ->
                                    FilterChip(
                                        selected = practiceMode == m,
                                        onClick = { practiceMode = m; resetTest() },
                                        label = { Text("$m Mode") }
                                    )
                                }
                            }
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(1, 3, 5, 10).forEach { mins ->
                                    FilterChip(
                                        selected = !isCustomTime && durationMinutes == mins,
                                        onClick = { isCustomTime = false; durationMinutes = mins; remainingSeconds = mins * 60; resetTest() },
                                        label = { Text("${mins}m") }
                                    )
                                }
                                FilterChip(
                                    selected = isCustomTime,
                                    onClick = { isCustomTime = true; resetTest() },
                                    label = { Text("Custom") }
                                )
                            }
                            if (isCustomTime) {
                                OutlinedTextField(
                                    value = customSecondsText,
                                    onValueChange = { customSecondsText = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Custom Duration (seconds)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Live Stats Bar
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TypingStatCard("TIME", String.format(Locale.US, "%02d:%02d", remainingSeconds / 60, remainingSeconds % 60), CyanDeep, Modifier.weight(1f))
                        TypingStatCard("WPM", "$wpm", EmeraldSuccess, Modifier.weight(1f))
                        TypingStatCard("CPM", "$cpm", NavyPrimary, Modifier.weight(1f))
                        TypingStatCard("ACC", "$accuracy%", if (accuracy >= 90) EmeraldSuccess else AmberGold, Modifier.weight(1f))
                    }
                }

                // Target Highlighted Passage
                item {
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Target Passage", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                TextButton(onClick = { passageIdx++; resetTest() }) {
                                    Text("Next Passage")
                                }
                            }
                            val annotated = buildAnnotatedString {
                                targetText.forEachIndexed { idx, ch ->
                                    val style = when {
                                        idx >= typedText.length -> SpanStyle(color = MaterialTheme.colorScheme.onSurface)
                                        typedText[idx] == ch -> SpanStyle(color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                                        else -> SpanStyle(color = Color.White, background = DangerRed)
                                    }
                                    withStyle(style) { append(ch) }
                                }
                            }
                            Text(annotated, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = typedText,
                        onValueChange = { next ->
                            if (!isFinished) {
                                if (!isRunning && next.isNotEmpty()) isRunning = true
                                typedText = next
                                if (next.length >= targetText.length) {
                                    finishAndSave()
                                }
                            }
                        },
                        label = { Text("Start typing here to begin timer...") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth().testTag("typing_input_box")
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { finishAndSave() },
                            enabled = typedText.isNotBlank() && !isFinished,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("finish_typing_button")
                        ) {
                            Text("Finish & Save Score")
                        }
                        OutlinedButton(
                            onClick = { resetTest() },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Restart")
                        }
                    }
                }

                if (isFinished) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = EmeraldSuccess.copy(alpha = 0.12f))
                        ) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                StatusBadge("SESSION SAVED", EmeraldSuccess)
                                Text("Final Speed: $wpm WPM • $cpm CPM", fontWeight = FontWeight.Bold)
                                Text("Accuracy: $accuracy% • Correct Words: $correctWords • Wrong Words: $wrongWords • Mistakes: $mistakes")
                                Text("Leaderboard Score: $finalScore pts")
                            }
                        }
                    }
                }
            } else {
                item {
                    SectionHeader("Student Typing Leaderboard", "Top verified speeds across English & Bengali tests")
                }
                if (myScores.isNotEmpty()) {
                    item {
                        val best = myScores.maxByOrNull { it.wpm }
                        if (best != null) {
                            Card(colors = CardDefaults.cardColors(containerColor = CyanAccent.copy(alpha = 0.12f))) {
                                Text(
                                    "Your Personal Best: ${best.wpm} WPM (${best.accuracy}% accuracy • ${best.language})",
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }
                val sorted = leaderboard.sortedByDescending { it.wpm }
                if (sorted.isEmpty()) {
                    item { Card { Text("Complete a typing test to appear on the leaderboard!", Modifier.padding(18.dp)) } }
                } else {
                    itemsIndexed(sorted, key = { idx, item -> "${item.id}_$idx" }) { idx, item ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Row(
                                Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    StatusBadge("#${idx + 1}", if (idx == 0) AmberGold else NavyPrimary)
                                    Column {
                                        Text(item.studentName, fontWeight = FontWeight.Bold)
                                        Text("${item.language} • ${item.difficulty} • ${item.accuracy}% acc", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                Text("${item.wpm} WPM", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TypingStatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(12.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
        }
    }
}
