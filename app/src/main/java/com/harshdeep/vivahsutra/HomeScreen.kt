package com.harshdeep.vivahsutra

import android.annotation.SuppressLint
import android.content.ContentValues.TAG
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale


// ----------------- Helpers -----------------

@SuppressLint("DefaultLocale")
private fun formatCurrency(value: Double): String {
    return when {
        value >= 1_00_00_000 -> String.format("%.1f Cr", value / 1_00_00_000) // Crores
        value >= 1_00_000 -> String.format("%.1f L", value / 1_00_000)        // Lakhs
        else -> "₹${value.toInt()}"                                           // Less than 1 Lakh
    }
}

fun parseNumberToDouble(value: Any?): Double {
    return when (value) {
        is String -> value.toDoubleOrNull() ?: 0.0
        is Number -> value.toDouble()
        else -> 0.0
    }
}

@Composable
private fun SimpleProgressBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    trackColor: Color = Color(0xFFE5E7EB),
    progressColor: Color = Color(0xFF6366F1)
) {
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(6.dp))
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .clip(RoundedCornerShape(6.dp))
                .background(progressColor)
        )
    }
}

// ----------------- Home Screen -----------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: UserViewModel,
    onVenueClicked: () -> Unit,
    onChecklistClicked: () -> Unit,
    onBudgetClicked: () -> Unit,
    onInviteClicked: () -> Unit
) {
    val state by viewModel.userProfileState.collectAsState()
    val userData = state.userData

    val brideName = userData?.brideName ?: "Bride"
    val groomName = userData?.groomName ?: "Groom"
    val weddingDate = userData?.weddingDate ?: ""

    val budgetValue = parseNumberToDouble(userData?.budget)
    val spentValue = 0.00
    val budgetProgress = if (budgetValue > 0.0) (spentValue / budgetValue).toFloat() else 0f

    // --- Days Left Calculation ---
    fun calculateDaysLeft(weddingDateString: String?): Int {
        if (weddingDateString.isNullOrEmpty()) {
            return 0
        }

        return try {
            val formatter = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH)
            val weddingDate = LocalDate.parse(weddingDateString, formatter)
            val today = LocalDate.now()
            ChronoUnit.DAYS.between(today, weddingDate).toInt()
        } catch (e: Exception) {
            Log.e(TAG, "Error message", e);
            0
        }
    }

    val daysLeft = calculateDaysLeft(weddingDate)

    val totalItems = userData?.totalTasks ?: 0
    val completedItems = userData?.completedTasks ?: 0
    val progress = if (totalItems > 0) completedItems.toFloat() / totalItems else 0f



    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.app_bg2),
            contentDescription = "Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize().alpha(0.9f)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.card_bg2),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Spacer(modifier = Modifier.height(30.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = brideName,
                                        fontSize = 38.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily(Font(R.font.greatvibes_regular)),
                                        color = colorResource(id = R.color.accent),
                                        textAlign = TextAlign.Center
                                    )

                                    // Lottie animation
                                    val composition by rememberLottieComposition(
                                        LottieCompositionSpec.RawRes(R.raw.heat_ani2))
                                    val progress by animateLottieCompositionAsState(
                                        composition = composition,
                                        iterations = LottieConstants.IterateForever
                                    )

                                    LottieAnimation(
                                        composition = composition,
                                        progress = { progress },
                                        modifier = Modifier.size(80.dp)
                                    )

                                    Text(
                                        text = groomName,
                                        fontSize = 38.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily(Font(R.font.greatvibes_regular)),
                                        color = colorResource(id = R.color.accent),
                                        textAlign = TextAlign.Center
                                    )
                                }

                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colorResource(id = R.color.white).copy(alpha = 0.15f)
                        ) {

                            val countdownText = when {
                                daysLeft == 0 -> "Today is the Day 🎉"
                                daysLeft < 0 -> "Wedding Completed 💍"
                                else -> "$daysLeft Days to Go"
                            }

                            Text(
                                text = weddingDate,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = colorResource(id = R.color.input_unfocused),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                VenueCard(
                    title = "Select Your Dream Venue",
                    subtitle = "Find the perfect location",
                    imageRes = R.drawable.venue_1,
                    onVenueClicked = onVenueClicked
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Planning Essentials",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.primary_dark),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                RectangleCard(
                    title = "Wedding Checklist",
                    subtitle = "Keep track of all your tasks",
                    completedTasks = completedItems,
                    totalTasks = totalItems,
                    progress = progress,
                    illustrationRes = R.drawable.checklist_logo,
                    onChecklistClicked = onChecklistClicked
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SquareCard(
                        title = "Budget",
                        subtitle = "Track your expenses",
                        primaryValue = formatCurrency(spentValue),
                        secondaryValue = formatCurrency(budgetValue),
                        progress = budgetProgress,
                        backgroundColor = Color(0xFFE8F5E8),
                        accentColor = Color(0xFF4CAF50),
                        illustrationRes = R.drawable.budget_logo,
                        modifier = Modifier.weight(1f),
                        onSquareCardClicked = onBudgetClicked
                    )

                    SquareCard(
                        title = "Invite",
                        subtitle = "Guests invited",
                        primaryValue = "56",
                        secondaryValue = "200",
                        progress = 156 / 200f,
                        backgroundColor = Color(0xFFFFF3E0),
                        accentColor = Color(0xFFFF9800),
                        illustrationRes = R.drawable.invite_logo,
                        modifier = Modifier.weight(1f),
                        onSquareCardClicked = onInviteClicked
                    )
                }
            }
        }
    }
}

