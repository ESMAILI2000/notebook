package com.enet.notebook.ui.viewModel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enet.notebook.models.Category
import com.enet.notebook.models.Hashtag
import com.enet.notebook.models.Note
import com.enet.notebook.data.NoteRepository
import com.enet.notebook.utils.HashtagUtils
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mongodb.kbson.ObjectId

data class NoteDetailState(
    val note: Note? = null,
    val title: String = "",
    val content: String = "",
    val selectedCategory: Category? = null,
    val selectedHashtags: List<Hashtag> = emptyList(),
    val allCategories: List<Category> = emptyList(),
    val allHashtags: List<Hashtag> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val isNewNote: Boolean = true
)

sealed class NoteDetailEvent {
    data class LoadNote(val noteId: ObjectId?) : NoteDetailEvent()
    data class UpdateTitle(val title: String) : NoteDetailEvent()
    data class UpdateContent(val content: String) : NoteDetailEvent()
    data class SelectCategory(val category: Category?) : NoteDetailEvent()
    data class ToggleHashtag(val hashtag: Hashtag) : NoteDetailEvent()
    data class AddNewHashtag(val hashtagName: String) : NoteDetailEvent()
    object SaveNote : NoteDetailEvent()
    object DeleteNote : NoteDetailEvent()
    object TogglePin : NoteDetailEvent()
    object ToggleArchive : NoteDetailEvent()
    object ClearError : NoteDetailEvent()
}

sealed class NoteDetailUiEvent {
    data class ShowMessage(val message: String) : NoteDetailUiEvent()
    object NoteSaved : NoteDetailUiEvent()
    object NoteDeleted : NoteDetailUiEvent()
    object NavigateBack : NoteDetailUiEvent()
}

