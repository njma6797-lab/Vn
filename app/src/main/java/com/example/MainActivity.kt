package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.SessionUser
import com.example.data.firebase.FirebaseEnvironment
import com.example.data.firebase.VnFirestoreRepository
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.signOutSafely
import com.example.data.prefs.AppPreferences
import com.example.ui.VnAppShell
import com.example.ui.VnViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CinematicSplashScreen
import com.example.ui.screens.FirebaseRequiredScreen
import com.example.ui.theme.VNDigitalTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val preferences = remember(context) { AppPreferences(context.applicationContext) }
            val credentialManager = remember(context) { CredentialManager.create(context) }

            var configCheckNonce by remember { mutableIntStateOf(0) }
            val isFirebaseConfigured = remember(context, configCheckNonce) {
                FirebaseEnvironment.isConfigured(context)
            }
            val databaseId = remember(context, configCheckNonce) {
                FirebaseEnvironment.getDatabaseId(context)
            }
            val webClientId = remember(context, configCheckNonce) {
                FirebaseEnvironment.getWebClientId(context)
            }
            val firestoreDb = remember(context, configCheckNonce) {
                FirebaseEnvironment.getFirestoreOrNull(context)
            }
            val firebaseReady = isFirebaseConfigured && firestoreDb != null && !webClientId.isNullOrBlank()

            val language by preferences.languageFlow.collectAsStateWithLifecycle(initialValue = "en")
            val reducedMotion by preferences.reducedMotionFlow.collectAsStateWithLifecycle(initialValue = false)

            var showSplash by remember { mutableStateOf(true) }
            var firebaseUser by remember(firebaseReady) {
                mutableStateOf(
                    if (firebaseReady) {
                        try {
                            Firebase.auth.currentUser
                        } catch (_: Exception) {
                            null
                        }
                    } else null
                )
            }

            // Listen to Firebase Auth state changes only when Firebase is ready
            DisposableEffect(firebaseReady) {
                if (!firebaseReady) {
                    onDispose { }
                } else {
                    val listener = FirebaseAuth.AuthStateListener { auth ->
                        firebaseUser = auth.currentUser
                    }
                    Firebase.auth.addAuthStateListener(listener)
                    onDispose { Firebase.auth.removeAuthStateListener(listener) }
                }
            }

            // Silent auto sign-in when Firebase is ready
            LaunchedEffect(firebaseReady, showSplash) {
                if (!showSplash && firebaseReady && firebaseUser == null) {
                    attemptAutoSignIn(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = { firebaseUser = Firebase.auth.currentUser },
                        onUnauthenticated = { },
                        scope = scope
                    )
                }
            }

            val sessionUser: SessionUser? = if (firebaseReady && firebaseUser != null) {
                val u = firebaseUser!!
                SessionUser(
                    uid = u.uid,
                    displayName = u.displayName ?: "Creative Member",
                    email = u.email.orEmpty(),
                    isEmailVerified = u.isEmailVerified
                )
            } else null

            VNDigitalTheme(language = language) {
                when {
                    showSplash -> {
                        CinematicSplashScreen(
                            reducedMotion = reducedMotion,
                            onFinished = { showSplash = false }
                        )
                    }
                    !firebaseReady -> {
                        FirebaseRequiredScreen(
                            hasFirebaseApp = isFirebaseConfigured,
                            hasDatabaseId = !databaseId.isNullOrBlank(),
                            hasWebClientId = !webClientId.isNullOrBlank(),
                            language = language,
                            onLanguageChange = { lang ->
                                scope.launch { preferences.setLanguage(lang) }
                            },
                            onRetryCheck = { configCheckNonce++ }
                        )
                    }
                    sessionUser == null -> {
                        AuthScreen(
                            language = language,
                            onLanguageChange = { lang ->
                                scope.launch { preferences.setLanguage(lang) }
                            },
                            onAuthSuccess = {
                                firebaseUser = Firebase.auth.currentUser
                            }
                        )
                    }
                    else -> {
                        val db = firestoreDb!!
                        key(sessionUser.uid) {
                            val repository = remember(sessionUser.uid, db) {
                                VnFirestoreRepository(context.applicationContext, db)
                            }
                            val vnViewModel: VnViewModel = viewModel(
                                key = sessionUser.uid,
                                factory = viewModelFactory {
                                    initializer {
                                        VnViewModel(
                                            user = sessionUser,
                                            repository = repository,
                                            preferences = preferences
                                        )
                                    }
                                }
                            )
                            VnAppShell(
                                viewModel = vnViewModel,
                                onSignOut = {
                                    signOutSafely(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onSignOutComplete = { firebaseUser = null }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
