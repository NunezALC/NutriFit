package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.FreshEmerald
import com.example.ui.theme.FreshLime
import com.example.ui.theme.FreshOrange
import com.example.ui.theme.FreshWater

@Composable
fun OnboardingDialog(
    onComplete: (name: String, weightKg: Double, heightCm: Double) -> Unit
) {
    var nameText by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("") }

    val weightVal = weightText.replace(",", ".").toDoubleOrNull() ?: 0.0
    val heightVal = heightText.replace(",", ".").toDoubleOrNull() ?: 0.0

    // Calculations preview
    val waterGoalMl = if (weightVal > 0) (weightVal * 35.0).toInt().coerceIn(1500, 5000) else 0
    val calGoal = if (weightVal > 0) (weightVal * 30.0).toInt().coerceIn(1200, 4500) else 0
    val proteinGoal = if (weightVal > 0) (weightVal * 1.8).toInt().coerceIn(50, 300) else 0
    val fatGoal = if (weightVal > 0) (weightVal * 0.9).toInt().coerceIn(30, 150) else 0
    val carbGoal = if (calGoal > 0) ((calGoal - (proteinGoal * 4 + fatGoal * 9)) / 4).coerceAtLeast(50) else 0

    val imc = if (heightVal > 0 && weightVal > 0) weightVal / ((heightVal / 100.0) * (heightVal / 100.0)) else 0.0

    val isValid = nameText.isNotBlank() && weightVal > 20.0 && heightVal > 50.0

    Dialog(
        onDismissRequest = { /* Force completion */ },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false, usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(FreshEmerald.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = FreshEmerald,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = "Bem-vindo(a) ao NutriFeira! 🥗",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Informe seus dados para personalizar automaticamente sua meta de hidratação, calorias e macronutrientes.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text("Seu Nome") },
                    placeholder = { Text("Ex: Maria, João, Ana...") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = FreshEmerald) },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("Peso (kg)") },
                        placeholder = { Text("70.5") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = FreshOrange) },
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = { Text("Altura (cm)") },
                        placeholder = { Text("170") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (weightVal > 20.0 && heightVal > 50.0) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "✨ Seu Plano Nutricional Personalizado:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = FreshEmerald
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("💧 Meta de Água:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${waterGoalMl} ml / dia", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = FreshWater)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("🔥 Meta Calórica:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${calGoal} kcal / dia", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = FreshOrange)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("🥩 Proteínas:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("~${proteinGoal} g", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = FreshEmerald)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("🥖 Carboidratos:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("~${carbGoal} g", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("🥑 Gorduras:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("~${fatGoal} g", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = FreshLime)
                            }

                            if (imc > 0) {
                                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                                Text(
                                    text = "IMC Calculado: %.1f".format(imc),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (isValid) {
                            onComplete(nameText.trim(), weightVal, heightVal)
                        }
                    },
                    enabled = isValid,
                    colors = ButtonDefaults.buttonColors(containerColor = FreshEmerald),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "Começar Minha Jornada 🚀",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        }
    }
}
