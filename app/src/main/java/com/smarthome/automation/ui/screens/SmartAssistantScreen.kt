package com.smarthome.automation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.automation.ui.theme.EmeraldDark
import com.smarthome.automation.ui.theme.EmeraldPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartAssistantScreen(onBack: () -> Unit) {
    val messages = remember {
        mutableStateListOf(
            "Smart Assistant" to "Hi! I'm your Smart Home Assistant. Ask me about service pricing, emergency priority, or which category to pick."
        )
    }
    var query by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Smart Assistant", fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = EmeraldDark,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.weight(1f).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { (sender, text) ->
                    val isBot = sender == "Smart Assistant"
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isBot) Color(0xFFE0F2F1) else EmeraldPrimary)
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(sender, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (isBot) EmeraldDark else Color.White)
                            Text(text, fontSize = 14.sp, color = if (isBot) Color.Black else Color.White)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Ask about AC, plumbing, emergency...") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = {
                    if (query.isNotBlank()) {
                        val userQ = query.trim()
                        messages.add("You" to userQ)
                        messages.add("Smart Assistant" to generateAssistantReply(userQ))
                        query = ""
                    }
                }) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = EmeraldPrimary)
                }
            }
        }
    }
}

private fun generateAssistantReply(query: String): String {
    val q = query.lowercase()
    return when {
        "emergency" in q || "urgent" in q ->
            "For urgent issues (water leak, power outage, AC failure), toggle 'Emergency Priority Mode'. It prioritizes immediately available pros (+35% urgency fee)."
        "ac" in q || "cooling" in q ->
            "Select 'Appliance & Gadget' ($45 base). Rahim Electronics (Tariqul) is top-rated for AC diagnostics & gas refills."
        "plumb" in q || "leak" in q || "pipe" in q ->
            "Select 'Plumbing' ($35 base). Mehedi Hasan is available for pipe & drainage repairs."
        "price" in q || "cost" in q || "invoice" in q ->
            "Base fees: Cleaning & Pest $30, Personal Care $32, Plumbing $35, Home Maintenance $38, Electrical $40, Appliance & Gadget $45, Car Care $50, Moving $65."
        else ->
            "You can book any of our 8 categories with 100-point Smart Matching and zero double-booking!"
    }
}
