package com.example.wavebox

import androidx.activity.compose.BackHandler

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.*


// ─────────────────────────────────────────────────────────────────────────────
// DATA MODELS
// ─────────────────────────────────────────────────────────────────────────────

data class Song(
    val id: Int,
    val title: String,
    val artist: String,
    val album: String,
    val durationSec: Int,
    val color1: Color,
    val color2: Color,
    val rawResId: Int? = null
)

data class Playlist(
    val id: Int, val name: String, val description: String,
    val color1: Color, val color2: Color, val songs: List<Song>
)

data class Album(
    val id: Int, val name: String, val artist: String,
    val color1: Color, val color2: Color, val songs: List<Song>
)

data class UserAccount(val email: String, val password: String, val displayName: String)

// ─────────────────────────────────────────────────────────────────────────────
// FAKE USER DATABASE
// ─────────────────────────────────────────────────────────────────────────────

val fakeUsers = mutableListOf(
    UserAccount("demo@wavebox.com", "demo123", "Demo User"),
    UserAccount("yash@wavebox.com", "yash123", "Yash")
)

// ─────────────────────────────────────────────────────────────────────────────
// SAMPLE DATA
// ─────────────────────────────────────────────────────────────────────────────

val sampleSongs = listOf(
    Song(1,  "Kesariya",                  "Arijit Singh",      "Brahmastra",             255, Color(0xFF6C63FF), Color(0xFF3D3D8F), R.raw.kesariya),
    Song(2,  "Apna Bana Le",              "Arijit Singh",      "Bhediya",                244, Color(0xFFFF6B9D), Color(0xFF8B1A4A), R.raw.apna_bana_le),
    Song(3,  "Tum Hi Ho",                 "Arijit Singh",      "Aashiqui 2",             261, Color(0xFF00D4AA), Color(0xFF006B54), R.raw.tum_hi_ho),
    Song(4,  "Channa Mereya",             "Arijit Singh",      "Ae Dil Hai Mushkil",     270, Color(0xFFFFD700), Color(0xFF8B7400), R.raw.channa_mereya),
    Song(5,  "Agar Tum Saath Ho",         "Arijit Singh",      "Tamasha",                298, Color(0xFFFF4757), Color(0xFF8B0000), R.raw.agar_tum_saath_ho),
    Song(6,  "Raataan Lambiyan",          "Jubin Nautiyal",    "Shershaah",              229, Color(0xFF2ED573), Color(0xFF0A6B30), R.raw.raataan_lambiyan),
    Song(7,  "Tera Ban Jaunga",           "Akhil Sachdeva",    "Kabir Singh",            215, Color(0xFF7BEDFF), Color(0xFF005A6B), R.raw.tera_ban_jaunga),
    Song(8,  "Tujh Mein Rab Dikhta Hai", "Roop Kumar Rathod", "Rab Ne Bana Di Jodi",    310, Color(0xFFB24BF3), Color(0xFF5A1080), R.raw.tujh_mein_rab_dikhta_hai),
    Song(9,  "Janam Janam",               "Arijit Singh",      "Dilwale",                245, Color(0xFFFF6348), Color(0xFF8B2000), R.raw.janam_janam),
    Song(10, "Hawayein",                  "Arijit Singh",      "Jab Harry Met Sejal",    278, Color(0xFF45B7D1), Color(0xFF1A5A70), R.raw.hawayein),
    Song(11, "Tadap Tadap",               "KK",                "Hum Dil De Chuke Sanam", 295, Color(0xFFFFB347), Color(0xFF8B5500), R.raw.tadap_tadap),
    Song(12, "Jeene Laga Hoon",           "Atif Aslam",        "Ramaiya Vastavaiya",     223, Color(0xFF98D8C8), Color(0xFF2D7A6A), R.raw.jeene_laga_hoon),
    Song(13, "Kal Ho Naa Ho",             "Sonu Nigam",        "Kal Ho Naa Ho",          322, Color(0xFF6C63FF), Color(0xFF1A1A2E), R.raw.kal_ho_naa_ho),
    Song(14, "Bhula Dena",                "Mustafa Zahid",     "Aashiqui 2",             258, Color(0xFFFF6B9D), Color(0xFF1A0010), R.raw.bhula_dena),
    Song(15, "Ghungroo",                  "Arijit Singh",      "War",                    237, Color(0xFF00D4AA), Color(0xFF001A16), R.raw.ghungroo),
    Song(16, "Nashe Si Chadh Gayi",       "Arijit Singh",      "Befikre",                219, Color(0xFFFFD700), Color(0xFF1A1500), R.raw.nashe_si_chadh_gayi),
    Song(17, "Malang",                    "Arijit Singh",      "Malang",                 203, Color(0xFFFF4757), Color(0xFF1A0000), R.raw.malang),
    Song(18, "Jhoome Jo Pathaan",         "Arijit Singh",      "Pathaan",                212, Color(0xFFB24BF3), Color(0xFF1A0026), R.raw.jhoome_jo_pathaan)
)

val samplePlaylists = listOf(
    Playlist(1, "WaveBox Hits",   "Top tracks of the week", Color(0xFF6C63FF), Color(0xFF1A1A2E), sampleSongs.take(6)),
    Playlist(2, "Chill Vibes",    "Relax and unwind",       Color(0xFF00D4AA), Color(0xFF001A16), sampleSongs.drop(3).take(5)),
    Playlist(3, "Energy Boost",   "Power your workout",     Color(0xFFFF4757), Color(0xFF1A0000), sampleSongs.drop(1).take(7)),
    Playlist(4, "Late Night Mix", "For the night owls",     Color(0xFFB24BF3), Color(0xFF1A0026), sampleSongs.drop(5).take(6)),
    Playlist(5, "Road Trip",      "Miles of music",         Color(0xFFFFD700), Color(0xFF1A1500), sampleSongs.take(8)),
    Playlist(6, "Focus Flow",     "Deep work sessions",     Color(0xFF7BEDFF), Color(0xFF001A20), sampleSongs.drop(2).take(6))
)

val sampleAlbums = listOf(
    Album(1, "Aashiqui 2",         "Arijit Singh",      Color(0xFF6C63FF), Color(0xFF1A1A2E), sampleSongs.filter { it.album == "Aashiqui 2" }),
    Album(2, "Brahmastra",         "Arijit Singh",      Color(0xFFFF6B9D), Color(0xFF1A0010), sampleSongs.filter { it.album == "Brahmastra" }),
    Album(3, "Shershaah",          "Jubin Nautiyal",    Color(0xFF00D4AA), Color(0xFF001A16), sampleSongs.filter { it.album == "Shershaah" }),
    Album(4, "Ae Dil Hai Mushkil", "Arijit Singh",      Color(0xFFFFD700), Color(0xFF1A1500), sampleSongs.filter { it.album == "Ae Dil Hai Mushkil" })
)

