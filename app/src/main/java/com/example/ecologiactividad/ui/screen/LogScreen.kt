package com.example.ecologiactividad.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecologiactividad.ui.theme.EcologiActividadTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecologiactividad.data.DataStoreManager
import com.example.ecologiactividad.model.EcoActivity
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogScreen(onAddClick: () -> Unit = {}) {
    val context = LocalContext.current
    val dataStoreManager = remember { DataStoreManager(context) }

    // REACCIÓN EN TIEMPO REAL: Observamos el DataStore
    val realEntries by dataStoreManager.activitiesFlow.collectAsState(initial = emptyList())
    val totalImpact = realEntries.sumOf { it.impact }

    val darkGreen = Color(0xFF1B4332)
    val lightGreen = Color(0xFF2D6A4F)
    val cardBg = Color(0xFFF7F8F7)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "EcoLog",
                        color = darkGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = darkGreen)
                    }
                },
                actions = {
                    IconButton(onClick = { }, modifier = Modifier.padding(end = 8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF455A64)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = "Profile", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = darkGreen,
                contentColor = Color.White,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.padding(bottom = 16.dp, end = 8.dp).size(60.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(32.dp))
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = Color.White
            ) {
                Row(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(vertical = 12.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavItem(Icons.AutoMirrored.Filled.List, "ARCHIVE")
                    BottomNavItem(Icons.Default.AddCircle, "LOG", isSelected = true)
                    BottomNavItem(Icons.Default.Info, "IMPACT")
                    BottomNavItem(Icons.Default.Settings, "SETTINGS")
                }
            }
        },
        containerColor = Color.White
    ) { innerPadding ->
        // TODO el contenido dentro de LazyColumn para scroll total
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                WeeklyImpactHeader(totalImpact)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Recent Log",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2D2D2D)
                    )
                    TextButton(onClick = { }) {
                        Text(
                            "View History",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = lightGreen
                        )
                    }
                }
            }

            // LISTA DINÁMICA DE DATASTORE
            items(realEntries) { entry ->
                LogEntryCard(
                    entry = LogEntry(
                        category = entry.category.uppercase(),
                        title = entry.name,
                        subtitle = entry.date,
                        value = if (entry.impact >= 0) "+ ${entry.impact}" else "${entry.impact}",
                        isOffset = entry.impact < 0,
                        icon = when(entry.category) {
                            "Transporte" -> Icons.Default.DirectionsBike
                            "Comida" -> Icons.Default.Restaurant
                            else -> Icons.Default.Home
                        },
                        iconColor = if (entry.impact < 0) Color(0xFFD8F3DC) else Color(0xFFFFD8D8)
                    ),
                    bgColor = cardBg
                )
            }

            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }
}

@Composable
fun WeeklyImpactHeader(total: Double) {
    Column {
        Text("WEEKLY IMPACT", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(vertical = 4.dp)) {
            Text(
                String.format("%.1f", total),
                fontSize = 56.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1B4332)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("kg CO2e", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.padding(bottom = 12.dp))
        }
        Text(
            text = buildAnnotatedString {
                append("Your ecological footprint is updated in real-time. Each entry in your log tells a story of change.")
            },
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = Color.DarkGray
        )
    }
}

@Composable
fun LogEntryCard(entry: LogEntry, bgColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(52.dp).clip(CircleShape).background(entry.iconColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(entry.icon, contentDescription = null, tint = Color(0xFF1B4332), modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(entry.category, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Text(entry.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Text(entry.subtitle, fontSize = 13.sp, color = Color.Gray)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    entry.value,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (entry.isOffset) Color(0xFF2D6A4F) else Color(0xFFBC4749)
                )
                Text(
                    if (entry.isOffset) "OFFSET" else "IMPACT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun BottomNavItem(icon: ImageVector, label: String, isSelected: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(4.dp)) {
        if (isSelected) {
            Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF1B4332)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
            }
        } else {
            Icon(icon, contentDescription = label, tint = Color.Gray, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color(0xFF1B4332) else Color.Gray)
    }
}

data class LogEntry(
    val category: String,
    val title: String,
    val subtitle: String,
    val value: String,
    val isOffset: Boolean,
    val icon: ImageVector,
    val iconColor: Color
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LogScreenPreview() {
    EcologiActividadTheme {
        LogScreen()
    }
}