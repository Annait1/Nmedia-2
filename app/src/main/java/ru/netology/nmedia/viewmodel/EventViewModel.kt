package ru.netology.nmedia.viewmodel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import ru.netology.nmedia.R
import ru.netology.nmedia.api.EventApiService
import ru.netology.nmedia.model.Event
import javax.inject.Inject

@HiltViewModel
class EventViewModel @Inject constructor(
    private val eventApiService: EventApiService,
) : ViewModel() {

    private val _events = MutableLiveData<List<Event>>()
    val events: LiveData<List<Event>> = _events

    private val _error = MutableLiveData<Int>()
    val error: LiveData<Int> = _error

    fun loadEvents() {
        viewModelScope.launch {
            try {
                _events.value = eventApiService.getAll()
            } catch (e: Exception) {
                _error.value = R.string.events_load_error
            }
        }
    }

    fun likeEvent(event: Event) {
        viewModelScope.launch {
            try {
                if (event.likedByMe) {
                    eventApiService.dislikeById(event.id)
                } else {
                    eventApiService.likeById(event.id)
                }
                loadEvents()
            } catch (e: Exception) {
                _error.value = R.string.event_like_error
            }
        }
    }

    fun participateEvent(event: Event) {
        viewModelScope.launch {
            try {
                if (event.participatedByMe) {
                    eventApiService.unParticipateById(event.id)
                } else {
                    eventApiService.participateById(event.id)
                }
                loadEvents()
            } catch (e: Exception) {
                _error.value = R.string.event_participate_error
            }
        }
    }

    fun removeEvent(event: Event) {
        viewModelScope.launch {
            try {
                eventApiService.removeById(event.id)
                loadEvents()
            } catch (e: Exception) {
                _error.value = R.string.event_remove_error
            }
        }
    }
}