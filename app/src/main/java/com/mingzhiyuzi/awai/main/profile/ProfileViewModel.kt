package com.mingzhiyuzi.awai.main.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

data class ProfileUiState(
    val selectedInterestIds: Set<Int> = emptySet()
)

class ProfileViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val KEY_SELECTED_INTEREST_IDS =
            "selected_interest_ids"
    }

    private val initialSelectedInterestIds =
        savedStateHandle
            .get<IntArray>(KEY_SELECTED_INTEREST_IDS)
            ?.toSet()
            ?: emptySet()

    private val _uiState = MutableLiveData(ProfileUiState(
        selectedInterestIds = initialSelectedInterestIds
    ))
    val uiState: LiveData<ProfileUiState> = _uiState


    // region vm方法
    fun toggleInterestTag(id: Int) {

        val selectedIds = _uiState.value?.selectedInterestIds?.toMutableSet() ?: mutableSetOf()

        if(selectedIds.contains(id)) {
            selectedIds.remove(id)
        } else {
            selectedIds.add(id)
        }

        _uiState.value = ProfileUiState(
            selectedInterestIds = selectedIds.toSet()
        )

        savedStateHandle[KEY_SELECTED_INTEREST_IDS] = selectedIds.toIntArray()


    }

    // endregion


}