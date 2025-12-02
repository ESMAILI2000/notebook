package com.enet.notebook.ui.viewModel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enet.notebook.models.Hashtag
import com.enet.notebook.data.NoteRepository
import com.enet.notebook.utils.HashtagUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HashtagState(
    val hashtags: List<Hashtag> = emptyList(),
    val popularHashtags: List<Hashtag> = emptyList(),
    val selectedHashtag: Hashtag? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class HashtagEvent {
    object LoadHashtags : HashtagEvent()
    data class SearchHashtags(val query: String) : HashtagEvent()
    data class SelectHashtag(val hashtag: Hashtag?) : HashtagEvent()
    data class DeleteHashtag(val hashtag: Hashtag) : HashtagEvent()
    data class AddHashtag(val hashtagName: String) : HashtagEvent()
    object ClearError : HashtagEvent()
}

class HashtagViewModel(
    private val repository: NoteRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HashtagState())
    val state: StateFlow<HashtagState> = _state.asStateFlow()

    fun onEvent(event: HashtagEvent) {
        when (event) {
            is HashtagEvent.LoadHashtags -> loadHashtags()
            is HashtagEvent.SearchHashtags -> searchHashtags(event.query)
            is HashtagEvent.SelectHashtag -> selectHashtag(event.hashtag)
            is HashtagEvent.DeleteHashtag -> deleteHashtag(event.hashtag)
            is HashtagEvent.AddHashtag -> addHashtag(event.hashtagName)
            is HashtagEvent.ClearError -> clearError()
        }
    }

    private fun loadHashtags() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val hashtags = repository.getAllHashtags()
                val popularHashtags = repository.getPopularHashtags(limit = 5)

                _state.update {
                    it.copy(
                        hashtags = hashtags,
                        popularHashtags = popularHashtags,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = "خطا در بارگذاری هشتگ‌ها: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun searchHashtags(query: String) {
        _state.update { it.copy(searchQuery = query) }

        if (query.isEmpty()) {
            loadHashtags()
        } else {
            val normalizedQuery = HashtagUtils.normalizeHashtag(query)
            val currentState = _state.value
            val filteredHashtags = currentState.hashtags.filter { hashtag ->
                hashtag.name.contains(normalizedQuery, ignoreCase = true)
            }
            _state.update { it.copy(hashtags = filteredHashtags) }
        }
    }

    private fun selectHashtag(hashtag: Hashtag?) {
        _state.update { it.copy(selectedHashtag = hashtag) }
    }

    private fun deleteHashtag(hashtag: Hashtag) {
        viewModelScope.launch {
            try {
                // حذف هشتگ از تمام یادداشت‌های مرتبط
                val notesWithHashtag = repository.getNotesByHashtag(hashtag._id)
                notesWithHashtag.forEach { note ->
                    repository.removeHashtagFromNote(note._id, hashtag._id)
                }

                loadHashtags()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = "خطا در حذف هشتگ: ${e.message}"
                    )
                }
            }
        }
    }

    private fun addHashtag(hashtagName: String) {
        viewModelScope.launch {
            try {
                val normalizedName = HashtagUtils.normalizeHashtag(hashtagName)
                if (normalizedName.isNotEmpty()) {
                    // بررسی تکراری نبودن
                    val existing = _state.value.hashtags.find { it.name == normalizedName }
                    if (existing == null) {
                        repository.getOrCreateHashtag(normalizedName)
                        loadHashtags()
                    } else {
                        _state.update {
                            it.copy(
                                error = "هشتگ '#$normalizedName' قبلاً وجود دارد"
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = "خطا در افزودن هشتگ: ${e.message}"
                    )
                }
            }
        }
    }

    private fun clearError() {
        _state.update { it.copy(error = null) }
    }
}