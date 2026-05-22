package com.example.ui.screens

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.*
import com.example.ui.FilmotainmentViewModel
import com.example.ui.MediaTab
import com.example.ui.Screen
import com.example.ui.theme.*
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilmotainmentApp(
    viewModel: FilmotainmentViewModel = viewModel()
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isDemoMode by viewModel.isDemoMode.collectAsState()
    val errorMsg by viewModel.errorMsg.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var showSplash by remember { mutableStateOf(true) }

    // Back button state interception
    BackHandler(enabled = currentScreen != Screen.Home && !showSplash) {
        viewModel.navigateBack()
    }

    MyApplicationTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = DarkBg,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Background dark radial visual ambiance
                Spacer(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(DarkSurface, DarkBg),
                                radius = 1000f
                            )
                        )
                )

                if (showSplash) {
                    SplashOpeningScreen(onTimeout = { showSplash = false })
                } else {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(animationSpec = tween(600)),
                        exit = fadeOut()
                    ) {
                        when (val screen = currentScreen) {
                            is Screen.Home -> {
                                HomeScreen(viewModel = viewModel)
                            }
                            is Screen.MovieDetails -> {
                                MovieDetailsScreen(movie = screen.movie, viewModel = viewModel)
                            }
                            is Screen.TvDetails -> {
                                TvDetailsScreen(tvShow = screen.tvShow, viewModel = viewModel)
                            }
                            is Screen.Player -> {
                                PlayerScreen(title = screen.title, url = screen.embedUrl) {
                                    viewModel.navigateBack()
                                }
                            }
                            is Screen.Search -> {
                                SearchScreen(viewModel = viewModel)
                            }
                        }
                    }

                    // Global API warning banner when in Demo Mode
                    if (isDemoMode) {
                        Card(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
                                .fillMaxWidth()
                                .testTag("demo_mode_banner"),
                            colors = CardDefaults.cardColors(
                                containerColor = DarkSurfaceVariant.copy(alpha = 0.95f),
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SecondaryGold.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Preview Sandbox Active",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = SecondaryGold
                                    )
                                    Text(
                                        text = "Configure TMDB_API_KEY in the AI Studio Secrets panel to unlock full online catalogs.",
                                        fontSize = 11.sp,
                                        color = TextSecondary,
                                        lineHeight = 14.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                // API Manual Input Trigger
                                var showApiKeyDialog by remember { mutableStateOf(false) }
                                TextButton(
                                    onClick = { showApiKeyDialog = true },
                                    modifier = Modifier.testTag("set_key_btn")
                                ) {
                                    Text("SET KEY", color = PrimaryNeon, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                if (showApiKeyDialog) {
                                    ApiKeyInputDialog(
                                        initialKey = viewModel.apiKey.collectAsState().value,
                                        onDismiss = { showApiKeyDialog = false },
                                        onSave = { key ->
                                            viewModel.updateApiKey(key)
                                            showApiKeyDialog = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Global loading overlay indicator
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = PrimaryNeon,
                            modifier = Modifier.testTag("global_loader")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ApiKeyInputDialog(
    initialKey: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var keyText by remember { mutableStateOf(initialKey) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configure TMDB API Key", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    "To streams live catalogs, paste your V3 API key. You can also define it securely as TMDB_API_KEY inside AI Studio's Secrets panel.",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                OutlinedTextField(
                    value = keyText,
                    onValueChange = { keyText = it },
                    label = { Text("TMDB API Key (v3)") },
                    textStyle = TextStyle(color = TextPrimary),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryNeon,
                        unfocusedBorderColor = TextSecondary,
                        focusedLabelColor = PrimaryNeon
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("api_key_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(keyText) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.White)
            ) {
                Text("Save & Load")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
        containerColor = DarkSurface,
        shape = RoundedCornerShape(16.dp)
    )
}

// Helper to provide robust image poster urls with generic backup loading
fun getPosterUrl(path: String?): String {
    if (path.isNullOrEmpty()) {
        return "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?q=80&w=500" // Cinematography backdrop fallback
    }
    if (path.startsWith("/")) {
        return "https://image.tmdb.org/t/p/w500$path"
    }
    return path
}

fun getBackdropUrl(path: String?): String {
    if (path.isNullOrEmpty()) {
        return "https://images.unsplash.com/photo-1536440136628-849c177e76a1?q=80&w=800" // Cinema projection backdrop
    }
    if (path.startsWith("/")) {
        return "https://image.tmdb.org/t/p/original$path"
    }
    return path
}

@Composable
fun HomeScreen(viewModel: FilmotainmentViewModel) {
    val popularMovies by viewModel.popularMovies.collectAsState()
    val nowPlayingMovies by viewModel.nowPlayingMovies.collectAsState()
    val popularTv by viewModel.popularTv.collectAsState()
    val topRatedTv by viewModel.topRatedTv.collectAsState()

    var activeTab by remember { mutableStateOf(MediaTab.MOVIES) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 120.dp) // buffer for bottom sandbox warning
    ) {
        // App bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // App Logo
                Image(
                    painter = painterResource(id = com.example.R.drawable.filmotainment_logo),
                    contentDescription = "Filmotainment Logo",
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Filmotainment",
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        letterSpacing = 0.5.sp,
                        color = Color.White
                    )
                )
            }
            // Navigate to Search
            IconButton(
                onClick = { viewModel.navigateTo(Screen.Search) },
                modifier = Modifier
                    .background(DarkSurface, shape = CircleShape)
                    .size(42.dp)
                    .testTag("search_action_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = PrimaryNeon
                )
            }
        }

        // Hero Spotlight Banner
        if (activeTab == MediaTab.MOVIES && popularMovies.isNotEmpty()) {
            SpotlightHeroBanner(
                mediaItem = popularMovies.first(),
                onDetailClick = { viewModel.navigateTo(Screen.MovieDetails(popularMovies.first())) },
                onPlayClick = {
                    viewModel.navigateTo(
                        Screen.Player(
                            title = popularMovies.first().title ?: "Movie",
                            embedUrl = "https://vidking.net/embed/movie/${popularMovies.first().id}"
                        )
                    )
                }
            )
        } else if (activeTab == MediaTab.TV_SHOWS && popularTv.isNotEmpty()) {
            SpotlightHeroBannerTv(
                mediaItem = popularTv.first(),
                onDetailClick = { viewModel.navigateTo(Screen.TvDetails(popularTv.first())) },
                onPlayClick = {
                    viewModel.navigateTo(
                        Screen.Player(
                            title = popularTv.first().name ?: "Series",
                            embedUrl = "https://vidking.net/embed/tv/${popularTv.first().id}/1/1"
                        )
                    )
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Custom Cinematic Segment Tab Row
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .background(DarkSurface, shape = RoundedCornerShape(12.dp))
                .padding(4.dp)
                .fillMaxWidth()
        ) {
            Button(
                onClick = { activeTab = MediaTab.MOVIES },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("movies_tab_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeTab == MediaTab.MOVIES) PrimaryNeon else Color.Transparent,
                    contentColor = if (activeTab == MediaTab.MOVIES) Color.White else TextSecondary
                ),
                shape = RoundedCornerShape(8.dp),
                elevation = null
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Movies",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Movies", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Button(
                onClick = { activeTab = MediaTab.TV_SHOWS },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("tv_tab_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeTab == MediaTab.TV_SHOWS) PrimaryNeon else Color.Transparent,
                    contentColor = if (activeTab == MediaTab.TV_SHOWS) Color.White else TextSecondary
                ),
                shape = RoundedCornerShape(8.dp),
                elevation = null
            ) {
                Icon(
                    imageVector = Icons.Default.List,
                    contentDescription = "Series",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Series", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Categories list
        if (activeTab == MediaTab.MOVIES) {
            MediaCategoryRow(
                title = "Popular Updates",
                items = popularMovies,
                onItemClick = { viewModel.navigateTo(Screen.MovieDetails(it)) }
            )
            Spacer(modifier = Modifier.height(24.dp))
            MediaCategoryRow(
                title = "Now Streaming",
                items = nowPlayingMovies,
                onItemClick = { viewModel.navigateTo(Screen.MovieDetails(it)) }
            )
        } else {
            TvCategoryRow(
                title = "Popular Series",
                items = popularTv,
                onItemClick = { viewModel.navigateTo(Screen.TvDetails(it)) }
            )
            Spacer(modifier = Modifier.height(24.dp))
            TvCategoryRow(
                title = "Critically Acclaimed",
                items = topRatedTv,
                onItemClick = { viewModel.navigateTo(Screen.TvDetails(it)) }
            )
        }
    }
}

@Composable
fun SpotlightHeroBanner(
    mediaItem: Movie,
    onDetailClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onDetailClick() }
            .testTag("spotlight_hero")
    ) {
        // Backdrop Image
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(getBackdropUrl(mediaItem.backdrop_path))
                .crossfade(true)
                .build(),
            contentDescription = mediaItem.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Overlay Cinematic Gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.4f),
                            Color.Black.copy(alpha = 0.95f)
                        )
                    )
                )
        )

        // Title and Actions centered on layout base
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SecondaryGold.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Text(
                    text = "LATEST SPOTLIGHT",
                    color = SecondaryGold,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(
                text = mediaItem.title ?: "Spotlight Title",
                style = TextStyle(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    color = Color.White
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = StarYellow,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${mediaItem.vote_average.toString().take(3)} rating",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = mediaItem.release_date?.take(4) ?: "Unknown",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row {
                Button(
                    onClick = onPlayClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryNeon,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("hero_play_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PLAY SCREEN", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(10.dp))
                OutlinedButton(
                    onClick = onDetailClick,
                    border = BorderStroke(1.dp, Color.White),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("hero_details_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("DETAILS", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SpotlightHeroBannerTv(
    mediaItem: TvSeries,
    onDetailClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onDetailClick() }
            .testTag("spotlight_hero_tv")
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(getBackdropUrl(mediaItem.backdrop_path))
                .crossfade(true)
                .build(),
            contentDescription = mediaItem.name,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.4f),
                            Color.Black.copy(alpha = 0.95f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = PrimaryNeon.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Text(
                    text = "SPOTLIGHT TV",
                    color = PrimaryNeon,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(
                text = mediaItem.name ?: "Series Spotlight",
                style = TextStyle(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    color = Color.White
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = StarYellow,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${mediaItem.vote_average.toString().take(3)} rating",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = mediaItem.first_air_date?.take(4) ?: "Unknown",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row {
                Button(
                    onClick = onPlayClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryNeon,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("hero_tv_play_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PLAY S1:E2", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(10.dp))
                OutlinedButton(
                    onClick = onDetailClick,
                    border = BorderStroke(1.dp, Color.White),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("hero_tv_details_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("DETAILS", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MediaCategoryRow(
    title: String,
    items: List<Movie>,
    onItemClick: (Movie) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White
            ),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(items) { movie ->
                MovieCard(movie = movie, onClick = { onItemClick(movie) })
            }
        }
    }
}

@Composable
fun TvCategoryRow(
    title: String,
    items: List<TvSeries>,
    onItemClick: (TvSeries) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White
            ),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(items) { tv ->
                TvCard(tvShow = tv, onClick = { onItemClick(tv) })
            }
        }
    }
}

@Composable
fun MovieCard(
    movie: Movie,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .clickable { onClick() }
            .testTag("movie_card_${movie.id}")
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(getPosterUrl(movie.poster_path))
                .crossfade(true)
                .build(),
            contentDescription = movie.title,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, DarkSurfaceVariant, RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = movie.title ?: "Movie Name",
            color = TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 2.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = StarYellow,
                modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = movie.vote_average.toString().take(3),
                color = TextSecondary,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = movie.release_date?.take(4) ?: "",
                color = TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun TvCard(
    tvShow: TvSeries,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .clickable { onClick() }
            .testTag("tv_card_${tvShow.id}")
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(getPosterUrl(tvShow.poster_path))
                .crossfade(true)
                .build(),
            contentDescription = tvShow.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, DarkSurfaceVariant, RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = tvShow.name ?: "Series Name",
            color = TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 2.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = StarYellow,
                modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = tvShow.vote_average.toString().take(3),
                color = TextSecondary,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = tvShow.first_air_date?.take(4) ?: "",
                color = TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}

// DETAILS SCREENS - MATCHES TMDB EXACTLY
@Composable
fun MovieDetailsScreen(
    movie: Movie,
    viewModel: FilmotainmentViewModel
) {
    val selectedMovieCredits by viewModel.selectedMovieCredits.collectAsState()
    val selectedMovieSimilar by viewModel.selectedMovieSimilar.collectAsState()
    val selectedMovieDetails by viewModel.selectedMovieDetails.collectAsState()

    val detailedMovie = selectedMovieDetails ?: movie
    val imdbId = detailedMovie.imdb_id ?: "tt0371746"

    var activeServerIndex by remember { mutableStateOf(0) }

    LaunchedEffect(movie.id) {
        viewModel.loadMovieDetails(movie.id)
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 120.dp)
    ) {
        // High quality full-size header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(getBackdropUrl(movie.backdrop_path))
                    .crossfade(true)
                    .build(),
                contentDescription = movie.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Blur & Dark Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.5f),
                                DarkBg
                            )
                        )
                    )
            )

            // Back button
            IconButton(
                onClick = { viewModel.navigateBack() },
                modifier = Modifier
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.5f), shape = CircleShape)
                    .size(44.dp)
                    .align(Alignment.TopStart)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
        }

        // Main Title Block & Floating poster overlap
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .offset(y = (-60).dp),
            verticalAlignment = Alignment.Bottom
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(getPosterUrl(movie.poster_path))
                    .crossfade(true)
                    .build(),
                contentDescription = movie.title,
                modifier = Modifier
                    .width(110.dp)
                    .height(165.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(2.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                    .shadow(elevation = 16.dp, shape = RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text(
                    text = movie.title ?: "Movie Details",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 28.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                
                // Score indicator and year
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Rating circle approximation
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color.Black, shape = CircleShape)
                            .border(2.dp, MatchGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${(movie.vote_average * 10).roundToInt()}%",
                            color = MatchGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Release: ${movie.release_date ?: "Unknown"}",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        val runtimeStr = if (movie.runtime != null) "${movie.runtime} min" else "Variable"
                        Text(
                            text = "Duration: $runtimeStr",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Standard TMDB description layout below poster offset
        Column(
            modifier = Modifier
                .offset(y = (-40).dp)
                .padding(horizontal = 16.dp)
        ) {
            // Genre flows
            val currentGenres = detailedMovie.genres ?: movie.genres
            if (!currentGenres.isNullOrEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    currentGenres.forEach { genre ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkSurface),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(0.5.dp, TextSecondary.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = genre.name,
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // GORGEOUS SERVER SELECTOR ROW
            Text(
                text = "Alternative Streaming Servers:",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 16.dp)
            ) {
                val servers = listOf("Vidking (TMDB)", "Vidsrc.to (IMDb)", "Vidsrc.xyz (IMDb)", "IMDb Official")
                servers.forEachIndexed { index, name ->
                    val isSelected = activeServerIndex == index
                    Card(
                        modifier = Modifier
                            .clickable { activeServerIndex = index }
                            .testTag("movie_server_tab_$index"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) PrimaryNeon else DarkSurface,
                            contentColor = if (isSelected) Color.White else TextPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.5.dp, TextSecondary.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = name,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Gradient Play Button
            Button(
                onClick = {
                    val finalUrl = when (activeServerIndex) {
                        0 -> "https://vidking.net/embed/movie/${movie.id}"
                        1 -> "https://vidsrc.to/embed/movie/$imdbId"
                        2 -> "https://vidsrc.xyz/embed/movie/$imdbId"
                        else -> "https://m.imdb.com/title/$imdbId/"
                    }
                    viewModel.navigateTo(
                        Screen.Player(
                            title = movie.title ?: "Streaming",
                            embedUrl = finalUrl
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("movie_play_stream_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryNeon
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "PLAY MOVIE STREAM",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Slogan Tagline
            if (!movie.tagline.isNullOrEmpty()) {
                Text(
                    text = "\"${movie.tagline}\"",
                    style = TextStyle(
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium,
                        color = SecondaryGold,
                        fontSize = 14.sp
                    ),
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            // Overview Section
            Text(
                text = "Overview",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = movie.overview ?: "No overview plot available.",
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Cast / Credits
            if (selectedMovieCredits.isNotEmpty()) {
                Text(
                    text = "Top Billed Cast",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                ) {
                    items(selectedMovieCredits) { actor ->
                        CastMemberCard(actor = actor)
                    }
                }
            }

            // Similar Movies / Recommendations
            if (selectedMovieSimilar.isNotEmpty()) {
                Text(
                    text = "Recommendations",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(selectedMovieSimilar) { similar ->
                        MovieCard(movie = similar, onClick = { viewModel.navigateTo(Screen.MovieDetails(similar)) })
                    }
                }
            }
        }
    }
}

@Composable
fun CastMemberCard(actor: Cast) {
    Card(
        modifier = Modifier
            .width(100.dp)
            .border(0.5.dp, DarkSurfaceVariant, RoundedCornerShape(10.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data("https://image.tmdb.org/t/p/w185${actor.profile_path ?: ""}")
                    .placeholder(com.example.R.drawable.ic_launcher_background) // standard fallback drawable
                    .error(com.example.R.drawable.ic_launcher_background)
                    .crossfade(true)
                    .build(),
                contentDescription = actor.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(6.dp)) {
                Text(
                    text = actor.name,
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = actor.character ?: "Actor",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 11.sp
                )
            }
        }
    }
}


@Composable
fun TvDetailsScreen(
    tvShow: TvSeries,
    viewModel: FilmotainmentViewModel
) {
    val selectedTvCredits by viewModel.selectedTvCredits.collectAsState()
    val selectedTvSimilar by viewModel.selectedTvSimilar.collectAsState()
    val selectedTvSeasonDetails by viewModel.selectedTvSeasonDetails.collectAsState()
    val selectedTvDetails by viewModel.selectedTvDetails.collectAsState()
    val selectedTvImdbId by viewModel.selectedTvImdbId.collectAsState()

    val detailedTvShow = selectedTvDetails ?: tvShow
    val imdbId = selectedTvImdbId ?: "tt0371746"

    var selectedSeasonNumber by remember { mutableStateOf(1) }
    var activeTvServerIndex by remember { mutableStateOf(0) }

    LaunchedEffect(tvShow.id) {
        viewModel.loadTvDetails(tvShow.id)
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 120.dp)
    ) {
        // Backdrop backdrop image header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(getBackdropUrl(tvShow.backdrop_path))
                    .crossfade(true)
                    .build(),
                contentDescription = tvShow.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Blur & Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.5f),
                                DarkBg
                            )
                        )
                    )
            )

            // Back button
            IconButton(
                onClick = { viewModel.navigateBack() },
                modifier = Modifier
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.5f), shape = CircleShape)
                    .size(44.dp)
                    .align(Alignment.TopStart)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
        }

        // Title Row and Poster overlapping
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .offset(y = (-60).dp),
            verticalAlignment = Alignment.Bottom
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(getPosterUrl(tvShow.poster_path))
                    .crossfade(true)
                    .build(),
                contentDescription = tvShow.name,
                modifier = Modifier
                    .width(110.dp)
                    .height(165.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(2.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                    .shadow(elevation = 16.dp, shape = RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text(
                    text = tvShow.name ?: "Series Details",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 28.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // TMDB circle score gauge
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color.Black, shape = CircleShape)
                            .border(2.dp, MatchGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${(tvShow.vote_average * 10).roundToInt()}%",
                            color = MatchGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "First Air: ${tvShow.first_air_date ?: "Unknown"}",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        val seasonsStr = if (detailedTvShow.number_of_seasons != null) "${detailedTvShow.number_of_seasons} Seasons" else "Continuous"
                        Text(
                            text = seasonsStr,
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Description Body Block below poster overlap
        Column(
            modifier = Modifier
                .offset(y = (-40).dp)
                .padding(horizontal = 16.dp)
        ) {
            // Genre nodes
            val currentGenres = detailedTvShow.genres ?: tvShow.genres
            if (!currentGenres.isNullOrEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    currentGenres.forEach { genre ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkSurface),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(0.5.dp, TextSecondary.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = genre.name,
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tagline
            val currentTagline = detailedTvShow.tagline ?: tvShow.tagline
            if (!currentTagline.isNullOrEmpty()) {
                Text(
                    text = "\"$currentTagline\"",
                    style = TextStyle(
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium,
                        color = SecondaryGold,
                        fontSize = 14.sp
                    ),
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            // Synopsis Plot Overview
            Text(
                text = "Overview",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = tvShow.overview ?: "No synopsis available.",
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // BEAUTIFUL STREAMING SERVER SELECTOR FOR TV EPISODES
            Text(
                text = "Episode Streaming Server:",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 20.dp)
            ) {
                val servers = listOf("Vidking (TMDB)", "Vidsrc.to (IMDb)", "Vidsrc.xyz (IMDb)", "IMDb Official")
                servers.forEachIndexed { index, name ->
                    val isSelected = activeTvServerIndex == index
                    Card(
                        modifier = Modifier
                            .clickable { activeTvServerIndex = index }
                            .testTag("tv_server_tab_$index"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) PrimaryNeon else DarkSurface,
                            contentColor = if (isSelected) Color.White else TextPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.5.dp, TextSecondary.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = name,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // SEASON AND EPISODE SELECTOR SECTION (CRITICAL REQUIREMENT)
            Text(
                text = "Seasons & Episode Selection",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Horizontal row for Season Selection Tabs
            val maxSeasons = detailedTvShow.number_of_seasons ?: 1
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 16.dp)
            ) {
                for (s in 1..maxSeasons) {
                    val isSelected = selectedSeasonNumber == s
                    Card(
                        modifier = Modifier
                            .clickable {
                                selectedSeasonNumber = s
                                viewModel.loadTvSeason(tvShow.id, s)
                            }
                            .testTag("season_tab_$s"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) PrimaryNeon else DarkSurface,
                            contentColor = if (isSelected) Color.White else TextPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.5.dp, TextSecondary.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = "Season $s",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            // Episode Lists
            if (selectedTvSeasonDetails != null && !selectedTvSeasonDetails!!.episodes.isNullOrEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    selectedTvSeasonDetails!!.episodes!!.forEach { episode ->
                        EpisodeMediaRow(
                            episode = episode,
                            tvId = tvShow.id,
                            onPlayClick = {
                                val finalUrl = when (activeTvServerIndex) {
                                    0 -> "https://vidking.net/embed/tv/${tvShow.id}/${episode.season_number}/${episode.episode_number}"
                                    1 -> "https://vidsrc.to/embed/tv/$imdbId/${episode.season_number}/${episode.episode_number}"
                                    2 -> "https://vidsrc.xyz/embed/tv/$imdbId/${episode.season_number}/${episode.episode_number}"
                                    else -> "https://m.imdb.com/title/$imdbId/"
                                }
                                viewModel.navigateTo(
                                    Screen.Player(
                                        title = "${tvShow.name} - S${episode.season_number}E${episode.episode_number}: ${episode.name}",
                                        embedUrl = finalUrl
                                    )
                                )
                            }
                        )
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Episodes are loading or unavailable",
                            color = TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Cast members Credits
            if (selectedTvCredits.isNotEmpty()) {
                Text(
                    text = "Top Billed Cast",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                ) {
                    items(selectedTvCredits) { actor ->
                        CastMemberCard(actor = actor)
                    }
                }
            }

            // Related Show Recommendations
            if (selectedTvSimilar.isNotEmpty()) {
                Text(
                    text = "Recommendations",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(selectedTvSimilar) { similar ->
                        TvCard(tvShow = similar, onClick = { viewModel.navigateTo(Screen.TvDetails(similar)) })
                    }
                }
            }
        }
    }
}

@Composable
fun EpisodeMediaRow(
    episode: Episode,
    tvId: Int,
    onPlayClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPlayClick() }
            .testTag("episode_item_${episode.episode_number}"),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.5.dp, DarkSurfaceVariant)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Beautiful Play-Arrow Indicator inside a small pink capsule
                    IconButton(
                        onClick = onPlayClick,
                        modifier = Modifier
                            .size(36.dp)
                            .background(PrimaryNeon, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play Episode",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "EP ${episode.episode_number}: ${episode.name}",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Air Date: ${episode.air_date ?: "Unknown"}",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            if (!episode.overview.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = DarkSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = episode.overview,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}


// WEB EMBEDDED STREAMING STATIONS
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PlayerScreen(
    title: String,
    url: String,
    onClose: () -> Unit
) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("embedded_player_container")
    ) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    webViewClient = object : WebViewClient() {
                        @Deprecated("Deprecated in Java")
                        override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                            // Keep loading inside the WebView
                            return false
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        // Keep loading embedded players safely
                    }
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        mediaPlaybackRequiresUserGesture = false
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                        // Custom browser UA helps bypass basic mobile blocks
                        userAgentString = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Mobile Safari/537.36"
                    }
                    loadUrl(url)
                }
            },
            onRelease = { webView ->
                // Ensure audio and system resources are safely terminated instantly
                webView.stopLoading()
                webView.loadUrl("about:blank")
                webView.destroy()
            },
            modifier = Modifier.fillMaxSize()
        )

        // Overlay Navigation Controls Bar at bottom
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent)
                    )
                )
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.5f), shape = CircleShape)
                            .size(40.dp)
                            .testTag("player_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Stop Stream",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Now Streaming",
                            fontSize = 11.sp,
                            color = PrimaryNeon,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                
                // Rotation indicators
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "ROTATE SCREEN FOR FULL CINEMA",
                        color = SecondaryGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}


// FILTER & SEARCH STATIONS
@Composable
fun SearchScreen(
    viewModel: FilmotainmentViewModel
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResultsMovies by viewModel.searchResultsMovies.collectAsState()
    val searchResultsTv by viewModel.searchResultsTv.collectAsState()
    val isDemoMode by viewModel.isDemoMode.collectAsState()

    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 120.dp)
    ) {
        // Search bar layout
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateBack() },
                modifier = Modifier
                    .background(DarkSurface, shape = CircleShape)
                    .size(40.dp)
                    .testTag("search_back_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.search(it) },
                placeholder = { Text("Search movies or TV shows...", color = TextSecondary) },
                singleLine = true,
                textStyle = TextStyle(color = TextPrimary, fontSize = 15.sp),
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = { focusManager.clearFocus() }
                ),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.search("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = TextSecondary
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = DarkSurfaceVariant,
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("search_text_input")
            )
        }

        // Active Status indicator
        if (searchQuery.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Results for \"$searchQuery\"",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (isDemoMode) {
                    Text(
                        text = "Demo Filtered",
                        color = SecondaryGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Search lists (Grid scrollable layout)
        if (searchQuery.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = DarkSurfaceVariant,
                        modifier = Modifier.size(90.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Uncover Cinematic Wonders",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Search by movie name or series names to immediately launch direct streams.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(horizontal = 20.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else if (searchResultsMovies.isEmpty() && searchResultsTv.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No results found for \"$searchQuery\"",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Try searching with other generic titles like Wednesday or Dune.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (searchResultsMovies.isNotEmpty()) {
                    item {
                        Text(
                            text = "Movies (${searchResultsMovies.size})",
                            color = PrimaryNeon,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    items(searchResultsMovies) { movie ->
                        SearchMediaRowMovie(movie = movie) {
                            viewModel.navigateTo(Screen.MovieDetails(movie))
                        }
                    }
                }
                
                if (searchResultsTv.isNotEmpty()) {
                    item {
                        Text(
                            text = "TV Series (${searchResultsTv.size})",
                            color = PrimaryNeon,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 10.dp, bottom = 8.dp)
                        )
                    }
                    items(searchResultsTv) { tv ->
                        SearchMediaRowTv(tvShow = tv) {
                            viewModel.navigateTo(Screen.TvDetails(tv))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchMediaRowMovie(
    movie: Movie,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("search_movie_item_${movie.id}")
    ) {
        Row(modifier = Modifier.padding(8.dp)) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(getPosterUrl(movie.poster_path))
                    .crossfade(true)
                    .build(),
                contentDescription = movie.title,
                modifier = Modifier
                    .size(width = 66.dp, height = 96.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f).align(Alignment.CenterVertically)) {
                Text(
                    text = movie.title ?: "Movie Name",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = StarYellow,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = movie.vote_average.toString().take(3),
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = movie.release_date?.take(4) ?: "",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = movie.overview ?: "",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 2,
                    lineHeight = 14.sp,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SearchMediaRowTv(
    tvShow: TvSeries,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("search_tv_item_${tvShow.id}")
    ) {
        Row(modifier = Modifier.padding(8.dp)) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(getPosterUrl(tvShow.poster_path))
                    .crossfade(true)
                    .build(),
                contentDescription = tvShow.name,
                modifier = Modifier
                    .size(width = 66.dp, height = 96.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f).align(Alignment.CenterVertically)) {
                Text(
                    text = tvShow.name ?: "Series Name",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = StarYellow,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = tvShow.vote_average.toString().take(3),
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = tvShow.first_air_date?.take(4) ?: "",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = tvShow.overview ?: "",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 2,
                    lineHeight = 14.sp,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SplashOpeningScreen(onTimeout: () -> Unit) {
    var startAnims by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        startAnims = true
    }

    val scale by animateFloatAsState(
        targetValue = if (startAnims) 1.0f else 0.5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    val alpha by animateFloatAsState(
        targetValue = if (startAnims) 1.0f else 0.0f,
        animationSpec = tween(1000, easing = LinearOutSlowInEasing),
        label = "alpha"
    )

    val progress by animateFloatAsState(
        targetValue = if (startAnims) 1.0f else 0.0f,
        animationSpec = tween(2200, easing = FastOutSlowInEasing),
        label = "progress",
        finishedListener = {
            onTimeout()
        }
    )

    // Infinite breathing glow for aura background
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_glow"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Deep ambient radial glowing behind the logo
        Box(
            modifier = Modifier
                .size(350.dp)
                .alpha(alpha * 0.45f * pulseGlow)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(PrimaryNeon.copy(alpha = 0.60f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(24.dp)
                .scale(scale)
                .alpha(alpha)
        ) {
            // Elegant glowing card for the new logo
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(PrimaryNeon, SecondaryGold.copy(alpha = 0.5f)))),
                colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.85f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 24.dp),
                modifier = Modifier
                    .size(160.dp)
                    .shadow(16.dp, RoundedCornerShape(24.dp), ambientColor = PrimaryNeon, spotColor = PrimaryNeon)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Image(
                        painter = painterResource(id = com.example.R.drawable.filmotainment_logo),
                        contentDescription = "Filmotainment Logo",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Premium brand title with letter-spacing feel
            Text(
                text = "FILMOTAINMENT",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                style = TextStyle(
                    letterSpacing = 4.sp,
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White, SecondaryGold)
                    )
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "PREMIUM STREAMING HUB",
                color = TextSecondary.copy(alpha = 0.8f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(letterSpacing = 2.sp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // High-fidelity elegant custom minimal layout loading progress bar
            Box(
                modifier = Modifier
                    .width(180.dp)
                    .height(4.dp)
                    .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(2.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PrimaryNeon, SecondaryGold)
                            ),
                            RoundedCornerShape(2.dp)
                        )
                )
            }
        }
    }
}
