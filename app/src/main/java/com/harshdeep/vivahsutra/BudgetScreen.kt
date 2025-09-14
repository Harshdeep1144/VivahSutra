package com.harshdeep.vivahsutra

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.*

data class BudgetCategory(
    val id: String,
    val name: String,
    val budgeted: Double,
    val spent: Double,
    val icon: ImageVector,
    val colorResId: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(viewModel: UserViewModel) {
    val state by viewModel.userProfileState.collectAsState()
    val userData = state.userData

    val totalBudget = parseNumberToDouble(userData?.budget)

    // Sample categories
    val budgetCategories = remember {
        listOf(
            BudgetCategory("venue", "Venue", totalBudget * 0.4, totalBudget * 0.35, Icons.Default.LocationOn, R.color.category_venue),
            BudgetCategory("catering", "Catering", totalBudget * 0.25, totalBudget * 0.2, Icons.Default.Restaurant, R.color.category_catering),
            BudgetCategory("photography", "Photography", totalBudget * 0.1, totalBudget * 0.08, Icons.Default.CameraAlt, R.color.category_photography),
            BudgetCategory("decoration", "Decoration", totalBudget * 0.15, totalBudget * 0.12, Icons.Default.Palette, R.color.category_decoration),
            BudgetCategory("music", "Music & DJ", totalBudget * 0.05, totalBudget * 0.03, Icons.Default.MusicNote, R.color.category_music),
            BudgetCategory("other", "Others", totalBudget * 0.05, totalBudget * 0.04, Icons.Default.MoreHoriz, R.color.category_other)
        )
    }

    val totalSpent = budgetCategories.sumOf { it.spent }
    val totalBudgetProgress = if (totalBudget > 0.0) (totalSpent / totalBudget).toFloat() else 0f

    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    Box(modifier = Modifier.fillMaxSize()) {
        // Background Image
        Image(
            painter = painterResource(id = R.drawable.app_bg4),
            contentDescription = "Background",
            modifier = Modifier.fillMaxSize().alpha(0.7f),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp)
        ) {
            Spacer(modifier = Modifier.height(18.dp))

            // Header Card
            Card(
                modifier = Modifier.fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(3.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box {
                    Image(
                        painter = painterResource(id = R.drawable.card_bg5),
                        contentDescription = "Profile Card Background",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .alpha(0.75f),
                        contentScale = ContentScale.Crop
                    )
                    Column(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Wedding Budget",
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.category_head),
                            fontSize = 24.sp,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Progress Circle
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(120.dp)
                                .background(
                                    color = colorResource(R.color.primary_dark).copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(100.dp)
                                )
                                .padding(20.dp)
                        ){
                            CircularProgressIndicator(
                                progress = { totalBudgetProgress },
                                modifier = Modifier.size(120.dp),
                                color = when {
                                    totalBudgetProgress > 0.9f -> Color(0xFFFF5252)
                                    totalBudgetProgress > 0.7f -> Color(0xFFFF9800)
                                    else -> Color(0xFF4CAF50)
                                },
                                strokeWidth = 5.dp,
                                trackColor = ProgressIndicatorDefaults.circularIndeterminateTrackColor,
                                strokeCap = ProgressIndicatorDefaults.CircularDeterminateStrokeCap,
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${(totalBudgetProgress * 100).toInt()}%",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colorResource(R.color.accent),
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = "Used",
                                    color = colorResource(R.color.white),
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "Total Budget", color = Color.LightGray)
                                Text(
                                    text = currencyFormatter.format(totalBudget),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "Remaining", color = Color.LightGray)
                                Text(
                                    text = currencyFormatter.format(totalBudget - totalSpent),
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF65D768)
                                )
                            }
                        }
                    }
                }
            }

            // Budget Breakdown List
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "Budget Breakdown",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorResource(R.color.button_text_disabled),
                        modifier = Modifier.padding(vertical = 8.dp)

                    )
                }

                items(budgetCategories) { category ->
                    BudgetCategoryCard(category = category, currencyFormatter = currencyFormatter)
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}

@Composable
private fun BudgetCategoryCard(
    category: BudgetCategory,
    currencyFormatter: NumberFormat
) {
    val progress = if (category.budgeted > 0) (category.spent / category.budgeted).toFloat() else 0f
    val isOverBudget = category.spent > category.budgeted
    val categoryColor = colorResource(category.colorResId)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = colorResource(R.color.input_unfocused),
                shape = RoundedCornerShape(8.dp)
            ),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.button_text_disabled))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(categoryColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = category.name,
                        tint = categoryColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = category.name, fontWeight = FontWeight.Medium)
                    Text(
                        text = "${currencyFormatter.format(category.spent)} / ${currencyFormatter.format(category.budgeted)}",
                        color = Color.Gray
                    )
                }

                if (isOverBudget) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Over budget",
                        tint = Color(0xFFFF5252),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = minOf(progress, 1.0f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (isOverBudget) Color(0xFFFF5252) else categoryColor,
                trackColor = categoryColor.copy(alpha = 0.2f)
            )

            if (isOverBudget) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Over budget by ${currencyFormatter.format(category.spent - category.budgeted)}",
                    color = Color(0xFFFF5252),
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// Utility
private fun parseNumberToDouble(value: String?): Double {
    return value?.toDoubleOrNull() ?: 0.0
}
