package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.GroceryItemEntity
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@Composable
fun GroceryScreen(viewModel: MainViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val groceryList by viewModel.groceryItems.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var showCompleteDialog by remember { mutableStateOf(false) }
    var showCompletedStamp by remember { mutableStateOf(false) }

    val totalCartItems = groceryList.count { it.isInCart }
    val totalItemsCount = groceryList.size
    val groceryProgress = if (totalItemsCount > 0) totalCartItems.toFloat() / totalItemsCount else 0f

    val totalSpentInCart = groceryList.filter { it.isInCart }.sumOf { it.price }
    val totalEstimatedList = groceryList.sumOf { it.price }

    // Group items by category (Strict Supermarket Aisle Corridor Order, Frios e Congelados strictly LAST!)
    val groupedCategories = remember(groceryList) {
        groceryList.groupBy { it.category }.toList().sortedBy { (category, _) ->
            when {
                category.contains("1. Hortifruti", ignoreCase = true) -> 1
                category.contains("2. Mercearia", ignoreCase = true) -> 2
                category.contains("3. Carnes", ignoreCase = true) -> 3
                category.contains("4. Temperos", ignoreCase = true) -> 4
                category.contains("5. Frios", ignoreCase = true) -> 5
                else -> 4 // default before frios
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Lista de Feira - Mês ${profile.currentMonth}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Organizado por corredores do supermercado",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }

                IconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(FreshEmerald)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Adicionar Item",
                        tint = Color.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Cart Summary & Total Calculations Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total no Carrinho", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                            Text("R$ %.2f".format(totalSpentInCart), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = FreshEmerald)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Estimado da Feira", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                            Text("R$ %.2f".format(totalEstimatedList), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$totalCartItems / $totalItemsCount itens no carrinho",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${(groceryProgress * 100).toInt()}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = FreshLime
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { groceryProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = FreshLime,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Complete Feira Button
                    Button(
                        onClick = { showCompleteDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FreshEmerald),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color.Black
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Marcar feira como concluída",
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Grocery List grouped by Supermarket Aisles
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                groupedCategories.forEach { (category, itemsInCategory) ->
                    item(key = "category_header_$category") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (category.contains("5. Frios", ignoreCase = true)) FreshOrange.copy(alpha = 0.2f)
                                    else FreshEmerald.copy(alpha = 0.15f)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (category.contains("5. Frios", ignoreCase = true)) Icons.Default.AcUnit else Icons.Default.Store,
                                    contentDescription = null,
                                    tint = if (category.contains("5. Frios", ignoreCase = true)) FreshOrange else FreshEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = category,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (category.contains("5. Frios", ignoreCase = true)) FreshOrange else FreshEmerald
                                )
                            }
                        }
                    }

                    items(
                        items = itemsInCategory,
                        key = { it.id }
                    ) { item ->
                        GroceryItemRow(
                            item = item,
                            onToggleCart = { viewModel.toggleGroceryItem(item) },
                            onPriceChange = { newPrice -> viewModel.updateGroceryPrice(item, newPrice) },
                            onDelete = { viewModel.deleteGroceryItem(item) }
                        )
                    }
                }
            }
        }

        // Completed Stamp Overlay
        if (showCompletedStamp) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f))
                    .clickable { showCompletedStamp = false },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(FreshEmerald)
                            .padding(horizontal = 24.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "✓ FEIRA CONCLUÍDA!",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Histórico salvo com sucesso! Carregando a lista do Mês ${profile.currentMonth}...",
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Add Custom Item Dialog
        if (showAddDialog) {
            AddGroceryItemDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { cat, name, price ->
                    viewModel.addGroceryItem(cat, name, price)
                    showAddDialog = false
                }
            )
        }

        // Complete Feira Confirmation Dialog
        if (showCompleteDialog) {
            AlertDialog(
                onDismissRequest = { showCompleteDialog = false },
                title = { Text("Concluir Feira do Mês ${profile.currentMonth}?") },
                text = { Text("Esta ação salva o total de R$ %.2f e a lista no histórico, e carrega automaticamente a feira do mês seguinte!".format(totalSpentInCart)) },
                confirmButton = {
                    Button(
                        onClick = {
                            showCompleteDialog = false
                            viewModel.completeGroceryMonth(totalCartItems, totalSpentInCart)
                            showCompletedStamp = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FreshEmerald)
                    ) {
                        Text("Confirmar", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { showCompleteDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
fun GroceryItemRow(
    item: GroceryItemEntity,
    onToggleCart: () -> Unit,
    onPriceChange: (Double) -> Unit,
    onDelete: () -> Unit
) {
    var priceText by remember(item.id) { mutableStateOf(if (item.price > 0) "%.2f".format(item.price) else "") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleCart() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isInCart) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Checkbox(
                    checked = item.isInCart,
                    onCheckedChange = { onToggleCart() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = FreshEmerald,
                        checkmarkColor = Color.Black
                    )
                )

                Text(
                    text = item.name,
                    fontSize = 14.sp,
                    fontWeight = if (item.isInCart) FontWeight.Normal else FontWeight.Medium,
                    textDecoration = if (item.isInCart) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (item.isInCart) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface
                )
            }

            // Price input box
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("R$", fontSize = 12.sp, color = FreshEmerald, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { input ->
                        priceText = input
                        val parsed = input.replace(",", ".").toDoubleOrNull() ?: 0.0
                        onPriceChange(parsed)
                    },
                    modifier = Modifier
                        .width(80.dp)
                        .height(48.dp),
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    placeholder = { Text("0.00", fontSize = 11.sp) }
                )

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Remover",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddGroceryItemDialog(
    onDismiss: () -> Unit,
    onConfirm: (category: String, name: String, price: Double) -> Unit
) {
    val categories = listOf(
        "1. Hortifruti & Produtos Frescos",
        "2. Mercearia & Grãos",
        "3. Carnes & Proteínas",
        "4. Temperos & Laticínios Magros",
        "5. Frios e Congelados"
    )

    var selectedCategory by remember { mutableStateOf(categories[0]) }
    var name by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar Item à Feira") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Corredor / Categoria:", fontSize = 12.sp)

                categories.forEach { cat ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedCategory = cat }
                    ) {
                        RadioButton(
                            selected = (selectedCategory == cat),
                            onClick = { selectedCategory = cat }
                        )
                        Text(cat, fontSize = 12.sp)
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do item (ex: Peito de Perus)") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Preço estimado R$") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val parsedPrice = priceText.replace(",", ".").toDoubleOrNull() ?: 0.0
                        onConfirm(selectedCategory, name, parsedPrice)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = FreshEmerald)
            ) {
                Text("Salvar", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
