package com.example.ecologiactividad.ui.screen

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecologiactividad.data.DataStoreManager
import com.example.ecologiactividad.model.EcoActivity
import com.example.ecologiactividad.ui.theme.EcologiActividadTheme
import kotlinx.coroutines.launch
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordEntryScreen(onBack: () -> Unit = {}) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dataStoreManager = remember { DataStoreManager(context) }

    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Transporte") }
    var impact by remember { mutableStateOf("") }

    val darkGreen = Color(0xFF1B4332)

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
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = darkGreen)
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF455A64)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
        // LazyColumn permite que todo el formulario suba y baje si el espacio es poco
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Record Entry",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkGreen
                )
                Text(
                    "Document your daily footprint to see your living archive grow.",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // CAMPO: NOMBRE
            item {
                FormCard(label = "ACTIVITY NAME", icon = Icons.Default.Edit) {
                    TextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = { Text("e.g., Morning commute", color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        )
                    )
                }
            }

            // CAMPO: CATEGORÍA
            item {
                FormCard(label = "CATEGORY", icon = Icons.Default.List) {
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(category, color = Color.Black)
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.Gray)
                            }
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            listOf("Transporte", "Hogar", "Comida").forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = {
                                        category = cat
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // CAMPO: IMPACTO
            item {
                FormCard(label = "CO2 IMPACT (KG)", icon = Icons.Default.Info) {
                    TextField(
                        value = impact,
                        onValueChange = { impact = it },
                        placeholder = { Text("0.0", color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        )
                    )
                }
            }

            // BOTONES DE ACCIÓN
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (name.isNotBlank() && impact.isNotBlank()) {
                                scope.launch {
                                    val ecoActivity = EcoActivity(
                                        name = name,
                                        category = category,
                                        impact = impact.toDoubleOrNull() ?: 0.0
                                    )
                                    dataStoreManager.saveActivity(ecoActivity)

                                    // Lanzamos el Intent hacia la pantalla de éxito
                                    val intent = Intent(context, SuccessActionActivity::class.java)
                                    context.startActivity(intent)

                                    onBack() // Regresa al Dashboard
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = darkGreen),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Activity", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    TextButton(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Discard Draft", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Espacio final para asegurar que se vea todo en horizontal
            item { Spacer(modifier = Modifier.height(40.dp)) }
        }
    }
}

@Composable
fun FormCard(label: String, icon: ImageVector, content: @Composable () -> Unit) {
    Column {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F1F1))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.weight(1f)) {
                    content()
                }
                Icon(icon, contentDescription = null, tint = Color.LightGray, modifier = Modifier.padding(end = 16.dp).size(28.dp))
            }
        }
    }
}
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RecordEntryPreview() {
    EcologiActividadTheme {
        RecordEntryScreen()
    }
}
