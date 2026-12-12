package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val role: String = "student", // student, teacher, admin, super_admin
    val studentCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Course(
    @DocumentId val id: String = "",
    val title: String = "",
    val code: String = "",
    val category: String = "COMPUTER", // COMPUTER, OTHERS, ELECTRICIAN
    val shortDescription: String = "",
    val overview: String = "",
    val duration: String = "",
    val eligibility: String = "",
    val fee: Int = 0,
    val modules: List<String> = emptyList(),
    val outcomes: List<String> = emptyList(),
    val careers: List<String> = emptyList(),
    val certificateInfo: String = "",
    val featured: Boolean = false,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Admission(
    @DocumentId val id: String = "",
    val userId: String = "",
    val applicationNumber: String = "",
    val fullName: String = "",
    val fatherName: String = "",
    val motherName: String = "",
    val dob: String = "",
    val gender: String = "",
    val mobile: String = "",
    val whatsapp: String = "",
    val email: String = "",
    val photoUri: String = "",
    val address: String = "",
    val village: String = "",
    val postOffice: String = "",
    val policeStation: String = "",
    val district: String = "",
    val state: String = "",
    val pinCode: String = "",
    val qualification: String = "",
    val previousSchool: String = "",
    val courseId: String = "",
    val courseName: String = "",
    val batch: String = "",
    val admissionDate: String = "",
    val notes: String = "",
    val status: String = "SUBMITTED", // SUBMITTED, PENDING, UNDER_REVIEW, APPROVED, REJECTED, ADMITTED
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentCode: String = "",
    val admissionNumber: String = "",
    val fullName: String = "",
    val fatherName: String = "",
    val mobile: String = "",
    val email: String = "",
    val courseId: String = "",
    val courseName: String = "",
    val batch: String = "",
    val teacherName: String = "",
    val admissionDate: String = "",
    val startDate: String = "",
    val expiryDate: String = "",
    val progressPercent: Int = 0,
    val active: Boolean = true,
    val photoUri: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FranchiseApplication(
    @DocumentId val id: String = "",
    val userId: String = "",
    val franchiseId: String = "",
    val applicantName: String = "",
    val fatherName: String = "",
    val mobile: String = "",
    val whatsapp: String = "",
    val email: String = "",
    val address: String = "",
    val village: String = "",
    val postOffice: String = "",
    val district: String = "",
    val state: String = "",
    val pinCode: String = "",
    val qualification: String = "",
    val occupation: String = "",
    val proposedCenterName: String = "",
    val proposedLocation: String = "",
    val roomsCount: Int = 0,
    val computersCount: Int = 0,
    val infrastructure: String = "",
    val investmentCapacity: String = "",
    val reason: String = "",
    val status: String = "PENDING", // PENDING, UNDER_REVIEW, CONTACTED, APPROVED, REJECTED
    val internalNotes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Exam(
    @DocumentId val id: String = "",
    val title: String = "",
    val courseName: String = "",
    val subject: String = "",
    val examType: String = "MCQ",
    val durationMinutes: Int = 30,
    val totalMarks: Int = 50,
    val passingMarks: Int = 20,
    val negativeMarks: Double = 0.0,
    val questionCount: Int = 25,
    val retakeAllowed: Boolean = true,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamQuestion(
    @DocumentId val id: String = "",
    val questionText: String = "",
    val options: List<String> = listOf("", "", "", ""),
    val correctIndex: Int = 0,
    val marks: Int = 2,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentCode: String = "",
    val studentName: String = "",
    val examId: String = "",
    val examTitle: String = "",
    val courseName: String = "",
    val subject: String = "",
    val totalQuestions: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val unansweredCount: Int = 0,
    val totalMarks: Double = 0.0,
    val obtainedMarks: Double = 0.0,
    val percentage: Double = 0.0,
    val grade: String = "C",
    val passed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ResultRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentCode: String = "",
    val rollNumber: String = "",
    val studentName: String = "",
    val courseName: String = "",
    val examId: String = "",
    val examName: String = "",
    val subject: String = "",
    val totalMarks: Int = 100,
    val obtainedMarks: Int = 0,
    val percentage: Double = 0.0,
    val grade: String = "A",
    val passed: Boolean = true,
    val examDate: String = "",
    val publishedDate: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Certificate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val certificateNumber: String = "",
    val studentCode: String = "",
    val studentName: String = "",
    val courseName: String = "",
    val courseDuration: String = "",
    val issueDate: String = "",
    val examResult: String = "",
    val status: String = "VALID", // VALID, REVOKED
    val publicVerifiable: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Scholarship(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "",
    val eligibility: String = "",
    val prizeDetails: String = "",
    val rules: String = "",
    val deadline: String = "",
    val examDate: String = "",
    val winnersNote: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ScholarshipApplication(
    @DocumentId val id: String = "",
    val userId: String = "",
    val scholarshipId: String = "",
    val scholarshipTitle: String = "",
    val applicantName: String = "",
    val mobile: String = "",
    val email: String = "",
    val qualification: String = "",
    val marksPercent: String = "",
    val statement: String = "",
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Notice(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "Admission",
    val description: String = "",
    val publishDate: String = "",
    val importantDate: String = "",
    val attachmentLabel: String = "",
    val pinned: Boolean = false,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GalleryItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "Computer Lab",
    val mediaType: String = "IMAGE", // IMAGE, VIDEO
    val mediaUrl: String = "",
    val caption: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudentReview(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val courseName: String = "",
    val rating: Int = 5,
    val comment: String = "",
    val reviewDate: String = "",
    val approved: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentCode: String = "",
    val studentName: String = "",
    val courseName: String = "",
    val batch: String = "",
    val classDate: String = "",
    val status: String = "PRESENT", // PRESENT, ABSENT
    val markedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClassRoutine(
    @DocumentId val id: String = "",
    val courseName: String = "",
    val batch: String = "",
    val dayOfWeek: String = "",
    val classDate: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val subject: String = "",
    val teacherName: String = "",
    val room: String = "",
    val status: String = "Scheduled",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyMaterial(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "",
    val courseName: String = "",
    val subject: String = "",
    val materialType: String = "PDF", // PDF, VIDEO, NOTES, ASSIGNMENT, SYLLABUS
    val description: String = "",
    val resourceUrl: String = "",
    val contentSummary: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FeeRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentCode: String = "",
    val studentName: String = "",
    val courseName: String = "",
    val admissionFee: Int = 0,
    val courseFee: Int = 0,
    val totalFee: Int = 0,
    val paidFee: Int = 0,
    val dueFee: Int = 0,
    val status: String = "DUE", // PAID, PARTIAL, DUE
    val lastPaymentDate: String = "",
    val paymentMethod: String = "",
    val receiptNumber: String = "",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TypingScore(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val language: String = "ENGLISH", // ENGLISH, BENGALI
    val difficulty: String = "Beginner",
    val mode: String = "Paragraph",
    val durationSeconds: Int = 60,
    val wpm: Int = 0,
    val cpm: Int = 0,
    val accuracy: Int = 0,
    val correctWords: Int = 0,
    val wrongWords: Int = 0,
    val score: Int = 0,
    val leaderboardPublic: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PracticeRegistration(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val mobile: String = "",
    val courseName: String = "",
    val cardNumber: String = "",
    val preferredSlot: String = "",
    val practiceFocus: String = "",
    val status: String = "PENDING", // PENDING, ACTIVE, REVOKED
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContactMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val mobile: String = "",
    val email: String = "",
    val subject: String = "",
    val message: String = "",
    val status: String = "NEW", // NEW, REPLIED
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FaqItem(
    @DocumentId val id: String = "",
    val topic: String = "",
    val question: String = "",
    val answer: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Achievement(
    @DocumentId val id: String = "",
    val title: String = "",
    val studentName: String = "",
    val category: String = "",
    val description: String = "",
    val achievementDate: String = "",
    val badgeLabel: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val targetUserId: String = "ALL",
    val title: String = "",
    val category: String = "",
    val message: String = "",
    val readFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DownloadItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "",
    val description: String = "",
    val fileFormat: String = "PDF",
    val resourceUrl: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InstituteSettings(
    @DocumentId val id: String = "",
    val publicFlag: Boolean = true,
    val instituteName: String = "SUCCESS COMPUTER INSTITUTE",
    val chairmanName: String = "Rahul SK",
    val chairmanQualification: String = "B.Pharm",
    val chairmanDesignation: String = "Chairman",
    val chairmanMessage: String = "",
    val address: String = "Kalukhali Bypass More, Bhagwangola, Murshidabad, West Bengal - 742135, India",
    val phone: String = "6369026191",
    val whatsapp: String = "6369026191",
    val email: String = "scircsm@gmail.com",
    val officeHours: String = "Monday - Saturday: 7:00 AM to 8:00 PM",
    val logoUri: String = "",
    val chairmanPhotoUri: String = "",
    val facebookUrl: String = "",
    val youtubeUrl: String = "",
    val instagramUrl: String = "",
    val admissionBannerText: String = "Admission Open 2027 — Practical Computer Training, Electrician Training & Career Courses",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LegalPage(
    @DocumentId val id: String = "",
    val slug: String = "",
    val title: String = "",
    val content: String = "",
    val publicFlag: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
