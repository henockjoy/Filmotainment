package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface Screen {
    object Home : Screen
    data class MovieDetails(val movie: Movie) : Screen
    data class TvDetails(val tvShow: TvSeries) : Screen
    data class Player(val title: String, val embedUrl: String) : Screen
    object Search : Screen
}

enum class MediaTab {
    MOVIES, TV_SHOWS
}

class FilmotainmentViewModel : ViewModel() {
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Home)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _backstack = MutableStateFlow<List<Screen>>(listOf(Screen.Home))

    private val _isDemoMode = MutableStateFlow(false)
    val isDemoMode: StateFlow<Boolean> = _isDemoMode.asStateFlow()

    private val _apiKey = MutableStateFlow("")
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResultsMovies = MutableStateFlow<List<Movie>>(emptyList())
    val searchResultsMovies: StateFlow<List<Movie>> = _searchResultsMovies.asStateFlow()

    private val _searchResultsTv = MutableStateFlow<List<TvSeries>>(emptyList())
    val searchResultsTv: StateFlow<List<TvSeries>> = _searchResultsTv.asStateFlow()

    // Home feed categories
    private val _popularMovies = MutableStateFlow<List<Movie>>(emptyList())
    val popularMovies: StateFlow<List<Movie>> = _popularMovies.asStateFlow()

    private val _nowPlayingMovies = MutableStateFlow<List<Movie>>(emptyList())
    val nowPlayingMovies: StateFlow<List<Movie>> = _nowPlayingMovies.asStateFlow()

    private val _popularTv = MutableStateFlow<List<TvSeries>>(emptyList())
    val popularTv: StateFlow<List<TvSeries>> = _popularTv.asStateFlow()

    private val _topRatedTv = MutableStateFlow<List<TvSeries>>(emptyList())
    val topRatedTv: StateFlow<List<TvSeries>> = _topRatedTv.asStateFlow()

    // Details state
    private val _selectedMovieCredits = MutableStateFlow<List<Cast>>(emptyList())
    val selectedMovieCredits: StateFlow<List<Cast>> = _selectedMovieCredits.asStateFlow()

    private val _selectedMovieSimilar = MutableStateFlow<List<Movie>>(emptyList())
    val selectedMovieSimilar: StateFlow<List<Movie>> = _selectedMovieSimilar.asStateFlow()

    private val _selectedTvCredits = MutableStateFlow<List<Cast>>(emptyList())
    val selectedTvCredits: StateFlow<List<Cast>> = _selectedTvCredits.asStateFlow()

    private val _selectedTvSimilar = MutableStateFlow<List<TvSeries>>(emptyList())
    val selectedTvSimilar: StateFlow<List<TvSeries>> = _selectedTvSimilar.asStateFlow()

    private val _selectedTvSeasonDetails = MutableStateFlow<SeasonDetails?>(null)
    val selectedTvSeasonDetails: StateFlow<SeasonDetails?> = _selectedTvSeasonDetails.asStateFlow()

    private val _selectedTvDetails = MutableStateFlow<TvSeries?>(null)
    val selectedTvDetails: StateFlow<TvSeries?> = _selectedTvDetails.asStateFlow()

    private val _selectedMovieDetails = MutableStateFlow<Movie?>(null)
    val selectedMovieDetails: StateFlow<Movie?> = _selectedMovieDetails.asStateFlow()

    private val _selectedTvImdbId = MutableStateFlow<String?>(null)
    val selectedTvImdbId: StateFlow<String?> = _selectedTvImdbId.asStateFlow()

    private val demoImdbIds = mapOf(
        693134 to "tt15239678", // Dune: Part Two
        872585 to "tt15398776", // Oppenheimer
        157336 to "tt0816692",  // Interstellar
        324857 to "tt4633694",  // Spider-Man: Into the Spider-Verse
        27205 to "tt1375666",   // Inception
        119051 to "tt13443470", // Wednesday
        66732 to "tt5013056",   // Stranger Things
        93405 to "tt10919420"   // Squid Game
    )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMsg = MutableStateFlow<String?>(null)
    val errorMsg: StateFlow<String?> = _errorMsg.asStateFlow()

    private var api: TMDBApi? = null

    init {
        // Read key from BuildConfig (injected via secrets plugin from .env)
        val key = try {
            BuildConfig.TMDB_API_KEY
        } catch (e: Exception) {
            ""
        }
        
        val isKeyPlaceholder = key.isEmpty() || key == "TMDB_API_KEY_PLACEHOLDER" || key == "MY_TMDB_API_KEY"
        _apiKey.value = if (isKeyPlaceholder) "" else key

        if (isKeyPlaceholder) {
            enableDemoMode()
        } else {
            initializeApi(key)
        }
    }

    fun updateApiKey(newKey: String) {
        _apiKey.value = newKey
        if (newKey.trim().isEmpty()) {
            enableDemoMode()
        } else {
            _isDemoMode.value = false
            _errorMsg.value = null
            initializeApi(newKey.trim())
        }
    }

    private fun initializeApi(key: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                api = TMDBService.create(key)
                loadHomeFeed()
                _isDemoMode.value = false
            } catch (e: Exception) {
                _errorMsg.value = "Failed to load TMDB service: ${e.localizedMessage}"
                enableDemoMode()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun enableDemoMode() {
        _isDemoMode.value = true
        _errorMsg.value = null
        // Populate feed with pre-loaded beautiful demo data
        _popularMovies.value = TMDBDemoData.movies
        _nowPlayingMovies.value = TMDBDemoData.movies.shuffled()
        _popularTv.value = TMDBDemoData.tvSeries
        _topRatedTv.value = TMDBDemoData.tvSeries.shuffled()
    }

    fun navigateTo(screen: Screen) {
        val currentList = _backstack.value.toMutableList()
        currentList.add(screen)
        _backstack.value = currentList
        _currentScreen.value = screen
    }

    fun navigateBack(): Boolean {
        val currentList = _backstack.value.toMutableList()
        if (currentList.size > 1) {
            currentList.removeAt(currentList.lastIndex)
            _backstack.value = currentList
            _currentScreen.value = currentList.last()
            return true
        }
        return false
    }

    fun search(query: String) {
        _searchQuery.value = query
        if (query.trim().isEmpty()) {
            _searchResultsMovies.value = emptyList()
            _searchResultsTv.value = emptyList()
            return
        }

        viewModelScope.launch {
            if (_isDemoMode.value) {
                // Perform demo filtering
                _searchResultsMovies.value = TMDBDemoData.movies.filter {
                    it.title?.contains(query, ignoreCase = true) == true ||
                            it.overview?.contains(query, ignoreCase = true) == true
                }
                _searchResultsTv.value = TMDBDemoData.tvSeries.filter {
                    it.name?.contains(query, ignoreCase = true) == true ||
                            it.overview?.contains(query, ignoreCase = true) == true
                }
            } else {
                val currentApi = api ?: return@launch
                _isLoading.value = true
                try {
                    val moviesRes = currentApi.searchMovies(query)
                    val tvRes = currentApi.searchTvSeries(query)
                    _searchResultsMovies.value = moviesRes.results
                    _searchResultsTv.value = tvRes.results
                } catch (e: Exception) {
                    _errorMsg.value = "Search error: ${e.localizedMessage}"
                } finally {
                    _isLoading.value = false
                }
            }
        }
    }

    fun loadHomeFeed() {
        if (_isDemoMode.value) {
            return
        }
        val currentApi = api ?: return
        viewModelScope.launch {
            _isLoading.value = true
            _errorMsg.value = null
            try {
                _popularMovies.value = currentApi.getPopularMovies().results
                _nowPlayingMovies.value = currentApi.getNowPlayingMovies().results
                _popularTv.value = currentApi.getPopularTvSeries().results
                _topRatedTv.value = currentApi.getTopRatedTvSeries().results
            } catch (e: Exception) {
                _errorMsg.value = "TMDB API Error: ${e.localizedMessage}. Falling back to demo preview."
                enableDemoMode()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadMovieDetails(movieId: Int) {
        if (_isDemoMode.value) {
            val baseMovie = TMDBDemoData.movies.firstOrNull { it.id == movieId } ?: TMDBDemoData.movies.first()
            _selectedMovieDetails.value = baseMovie.copy(imdb_id = demoImdbIds[movieId] ?: "tt0371746")
            _selectedMovieCredits.value = TMDBDemoData.demoCastMovie[movieId] ?: emptyList()
            _selectedMovieSimilar.value = TMDBDemoData.movies.filter { it.id != movieId }
            return
        }
        val currentApi = api ?: return
        viewModelScope.launch {
            try {
                val creditsRes = currentApi.getMovieCredits(movieId)
                _selectedMovieCredits.value = creditsRes.cast ?: emptyList()
                val similarRes = currentApi.getMovieRecommendations(movieId)
                _selectedMovieSimilar.value = similarRes.results
                
                // Fetch full details
                val movieDet = currentApi.getMovieDetails(movieId)
                _selectedMovieDetails.value = movieDet
            } catch (e: Exception) {
                // Silent fallback
            }
        }
    }

    fun loadTvDetails(tvId: Int) {
        if (_isDemoMode.value) {
            val baseTv = TMDBDemoData.tvSeries.firstOrNull { it.id == tvId } ?: TMDBDemoData.tvSeries.first()
            val finalTv = baseTv.copy(
                number_of_seasons = when (tvId) {
                    119051 -> 1
                    66732 -> 4
                    93405 -> 1 // Squid Game
                    else -> 1
                },
                imdb_id = demoImdbIds[tvId] ?: "tt0371746"
            )
            _selectedTvDetails.value = finalTv
            _selectedTvImdbId.value = demoImdbIds[tvId] ?: "tt0371746"
            _selectedTvCredits.value = TMDBDemoData.demoCastTv[tvId] ?: emptyList()
            _selectedTvSimilar.value = TMDBDemoData.tvSeries.filter { it.id != tvId }
            _selectedTvSeasonDetails.value = TMDBDemoData.demoSeasons[tvId]
            return
        }
        val currentApi = api ?: return
        viewModelScope.launch {
            try {
                val creditsRes = currentApi.getTvCredits(tvId)
                _selectedTvCredits.value = creditsRes.cast ?: emptyList()
                val similarRes = currentApi.getTvRecommendations(tvId)
                _selectedTvSimilar.value = similarRes.results
                
                // Fetch details of Series to get total seasons, then load season 1
                val seriesDetails = currentApi.getTvDetails(tvId)
                _selectedTvDetails.value = seriesDetails
                
                // Fetch external IDs
                try {
                    val extIds = currentApi.getTvExternalIds(tvId)
                    _selectedTvImdbId.value = extIds.imdb_id
                } catch (e: Exception) {
                    _selectedTvImdbId.value = null
                }

                val totalSeasons = seriesDetails.number_of_seasons ?: 1
                if (totalSeasons > 0) {
                    loadTvSeason(tvId, 1)
                }
            } catch (e: Exception) {
                // Silent fallback
            }
        }
    }

    fun loadTvSeason(tvId: Int, seasonNumber: Int) {
        if (_isDemoMode.value) {
            _selectedTvSeasonDetails.value = TMDBDemoData.demoSeasons[tvId]?.copy(season_number = seasonNumber)
            return
        }
        val currentApi = api ?: return
        viewModelScope.launch {
            try {
                val seasonDetails = currentApi.getSeasonDetails(tvId, seasonNumber)
                _selectedTvSeasonDetails.value = seasonDetails
            } catch (e: Exception) {
                _selectedTvSeasonDetails.value = null
            }
        }
    }
}
