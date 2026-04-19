package com.kumarnishith.aistudyassistantapp

import android.app.Application
import android.content.Context
import android.net.Uri
import android.graphics.pdf.PdfDocument
import android.graphics.Paint
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class QuizDifficulty(val label: String, val questionCount: Int) {
    EASY("Easy", 3),
    MEDIUM("Medium", 4),
    HARD("Hard", 5)
}

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val answer: String
)

data class Flashcard(
    val front: String,
    val back: String
)

enum class TimerState {
    IDLE, RUNNING, PAUSED, FINISHED
}

class StudyViewModel(application: Application) : AndroidViewModel(application) {

    private val database = StudyDatabase.getDatabase(application)
    private val noteDao = database.noteDao()
    private val aiChatDao = database.aiChatDao()
    private val quizResultDao = database.quizResultDao()
    private val studySessionDao = database.studySessionDao()
    private val userPreferencesManager = UserPreferencesManager(application)

    val notes: StateFlow<List<Note>> = noteDao.getAllNotes().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val chatHistory: StateFlow<List<AiChatMessage>> = aiChatDao.getAllChats().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val quizHistory: StateFlow<List<QuizResult>> = quizResultDao.getAllResults().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val studySessions: StateFlow<List<StudySession>> = studySessionDao.getAllSessions().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _currentTab = MutableStateFlow(BottomTab.HOME)
    val currentTab: StateFlow<BottomTab> = _currentTab.asStateFlow()

    private val _noteText = MutableStateFlow("")
    val noteText: StateFlow<String> = _noteText.asStateFlow()

    val subjectOptions = listOf(
        "Math", "Science", "English", "Physics", "Chemistry", "Biology",
        "History", "Geography", "Literature", "Computer Science", "General Knowledge"
    )

    private val _selectedSubject = MutableStateFlow(subjectOptions[0])
    val selectedSubject: StateFlow<String> = _selectedSubject.asStateFlow()

    val quizDifficultyOptions = QuizDifficulty.values().toList()
    private val _selectedQuizDifficulty = MutableStateFlow(QuizDifficulty.MEDIUM)
    val selectedQuizDifficulty: StateFlow<QuizDifficulty> = _selectedQuizDifficulty.asStateFlow()

    private val _studentName = MutableStateFlow("")
    val studentName: StateFlow<String> = _studentName.asStateFlow()

    private val _dailyGoal = MutableStateFlow("")
    val dailyGoal: StateFlow<String> = _dailyGoal.asStateFlow()

    private val _studyStreak = MutableStateFlow(0)
    val studyStreak: StateFlow<Int> = _studyStreak.asStateFlow()

    private val _todayStudied = MutableStateFlow(false)
    val todayStudied: StateFlow<Boolean> = _todayStudied.asStateFlow()

    private val _profileMessage = MutableStateFlow<String?>(null)
    val profileMessage: StateFlow<String?> = _profileMessage.asStateFlow()

    private val _aiQuestion = MutableStateFlow("")
    val aiQuestion: StateFlow<String> = _aiQuestion.asStateFlow()

    private val _submittedQuestion = MutableStateFlow("")
    val submittedQuestion: StateFlow<String> = _submittedQuestion.asStateFlow()

    private val _currentStudyHelp = MutableStateFlow<AskResponse?>(null)
    val currentStudyHelp: StateFlow<AskResponse?> = _currentStudyHelp.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _saveNoteMessage = MutableStateFlow<String?>(null)
    val saveNoteMessage: StateFlow<String?> = _saveNoteMessage.asStateFlow()

    private val _hasSavedCurrentResponse = MutableStateFlow(false)
    val hasSavedCurrentResponse: StateFlow<Boolean> = _hasSavedCurrentResponse.asStateFlow()

    // Timer State
    private val _timerState = MutableStateFlow(TimerState.IDLE)
    val timerState: StateFlow<TimerState> = _timerState.asStateFlow()

