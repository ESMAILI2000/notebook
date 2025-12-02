package com.enet.notebook.ui.viewModel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enet.notebook.data.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MainState(
    val currentScreen: Screen = Screen.Notes,
    val selectedBottomNavItem: Int = 0,
    val showFloatingActionButton: Boolean = true,
    val notesCount: Long = 0,
    val categoriesCount: Int = 0,
    val hashtagsCount: Int = 0
)

sealed class MainEvent {
    data class NavigateTo(val screen: Screen) : MainEvent()
    data class UpdateBottomNavSelection(val index: Int) : MainEvent()
    data class UpdateFloatingButtonVisibility(val visible: Boolean) : MainEvent()
    object LoadStats : MainEvent()
}

enum class Screen {
    Notes, Categories, Hashtags, Search, Settings
}

class MainViewModel(
    private val repository: NoteRepository
) : ViewModel() {

    private val _state = mutableStateOf(MainState())
    val state: State<MainState> = _state

    init {
        loadStats()
    }

    fun onEvent(event: MainEvent) {
        when (event) {
            is MainEvent.NavigateTo -> navigateTo(event.screen)
            is MainEvent.UpdateBottomNavSelection -> updateBottomNavSelection(event.index)
            is MainEvent.UpdateFloatingButtonVisibility -> updateFloatingButtonVisibility(event.visible)
            is MainEvent.LoadStats -> loadStats()
        }
    }

    private fun navigateTo(screen: Screen) {
        _state.value = _state.value.copy(currentScreen = screen)
    }

    private fun updateBottomNavSelection(index: Int) {
        _state.value = _state.value.copy(selectedBottomNavItem = index)
    }

    private fun updateFloatingButtonVisibility(visible: Boolean) {
        _state.value = _state.value.copy(showFloatingActionButton = visible)
    }

    private fun loadStats() {
        viewModelScope.launch {
            try {
                val notesCount = repository.getNotesCount()
                val categoriesCount = repository.getAllCategories().size
                val hashtagsCount = repository.getAllHashtags().size

                _state.value = _state.value.copy(
                    notesCount = notesCount,
                    categoriesCount = categoriesCount,
                    hashtagsCount = hashtagsCount
                )
            } catch (e: Exception) {
                // خطا در بارگذاری آمار
            }
        }
    }
}