package com.smarthome.automation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.automation.data.AppDataRepository
import com.smarthome.automation.data.DemoUser
import com.smarthome.automation.data.RequestStatus
import com.smarthome.automation.data.ServiceRequest
import com.smarthome.automation.data.UrgencyLevel
import com.smarthome.automation.ui.components.AnimatedActionButton
import com.smarthome.automation.ui.components.BusyAvailableToggle
import com.smarthome.automation.ui.components.ConfirmAcceptButton
import com.smarthome.automation.ui.components.LiveStatusStepper
import com.smarthome.automation.ui.components.ShakeRejectButton
import com.smarthome.automation.ui.theme.EmeraldDark
import com.smarthome.automation.ui.theme.EmeraldPrimary
import com.smarthome.automation.ui.theme.EmergencyRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderDashboardScreen(
    user: DemoUser,
    onOpenChat: (ServiceRequest) -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var isAvailable by remember { mutableStateOf(true) }
    val requests by AppDataRepository.requests.collectAsState()
    val providerId = user.providerId ?: "prov_1"

    val myJobs = remember(requests, providerId) {
        requests.filter { it.assignedProviderId == providerId }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(user.name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("Provider Dashboard • SDG 8", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = EmeraldDark,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    BusyAvailableToggle(
                        isAvailable = isAvailable,
                        onToggle = { isAvailable = !isAvailable }
                    )
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Jobs (${myJobs.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Schedule") }
                )
            }

            if (selectedTab == 0) {
                ProviderJobsList(jobs = myJobs, onOpenChat = onOpenChat)
            } else {
                ProviderScheduleView(jobs = myJobs)
            }
        }
    }
}

@Composable
private fun ProviderJobsList(
    jobs: List<ServiceRequest>,
    onOpenChat: (ServiceRequest) -> Unit
) {
    if (jobs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No assigned jobs right now.", color = Color.Gray)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(jobs, key = { it.id }) { job ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${job.id} • ${job.category.displayName}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        if (job.urgency == UrgencyLevel.EMERGENCY) {
                            Text("EMERGENCY", color = EmergencyRed, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        }
                    }

                    Text("Customer: ${job.customerName}", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text("Location: ${job.location}", fontSize = 12.sp, color = Color.Gray)
                    Text("Slot: ${job.date} • ${job.timeSlot}", fontSize = 12.sp, color = EmeraldDark)
                    Text(job.description, fontSize = 13.sp)

                    LiveStatusStepper(status = job.status, modifier = Modifier.padding(vertical = 4.dp))

                    when (job.status) {
                        RequestStatus.REQUESTED -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ConfirmAcceptButton(
                                    isConfirmed = false,
                                    onConfirm = { AppDataRepository.updateRequestStatus(job.id, RequestStatus.ACCEPTED) },
                                    modifier = Modifier.weight(1f)
                                )
                                ShakeRejectButton(
                                    onReject = { AppDataRepository.updateRequestStatus(job.id, RequestStatus.REJECTED) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        RequestStatus.ACCEPTED -> {
                            AnimatedActionButton(
                                text = "Mark On the Way",
                                onClick = { AppDataRepository.updateRequestStatus(job.id, RequestStatus.ON_THE_WAY) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        RequestStatus.ON_THE_WAY -> {
                            AnimatedActionButton(
                                text = "Start Work (In Progress)",
                                onClick = { AppDataRepository.updateRequestStatus(job.id, RequestStatus.IN_PROGRESS) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        RequestStatus.IN_PROGRESS -> {
                            AnimatedActionButton(
                                text = "Complete & Generate Invoice",
                                onClick = { AppDataRepository.updateRequestStatus(job.id, RequestStatus.COMPLETED) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        else -> {}
                    }

                    TextButton(onClick = { onOpenChat(job) }) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Chat with ${job.customerName}")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProviderScheduleView(jobs: List<ServiceRequest>) {
    val activeJobs = jobs.filter { it.status != RequestStatus.REJECTED && it.status != RequestStatus.COMPLETED }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Booked Time Slots (${activeJobs.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        items(activeJobs, key = { it.id }) { job ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("${job.date} • ${job.timeSlot}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${job.category.displayName} for ${job.customerName} (${job.status.displayName})", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}
