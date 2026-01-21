package com.autojob.data.model

import com.google.gson.annotations.SerializedName

// Base Response
data class BaseResponse<T>(
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: T? = null
)

// Authentication
data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RegisterRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String? = null
)

data class UpdateProfileRequest(
    @SerializedName("name") val name: String? = null,
    @SerializedName("phone") val phone: String? = null
)

data class AuthResponse(
    @SerializedName("token") val token: String,
    @SerializedName("user") val user: User
)

// User
data class User(
    @SerializedName("_id") val id: String,
    @SerializedName("email") val email: String,
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("skills") val skills: List<String> = emptyList(),
    @SerializedName("subscription") val subscription: String = "free",
    @SerializedName("subscriptionEndDate") val subscriptionEndDate: String? = null,
    @SerializedName("isVerified") val isVerified: Boolean = false,
    @SerializedName("uploadedResumes") val uploadedResumes: List<String> = emptyList()
)

// Resume
data class Resume(
    @SerializedName("_id") val id: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("fileName") val fileName: String,
    @SerializedName("fileSize") val fileSize: Long,
    @SerializedName("fileType") val fileType: String,
    @SerializedName("fileUrl") val fileUrl: String,
    @SerializedName("parsedData") val parsedData: ParsedResumeData,
    @SerializedName("parsedSkills") val parsedSkills: List<String> = emptyList(),
    @SerializedName("isActive") val isActive: Boolean = false,
    @SerializedName("uploadDate") val uploadDate: String
)

data class ParsedResumeData(
    @SerializedName("personalInfo") val personalInfo: PersonalInfo,
    @SerializedName("education") val education: List<Education>,
    @SerializedName("experience") val experience: List<Experience>,
    @SerializedName("skills") val skills: List<Skill>,
    @SerializedName("certifications") val certifications: List<Certification>,
    @SerializedName("summary") val summary: String
)

data class PersonalInfo(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("address") val address: String?,
    @SerializedName("linkedin") val linkedin: String?,
    @SerializedName("github") val github: String?
)

data class Education(
    @SerializedName("degree") val degree: String,
    @SerializedName("school") val school: String,
    @SerializedName("year") val year: String,
    @SerializedName("gpa") val gpa: String
)

data class Experience(
    @SerializedName("title") val title: String,
    @SerializedName("company") val company: String,
    @SerializedName("startDate") val startDate: String,
    @SerializedName("endDate") val endDate: String,
    @SerializedName("description") val description: String
)

data class Skill(
    @SerializedName("name") val name: String,
    @SerializedName("level") val level: String
)

data class Certification(
    @SerializedName("name") val name: String,
    @SerializedName("issuer") val issuer: String,
    @SerializedName("date") val date: String
)

// Job
data class Job(
    @SerializedName("_id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("company") val company: String,
    @SerializedName("location") val location: String,
    @SerializedName("description") val description: String,
    @SerializedName("requirements") val requirements: List<String>,
    @SerializedName("responsibilities") val responsibilities: List<String>,
    @SerializedName("salary") val salary: String?,
    @SerializedName("employmentType") val employmentType: String,
    @SerializedName("experienceLevel") val experienceLevel: String,
    @SerializedName("postedDate") val postedDate: String,
    @SerializedName("expiresDate") val expiresDate: String?,
    @SerializedName("url") val url: String,
    @SerializedName("applyUrl") val applyUrl: String?,
    @SerializedName("skills") val skills: List<String>,
    @SerializedName("industry") val industry: String?,
    @SerializedName("remote") val remote: Boolean,
    @SerializedName("parsedSkills") val parsedSkills: List<String>,
    @SerializedName("source") val source: String,
    @SerializedName("applicationCount") val applicationCount: Int,
    @SerializedName("views") val views: Int
)

// Job Application
data class JobApplication(
    @SerializedName("_id") val id: String,
    @SerializedName("jobId") val jobId: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("resumeId") val resumeId: String,
    @SerializedName("status") val status: String,
    @SerializedName("submissionDate") val submissionDate: String,
    @SerializedName("jobData") val jobData: Job
)

// Job Search and Matching
data class ScrapeJobsRequest(
    @SerializedName("keywords") val keywords: List<String>,
    @SerializedName("locations") val locations: List<String>
)

data class ApplyJobRequest(
    @SerializedName("jobId") val jobId: String,
    @SerializedName("resumeId") val resumeId: String
)

// Payment
data class CreateCheckoutSessionRequest(
    @SerializedName("plan") val plan: String
)

data class CheckoutSessionResponse(
    @SerializedName("sessionId") val sessionId: String
)

data class SubscriptionPlan(
    @SerializedName("name") val name: String,
    @SerializedName("price") val price: Double,
    @SerializedName("features") val features: List<String>
)

data class Subscription(
    @SerializedName("plan") val plan: String,
    @SerializedName("endDate") val endDate: String,
    @SerializedName("isActive") val isActive: Boolean
)