class NoteDetailViewModel(
    private val repository: NoteRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(NoteDetailState())
    val state: StateFlow<NoteDetailState> = _state.asStateFlow()

    private val _uiEvent = Channel<NoteDetailUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    private var noteId: ObjectId? = savedStateHandle.get<String>("noteId")?.let { ObjectId(it) }

    init {
        loadInitialData()
        noteId?.let { onEvent(NoteDetailEvent.LoadNote(it)) }
    }

    fun onEvent(event: NoteDetailEvent) {
        when (event) {
            is NoteDetailEvent.LoadNote -> loadNote(event.noteId)
            is NoteDetailEvent.UpdateTitle -> updateTitle(event.title)
            is NoteDetailEvent.UpdateContent -> {
                updateContent(event.content)
                // استخراج خودکار هشتگ‌ها از محتوا
                extractAndAddHashtagsFromContent(event.content)
            }
            is NoteDetailEvent.SelectCategory -> selectCategory(event.category)
            is NoteDetailEvent.ToggleHashtag -> toggleHashtag(event.hashtag)
            is NoteDetailEvent.AddNewHashtag -> addNewHashtag(event.hashtagName)
            is NoteDetailEvent.SaveNote -> saveNote()
            is NoteDetailEvent.DeleteNote -> deleteNote()
            is NoteDetailEvent.TogglePin -> togglePin()
            is NoteDetailEvent.ToggleArchive -> toggleArchive()
            is NoteDetailEvent.ClearError -> clearError()
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val categories = repository.getAllCategories()
                val hashtags = repository.getAllHashtags()
                _state.update {
                    it.copy(
                        allCategories = categories,
                        allHashtags = hashtags,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = "خطا در بارگذاری داده‌ها: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun loadNote(noteId: ObjectId?) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                noteId?.let { id ->
                    val note = repository.getNoteById(id)
                    note?.let {
                        _state.update {
                            it.copy(
                                note = note,
                                title = note.title,
                                content = note.content,
                                selectedCategory = note.category,
                                selectedHashtags = note.hashtags,
                                isNewNote = false,
                                isLoading = false,
                                error = null
                            )
                        }
                    } ?: run {
                        _state.update {
                            it.copy(
                                error = "یادداشت یافت نشد",
                                isLoading = false
                            )
                        }
                    }
                } ?: run {
                    _state.update {
                        it.copy(
                            isNewNote = true,
                            isLoading = false,
                            error = null
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = "خطا در بارگذاری یادداشت: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun updateTitle(title: String) {
        _state.update { it.copy(title = title) }
    }

    private fun updateContent(content: String) {
        _state.update { it.copy(content = content) }
    }

    private fun selectCategory(category: Category?) {
        _state.update { it.copy(selectedCategory = category) }
    }

    private fun toggleHashtag(hashtag: Hashtag) {
        _state.update { currentState ->
            val currentHashtags = currentState.selectedHashtags.toMutableList()
            if (currentHashtags.contains(hashtag)) {
                currentHashtags.remove(hashtag)
            } else {
                currentHashtags.add(hashtag)
            }
            currentState.copy(selectedHashtags = currentHashtags)
        }
    }

    private fun addNewHashtag(hashtagName: String) {
        viewModelScope.launch {
            val normalizedName = HashtagUtils.normalizeHashtag(hashtagName)
            if (normalizedName.isNotEmpty()) {
                val hashtag = repository.getOrCreateHashtag(normalizedName)
                toggleHashtag(hashtag)
            }
        }
    }

    fun extractAndAddHashtagsFromContent(content: String) {
        val hashtagNames = HashtagUtils.extractHashtagsFromText(content)

        hashtagNames.forEach { hashtagName ->
            viewModelScope.launch {
                val hashtag = repository.getOrCreateHashtag(hashtagName)
                // اگر هنوز اضافه نشده، اضافه کن
                if (!_state.value.selectedHashtags.contains(hashtag)) {
                    toggleHashtag(hashtag)
                }
            }
        }
    }

    private fun saveNote() {
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            try {
                if (_state.value.title.isEmpty()) {
                    _state.update {
                        it.copy(
                            error = "عنوان یادداشت نمی‌تواند خالی باشد",
                            isSaving = false
                        )
                    }
                    return@launch
                }

                val note = _state.value.note ?: Note()

                // به‌روزرسانی اطلاعات یادداشت
                note.title = _state.value.title
                note.content = _state.value.content
                note.category = _state.value.selectedCategory

                // به‌روزرسانی هشتگ‌ها
                note.hashtags.clear()
                note.hashtags.addAll(_state.value.selectedHashtags)

                // ذخیره یادداشت
                if (_state.value.isNewNote) {
                    repository.insertNote(note)
                } else {
                    repository.updateNote(note._id) { existingNote ->
                        existingNote.title = note.title
                        existingNote.content = note.content
                        existingNote.category = note.category
                        existingNote.hashtags.clear()
                        existingNote.hashtags.addAll(note.hashtags)
                    }
                }

                _state.update { it.copy(isSaving = false) }
                _uiEvent.send(NoteDetailUiEvent.NoteSaved)
                _uiEvent.send(NoteDetailUiEvent.ShowMessage("یادداشت ذخیره شد"))

            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = "خطا در ذخیره یادداشت: ${e.message}",
                        isSaving = false
                    )
                }
            }
        }
    }

    private fun deleteNote() {
        viewModelScope.launch {
            try {
                _state.value.note?._id?.let { noteId ->
                    repository.deleteNote(noteId)
                    _uiEvent.send(NoteDetailUiEvent.NoteDeleted)
                    _uiEvent.send(NoteDetailUiEvent.ShowMessage("یادداشت حذف شد"))
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = "خطا در حذف یادداشت: ${e.message}"
                    )
                }
            }
        }
    }

    private fun togglePin() {
        viewModelScope.launch {
            try {
                _state.value.note?._id?.let { noteId ->
                    repository.togglePinStatus(noteId)
                    // بارگذاری مجدد اطلاعات
                    loadNote(noteId)
                    val message = if (_state.value.note?.isPinned == true)
                        "یادداشت از حالت پین خارج شد"
                    else
                        "یادداشت پین شد"
                    _uiEvent.send(NoteDetailUiEvent.ShowMessage(message))
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = "خطا در تغییر وضعیت پین: ${e.message}"
                    )
                }
            }
        }
    }

    private fun toggleArchive() {
        viewModelScope.launch {
            try {
                _state.value.note?._id?.let { noteId ->
                    repository.toggleArchiveStatus(noteId)
                    // بارگذاری مجدد اطلاعات
                    loadNote(noteId)
                    val message = if (_state.value.note?.isArchived == true)
                        "یادداشت از آرشیو خارج شد"
                    else
                        "یادداشت آرشیو شد"
                    _uiEvent.send(NoteDetailUiEvent.ShowMessage(message))
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = "خطا در تغییر وضعیت آرشیو: ${e.message}"
                    )
                }
            }
        }
    }

    private fun clearError() {
        _state.update { it.copy(error = null) }
    }
}