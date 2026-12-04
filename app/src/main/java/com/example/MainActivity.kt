package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.backup.BackupManager
import com.example.data.db.CollegeDatabase
import com.example.data.repository.CollegeRepository
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MainPortalShell
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.BasicsCollegeTheme
import com.example.ui.viewmodel.CollegeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = CollegeDatabase.getInstance(applicationContext)
        val backupManager = BackupManager(applicationContext)
        val repository = CollegeRepository(db.collegeDao(), backupManager)

        setContent {
            BasicsCollegeTheme(darkTheme = false) {
                val collegeViewModel: CollegeViewModel = viewModel(
                    factory = CollegeViewModel.Factory(repository)
                )

                val splashFinished by collegeViewModel.splashFinished.collectAsStateWithLifecycle()
                val activeAccount by collegeViewModel.activeAccount.collectAsStateWithLifecycle()
                val loginError by collegeViewModel.loginError.collectAsStateWithLifecycle()
                val isAuthenticating by collegeViewModel.isAuthenticating.collectAsStateWithLifecycle()

                val stage = when {
                    !splashFinished -> AppStage.SPLASH
                    activeAccount == null -> AppStage.LOGIN
                    else -> AppStage.PORTAL
                }

                Crossfade(targetState = stage, label = "root_stage") { currentStage ->
                    when (currentStage) {
                        AppStage.SPLASH -> SplashScreen(
                            onSplashComplete = { collegeViewModel.markSplashFinished() }
                        )

                        AppStage.LOGIN -> LoginScreen(
                            isAuthenticating = isAuthenticating,
                            errorMessage = loginError,
                            onClearError = { collegeViewModel.clearLoginError() },
                            onSubmitPassword = { pwd -> collegeViewModel.loginWithPassword(pwd) }
                        )

                        AppStage.PORTAL -> {
                            activeAccount?.let { account ->
                                MainPortalShell(
                                    account = account,
                                    viewModel = collegeViewModel
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class AppStage {
    SPLASH,
    LOGIN,
    PORTAL
}
