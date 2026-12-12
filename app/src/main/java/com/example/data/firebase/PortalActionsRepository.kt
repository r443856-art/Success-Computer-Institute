package com.example.data.firebase

import android.util.Log
import com.example.data.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class PortalActionsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> observeScoped(
        uid: String,
        path: String,
        queryBuilder: () -> Query,
        mapper: (com.google.firebase.firestore.QuerySnapshot) -> List<T>
    ): Flow<List<T>> = flow {
        require(uid.isNotBlank()) { "Authenticated UID required" }
        emitAll(
            queryBuilder().snapshots()
                .map(mapper)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val ex = fsErr ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    Log.w("PortalActionsRepo", "Error observing $path", fsErr ?: error)
                    throw (fsErr ?: error)
                }
        )
    }

    suspend fun ensureUserProfile(
        uid: String,
        email: String,
        displayName: String,
        photoUrl: String
    ): Result<UserProfile> {
        val path = "users/$uid"
        return try {
            require(uid.isNotBlank()) { "UID required" }
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val isBootstrappedAdmin = email.equals("r443856@gmail.com", ignoreCase = true) ||
                email.equals("scircsm@gmail.com", ignoreCase = true)

            if (!snap.exists()) {
                val role = if (isBootstrappedAdmin) "super_admin" else "student"
                val safeName = displayName.trim().ifBlank { email.substringBefore("@").ifBlank { "Student" } }.take(120)
                val payload = mapOf(
                    "userId" to uid,
                    "email" to email.take(200),
                    "displayName" to safeName,
                    "photoUrl" to photoUrl.take(1000),
                    "role" to role,
                    "studentCode" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(payload).await()
                if (isBootstrappedAdmin) {
                    db.collection("admins").document(uid).set(
                        mapOf(
                            "userId" to uid,
                            "email" to email.take(200),
                            "role" to "super_admin",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } else if (isBootstrappedAdmin) {
                val adminDoc = db.collection("admins").document(uid).get().await()
                if (!adminDoc.exists()) {
                    db.collection("admins").document(uid).set(
                        mapOf(
                            "userId" to uid,
                            "email" to email.take(200),
                            "role" to "super_admin",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            val finalSnap = userRef.get().await()
            val profile = finalSnap.toObject(UserProfile::class.java, est) ?: UserProfile(
                id = uid,
                userId = uid,
                email = email,
                displayName = displayName,
                photoUrl = photoUrl,
                role = if (isBootstrappedAdmin) "super_admin" else "student"
            )
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank()) { "UID required" }
        emitAll(
            db.collection("users").document(uid).snapshots()
                .map { it.toObject(UserProfile::class.java, est) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val ex = fsErr ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.GET, "users/$uid")
                    }
                    throw (fsErr ?: error)
                }
        )
    }

    fun observeMyAdmissions(uid: String) = observeScoped(
        uid, "admissions",
        { db.collection("admissions").whereEqualTo("userId", uid) },
        { it.toObjects(Admission::class.java, est) }
    )

    fun observeMyStudentRecords(uid: String) = observeScoped(
        uid, "students",
        { db.collection("students").whereEqualTo("userId", uid) },
        { it.toObjects(StudentRecord::class.java, est) }
    )

    fun observeMyAttendance(uid: String) = observeScoped(
        uid, "attendance",
        { db.collection("attendance").whereEqualTo("userId", uid) },
        { it.toObjects(AttendanceRecord::class.java, est) }
    )

    fun observeMyFees(uid: String) = observeScoped(
        uid, "fees",
        { db.collection("fees").whereEqualTo("userId", uid) },
        { it.toObjects(FeeRecord::class.java, est) }
    )

    fun observeMyExamAttempts(uid: String) = observeScoped(
        uid, "exam_attempts",
        { db.collection("exam_attempts").whereEqualTo("userId", uid) },
        { it.toObjects(ExamAttempt::class.java, est) }
    )

    fun observeMyResults(uid: String) = observeScoped(
        uid, "results",
        { db.collection("results").whereEqualTo("userId", uid) },
        { it.toObjects(ResultRecord::class.java, est) }
    )

    fun observeMyCertificates(uid: String) = observeScoped(
        uid, "certificates",
        { db.collection("certificates").whereEqualTo("userId", uid) },
        { it.toObjects(Certificate::class.java, est) }
    )

    fun observeMyScholarshipApps(uid: String) = observeScoped(
        uid, "scholarship_applications",
        { db.collection("scholarship_applications").whereEqualTo("userId", uid) },
        { it.toObjects(ScholarshipApplication::class.java, est) }
    )

    fun observeMyPracticeRegs(uid: String) = observeScoped(
        uid, "practice_registrations",
        { db.collection("practice_registrations").whereEqualTo("userId", uid) },
        { it.toObjects(PracticeRegistration::class.java, est) }
    )

    fun observeMyTypingScores(uid: String) = observeScoped(
        uid, "typing_scores",
        { db.collection("typing_scores").whereEqualTo("userId", uid) },
        { it.toObjects(TypingScore::class.java, est) }
    )

    fun observeMyFranchises(uid: String) = observeScoped(
        uid, "franchise_applications",
        { db.collection("franchise_applications").whereEqualTo("userId", uid) },
        { it.toObjects(FranchiseApplication::class.java, est) }
    )

    fun observeNotifications(uid: String, isAdmin: Boolean): Flow<List<NotificationItem>> = observeScoped(
        uid,
        "notifications",
        {
            if (isAdmin) db.collection("notifications")
            else db.collection("notifications").whereIn("targetUserId", listOf("ALL", uid))
        },
        { it.toObjects(NotificationItem::class.java, est) }
    )

    suspend fun lookupAdmissionStatus(appNumber: String, mobile: String): Result<Admission?> {
        return try {
            val uid = requireUserId()
            val snap = db.collection("admissions")
                .whereEqualTo("userId", uid)
                .get()
                .await()
            val match = snap.toObjects(Admission::class.java, est).firstOrNull {
                it.applicationNumber.equals(appNumber.trim(), ignoreCase = true) &&
                    it.mobile.trim() == mobile.trim()
            }
            Result.success(match)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "admissions")
            Result.failure(e)
        }
    }

    suspend fun submitAdmission(admission: Admission): Result<String> {
        val docId = "adm_${UUID.randomUUID().toString().take(12)}"
        val path = "admissions/$docId"
        return try {
            val uid = requireUserId()
            require(admission.fullName.isNotBlank()) { "Full name is required" }
            require(admission.fatherName.isNotBlank()) { "Father's name is required" }
            require(admission.mobile.trim().length >= 6) { "Valid mobile number is required" }
            require(admission.courseName.isNotBlank()) { "Course selection is required" }

            val appNum = "SCI-ADM-${(100000..999999).random()}"
            val payload = mapOf(
                "userId" to uid,
                "applicationNumber" to appNum,
                "fullName" to admission.fullName.trim().take(120),
                "fatherName" to admission.fatherName.trim().take(120),
                "motherName" to admission.motherName.trim().take(120),
                "dob" to admission.dob.trim().take(40),
                "gender" to admission.gender.trim().take(32),
                "mobile" to admission.mobile.trim().take(20),
                "whatsapp" to admission.whatsapp.trim().take(20),
                "email" to admission.email.trim().take(200),
                "photoUri" to admission.photoUri.take(1000),
                "address" to admission.address.trim().take(400),
                "village" to admission.village.trim().take(120),
                "postOffice" to admission.postOffice.trim().take(120),
                "policeStation" to admission.policeStation.trim().take(120),
                "district" to admission.district.trim().take(120),
                "state" to admission.state.trim().take(120),
                "pinCode" to admission.pinCode.trim().take(20),
                "qualification" to admission.qualification.trim().take(160),
                "previousSchool" to admission.previousSchool.trim().take(200),
                "courseId" to admission.courseId.take(128),
                "courseName" to admission.courseName.trim().take(160),
                "batch" to admission.batch.trim().ifBlank { "Morning" }.take(80),
                "admissionDate" to admission.admissionDate.trim().take(40),
                "notes" to admission.notes.trim().take(1000),
                "status" to "SUBMITTED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("admissions").document(docId).set(payload).await()
            Result.success(appNum)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitFranchiseApplication(app: FranchiseApplication): Result<Unit> {
        val docId = "fr_${UUID.randomUUID().toString().take(12)}"
        val path = "franchise_applications/$docId"
        return try {
            val uid = requireUserId()
            require(app.applicantName.isNotBlank()) { "Applicant name is required" }
            require(app.mobile.trim().length >= 6) { "Valid mobile number is required" }
            require(app.proposedCenterName.isNotBlank()) { "Proposed center name is required" }
            require(app.proposedLocation.isNotBlank()) { "Proposed location is required" }

            val payload = mapOf(
                "userId" to uid,
                "franchiseId" to "",
                "applicantName" to app.applicantName.trim().take(120),
                "fatherName" to app.fatherName.trim().take(120),
                "mobile" to app.mobile.trim().take(20),
                "whatsapp" to app.whatsapp.trim().take(20),
                "email" to app.email.trim().take(200),
                "address" to app.address.trim().take(400),
                "village" to app.village.trim().take(120),
                "postOffice" to app.postOffice.trim().take(120),
                "district" to app.district.trim().take(120),
                "state" to app.state.trim().take(120),
                "pinCode" to app.pinCode.trim().take(20),
                "qualification" to app.qualification.trim().take(160),
                "occupation" to app.occupation.trim().take(160),
                "proposedCenterName" to app.proposedCenterName.trim().take(200),
                "proposedLocation" to app.proposedLocation.trim().take(240),
                "roomsCount" to app.roomsCount.coerceIn(0, 100),
                "computersCount" to app.computersCount.coerceIn(0, 500),
                "infrastructure" to app.infrastructure.trim().take(1000),
                "investmentCapacity" to app.investmentCapacity.trim().take(120),
                "reason" to app.reason.trim().take(1500),
                "status" to "PENDING",
                "internalNotes" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("franchise_applications").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitScholarshipApplication(app: ScholarshipApplication): Result<Unit> {
        val docId = "schapp_${UUID.randomUUID().toString().take(12)}"
        val path = "scholarship_applications/$docId"
        return try {
            val uid = requireUserId()
            require(app.applicantName.isNotBlank()) { "Applicant name required" }
            require(app.mobile.trim().length >= 6) { "Valid mobile required" }
            val payload = mapOf(
                "userId" to uid,
                "scholarshipId" to app.scholarshipId.ifBlank { "general" }.take(128),
                "scholarshipTitle" to app.scholarshipTitle.ifBlank { "SCI Merit Scholarship" }.take(160),
                "applicantName" to app.applicantName.trim().take(120),
                "mobile" to app.mobile.trim().take(20),
                "email" to app.email.trim().take(200),
                "qualification" to app.qualification.trim().take(160),
                "marksPercent" to app.marksPercent.trim().take(30),
                "statement" to app.statement.trim().take(1500),
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("scholarship_applications").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitContactMessage(msg: ContactMessage): Result<Unit> {
        val docId = "msg_${UUID.randomUUID().toString().take(12)}"
        val path = "contact_messages/$docId"
        return try {
            val uid = requireUserId()
            require(msg.name.isNotBlank()) { "Name required" }
            require(msg.mobile.trim().length >= 6) { "Mobile required" }
            require(msg.subject.isNotBlank()) { "Subject required" }
            require(msg.message.isNotBlank()) { "Message required" }
            val payload = mapOf(
                "userId" to uid,
                "name" to msg.name.trim().take(120),
                "mobile" to msg.mobile.trim().take(20),
                "email" to msg.email.trim().take(200),
                "subject" to msg.subject.trim().take(200),
                "message" to msg.message.trim().take(2000),
                "status" to "NEW",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("contact_messages").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitReview(review: StudentReview): Result<Unit> {
        val docId = "rev_${UUID.randomUUID().toString().take(12)}"
        val path = "reviews/$docId"
        return try {
            val uid = requireUserId()
            require(review.studentName.isNotBlank()) { "Name required" }
            require(review.comment.trim().length >= 3) { "Review comment too short" }
            val payload = mapOf(
                "userId" to uid,
                "studentName" to review.studentName.trim().take(120),
                "courseName" to review.courseName.ifBlank { "Computer Course" }.take(160),
                "rating" to review.rating.coerceIn(1, 5),
                "comment" to review.comment.trim().take(1000),
                "reviewDate" to review.reviewDate.take(40),
                "approved" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("reviews").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitExamAttempt(attempt: ExamAttempt): Result<Unit> {
        val docId = "att_${UUID.randomUUID().toString().take(12)}"
        val path = "exam_attempts/$docId"
        return try {
            val uid = requireUserId()
            val payload = mapOf(
                "userId" to uid,
                "studentCode" to attempt.studentCode.take(64),
                "studentName" to attempt.studentName.take(120),
                "examId" to attempt.examId.take(128),
                "examTitle" to attempt.examTitle.take(160),
                "courseName" to attempt.courseName.take(160),
                "subject" to attempt.subject.take(120),
                "totalQuestions" to attempt.totalQuestions.coerceIn(0, 500),
                "correctCount" to attempt.correctCount.coerceIn(0, 500),
                "wrongCount" to attempt.wrongCount.coerceIn(0, 500),
                "unansweredCount" to attempt.unansweredCount.coerceIn(0, 500),
                "totalMarks" to attempt.totalMarks.coerceAtLeast(0.0),
                "obtainedMarks" to attempt.obtainedMarks.coerceAtLeast(-500.0),
                "percentage" to attempt.percentage.coerceIn(0.0, 100.0),
                "grade" to attempt.grade.ifBlank { "C" }.take(20),
                "passed" to attempt.passed,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("exam_attempts").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveTypingScore(score: TypingScore): Result<Unit> {
        val docId = "typ_${UUID.randomUUID().toString().take(12)}"
        val path = "typing_scores/$docId"
        return try {
            val uid = requireUserId()
            val payload = mapOf(
                "userId" to uid,
                "studentName" to score.studentName.trim().ifBlank { "Student" }.take(120),
                "language" to if (score.language == "BENGALI") "BENGALI" else "ENGLISH",
                "difficulty" to score.difficulty.ifBlank { "Beginner" }.take(40),
                "mode" to score.mode.ifBlank { "Paragraph" }.take(40),
                "durationSeconds" to score.durationSeconds.coerceIn(10, 3600),
                "wpm" to score.wpm.coerceIn(0, 400),
                "cpm" to score.cpm.coerceIn(0, 2000),
                "accuracy" to score.accuracy.coerceIn(0, 100),
                "correctWords" to score.correctWords.coerceAtLeast(0),
                "wrongWords" to score.wrongWords.coerceAtLeast(0),
                "score" to score.score.coerceAtLeast(0),
                "leaderboardPublic" to score.leaderboardPublic,
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("typing_scores").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitPracticeRegistration(reg: PracticeRegistration): Result<String> {
        val docId = "prac_${UUID.randomUUID().toString().take(12)}"
        val path = "practice_registrations/$docId"
        return try {
            val uid = requireUserId()
            require(reg.studentName.isNotBlank()) { "Student name required" }
            require(reg.mobile.trim().length >= 6) { "Mobile number required" }
            val cardNo = "SCI-LPC-${(10000..99999).random()}"
            val payload = mapOf(
                "userId" to uid,
                "studentName" to reg.studentName.trim().take(120),
                "mobile" to reg.mobile.trim().take(20),
                "courseName" to reg.courseName.ifBlank { "DCA" }.take(160),
                "cardNumber" to cardNo,
                "preferredSlot" to reg.preferredSlot.take(80),
                "practiceFocus" to reg.practiceFocus.take(200),
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("practice_registrations").document(docId).set(payload).await()
            Result.success(cardNo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val path = "notifications/$notificationId"
        return try {
            requireUserId()
            db.collection("notifications").document(notificationId)
                .update("readFlag", true)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
