package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.GameCollectionRepository
import com.example.ui.CollectionViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CollectionHomeScreen
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.DiscShelfTheme
import com.example.ui.theme.ThemePreferencesRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DiscShelfAppRoot()
        }
    }
}

@Composable
fun DiscShelfAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val themeRepo = remember(context) { ThemePreferencesRepository(context.applicationContext) }
    val themeMode by themeRepo.themeModeFlow.collectAsStateWithLifecycle(initialValue = AppThemeMode.DARK)

    DiscShelfTheme(themeMode = themeMode) {
        AppNavigation(
            themeMode = themeMode,
            onThemeModeChange = { newMode ->
                scope.launch { themeRepo.setThemeMode(newMode) }
            }
        )
    }
}

@Composable
fun AppNavigation(
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            themeMode = themeMode,
            onThemeModeChange = onThemeModeChange,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = user.uid
        val displayName = user.displayName?.takeIf { it.isNotBlank() }
            ?: user.email?.substringBefore("@")
            ?: "Collector"

        key(uid) {
            val viewModel: CollectionViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        CollectionViewModel(
                            repository = GameCollectionRepository(db),
                            currentUserId = uid
                        )
                    }
                }
            )
            CollectionHomeScreen(
                viewModel = viewModel,
                userDisplayName = displayName,
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange
            )
        }
    }
}
