package com.kumarnishith.aistudyassistantapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.graphics.Brush
import com.kumarnishith.aistudyassistantapp.ui.theme.LocalGlassColors
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import com.kumarnishith.aistudyassistantapp.ui.theme.AIStudyAssistantAppTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Box
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudyAssistantApp()
        }
    }
}

enum class BottomTab(val title: String) {
    HOME("Home"),
    ASK_AI("Ask AI"),
    QUIZ("Quiz"),
    FLASHCARDS("Flashcards"),
    FOCUS("Focus"),
    PROFILE("Profile")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyAssistantApp() {
    val studyViewModel: StudyViewModel = viewModel()

    val currentTab by studyViewModel.currentTab.collectAsStateWithLifecycle()
    val notes by studyViewModel.notes.collectAsStateWithLifecycle()
    val noteText by studyViewModel.noteText.collectAsStateWithLifecycle()
    val selectedSubject by studyViewModel.selectedSubject.collectAsStateWithLifecycle()
    val selectedQuizDifficulty by studyViewModel.selectedQuizDifficulty.collectAsStateWithLifecycle()
    val studentName by studyViewModel.studentName.collectAsStateWithLifecycle()
    val dailyGoal by studyViewModel.dailyGoal.collectAsStateWithLifecycle()
    val studyStreak by studyViewModel.studyStreak.collectAsStateWithLifecycle()
    val todayStudied by studyViewModel.todayStudied.collectAsStateWithLifecycle()
    val profileMessage by studyViewModel.profileMessage.collectAsStateWithLifecycle()
    val aiQuestion by studyViewModel.aiQuestion.collectAsStateWithLifecycle()
    val submittedQuestion by studyViewModel.submittedQuestion.collectAsStateWithLifecycle()
    val currentStudyHelp by studyViewModel.currentStudyHelp.collectAsStateWithLifecycle()
    val aiLoading by studyViewModel.aiLoading.collectAsStateWithLifecycle()
    val quizLoading by studyViewModel.quizLoading.collectAsStateWithLifecycle()
    val aiError by studyViewModel.aiError.collectAsStateWithLifecycle()
    val saveNoteMessage by studyViewModel.saveNoteMessage.collectAsStateWithLifecycle()
    val hasSavedCurrentResponse by studyViewModel.hasSavedCurrentResponse.collectAsStateWithLifecycle()
    val chatHistory by studyViewModel.chatHistory.collectAsStateWithLifecycle()
    val quizQuestions by studyViewModel.quizQuestions.collectAsStateWithLifecycle()
    val quizAnswers by studyViewModel.quizAnswers.collectAsStateWithLifecycle()
    val quizScore by studyViewModel.quizScore.collectAsStateWithLifecycle()
    val currentQuizTitle by studyViewModel.currentQuizTitle.collectAsStateWithLifecycle()
    val quizHistory by studyViewModel.quizHistory.collectAsStateWithLifecycle()
    val flashcards by studyViewModel.flashcards.collectAsStateWithLifecycle()
    val timerState by studyViewModel.timerState.collectAsStateWithLifecycle()
    val timeRemaining by studyViewModel.timeRemaining.collectAsStateWithLifecycle()
    val studySessions by studyViewModel.studySessions.collectAsStateWithLifecycle()

    val isDarkMode by studyViewModel.isDarkMode.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current
    val pdfExportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        uri?.let {
            studyViewModel.exportNotesToPdf(context = context, uri = it, notesList = notes)
        }
    }

