package com.example.home.presentation.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.common.ui.component.ErrorMessage
import com.example.common.ui.component.LoadingIndicator
import com.example.common.ui.theme.PokeAppsTheme
import com.example.home.domain.model.PokemonListItemDomainModel
import com.example.home.presentation.home.component.PokemonListItemCard
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun HomeScreen(
    onPokemonClick: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pagingItems = viewModel.pokemonPagingData.collectAsLazyPagingItems()

    HomeContent(
        uiState = uiState,
        pagingItems = pagingItems,
        onSearchQueryChange = { viewModel.onIntent(HomeIntent.UpdateSearchQuery(it)) },
        onSearchActiveChange = { viewModel.onIntent(HomeIntent.ToggleSearchActive(it)) },
        onPokemonClick = onPokemonClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    uiState: HomeUiState,
    pagingItems: LazyPagingItems<PokemonListItemDomainModel>,
    onSearchQueryChange: (String) -> Unit,
    onSearchActiveChange: (Boolean) -> Unit,
    onPokemonClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text = "Pokemon")
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },

        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = modifier.fillMaxSize()
                .padding(paddingValues)
        ) {
            SearchBar(
                inputField = {
                    SearchBarDefaults.InputField(
                        query = uiState.searchQuery,
                        onQueryChange = onSearchQueryChange,
                        onSearch = { },
                        expanded = uiState.isSearchActive,
                        onExpandedChange = onSearchActiveChange,
                        placeholder = { Text("Search Pokemon...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        trailingIcon = {
                            if (uiState.isSearchActive) {
                                IconButton(onClick = { onSearchActiveChange(false) }) {
                                    Icon(Icons.Default.Close, contentDescription = "Close search")
                                }
                            }
                        }
                    )
                },
                expanded = uiState.isSearchActive,
                onExpandedChange = onSearchActiveChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (uiState.isSearchActive) 0.dp else 16.dp)
            ) {
                when {
                    uiState.isSearching -> {
                        LoadingIndicator()
                    }

                    uiState.searchResults.isEmpty() && uiState.searchQuery.isNotBlank() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No Pokemon found",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    else -> {
                        LazyColumn(modifier = Modifier.fillMaxWidth()) {
                            items(items = uiState.searchResults, key = { it.id }) { pokemon ->
                                PokemonListItemCard(
                                    pokemon = pokemon,
                                    onClick = {
                                        onSearchActiveChange(false)
                                        onPokemonClick(pokemon.name)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            PokemonPagingList(
                pagingItems = pagingItems,
                onPokemonClick = onPokemonClick
            )
        }
    }
}

@Composable
private fun PokemonPagingList(
    pagingItems: LazyPagingItems<PokemonListItemDomainModel>,
    onPokemonClick: (String) -> Unit
) {
    when (pagingItems.loadState.refresh) {
        is LoadState.Loading -> {
            LoadingIndicator()
        }
        is LoadState.Error -> {
            val error = (pagingItems.loadState.refresh as LoadState.Error).error
            ErrorMessage(
                message = error.localizedMessage ?: "Failed to load Pokemon",
                onRetry = { pagingItems.retry() }
            )
        }
        is LoadState.NotLoading -> {
            if (pagingItems.itemCount == 0) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No Pokemon available", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(
                        count = pagingItems.itemCount,
                        key = pagingItems.itemKey { it.id }
                    ) { index ->
                        val pokemon = pagingItems[index]
                        if (pokemon != null) {
                            PokemonListItemCard(
                                pokemon = pokemon,
                                onClick = { onPokemonClick(pokemon.name) }
                            )
                        }
                    }

                    when (val appendState = pagingItems.loadState.append) {
                        is LoadState.Loading -> {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                        is LoadState.Error -> {
                            item {
                                ErrorMessage(
                                    message = appendState.error.localizedMessage ?: "Error loading more",
                                    onRetry = { pagingItems.retry() },
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                        else -> {}
                    }
                }
            }
        }
    }
}

/**
 * Preview Section
 */

@Preview(showBackground = true, name = "1. Home - Default (List Biasa)")
@Composable
private fun HomeContentDefaultPreview() {
     val mockPagingData = listOf(
        PokemonListItemDomainModel(id = 1, name = "bulbasaur", ""),
        PokemonListItemDomainModel(id = 2, name = "ivysaur", ""),
        PokemonListItemDomainModel(id = 3, name = "venusaur", ""),
        PokemonListItemDomainModel(id = 4, name = "charmander", ""),
        PokemonListItemDomainModel(id = 25, name = "pikachu", "")
    )

    val pagingData = PagingData.from(
        data = mockPagingData,
        sourceLoadStates = LoadStates(
            refresh = LoadState.NotLoading(endOfPaginationReached = false),
            prepend = LoadState.NotLoading(endOfPaginationReached = false),
            append = LoadState.NotLoading(endOfPaginationReached = false)
        )
    )
    val pagingItems = MutableStateFlow(pagingData).collectAsLazyPagingItems()

    PokeAppsTheme {
        HomeContent(
            uiState = HomeUiState(
                searchQuery = "",
                isSearchActive = false,
                isSearching = false,
                searchResults = emptyList()
            ),
            pagingItems = pagingItems,
            onSearchQueryChange = {},
            onSearchActiveChange = {},
            onPokemonClick = {}
        )
    }
}
