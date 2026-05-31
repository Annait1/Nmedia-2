package ru.netology.nmedia.viewmodel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import ru.netology.nmedia.api.JobApiService
import ru.netology.nmedia.auth.AppAuth
import ru.netology.nmedia.model.Job

@HiltViewModel
class JobViewModel @Inject constructor(
    private val jobApiService: JobApiService,
    private val appAuth: AppAuth,
) : ViewModel() {

    private val _jobs = MutableLiveData<List<Job>>()
    val jobs: LiveData<List<Job>> = _jobs

    val myId: Long
        get() = appAuth.authStateFlow.value.id

    fun loadJobs(userId: Long) {
        viewModelScope.launch {
            _jobs.value = jobApiService.getByUserId(userId)
        }
    }

    fun removeJob(jobId: Long, userId: Long) {
        viewModelScope.launch {
            jobApiService.removeMyJob(jobId)
            loadJobs(userId)
        }
    }
}