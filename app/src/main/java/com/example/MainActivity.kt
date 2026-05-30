package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.screens.*
import com.example.ui.viewmodel.GenzScreen
import com.example.ui.viewmodel.GenzViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    
    // Obtain the main coordinated Genz business ViewModel
    val viewModel = ViewModelProvider(this)[GenzViewModel::class.java]
    
    setContent {
      MyApplicationTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = androidx.compose.ui.graphics.Color(0xFF0C0E12) // Full-screen matte black
        ) {
          // Coordinated state router
          val currentScreen by viewModel.currentScreen.collectAsState()
          
          when (currentScreen) {
            GenzScreen.LOGIN -> LoginScreen(viewModel)
            GenzScreen.SIGNUP -> SignupScreen(viewModel)
            GenzScreen.ONBOARDING -> OnboardingScreen(viewModel)
            GenzScreen.MAIN_TAB_NAV -> MainTabNavigationScreen(viewModel)
            GenzScreen.CHAT_DETAIL -> ChatDetailScreen(viewModel)
            GenzScreen.VOICE_ROOM_ACTIVE -> VoiceRoomActiveScreen(viewModel)
            GenzScreen.ISSUE_DETAIL -> IssueDetailScreen(viewModel)
            GenzScreen.QUESTIONS_HUB -> QuestionsHubScreen(viewModel)
            GenzScreen.LEADERBOARDS -> LeaderboardsScreen(viewModel)
            GenzScreen.ADMIN_PANEL -> AdminPanelScreen(viewModel)
          }
        }
      }
    }
  }
}