// ─────────────────────────────────────────────────────────────────────────────
// THEME
// ─────────────────────────────────────────────────────────────────────────────

val WaveBg        = Color(0xFF0A0A0F)
val WaveSurface   = Color(0xFF12121A)
val WaveCard      = Color(0xFF1A1A26)
val WaveAccent    = Color(0xFF6C63FF)
val WaveAccentAlt = Color(0xFF00D4AA)
val WaveText      = Color(0xFFEEEEFF)
val WaveSubtext   = Color(0xFF8888AA)
val WaveDivider   = Color(0xFF2A2A3A)
val WaveError     = Color(0xFFFF4757)

@Composable
fun WaveBoxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = WaveAccent, secondary = WaveAccentAlt,
            background = WaveBg, surface = WaveSurface,
            onBackground = WaveText, onSurface = WaveText, onPrimary = Color.White
        ), content = content
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// MEDIA PLAYER MANAGER — FIXED
// ─────────────────────────────────────────────────────────────────────────────

object WavePlayer {
    private var mediaPlayer: MediaPlayer? = null

    fun play(context: Context, song: Song, onComplete: () -> Unit) {
        stop()
        if (song.rawResId != null) {
            try {
                mediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    val afd = context.resources.openRawResourceFd(song.rawResId)
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                    prepare()
                    setOnCompletionListener { onComplete() }
                    start()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun pause()  { mediaPlayer?.pause() }
    fun resume() { mediaPlayer?.start() }
    fun stop()   { mediaPlayer?.stop(); mediaPlayer?.release(); mediaPlayer = null }
    fun seekTo(ms: Int) { mediaPlayer?.seekTo(ms) }
    fun isPlaying()     = mediaPlayer?.isPlaying == true
    fun getDuration()   = mediaPlayer?.duration ?: 0
    fun getCurrentPosition() = mediaPlayer?.currentPosition ?: 0
}

// ─────────────────────────────────────────────────────────────────────────────
// MAIN ACTIVITY
// ─────────────────────────────────────────────────────────────────────────────

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { WaveBoxTheme { WaveBoxApp() } }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Let BackHandler in Compose handle it
    }

    override fun onDestroy() { super.onDestroy(); WavePlayer.stop() }
}

// ─────────────────────────────────────────────────────────────────────────────
// APP ROOT
// ─────────────────────────────────────────────────────────────────────────────

enum class Screen { SPLASH, LOGIN, SIGNUP, MAIN }

@Composable
fun WaveBoxApp() {
    var screen       by remember { mutableStateOf(Screen.SPLASH) }
    var loggedInUser by remember { mutableStateOf<UserAccount?>(null) }

    LaunchedEffect(Unit) { delay(2000); screen = Screen.LOGIN }

    when (screen) {
        Screen.SPLASH  -> SplashScreen()
        Screen.LOGIN   -> LoginScreen(
            onLogin  = { user -> loggedInUser = user; screen = Screen.MAIN },
            onSignUp = { screen = Screen.SIGNUP }
        )
        Screen.SIGNUP  -> SignUpScreen(
            onSignUp = { user -> fakeUsers.add(user); loggedInUser = user; screen = Screen.MAIN },
            onBack   = { screen = Screen.LOGIN }
        )
        Screen.MAIN    -> MainScreen(
            user     = loggedInUser!!,
            onLogout = { WavePlayer.stop(); loggedInUser = null; screen = Screen.LOGIN }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SPLASH SCREEN
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SplashScreen() {
    val alpha by animateFloatAsState(targetValue = 1f,
        animationSpec = tween(1000), label = "alpha")
    Box(modifier = Modifier.fillMaxSize()
        .background(Brush.radialGradient(listOf(Color(0xFF1A1A3E), WaveBg))),
        contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.alpha(alpha)) {
            Box(modifier = Modifier.size(100.dp).clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(WaveAccent, WaveAccentAlt))),
                contentAlignment = Alignment.Center) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp)) {
                    listOf(0.4f, 0.8f, 0.6f, 1.0f, 0.7f, 0.5f).forEach { h ->
                        Box(modifier = Modifier.width(5.dp).fillMaxHeight(h)
                            .clip(RoundedCornerShape(3.dp)).background(Color.White))
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("WaveBox", fontSize = 36.sp, fontWeight = FontWeight.Black,
                color = WaveText, letterSpacing = (-1).sp)
            Text("Music for every mood", fontSize = 15.sp, color = WaveSubtext)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// LOGIN SCREEN
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun LoginScreen(onLogin: (UserAccount) -> Unit, onSignUp: () -> Unit) {
    var email     by remember { mutableStateOf("") }
    var password  by remember { mutableStateOf("") }
    var showPass  by remember { mutableStateOf(false) }
    var errorMsg  by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope     = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(Color(0xFF1A1A3E), WaveBg, WaveBg)))) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(60.dp))
            // Logo
            Box(modifier = Modifier.size(80.dp).clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(WaveAccent, WaveAccentAlt))),
                contentAlignment = Alignment.Center) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp)) {
                    listOf(0.4f, 0.8f, 0.6f, 1.0f, 0.7f).forEach { h ->
                        Box(modifier = Modifier.width(4.dp).fillMaxHeight(h)
                            .clip(RoundedCornerShape(2.dp)).background(Color.White))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("WaveBox", fontSize = 28.sp, fontWeight = FontWeight.Black, color = WaveText)
            Text("Sign in to continue", fontSize = 14.sp, color = WaveSubtext)
            Spacer(Modifier.height(48.dp))

            AuthTextField(value = email, onValueChange = { email = it; errorMsg = "" },
                label = "Email", icon = Icons.Outlined.Email, keyboardType = KeyboardType.Email)
            Spacer(Modifier.height(14.dp))
            AuthTextField(value = password, onValueChange = { password = it; errorMsg = "" },
                label = "Password", icon = Icons.Outlined.Lock,
                isPassword = true, showPassword = showPass,
                onTogglePassword = { showPass = !showPass })

            AnimatedVisibility(visible = errorMsg.isNotEmpty()) {
                Text(errorMsg, color = WaveError, fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text("Forgot password?", color = WaveAccent, fontSize = 13.sp,
                modifier = Modifier.align(Alignment.End).clickable {})
            Spacer(Modifier.height(28.dp))

            Button(
                onClick = {
                    scope.launch {
                        isLoading = true; delay(800)
                        val user = fakeUsers.find {
                            it.email.trim().lowercase() == email.trim().lowercase() && it.password == password
                        }
                        isLoading = false
                        if (user != null) onLogin(user) else errorMsg = "Invalid email or password"
                    }
                },
                enabled = email.isNotBlank() && password.isNotBlank() && !isLoading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WaveAccent),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White,
                    modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                else Text("Sign In", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = WaveDivider)
                Text("OR", color = WaveSubtext, fontSize = 12.sp)
                HorizontalDivider(modifier = Modifier.weight(1f), color = WaveDivider)
            }
            Spacer(Modifier.height(24.dp))

            OutlinedButton(
                onClick = { email = "demo@wavebox.com"; password = "demo123" },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = WaveAccentAlt),
                border = BorderStroke(1.dp, WaveAccentAlt), shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Outlined.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Use Demo Account", fontSize = 15.sp)
            }

            Spacer(Modifier.height(32.dp))
            Row {
                Text("Don't have an account? ", color = WaveSubtext, fontSize = 14.sp)
                Text("Sign Up", color = WaveAccent, fontWeight = FontWeight.Bold,
                    fontSize = 14.sp, modifier = Modifier.clickable { onSignUp() })
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SIGN UP SCREEN
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SignUpScreen(onSignUp: (UserAccount) -> Unit, onBack: () -> Unit) {
    var name        by remember { mutableStateOf("") }
    var email       by remember { mutableStateOf("") }
    var password    by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var showPass    by remember { mutableStateOf(false) }
    var errorMsg    by remember { mutableStateOf("") }
    var isLoading   by remember { mutableStateOf(false) }
    val scope       = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(Color(0xFF1A2A3E), WaveBg, WaveBg)))) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBackIosNew, contentDescription = null, tint = WaveText)
                }
                Text("Create Account", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = WaveText)
            }
            Spacer(Modifier.height(32.dp))

            AuthTextField(value = name, onValueChange = { name = it; errorMsg = "" },
                label = "Display Name", icon = Icons.Outlined.Person)
            Spacer(Modifier.height(14.dp))
            AuthTextField(value = email, onValueChange = { email = it; errorMsg = "" },
                label = "Email", icon = Icons.Outlined.Email, keyboardType = KeyboardType.Email)
            Spacer(Modifier.height(14.dp))
            AuthTextField(value = password, onValueChange = { password = it; errorMsg = "" },
                label = "Password", icon = Icons.Outlined.Lock,
                isPassword = true, showPassword = showPass, onTogglePassword = { showPass = !showPass })
            Spacer(Modifier.height(14.dp))
            AuthTextField(value = confirmPass, onValueChange = { confirmPass = it; errorMsg = "" },
                label = "Confirm Password", icon = Icons.Outlined.Lock,
                isPassword = true, showPassword = showPass, onTogglePassword = { showPass = !showPass })

            AnimatedVisibility(visible = errorMsg.isNotEmpty()) {
                Text(errorMsg, color = WaveError, fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp))
            }
            Spacer(Modifier.height(28.dp))

            Button(
                onClick = {
                    when {
                        name.isBlank()       -> errorMsg = "Please enter your name"
                        email.isBlank()      -> errorMsg = "Please enter email"
                        !email.contains("@") -> errorMsg = "Invalid email address"
                        password.length < 6  -> errorMsg = "Password must be 6+ characters"
                        password != confirmPass -> errorMsg = "Passwords do not match"
                        fakeUsers.any { it.email.lowercase() == email.lowercase() } -> errorMsg = "Email already registered"
                        else -> scope.launch {
                            isLoading = true; delay(800); isLoading = false
                            onSignUp(UserAccount(email.trim(), password, name.trim()))
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WaveAccent),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White,
                    modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                else Text("Create Account", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(24.dp))
            Row {
                Text("Already have an account? ", color = WaveSubtext, fontSize = 14.sp)
                Text("Sign In", color = WaveAccent, fontWeight = FontWeight.Bold,
                    fontSize = 14.sp, modifier = Modifier.clickable { onBack() })
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// AUTH TEXT FIELD
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun AuthTextField(
    value: String, onValueChange: (String) -> Unit,
    label: String, icon: ImageVector,
    isPassword: Boolean = false, showPassword: Boolean = false,
    onTogglePassword: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Surface(color = WaveCard, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value, onValueChange = onValueChange,
            label = { Text(label, color = WaveSubtext) },
            leadingIcon = { Icon(icon, contentDescription = null, tint = WaveSubtext) },
            singleLine = true,
            visualTransformation = if (isPassword && !showPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = WaveText, unfocusedTextColor = WaveText,
                focusedBorderColor = WaveAccent, unfocusedBorderColor = Color.Transparent,
                focusedLabelColor = WaveAccent, cursorColor = WaveAccent,
                focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = if (isPassword) ({
                IconButton(onClick = { onTogglePassword?.invoke() }) {
                    Icon(if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = null, tint = WaveSubtext, modifier = Modifier.size(18.dp))
                }
            }) else null
        )
    }
}


// ─────────────────────────────────────────────────────────────────────────────
// MAIN SCREEN
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun MainScreen(user: UserAccount, onLogout: () -> Unit) {

    val context          = LocalContext.current
    var selectedTab      by remember { mutableIntStateOf(0) }
    var currentSong      by remember { mutableStateOf<Song?>(null) }
    var isPlaying        by remember { mutableStateOf(false) }
    var playProgress     by remember { mutableFloatStateOf(0f) }
    var isPlayerExpanded by remember { mutableStateOf(false) }
    var likedSongs       by remember { mutableStateOf(setOf<Int>()) }
    var selectedPlaylist by remember { mutableStateOf<Playlist?>(null) }
    var selectedAlbum    by remember { mutableStateOf<Album?>(null) }
    var searchQuery      by remember { mutableStateOf("") }
    var volume           by remember { mutableFloatStateOf(0.7f) }
    var isShuffled       by remember { mutableStateOf(false) }
    var repeatMode       by remember { mutableIntStateOf(0) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    androidx.activity.compose.BackHandler {
        when {
            isPlayerExpanded -> isPlayerExpanded = false
            selectedPlaylist != null -> selectedPlaylist = null
            selectedAlbum != null -> selectedAlbum = null
            selectedTab != 0 -> selectedTab = 0
            else -> { }
        }
    }
    val backHandler = androidx.activity.compose.BackHandler(enabled = true) {
        when {
            isPlayerExpanded -> isPlayerExpanded = false
            selectedPlaylist != null -> selectedPlaylist = null
            selectedAlbum != null -> selectedAlbum = null
            selectedTab != 0 -> selectedTab = 0
            else -> { /* do nothing, stay on home */ }
        }
    }

    // Progress ticker
    LaunchedEffect(isPlaying, currentSong) {
        while (isPlaying) {
            delay(1000)
            val dur = WavePlayer.getDuration()
            if (dur > 0) {
                playProgress = WavePlayer.getCurrentPosition().toFloat() / dur.toFloat()
            } else {
                playProgress = (playProgress + 1f / (currentSong?.durationSec ?: 200)).coerceAtMost(1f)
                if (playProgress >= 1f) { isPlaying = false; playProgress = 0f }
            }
        }
    }

    val onSongClick: (Song) -> Unit = { song ->
        if (song.rawResId != null) {
            WavePlayer.play(context, song) { isPlaying = false; playProgress = 0f }
        } else { WavePlayer.stop() }
        currentSong = song; isPlaying = true; playProgress = 0f
    }

    val onPlayPause: () -> Unit = {
        if (isPlaying) { WavePlayer.pause(); isPlaying = false }
        else { WavePlayer.resume(); isPlaying = true }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = WaveCard,
            title = { Text("Log Out", color = WaveText, fontWeight = FontWeight.Bold) },
            text  = { Text("Are you sure you want to log out of WaveBox?", color = WaveSubtext) },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) {
                    Text("Log Out", color = WaveError, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = WaveSubtext)
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(WaveBg)) {
        when {
            selectedPlaylist != null -> PlaylistDetailScreen(
                playlist = selectedPlaylist!!, likedSongs = likedSongs,
                onBack = { selectedPlaylist = null }, onSongClick = onSongClick,
                onToggleLike = { id -> likedSongs = if (likedSongs.contains(id)) likedSongs - id else likedSongs + id },
                currentSong = currentSong, isPlaying = isPlaying)
            selectedAlbum != null -> AlbumDetailScreen(
                album = selectedAlbum!!, likedSongs = likedSongs,
                onBack = { selectedAlbum = null }, onSongClick = onSongClick,
                onToggleLike = { id -> likedSongs = if (likedSongs.contains(id)) likedSongs - id else likedSongs + id },
                currentSong = currentSong, isPlaying = isPlaying)
            else -> Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f)) {
                    when (selectedTab) {
                        0 -> HomeScreen(user, onPlaylistClick = { selectedPlaylist = it },
                            onAlbumClick = { selectedAlbum = it }, onSongClick = onSongClick,
                            currentSong = currentSong, isPlaying = isPlaying)
                        1 -> SearchScreen(query = searchQuery, onQueryChange = { searchQuery = it },
                            onSongClick = onSongClick, currentSong = currentSong, isPlaying = isPlaying)
                        2 -> LibraryScreen(playlists = samplePlaylists, likedSongs = likedSongs,
                            onPlaylistClick = { selectedPlaylist = it }, onSongClick = onSongClick,
                            currentSong = currentSong, isPlaying = isPlaying)
                        3 -> ProfileScreen(user = user, likedSongs = likedSongs,
                            onLogout = { showLogoutDialog = true })
                    }
                }
                if (currentSong != null && !isPlayerExpanded) {
                    MiniPlayer(song = currentSong!!, isPlaying = isPlaying, progress = playProgress,
                        isLiked = likedSongs.contains(currentSong!!.id),
                        onPlayPause = onPlayPause, onExpand = { isPlayerExpanded = true },
                        onToggleLike = { id -> likedSongs = if (likedSongs.contains(id)) likedSongs - id else likedSongs + id })
                }
                WaveBottomNav(selectedTab = selectedTab, onTabSelect = { selectedTab = it })
            }
        }

        AnimatedVisibility(visible = isPlayerExpanded,
            enter = slideInVertically(initialOffsetY = { it }),
            exit  = slideOutVertically(targetOffsetY = { it })) {
            FullScreenPlayer(
                song = currentSong!!, isPlaying = isPlaying, progress = playProgress,
                volume = volume, isShuffled = isShuffled, repeatMode = repeatMode,
                isLiked = likedSongs.contains(currentSong!!.id),
                onCollapse = { isPlayerExpanded = false }, onPlayPause = onPlayPause,
                onSeek = { v -> playProgress = v; val d = WavePlayer.getDuration(); if (d > 0) WavePlayer.seekTo((v * d).toInt()) },
                onVolumeChange = { volume = it }, onShuffleToggle = { isShuffled = !isShuffled },
                onRepeatToggle = { repeatMode = (repeatMode + 1) % 3 },
                onToggleLike = { id -> likedSongs = if (likedSongs.contains(id)) likedSongs - id else likedSongs + id },
                onPrevious = { val i = sampleSongs.indexOfFirst { it.id == currentSong?.id }; if (i > 0) onSongClick(sampleSongs[i - 1]) },
                onNext = {
                    val i = sampleSongs.indexOfFirst { it.id == currentSong?.id }
                    onSongClick(if (isShuffled) sampleSongs.random() else sampleSongs[(i + 1) % sampleSongs.size])
                }
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// WAVEBOX LOGO
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun WaveBoxLogo(size: Dp = 36.dp, textSize: TextUnit = 22.sp) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(modifier = Modifier.size(size).clip(RoundedCornerShape(8.dp))
            .background(Brush.linearGradient(listOf(WaveAccent, WaveAccentAlt))),
            contentAlignment = Alignment.Center) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp)) {
                listOf(0.4f, 0.8f, 0.6f, 1.0f, 0.7f).forEach { h ->
                    Box(modifier = Modifier.width(3.dp).fillMaxHeight(h)
                        .clip(RoundedCornerShape(2.dp)).background(Color.White))
                }
            }
        }
        Text("WaveBox", fontSize = textSize, fontWeight = FontWeight.Black,
            color = WaveText, letterSpacing = (-0.5).sp)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// BOTTOM NAV (4 tabs)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun WaveBottomNav(selectedTab: Int, onTabSelect: (Int) -> Unit) {
    val tabs = listOf(
        Triple("Home",    Icons.Filled.Home,         Icons.Outlined.Home),
        Triple("Search",  Icons.Filled.Search,        Icons.Outlined.Search),
        Triple("Library", Icons.Filled.LibraryMusic,  Icons.Outlined.LibraryMusic),
        Triple("Profile", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle)
    )
    Surface(color = WaveSurface, tonalElevation = 0.dp) {
        Row(modifier = Modifier.fillMaxWidth().navigationBarsPadding().height(64.dp),
            horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
            tabs.forEachIndexed { i, (label, iconFilled, iconOutlined) ->
                val selected = selectedTab == i
                val color by animateColorAsState(if (selected) WaveAccent else WaveSubtext,
                    animationSpec = tween(200), label = "nav$i")
                Column(modifier = Modifier.clickable { onTabSelect(i) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Icon(if (selected) iconFilled else iconOutlined, contentDescription = label,
                        tint = color, modifier = Modifier.size(24.dp))
                    Text(label, fontSize = 10.sp, color = color,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PROFILE SCREEN
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun ProfileScreen(user: UserAccount, likedSongs: Set<Int>, onLogout: () -> Unit) {
    val initials = user.displayName.split(" ").mapNotNull { it.firstOrNull()?.toString() }
        .take(2).joinToString("")

    LazyColumn(modifier = Modifier.fillMaxSize().background(WaveBg),
        contentPadding = PaddingValues(bottom = 32.dp)) {
        item {
            Box(modifier = Modifier.fillMaxWidth().height(220.dp)
                .background(Brush.verticalGradient(listOf(Color(0xFF2A1A4E), WaveBg))),
                contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.statusBarsPadding().padding(top = 16.dp)) {
                    Box(modifier = Modifier.size(90.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(WaveAccent, WaveAccentAlt))),
                        contentAlignment = Alignment.Center) {
                        Text(initials.ifEmpty { "?" }, fontSize = 32.sp,
                            fontWeight = FontWeight.Black, color = Color.White)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(user.displayName, fontSize = 22.sp, fontWeight = FontWeight.Black, color = WaveText)
                    Text(user.email, fontSize = 13.sp, color = WaveSubtext)
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceAround) {
                StatItem("Liked Songs", likedSongs.size.toString())
                StatItem("Playlists", samplePlaylists.size.toString())
                StatItem("Artists", sampleSongs.map { it.artist }.distinct().size.toString())
            }
            HorizontalDivider(color = WaveDivider, modifier = Modifier.padding(horizontal = 20.dp))
        }
        item { Spacer(Modifier.height(8.dp)) }

        val items = listOf(
            Triple(Icons.Outlined.Notifications, "Notifications", "Manage alerts"),
            Triple(Icons.Outlined.AudioFile, "Audio Quality", "High quality streaming"),
            Triple(Icons.Outlined.DownloadForOffline, "Downloads", "Offline music"),
            Triple(Icons.Outlined.Language, "Language", "English"),
            Triple(Icons.Outlined.DarkMode, "Appearance", "Dark theme"),
            Triple(Icons.Outlined.Help, "Help & Support", "FAQs and contact"),
            Triple(Icons.Outlined.Info, "About WaveBox", "Version 1.0.0")
        )
        items(items) { (icon, title, sub) -> ProfileMenuItem(icon, title, sub) }

        item { Spacer(Modifier.height(16.dp)) }
        item {
            Button(onClick = onLogout,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WaveError.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Filled.Logout, contentDescription = null,
                    tint = WaveError, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text("Log Out", color = WaveError, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Black, color = WaveText)
        Text(label, fontSize = 12.sp, color = WaveSubtext)
    }
}

@Composable
fun ProfileMenuItem(icon: ImageVector, title: String, subtitle: String) {
    Row(modifier = Modifier.fillMaxWidth().clickable {}
        .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(WaveCard),
            contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = WaveAccent, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = WaveText, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = WaveSubtext, fontSize = 12.sp)
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null,
            tint = WaveSubtext, modifier = Modifier.size(18.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// HOME SCREEN
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun HomeScreen(user: UserAccount, onPlaylistClick: (Playlist) -> Unit,
               onAlbumClick: (Album) -> Unit, onSongClick: (Song) -> Unit,
               currentSong: Song?, isPlaying: Boolean) {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    val greet = when (hour) { in 5..11 -> "Good Morning"; in 12..16 -> "Good Afternoon"; in 17..20 -> "Good Evening"; else -> "Good Night" }

    LazyColumn(modifier = Modifier.fillMaxSize().background(WaveBg),
        contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth().statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                WaveBoxLogo()
                IconButton(onClick = {}) { Icon(Icons.Outlined.Notifications, contentDescription = null, tint = WaveText) }
            }
        }
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text("$greet, ${user.displayName.split(" ").first()} 👋", color = WaveSubtext, fontSize = 14.sp)
                Text("What's your vibe today?", color = WaveText, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(20.dp))
        }
        item {
            Text("Quick Picks", color = WaveText, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(12.dp))
            LazyVerticalGrid(columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp), userScrollEnabled = false) {
                items(samplePlaylists.take(6)) { pl -> QuickPickCard(pl) { onPlaylistClick(pl) } }
            }
            Spacer(Modifier.height(28.dp))
        }
        item {
            FeaturedBanner(samplePlaylists[0]) { onPlaylistClick(samplePlaylists[0]) }
            Spacer(Modifier.height(28.dp))
        }
        item {
            Text("Trending Now", color = WaveText, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(12.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(sampleSongs.take(8)) { song ->
                    SongCard(song, song.id == currentSong?.id, isPlaying && song.id == currentSong?.id) { onSongClick(song) }
                }
            }
            Spacer(Modifier.height(28.dp))
        }
        item {
            Text("Albums", color = WaveText, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(12.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(sampleAlbums) { album -> AlbumCard(album) { onAlbumClick(album) } }
            }
            Spacer(Modifier.height(28.dp))
        }
        item {
            Text("Made for You", color = WaveText, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(12.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(samplePlaylists.drop(2)) { pl -> PlaylistCard(pl) { onPlaylistClick(pl) } }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SEARCH SCREEN
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SearchScreen(query: String, onQueryChange: (String) -> Unit,
                 onSongClick: (Song) -> Unit, currentSong: Song?, isPlaying: Boolean) {
    val results = remember(query) {
        if (query.isBlank()) emptyList()
        else sampleSongs.filter {
            it.title.contains(query, ignoreCase = true) || it.artist.contains(query, ignoreCase = true) || it.album.contains(query, ignoreCase = true)
        }
    }
    val categories = listOf(
        "Pop" to Color(0xFF6C63FF), "Hip-Hop" to Color(0xFFFF6B9D), "Electronic" to Color(0xFF00D4AA),
        "Rock" to Color(0xFFFF4757), "Jazz" to Color(0xFFFFD700), "Classical" to Color(0xFF7BEDFF),
        "R&B" to Color(0xFFB24BF3), "Indie" to Color(0xFF2ED573), "Metal" to Color(0xFFFF6348), "Lofi" to Color(0xFF45B7D1)
    )
    Column(modifier = Modifier.fillMaxSize().background(WaveBg)) {
        Column(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text("Search", color = WaveText, fontSize = 28.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(16.dp))
            Surface(color = WaveCard, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = WaveSubtext, modifier = Modifier.size(20.dp))
                    BasicTextField(value = query, onValueChange = onQueryChange,
                        textStyle = androidx.compose.ui.text.TextStyle(color = WaveText, fontSize = 16.sp),
                        singleLine = true, cursorBrush = SolidColor(WaveAccent), modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            if (query.isEmpty()) Text("Songs, artists, albums…", color = WaveSubtext, fontSize = 16.sp)
                            inner()
                        })
                    if (query.isNotEmpty())
                        Icon(Icons.Filled.Close, contentDescription = null, tint = WaveSubtext,
                            modifier = Modifier.size(18.dp).clickable { onQueryChange("") })
                }
            }
        }
        if (query.isEmpty()) {
            Text("Browse Categories", color = WaveText, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(12.dp))
            LazyVerticalGrid(columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)) {
                items(categories) { (name, color) ->
                    Box(modifier = Modifier.height(70.dp).clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.4f))))
                        .clickable {}, contentAlignment = Alignment.CenterStart) {
                        Text(name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                            modifier = Modifier.padding(start = 14.dp))
                    }
                }
            }
        } else {
            if (results.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.MusicNote, contentDescription = null, tint = WaveSubtext, modifier = Modifier.size(64.dp))
                        Spacer(Modifier.height(16.dp))
                        Text("No results for \"$query\"", color = WaveSubtext, fontSize = 16.sp)
                    }
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                    item { Text("${results.size} result${if (results.size > 1) "s" else ""}",
                        color = WaveSubtext, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) }
                    items(results) { song ->
                        SongListItem(song, song.id == currentSong?.id, isPlaying && song.id == currentSong?.id,
                            showNumber = false, onSongClick = { onSongClick(song) }, onLikeClick = {})
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// LIBRARY SCREEN
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun LibraryScreen(playlists: List<Playlist>, likedSongs: Set<Int>, onPlaylistClick: (Playlist) -> Unit,
                  onSongClick: (Song) -> Unit, currentSong: Song?, isPlaying: Boolean) {
    var selectedFilter by remember { mutableIntStateOf(0) }
    val filters = listOf("All", "Playlists", "Albums", "Artists")
    LazyColumn(modifier = Modifier.fillMaxSize().background(WaveBg), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Your Library", color = WaveText, fontSize = 26.sp, fontWeight = FontWeight.Black)
                IconButton(onClick = {}) { Icon(Icons.Filled.Add, contentDescription = null, tint = WaveText) }
            }
        }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters.size) { i ->
                    val sel = selectedFilter == i
                    Surface(color = if (sel) WaveAccent else WaveCard, shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.clickable { selectedFilter = i }) {
                        Text(filters[i], color = if (sel) Color.White else WaveSubtext,
                            fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        item {
            Surface(color = WaveCard, shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clickable {}) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(8.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF6C63FF), Color(0xFF3D3D8F)))),
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Liked Songs", color = WaveText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text("${likedSongs.size} songs", color = WaveSubtext, fontSize = 12.sp)
                    }
                    Icon(Icons.Filled.PlayCircle, contentDescription = null, tint = WaveAccent, modifier = Modifier.size(32.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        items(playlists) { playlist ->
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                .clickable { onPlaylistClick(playlist) }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(8.dp))
                    .background(Brush.linearGradient(listOf(playlist.color1, playlist.color2)))) {
                    GradientArtwork(playlist.color1, playlist.color2, Modifier.fillMaxSize())
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(playlist.name, color = WaveText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Playlist • ${playlist.songs.size} songs", color = WaveSubtext, fontSize = 12.sp)
                }
                Icon(Icons.Filled.MoreVert, contentDescription = null, tint = WaveSubtext, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PLAYLIST DETAIL
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun PlaylistDetailScreen(playlist: Playlist, likedSongs: Set<Int>, onBack: () -> Unit,
                         onSongClick: (Song) -> Unit, onToggleLike: (Int) -> Unit,
                         currentSong: Song?, isPlaying: Boolean) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(WaveBg)) {
        item {
            Box(modifier = Modifier.fillMaxWidth().height(320.dp)) {
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(playlist.color1.copy(alpha = 0.8f), WaveBg))))
                Box(modifier = Modifier.align(Alignment.Center).padding(top = 60.dp).size(160.dp)
                    .clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(playlist.color1, playlist.color2))),
                    contentAlignment = Alignment.Center) {
                    GradientArtwork(playlist.color1, playlist.color2, Modifier.fillMaxSize())
                    Icon(Icons.Filled.QueueMusic, contentDescription = null, tint = Color.White.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
                }
                IconButton(onClick = onBack, modifier = Modifier.statusBarsPadding().padding(8.dp)) {
                    Icon(Icons.Filled.ArrowBackIosNew, contentDescription = null, tint = Color.White)
                }
            }
        }
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(playlist.name, color = WaveText, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Text(playlist.description, color = WaveSubtext, fontSize = 14.sp)
                Text("${playlist.songs.size} songs", color = WaveSubtext, fontSize = 12.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = { if (playlist.songs.isNotEmpty()) onSongClick(playlist.songs.first()) },
                        colors = ButtonDefaults.buttonColors(containerColor = WaveAccent),
                        shape = RoundedCornerShape(24.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp)); Text("Play All")
                    }
                    OutlinedButton(onClick = {}, colors = ButtonDefaults.outlinedButtonColors(contentColor = WaveText),
                        shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, WaveDivider)) {
                        Icon(Icons.Outlined.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp)); Text("Shuffle")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
        items(playlist.songs.size) { i ->
            val song = playlist.songs[i]
            SongListItem(song, song.id == currentSong?.id, isPlaying && song.id == currentSong?.id,
                showNumber = true, number = i + 1, isLiked = likedSongs.contains(song.id),
                onSongClick = { onSongClick(song) }, onLikeClick = { onToggleLike(song.id) })
        }
        item { Spacer(Modifier.height(100.dp)) }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// ALBUM DETAIL
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun AlbumDetailScreen(album: Album, likedSongs: Set<Int>, onBack: () -> Unit,
                      onSongClick: (Song) -> Unit, onToggleLike: (Int) -> Unit,
                      currentSong: Song?, isPlaying: Boolean) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(WaveBg)) {
        item {
            Box(modifier = Modifier.fillMaxWidth().height(320.dp)) {
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(album.color1.copy(alpha = 0.8f), WaveBg))))
                Box(modifier = Modifier.align(Alignment.Center).padding(top = 60.dp).size(160.dp)
                    .clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(album.color1, album.color2))),
                    contentAlignment = Alignment.Center) {
                    GradientArtwork(album.color1, album.color2, Modifier.fillMaxSize())
                    Icon(Icons.Filled.Album, contentDescription = null, tint = Color.White.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
                }
                IconButton(onClick = onBack, modifier = Modifier.statusBarsPadding().padding(8.dp)) {
                    Icon(Icons.Filled.ArrowBackIosNew, contentDescription = null, tint = Color.White)
                }
            }
        }
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(album.name, color = WaveText, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Text(album.artist, color = WaveSubtext, fontSize = 15.sp)
                Text("Album • ${album.songs.size} tracks", color = WaveSubtext, fontSize = 12.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = { if (album.songs.isNotEmpty()) onSongClick(album.songs.first()) },
                        colors = ButtonDefaults.buttonColors(containerColor = WaveAccent),
                        shape = RoundedCornerShape(24.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp)); Text("Play Album")
                    }
                    IconButton(onClick = {}) { Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = WaveSubtext) }
                    IconButton(onClick = {}) { Icon(Icons.Filled.MoreVert, contentDescription = null, tint = WaveSubtext) }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
        items(album.songs.size) { i ->
            val song = album.songs[i]
            SongListItem(song, song.id == currentSong?.id, isPlaying && song.id == currentSong?.id,
                showNumber = true, number = i + 1, isLiked = likedSongs.contains(song.id),
                onSongClick = { onSongClick(song) }, onLikeClick = { onToggleLike(song.id) })
        }
        item { Spacer(Modifier.height(100.dp)) }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// MINI PLAYER
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun MiniPlayer(song: Song, isPlaying: Boolean, progress: Float, isLiked: Boolean,
               onPlayPause: () -> Unit, onExpand: () -> Unit, onToggleLike: (Int) -> Unit) {
    Surface(color = WaveCard, modifier = Modifier.fillMaxWidth().clickable { onExpand() }) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(WaveDivider)) {
                Box(modifier = Modifier.fillMaxWidth(progress).fillMaxHeight().background(WaveAccent))
            }
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.size(42.dp).clip(RoundedCornerShape(8.dp))
                    .background(Brush.linearGradient(listOf(song.color1, song.color2)))) {
                    GradientArtwork(song.color1, song.color2, Modifier.fillMaxSize())
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(song.title, color = WaveText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(song.artist, color = WaveSubtext, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { onToggleLike(song.id) }, modifier = Modifier.size(36.dp)) {
                    Icon(if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null, tint = if (isLiked) Color(0xFFFF4757) else WaveSubtext, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onPlayPause, modifier = Modifier.size(40.dp)) {
                    Icon(if (isPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                        contentDescription = null, tint = WaveAccent, modifier = Modifier.size(36.dp))
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// FULL SCREEN PLAYER
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun FullScreenPlayer(song: Song, isPlaying: Boolean, progress: Float, volume: Float,
                     isShuffled: Boolean, repeatMode: Int, isLiked: Boolean,
                     onCollapse: () -> Unit, onPlayPause: () -> Unit, onSeek: (Float) -> Unit,
                     onVolumeChange: (Float) -> Unit, onShuffleToggle: () -> Unit,
                     onRepeatToggle: () -> Unit, onToggleLike: (Int) -> Unit,
                     onPrevious: () -> Unit, onNext: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "rotate")
    val rotation by infiniteTransition.animateFloat(initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing)), label = "rotation")

    Box(modifier = Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(song.color1.copy(alpha = 0.9f), WaveBg, WaveBg)))) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onCollapse) { Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = WaveText, modifier = Modifier.size(32.dp)) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Now Playing", color = WaveSubtext, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp)
                    Text(song.album, color = WaveText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                IconButton(onClick = {}) { Icon(Icons.Filled.MoreVert, contentDescription = null, tint = WaveText) }
            }
            Spacer(Modifier.height(32.dp))
            Box(modifier = Modifier.size(260.dp).rotate(if (isPlaying) rotation else rotation)
                .clip(CircleShape).background(Brush.linearGradient(listOf(song.color1, song.color2))),
                contentAlignment = Alignment.Center) {
                GradientArtwork(song.color1, song.color2, Modifier.fillMaxSize())
                Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(WaveBg))
            }
            Spacer(Modifier.height(36.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(song.title, color = WaveText, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(song.artist, color = WaveSubtext, fontSize = 15.sp)
                }
                IconButton(onClick = { onToggleLike(song.id) }) {
                    Icon(if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null, tint = if (isLiked) Color(0xFFFF4757) else WaveSubtext, modifier = Modifier.size(26.dp))
                }
            }
            Spacer(Modifier.height(24.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(value = progress, onValueChange = onSeek,
                    colors = SliderDefaults.colors(thumbColor = WaveText, activeTrackColor = WaveAccent, inactiveTrackColor = WaveDivider),
                    modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(formatTime((progress * song.durationSec).toInt()), color = WaveSubtext, fontSize = 12.sp)
                    Text(formatTime(song.durationSec), color = WaveSubtext, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onShuffleToggle) { Icon(Icons.Outlined.Shuffle, contentDescription = null, tint = if (isShuffled) WaveAccent else WaveSubtext, modifier = Modifier.size(22.dp)) }
                IconButton(onClick = onPrevious, modifier = Modifier.size(52.dp)) { Icon(Icons.Filled.SkipPrevious, contentDescription = null, tint = WaveText, modifier = Modifier.size(36.dp)) }
                Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(WaveAccent).clickable { onPlayPause() }, contentAlignment = Alignment.Center) {
                    Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                }
                IconButton(onClick = onNext, modifier = Modifier.size(52.dp)) { Icon(Icons.Filled.SkipNext, contentDescription = null, tint = WaveText, modifier = Modifier.size(36.dp)) }
                IconButton(onClick = onRepeatToggle) { Icon(when (repeatMode) { 2 -> Icons.Outlined.RepeatOne; else -> Icons.Outlined.Repeat }, contentDescription = null, tint = if (repeatMode > 0) WaveAccent else WaveSubtext, modifier = Modifier.size(22.dp)) }
            }
            Spacer(Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Filled.VolumeDown, contentDescription = null, tint = WaveSubtext, modifier = Modifier.size(18.dp))
                Slider(value = volume, onValueChange = onVolumeChange,
                    colors = SliderDefaults.colors(thumbColor = WaveText, activeTrackColor = WaveSubtext, inactiveTrackColor = WaveDivider),
                    modifier = Modifier.weight(1f))
                Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = WaveSubtext, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                listOf(Icons.Outlined.Share to "Share", Icons.Outlined.QueueMusic to "Queue",
                    Icons.Outlined.DevicesOther to "Devices", Icons.Outlined.Lyrics to "Lyrics").forEach { (icon, label) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = {}) { Icon(icon, contentDescription = label, tint = WaveSubtext, modifier = Modifier.size(22.dp)) }
                        Text(label, color = WaveSubtext, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// REUSABLE CARDS
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun QuickPickCard(playlist: Playlist, onClick: () -> Unit) {
    Surface(color = WaveCard, shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().height(58.dp).clickable { onClick() }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(58.dp).clip(RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp))
                .background(Brush.linearGradient(listOf(playlist.color1, playlist.color2)))) {
                GradientArtwork(playlist.color1, playlist.color2, Modifier.fillMaxSize())
            }
            Text(playlist.name, color = WaveText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 10.dp))
        }
    }
}

