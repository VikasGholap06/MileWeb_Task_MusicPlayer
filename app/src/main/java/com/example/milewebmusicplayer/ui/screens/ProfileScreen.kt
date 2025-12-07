package com.example.milewebmusicplayer.ui.screens

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.milewebmusicplayer.data.model.Track
import com.example.milewebmusicplayer.ui.theme.MileWebMusicPlayerTheme
import com.example.milewebmusicplayer.ui.viewmodel.MusicUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun ProfileScreen(
    uiState: MusicUiState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val gradientColors = listOf(
        MaterialTheme.colorScheme.background,
        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.1f)
    )
    
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradientColors))
            .statusBarsPadding()
    ) {
        // Profile Header
        item {
            ProfileHeader(trackCount = uiState.tracks.size)
            Spacer(modifier = Modifier.height(24.dp))
        }
        
        // Stats Cards
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Total Songs",
                    value = "${uiState.tracks.size}",
                    icon = Icons.Outlined.MusicNote,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Playlists",
                    value = "0",
                    icon = Icons.Outlined.PlaylistPlay,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
        
        // Settings Section
        item {
            Text(
                "Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }
        
        item {
            SettingsSection(context, scope)
        }
        
        // About Section
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "About",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }
        
        item {
            AboutSection()
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ProfileHeader(
    trackCount: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar
        Card(
            modifier = Modifier
                .size(100.dp)
                .shadow(8.dp, CircleShape),
            shape = CircleShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(50.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            "Music Lover",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            "Enjoying $trackCount tracks",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun SettingsSection(
    context: Context,
    scope: kotlinx.coroutines.CoroutineScope,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        SettingsItem(
            icon = Icons.Outlined.Share,
            title = "Share App",
            subtitle = "Share APK with friends",
            onClick = {
                scope.launch {
                    shareApk(context)
                }
            }
        )
        SettingsItem(
            icon = Icons.Outlined.Palette,
            title = "Theme",
            subtitle = "System default",
            onClick = { }
        )
        SettingsItem(
            icon = Icons.Outlined.HighQuality,
            title = "Audio Quality",
            subtitle = "High",
            onClick = { }
        )
        SettingsItem(
            icon = Icons.Outlined.Download,
            title = "Download Settings",
            subtitle = "Manage offline content",
            onClick = { }
        )
        SettingsItem(
            icon = Icons.Outlined.Notifications,
            title = "Notifications",
            subtitle = "Manage notifications",
            onClick = { }
        )
    }
}

@Composable
fun AboutSection(modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        SettingsItem(
            icon = Icons.Outlined.Info,
            title = "App Version",
            subtitle = "1.0.0",
            onClick = { }
        )
        SettingsItem(
            icon = Icons.Outlined.PrivacyTip,
            title = "Privacy Policy",
            subtitle = "View privacy policy",
            onClick = { }
        )
        SettingsItem(
            icon = Icons.Outlined.Description,
            title = "Terms of Service",
            subtitle = "View terms",
            onClick = { }
        )
        SettingsItem(
            icon = Icons.Outlined.Email,
            title = "Contact Us",
            subtitle = "Get help & support",
            onClick = { }
        )
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
            )
        }
    }
}

suspend fun shareApk(context: Context) {
    withContext(Dispatchers.IO) {
        try {
            // Get the APK file path
            val packageManager = context.packageManager
            val packageInfo = packageManager.getPackageInfo(context.packageName, 0)
            val apkPath = packageInfo.applicationInfo.sourceDir
            val apkFile = File(apkPath)
            
            if (!apkFile.exists()) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "APK file not found", Toast.LENGTH_SHORT).show()
                }
                return@withContext
            }
            
            // Copy APK to cache directory for sharing
            val cacheDir = File(context.externalCacheDir, "shared_apks")
            if (!cacheDir.exists()) {
                cacheDir.mkdirs()
            }
            
            val sharedApkFile = File(cacheDir, "MileWebMusicPlayer.apk")
            apkFile.copyTo(sharedApkFile, overwrite = true)
            
            // Create content URI using FileProvider
            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                sharedApkFile
            )
            
            // Create share intent
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, apkUri)
                putExtra(Intent.EXTRA_SUBJECT, "MileWeb Music Player")
                putExtra(Intent.EXTRA_TEXT, "Install MileWeb Music Player - A beautiful music streaming app!")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            
            withContext(Dispatchers.Main) {
                context.startActivity(Intent.createChooser(shareIntent, "Share App via"))
            }
            
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Failed to share APK: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    MileWebMusicPlayerTheme {
        ProfileScreen(
            uiState = MusicUiState(
                tracks = listOf(
                    Track(
                        id = "1",
                        name = "Sample Track",
                        artistName = "Sample Artist",
                        duration = 180,
                        audioUrl = "https://example.com/audio.mp3",
                        imageUrl = "https://example.com/image.jpg",
                        albumName = "Sample Album"
                    )
                ),
                isLoading = false
            )
        )
    }
}
