package com.example.milewebmusicplayer

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.navigation.NavHostController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.milewebmusicplayer.data.model.Track
import com.example.milewebmusicplayer.service.MusicPlaybackService
import com.example.milewebmusicplayer.ui.navigation.Screen
import com.example.milewebmusicplayer.ui.screens.*
import com.example.milewebmusicplayer.ui.theme.MileWebMusicPlayerTheme
import com.example.milewebmusicplayer.ui.viewmodel.MusicViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MusicViewModel by viewModels()
    private var musicService: MusicPlaybackService? = null
    private var isBound = false

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as MusicPlaybackService.MusicBinder
            musicService = binder.getService()
            isBound = true
            
            musicService?.apply {
                audioPlayer.setOnCompletionListener {
                    viewModel.playNextTrack()
                    viewModel.uiState.value.currentTrack?.let { nextTrack ->
                        handleTrackClick(nextTrack)
                    }
                }
                
                audioPlayer.onPositionUpdate = { position ->
                    viewModel.updatePosition(position)
                }
                
                onNextRequested = {
                    viewModel.playNextTrack()
                    viewModel.uiState.value.currentTrack?.let { nextTrack ->
                        handleTrackClick(nextTrack)
                    }
                }
                
                onPreviousRequested = {
                    viewModel.playPreviousTrack()
                    viewModel.uiState.value.currentTrack?.let { prevTrack ->
                        handleTrackClick(prevTrack)
                    }
                }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
            musicService = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge with transparent system bars
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        // Start service in foreground for background playback
        Intent(this, MusicPlaybackService::class.java).also { intent ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
            bindService(intent, connection, Context.BIND_AUTO_CREATE)
        }

        setContent {
            MileWebMusicPlayerTheme {
                val uiState by viewModel.uiState.collectAsState()
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                
                // Check if onboarding is completed
                val sharedPrefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
                val isOnboardingCompleted = remember {
                    mutableStateOf(sharedPrefs.getBoolean("onboarding_completed", false))
                }
                
                // Handle notification tap to open Now Playing screen
                LaunchedEffect(intent) {
                    if (intent?.getBooleanExtra("openNowPlaying", false) == true && isOnboardingCompleted.value) {
                        intent.removeExtra("openNowPlaying")
                        navController.navigate(Screen.NowPlaying.route) {
                            launchSingleTop = true
                        }
                    }
                }
                
                if (!isOnboardingCompleted.value) {
                    OnboardingScreen(
                        onFinished = {
                            sharedPrefs.edit().putBoolean("onboarding_completed", true).apply()
                            isOnboardingCompleted.value = true
                        }
                    )
                } else {
                
                Scaffold(
                    bottomBar = {
                        // Only show bottom bar when NOT on Now Playing screen
                        if (currentRoute != Screen.NowPlaying.route) {
                            Column {
                                if (uiState.currentTrack != null) {
                                    MiniPlayer(
                                        track = uiState.currentTrack!!,
                                        isPlaying = uiState.isPlaying,
                                        onPlayPauseClick = { handlePlayPause(uiState.currentTrack) },
                                        onClick = { navController.navigate(Screen.NowPlaying.route) }
                                    )
                                }
                                
                                NavigationBar(
                                    modifier = Modifier.shadow(8.dp),
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 0.dp
                                ) {
                                    val currentDestination = navBackStackEntry?.destination
                                    
                                    BottomNavItem.items.forEach { item ->
                                        val isSelected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                                        NavigationBarItem(
                                            icon = {
                                                Icon(
                                                    if (isSelected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label
                                                )
                                            },
                                            label = { Text(item.label) },
                                            selected = isSelected,
                                            onClick = {
                                                if (!isSelected) {
                                                    navController.navigate(item.route) {
                                                        popUpTo(navController.graph.findStartDestination().id) {
                                                            saveState = true
                                                        }
                                                        launchSingleTop = true
                                                        restoreState = true
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { paddingValues ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.padding(paddingValues)
                    ) {
                        composable(Screen.Home.route) {
                            HomeScreen(
                                uiState = uiState,
                                onTrackClick = { track -> handleTrackClick(track) },
                                onSortClick = { sortOption -> viewModel.setSortOption(sortOption) },
                                onRetryClick = { viewModel.retryLoadTracks() }
                            )
                        }
                        
                        composable(Screen.Search.route) {
                            SearchScreen(
                                uiState = uiState,
                                onTrackClick = { track -> handleTrackClick(track) }
                            )
                        }
                        
                        composable(Screen.Profile.route) {
                            ProfileScreen(uiState = uiState)
                        }
                        
                        composable(Screen.NowPlaying.route) {
                            uiState.currentTrack?.let { track ->
                                NowPlayingScreen(
                                    track = track,
                                    isPlaying = uiState.isPlaying,
                                    currentPosition = uiState.currentPosition,
                                    hasNext = viewModel.hasNextTrack(),
                                    hasPrevious = viewModel.hasPreviousTrack(),
                                    onPlayPauseClick = { handlePlayPause(track) },
                                    onNextClick = {
                                        viewModel.playNextTrack()
                                        viewModel.uiState.value.currentTrack?.let { nextTrack ->
                                            handleTrackClick(nextTrack)
                                        }
                                    },
                                    onPreviousClick = {
                                        viewModel.playPreviousTrack()
                                        viewModel.uiState.value.currentTrack?.let { prevTrack ->
                                            handleTrackClick(prevTrack)
                                        }
                                    },
                                    onSeekTo = { progress ->
                                        val newPosition = (track.duration * 1000 * progress).toLong()
                                        musicService?.audioPlayer?.seekTo(newPosition.toInt())
                                        viewModel.updatePosition(newPosition)
                                    },
                                    onBackClick = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
                }
            }
        }
    }

    private fun handleTrackClick(track: Track) {
        viewModel.selectTrack(track)
        musicService?.let { service ->
            service.audioPlayer.apply {
                if (isPlaying()) stop()
                playTrack(track)
                viewModel.setPlaying(true)
            }
            service.updateCurrentTrack(track)
        }
    }

    private fun handlePlayPause(track: Track?) {
        track?.let {
            musicService?.audioPlayer?.apply {
                if (isPlaying()) {
                    pause()
                    viewModel.setPlaying(false)
                    musicService?.pausePlayback()
                } else {
                    if (getCurrentTrack() == null) {
                        playTrack(it)
                        musicService?.playTrack(it)
                    } else {
                        resume()
                        musicService?.resumePlayback()
                    }
                    viewModel.setPlaying(true)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        
        // Handle notification tap
        if (intent.getBooleanExtra("openNowPlaying", false)) {
            intent.removeExtra("openNowPlaying")
            // Navigate will be handled by LaunchedEffect
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isBound) {
            unbindService(connection)
            isBound = false
        }
    }
}

data class BottomNavItem(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val label: String
) {
    companion object {
        val items = listOf(
            BottomNavItem(
                Screen.Home.route,
                Icons.Filled.Home,
                Icons.Outlined.Home,
                "Home"
            ),
            BottomNavItem(
                Screen.Search.route,
                Icons.Filled.Search,
                Icons.Outlined.Search,
                "Search"
            ),
            BottomNavItem(
                Screen.Profile.route,
                Icons.Filled.Person,
                Icons.Outlined.Person,
                "Profile"
            )
        )
    }
}

@Composable
fun MiniPlayer(
    track: Track,
    isPlaying: Boolean,
    onPlayPauseClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp),
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artistName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            
            IconButton(onClick = onPlayPauseClick) {
                Icon(
                    if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MiniPlayerPreview() {
    MileWebMusicPlayerTheme {
        MiniPlayer(
            track = Track(
                id = "1",
                name = "Mini Player Song Preview",
                artistName = "Artist Name",
                duration = 180,
                audioUrl = "https://example.com/audio.mp3",
                imageUrl = "https://example.com/image.jpg",
                albumName = "Album Name"
            ),
            isPlaying = true,
            onPlayPauseClick = {},
            onClick = {}
        )
    }
}