@Composable
fun FeaturedBanner(playlist: Playlist, onClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().height(160.dp).padding(horizontal = 16.dp)
        .clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(playlist.color1, playlist.color2))).clickable { onClick() }) {
        Column(modifier = Modifier.padding(20.dp).align(Alignment.CenterStart)) {
            Text("FEATURED", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(4.dp))
            Text(playlist.name, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Text(playlist.description, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(20.dp)) {
                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Text("Listen Now", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun SongCard(song: Song, isActive: Boolean, isPlaying: Boolean, onClick: () -> Unit) {
    Column(modifier = Modifier.width(130.dp).clickable { onClick() }, horizontalAlignment = Alignment.Start) {
        Box(modifier = Modifier.size(130.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(song.color1, song.color2)))) {
            GradientArtwork(song.color1, song.color2, Modifier.fillMaxSize())
            if (isActive) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)), contentAlignment = Alignment.Center) {
                    Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(song.title, color = if (isActive) WaveAccent else WaveText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(song.artist, color = WaveSubtext, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun AlbumCard(album: Album, onClick: () -> Unit) {
    Column(modifier = Modifier.width(130.dp).clickable { onClick() }, horizontalAlignment = Alignment.Start) {
        Box(modifier = Modifier.size(130.dp).clip(RoundedCornerShape(8.dp)).background(Brush.linearGradient(listOf(album.color1, album.color2)))) {
            GradientArtwork(album.color1, album.color2, Modifier.fillMaxSize())
            Icon(Icons.Filled.Album, contentDescription = null, tint = Color.White.copy(alpha = 0.2f), modifier = Modifier.align(Alignment.Center).size(48.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(album.name, color = WaveText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(album.artist, color = WaveSubtext, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun PlaylistCard(playlist: Playlist, onClick: () -> Unit) {
    Column(modifier = Modifier.width(130.dp).clickable { onClick() }, horizontalAlignment = Alignment.Start) {
        Box(modifier = Modifier.size(130.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(playlist.color1, playlist.color2)))) {
            GradientArtwork(playlist.color1, playlist.color2, Modifier.fillMaxSize())
        }
        Spacer(Modifier.height(8.dp))
        Text(playlist.name, color = WaveText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(playlist.description, color = WaveSubtext, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun SongListItem(song: Song, isActive: Boolean, isPlaying: Boolean, showNumber: Boolean,
                 number: Int = 0, isLiked: Boolean = false, onSongClick: () -> Unit, onLikeClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clickable { onSongClick() }
        .background(if (isActive) WaveAccent.copy(alpha = 0.08f) else Color.Transparent)
        .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        if (showNumber) {
            if (isActive && isPlaying) {
                Row(modifier = Modifier.width(24.dp), horizontalArrangement = Arrangement.spacedBy(1.dp), verticalAlignment = Alignment.CenterVertically) {
                    repeat(3) { Box(modifier = Modifier.width(4.dp).height((8 + it * 4).dp).clip(RoundedCornerShape(2.dp)).background(WaveAccent)) }
                }
            } else {
                Text(number.toString(), color = if (isActive) WaveAccent else WaveSubtext, fontSize = 14.sp,
                    fontWeight = FontWeight.Medium, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
            }
        }
        Box(modifier = Modifier.size(46.dp).clip(RoundedCornerShape(8.dp)).background(Brush.linearGradient(listOf(song.color1, song.color2)))) {
            GradientArtwork(song.color1, song.color2, Modifier.fillMaxSize())
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(song.title, color = if (isActive) WaveAccent else WaveText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(song.artist, color = WaveSubtext, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(formatTime(song.durationSec), color = WaveSubtext, fontSize = 12.sp)
        IconButton(onClick = onLikeClick, modifier = Modifier.size(32.dp)) {
            Icon(if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = null, tint = if (isLiked) Color(0xFFFF4757) else WaveSubtext, modifier = Modifier.size(18.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// GRADIENT ARTWORK
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun GradientArtwork(color1: Color, color2: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        drawCircle(brush = Brush.radialGradient(listOf(color1.copy(alpha = 0.6f), Color.Transparent), radius = w * 0.6f),
            center = androidx.compose.ui.geometry.Offset(w * 0.3f, h * 0.3f), radius = w * 0.6f)
        drawCircle(brush = Brush.radialGradient(listOf(color2.copy(alpha = 0.4f), Color.Transparent), radius = w * 0.5f),
            center = androidx.compose.ui.geometry.Offset(w * 0.7f, h * 0.7f), radius = w * 0.5f)
        for (i in 0..4) {
            val y = h * (0.2f + i * 0.15f)
            drawLine(color = Color.White.copy(alpha = 0.07f),
                start = androidx.compose.ui.geometry.Offset(0f, y + sin(i * 0.8f) * 20f),
                end   = androidx.compose.ui.geometry.Offset(w, y + sin((i + 3) * 0.8f) * 20f), strokeWidth = 2f)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// UTILITY
// ─────────────────────────────────────────────────────────────────────────────

fun formatTime(seconds: Int): String { val m = seconds / 60; val s = seconds % 60; return "%d:%02d".format(m, s) }
