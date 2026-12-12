package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.firebase.AdminManagementRepository
import com.example.data.firebase.PortalActionsRepository
import com.example.data.firebase.PublicCatalogRepository
import com.example.data.model.Exam
import com.example.data.model.ExamQuestion
import com.example.data.model.UiState
import com.example.data.seed.InstituteDefaults
import com.example.ui.components.InstituteDrawerContent
import com.example.ui.components.InstituteNavigationBar
import com.example.ui.components.InstituteTopBar
import com.example.ui.navigation.AppDestination
import com.example.ui.screens.*
import com.example.ui.theme.SuccessInstituteTheme
import com.example.viewmodel.InstituteViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val credentialManager = remember(context) { CredentialManager.create(context) }

            var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
            DisposableEffect(Unit) {
                val listener = FirebaseAuth.AuthStateListener { auth ->
                    currentUser = auth.currentUser
                }
                Firebase.auth.addAuthStateListener(listener)
                onDispose { Firebase.auth.removeAuthStateListener(listener) }
            }

            val user = currentUser
            if (user == null) {
                SuccessInstituteTheme(darkTheme = false) {
                    AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
                }
            } else {
                key(user.uid) {
                    AuthenticatedInstituteApp(
                        user = user,
                        onSignOut = {
                            signOutUser(credentialManager, scope) {
                                currentUser = null
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedInstituteApp(
    user: FirebaseUser,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val dbId = remember(context) { context.getString(R.string.firestore_database_id) }
    val viewModel: InstituteViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val db = Firebase.firestore(dbId)
                val auth = Firebase.auth
                InstituteViewModel(
                    publicRepo = PublicCatalogRepository(db, auth),
                    portalRepo = PortalActionsRepository(db, auth),
                    adminRepo = AdminManagementRepository(db, auth),
                    currentUserId = user.uid,
                    currentUserEmail = user.email.orEmpty(),
                    currentUserDisplayName = user.displayName.orEmpty(),
                    currentUserPhotoUrl = user.photoUrl?.toString().orEmpty()
                )
            }
        }
    )

    val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isStaff by viewModel.isStaff.collectAsStateWithLifecycle()

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val notices by viewModel.notices.collectAsStateWithLifecycle()
    val scholarships by viewModel.scholarships.collectAsStateWithLifecycle()
    val gallery by viewModel.gallery.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val faqs by viewModel.faqs.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    val studyMaterials by viewModel.studyMaterials.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val legalPages by viewModel.legalPages.collectAsStateWithLifecycle()
    val exams by viewModel.exams.collectAsStateWithLifecycle()
    val typingLeaderboard by viewModel.typingLeaderboard.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()

    val myAdmissionsState by viewModel.myAdmissions.collectAsStateWithLifecycle()
    val myStudentsState by viewModel.myStudentRecords.collectAsStateWithLifecycle()
    val myAttendanceState by viewModel.myAttendance.collectAsStateWithLifecycle()
    val myFeesState by viewModel.myFees.collectAsStateWithLifecycle()
    val myAttemptsState by viewModel.myExamAttempts.collectAsStateWithLifecycle()
    val myResultsState by viewModel.myResults.collectAsStateWithLifecycle()
    val myCertsState by viewModel.myCertificates.collectAsStateWithLifecycle()
    val mySchAppsState by viewModel.myScholarshipApps.collectAsStateWithLifecycle()
    val myPracticeState by viewModel.myPracticeRegs.collectAsStateWithLifecycle()
    val myTypingState by viewModel.myTypingScores.collectAsStateWithLifecycle()
    val myFranchisesState by viewModel.myFranchises.collectAsStateWithLifecycle()

    val adminAdmissions by viewModel.adminAdmissions.collectAsStateWithLifecycle()
    val adminStudents by viewModel.adminStudents.collectAsStateWithLifecycle()
    val adminFranchises by viewModel.adminFranchises.collectAsStateWithLifecycle()
    val adminFees by viewModel.adminFees.collectAsStateWithLifecycle()
    val adminAttendance by viewModel.adminAttendance.collectAsStateWithLifecycle()
    val adminResults by viewModel.adminResults.collectAsStateWithLifecycle()
    val adminCertificates by viewModel.adminCertificates.collectAsStateWithLifecycle()
    val adminSchApps by viewModel.adminScholarshipApps.collectAsStateWithLifecycle()
    val adminPracticeRegs by viewModel.adminPracticeRegs.collectAsStateWithLifecycle()
    val adminMessages by viewModel.adminMessages.collectAsStateWithLifecycle()
    val adminUsers by viewModel.adminUsers.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()
    val backStack = remember { mutableStateListOf<AppDestination>(AppDestination.Home) }
    val currentDest = backStack.lastOrNull() ?: AppDestination.Home

    var activeExam by remember { mutableStateOf<Exam?>(null) }
    var activeExamQuestions by remember { mutableStateOf<List<ExamQuestion>>(emptyList()) }

    fun navigateTo(dest: AppDestination) {
        drawerScope.launch { drawerState.close() }
        if (dest is AppDestination.Home) {
            backStack.clear()
            backStack.add(AppDestination.Home)
        } else if (backStack.lastOrNull() != dest) {
            backStack.add(dest)
        }
    }

    fun navigateBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    val unreadCount = notifications.count { !it.readFlag }
    val topTitle = when (currentDest) {
        is AppDestination.Home -> "Home"
        is AppDestination.AboutUs -> "About Us"
        is AppDestination.AllCourses -> "All Courses"
        is AppDestination.CourseDetail -> "Course Details"
        is AppDestination.ElectricianCourse -> "Electrician Training"
        is AppDestination.OnlineAdmission -> "Online Admission"
        is AppDestination.Scholarship -> "Scholarships"
        is AppDestination.Gallery -> "Gallery"
        is AppDestination.NoticeBoard -> "Notice Board"
        is AppDestination.ExamAndResults -> "Exams & Results"
        is AppDestination.ExamPlayer -> "Live MCQ Exam"
        is AppDestination.CertificateVerify -> "Verify Certificate"
        is AppDestination.TypingPractice -> "Typing Practice"
        is AppDestination.StudyMaterials -> "Study Materials"
        is AppDestination.ComputerPractice -> "Practice Center"
        is AppDestination.Franchise -> "Franchise Partner"
        is AppDestination.ContactUs -> "Contact Us"
        is AppDestination.Faq -> "FAQ"
        is AppDestination.DownloadCenter -> "Download Center"
        is AppDestination.Achievements -> "Achievements"
        is AppDestination.LegalPolicy -> "Institute Policy"
        is AppDestination.Search -> "Search"
        is AppDestination.Notifications -> "Notifications"
        is AppDestination.StudentPortal -> "Student Portal"
        is AppDestination.AdminDashboard -> if (isAdmin) "Admin Dashboard" else "Teacher Panel"
    }

    SuccessInstituteTheme(darkTheme = darkTheme) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                InstituteDrawerContent(
                    current = currentDest,
                    language = language,
                    isAdmin = isAdmin,
                    isStaff = isStaff,
                    userEmail = viewModel.currentUserEmail,
                    userName = viewModel.currentUserDisplayName,
                    onNavigate = ::navigateTo,
                    onSignOut = onSignOut
                )
            }
        ) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    InstituteTopBar(
                        title = topTitle,
                        canNavigateBack = backStack.size > 1,
                        onNavigateBack = ::navigateBack,
                        onOpenDrawer = { drawerScope.launch { drawerState.open() } },
                        onOpenSearch = { navigateTo(AppDestination.Search) },
                        onOpenNotifications = { navigateTo(AppDestination.Notifications) },
                        unreadCount = unreadCount,
                        language = language,
                        onToggleLanguage = viewModel::toggleLanguage,
                        darkTheme = darkTheme,
                        onToggleTheme = viewModel::toggleTheme,
                        logoUri = settings.logoUri
                    )
                },
                bottomBar = {
                    if (currentDest !is AppDestination.ExamPlayer) {
                        InstituteNavigationBar(
                            current = currentDest,
                            language = language,
                            onNavigate = ::navigateTo
                        )
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    val myAdmissions = (myAdmissionsState as? UiState.Success)?.data.orEmpty()
                    val myStudents = (myStudentsState as? UiState.Success)?.data.orEmpty()
                    val myAttendance = (myAttendanceState as? UiState.Success)?.data.orEmpty()
                    val myFees = (myFeesState as? UiState.Success)?.data.orEmpty()
                    val myAttempts = (myAttemptsState as? UiState.Success)?.data.orEmpty()
                    val myResults = (myResultsState as? UiState.Success)?.data.orEmpty()
                    val myCerts = (myCertsState as? UiState.Success)?.data.orEmpty()
                    val mySchApps = (mySchAppsState as? UiState.Success)?.data.orEmpty()
                    val myPractice = (myPracticeState as? UiState.Success)?.data.orEmpty()
                    val myTyping = (myTypingState as? UiState.Success)?.data.orEmpty()
                    val myFranchises = (myFranchisesState as? UiState.Success)?.data.orEmpty()

                    when (currentDest) {
                        is AppDestination.Home -> HomeScreen(
                            language = language,
                            settings = settings,
                            courses = courses,
                            scholarships = scholarships,
                            achievements = achievements,
                            notices = notices,
                            gallery = gallery,
                            reviews = reviews,
                            userName = viewModel.currentUserDisplayName,
                            onNavigate = ::navigateTo,
                            onSubmitReview = viewModel::submitReview
                        )

                        is AppDestination.AboutUs -> AboutUsScreen(
                            settings = settings,
                            achievements = achievements,
                            onBack = ::navigateBack
                        )

                        is AppDestination.AllCourses -> AllCoursesScreen(
                            courses = courses,
                            initialCategory = currentDest.categoryFilter,
                            onOpenCourse = { navigateTo(AppDestination.CourseDetail(it.id)) },
                            onApplyCourse = { navigateTo(AppDestination.OnlineAdmission(it.id)) },
                            onEnquireCourse = { navigateTo(AppDestination.ContactUs) },
                            onBack = ::navigateBack
                        )

                        is AppDestination.CourseDetail -> {
                            val course = courses.firstOrNull { it.id == currentDest.courseId } ?: courses.first()
                            CourseDetailScreen(
                                course = course,
                                onApply = { navigateTo(AppDestination.OnlineAdmission(it.id)) },
                                onEnquire = { navigateTo(AppDestination.ContactUs) },
                                onBack = ::navigateBack
                            )
                        }

                        is AppDestination.ElectricianCourse -> ElectricianCourseScreen(
                            course = courses.firstOrNull { it.id == "electrician" } ?: InstituteDefaults.courses.first { it.id == "electrician" },
                            onApply = { navigateTo(AppDestination.OnlineAdmission("electrician")) },
                            onEnquire = viewModel::submitContactMessage,
                            onBack = ::navigateBack
                        )

                        is AppDestination.OnlineAdmission -> OnlineAdmissionScreen(
                            courses = courses,
                            preselectedCourse = currentDest.preselectedCourse,
                            myAdmissions = myAdmissions,
                            userEmail = viewModel.currentUserEmail,
                            userName = viewModel.currentUserDisplayName,
                            onSubmitAdmission = viewModel::submitAdmission,
                            onLookupAdmission = viewModel::lookupAdmission,
                            onBack = ::navigateBack
                        )

                        is AppDestination.Scholarship -> ScholarshipScreen(
                            scholarships = scholarships,
                            myApps = mySchApps,
                            userName = viewModel.currentUserDisplayName,
                            userEmail = viewModel.currentUserEmail,
                            onSubmitApplication = viewModel::submitScholarshipApp,
                            onBack = ::navigateBack
                        )

                        is AppDestination.Gallery -> GalleryScreen(
                            itemsList = gallery,
                            onBack = ::navigateBack
                        )

                        is AppDestination.NoticeBoard -> NoticeBoardScreen(
                            notices = notices,
                            onBack = ::navigateBack
                        )

                        is AppDestination.ExamAndResults -> ExamAndResultsScreen(
                            exams = exams,
                            myAttempts = myAttempts,
                            myResults = myResults,
                            onStartExam = { exam, count ->
                                val adjusted = exam.copy(questionCount = count)
                                viewModel.loadExamQuestions(adjusted) { qList ->
                                    activeExam = adjusted
                                    activeExamQuestions = qList
                                    navigateTo(AppDestination.ExamPlayer(exam.id))
                                }
                            },
                            onSearchResults = viewModel::searchResults,
                            onBack = ::navigateBack
                        )

                        is AppDestination.ExamPlayer -> {
                            val ex = activeExam ?: exams.first()
                            val qList = activeExamQuestions.ifEmpty { InstituteDefaults.questionsForExam(ex.questionCount) }
                            val st = myStudents.firstOrNull()
                            ExamPlayerScreen(
                                exam = ex,
                                questions = qList,
                                studentName = st?.fullName ?: viewModel.currentUserDisplayName,
                                studentCode = st?.studentCode ?: "SCI-GUEST",
                                onSubmitAttempt = viewModel::submitExamAttempt,
                                onExit = ::navigateBack
                            )
                        }

                        is AppDestination.CertificateVerify -> CertificateVerifyScreen(
                            prefillCert = currentDest.prefillCert,
                            onVerify = viewModel::verifyCertificate,
                            onBack = ::navigateBack
                        )

                        is AppDestination.TypingPractice -> TypingPracticeScreen(
                            leaderboard = typingLeaderboard,
                            myScores = myTyping,
                            studentName = myStudents.firstOrNull()?.fullName ?: viewModel.currentUserDisplayName,
                            onSaveScore = viewModel::saveTypingScore,
                            onBack = ::navigateBack
                        )

                        is AppDestination.StudyMaterials -> StudyMaterialsScreen(
                            materials = studyMaterials,
                            onBack = ::navigateBack
                        )

                        is AppDestination.ComputerPractice -> ComputerPracticeScreen(
                            myPracticeRegs = myPractice,
                            userName = viewModel.currentUserDisplayName,
                            onRegisterPractice = viewModel::submitPracticeRegistration,
                            onBack = ::navigateBack
                        )

                        is AppDestination.Franchise -> FranchiseScreen(
                            myFranchises = myFranchises,
                            userEmail = viewModel.currentUserEmail,
                            userName = viewModel.currentUserDisplayName,
                            onSubmitFranchise = viewModel::submitFranchise,
                            onBack = ::navigateBack
                        )

                        is AppDestination.ContactUs -> ContactUsScreen(
                            settings = settings,
                            onSendMessage = viewModel::submitContactMessage,
                            onBack = ::navigateBack
                        )

                        is AppDestination.Faq -> FaqScreen(faqs = faqs, onBack = ::navigateBack)
                        is AppDestination.DownloadCenter -> DownloadCenterScreen(downloads = downloads, onBack = ::navigateBack)
                        is AppDestination.Achievements -> AchievementsScreen(achievements = achievements, onBack = ::navigateBack)

                        is AppDestination.LegalPolicy -> LegalPolicyScreen(
                            legalPages = legalPages,
                            selectedSlug = currentDest.slug,
                            onSelectSlug = { slug ->
                                if (backStack.isNotEmpty()) {
                                    backStack[backStack.lastIndex] = AppDestination.LegalPolicy(slug)
                                }
                            },
                            onBack = ::navigateBack
                        )

                        is AppDestination.Search -> GlobalSearchScreen(
                            courses = courses,
                            notices = notices,
                            studyMaterials = studyMaterials,
                            faqs = faqs,
                            downloads = downloads,
                            achievements = achievements,
                            onNavigate = ::navigateTo,
                            onBack = ::navigateBack
                        )

                        is AppDestination.Notifications -> NotificationsScreen(
                            notifications = notifications,
                            onMarkRead = viewModel::markNotificationRead,
                            onBack = ::navigateBack
                        )

                        is AppDestination.StudentPortal -> StudentPortalScreen(
                            settings = settings,
                            userName = viewModel.currentUserDisplayName,
                            userEmail = viewModel.currentUserEmail,
                            userPhotoUrl = viewModel.currentUserPhotoUrl,
                            studentRecords = myStudents,
                            myAdmissions = myAdmissions,
                            myAttendance = myAttendance,
                            myFees = myFees,
                            myResults = myResults,
                            myCertificates = myCerts,
                            myExamAttempts = myAttempts,
                            myTypingScores = myTyping,
                            routines = routines,
                            notices = notices,
                            onNavigate = ::navigateTo,
                            onSignOut = onSignOut,
                            onBack = ::navigateBack
                        )

                        is AppDestination.AdminDashboard -> {
                            if (!isStaff) {
                                LaunchedEffect(Unit) { navigateBack() }
                            } else {
                                AdminDashboardScreen(
                                    isAdmin = isAdmin,
                                    settings = settings,
                                    courses = courses,
                                    admissions = adminAdmissions,
                                    students = adminStudents,
                                    franchises = adminFranchises,
                                    fees = adminFees,
                                    attendance = adminAttendance,
                                    results = adminResults,
                                    certificates = adminCertificates,
                                    scholarshipsApps = adminSchApps,
                                    practiceRegs = adminPracticeRegs,
                                    messages = adminMessages,
                                    users = adminUsers,
                                    notices = notices,
                                    materials = studyMaterials,
                                    gallery = gallery,
                                    reviews = reviews,
                                    faqs = faqs,
                                    achievements = achievements,
                                    routines = routines,
                                    exams = exams,
                                    onUpdateAdmission = viewModel::adminUpdateAdmission,
                                    onSaveStudent = viewModel::adminSaveStudent,
                                    onDeleteDoc = viewModel::adminDeleteDoc,
                                    onUpdateFranchise = viewModel::adminUpdateFranchise,
                                    onMarkAttendance = viewModel::adminMarkAttendance,
                                    onSaveRoutine = viewModel::adminSaveRoutine,
                                    onSaveExam = viewModel::adminSaveExam,
                                    onSaveResult = viewModel::adminSaveResult,
                                    onIssueCertificate = viewModel::adminIssueCertificate,
                                    onSaveFee = viewModel::adminSaveFee,
                                    onSaveCourse = viewModel::adminSaveCourse,
                                    onSaveNotice = viewModel::adminSaveNotice,
                                    onSaveMaterial = viewModel::adminSaveMaterial,
                                    onSaveGallery = viewModel::adminSaveGallery,
                                    onApproveReview = viewModel::adminApproveReview,
                                    onSaveFaq = viewModel::adminSaveFaq,
                                    onSaveAchievement = viewModel::adminSaveAchievement,
                                    onSendNotification = viewModel::adminSendNotification,
                                    onUpdateSettings = viewModel::adminUpdateSettings,
                                    onAssignRole = viewModel::adminAssignRole,
                                    onUpdateMessageStatus = viewModel::adminUpdateMessageStatus,
                                    onUpdatePracticeStatus = viewModel::adminUpdatePracticeStatus,
                                    onUpdateScholarshipApp = viewModel::adminUpdateScholarshipApp,
                                    onSyncDefaults = viewModel::syncDefaultsToCloud,
                                    onBack = ::navigateBack
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
