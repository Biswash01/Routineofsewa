package com.example.routineofsewa.data

import kotlinx.serialization.Serializable

@Serializable
data class ProblemReport(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val location: String,
    var status: String, // "pending" | "investigating" | "in-progress" | "resolved" | "dismissed"
    val createdAt: String,
    var upvotes: Int,
    val upvotedBy: MutableList<String> = mutableListOf(),
    val reporterName: String,
    val updates: MutableList<ReportUpdate> = mutableListOf()
)

@Serializable
data class ReportUpdate(
    val date: String,
    val message: String
)

@Serializable
data class BlogPost(
    val id: String,
    val title: String,
    val excerpt: String,
    val content: String,
    val category: String, // "Community News" | "Event Highlight" | "Volunteer Spotlight" | "Announcement"
    val author: String,
    val readTime: String,
    val publishedAt: String,
    val coverImage: String
)

@Serializable
data class VolunteerActivity(
    val id: String,
    val title: String,
    val desc: String,
    val category: String, // "Cleanup" | "Plantation" | "Animal Welfare" | "Rescue"
    val status: String, // "Active" | "Completed" | "Planning"
    val volunteersNeeded: Int,
    var volunteersJoined: Int,
    val date: String,
    val img: String,
    var isUserJoined: Boolean = false
)

@Serializable
data class CauseGoal(
    val name: String,
    val target: String,
    var raised: String,
    val desc: String,
    val pct: Int
)

data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val area: String,
    val role: String, // "user" | "volunteer" | "admin"
    val impactPoints: Int = 120
)
