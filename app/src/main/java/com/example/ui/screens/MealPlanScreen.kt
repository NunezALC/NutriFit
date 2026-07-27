package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DefaultData
import com.example.data.model.MealItem
import com.example.data.model.MealType
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@Composable
fun MealPlanScreen(viewModel: MainViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedWeek by viewModel.selectedWeek.collectAsState()
    val selectedMealType by viewModel.selectedMealType.collectAsState()
    val lunchboxOnly by viewModel.selectedWorkLunchboxOnly.collectAsState()
    val filteredMeals by viewModel.filteredMealItems.collectAsState()

    var showMarinadesSheet by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Title & Marinades Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Cardápio 30 Dias",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Foco em Air Fryer & Marmitas de Trabalho",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }

                Button(
                    onClick = { showMarinadesSheet = true },
                    colors = ButtonDefaults.buttonColors(containerColor = FreshOrange),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Marinadas", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            // Search Bar (App estilo MyFitnessPal / Yazio)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchQuery.value = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar prato, frango marinado, aveia...", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = FreshEmerald
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Limpar")
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            // Filters: Weeks (1..4)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedWeek == 0,
                        onClick = { viewModel.selectedWeek.value = 0 },
                        label = { Text("Todas as 4 Semanas") }
                    )
                }
                items(listOf(1, 2, 3, 4)) { week ->
                    FilterChip(
                        selected = selectedWeek == week,
                        onClick = { viewModel.selectedWeek.value = week },
                        label = { Text("Semana $week") }
                    )
                }
            }

            // Filters: Meal Types & Work Lunchbox Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedMealType == null,
                            onClick = { viewModel.selectedMealType.value = null },
                            label = { Text("Todos") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedMealType == MealType.CAFE,
                            onClick = { viewModel.selectedMealType.value = MealType.CAFE },
                            label = { Text("Café") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedMealType == MealType.ALMOCO,
                            onClick = { viewModel.selectedMealType.value = MealType.ALMOCO },
                            label = { Text("Almoço") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedMealType == MealType.JANTA,
                            onClick = { viewModel.selectedMealType.value = MealType.JANTA },
                            label = { Text("Janta") }
                        )
                    }
                }

                FilterChip(
                    selected = lunchboxOnly,
                    onClick = { viewModel.selectedWorkLunchboxOnly.value = !lunchboxOnly },
                    label = { Text("🍱 Marmitas") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = FreshOrange,
                        selectedLabelColor = Color.White
                    )
                )
            }

            // Meals List
            if (filteredMeals.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Nenhum prato encontrado.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = filteredMeals,
                        key = { "${it.dayNumber}_${it.mealType.name}" }
                    ) { meal ->
                        ExpandableMealCard(meal = meal)
                    }
                }
            }
        }

        // Marinades Sheet Dialog
        if (showMarinadesSheet) {
            MarinadesGuideDialog(onDismiss = { showMarinadesSheet = false })
        }
    }
}

@Composable
fun ExpandableMealCard(meal: MealItem) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Day & Type
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(FreshEmerald.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Dia ${meal.dayNumber} (Semana ${meal.weekNumber})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = FreshEmerald
                        )
                    }

                    if (meal.isWorkLunchbox) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(FreshOrange.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "🍱 Marmita de Trabalho",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = FreshOrange
                            )
                        }
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Meal Title
            Text(
                text = meal.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Macros & Air Fryer Time Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MacroPill("${meal.calories} kcal", FreshOrange)
                MacroPill("P: ${meal.proteinG}g", FreshEmerald)
                MacroPill("C: ${meal.carbG}g", FreshLime)
                MacroPill("G: ${meal.fatG}g", FreshWater)
            }

            // Expanded Details (Marinade, Cooking Time, Recipe Steps)
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

                    // Cooking Method & Time
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = FreshOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Preparo: ${meal.prepTimeMin} min | Cozimento (${meal.cookingMethod}): ${meal.cookTimeMin} min",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = FreshOrange
                        )
                    }

                    // Marinade Info (if applicable)
                    if (meal.marinadeName != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(FreshOrange.copy(alpha = 0.12f))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "🍖 ${meal.marinadeName}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = FreshOrange
                                )
                                Text(
                                    text = meal.marinadeRecipe ?: "",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Ingredients List
                    Text(
                        text = "Ingredientes:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = FreshEmerald
                    )
                    meal.ingredients.forEach { ing ->
                        Text("• $ing", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                    }

                    // Instructions List
                    Text(
                        text = "Modo de Preparo (Air Fryer / Fogão):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = FreshLime
                    )
                    meal.instructions.forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
fun MacroPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun MarinadesGuideDialog(onDismiss: () -> Unit) {
    val marinades = DefaultData.MARINADES

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Restaurant, contentDescription = null, tint = FreshOrange)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Guia de Marinadas para Air Fryer", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.height(400.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(marinades) { m ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(m.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = FreshOrange)
                            Text("Para: ${m.meatType}", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = FreshEmerald)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Ingredientes: ${m.ingredients}", fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Air Fryer: ${m.airFryerTemp} por ${m.airFryerTime}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = FreshLime)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = FreshEmerald)) {
                Text("Fechar", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    )
}