    private val _timeRemaining = MutableStateFlow(25 * 60) // 25 minutes
    val timeRemaining: StateFlow<Int> = _timeRemaining.asStateFlow()

    private var timerJob: kotlinx.coroutines.Job? = null

    // Quiz State
    private val _quizLoading = MutableStateFlow(false)
    val quizLoading: StateFlow<Boolean> = _quizLoading.asStateFlow()

    private val _quizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val quizQuestions: StateFlow<List<QuizQuestion>> = _quizQuestions.asStateFlow()

    private val _quizAnswers = MutableStateFlow<List<String>>(emptyList())
    val quizAnswers: StateFlow<List<String>> = _quizAnswers.asStateFlow()

    private val _quizScore = MutableStateFlow<Int?>(null)
    val quizScore: StateFlow<Int?> = _quizScore.asStateFlow()

    private val _currentQuizTitle = MutableStateFlow("None")
    val currentQuizTitle: StateFlow<String> = _currentQuizTitle.asStateFlow()

    private val _flashcards = MutableStateFlow<List<Flashcard>>(emptyList())
    val flashcards: StateFlow<List<Flashcard>> = _flashcards.asStateFlow()

    private val _isDarkMode = MutableStateFlow(userPreferencesManager.isDarkMode())
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    val recentItems = listOf(
        "Photosynthesis notes",
        "World War II quiz",
        "Algebra equations"
    )

    init {
        _studentName.value = userPreferencesManager.getStudentName()
        _dailyGoal.value = userPreferencesManager.getDailyGoal()
        val streakState = userPreferencesManager.getStudyStreakState()
        _studyStreak.value = streakState.streak
        _todayStudied.value = streakState.todayStudied
    }

