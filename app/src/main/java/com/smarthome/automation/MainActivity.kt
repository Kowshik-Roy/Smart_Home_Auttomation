package com.smarthome.automation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.smarthome.automation.data.DemoUser
import com.smarthome.automation.data.ServiceRequest
import com.smarthome.automation.data.UserRole
import com.smarthome.automation.ui.screens.AdminDashboardScreen
import com.smarthome.automation.ui.screens.CustomerHomeScreen
import com.smarthome.automation.ui.screens.InAppChatScreen
import com.smarthome.automation.ui.screens.LoginScreen
import com.smarthome.automation.ui.screens.ProviderDashboardScreen
import com.smarthome.automation.ui.screens.SmartAssistantScreen
import com.smarthome.automation.ui.screens.SplashScreen
import com.smarthome.automation.ui.theme.SmartHomeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartHomeTheme {
                var showSplash by remember { mutableStateOf(true) }
                var currentUser by remember { mutableStateOf<DemoUser?>(null) }
                var activeChatRequest by remember { mutableStateOf<ServiceRequest?>(null) }
                var showAssistant by remember { mutableStateOf(false) }

                when {
                    showSplash -> {
                        SplashScreen(onSplashFinished = { showSplash = false })
                    }
                    currentUser == null -> {
                        LoginScreen(onLoginSuccess = { currentUser = it })
                    }
                    showAssistant -> {
                        SmartAssistantScreen(onBack = { showAssistant = false })
                    }
                    activeChatRequest != null -> {
                        InAppChatScreen(
                            request = activeChatRequest!!,
                            currentUser = currentUser!!,
                            onBack = { activeChatRequest = null }
                        )
                    }
                    currentUser!!.role == UserRole.CUSTOMER -> {
                        CustomerHomeScreen(
                            user = currentUser!!,
                            onOpenAssistant = { showAssistant = true },
                            onOpenChat = { activeChatRequest = it },
                            onLogout = { currentUser = null }
                        )
                    }
                    currentUser!!.role == UserRole.PROVIDER -> {
                        ProviderDashboardScreen(
                            user = currentUser!!,
                            onOpenChat = { activeChatRequest = it },
                            onLogout = { currentUser = null }
                        )
                    }
                    currentUser!!.role == UserRole.ADMIN -> {
                        AdminDashboardScreen(
                            user = currentUser!!,
                            onLogout = { currentUser = null }
                        )
                    }
                }
            }
        }
    }
}
