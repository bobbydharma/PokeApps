package com.example.home.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.common.navigation.HomeRoutes
import com.example.home.domain.model.PokemonDetailDomainModel
import com.example.home.domain.usecase.GetPokemonDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPokemonDetailUseCase: GetPokemonDetailUseCase
) : ViewModel() {
    private val pokemonName: String = savedStateHandle.toRoute<HomeRoutes.DetailPokemon>().name

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        loadPokemonDetail()
    }

    fun onIntent(intent: DetailIntent) {
        when (intent) {
            is DetailIntent.Retry -> loadPokemonDetail()
        }
    }

    private fun loadPokemonDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            getPokemonDetailUseCase(pokemonName).fold(
                onSuccess = { detail ->
                    _uiState.update {
                        it.copy(pokemon = detail, isLoading = false)
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to load Pokemon detail"
                        )
                    }
                }
            )
        }
    }
}

sealed interface DetailIntent {
    data object Retry : DetailIntent
}

data class DetailUiState(
    val pokemon: PokemonDetailDomainModel? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)
