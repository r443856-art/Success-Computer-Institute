package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AdminManagementRepository
import com.example.data.firebase.PortalActionsRepository
import com.example.data.firebase.PublicCatalogRepository
import com.example.data.model.*
import com.example.data.seed.InstituteDefaults
import com.example.util.AppLanguage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class InstituteViewModel(
    private val publicRepo: PublicCatalogRepository,
    private val portalRepo: PortalActionsRepository,
    private val adminRepo: AdminManagementRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserDisplayName: String,
    val currentUserPhotoUrl: String
) : ViewModel() {

    private val _darkTheme = MutableStateFlow(false)
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

    private val _language = MutableStateFlow(AppLanguage.EN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    private val isBootstrappedAdmin =
        currentUserEmail.equals("r443856@gmail.com", ignoreCase = true) ||
            currentUserEmail.equals("scircsm@gmail.com", ignoreCase = true)

    private fun <T> Flow<T>.toUiState(tag: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w("InstituteVM:$tag", "Stream error", root)
                emit(UiState.Error(root.message ?: "Failed to load $tag"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val userProfile: StateFlow<UiState<UserProfile?>> =
        portalRepo.observeUserProfile(currentUserId).toUiState("userProfile")

    val isAdmin: StateFlow<Boolean> = userProfile
        .map { state ->
            val role = (state as? UiState.Success)?.data?.role
            isBootstrappedAdmin || role == "admin" || role == "super_admin"
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), isBootstrappedAdmin)

    val isTeacher: StateFlow<Boolean> = userProfile
        .map { state ->
            val role = (state as? UiState.Success)?.data?.role
            role == "teacher"
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val isStaff: StateFlow<Boolean> = combine(isAdmin, isTeacher) { a, t -> a || t }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), isBootstrappedAdmin)

    @OptIn(ExperimentalCoroutinesApi::class)
    val settings: StateFlow<InstituteSettings> = isAdmin.flatMapLatest { admin ->
        publicRepo.observeInstituteSettings()
            .catch { emit(null) }
    }.map { it ?: InstituteDefaults.settings }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), InstituteDefaults.settings)

    @OptIn(ExperimentalCoroutinesApi::class)
    val courses: StateFlow<List<Course>> = isAdmin.flatMapLatest { admin ->
        publicRepo.observeCourses(admin).catch { emit(emptyList()) }
    }.map { if (it.isEmpty()) InstituteDefaults.courses else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), InstituteDefaults.courses)

    @OptIn(ExperimentalCoroutinesApi::class)
    val notices: StateFlow<List<Notice>> = isAdmin.flatMapLatest { admin ->
        publicRepo.observeNotices(admin).catch { emit(emptyList()) }
    }.map { list ->
        val merged = if (list.isEmpty()) InstituteDefaults.notices else list
        merged.sortedByDescending { it.pinned }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), InstituteDefaults.notices)

    @OptIn(ExperimentalCoroutinesApi::class)
    val scholarships: StateFlow<List<Scholarship>> = isAdmin.flatMapLatest { admin ->
        publicRepo.observeScholarships(admin).catch { emit(emptyList()) }
    }.map { if (it.isEmpty()) InstituteDefaults.scholarships else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), InstituteDefaults.scholarships)

    @OptIn(ExperimentalCoroutinesApi::class)
    val gallery: StateFlow<List<GalleryItem>> = isAdmin.flatMapLatest { admin ->
        publicRepo.observeGallery(admin).catch { emit(emptyList()) }
    }.map { if (it.isEmpty()) InstituteDefaults.galleryItems else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), InstituteDefaults.galleryItems)

    @OptIn(ExperimentalCoroutinesApi::class)
    val reviews: StateFlow<List<StudentReview>> = isAdmin.flatMapLatest { admin ->
        publicRepo.observeReviews(admin).catch { emit(emptyList()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val faqs: StateFlow<List<FaqItem>> = isAdmin.flatMapLatest { admin ->
        publicRepo.observeFaqs(admin).catch { emit(emptyList()) }
    }.map { if (it.isEmpty()) InstituteDefaults.faqs else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), InstituteDefaults.faqs)

    @OptIn(ExperimentalCoroutinesApi::class)
    val achievements: StateFlow<List<Achievement>> = isAdmin.flatMapLatest { admin ->
        publicRepo.observeAchievements(admin).catch { emit(emptyList()) }
    }.map { if (it.isEmpty()) InstituteDefaults.achievements else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), InstituteDefaults.achievements)

    @OptIn(ExperimentalCoroutinesApi::class)
    val routines: StateFlow<List<ClassRoutine>> = isStaff.flatMapLatest { staff ->
        publicRepo.observeRoutines(staff).catch { emit(emptyList()) }
    }.map { if (it.isEmpty()) InstituteDefaults.classRoutines else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), InstituteDefaults.classRoutines)

    @OptIn(ExperimentalCoroutinesApi::class)
    val studyMaterials: StateFlow<List<StudyMaterial>> = isStaff.flatMapLatest { staff ->
        publicRepo.observeStudyMaterials(staff).catch { emit(emptyList()) }
    }.map { if (it.isEmpty()) InstituteDefaults.studyMaterials else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), InstituteDefaults.studyMaterials)

    @OptIn(ExperimentalCoroutinesApi::class)
    val downloads: StateFlow<List<DownloadItem>> = isAdmin.flatMapLatest { admin ->
        publicRepo.observeDownloads(admin).catch { emit(emptyList()) }
    }.map { if (it.isEmpty()) InstituteDefaults.downloads else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), InstituteDefaults.downloads)

    @OptIn(ExperimentalCoroutinesApi::class)
    val legalPages: StateFlow<List<LegalPage>> = isAdmin.flatMapLatest { admin ->
        publicRepo.observeLegalPages(admin).catch { emit(emptyList()) }
    }.map { if (it.isEmpty()) InstituteDefaults.legalPages else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), InstituteDefaults.legalPages)

    @OptIn(ExperimentalCoroutinesApi::class)
    val exams: StateFlow<List<Exam>> = isStaff.flatMapLatest { staff ->
        publicRepo.observeExams(staff).catch { emit(emptyList()) }
    }.map { if (it.isEmpty()) InstituteDefaults.sampleExams else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), InstituteDefaults.sampleExams)

    val typingLeaderboard: StateFlow<List<TypingScore>> = publicRepo.observeTypingLeaderboard()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // --- User-Scoped Student Portal Streams ---
    val myAdmissions = portalRepo.observeMyAdmissions(currentUserId).toUiState("myAdmissions")
    val myStudentRecords = portalRepo.observeMyStudentRecords(currentUserId).toUiState("myStudents")
    val myAttendance = portalRepo.observeMyAttendance(currentUserId).toUiState("myAttendance")
    val myFees = portalRepo.observeMyFees(currentUserId).toUiState("myFees")
    val myExamAttempts = portalRepo.observeMyExamAttempts(currentUserId).toUiState("myExamAttempts")
    val myResults = portalRepo.observeMyResults(currentUserId).toUiState("myResults")
    val myCertificates = portalRepo.observeMyCertificates(currentUserId).toUiState("myCertificates")
    val myScholarshipApps = portalRepo.observeMyScholarshipApps(currentUserId).toUiState("myScholarshipApps")
    val myPracticeRegs = portalRepo.observeMyPracticeRegs(currentUserId).toUiState("myPracticeRegs")
    val myTypingScores = portalRepo.observeMyTypingScores(currentUserId).toUiState("myTypingScores")
    val myFranchises = portalRepo.observeMyFranchises(currentUserId).toUiState("myFranchises")

    @OptIn(ExperimentalCoroutinesApi::class)
    val notifications: StateFlow<List<NotificationItem>> = isAdmin.flatMapLatest { admin ->
        portalRepo.observeNotifications(currentUserId, admin).catch { emit(emptyList()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // --- Admin-Only Streams (Strictly Gated Behind isAdmin / isStaff) ---
    @OptIn(ExperimentalCoroutinesApi::class)
    val adminAdmissions: StateFlow<List<Admission>> = isAdmin.flatMapLatest { admin ->
        if (admin) adminRepo.observeAllAdmissions().catch { emit(emptyList()) } else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminStudents: StateFlow<List<StudentRecord>> = isStaff.flatMapLatest { staff ->
        if (staff) adminRepo.observeAllStudents().catch { emit(emptyList()) } else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminFranchises: StateFlow<List<FranchiseApplication>> = isAdmin.flatMapLatest { admin ->
        if (admin) adminRepo.observeAllFranchises().catch { emit(emptyList()) } else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminFees: StateFlow<List<FeeRecord>> = isAdmin.flatMapLatest { admin ->
        if (admin) adminRepo.observeAllFees().catch { emit(emptyList()) } else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminAttendance: StateFlow<List<AttendanceRecord>> = isStaff.flatMapLatest { staff ->
        if (staff) adminRepo.observeAllAttendance().catch { emit(emptyList()) } else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminResults: StateFlow<List<ResultRecord>> = isStaff.flatMapLatest { staff ->
        if (staff) adminRepo.observeAllResults().catch { emit(emptyList()) } else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminCertificates: StateFlow<List<Certificate>> = isAdmin.flatMapLatest { admin ->
        if (admin) adminRepo.observeAllCertificates().catch { emit(emptyList()) } else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminScholarshipApps: StateFlow<List<ScholarshipApplication>> = isAdmin.flatMapLatest { admin ->
        if (admin) adminRepo.observeAllScholarshipApps().catch { emit(emptyList()) } else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminPracticeRegs: StateFlow<List<PracticeRegistration>> = isAdmin.flatMapLatest { admin ->
        if (admin) adminRepo.observeAllPracticeRegs().catch { emit(emptyList()) } else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminMessages: StateFlow<List<ContactMessage>> = isAdmin.flatMapLatest { admin ->
        if (admin) adminRepo.observeAllContactMessages().catch { emit(emptyList()) } else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminUsers: StateFlow<List<UserProfile>> = isAdmin.flatMapLatest { admin ->
        if (admin) adminRepo.observeAllUsers().catch { emit(emptyList()) } else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            portalRepo.ensureUserProfile(
                uid = currentUserId,
                email = currentUserEmail,
                displayName = currentUserDisplayName,
                photoUrl = currentUserPhotoUrl
            )
            if (isBootstrappedAdmin) {
                adminRepo.syncDefaultsToCloud()
            }
        }
    }

    fun toggleTheme() { _darkTheme.value = !_darkTheme.value }
    fun toggleLanguage() {
        _language.value = if (_language.value == AppLanguage.EN) AppLanguage.BN else AppLanguage.EN
    }

    fun notify(msg: String) {
        _snackbarMessage.tryEmit(msg)
    }

    // --- Actions ---
    fun submitAdmission(admission: Admission, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            portalRepo.submitAdmission(admission).fold(
                onSuccess = { appNum ->
                    notify("Admission submitted: $appNum")
                    onSuccess(appNum)
                },
                onFailure = { onError(it.localizedMessage ?: "Failed to submit admission") }
            )
        }
    }

    fun lookupAdmission(appNum: String, mobile: String, onResult: (Admission?) -> Unit) {
        viewModelScope.launch {
            portalRepo.lookupAdmissionStatus(appNum, mobile).fold(
                onSuccess = onResult,
                onFailure = { notify(it.localizedMessage ?: "Lookup failed"); onResult(null) }
            )
        }
    }

    fun submitFranchise(app: FranchiseApplication, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            portalRepo.submitFranchiseApplication(app).fold(
                onSuccess = { notify("Franchise application submitted!"); onSuccess() },
                onFailure = { onError(it.localizedMessage ?: "Failed to submit application") }
            )
        }
    }

    fun submitScholarshipApp(app: ScholarshipApplication, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            portalRepo.submitScholarshipApplication(app).fold(
                onSuccess = { notify("Scholarship application submitted!"); onSuccess() },
                onFailure = { onError(it.localizedMessage ?: "Submission failed") }
            )
        }
    }

    fun submitContactMessage(msg: ContactMessage, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            portalRepo.submitContactMessage(msg).fold(
                onSuccess = { notify("Message sent to institute!"); onSuccess() },
                onFailure = { onError(it.localizedMessage ?: "Failed to send message") }
            )
        }
    }

    fun submitReview(review: StudentReview, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            portalRepo.submitReview(review).fold(
                onSuccess = { notify("Review submitted for admin approval."); onSuccess() },
                onFailure = { onError(it.localizedMessage ?: "Review failed") }
            )
        }
    }

    fun loadExamQuestions(exam: Exam, onLoaded: (List<ExamQuestion>) -> Unit) {
        viewModelScope.launch {
            publicRepo.getExamQuestions(exam.id, isStaff.value).fold(
                onSuccess = { cloud ->
                    if (cloud.isNotEmpty()) onLoaded(cloud)
                    else onLoaded(InstituteDefaults.questionsForExam(exam.questionCount))
                },
                onFailure = { onLoaded(InstituteDefaults.questionsForExam(exam.questionCount)) }
            )
        }
    }

    fun submitExamAttempt(attempt: ExamAttempt, onDone: () -> Unit) {
        viewModelScope.launch {
            portalRepo.submitExamAttempt(attempt).fold(
                onSuccess = { notify("Exam submitted & saved!"); onDone() },
                onFailure = { notify("Exam graded locally (sync error: ${it.localizedMessage})"); onDone() }
            )
        }
    }

    fun saveTypingScore(score: TypingScore) {
        viewModelScope.launch {
            portalRepo.saveTypingScore(score).fold(
                onSuccess = { notify("Typing score (${score.wpm} WPM) saved to leaderboard!") },
                onFailure = { notify(it.localizedMessage ?: "Could not save typing score") }
            )
        }
    }

    fun submitPracticeRegistration(reg: PracticeRegistration, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            portalRepo.submitPracticeRegistration(reg).fold(
                onSuccess = { card -> notify("Practice Card requested: $card"); onSuccess(card) },
                onFailure = { onError(it.localizedMessage ?: "Registration failed") }
            )
        }
    }

    fun verifyCertificate(query: String, onResult: (Certificate?, String?) -> Unit) {
        viewModelScope.launch {
            publicRepo.verifyCertificate(query).fold(
                onSuccess = { cert -> onResult(cert, null) },
                onFailure = { onResult(null, it.localizedMessage ?: "Verification failed") }
            )
        }
    }

    fun searchResults(studentCode: String, rollNumber: String, examId: String, onResult: (List<ResultRecord>, String?) -> Unit) {
        viewModelScope.launch {
            publicRepo.searchPublishedResults(studentCode, rollNumber, examId).fold(
                onSuccess = { list -> onResult(list, null) },
                onFailure = { onResult(emptyList(), it.localizedMessage ?: "Search failed") }
            )
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { portalRepo.markNotificationRead(id) }
    }

    // --- Admin Actions ---
    fun syncDefaultsToCloud() {
        viewModelScope.launch {
            adminRepo.syncDefaultsToCloud().fold(
                onSuccess = { notify("Catalog & Institute Defaults synced to cloud!") },
                onFailure = { notify(it.localizedMessage ?: "Sync failed") }
            )
        }
    }

    fun adminSaveCourse(c: Course) = runAdminAction("Course saved") { adminRepo.saveCourse(c) }
    fun adminDeleteDoc(col: String, id: String) = runAdminAction("Deleted item") { adminRepo.deleteDocument(col, id) }
    fun adminUpdateAdmission(adm: Admission, status: String) = runAdminAction("Admission updated to $status") { adminRepo.updateAdmissionStatus(adm, status) }
    fun adminSaveStudent(s: StudentRecord) = runAdminAction("Student saved") { adminRepo.saveStudent(s) }
    fun adminUpdateFranchise(app: FranchiseApplication, status: String, notes: String) = runAdminAction("Franchise updated") { adminRepo.updateFranchiseStatus(app, status, notes) }
    fun adminSaveNotice(n: Notice) = runAdminAction("Notice saved") { adminRepo.saveNotice(n) }
    fun adminSaveScholarship(s: Scholarship) = runAdminAction("Scholarship saved") { adminRepo.saveScholarship(s) }
    fun adminSaveFaq(f: FaqItem) = runAdminAction("FAQ saved") { adminRepo.saveFaq(f) }
    fun adminIssueCertificate(c: Certificate) = runAdminAction("Certificate saved") { adminRepo.saveCertificate(c) }
    fun adminSaveResult(r: ResultRecord) = runAdminAction("Result saved") { adminRepo.saveResult(r) }
    fun adminSaveFee(f: FeeRecord) = runAdminAction("Fee record saved") { adminRepo.saveFeeRecord(f) }
    fun adminMarkAttendance(a: AttendanceRecord) = runAdminAction("Attendance marked") { adminRepo.markAttendance(a) }
    fun adminSaveRoutine(r: ClassRoutine) = runAdminAction("Class routine saved") { adminRepo.saveClassRoutine(r) }
    fun adminSaveExam(e: Exam, q: List<ExamQuestion>) = runAdminAction("Exam saved") { adminRepo.saveExam(e, q) }
    fun adminSaveMaterial(m: StudyMaterial) = runAdminAction("Study material saved") { adminRepo.saveStudyMaterial(m) }
    fun adminSaveGallery(g: GalleryItem) = runAdminAction("Gallery item saved") { adminRepo.saveGalleryItem(g) }
    fun adminApproveReview(id: String, approved: Boolean) = runAdminAction(if (approved) "Review approved" else "Review hidden") { adminRepo.approveReview(id, approved) }
    fun adminSaveAchievement(a: Achievement) = runAdminAction("Achievement saved") { adminRepo.saveAchievement(a) }
    fun adminSendNotification(title: String, cat: String, msg: String, target: String) = runAdminAction("Notification sent") { adminRepo.sendNotification(title, cat, msg, target) }
    fun adminUpdateSettings(s: InstituteSettings) = runAdminAction("Settings updated") { adminRepo.updateSettings(s) }
    fun adminSaveLegalPage(p: LegalPage) = runAdminAction("Legal page saved") { adminRepo.saveLegalPage(p) }
    fun adminUpdatePracticeStatus(id: String, status: String) = runAdminAction("Practice status updated") { adminRepo.updatePracticeStatus(id, status) }
    fun adminUpdateScholarshipApp(id: String, status: String) = runAdminAction("Scholarship application updated") { adminRepo.updateScholarshipAppStatus(id, status) }
    fun adminUpdateMessageStatus(id: String, status: String) = runAdminAction("Message status updated") { adminRepo.updateContactMessageStatus(id, status) }
    fun adminAssignRole(u: UserProfile, role: String) = runAdminAction("Role updated to $role") { adminRepo.assignUserRole(u, role) }

    private fun runAdminAction(successMsg: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            block().fold(
                onSuccess = { notify(successMsg) },
                onFailure = { notify(it.localizedMessage ?: "Operation failed") }
            )
        }
    }
}
