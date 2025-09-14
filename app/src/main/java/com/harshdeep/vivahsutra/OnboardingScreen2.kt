package com.harshdeep.vivahsutra

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.*
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen2(
    viewModel: UserViewModel, // <-- Accept the ViewModel
    onNextClicked: () -> Unit,
    onSkipClicked: () -> Unit
) {
    var budget by remember { mutableFloatStateOf(100_000f) }
    var budgetText by remember { mutableStateOf("100000") }
    val scrollState = rememberScrollState()
    val sliderRange = 100_000f..10_000_000f
    val context = LocalContext.current

    // Sync text with slider
    LaunchedEffect(budget) {
        budgetText = budget.roundToInt().toString()
    }

    Scaffold(containerColor = colorResource(id = R.color.bg_primary)) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {

            // Background image with opacity
            Image(
                painter = painterResource(id = R.drawable.bg_image1),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.9f)
            )

            // Skip button
            TextButton(
                onClick = {
                    onSkipClicked()
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding() // Ensures it's below the status bar
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Skip",
                    color = colorResource(id = R.color.accent),
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(paddingValues)
                    .padding(top = 60.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BudgetCard(
                    budget = budget,
                    budgetText = budgetText,
                    onBudgetChange = { newBudget ->
                        budget = newBudget
                    },
                    onTextChange = { newText ->
                        if (newText.all { it.isDigit() }) {
                            budgetText = newText
                            val newFloat = newText.toFloatOrNull()
                            if (newFloat != null && newFloat in sliderRange) {
                                budget = newFloat
                            }
                        }
                    },
                    sliderRange = sliderRange
                )

                BottomSection(
                    progress = 1.0f,
                    onButtonClicked = {
                        // 1. Update the ViewModel with the final budget
                        viewModel.updateOnboardingBudget(budget)

                        // 2. Save all collected data from the ViewModel to Firebase
                        viewModel.saveOnboardingData { success ->
                            if (success) {
                                // 3. If save is successful, navigate to the next screen
                                onNextClicked()
                            } else {
                                // 4. Optionally show a Toast message on failure
                                Toast.makeText(context, "Failed to save data.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun BudgetCard(
    budget: Float,
    budgetText: String,
    onBudgetChange: (Float) -> Unit,
    onTextChange: (String) -> Unit,
    sliderRange: ClosedFloatingPointRange<Float>
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.75f)
        ),
        border = BorderStroke(1.dp, colorResource(id = R.color.input_unfocused))
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Choose Your Budget",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.SansSerif,
                color = colorResource(id = R.color.heading),
                textAlign = TextAlign.Center
            )

            Text(
                text = "Set an approximate budget for your wedding expenses. This will help us tailor suggestions.",
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = FontFamily.SansSerif,
                color = colorResource(id = R.color.text_secondary),
                textAlign = TextAlign.Start,
                modifier = Modifier.padding(top = 8.dp, bottom = 28.dp)
            )

            OutlinedTextField(
                value = budgetText,
                onValueChange = onTextChange,
                label = { Text("Enter budget") },
                leadingIcon = {
                    Text(
                        text = "₹",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(id = R.color.accent),
                        modifier = Modifier.padding(start = 12.dp)
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.SansSerif,
                    color = colorResource(id = R.color.text_primary)
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorResource(id = R.color.input_focused),
                    focusedLabelColor = colorResource(id = R.color.input_focused),
                    cursorColor = colorResource(id = R.color.cursor_color),
                    unfocusedBorderColor = colorResource(id = R.color.input_unfocused)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(32.dp))

            Text(
                text = formatBudget(budget),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colorResource(id = R.color.accent)
            )

            Slider(
                value = budget,
                onValueChange = onBudgetChange,
                valueRange = sliderRange,
                steps = 98,
                modifier = Modifier.padding(horizontal = 8.dp),
                colors = SliderDefaults.colors(
                    thumbColor = colorResource(id = R.color.accent),
                    activeTrackColor = colorResource(id = R.color.accent),
                    inactiveTrackColor = colorResource(id = R.color.card_border)
                )
            )

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("₹1 Lakh", fontSize = 12.sp, color = colorResource(id = R.color.text_secondary))
                Text("₹1 Cr", fontSize = 12.sp, color = colorResource(id = R.color.text_secondary))
            }
        }
    }
}

@Composable
fun BottomSection(
    progress: Float,
    onButtonClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = {
                onButtonClicked()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.button_primary)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Start Planning",
                color = colorResource(id = R.color.white),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,

                )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Step 2 of 2", color = colorResource(id = R.color.text_secondary))
            Spacer(modifier = Modifier.width(12.dp))
            LinearProgressIndicator(
                progress = {
                    progress
                },
                modifier = Modifier.width(100.dp),
                color = colorResource(id = R.color.accent),
                trackColor = colorResource(id = R.color.card_border),
                strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
            )
        }
    }
}

private fun formatBudget(value: Float): String {
    val amount = value.toDouble()
    return when {
        amount >= 10_000_000 -> "₹ 1 Cr"
        amount >= 100_000 -> {
            val lakhs = amount / 100_000.0
            if (lakhs % 1 == 0.0) "₹ %.0f Lakhs".format(Locale.ENGLISH, lakhs)
            else "₹ %.1f Lakhs".format(Locale.ENGLISH, lakhs)
        }
        else -> {
            val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
            formatter.maximumFractionDigits = 0
            formatter.format(amount)
        }
    }
}


@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun Screen2Preview() {
     OnboardingScreen2(viewModel = UserViewModel(), onNextClicked = {}, onSkipClicked = {})
}
