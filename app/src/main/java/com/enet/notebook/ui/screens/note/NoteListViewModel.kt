package com.enet.notebook.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enet.notebook.models.Category
import com.enet.notebook.models.Hashtag
import com.enet.notebook.models.Note
import com.enet.notebook.data.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mongodb.kbson.ObjectId

data class NoteListState(
    val notes: List<Note> = emptyList(),
    val filteredNotes: List<Note> = emptyList(),
    val searchQuery: String = "",
    val sortType: SortType = SortType.UPDATED_DESC,
    val selectedCategory: Category? = null,
    val selectedHashtag: Hashtag? = null,
    val showOnlyPinned: Boolean = false,
    val showOnlyArchived: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class NoteListEvent {
    object LoadNotes : NoteListEvent()
    data class SearchNotes(val query: String) : NoteListEvent()
    data class SortNotes(val sortType: SortType) : NoteListEvent()
    data class FilterByCategory(val category: Category?) : NoteListEvent()
    data class FilterByHashtag(val hashtag: Hashtag?) : NoteListEvent()
    data class TogglePinFilter(val showOnlyPinned: Boolean) : NoteListEvent()
    data class ToggleArchiveFilter(val showOnlyArchived: Boolean) : NoteListEvent()
    data class ToggleNotePin(val noteId: ObjectId) : NoteListEvent()
    data class ToggleNoteArchive(val noteId: ObjectId) : NoteListEvent()
    data class DeleteNote(val noteId: ObjectId) : NoteListEvent()
    object ClearFilters : NoteListEvent()
}

enum class SortType {
    TITLE_ASC, TITLE_DESC, CREATED_ASC, CREATED_DESC, UPDATED_ASC, UPDATED_DESC
}

class NoteListViewModel(
    private val repository: NoteRepository
) : ViewModel() {

    private val _state = MutableStateFlow(NoteListState())
    val state: StateFlow<NoteListState> = _state.asStateFlow()

    init {
        loadNotes()
    }

    fun onEvent(event: NoteListEvent) {
        when (event) {
            is NoteListEvent.LoadNotes -> loadNotes()
            is NoteListEvent.SearchNotes -> searchNotes(event.query)
            is NoteListEvent.SortNotes -> sortNotes(event.sortType)
            is NoteListEvent.FilterByCategory -> filterByCategory(event.category)
            is NoteListEvent.FilterByHashtag -> filterByHashtag(event.hashtag)
            is NoteListEvent.TogglePinFilter -> togglePinFilter(event.showOnlyPinned)
            is NoteListEvent.ToggleArchiveFilter -> toggleArchiveFilter(event.showOnlyArchived)
            is NoteListEvent.ToggleNotePin -> toggleNotePin(event.noteId)
            is NoteListEvent.ToggleNoteArchive -> toggleNoteArchive(event.noteId)
            is NoteListEvent.DeleteNote -> deleteNote(event.noteId)
            is NoteListEvent.ClearFilters -> clearFilters()
        }
    }

    private fun loadNotes() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val notes = repository.getAllNotes(
                    sortBy = when (_state.value.sortType) {
                        SortType.TITLE_ASC -> NoteRepository.SortField.TITLE
                        SortType.TITLE_DESC -> NoteRepository.SortField.TITLE
                        SortType.CREATED_ASC -> NoteRepository.SortField.CREATED_AT
                        SortType.CREATED_DESC -> NoteRepository.SortField.CREATED_AT
                        SortType.UPDATED_ASC -> NoteRepository.SortField.UPDATED_AT
                        SortType.UPDATED_DESC -> NoteRepository.SortField.UPDATED_AT
                    },
                    ascending = _state.value.sortType.name.endsWith("_ASC")
                )

                val filteredNotes = applyFilters(notes)

                _state.update {
                    it.copy(
                        notes = notes,
                        filteredNotes = filteredNotes,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: "خطا در بارگذاری یادداشت‌ها",
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun applyFilters(notes: List<Note>): List<Note> {
        return notes.filter { note ->
            // فیلتر جستجو
            val matchesSearch = _state.value.searchQuery.isEmpty() ||
                    note.title.contains(_state.value.searchQuery, ignoreCase = true) ||
                    note.content.contains(_state.value.searchQuery, ignoreCase = true)

            // فیلتر دسته‌بندی
            val matchesCategory = _state.value.selectedCategory == null ||
                    note.category?._id == _state.value.selectedCategory?._id

            // فیلتر هشتگ
            val matchesHashtag = _state.value.selectedHashtag == null ||
                    note.hashtags.any { it._id == _state.value.selectedHashtag?._id }

            // فیلتر پین شده
            val matchesPinFilter = !_state.value.showOnlyPinned || note.isPinned

            // فیلتر آرشیو شده
            val matchesArchiveFilter = !_state.value.showOnlyArchived || note.isArchived

            matchesSearch && matchesCategory && matchesHashtag &&
                    matchesPinFilter && matchesArchiveFilter
        }
    }

    private fun searchNotes(query: String) {
        _state.update { it.copy(searchQuery = query) }
        applyFiltersToCurrentNotes()
    }

    private fun sortNotes(sortType: SortType) {
        _state.update { it.copy(sortType = sortType) }
        loadNotes()
    }

    private fun filterByCategory(category: Category?) {
        _state.update { it.copy(selectedCategory = category) }
        applyFiltersToCurrentNotes()
    }

    private fun filterByHashtag(hashtag: Hashtag?) {
        _state.update { it.copy(selectedHashtag = hashtag) }
        applyFiltersToCurrentNotes()
    }

    private fun togglePinFilter(showOnlyPinned: Boolean) {
        _state.update { it.copy(showOnlyPinned = showOnlyPinned) }
        applyFiltersToCurrentNotes()
    }

    private fun toggleArchiveFilter(showOnlyArchived: Boolean) {
        _state.update { it.copy(showOnlyArchived = showOnlyArchived) }
        applyFiltersToCurrentNotes()
    }

    private fun toggleNotePin(noteId: ObjectId) {
        viewModelScope.launch {
            try {
                repository.togglePinStatus(noteId)
                loadNotes()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: "خطا در تغییر وضعیت یادداشت"
                    )
                }
            }
        }
    }

    private fun toggleNoteArchive(noteId: ObjectId) {
        viewModelScope.launch {
            try {
                repository.toggleArchiveStatus(noteId)
                loadNotes()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: "خطا در تغییر وضعیت آرشیو"
                    )
                }
            }
        }
    }

    private fun deleteNote(noteId: ObjectId) {
        viewModelScope.launch {
            try {
                repository.deleteNote(noteId)
                loadNotes()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: "خطا در حذف یادداشت"
                    )
                }
            }
        }
    }

    private fun clearFilters() {
        _state.update {
            it.copy(
                searchQuery = "",
                selectedCategory = null,
                selectedHashtag = null,
                showOnlyPinned = false,
                showOnlyArchived = false
            )
        }
        applyFiltersToCurrentNotes()
    }

    private fun applyFiltersToCurrentNotes() {
        val filteredNotes = applyFilters(_state.value.notes)
        _state.update { it.copy(filteredNotes = filteredNotes) }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}