package com.example.sanitara.data.repository

import com.example.sanitara.data.model.Job
import com.example.sanitara.data.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JobsRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    
    suspend fun getAllJobs(): Result<List<Job>> {
        return try {
            val snapshot = firestore.collection("jobs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val jobs = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Job::class.java)?.copy(id = doc.id)
            }
            
            Result.success(jobs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getRecommendedJobs(userMajor: String): Result<List<Job>> {
        return try {
            val snapshot = firestore.collection("jobs")
                .whereEqualTo("major", userMajor)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .get()
                .await()
            
            val jobs = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Job::class.java)?.copy(id = doc.id)
            }
            
            Result.success(jobs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getUserProfile(uid: String): Result<UserProfile> {
        return try {
            val document = firestore.collection("users")
                .document(uid)
                .get()
                .await()
            
            if (document.exists()) {
                val userProfile = document.toObject(UserProfile::class.java)
                    ?: return Result.failure(Exception("Failed to parse user profile"))
                Result.success(userProfile)
            } else {
                Result.failure(Exception("User profile not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun createJob(job: Job): Result<String> {
        return try {
            val docRef = firestore.collection("jobs")
                .add(job)
                .await()
            
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateJob(jobId: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            firestore.collection("jobs")
                .document(jobId)
                .update(updates)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteJob(jobId: String): Result<Unit> {
        return try {
            firestore.collection("jobs")
                .document(jobId)
                .delete()
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun searchJobs(query: String): Result<List<Job>> {
        return try {
            val snapshot = firestore.collection("jobs")
                .whereGreaterThanOrEqualTo("title", query)
                .whereLessThanOrEqualTo("title", query + '\uf8ff')
                .orderBy("title")
                .limit(20)
                .get()
                .await()
            
            val jobs = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Job::class.java)?.copy(id = doc.id)
            }
            
            Result.success(jobs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
