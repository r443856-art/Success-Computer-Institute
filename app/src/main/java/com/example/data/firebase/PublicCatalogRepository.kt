package com.example.data.firebase

import android.util.Log
import com.example.data.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PublicCatalogRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    private fun <T> observeQuery(
        query: Query,
        path: String,
        mapper: (Query) -> Flow<List<T>>
    ): Flow<List<T>> = mapper(query).catch { error ->
        val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        val ex = fsErr ?: (error as? Exception)
        if (ex != null && auth.currentUser != null) {
            handleFirestoreError(ex, OperationType.LIST, path)
        }
        Log.w("PublicCatalogRepo", "Error observing $path", fsErr ?: error)
        throw (fsErr ?: error)
    }

    // Helper overload for single-document-list extraction
    private fun observeSettingsList(): Flow<List<InstituteSettings>> = observeQuery(
        db.collection("institute_settings").whereEqualTo("publicFlag", true),
        "institute_settings"
    ) { q -> q.snapshots().map { it.toObjects(InstituteSettings::class.java, est) } }

    fun observeInstituteSettings(): Flow<InstituteSettings?> =
        observeSettingsList().map { it.firstOrNull() }

    fun observeCourses(isAdmin: Boolean): Flow<List<Course>> {
        val q = if (isAdmin) db.collection("courses")
        else db.collection("courses").whereEqualTo("published", true)
        return observeQuery(q, "courses") { query ->
            query.snapshots().map { it.toObjects(Course::class.java, est) }
        }
    }

    fun observeNotices(isAdmin: Boolean): Flow<List<Notice>> {
        val q = if (isAdmin) db.collection("notices")
        else db.collection("notices").whereEqualTo("published", true)
        return observeQuery(q, "notices") { query ->
            query.snapshots().map { it.toObjects(Notice::class.java, est) }
        }
    }

    fun observeScholarships(isAdmin: Boolean): Flow<List<Scholarship>> {
        val q = if (isAdmin) db.collection("scholarships")
        else db.collection("scholarships").whereEqualTo("published", true)
        return observeQuery(q, "scholarships") { query ->
            query.snapshots().map { it.toObjects(Scholarship::class.java, est) }
        }
    }

    fun observeGallery(isAdmin: Boolean): Flow<List<GalleryItem>> {
        val q = if (isAdmin) db.collection("gallery")
        else db.collection("gallery").whereEqualTo("published", true)
        return observeQuery(q, "gallery") { query ->
            query.snapshots().map { it.toObjects(GalleryItem::class.java, est) }
        }
    }

    fun observeReviews(isAdmin: Boolean): Flow<List<StudentReview>> {
        val q = if (isAdmin) db.collection("reviews")
        else db.collection("reviews").whereEqualTo("approved", true)
        return observeQuery(q, "reviews") { query ->
            query.snapshots().map { it.toObjects(StudentReview::class.java, est) }
        }
    }

    fun observeFaqs(isAdmin: Boolean): Flow<List<FaqItem>> {
        val q = if (isAdmin) db.collection("faqs")
        else db.collection("faqs").whereEqualTo("published", true)
        return observeQuery(q, "faqs") { query ->
            query.snapshots().map { it.toObjects(FaqItem::class.java, est) }
        }
    }

    fun observeAchievements(isAdmin: Boolean): Flow<List<Achievement>> {
        val q = if (isAdmin) db.collection("achievements")
        else db.collection("achievements").whereEqualTo("published", true)
        return observeQuery(q, "achievements") { query ->
            query.snapshots().map { it.toObjects(Achievement::class.java, est) }
        }
    }

    fun observeRoutines(isStaff: Boolean): Flow<List<ClassRoutine>> {
        val q = if (isStaff) db.collection("class_routines")
        else db.collection("class_routines").whereEqualTo("published", true)
        return observeQuery(q, "class_routines") { query ->
            query.snapshots().map { it.toObjects(ClassRoutine::class.java, est) }
        }
    }

    fun observeStudyMaterials(isStaff: Boolean): Flow<List<StudyMaterial>> {
        val q = if (isStaff) db.collection("study_materials")
        else db.collection("study_materials").whereEqualTo("published", true)
        return observeQuery(q, "study_materials") { query ->
            query.snapshots().map { it.toObjects(StudyMaterial::class.java, est) }
        }
    }

    fun observeDownloads(isAdmin: Boolean): Flow<List<DownloadItem>> {
        val q = if (isAdmin) db.collection("downloads")
        else db.collection("downloads").whereEqualTo("published", true)
        return observeQuery(q, "downloads") { query ->
            query.snapshots().map { it.toObjects(DownloadItem::class.java, est) }
        }
    }

    fun observeLegalPages(isAdmin: Boolean): Flow<List<LegalPage>> {
        val q = if (isAdmin) db.collection("legal_pages")
        else db.collection("legal_pages").whereEqualTo("publicFlag", true)
        return observeQuery(q, "legal_pages") { query ->
            query.snapshots().map { it.toObjects(LegalPage::class.java, est) }
        }
    }

    fun observeExams(isStaff: Boolean): Flow<List<Exam>> {
        val q = if (isStaff) db.collection("exams")
        else db.collection("exams").whereEqualTo("published", true)
        return observeQuery(q, "exams") { query ->
            query.snapshots().map { it.toObjects(Exam::class.java, est) }
        }
    }

    fun observeTypingLeaderboard(): Flow<List<TypingScore>> = observeQuery(
        db.collection("typing_scores").whereEqualTo("leaderboardPublic", true),
        "typing_scores"
    ) { query ->
        query.snapshots().map { snap ->
            snap.toObjects(TypingScore::class.java, est)
                .sortedByDescending { it.wpm }
                .take(25)
        }
    }

    suspend fun getExamQuestions(examId: String, isStaff: Boolean): Result<List<ExamQuestion>> {
        val path = "exams/$examId/questions"
        return try {
            require(examId.isNotBlank()) { "Exam ID required" }
            val q = if (isStaff) db.collection("exams").document(examId).collection("questions")
            else db.collection("exams").document(examId).collection("questions").whereEqualTo("published", true)
            val snap = q.get().await()
            Result.success(snap.toObjects(ExamQuestion::class.java, est))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun verifyCertificate(queryText: String): Result<Certificate?> {
        val clean = queryText.trim()
        if (clean.isEmpty()) return Result.success(null)
        return try {
            val byCert = db.collection("certificates")
                .whereEqualTo("publicVerifiable", true)
                .whereEqualTo("certificateNumber", clean)
                .get()
                .await()
                .toObjects(Certificate::class.java, est)
                .firstOrNull()
            if (byCert != null) return Result.success(byCert)

            val byStudent = db.collection("certificates")
                .whereEqualTo("publicVerifiable", true)
                .whereEqualTo("studentCode", clean)
                .get()
                .await()
                .toObjects(Certificate::class.java, est)
                .firstOrNull()
            Result.success(byStudent)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "certificates")
            Result.failure(e)
        }
    }

    suspend fun searchPublishedResults(
        studentCode: String,
        rollNumber: String,
        examId: String
    ): Result<List<ResultRecord>> {
        return try {
            val snap = db.collection("results")
                .whereEqualTo("published", true)
                .get()
                .await()
            val all = snap.toObjects(ResultRecord::class.java, est)
            val filtered = all.filter { rec ->
                val matchesStudent = studentCode.isBlank() || rec.studentCode.equals(studentCode.trim(), ignoreCase = true)
                val matchesRoll = rollNumber.isBlank() || rec.rollNumber.equals(rollNumber.trim(), ignoreCase = true)
                val matchesExam = examId.isBlank() || rec.examId.equals(examId.trim(), ignoreCase = true) || rec.examName.contains(examId.trim(), ignoreCase = true)
                matchesStudent && matchesRoll && matchesExam
            }
            Result.success(filtered)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "results")
            Result.failure(e)
        }
    }
}
