package com.harshdeep.vivahsutra

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.time.LocalDate
import java.time.Month
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen1(
    viewModel: UserViewModel, // <-- Accept the ViewModel
    onContinueClicked: () -> Unit
) {
    // Collect the state from the ViewModel instead of using local state
    val onboardingState by viewModel.onboardingState.collectAsState()

    // Local state is only needed for UI logic like showing the date picker
    var showDatePicker by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    // The form is valid if the data in the ViewModel is not blank
    val isFormValid = onboardingState.brideName.isNotBlank() &&
            onboardingState.groomName.isNotBlank() &&
            onboardingState.weddingDate.isNotBlank()

    Scaffold(containerColor = colorResource(id = R.color.bg_primary)) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {

            // Background Image
            Image(
                painter = painterResource(id = R.drawable.bg_image1),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.9f),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(paddingValues)
                    .statusBarsPadding()
            ) {
                // Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        shape = RoundedCornerShape(50.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = colorResource(id = R.color.accent).copy(alpha = 0.1f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            modifier = Modifier
                                .size(64.dp)
                                .padding(16.dp),
                            tint = colorResource(id = R.color.accent)
                        )
                    }
                    Text(
                        text = "Vivah Sutra",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = colorResource(id = R.color.text_primary),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                    Text(
                        text = "Professional Wedding Planning",
                        fontSize = 14.sp,
                        fontFamily = FontFamily.SansSerif,
                        color = colorResource(id = R.color.text_secondary),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // Main Content Card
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
                            text = "Getting Started",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.SansSerif,
                            color = colorResource(id = R.color.heading)
                        )
                        Text(
                            text = "Please provide the essential details to begin your wedding planning journey",
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp, bottom = 28.dp),
                            color = colorResource(id = R.color.text_secondary)
                        )

                        // --- Input Fields ---
                        OutlinedTextField(
                            value = onboardingState.brideName, // <-- Use state from ViewModel
                            onValueChange = { viewModel.updateOnboardingBride(it) }, // <-- Update ViewModel
                            label = { Text("Bride's Full Name") },
                            leadingIcon = { Icon(Icons.Outlined.Person, null, tint = colorResource(id = R.color.accent)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.SansSerif, color = colorResource(id = R.color.text_primary)),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colorResource(id = R.color.input_focused),
                                focusedLabelColor = colorResource(id = R.color.input_focused),
                                cursorColor = colorResource(id = R.color.cursor_color),
                                unfocusedBorderColor = colorResource(id = R.color.input_unfocused)
                            )
                        )

                        // --- Divider with Heart ---
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            Divider(modifier = Modifier.width(32.dp), color = colorResource(id = R.color.accent).copy(alpha = 0.4f))
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = colorResource(id = R.color.romantic_blush)),
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(32.dp).padding(8.dp), tint = colorResource(id = R.color.accent))
                            }
                            Divider(modifier = Modifier.width(32.dp), color = colorResource(id = R.color.accent).copy(alpha = 0.4f))
                        }

                        OutlinedTextField(
                            value = onboardingState.groomName, // <-- Use state from ViewModel
                            onValueChange = { viewModel.updateOnboardingGroom(it) }, // <-- Update ViewModel
                            label = { Text("Groom's Full Name") },
                            leadingIcon = { Icon(Icons.Outlined.Person, null, tint = colorResource(id = R.color.accent)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.SansSerif, color = colorResource(id = R.color.text_primary)),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colorResource(id = R.color.input_focused),
                                focusedLabelColor = colorResource(id = R.color.input_focused),
                                cursorColor = colorResource(id = R.color.cursor_color),
                                unfocusedBorderColor = colorResource(id = R.color.input_unfocused)
                            )
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = onboardingState.weddingDate,
                            onValueChange = {},
                            label = { Text("Wedding Date") },
                            placeholder = { Text("Select your special day") },
                            leadingIcon = { Icon(Icons.Filled.DateRange, null, tint = colorResource(id = R.color.accent)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = { showDatePicker = true }),
                            readOnly = true,
                            enabled = false, // Set to false to ensure clickable works consistently
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = colorResource(id = R.color.text_primary),
                                disabledBorderColor = colorResource(id = R.color.input_unfocused),
                                disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                disabledLeadingIconColor = colorResource(id = R.color.accent),
                            )
                        )
                    }
                }

                Spacer(Modifier.weight(1f)) // Pushes button to the bottom

                // Bottom Continue Button
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                ) {
                    Button(
                        onClick = { onContinueClicked() },
                        enabled = isFormValid, // --- Use the validation state ---
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(id = R.color.button_primary),
                            contentColor = colorResource(id = R.color.button_text),
                            disabledContainerColor = colorResource(id = R.color.button_primary_disabled),
                            disabledContentColor = colorResource(id = R.color.button_text_disabled)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isFormValid) "Continue" else "Please complete all fields",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Step 1 of 2", color = colorResource(id = R.color.text_secondary))
                        Spacer(modifier = Modifier.width(12.dp))
                        LinearProgressIndicator(
                            progress = { 0.5f },
                            modifier = Modifier.width(80.dp),
                            color = colorResource(id = R.color.accent),
                            trackColor = colorResource(id = R.color.card_border)
                        )
                    }
                }
            }

            // --- Custom Date Picker Dialog ---
            if (showDatePicker) {
                CustomDatePickerDialog(
                    initialDate = LocalDate.now(),
                    onDismiss = { showDatePicker = false },
                    onDateSelected = { date ->
                        viewModel.updateOnboardingDate(date) // <-- Update ViewModel
                        showDatePicker = false
                    }
                )
            }
        }
    }
}


