package com.smarthome.automation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.automation.data.AppDataRepository
import com.smarthome.automation.data.DemoUser
import com.smarthome.automation.data.RequestStatus
import com.smarthome.automation.data.UrgencyLevel
import com.smarthome.automation.ui.components.ScoreBreakdownBar
import com.smarthome.automation.ui.theme.AmberAccent
import com.smarthome.automation.ui.theme.EmeraldDark
import com.smarthome.automation.ui.theme.EmeraldPrimary
import com.smarthome.automation.ui.theme.EmergencyRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    user: DemoUser,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val requests by AppDataRepository.requests.collectAsState()
    val providers by AppDataRepository.providers.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Admin Control Center", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("${user.name} • SDG 8 Analytics", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1A237E),
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Analytics") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Requests (${requests.size})") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Providers (${providers.size})") })
            }

            when (selectedTab) {
                0 -> AdminAnalyticsTab(requests = requests, providers = providers)
                1 -> AdminRequestsTab(requests = requests)
                2 -> AdminProvidersTab(providers = providers)
            }
        }
    }
}

@Composable
private fun AdminAnalyticsTab(
    requests: List<com.smarthome.automation.data.ServiceRequest>,
    providers: List<com.smarthome.automation.data.ProviderProfile>
) {
    val avgMatch = if (requests.isNotEmpty()) requests.map { it.matchScore }.average() else 0.0
    val emergencyCount = requests.count { it.urgency == UrgencyLevel.EMERGENCY }
    val completedCount = requests.count { it.status == RequestStatus.COMPLETED }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Total Requests", "${requests.size}", EmeraldPrimary, Modifier.weight(1f))
                MetricCard("Completed", "$completedCount", EmeraldDark, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Avg Match Score", "${avgMatch.toInt()}%", AmberAccent, Modifier.weight(1f))
                MetricCard("Emergency Jobs", "$emergencyCount", EmergencyRed, Modifier.weight(1f))
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SDG 8: Decent Work & Matching Weights", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    ScoreBreakdownBar("Availability Weight", 30.0, 30.0, EmeraldPrimary)
                    ScoreBreakdownBar("Distance Weight", 25.0, 25.0, EmeraldDark)
                    ScoreBreakdownBar("Rating Weight", 20.0, 20.0, AmberAccent)
                    ScoreBreakdownBar("Expertise Weight", 15.0, 15.0, Color(0xFF1976D2))
                    ScoreBreakdownBar("Fair Price Weight", 10.0, 10.0, Color(0xFF7B1FA2))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Active Verified Providers: ${providers.size} • Fair Wage & Zero Double-Booking Enforced",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = color)
        }
    }
}

@Composable
private fun AdminRequestsTab(requests: List<com.smarthome.automation.data.ServiceRequest>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(requests, key = { it.id }) { req ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${req.id} • ${req.category.displayName} (${req.status.displayName})", fontWeight = FontWeight.Bold)
                    Text("Customer: ${req.customerName} → Provider: ${req.assignedProviderName ?: "None"}", fontSize = 12.sp)
                    Text("Match: ${req.matchScore.toInt()}% • ${req.date} (${req.timeSlot})", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
    }
}

@Composable
private fun AdminProvidersTab(providers: List<com.smarthome.automation.data.ProviderProfile>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(providers, key = { it.id }) { p ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${p.name} (${p.decentWorkBadge})", fontWeight = FontWeight.Bold)
                    Text("★ ${p.rating} • ${p.completedJobs} jobs • $${p.hourlyRate.toInt()}/hr", fontSize = 12.sp, color = EmeraldDark)
                    Text("Skills: ${p.categories.joinToString { it.displayName }}", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
    }
}