    fun startTimer() {
        if (_timerState.value == TimerState.RUNNING) return
        _timerState.value = TimerState.RUNNING
        timerJob = viewModelScope.launch {
            while (_timeRemaining.value > 0) {
                delay(1000L)
                _timeRemaining.value--
            }
            _timerState.value = TimerState.FINISHED
            saveStudySession()
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _timerState.value = TimerState.PAUSED
    }

    fun resetTimer(minutes: Int = 25) {
        timerJob?.cancel()
        _timeRemaining.value = minutes * 60
        _timerState.value = TimerState.IDLE
    }

    private fun saveStudySession() {
        viewModelScope.launch {
            studySessionDao.insert(StudySession(
                durationMinutes = 25,
                subject = "Focus Session"
            ))
        }
    }

    fun selectTab(tab: BottomTab) {
        _currentTab.value = tab
    }

    fun toggleTheme(isDark: Boolean) {
        userPreferencesManager.setDarkMode(isDark)
        _isDarkMode.value = isDark
    }

    fun updateNoteText(text: String) {
        _noteText.value = text
    }

    fun addNote() {
        val text = _noteText.value.trim()
        if (text.isNotEmpty()) {
            viewModelScope.launch {
                noteDao.insert(Note(content = text))
                _noteText.value = ""
            }
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            noteDao.delete(note)
        }
    }

    fun selectSubject(subject: String) {
        _selectedSubject.value = subject
    }

    fun selectQuizDifficulty(difficulty: QuizDifficulty) {
        _selectedQuizDifficulty.value = difficulty
    }

    fun updateStudentName(name: String) {
        _studentName.value = name
    }

    fun updateDailyGoal(goal: String) {
        _dailyGoal.value = goal
    }

    fun saveProfile() {
        viewModelScope.launch {
            userPreferencesManager.saveProfile(_studentName.value, _dailyGoal.value)
            _profileMessage.value = "Profile saved successfully!"
            delay(3000)
            _profileMessage.value = null
        }
    }

    fun markTodayStudied() {
        if (!_todayStudied.value) {
            val state = userPreferencesManager.markTodayStudied()
            _todayStudied.value = state.todayStudied
            _studyStreak.value = state.streak
            _profileMessage.value = "Great job! Keep up the good work."
            viewModelScope.launch {
                delay(3000)
                _profileMessage.value = null
            }
        }
    }

    fun updateAiQuestion(question: String) {
        _aiQuestion.value = question
    }

    fun clearAiResponse() {
        _aiQuestion.value = ""
        _submittedQuestion.value = ""
        _currentStudyHelp.value = null
        _aiError.value = null
        _hasSavedCurrentResponse.value = false
        _saveNoteMessage.value = null
    }

    fun askAi() {
        val questionText = _aiQuestion.value.trim()
        if (questionText.isEmpty()) return

        val subject = _selectedSubject.value
        _submittedQuestion.value = questionText
        _aiLoading.value = true
        _aiError.value = null
        _currentStudyHelp.value = null
        _hasSavedCurrentResponse.value = false

        viewModelScope.launch {
            try {
                val request = AskRequest(subject = subject, question = questionText)
                val response = RetrofitInstance.api.askAi(request)
                
                _currentStudyHelp.value = response
                
                // Save to chat history
                val chatMessage = AiChatMessage(
                    question = questionText,
                    answer = response.shortExplanation
                )
                aiChatDao.insert(chatMessage)
                
            } catch (e: Exception) {
                e.printStackTrace()
                _aiError.value = "Failed to connect to AI. Please check your connection and try again."
            } finally {
                _aiLoading.value = false
            }
        }
    }

    fun saveCurrentStudyHelpToNotes() {
        val help = _currentStudyHelp.value ?: return
        
        viewModelScope.launch {
            val noteContent = buildString {
                appendLine("--- ${help.subject} ---")
                appendLine()
                appendLine(help.shortExplanation)
                appendLine()
                appendLine("Key Points:")
                help.keyPoints.forEach { point ->
                    appendLine("• $point")
                }
                appendLine()
                appendLine("Practice: ${help.practiceTask}")
            }
            
            noteDao.insert(Note(content = noteContent))
            
            _hasSavedCurrentResponse.value = true
            _saveNoteMessage.value = "Saved to Notes successfully!"
            
            delay(3000)
            _saveNoteMessage.value = null
        }
    }

    fun generateQuizFromCurrentStudyHelp() {
        val help = _currentStudyHelp.value ?: return
        
        val questions = mutableListOf<QuizQuestion>()
        
        // Use key points as basis for questions
        val availablePoints = help.keyPoints.shuffled()
        val numQuestions = minOf(availablePoints.size, 3) // Create up to 3 questions from study help
        
        for (i in 0 until numQuestions) {
            val point = availablePoints[i]
            // Simplified question generation for demo
            questions.add(
                QuizQuestion(
                    question = "True or False: $point",
                    options = listOf("True", "False"),
                    answer = "True"
                )
            )
        }
        
        _currentQuizTitle.value = "${help.subject} Review"
        _quizQuestions.value = questions
        _quizAnswers.value = List(questions.size) { "" }
        _quizScore.value = null
        _selectedQuizDifficulty.value = QuizDifficulty.EASY // Force easy for these generated ones
        
        // Navigate to quiz tab
        _currentTab.value = BottomTab.QUIZ
    }

    fun generateFlashcardsFromCurrentStudyHelp() {
        val help = _currentStudyHelp.value ?: return
        val newFlashcards = mutableListOf<Flashcard>()
        
        newFlashcards.add(Flashcard(front = "Core Concept: ${help.subject}", back = help.shortExplanation))
        
        help.keyPoints.forEachIndexed { index, point ->
            newFlashcards.add(Flashcard(front = "Key Point ${index + 1} (${help.subject})", back = point))
        }
        
        newFlashcards.add(Flashcard(front = "Practice Task", back = help.practiceTask))
        
        _flashcards.value = newFlashcards
        _currentTab.value = BottomTab.FLASHCARDS
    }

    fun generateQuiz() {
        val difficulty = _selectedQuizDifficulty.value
        val subject = _selectedSubject.value
        
        _quizLoading.value = true
        _quizQuestions.value = emptyList() // clear old questions
        _quizScore.value = null
        
        viewModelScope.launch {
            try {
                val request = QuizRequest(
                    subject = subject,
                    difficulty = difficulty.label,
                    questionCount = difficulty.questionCount
                )
                val response = RetrofitInstance.api.generateQuiz(request)
                
                _currentQuizTitle.value = "$subject ${difficulty.label} Quiz"
                _quizQuestions.value = response.questions
                _quizAnswers.value = List(response.questions.size) { "" }
                _quizScore.value = null
            } catch (e: Exception) {
                e.printStackTrace()
                // If it fails, fallback to a local mock just so it doesn't leave the user hanging
                val fallbackQuestions = mutableListOf<QuizQuestion>()
                for (i in 1..difficulty.questionCount) {
                    val options = listOf("Option A", "Option B", "Option C", "Option D")
                    fallbackQuestions.add(
                        QuizQuestion(
                            question = "[$subject - ${difficulty.label}] Sample Question $i?",
                            options = options,
                            answer = options.random()
                        )
                    )
                }
                _currentQuizTitle.value = "$subject ${difficulty.label} Quiz"
                _quizQuestions.value = fallbackQuestions
                _quizAnswers.value = List(fallbackQuestions.size) { "" }
                _quizScore.value = null
            } finally {
                _quizLoading.value = false
            }
        }
    }

    fun updateQuizAnswer(index: Int, answer: String) {
        val currentAnswers = _quizAnswers.value.toMutableList()
        if (index in currentAnswers.indices) {
            currentAnswers[index] = answer
            _quizAnswers.value = currentAnswers
        }
    }

    fun checkQuizScore() {
        val questions = _quizQuestions.value
        val answers = _quizAnswers.value
        
        if (questions.isNotEmpty() && answers.size == questions.size) {
            var score = 0
            for (i in questions.indices) {
                if (questions[i].answer == answers[i]) {
                    score++
                }
            }
            _quizScore.value = score
            
            // Save result to history
            viewModelScope.launch {
                quizResultDao.insert(
                    QuizResult(
                        title = _currentQuizTitle.value,
                        score = score,
                        totalQuestions = questions.size
                    )
                )
            }
        }
    }

    fun exportNotesToPdf(context: Context, uri: Uri, notesList: List<Note>) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val pdfDocument = PdfDocument()
                val paint = Paint()
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                
                var page = pdfDocument.startPage(pageInfo)
                var canvas = page.canvas
                var yPosition = 50f
                val leftMargin = 50f
                
                paint.textSize = 24f
                paint.isFakeBoldText = true
                canvas.drawText("AI Study Assistant - Notes", leftMargin, yPosition, paint)
                yPosition += 40f
                
                paint.textSize = 14f
                paint.isFakeBoldText = false
                
                for (note in notesList) {
                    if (yPosition > 800f) {
                        pdfDocument.finishPage(page)
                        page = pdfDocument.startPage(pageInfo)
                        canvas = page.canvas
                        yPosition = 50f
                    }
                    
                    val textToDraw = "• " + note.content.replace("\n", " ")
                    val limit = if (textToDraw.length > 60) 60 else textToDraw.length
                    canvas.drawText(textToDraw.substring(0, limit) + if (textToDraw.length > 60) "..." else "", leftMargin, yPosition, paint)
                    yPosition += 30f
                }
                
                pdfDocument.finishPage(page)
                
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    pdfDocument.writeTo(outputStream)
                }
                pdfDocument.close()
                _saveNoteMessage.value = "PDF Exported Successfully!"
                delay(3000)
                _saveNoteMessage.value = null
            } catch (e: Exception) {
                e.printStackTrace()
                _saveNoteMessage.value = "Failed to export PDF: ${e.message}"
            }
        }
    }
}