// ---------------- COMPONENTS ----------------
@Composable
fun VenueCard(
    title: String,
    subtitle: String,
    imageRes: Int,
    onVenueClicked: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clickable { onVenueClicked() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Column {
            // --- Image Section ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.25f))
                            )
                        )
                )
            }

            // --- Text and Button Section ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(subtitle, fontSize = 14.sp, color = colorResource(id = R.color.text_secondary))
                }

                IconButton(
                    onClick = { onVenueClicked() },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = "Open Venue Page",
                        tint = colorResource(id = R.color.input_unfocused)
                    )
                }
            }
        }
    }
}

@Composable
fun RectangleCard(
    title: String,
    subtitle: String,
    completedTasks: Int,
    totalTasks: Int,
    progress: Float,
    illustrationRes: Int,
    onChecklistClicked: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChecklistClicked() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = illustrationRes),
                contentDescription = title,
                modifier = Modifier.size(80.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, fontSize = 12.sp, color = colorResource(id = R.color.text_secondary))
                Spacer(modifier = Modifier.height(10.dp))
                SimpleProgressBar(
                    fraction = progress.coerceIn(0f, 1f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${completedTasks}/${totalTasks} completed",
                    fontSize = 12.sp,
                    color = colorResource(id = R.color.text_secondary)
                )
            }
        }
    }
}

@Composable
fun SquareCard(
    title: String,
    subtitle: String,
    primaryValue: String,
    secondaryValue: String? = null,
    progress: Float,
    backgroundColor: Color,
    accentColor: Color,
    illustrationRes: Int,
    modifier: Modifier = Modifier,
    onSquareCardClicked: () -> Unit = {}
) {
    Card(
        modifier = modifier.height(180.dp)
            .clickable{ onSquareCardClicked() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {

            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colorResource(id = R.color.primary_dark),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            )

            // Values (top-right)
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                if (!secondaryValue.isNullOrEmpty()) {
                    Text(
                        text = "$primaryValue/$secondaryValue",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                } else {
                    Text(
                        text = primaryValue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }

            // Subtitle and progress
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 12.dp, end = 12.dp, bottom = 48.dp)
            ) {
                Text(subtitle, fontSize = 12.sp, color = colorResource(id = R.color.text_secondary))
                Spacer(modifier = Modifier.height(8.dp))
                SimpleProgressBar(
                    fraction = progress.coerceIn(0f, 1f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    progressColor = accentColor,
                    trackColor = backgroundColor
                )
            }

            // Illustration (bottom center)
            Image(
                painter = painterResource(id = illustrationRes),
                contentDescription = title,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(100.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}
