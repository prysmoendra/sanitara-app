package com.example.sanitara.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sanitara.data.model.Job
import com.example.sanitara.data.model.UserProfile
import com.example.sanitara.data.repository.JobsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JobsViewModel @Inject constructor(
    private val jobsRepository: JobsRepository
) : ViewModel() {
    
    private val _jobsState = MutableStateFlow<JobsState>(JobsState.Idle)
    val jobsState: StateFlow<JobsState> = _jobsState.asStateFlow()
    
    private val _recommendedJobsState = MutableStateFlow<RecommendedJobsState>(RecommendedJobsState.Idle)
    val recommendedJobsState: StateFlow<RecommendedJobsState> = _recommendedJobsState.asStateFlow()
    
    private val _userProfileState = MutableStateFlow<UserProfileState>(UserProfileState.Idle)
    val userProfileState: StateFlow<UserProfileState> = _userProfileState.asStateFlow()
    
    fun getAllJobs() {
        viewModelScope.launch {
            _jobsState.value = JobsState.Loading
            
            val result = jobsRepository.getAllJobs()
            result.fold(
                onSuccess = { jobs ->
                    _jobsState.value = JobsState.Success(jobs)
                },
                onFailure = { exception ->
                    _jobsState.value = JobsState.Error(exception.message ?: "Failed to load jobs")
                }
            )
        }
    }
    
    fun getRecommendedJobs(userMajor: String) {
        viewModelScope.launch {
            _recommendedJobsState.value = RecommendedJobsState.Loading
            
            val result = jobsRepository.getRecommendedJobs(userMajor)
            result.fold(
                onSuccess = { jobs ->
                    _recommendedJobsState.value = RecommendedJobsState.Success(jobs)
                },
                onFailure = { exception ->
                    _recommendedJobsState.value = RecommendedJobsState.Error(exception.message ?: "Failed to load recommended jobs")
                }
            )
        }
    }
    
    fun getUserProfile(uid: String) {
        viewModelScope.launch {
            _userProfileState.value = UserProfileState.Loading
            
            val result = jobsRepository.getUserProfile(uid)
            result.fold(
                onSuccess = { userProfile ->
                    _userProfileState.value = UserProfileState.Success(userProfile)
                },
                onFailure = { exception ->
                    _userProfileState.value = UserProfileState.Error(exception.message ?: "Failed to load user profile")
                }
            )
        }
    }
    
    fun searchJobs(query: String) {
        viewModelScope.launch {
            _jobsState.value = JobsState.Loading
            
            val result = jobsRepository.searchJobs(query)
            result.fold(
                onSuccess = { jobs ->
                    _jobsState.value = JobsState.Success(jobs)
                },
                onFailure = { exception ->
                    _jobsState.value = JobsState.Error(exception.message ?: "Search failed")
                }
            )
        }
    }
    
    fun clearError() {
        if (_jobsState.value is JobsState.Error) {
            _jobsState.value = JobsState.Idle
        }
        if (_recommendedJobsState.value is RecommendedJobsState.Error) {
            _recommendedJobsState.value = RecommendedJobsState.Idle
        }
        if (_userProfileState.value is UserProfileState.Error) {
            _userProfileState.value = UserProfileState.Idle
        }
    }
}

sealed class JobsState {
    object Idle : JobsState()
    object Loading : JobsState()
    data class Success(val jobs: List<Job>) : JobsState()
    data class Error(val message: String) : JobsState()
}

sealed class RecommendedJobsState {
    object Idle : RecommendedJobsState()
    object Loading : RecommendedJobsState()
    data class Success(val jobs: List<Job>) : RecommendedJobsState()
    data class Error(val message: String) : RecommendedJobsState()
}

sealed class UserProfileState {
    object Idle : UserProfileState()
    object Loading : UserProfileState()
    data class Success(val userProfile: UserProfile) : UserProfileState()
    data class Error(val message: String) : UserProfileState()
}
