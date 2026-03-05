package com.example.home.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.home.domain.model.PokemonListItemDomainModel
import com.example.pokeapps.feature.home.domain.usecase.GetPokemonListUseCase
import com.example.pokeapps.feature.home.domain.usecase.SearchPokemonUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    getPokemonListUseCase: GetPokemonListUseCase,
    private val searchPokemonUseCase: SearchPokemonUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val pokemonPagingData = getPokemonListUseCase().cachedIn(viewModelScope)

    private val searchQueryFlow = MutableStateFlow("")

    init {
        observeSearchQuery()
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.UpdateSearchQuery -> {
                _uiState.update { it.copy(searchQuery = intent.query) }
                searchQueryFlow.value = intent.query
            }

            is HomeIntent.ToggleSearchActive -> {
                _uiState.update { it.copy(isSearchActive = intent.isActive) }
                if (!intent.isActive) {
                    // Reset pencarian jika search bar ditutup
                    _uiState.update { it.copy(searchQuery = "", searchResults = emptyList()) }
                    searchQueryFlow.value = ""
                }
            }
        }
    }

    private fun observeSearchQuery() {
        viewModelScope.launch {
            searchQueryFlow
                .debounce(300)
                .distinctUntilChanged()
                .collectLatest { query ->
                    if (query.isNotBlank()) {
                        _uiState.update { it.copy(isSearching = true) }
                        val results = searchPokemonUseCase(query)
                        _uiState.update {
                            it.copy(searchResults = results, isSearching = false)
                        }
                    } else {
                        _uiState.update {
                            it.copy(searchResults = emptyList(), isSearching = false)
                        }
                    }
                }
        }
    }
}

sealed interface HomeIntent {
    data class UpdateSearchQuery(val query: String) : HomeIntent
    data class ToggleSearchActive(val isActive: Boolean) : HomeIntent
}

data class HomeUiState(
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val searchResults: List<PokemonListItemDomainModel> = emptyList(),
    val isSearching: Boolean = false
)
