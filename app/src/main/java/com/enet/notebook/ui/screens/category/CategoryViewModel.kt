package com.enet.notebook.ui.viewModel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enet.notebook.models.Category
import com.enet.notebook.data.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mongodb.kbson.ObjectId

data class CategoryState(
    val categories: List<Category> = emptyList(),
    val selectedCategory: Category? = null,
    val showDialog: Boolean = false,
    val dialogTitle: String = "",
    val dialogCategoryName: String = "",
    val dialogCategoryColor: String = "#6200EE",
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class CategoryEvent {
    object LoadCategories : CategoryEvent()
    data class SelectCategory(val category: Category?) : CategoryEvent()
    object ShowAddDialog : CategoryEvent()
    data class ShowEditDialog(val category: Category) : CategoryEvent()
    data class UpdateDialogName(val name: String) : CategoryEvent()
    data class UpdateDialogColor(val color: String) : CategoryEvent()
    object SaveCategory : CategoryEvent()
    object DeleteSelectedCategory : CategoryEvent()
    object HideDialog : CategoryEvent()
    object ClearError : CategoryEvent()
}

class CategoryViewModel(
    private val repository: NoteRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CategoryState())
    val state: StateFlow<CategoryState> = _state.asStateFlow()

    fun onEvent(event: CategoryEvent) {
        when (event) {
            is CategoryEvent.LoadCategories -> loadCategories()
            is CategoryEvent.SelectCategory -> selectCategory(event.category)
            is CategoryEvent.ShowAddDialog -> showAddDialog()
            is CategoryEvent.ShowEditDialog -> showEditDialog(event.category)
            is CategoryEvent.UpdateDialogName -> updateDialogName(event.name)
            is CategoryEvent.UpdateDialogColor -> updateDialogColor(event.color)
            is CategoryEvent.SaveCategory -> saveCategory()
            is CategoryEvent.DeleteSelectedCategory -> deleteSelectedCategory()
            is CategoryEvent.HideDialog -> hideDialog()
            is CategoryEvent.ClearError -> clearError()
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val categories = repository.getAllCategories()
                _state.update {
                    it.copy(
                        categories = categories,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = "خطا در بارگذاری دسته‌بندی‌ها: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun selectCategory(category: Category?) {
        _state.update { it.copy(selectedCategory = category) }
    }

    private fun showAddDialog() {
        _state.update {
            it.copy(
                showDialog = true,
                dialogTitle = "افزودن دسته‌بندی",
                dialogCategoryName = "",
                dialogCategoryColor = "#6200EE",
                isEditMode = false
            )
        }
    }

    private fun showEditDialog(category: Category) {
        _state.update {
            it.copy(
                showDialog = true,
                dialogTitle = "ویرایش دسته‌بندی",
                dialogCategoryName = category.name,
                dialogCategoryColor = category.color,
                isEditMode = true,
                selectedCategory = category
            )
        }
    }

    private fun updateDialogName(name: String) {
        _state.update { it.copy(dialogCategoryName = name) }
    }

    private fun updateDialogColor(color: String) {
        _state.update { it.copy(dialogCategoryColor = color) }
    }

    private fun saveCategory() {
        viewModelScope.launch {
            try {
                if (_state.value.dialogCategoryName.isEmpty()) {
                    _state.update {
                        it.copy(
                            error = "نام دسته‌بندی نمی‌تواند خالی باشد"
                        )
                    }
                    return@launch
                }

                val category = if (_state.value.isEditMode) {
                    _state.value.selectedCategory ?: Category()
                } else {
                    Category()
                }

                category.name = _state.value.dialogCategoryName
                category.color = _state.value.dialogCategoryColor

                repository.insertCategory(category)

                _state.update { it.copy(showDialog = false) }
                loadCategories()

            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = "خطا در ذخیره دسته‌بندی: ${e.message}"
                    )
                }
            }
        }
    }

    private fun deleteSelectedCategory() {
        viewModelScope.launch {
            try {
                _state.value.selectedCategory?._id?.let { categoryId ->
                    repository.deleteCategory(categoryId)
                    _state.update { it.copy(selectedCategory = null) }
                    loadCategories()
                } ?: run {
                    _state.update {
                        it.copy(
                            error = "هیچ دسته‌بندی انتخاب نشده است"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = "خطا در حذف دسته‌بندی: ${e.message}"
                    )
                }
            }
        }
    }

    private fun hideDialog() {
        _state.update { it.copy(showDialog = false) }
    }

    private fun clearError() {
        _state.update { it.copy(error = null) }
    }
}