package com.smarthome.automation.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.automation.data.AppDataRepository
import com.smarthome.automation.data.DemoUser
import com.smarthome.automation.data.ProviderMatchResult
import com.smarthome.automation.data.RequestStatus
import com.smarthome.automation.data.ServiceCategory
import com.smarthome.automation.data.ServiceRequest
import com.smarthome.automation.data.UrgencyLevel
import com.smarthome.automation.domain.SmartMatchingEngine
import com.smarthome.automation.ui.components.AnimatedActionButton
import com.smarthome.automation.ui.components.EmergencyPulseBanner
import com.smarthome.automation.ui.components.FloatingPillBottomNav
import com.smarthome.automation.ui.components.LiveStatusStepper
import com.smarthome.automation.ui.components.MatchScoreRing
import com.smarthome.automation.ui.components.ScoreBreakdownBar
import com.smarthome.automation.ui.components.ShimmerLoadingCard
import com.smarthome.automation.ui.theme.AmberAccent
import com.smarthome.automation.ui.theme.EmeraldDark
import com.smarthome.automation.ui.theme.EmeraldPrimary
import com.smarthome.automation.ui.theme.EmergencyRed
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerHomeScreen(
    user: DemoUser,
    onOpenAssistant: () -> Unit,
    onOpenChat: (ServiceRequest) -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val requests by AppDataRepository.requests.collectAsState()
    val providers by AppDataRepository.providers.collectAsState()

    val myRequests = remember(requests, user.id) {
        requests.filter { it.customerId == user.id }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Hello, ${user.name}", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("Customer Portal • SDG 8", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = EmeraldPrimary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = onOpenAssistant) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Smart Assistant")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                    }
                }
            )
        },
        bottomBar = {
            FloatingPillBottomNav(
                items = listOf(
                    "Book" to Icons.Default.Build,
                    "Requests (${myRequests.size})" to Icons.AutoMirrored.Filled.ListAlt
                ),
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (selectedTab == 0) {
                BookServiceTab(
                    user = user,
                    providers = providers,
                    onBooked = { selectedTab = 1 }
                )
            } else {
                MyRequestsTab(
                    requests = myRequests,
                    onOpenChat = onOpenChat
                )
            }
        }
    }
}

private fun quickIssuesFor(category: ServiceCategory): List<String> = when (category) {
    ServiceCategory.APPLIANCE_REPAIR -> listOf("AC Cooling Issue", "Water Leak", "Gas Refill", "Fridge/TV Fix")
    ServiceCategory.PLUMBING -> listOf("Pipe Leak", "Clogged Drain", "Faucet Repair", "Water Heater")
    ServiceCategory.ELECTRICAL -> listOf("Breaker Trip", "Socket Spark", "Fan/Light Install", "Wiring Check")
    ServiceCategory.CLEANING_PEST -> listOf("Deep Kitchen", "Pest Control", "Full Home", "Sofa Sanitization")
    ServiceCategory.HOME_MAINTENANCE -> listOf("Door Lock Fix", "Wall Painting", "Carpentry", "Tile Repair")
    ServiceCategory.MOVING_SHIFTING -> listOf("1-Room Shift", "Full Apartment", "Furniture Pack", "Office Move")
    ServiceCategory.CAR_CARE -> listOf("Mobile Wash", "Battery Jump", "Oil Check", "Tire Inflate")
    ServiceCategory.PERSONAL_CARE -> listOf("Home Haircut", "Facial & Grooming", "Physio Care", "Wellness")
}

