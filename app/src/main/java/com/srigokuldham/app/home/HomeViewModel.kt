package com.srigokuldham.app.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.srigokuldham.app.core.data.model.HomeContent
import com.srigokuldham.app.core.data.repository.TempleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val homeContent: HomeContent? = null,
)

class HomeViewModel(
    private val repository: TempleRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = HomeUiState(
                isLoading = false,
                homeContent = repository.getHomeContent()
            )
        }
    }
}
