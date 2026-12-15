package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ConsoleCatalog
import com.example.data.GameCollectionRepository
import com.example.data.GameEncyclopedia
import com.example.data.OnlineGameLookupService
import com.example.model.AchievementTier
import com.example.model.CatalogGame
import com.example.model.CopyCondition
import com.example.model.CustomAchievement
import com.example.model.OwnershipStatus
import com.example.model.UserGameEntry
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class MainBrowseMode(val label: String) {
    CONSOLES("Consoles"),
    SHELF("3D Shelf")
}

enum class ShelfDisplayStyle(val label: String) {
    SPINES("Spines"),
    CASES_3D("3D Cases")
}

enum class ShelfSortOption(val label: String) {
    RECENT("Recent"),
    TITLE("Title A-Z"),
    CONSOLE("Console"),
    METACRITIC("Metacritic"),
    RELEASE_DATE("Release Year")
}

class CollectionViewModel(
    private val repository: GameCollectionRepository,
    private val currentUserId: String,
    private val onlineLookup: OnlineGameLookupService = OnlineGameLookupService()
) : ViewModel() {

    val userGamesState: StateFlow<UiState<List<UserGameEntry>>> =
        repository.observeUserGames(currentUserId)
            .map<List<UserGameEntry>, UiState<List<UserGameEntry>>> { entries ->
                UiState.Success(entries.sortedByDescending { it.createdAt ?: Timestamp(0, 0) })
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing user games", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load collection"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private val _browseMode = MutableStateFlow(MainBrowseMode.CONSOLES)
    val browseMode: StateFlow<MainBrowseMode> = _browseMode.asStateFlow()

    private val _shelfStyle = MutableStateFlow(ShelfDisplayStyle.SPINES)
    val shelfStyle: StateFlow<ShelfDisplayStyle> = _shelfStyle.asStateFlow()

    private val _sortOption = MutableStateFlow(ShelfSortOption.CONSOLE)
    val sortOption: StateFlow<ShelfSortOption> = _sortOption.asStateFlow()

    private val _selectedConsoleIndex = MutableStateFlow(13) // Starts around Wii / Xbox 360 / PS3 era, swipeable across all 23!
    val selectedConsoleIndex: StateFlow<Int> = _selectedConsoleIndex.asStateFlow()

    private val _selectedOwnedGameId = MutableStateFlow<String?>(null)
    val selectedOwnedGameId: StateFlow<String?> = _selectedOwnedGameId.asStateFlow()

    private val _previewCatalogGame = MutableStateFlow<CatalogGame?>(null)
    val previewCatalogGame: StateFlow<CatalogGame?> = _previewCatalogGame.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _onlineSearchResults = MutableStateFlow<List<CatalogGame>>(emptyList())
    val onlineSearchResults: StateFlow<List<CatalogGame>> = _onlineSearchResults.asStateFlow()

    private val _isSearchingOnline = MutableStateFlow(false)
    val isSearchingOnline: StateFlow<Boolean> = _isSearchingOnline.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private var onlineSearchJob: Job? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedGameCustomAchievements: StateFlow<List<CustomAchievement>> =
        _selectedOwnedGameId.flatMapLatest { gameId ->
            if (gameId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.observeCustomAchievements(currentUserId, gameId)
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        Log.w(TAG, "Error observing custom achievements", firestoreError ?: error)
                        emit(emptyList())
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    fun setBrowseMode(mode: MainBrowseMode) {
        _browseMode.value = mode
    }

    fun toggleShelfStyle() {
        _shelfStyle.value = if (_shelfStyle.value == ShelfDisplayStyle.SPINES) {
            ShelfDisplayStyle.CASES_3D
        } else {
            ShelfDisplayStyle.SPINES
        }
    }

    fun setSortOption(option: ShelfSortOption) {
        _sortOption.value = option
    }

    fun setSelectedConsoleIndex(index: Int) {
        if (index in ConsoleCatalog.consoles.indices) {
            _selectedConsoleIndex.value = index
        }
    }

    fun openOwnedGameDetail(gameId: String) {
        _previewCatalogGame.value = null
        _selectedOwnedGameId.value = gameId
    }

    fun openCatalogGamePreview(game: CatalogGame) {
        _selectedOwnedGameId.value = null
        _previewCatalogGame.value = game
    }

    fun closeGameDetail() {
        _selectedOwnedGameId.value = null
        _previewCatalogGame.value = null
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun updateSearchQuery(query: String, preferredConsoleId: String) {
        _searchQuery.value = query
        onlineSearchJob?.cancel()
        if (query.trim().length < 2) {
            _onlineSearchResults.value = emptyList()
            _isSearchingOnline.value = false
            return
        }
        onlineSearchJob = viewModelScope.launch {
            _isSearchingOnline.value = true
            try {
                val results = onlineLookup.searchOnlineGames(query, preferredConsoleId)
                _onlineSearchResults.value = results
            } finally {
                _isSearchingOnline.value = false
            }
        }
    }

    fun addGameToShelf(
        game: CatalogGame,
        ownershipStatus: OwnershipStatus = OwnershipStatus.OWNED,
        condition: CopyCondition = CopyCondition.CIB,
        notes: String = "",
        openAfterAdd: Boolean = false
    ) {
        viewModelScope.launch {
            // Enrich Steam artwork/ratings if steamAppId is available and coverArtUrl is blank
            val enrichedGame = if (game.coverArtUrl.isBlank() && game.steamAppId != null) {
                val meta = onlineLookup.enrichSteamMetadata(game.steamAppId)
                if (meta != null) {
                    game.copy(
                        coverArtUrl = meta.coverArtUrl,
                        steamRatingPercent = if (meta.steamRatingPercent >= 0) meta.steamRatingPercent else game.steamRatingPercent,
                        metacriticScore = if (meta.metacriticScore >= 0) meta.metacriticScore else game.metacriticScore,
                        description = meta.description.ifBlank { game.description }
                    )
                } else {
                    game
                }
            } else {
                game
            }

            repository.addGameFromCatalog(
                userId = currentUserId,
                game = enrichedGame,
                ownershipStatus = ownershipStatus,
                condition = condition,
                personalNotes = notes
            ).onSuccess { newId ->
                _actionMessage.value = "Added ${enrichedGame.title} to your 3D shelf"
                if (openAfterAdd) {
                    _previewCatalogGame.value = null
                    _selectedOwnedGameId.value = newId
                }
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Could not save game"
            }
        }
    }

    fun addStarterShelfPack() {
        viewModelScope.launch {
            val starters = listOf(
                "wii_mario_kart_wii",
                "ps2_sotc",
                "x360_halo3",
                "switch_botw",
                "ps5_elden_ring",
                "n64_oot",
                "psp_crisis_core",
                "gba_emerald",
                "steam_hades"
            ).mapNotNull { GameEncyclopedia.findByCatalogId(it) }

            var addedCount = 0
            for (game in starters) {
                val res = repository.addGameFromCatalog(currentUserId, game)
                if (res.isSuccess) addedCount++
            }
            _actionMessage.value = "Added $addedCount classic games across 9 consoles to your shelf"
        }
    }

    fun toggleCatalogAchievement(entry: UserGameEntry, achievementId: String, totalCount: Long) {
        viewModelScope.launch {
            repository.toggleCatalogAchievement(
                userId = currentUserId,
                gameId = entry.id,
                achievementId = achievementId,
                currentUnlockedIds = entry.unlockedAchievementIds,
                totalAchievementsCount = totalCount
            ).onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to update achievement"
            }
        }
    }

    fun toggleCustomAchievement(gameId: String, achievement: CustomAchievement) {
        viewModelScope.launch {
            repository.toggleCustomAchievement(
                userId = currentUserId,
                gameId = gameId,
                achievementId = achievement.id,
                unlocked = !achievement.unlocked
            ).onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to toggle achievement"
            }
        }
    }

    fun addCustomAchievement(
        gameId: String,
        title: String,
        description: String,
        points: Int,
        tier: AchievementTier
    ) {
        viewModelScope.launch {
            repository.addCustomAchievement(
                userId = currentUserId,
                gameId = gameId,
                title = title,
                description = description,
                points = points,
                tier = tier
            ).onSuccess {
                _actionMessage.value = "Achievement added"
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to add achievement"
            }
        }
    }

    fun updateCopyDetails(
        gameId: String,
        ownershipStatus: OwnershipStatus,
        condition: CopyCondition,
        notes: String
    ) {
        viewModelScope.launch {
            repository.updateGameCopyDetails(
                userId = currentUserId,
                gameId = gameId,
                ownershipStatus = ownershipStatus,
                condition = condition,
                personalNotes = notes
            ).onSuccess {
                _actionMessage.value = "Saved copy details"
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to save details"
            }
        }
    }

    fun removeGameFromShelf(gameId: String) {
        viewModelScope.launch {
            repository.deleteGameFromCollection(currentUserId, gameId)
                .onSuccess {
                    closeGameDetail()
                    _actionMessage.value = "Removed from shelf"
                }
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "Failed to remove game"
                }
        }
    }

    private companion object {
        const val TAG = "CollectionVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