@Composable
private fun BookServiceTab(
    user: DemoUser,
    providers: List<com.smarthome.automation.data.ProviderProfile>,
    onBooked: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(ServiceCategory.APPLIANCE_REPAIR) }
    var location by remember { mutableStateOf("House 22, Road 5, Dhanmondi, Dhaka") }
    var contactPhone by remember { mutableStateOf("+880 1711-223344") }
    var attachmentName by remember { mutableStateOf<String?>(null) }
    var date by remember { mutableStateOf("2026-12-30") }
    var selectedSlot by remember { mutableStateOf(AppDataRepository.timeSlots.first()) }
    var isEmergency by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var matchResults by remember { mutableStateOf<List<ProviderMatchResult>>(emptyList()) }
    var expandedProviderId by remember { mutableStateOf<String?>(null) }

    val urgency = if (isEmergency) UrgencyLevel.EMERGENCY else UrgencyLevel.NORMAL

    // Smart Price Estimator in BDT (৳)
    val baseBdt = (selectedCategory.basePrice * 25).toInt()
    val estMin = if (isEmergency) (baseBdt * 1.35).toInt() else baseBdt
    val estMax = (estMin * 1.4).toInt()

    LaunchedEffect(isSearching) {
        if (isSearching) {
            delay(650)
            matchResults = SmartMatchingEngine.rankProviders(
                providers = providers,
                category = selectedCategory,
                date = date,
                timeSlot = selectedSlot,
                urgency = urgency
            )
            expandedProviderId = matchResults.firstOrNull()?.provider?.id
            isSearching = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("1. Select Service Category", fontWeight = FontWeight.Bold, fontSize = 15.sp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ServiceCategory.entries.forEach { cat ->
                FilterChip(
                    selected = cat == selectedCategory,
                    onClick = {
                        selectedCategory = cat
                        matchResults = emptyList()
                    },
                    label = { Text("${cat.displayName} ($${cat.basePrice.toInt()})") }
                )
            }
        }

        // Quick Issue Chips
        Text("Quick Issue Chips (Tap to fill)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = EmeraldDark)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickIssuesFor(selectedCategory).forEach { issue ->
                FilterChip(
                    selected = description.contains(issue, ignoreCase = true),
                    onClick = { description = "${selectedCategory.displayName}: $issue" },
                    label = { Text(issue, fontSize = 12.sp) }
                )
            }
        }

        // Emergency Mode + Smart Price Estimator Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White, Color(0xFFF3FAF8))
                        )
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Emergency Priority Mode", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Instant dispatch & closest free tech", fontSize = 11.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = isEmergency,
                        onCheckedChange = {
                            isEmergency = it
                            matchResults = emptyList()
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmergencyRed)
                    )
                }
                if (isEmergency) {
                    EmergencyPulseBanner()
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmeraldPrimary.copy(alpha = 0.08f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Smart Price Estimator", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = EmeraldDark)
                    Text("৳$estMin – ৳$estMax", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldPrimary)
                }
            }
        }

        Text("2. Service Details", fontWeight = FontWeight.Bold, fontSize = 15.sp)

        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Location / Address") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = contactPhone,
            onValueChange = { contactPhone = it },
            label = { Text("Contact Phone") },
            modifier = Modifier.fillMaxWidth()
        )

        FilterChip(
            selected = attachmentName != null,
            onClick = {
                attachmentName = if (attachmentName == null) "issue_photo_01.jpg" else null
            },
            label = {
                Text(
                    if (attachmentName == null) "+ Attach Optional Photo"
                    else "Attached: $attachmentName (Tap to remove)"
                )
            }
        )

        OutlinedTextField(
            value = date,
            onValueChange = {
                date = it
                matchResults = emptyList()
            },
            label = { Text("Preferred Date (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Select Time Slot (Double-booking protected)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppDataRepository.timeSlots.forEach { slot ->
                FilterChip(
                    selected = selectedSlot == slot,
                    onClick = {
                        selectedSlot = slot
                        matchResults = emptyList()
                    },
                    label = { Text(slot, fontSize = 12.sp) }
                )
            }
        }

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Describe the problem") },
            placeholder = { Text("Or tap a Quick Issue Chip above...") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        AnimatedActionButton(
            text = if (isSearching) "Searching Smart Matches..." else "Find Smart Matches (100-pt AI Score)",
            containerColor = if (isEmergency) EmergencyRed else EmeraldPrimary,
            enabled = !isSearching,
            onClick = { isSearching = true },
            modifier = Modifier.fillMaxWidth()
        )

        if (isSearching) {
            ShimmerLoadingCard()
        }

        if (matchResults.isNotEmpty() && !isSearching) {
            Spacer(modifier = Modifier.height(4.dp))
            Text("3. Ranked Providers (Tap card for breakdown)", fontWeight = FontWeight.Bold, fontSize = 15.sp)

            matchResults.forEach { result ->
                val p = result.provider
                val b = result.breakdown
                val isExpanded = expandedProviderId == p.id

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            expandedProviderId = if (isExpanded) null else p.id
                        },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(
                                    "${p.distanceKm} km away • ★ ${p.rating} (${p.completedJobs} jobs)",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    "$${p.hourlyRate.toInt()}/hr • ${p.decentWorkBadge}",
                                    fontSize = 11.sp,
                                    color = EmeraldDark,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (b.isSlotConflict) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(EmergencyRed.copy(alpha = 0.12f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "SLOT BOOKED",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EmergencyRed,
                                        fontSize = 11.sp
                                    )
                                }
                            } else {
                                MatchScoreRing(
                                    score = b.totalScore,
                                    ringColor = if (isEmergency && p.isAvailableNow) EmergencyRed else EmeraldPrimary
                                )
                            }
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(modifier = Modifier.padding(top = 10.dp)) {
                                ScoreBreakdownBar("Availability (30%)", b.availabilityScore, 30.0)
                                ScoreBreakdownBar("Distance (25%)", b.distanceScore, 25.0)
                                ScoreBreakdownBar("Rating (20%)", b.ratingScore, 20.0)
                                ScoreBreakdownBar("Expertise (15%)", b.expertiseScore, 15.0)
                                ScoreBreakdownBar("Price (10%)", b.priceScore, 10.0)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (b.isSlotConflict) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Block, contentDescription = null, tint = EmergencyRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Double-booking blocked for $selectedSlot",
                                    color = EmergencyRed,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else {
                            AnimatedActionButton(
                                text = "Book ${p.name}",
                                icon = Icons.Default.CheckCircle,
                                onClick = {
                                    AppDataRepository.createServiceRequest(
                                        customer = user,
                                        category = selectedCategory,
                                        location = location,
                                        date = date,
                                        timeSlot = selectedSlot,
                                        urgency = urgency,
                                        description = description.ifBlank { "${selectedCategory.displayName} service requested" },
                                        contactPhone = contactPhone,
                                        attachmentName = attachmentName,
                                        provider = p,
                                        matchScore = b.totalScore
                                    )
                                    matchResults = emptyList()
                                    onBooked()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyRequestsTab(
    requests: List<ServiceRequest>,
    onOpenChat: (ServiceRequest) -> Unit
) {
    var reviewTarget by remember { mutableStateOf<ServiceRequest?>(null) }
    var invoiceTarget by remember { mutableStateOf<ServiceRequest?>(null) }

    if (requests.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No service requests yet. Book one from the Book tab!", color = Color.Gray)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(requests, key = { it.id }) { req ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${req.id} • ${req.category.displayName}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        if (req.urgency == UrgencyLevel.EMERGENCY) {
                            Text(
                                "EMERGENCY",
                                color = EmergencyRed,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Text("Provider: ${req.assignedProviderName ?: "Unassigned"} (Match: ${req.matchScore.toInt()}%)", fontSize = 12.sp, color = EmeraldDark)
                    Text("${req.date} • ${req.timeSlot}", fontSize = 12.sp, color = Color.Gray)
                    Text(req.description, fontSize = 13.sp)

                    LiveStatusStepper(status = req.status, modifier = Modifier.padding(vertical = 6.dp))

                    if (req.invoice != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(EmeraldPrimary.copy(alpha = 0.08f))
                                .clickable { invoiceTarget = req }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Digital Invoice #${req.invoice.invoiceNumber}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldDark)
                            Text("$${req.invoice.totalAmount}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldPrimary)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { onOpenChat(req) }) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Chat")
                        }
                        if (req.invoice != null) {
                            TextButton(onClick = { invoiceTarget = req }) {
                                Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Receipt")
                            }
                        }
                        if (req.status == RequestStatus.COMPLETED && req.review == null) {
                            TextButton(onClick = { reviewTarget = req }) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Rate")
                            }
                        }
                    }

                    if (req.review != null) {
                        Text(
                            "Your Rating: ${"★".repeat(req.review.rating)} — \"${req.review.comment}\"",
                            fontSize = 12.sp,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }

    if (invoiceTarget != null && invoiceTarget!!.invoice != null) {
        val inv = invoiceTarget!!.invoice!!
        AlertDialog(
            onDismissRequest = { invoiceTarget = null },
            title = { Text("Digital Auto-Invoice") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Invoice #: ${inv.invoiceNumber}", fontWeight = FontWeight.Bold)
                    Text("Base Service Fee: $${inv.baseFee}")
                    Text("Emergency Surcharge: $${inv.emergencySurcharge}")
                    Text("Technician Fair-Pay (95%): $${inv.technicianShare}", color = EmeraldDark, fontWeight = FontWeight.SemiBold)
                    Text("Platform Fee (5%): $${inv.platformFee}")
                    Text("Total Paid: $${inv.totalAmount}", fontWeight = FontWeight.ExtraBold, color = EmeraldPrimary)
                    Text(inv.warrantyText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AmberAccent)
                    Text("Generated: ${inv.generatedAt}", fontSize = 11.sp, color = Color.Gray)
                }
            },
            confirmButton = {
                TextButton(onClick = { invoiceTarget = null }) { Text("Close") }
            }
        )
    }

    if (reviewTarget != null) {
        var rating by remember { mutableIntStateOf(5) }
        var comment by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reviewTarget = null },
            title = { Text("Rate ${reviewTarget!!.assignedProviderName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { star ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "$star stars",
                                tint = if (star <= rating) AmberAccent else Color.LightGray,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable { rating = star }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("Write a review") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    AppDataRepository.submitReview(
                        requestId = reviewTarget!!.id,
                        rating = rating,
                        comment = comment.ifBlank { "Great service!" }
                    )
                    reviewTarget = null
                }) { Text("Submit") }
            },
            dismissButton = {
                TextButton(onClick = { reviewTarget = null }) { Text("Cancel") }
            }
        )
    }
}
