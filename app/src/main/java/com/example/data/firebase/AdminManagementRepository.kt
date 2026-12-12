package com.example.data.firebase

import android.util.Log
import com.example.data.model.*
import com.example.data.seed.InstituteDefaults
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AdminManagementRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Admin authentication required")

    private fun <T> observeAdminCollection(
        collection: String,
        clazz: Class<T>
    ): Flow<List<T>> = db.collection(collection).snapshots()
        .map { it.toObjects(clazz, est) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            val ex = fsErr ?: (error as? Exception)
            if (ex != null && auth.currentUser != null) {
                handleFirestoreError(ex, OperationType.LIST, collection)
            }
            Log.w("AdminRepo", "Error observing $collection", fsErr ?: error)
            throw (fsErr ?: error)
        }

    fun observeAllAdmissions() = observeAdminCollection("admissions", Admission::class.java)
    fun observeAllStudents() = observeAdminCollection("students", StudentRecord::class.java)
    fun observeAllFranchises() = observeAdminCollection("franchise_applications", FranchiseApplication::class.java)
    fun observeAllFees() = observeAdminCollection("fees", FeeRecord::class.java)
    fun observeAllAttendance() = observeAdminCollection("attendance", AttendanceRecord::class.java)
    fun observeAllResults() = observeAdminCollection("results", ResultRecord::class.java)
    fun observeAllCertificates() = observeAdminCollection("certificates", Certificate::class.java)
    fun observeAllScholarshipApps() = observeAdminCollection("scholarship_applications", ScholarshipApplication::class.java)
    fun observeAllPracticeRegs() = observeAdminCollection("practice_registrations", PracticeRegistration::class.java)
    fun observeAllContactMessages() = observeAdminCollection("contact_messages", ContactMessage::class.java)
    fun observeAllUsers() = observeAdminCollection("users", UserProfile::class.java)
    fun observeAllExamAttempts() = observeAdminCollection("exam_attempts", ExamAttempt::class.java)

    suspend fun syncDefaultsToCloud(): Result<Unit> {
        return try {
            requireUid()
            val batch = db.batch()
            val settingsRef = db.collection("institute_settings").document("main")
            if (!settingsRef.get().await().exists()) {
                val s = InstituteDefaults.settings
                batch.set(settingsRef, mapOf(
                    "publicFlag" to true,
                    "instituteName" to s.instituteName,
                    "chairmanName" to s.chairmanName,
                    "chairmanQualification" to s.chairmanQualification,
                    "chairmanDesignation" to s.chairmanDesignation,
                    "chairmanMessage" to s.chairmanMessage,
                    "address" to s.address,
                    "phone" to s.phone,
                    "whatsapp" to s.whatsapp,
                    "email" to s.email,
                    "officeHours" to s.officeHours,
                    "logoUri" to s.logoUri,
                    "chairmanPhotoUri" to s.chairmanPhotoUri,
                    "facebookUrl" to s.facebookUrl,
                    "youtubeUrl" to s.youtubeUrl,
                    "instagramUrl" to s.instagramUrl,
                    "admissionBannerText" to s.admissionBannerText,
                    "updatedAt" to FieldValue.serverTimestamp()
                ))
            }
            if (db.collection("courses").limit(1).get().await().isEmpty) {
                InstituteDefaults.courses.forEach { c ->
                    batch.set(db.collection("courses").document(c.id), courseMap(c, isCreate = true))
                }
            }
            if (db.collection("notices").limit(1).get().await().isEmpty) {
                InstituteDefaults.notices.forEach { n ->
                    batch.set(db.collection("notices").document(n.id), noticeMap(n, isCreate = true))
                }
            }
            if (db.collection("scholarships").limit(1).get().await().isEmpty) {
                InstituteDefaults.scholarships.forEach { sc ->
                    batch.set(db.collection("scholarships").document(sc.id), scholarshipMap(sc, isCreate = true))
                }
            }
            if (db.collection("faqs").limit(1).get().await().isEmpty) {
                InstituteDefaults.faqs.forEach { f ->
                    batch.set(db.collection("faqs").document(f.id), faqMap(f, isCreate = true))
                }
            }
            if (db.collection("legal_pages").limit(1).get().await().isEmpty) {
                InstituteDefaults.legalPages.forEach { lp ->
                    batch.set(db.collection("legal_pages").document(lp.id), mapOf(
                        "slug" to lp.slug,
                        "title" to lp.title,
                        "content" to lp.content,
                        "publicFlag" to lp.publicFlag,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ))
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed_defaults")
            Result.failure(e)
        }
    }

    suspend fun saveCourse(course: Course): Result<Unit> {
        val docId = course.id.ifBlank { "crs_${UUID.randomUUID().toString().take(10)}" }
        return writeDoc("courses/$docId", course.id.isBlank()) { isCreate ->
            db.collection("courses").document(docId).let { ref ->
                if (isCreate) ref.set(courseMap(course, true)) else ref.update(courseMap(course, false))
            }
        }
    }

    private fun courseMap(c: Course, isCreate: Boolean): Map<String, Any> = buildMap {
        put("title", c.title.take(160))
        put("code", c.code.take(40))
        put("category", c.category)
        put("shortDescription", c.shortDescription.take(500))
        put("overview", c.overview.take(4000))
        put("duration", c.duration.take(80))
        put("eligibility", c.eligibility.take(300))
        put("fee", c.fee.coerceAtLeast(0))
        put("modules", c.modules.take(40))
        put("outcomes", c.outcomes.take(30))
        put("careers", c.careers.take(30))
        put("certificateInfo", c.certificateInfo.take(500))
        put("featured", c.featured)
        put("published", c.published)
        if (isCreate) put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    suspend fun deleteDocument(collection: String, docId: String): Result<Unit> {
        val path = "$collection/$docId"
        return try {
            requireUid()
            require(docId.isNotBlank()) { "Document ID required" }
            db.collection(collection).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAdmissionStatus(admission: Admission, newStatus: String): Result<Unit> {
        val path = "admissions/${admission.id}"
        return try {
            requireUid()
            db.collection("admissions").document(admission.id).update(
                mapOf("status" to newStatus, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            if (newStatus == "ADMITTED") {
                val studentCode = "SCI-${(1000..9999).random()}"
                val stId = "stu_${UUID.randomUUID().toString().take(10)}"
                db.collection("students").document(stId).set(
                    mapOf(
                        "userId" to admission.userId,
                        "studentCode" to studentCode,
                        "admissionNumber" to admission.applicationNumber,
                        "fullName" to admission.fullName.take(120),
                        "fatherName" to admission.fatherName.take(120),
                        "mobile" to admission.mobile.take(20),
                        "email" to admission.email.take(200),
                        "courseId" to admission.courseId.take(128),
                        "courseName" to admission.courseName.take(160),
                        "batch" to admission.batch.take(80),
                        "teacherName" to "Rahul SK",
                        "admissionDate" to admission.admissionDate.ifBlank { "2026-12-12" },
                        "startDate" to "2027-01-05",
                        "expiryDate" to "2027-12-31",
                        "progressPercent" to 5,
                        "active" to true,
                        "photoUri" to admission.photoUri.take(1000),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveStudent(student: StudentRecord): Result<Unit> {
        val isCreate = student.id.isBlank()
        val docId = student.id.ifBlank { "stu_${UUID.randomUUID().toString().take(10)}" }
        val payload = buildMap<String, Any> {
            put("userId", student.userId.ifBlank { requireUid() })
            put("studentCode", student.studentCode.ifBlank { "SCI-${(1000..9999).random()}" }.take(64))
            put("admissionNumber", student.admissionNumber.ifBlank { "ADM-${(10000..99999).random()}" }.take(64))
            put("fullName", student.fullName.trim().take(120))
            put("fatherName", student.fatherName.trim().take(120))
            put("mobile", student.mobile.trim().take(20))
            put("email", student.email.trim().take(200))
            put("courseId", student.courseId.take(128))
            put("courseName", student.courseName.trim().take(160))
            put("batch", student.batch.ifBlank { "Morning" }.take(80))
            put("teacherName", student.teacherName.ifBlank { "Rahul SK" }.take(120))
            put("admissionDate", student.admissionDate.take(40))
            put("startDate", student.startDate.take(40))
            put("expiryDate", student.expiryDate.take(40))
            put("progressPercent", student.progressPercent.coerceIn(0, 100))
            put("active", student.active)
            put("photoUri", student.photoUri.take(1000))
            if (isCreate) put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }
        return writeDoc("students/$docId", isCreate) {
            val ref = db.collection("students").document(docId)
            if (isCreate) ref.set(payload) else ref.update(payload)
        }
    }

    suspend fun updateFranchiseStatus(
        app: FranchiseApplication,
        newStatus: String,
        internalNotes: String
    ): Result<Unit> {
        val franchiseId = if (newStatus == "APPROVED" && app.franchiseId.isBlank()) {
            "SCI-FR-${(1000..9999).random()}"
        } else app.franchiseId
        return writeDoc("franchise_applications/${app.id}", false) {
            db.collection("franchise_applications").document(app.id).update(
                mapOf(
                    "status" to newStatus,
                    "franchiseId" to franchiseId,
                    "internalNotes" to internalNotes.take(1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
    }

    suspend fun saveNotice(notice: Notice): Result<Unit> {
        val isCreate = notice.id.isBlank()
        val docId = notice.id.ifBlank { "not_${UUID.randomUUID().toString().take(10)}" }
        return writeDoc("notices/$docId", isCreate) {
            val ref = db.collection("notices").document(docId)
            if (isCreate) ref.set(noticeMap(notice, true)) else ref.update(noticeMap(notice, false))
        }
    }

    private fun noticeMap(n: Notice, isCreate: Boolean): Map<String, Any> = buildMap {
        put("title", n.title.trim().take(200))
        put("category", n.category.ifBlank { "General Announcement" }.take(80))
        put("description", n.description.trim().take(3000))
        put("publishDate", n.publishDate.ifBlank { "2026-12-12" }.take(40))
        put("importantDate", n.importantDate.take(40))
        put("attachmentLabel", n.attachmentLabel.take(200))
        put("pinned", n.pinned)
        put("published", n.published)
        if (isCreate) put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    suspend fun saveScholarship(s: Scholarship): Result<Unit> {
        val isCreate = s.id.isBlank()
        val docId = s.id.ifBlank { "sch_${UUID.randomUUID().toString().take(10)}" }
        return writeDoc("scholarships/$docId", isCreate) {
            val ref = db.collection("scholarships").document(docId)
            if (isCreate) ref.set(scholarshipMap(s, true)) else ref.update(scholarshipMap(s, false))
        }
    }

    private fun scholarshipMap(s: Scholarship, isCreate: Boolean): Map<String, Any> = buildMap {
        put("title", s.title.trim().take(160))
        put("category", s.category.ifBlank { "Merit Scholarship" }.take(80))
        put("eligibility", s.eligibility.trim().take(500))
        put("prizeDetails", s.prizeDetails.trim().take(500))
        put("rules", s.rules.trim().take(2000))
        put("deadline", s.deadline.take(60))
        put("examDate", s.examDate.take(60))
        put("winnersNote", s.winnersNote.take(1000))
        put("published", s.published)
        if (isCreate) put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    suspend fun saveFaq(f: FaqItem): Result<Unit> {
        val isCreate = f.id.isBlank()
        val docId = f.id.ifBlank { "faq_${UUID.randomUUID().toString().take(10)}" }
        return writeDoc("faqs/$docId", isCreate) {
            val ref = db.collection("faqs").document(docId)
            if (isCreate) ref.set(faqMap(f, true)) else ref.update(faqMap(f, false))
        }
    }

    private fun faqMap(f: FaqItem, isCreate: Boolean): Map<String, Any> = buildMap {
        put("topic", f.topic.ifBlank { "Institute Information" }.take(100))
        put("question", f.question.trim().take(400))
        put("answer", f.answer.trim().take(3000))
        put("published", f.published)
        if (isCreate) put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    suspend fun saveCertificate(cert: Certificate): Result<Unit> {
        val isCreate = cert.id.isBlank()
        val docId = cert.id.ifBlank { "cert_${UUID.randomUUID().toString().take(10)}" }
        val certNo = cert.certificateNumber.ifBlank { "SCI-CERT-${(10000..99999).random()}" }
        val payload = buildMap<String, Any> {
            put("userId", cert.userId.ifBlank { requireUid() })
            put("certificateNumber", certNo.take(64))
            put("studentCode", cert.studentCode.trim().take(64))
            put("studentName", cert.studentName.trim().take(120))
            put("courseName", cert.courseName.trim().take(160))
            put("courseDuration", cert.courseDuration.ifBlank { "6 Months" }.take(80))
            put("issueDate", cert.issueDate.ifBlank { "2026-12-12" }.take(40))
            put("examResult", cert.examResult.take(80))
            put("status", cert.status)
            put("publicVerifiable", cert.publicVerifiable)
            if (isCreate) put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }
        return writeDoc("certificates/$docId", isCreate) {
            val ref = db.collection("certificates").document(docId)
            if (isCreate) ref.set(payload) else ref.update(payload)
        }
    }

    suspend fun saveResult(result: ResultRecord): Result<Unit> {
        val isCreate = result.id.isBlank()
        val docId = result.id.ifBlank { "res_${UUID.randomUUID().toString().take(10)}" }
        val payload = buildMap<String, Any> {
            put("userId", result.userId.ifBlank { requireUid() })
            put("studentCode", result.studentCode.trim().take(64))
            put("rollNumber", result.rollNumber.trim().take(64))
            put("studentName", result.studentName.trim().take(120))
            put("courseName", result.courseName.trim().take(160))
            put("examId", result.examId.ifBlank { "exam_general" }.take(128))
            put("examName", result.examName.trim().take(160))
            put("subject", result.subject.trim().take(120))
            put("totalMarks", result.totalMarks.coerceAtLeast(1))
            put("obtainedMarks", result.obtainedMarks.coerceIn(0, result.totalMarks.coerceAtLeast(1)))
            put("percentage", result.percentage.coerceIn(0.0, 100.0))
            put("grade", result.grade.ifBlank { "A" }.take(20))
            put("passed", result.passed)
            put("examDate", result.examDate.take(40))
            put("publishedDate", result.publishedDate.take(40))
            put("published", result.published)
            if (isCreate) put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }
        return writeDoc("results/$docId", isCreate) {
            val ref = db.collection("results").document(docId)
            if (isCreate) ref.set(payload) else ref.update(payload)
        }
    }

    suspend fun saveFeeRecord(fee: FeeRecord): Result<Unit> {
        val isCreate = fee.id.isBlank()
        val docId = fee.id.ifBlank { "fee_${UUID.randomUUID().toString().take(10)}" }
        val total = fee.admissionFee + fee.courseFee
        val due = (total - fee.paidFee).coerceAtLeast(0)
        val status = when {
            due == 0 && total > 0 -> "PAID"
            fee.paidFee > 0 -> "PARTIAL"
            else -> "DUE"
        }
        val payload = buildMap<String, Any> {
            put("userId", fee.userId.ifBlank { requireUid() })
            put("studentCode", fee.studentCode.trim().take(64))
            put("studentName", fee.studentName.trim().take(120))
            put("courseName", fee.courseName.trim().take(160))
            put("admissionFee", fee.admissionFee.coerceAtLeast(0))
            put("courseFee", fee.courseFee.coerceAtLeast(0))
            put("totalFee", total.coerceAtLeast(0))
            put("paidFee", fee.paidFee.coerceAtLeast(0))
            put("dueFee", due)
            put("status", status)
            put("lastPaymentDate", fee.lastPaymentDate.take(40))
            put("paymentMethod", fee.paymentMethod.ifBlank { "Cash" }.take(60))
            put("receiptNumber", fee.receiptNumber.ifBlank { "RCP-${(10000..99999).random()}" }.take(64))
            put("notes", fee.notes.take(500))
            if (isCreate) put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }
        return writeDoc("fees/$docId", isCreate) {
            val ref = db.collection("fees").document(docId)
            if (isCreate) ref.set(payload) else ref.update(payload)
        }
    }

    suspend fun markAttendance(record: AttendanceRecord): Result<Unit> {
        val docId = record.id.ifBlank { "att_${UUID.randomUUID().toString().take(10)}" }
        val payload = mapOf(
            "userId" to record.userId.ifBlank { requireUid() },
            "studentCode" to record.studentCode.trim().take(64),
            "studentName" to record.studentName.trim().take(120),
            "courseName" to record.courseName.trim().take(160),
            "batch" to record.batch.ifBlank { "Morning" }.take(80),
            "classDate" to record.classDate.ifBlank { "2026-12-12" }.take(40),
            "status" to if (record.status == "ABSENT") "ABSENT" else "PRESENT",
            "markedBy" to record.markedBy.ifBlank { "Admin" }.take(120),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return writeDoc("attendance/$docId", true) {
            db.collection("attendance").document(docId).set(payload)
        }
    }

    suspend fun saveClassRoutine(routine: ClassRoutine): Result<Unit> {
        val isCreate = routine.id.isBlank()
        val docId = routine.id.ifBlank { "rt_${UUID.randomUUID().toString().take(10)}" }
        val payload = buildMap<String, Any> {
            put("courseName", routine.courseName.trim().take(160))
            put("batch", routine.batch.trim().take(80))
            put("dayOfWeek", routine.dayOfWeek.trim().take(30))
            put("classDate", routine.classDate.take(40))
            put("startTime", routine.startTime.trim().take(30))
            put("endTime", routine.endTime.trim().take(30))
            put("subject", routine.subject.trim().take(120))
            put("teacherName", routine.teacherName.trim().take(120))
            put("room", routine.room.take(60))
            put("status", routine.status.ifBlank { "Scheduled" }.take(40))
            put("published", routine.published)
            if (isCreate) put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }
        return writeDoc("class_routines/$docId", isCreate) {
            val ref = db.collection("class_routines").document(docId)
            if (isCreate) ref.set(payload) else ref.update(payload)
        }
    }

    suspend fun saveExam(exam: Exam, questions: List<ExamQuestion>): Result<Unit> {
        val isCreate = exam.id.isBlank()
        val docId = exam.id.ifBlank { "ex_${UUID.randomUUID().toString().take(10)}" }
        val payload = buildMap<String, Any> {
            put("title", exam.title.trim().take(160))
            put("courseName", exam.courseName.trim().take(160))
            put("subject", exam.subject.trim().take(120))
            put("examType", exam.examType.ifBlank { "MCQ" }.take(60))
            put("durationMinutes", exam.durationMinutes.coerceIn(1, 360))
            put("totalMarks", exam.totalMarks.coerceIn(1, 1000))
            put("passingMarks", exam.passingMarks.coerceIn(0, 1000))
            put("negativeMarks", exam.negativeMarks.coerceIn(0.0, 50.0))
            put("questionCount", questions.size.coerceAtLeast(exam.questionCount))
            put("retakeAllowed", exam.retakeAllowed)
            put("published", exam.published)
            if (isCreate) put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }
        return try {
            requireUid()
            val ref = db.collection("exams").document(docId)
            if (isCreate) ref.set(payload).await() else ref.update(payload).await()
            questions.forEachIndexed { idx, q ->
                val qId = q.id.ifBlank { "q_${idx + 1}" }
                ref.collection("questions").document(qId).set(
                    mapOf(
                        "questionText" to q.questionText.trim().take(1000),
                        "options" to q.options.take(4).let { if (it.size == 4) it else listOf("A", "B", "C", "D") },
                        "correctIndex" to q.correctIndex.coerceIn(0, 3),
                        "marks" to q.marks.coerceIn(1, 20),
                        "published" to exam.published,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "exams/$docId")
            Result.failure(e)
        }
    }

    suspend fun saveStudyMaterial(m: StudyMaterial): Result<Unit> {
        val isCreate = m.id.isBlank()
        val docId = m.id.ifBlank { "mat_${UUID.randomUUID().toString().take(10)}" }
        val payload = buildMap<String, Any> {
            put("title", m.title.trim().take(200))
            put("category", m.category.ifBlank { "Computer Theory" }.take(80))
            put("courseName", m.courseName.trim().take(160))
            put("subject", m.subject.trim().take(120))
            put("materialType", m.materialType.ifBlank { "PDF" }.take(40))
            put("description", m.description.trim().take(1000))
            put("resourceUrl", m.resourceUrl.trim().take(1000))
            put("contentSummary", m.contentSummary.trim().take(4000))
            put("published", m.published)
            if (isCreate) put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }
        return writeDoc("study_materials/$docId", isCreate) {
            val ref = db.collection("study_materials").document(docId)
            if (isCreate) ref.set(payload) else ref.update(payload)
        }
    }

    suspend fun saveGalleryItem(g: GalleryItem): Result<Unit> {
        val isCreate = g.id.isBlank()
        val docId = g.id.ifBlank { "gal_${UUID.randomUUID().toString().take(10)}" }
        val payload = buildMap<String, Any> {
            put("title", g.title.trim().take(160))
            put("category", g.category.ifBlank { "Institute" }.take(80))
            put("mediaType", if (g.mediaType == "VIDEO") "VIDEO" else "IMAGE")
            put("mediaUrl", g.mediaUrl.trim().take(1000))
            put("caption", g.caption.trim().take(500))
            put("published", g.published)
            if (isCreate) put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }
        return writeDoc("gallery/$docId", isCreate) {
            val ref = db.collection("gallery").document(docId)
            if (isCreate) ref.set(payload) else ref.update(payload)
        }
    }

    suspend fun approveReview(reviewId: String, approved: Boolean): Result<Unit> =
        writeDoc("reviews/$reviewId", false) {
            db.collection("reviews").document(reviewId).update(
                mapOf("approved" to approved, "updatedAt" to FieldValue.serverTimestamp())
            )
        }

    suspend fun saveAchievement(a: Achievement): Result<Unit> {
        val isCreate = a.id.isBlank()
        val docId = a.id.ifBlank { "ach_${UUID.randomUUID().toString().take(10)}" }
        val payload = buildMap<String, Any> {
            put("title", a.title.trim().take(200))
            put("studentName", a.studentName.trim().take(120))
            put("category", a.category.ifBlank { "Topper Students" }.take(80))
            put("description", a.description.trim().take(1500))
            put("achievementDate", a.achievementDate.take(40))
            put("badgeLabel", a.badgeLabel.take(80))
            put("published", a.published)
            if (isCreate) put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }
        return writeDoc("achievements/$docId", isCreate) {
            val ref = db.collection("achievements").document(docId)
            if (isCreate) ref.set(payload) else ref.update(payload)
        }
    }

    suspend fun sendNotification(title: String, category: String, message: String, targetUid: String = "ALL"): Result<Unit> {
        val docId = "notif_${UUID.randomUUID().toString().take(10)}"
        val payload = mapOf(
            "targetUserId" to targetUid.ifBlank { "ALL" }.take(128),
            "title" to title.trim().take(200),
            "category" to category.ifBlank { "General" }.take(80),
            "message" to message.trim().take(1000),
            "readFlag" to false,
            "createdAt" to FieldValue.serverTimestamp()
        )
        return writeDoc("notifications/$docId", true) {
            db.collection("notifications").document(docId).set(payload)
        }
    }

    suspend fun updateSettings(s: InstituteSettings): Result<Unit> {
        val payload = mapOf(
            "publicFlag" to true,
            "instituteName" to s.instituteName.trim().take(200),
            "chairmanName" to s.chairmanName.trim().take(120),
            "chairmanQualification" to s.chairmanQualification.trim().take(120),
            "chairmanDesignation" to s.chairmanDesignation.trim().take(120),
            "chairmanMessage" to s.chairmanMessage.trim().take(3000),
            "address" to s.address.trim().take(400),
            "phone" to s.phone.trim().take(30),
            "whatsapp" to s.whatsapp.trim().take(30),
            "email" to s.email.trim().take(200),
            "officeHours" to s.officeHours.trim().take(200),
            "logoUri" to s.logoUri.take(1000),
            "chairmanPhotoUri" to s.chairmanPhotoUri.take(1000),
            "facebookUrl" to s.facebookUrl.take(500),
            "youtubeUrl" to s.youtubeUrl.take(500),
            "instagramUrl" to s.instagramUrl.take(500),
            "admissionBannerText" to s.admissionBannerText.trim().take(500),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return writeDoc("institute_settings/main", true) {
            db.collection("institute_settings").document("main").set(payload)
        }
    }

    suspend fun saveLegalPage(page: LegalPage): Result<Unit> {
        val docId = page.id.ifBlank { page.slug.ifBlank { "legal_${UUID.randomUUID().toString().take(8)}" } }
        val payload = mapOf(
            "slug" to page.slug.ifBlank { docId }.take(80),
            "title" to page.title.trim().take(160),
            "content" to page.content.trim().take(12000),
            "publicFlag" to true,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return writeDoc("legal_pages/$docId", true) {
            db.collection("legal_pages").document(docId).set(payload)
        }
    }

    suspend fun updatePracticeStatus(regId: String, status: String): Result<Unit> =
        writeDoc("practice_registrations/$regId", false) {
            db.collection("practice_registrations").document(regId).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            )
        }

    suspend fun updateScholarshipAppStatus(appId: String, status: String): Result<Unit> =
        writeDoc("scholarship_applications/$appId", false) {
            db.collection("scholarship_applications").document(appId).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            )
        }

    suspend fun updateContactMessageStatus(msgId: String, status: String): Result<Unit> =
        writeDoc("contact_messages/$msgId", false) {
            db.collection("contact_messages").document(msgId).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            )
        }

    suspend fun assignUserRole(targetUser: UserProfile, newRole: String): Result<Unit> {
        return try {
            requireUid()
            db.collection("users").document(targetUser.userId).update(
                mapOf("role" to newRole, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            if (newRole == "admin" || newRole == "super_admin") {
                db.collection("admins").document(targetUser.userId).set(
                    mapOf(
                        "userId" to targetUser.userId,
                        "email" to targetUser.email,
                        "role" to newRole,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                db.collection("teachers").document(targetUser.userId).delete().await()
            } else if (newRole == "teacher") {
                db.collection("teachers").document(targetUser.userId).set(
                    mapOf(
                        "userId" to targetUser.userId,
                        "email" to targetUser.email,
                        "role" to "teacher",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                db.collection("admins").document(targetUser.userId).delete().await()
            } else {
                db.collection("admins").document(targetUser.userId).delete().await()
                db.collection("teachers").document(targetUser.userId).delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${targetUser.userId}")
            Result.failure(e)
        }
    }

    private suspend fun writeDoc(
        path: String,
        isCreate: Boolean,
        taskBlock: (Boolean) -> com.google.android.gms.tasks.Task<Void>
    ): Result<Unit> {
        return try {
            requireUid()
            taskBlock(isCreate).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
