package com.sharjeel.e_awaam.ui.registry

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharjeel.e_awaam.domain.engine.ServiceRegistryEngine
import com.sharjeel.e_awaam.domain.model.ServiceDefinition
import com.sharjeel.e_awaam.ui.theme.GreenPrimary

@Composable
fun ServiceRegistryScreen(onBack: () -> Unit) {
    val engine = remember { ServiceRegistryEngine() }
    val services = remember { engine.getSampleBundledServices() }
    var selectedService by remember { mutableStateOf<ServiceDefinition?>(null) }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GreenPrimary)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("ڈائنامک سروس رجسٹری فارم انجن", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Dynamic Form Engine", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF4F6F8))
                .padding(16.dp)
        ) {
            if (selectedService == null) {
                Text("رجسٹرڈ خدمات (Catalog Services):", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GreenPrimary)

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(services) { service ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(service.titleUrdu, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("زمرہ: ${service.category} • ورژن: v${service.version}", fontSize = 12.sp, color = Color.Gray)

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = { selectedService = service },
                                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                                ) {
                                    Icon(imageVector = Icons.Default.Assignment, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("فارم کھولیں (Open Dynamic Form)")
                                }
                            }
                        }
                    }
                }
            } else {
                val srv = selectedService!!
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(srv.titleUrdu, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GreenPrimary)
                        Text("ڈائنامک فیلڈز خودکار فارم:", fontSize = 12.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(16.dp))

                        srv.fields.forEach { field ->
                            OutlinedTextField(
                                value = "",
                                onValueChange = {},
                                label = { Text("${field.labelUrdu} ${if (field.required) "*" else ""}") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                singleLine = true
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Button(
                                onClick = { selectedService = null },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                            ) {
                                Text("واپس (Back)")
                            }

                            Button(
                                onClick = { selectedService = null },
                                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                            ) {
                                Text("جمع کرائیں (Submit Form)")
                            }
                        }
                    }
                }
            }
        }
    }
}
