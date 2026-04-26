package com.example.sanitara.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class Job(
    @DocumentId
    val id: String = "",
    val title: String = "",
    val company: String = "",
    val location: String = "",
    val description: String = "",
    val requirements: List<String> = emptyList(),
    val salary: String = "",
    val major: String = "",
    val type: JobType = JobType.FULL_TIME,
    val status: JobStatus = JobStatus.OPEN,
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now(),
    val postedBy: String = "",
    val applications: List<String> = emptyList()
)

enum class JobType {
    FULL_TIME,
    PART_TIME,
    CONTRACT,
    INTERNSHIP,
    FREELANCE
}

enum class JobStatus {
    OPEN,
    CLOSED,
    DRAFT,
    ARCHIVED
}