    AIStudyAssistantAppTheme(darkTheme = isDarkMode) {
        val glassColors = LocalGlassColors.current

        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(glassColors.backgroundStart, glassColors.backgroundEnd)
                    )
                )
        ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentColor = glassColors.content,
            topBar = {
                TopAppBar(
                    title = { Text("AI Study Assistant", fontWeight = FontWeight.Bold) },
                    colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = glassColors.content,
                        actionIconContentColor = glassColors.content
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Color.Transparent,
                    contentColor = glassColors.content
                ) {
                    BottomTab.values().forEach { tab ->
                        NavigationBarItem(
                            selected = currentTab == tab,
                            onClick = { studyViewModel.selectTab(tab) },
                            icon = {},
                            label = { Text(tab.title) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Crossfade(
                targetState = currentTab,
                modifier = Modifier.padding(innerPadding),
                label = "tab_crossfade"
            ) { tab ->
                when (tab) {
                    BottomTab.HOME -> HomeScreen(
                        studentName = studentName,
                        notes = notes,
                        recentItems = studyViewModel.recentItems,
                        noteText = noteText,
                        onNoteChange = studyViewModel::updateNoteText,
                        onAddNote = studyViewModel::addNote,
                        onDeleteNote = studyViewModel::deleteNote,
                        onNavigate = studyViewModel::selectTab,
                        onExportPdfClick = { pdfExportLauncher.launch("Study_Notes.pdf") },
                        onSubjectClick = { subject ->
                            studyViewModel.selectSubject(subject)
                            studyViewModel.selectTab(BottomTab.ASK_AI)
                        }
                    )

                    BottomTab.ASK_AI -> AskAiScreen(
                        subjectOptions = studyViewModel.subjectOptions,
                        selectedSubject = selectedSubject,
                        selectedQuizDifficulty = selectedQuizDifficulty,
                        quizDifficultyOptions = studyViewModel.quizDifficultyOptions,
                        question = aiQuestion,
                        submittedQuestion = submittedQuestion,
                        currentStudyHelp = currentStudyHelp,
                        aiLoading = aiLoading,
                        aiError = aiError,
                        saveNoteMessage = saveNoteMessage,
                        hasSavedCurrentResponse = hasSavedCurrentResponse,
                        chatHistory = chatHistory,
                        onSubjectSelected = studyViewModel::selectSubject,
                        onQuizDifficultySelected = studyViewModel::selectQuizDifficulty,
                        onQuestionChange = studyViewModel::updateAiQuestion,
                        onAskClick = studyViewModel::askAi,
                        onSaveToNotes = studyViewModel::saveCurrentStudyHelpToNotes,
                        onGenerateQuizFromThis = studyViewModel::generateQuizFromCurrentStudyHelp,
                        onGenerateFlashcardsFromThis = studyViewModel::generateFlashcardsFromCurrentStudyHelp,
                        onClearClick = studyViewModel::clearAiResponse
                    )

                    BottomTab.QUIZ -> QuizScreen(
                        selectedQuizDifficulty = selectedQuizDifficulty,
                        quizDifficultyOptions = studyViewModel.quizDifficultyOptions,
                        currentQuizTitle = currentQuizTitle,
                        quizQuestions = quizQuestions,
                        quizAnswers = quizAnswers,
                        quizScore = quizScore,
                        quizHistory = quizHistory,
                        quizLoading = quizLoading,
                        onQuizDifficultySelected = studyViewModel::selectQuizDifficulty,
                        onGenerateQuiz = studyViewModel::generateQuiz,
                        onAnswerChange = studyViewModel::updateQuizAnswer,
                        onCheckScore = studyViewModel::checkQuizScore
                    )

                    BottomTab.PROFILE -> ProfileScreen(
                        studentName = studentName,
                        dailyGoal = dailyGoal,
                        studyStreak = studyStreak,
                        todayStudied = todayStudied,
                        profileMessage = profileMessage,
                        isDarkMode = isDarkMode,
                        onThemeChange = studyViewModel::toggleTheme,
                        onStudentNameChange = studyViewModel::updateStudentName,
                        onDailyGoalChange = studyViewModel::updateDailyGoal,
                        onSaveProfile = studyViewModel::saveProfile,
                        onMarkTodayStudied = studyViewModel::markTodayStudied,
                        studySessions = studySessions
                    )

                    BottomTab.FOCUS -> FocusScreen(
                        timerState = timerState,
                        timeRemaining = timeRemaining,
                        onStart = studyViewModel::startTimer,
                        onPause = studyViewModel::pauseTimer,
                        onReset = { studyViewModel.resetTimer(25) }
                    )

                    BottomTab.FLASHCARDS -> FlashcardsScreen(
                        flashcards = flashcards
                    )
                }
            }
        }
    }
}
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    studentName: String,
    notes: List<Note>,
    recentItems: List<String>,
    noteText: String,
    onNoteChange: (String) -> Unit,
    onAddNote: () -> Unit,
    onDeleteNote: (Note) -> Unit,
    onNavigate: (BottomTab) -> Unit,
    onExportPdfClick: () -> Unit = {},
    onSubjectClick: (String) -> Unit = {}
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (studentName.isNotBlank()) "Welcome back, $studentName! \uD83D\uDC4B" else "Welcome back! \uD83D\uDC4B",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "What would you like to study today?",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionCard(
                    modifier = Modifier.weight(1f),
                    title = "Ask AI Tutor",
                    icon = Icons.Default.AutoAwesome,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    onClick = { onNavigate(BottomTab.ASK_AI) }
                )
                ActionCard(
                    modifier = Modifier.weight(1f),
                    title = "Take a Quiz",
                    icon = Icons.Default.Quiz,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    onClick = { onNavigate(BottomTab.QUIZ) }
                )
            }
        }

        item {
            Text(
                text = "Subjects",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SubjectCard("Math", Modifier.weight(1f)) { onSubjectClick("Math") }
                    SubjectCard("Science", Modifier.weight(1f)) { onSubjectClick("Science") }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SubjectCard("English", Modifier.weight(1f)) { onSubjectClick("English") }
                    SubjectCard("History", Modifier.weight(1f)) { onSubjectClick("History") }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick Notes",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                androidx.compose.material3.IconButton(onClick = onExportPdfClick) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Export to PDF",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = onNoteChange,
                    modifier = Modifier.weight(1f),
                    label = { Text("Write a study note") },
                    singleLine = true
                )
                Button(
                    onClick = onAddNote,
                    enabled = noteText.isNotBlank(),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Add")
                }
            }
        }

        if (notes.isEmpty()) {
            item { Text("No notes yet. Add your first note.") }
        } else {
            items(notes) { note ->
                StudyCard(
                    title = note.content,
                    onDelete = { onDeleteNote(note) }
                )
            }
        }

        if (recentItems.isNotEmpty()) {
            item {
                Text(
                    text = "Recent Study Items",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            items(recentItems) { item ->
                StudyCard(title = item)
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun ActionCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    containerColor: Color,
    onClick: () -> Unit
) {
    val glassColors = LocalGlassColors.current
    Card(
        modifier = modifier
            .height(110.dp)
            .clickable { onClick() }
            .border(1.dp, glassColors.border, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor.copy(alpha = 0.8f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun AskAiScreen(
    modifier: Modifier = Modifier,
    subjectOptions: List<String>,
    selectedSubject: String,
    selectedQuizDifficulty: QuizDifficulty,
    quizDifficultyOptions: List<QuizDifficulty>,
    question: String,
    submittedQuestion: String,
    currentStudyHelp: AskResponse?,
    aiLoading: Boolean,
    aiError: String?,
    saveNoteMessage: String?,
    hasSavedCurrentResponse: Boolean,
    chatHistory: List<AiChatMessage>,
    onSubjectSelected: (String) -> Unit,
    onQuizDifficultySelected: (QuizDifficulty) -> Unit,
    onQuestionChange: (String) -> Unit,
    onAskClick: () -> Unit,
    onSaveToNotes: () -> Unit,
    onGenerateQuizFromThis: () -> Unit,
    onGenerateFlashcardsFromThis: () -> Unit,
    onClearClick: () -> Unit
) {
    val historyToShow =
        if (submittedQuestion.isNotBlank() && currentStudyHelp != null && chatHistory.isNotEmpty()) {
            chatHistory.drop(1)
        } else {
            chatHistory
        }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Ask AI",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text("Choose a subject and ask a study question.")

        Text(
            text = "Subject",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        subjectOptions.chunked(3).forEach { rowSubjects ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowSubjects.forEach { subject ->
                    if (subject == selectedSubject) {
                        Button(onClick = { onSubjectSelected(subject) }) {
                            Text(subject)
                        }
                    } else {
                        OutlinedButton(onClick = { onSubjectSelected(subject) }) {
                            Text(subject)
                        }
                    }
                }
            }
        }

        Text(
            text = "Quiz Difficulty",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        QuizDifficultySelector(
            selectedDifficulty = selectedQuizDifficulty,
            difficultyOptions = quizDifficultyOptions,
            onDifficultySelected = onQuizDifficultySelected
        )

        OutlinedTextField(
            value = question,
            onValueChange = onQuestionChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Ask something like: Explain photosynthesis") }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onAskClick,
                enabled = question.isNotBlank() && !aiLoading
            ) {
                Text("Ask AI")
            }

            Button(onClick = onClearClick) {
                Text("Clear")
            }
        }

        AnimatedVisibility(
            visible = aiLoading,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator()
                    Text("Contacting backend...")
                }
            }
        }

        AnimatedVisibility(
            visible = aiError != null,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = aiError ?: "",
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = submittedQuestion.isNotBlank() && currentStudyHelp != null,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Subject", fontWeight = FontWeight.Bold)
                        Text(currentStudyHelp?.subject ?: "")

                        Text(
                            text = "Your Question",
                            modifier = Modifier.padding(top = 8.dp),
                            fontWeight = FontWeight.Bold
                        )
                        Text(submittedQuestion)
                    }
                }

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Short Explanation", fontWeight = FontWeight.Bold)
                        Text(parseMarkdownToAnnotatedString(currentStudyHelp?.shortExplanation ?: ""))
                    }
                }

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Key Points", fontWeight = FontWeight.Bold)
                        currentStudyHelp?.keyPoints?.forEachIndexed { index, point ->
                            Text(parseMarkdownToAnnotatedString("${index + 1}. $point"))
                        }
                    }
                }

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Practice Task", fontWeight = FontWeight.Bold)
                        Text(parseMarkdownToAnnotatedString(currentStudyHelp?.practiceTask ?: ""))
                    }
                }

                Button(
                    onClick = onSaveToNotes,
                    enabled = !hasSavedCurrentResponse,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (hasSavedCurrentResponse) {
                            "Saved to Notes"
                        } else {
                            "Save to Notes"
                        }
                    )
                }

                OutlinedButton(
                    onClick = onGenerateQuizFromThis,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Generate ${selectedQuizDifficulty.label} Quiz from This")
                }

                OutlinedButton(
                    onClick = onGenerateFlashcardsFromThis,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Study as Flashcards")
                }
            }
        }

        if (saveNoteMessage != null) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = saveNoteMessage,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        if (historyToShow.isNotEmpty()) {
            Text(
                text = "Previous AI Chats",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            historyToShow.forEach { chat ->
                AiHistoryCard(chat)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QuizScreen(
    modifier: Modifier = Modifier,
    selectedQuizDifficulty: QuizDifficulty,
    quizDifficultyOptions: List<QuizDifficulty>,
    currentQuizTitle: String,
    quizQuestions: List<QuizQuestion>,
    quizAnswers: List<String>,
    quizScore: Int?,
    quizHistory: List<QuizResult>,
    quizLoading: Boolean,
    onQuizDifficultySelected: (QuizDifficulty) -> Unit,
    onGenerateQuiz: () -> Unit,
    onAnswerChange: (Int, String) -> Unit,
    onCheckScore: () -> Unit
) {
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { quizQuestions.size })

    // Timer logic
    var timeLeft by remember(quizQuestions) { mutableStateOf(300) } // 5 minutes (300 sec)
    androidx.compose.runtime.LaunchedEffect(quizQuestions, quizScore) {
        if (quizQuestions.isNotEmpty() && quizScore == null) {
            while (timeLeft > 0) {
                kotlinx.coroutines.delay(1000L)
                timeLeft--
            }
            if (timeLeft == 0) {
                onCheckScore() // Auto submit when timer runs out
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Quiz",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        if (quizQuestions.isEmpty()) {
            Text(
                text = "Difficulty",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            QuizDifficultySelector(
                selectedDifficulty = selectedQuizDifficulty,
                difficultyOptions = quizDifficultyOptions,
                onDifficultySelected = onQuizDifficultySelected
            )

            Text("Current Quiz: $currentQuizTitle")
            Text("Tap the button below to generate a quiz and answer the questions.")

            Button(
                onClick = onGenerateQuiz,
                enabled = !quizLoading
            ) {
                if (quizLoading) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generating...")
                } else {
                    Text("Generate ${selectedQuizDifficulty.label} Quiz")
                }
            }
            
            if (quizHistory.isNotEmpty()) {
                Text(
                    text = "Recent Quiz Results",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                quizHistory.take(5).forEach { result ->
                    QuizHistoryCard(result)
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("No quizzes taken yet.", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Generate a new quiz above to start testing your knowledge!",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            // Gamified Quiz Mode
            if (quizScore == null) {
                // Progress and Timer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question ${pagerState.currentPage + 1} of ${quizQuestions.size}",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "⏱️ ${timeLeft / 60}:${(timeLeft % 60).toString().padStart(2, '0')}",
                        color = if (timeLeft < 60) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { (pagerState.currentPage + 1) / quizQuestions.size.toFloat() },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val quizQuestion = quizQuestions[page]
                    val selectedAnswer = quizAnswers.getOrElse(page) { "" }

                    GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = quizQuestion.question,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                quizQuestion.options.forEach { option ->
                                    val isSelected = selectedAnswer == option
                                    Button(
                                        onClick = { 
                                            onAnswerChange(page, option)
                                            // Auto-advance
                                            if (page < quizQuestions.size - 1) {
                                                coroutineScope.launch {
                                                    delay(300) // Small delay for user to see selection
                                                    pagerState.animateScrollToPage(page + 1)
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    ) {
                                        Text(option)
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        },
                        enabled = pagerState.currentPage > 0
                    ) {
                        Text("Previous")
                    }

                    if (pagerState.currentPage == quizQuestions.size - 1) {
                        Button(onClick = onCheckScore) {
                            Text("Submit Quiz")
                        }
                    } else {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        ) {
                            Text("Next")
                        }
                    }
                }
            } else {
                // Score View
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Quiz Complete! 🎉",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        val percentage = (quizScore.toFloat() / quizQuestions.size) * 100
                        val scoreColor = when {
                            percentage >= 80 -> Color(0xFF4CAF50) // Green
                            percentage >= 50 -> Color(0xFFFF9800) // Orange
                            else -> MaterialTheme.colorScheme.error
                        }
                        
                        Text(
                            text = "${quizScore} / ${quizQuestions.size}",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = scoreColor
                        )

                        Text(
                            text = when {
                                percentage == 100f -> "Perfect Score! You're a genius! 🧠✨"
                                percentage >= 80f -> "Great job! Keep it up! 🚀"
                                percentage >= 50f -> "Good try! A little more study needed. 📚"
                                else -> "Keep practicing! You'll get it next time. 💪"
                            },
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Text(
                    text = "Review Answers",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
                    fontWeight = FontWeight.Bold
                )

                quizQuestions.forEachIndexed { index, quizQuestion ->
                    val userAnswer = quizAnswers.getOrNull(index) ?: ""
                    val isCorrect = userAnswer == quizQuestion.answer
                    
                    GlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Q${index + 1}: ${quizQuestion.question}", fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Your Answer: ${if (userAnswer.isBlank()) "Skipped" else userAnswer}",
                                color = if (isCorrect) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error
                            )
                            if (!isCorrect) {
                                Text("Correct Answer: ${quizQuestion.answer}", color = Color(0xFF4CAF50))
                            }
                        }
                    }
                }
                
                Button(
                    onClick = onGenerateQuiz, // Resets everything to empty via VM
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Start New Quiz")
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    studentName: String,
    dailyGoal: String,
    studyStreak: Int,
    todayStudied: Boolean,
    profileMessage: String?,
    isDarkMode: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onStudentNameChange: (String) -> Unit,
    onDailyGoalChange: (String) -> Unit,
    onSaveProfile: () -> Unit,
    onMarkTodayStudied: () -> Unit,
    studySessions: List<StudySession> = emptyList()
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Profile & Settings",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Current Profile", fontWeight = FontWeight.Bold)
                Text("Student Name: ${if (studentName.isBlank()) "Not set" else studentName}")
                Text("Daily Goal: ${if (dailyGoal.isBlank()) "Not set" else dailyGoal}")
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Study Streak", fontWeight = FontWeight.Bold)
                Text("Current Streak: $studyStreak day(s)")
                Text(
                    if (todayStudied) {
                        "Today's study is already marked."
                    } else {
                        "Mark today to keep your streak going."
                    }
                )
            }
        }

        if (studySessions.isNotEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Weekly Analytics", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    
                    // Simple Bar Chart
                    val maxDuration = studySessions.maxOfOrNull { it.durationMinutes } ?: 1
                    
                    Row(
                        modifier = Modifier.fillMaxWidth().height(150.dp).padding(top = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        studySessions.take(7).forEach { session ->
                            val heightFraction = session.durationMinutes.toFloat() / maxDuration.toFloat()
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Box(
                                    modifier = Modifier
                                        .height(120.dp * heightFraction)
                                        .size(width = 24.dp, height = 0.dp) // height overridden by above
                                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${session.durationMinutes}m",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = onMarkTodayStudied,
            enabled = !todayStudied,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (todayStudied) {
                    "Today's Study Marked"
                } else {
                    "Mark Today Studied"
                }
            )
        }

        OutlinedTextField(
            value = studentName,
            onValueChange = onStudentNameChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Student Name") }
        )

        OutlinedTextField(
            value = dailyGoal,
            onValueChange = onDailyGoalChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Daily Study Goal") }
        )

        Button(
            onClick = onSaveProfile,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Profile")
        }

        if (profileMessage != null) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = profileMessage,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Dark Mode", fontWeight = FontWeight.Bold)
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = onThemeChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }
        }

        InfoCard("Sync", "Firebase can be added later")
    }
}

@Composable
fun QuizDifficultySelector(
    selectedDifficulty: QuizDifficulty,
    difficultyOptions: List<QuizDifficulty>,
    onDifficultySelected: (QuizDifficulty) -> Unit
) {
    difficultyOptions.chunked(3).forEach { rowDifficulties ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rowDifficulties.forEach { difficulty ->
                if (difficulty == selectedDifficulty) {
                    Button(onClick = { onDifficultySelected(difficulty) }) {
                        Text(difficulty.label)
                    }
                } else {
                    OutlinedButton(onClick = { onDifficultySelected(difficulty) }) {
                        Text(difficulty.label)
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectCard(title: String, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    val glassColors = LocalGlassColors.current
    Surface(
        modifier = modifier.clickable { onClick() },
        color = glassColors.surface,
        contentColor = glassColors.content,
        border = BorderStroke(1.dp, glassColors.border),
        shape = MaterialTheme.shapes.large
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(20.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun StudyCard(title: String, onDelete: (() -> Unit)? = null) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1f)
            )

            if (onDelete != null) {
                Button(onClick = onDelete) {
                    Text("Delete")
                }
            }
        }
    }
}

@Composable
fun InfoCard(title: String, value: String) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(value)
        }
    }
}

@Composable
fun AiHistoryCard(chat: AiChatMessage) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Question", fontWeight = FontWeight.Bold)
            Text(chat.question)

            Text(
                text = "Answer",
                modifier = Modifier.padding(top = 8.dp),
                fontWeight = FontWeight.Bold
            )
            Text(parseMarkdownToAnnotatedString(chat.answer))
        }
    }
}

@Composable
fun QuizHistoryCard(result: QuizResult) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(result.title, fontWeight = FontWeight.Bold)
            Text("Score: ${result.score} / ${result.totalQuestions}")
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val glassColors = LocalGlassColors.current
    Card(
        modifier = modifier.border(1.dp, glassColors.border, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = glassColors.surface,
            contentColor = glassColors.content
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        content()
    }
}
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FlashcardsScreen(
    modifier: Modifier = Modifier,
    flashcards: List<Flashcard>
) {
    if (flashcards.isEmpty()) {
        Box(modifier = modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(32.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No flashcards generated yet.",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Head over to the Ask AI tab to generate some study material!",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { flashcards.size })

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Flashcard ${pagerState.currentPage + 1} of ${flashcards.size}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) { page ->
            FlashcardItem(flashcard = flashcards[page])
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Swipe left/right to change cards. Tap to flip.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun FlashcardItem(flashcard: Flashcard) {
    var flipped by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "flipAnimation"
    )

    val isBack = rotation > 90f

    Card(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clickable { flipped = !flipped },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isBack) MaterialTheme.colorScheme.tertiaryContainer 
                             else MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            // Need to rotate back content -180f so it is not mirrored
            val contentModifier = if (isBack) Modifier.graphicsLayer { rotationY = 180f } else Modifier
            
            Text(
                text = parseMarkdownToAnnotatedString(if (isBack) flashcard.back else flashcard.front),
                style = if (isBack) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.headlineSmall,
                fontWeight = if (isBack) FontWeight.Normal else FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = contentModifier
            )
        }
    }
}


@Composable
fun FocusScreen(
    modifier: Modifier = Modifier,
    timerState: TimerState,
    timeRemaining: Int,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Focus Timer",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Stay focused for 25 minutes. We'll track your sessions!",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(48.dp))

        Box(contentAlignment = Alignment.Center) {
            val progress = timeRemaining.toFloat() / (25 * 60)
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(250.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 12.dp,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            
            val minutes = timeRemaining / 60
            val seconds = timeRemaining % 60
            Text(
                text = "$minutes:${seconds.toString().padStart(2, '0')}",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            when (timerState) {
                TimerState.IDLE, TimerState.PAUSED -> {
                    Button(onClick = onStart, modifier = Modifier.size(width = 120.dp, height = 50.dp)) {
                        Text(if (timerState == TimerState.PAUSED) "Resume" else "Start")
                    }
                }
                TimerState.RUNNING -> {
                    Button(onClick = onPause, modifier = Modifier.size(width = 120.dp, height = 50.dp)) {
                        Text("Pause")
                    }
                }
                TimerState.FINISHED -> {
                    Text("Session Complete! \uD83C\uDF89", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                }
            }
            
            OutlinedButton(onClick = onReset, modifier = Modifier.size(width = 120.dp, height = 50.dp)) {
                Text("Reset")
            }
        }
    }
}