@Composable
fun CustomDatePickerDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    val currentYear = LocalDate.now().year
    val years = (currentYear..currentYear + 5).toList()
    val months = Month.entries
    val days = (1..31).toList()

    var selectedYear by remember { mutableStateOf(initialDate.year) }
    var selectedMonth by remember { mutableStateOf(initialDate.month) }
    var selectedDay by remember { mutableStateOf(initialDate.dayOfMonth) }

    val yearListState = rememberLazyListState(initialFirstVisibleItemIndex = years.indexOf(selectedYear).coerceAtLeast(0))
    val monthListState = rememberLazyListState(initialFirstVisibleItemIndex = months.indexOf(selectedMonth).coerceAtLeast(0))
    val dayListState = rememberLazyListState(initialFirstVisibleItemIndex = days.indexOf(selectedDay).coerceAtLeast(0))

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = colorResource(id = R.color.bg_card)),
            border = BorderStroke(1.dp, colorResource(id = R.color.card_border))
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Select Wedding Date",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif,
                    color = colorResource(id = R.color.heading),
                    modifier = Modifier
                        .padding(bottom = 24.dp)
                        .align(Alignment.CenterHorizontally)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Day Picker
                    PickerColumn(
                        items = days.map { it.toString() },
                        state = dayListState,
                        onItemSelected = { index -> selectedDay = days[index] },
                        modifier = Modifier.weight(1f)
                    )
                    // Month Picker
                    PickerColumn(
                        items = months.map { it.getDisplayName(JavaTextStyle.SHORT, Locale.getDefault()) },
                        state = monthListState,
                        onItemSelected = { index -> selectedMonth = months[index] },
                        modifier = Modifier.weight(1f)
                    )
                    // Year Picker
                    PickerColumn(
                        items = years.map { it.toString() },
                        state = yearListState,
                        onItemSelected = { index -> selectedYear = years[index] },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = colorResource(id = R.color.text_secondary))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            try {
                                val date = LocalDate.of(selectedYear, selectedMonth, selectedDay)
                                onDateSelected(date)
                            } catch (e: Exception) {
                                // Handle invalid date selection, e.g., Feb 30.
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(id = R.color.button_primary)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Select", color = colorResource(id = R.color.white))
                    }
                }
            }
        }
    }
}

@Composable
fun PickerColumn(
    items: List<String>,
    state: LazyListState,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val itemHeight = 36.dp
    val padding = (160.dp - itemHeight) / 2 // 160.dp is Row height

    // 🔥 Observe the current first visible item and update selection
    LaunchedEffect(state) {
        snapshotFlow { state.firstVisibleItemIndex }
            .collect { index ->
                val centeredIndex = (index + 1).coerceIn(items.indices) // adjust to middle
                onItemSelected(centeredIndex)
            }
    }

    Box(modifier = modifier) {
        // Selection indicator
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(itemHeight)
                .background(
                    colorResource(id = R.color.accent).copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                )
        )

        LazyColumn(
            state = state,
            contentPadding = PaddingValues(vertical = padding),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            items(items.size) { index ->
                Text(
                    text = items[index],
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                )
            }
        }
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun Screen1Preview() {
     OnboardingScreen1(
         viewModel = UserViewModel(),
         onContinueClicked = {}
     )
}
