package com.harshdeep.vivahsutra

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalUriHandler
import com.harshdeep.vivahsutra.ui.theme.VivahSutraTheme
import androidx.core.net.toUri

// Data class to represent a venue
data class Venue(
    val id: Int,
    val name: String,
    val location: String,
    val rating: Double,
    val capacity: Int,
    val price: String,
    val imageUrl: Int,
    val website: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val instagram: String? = null
)

// Updated dummy data with contact information
val dummyVenues = listOf(
    Venue(
        id = 1,
        name = "The Grand Palace",
        location = "Udaipur, Rajasthan",
        rating = 4.9,
        capacity = 500,
        price = "₹15,00,000",
        imageUrl = R.drawable.venue_1,
        website = "https://thegrandpalace.com",
        phone = "+91 9876543210",
        email = "info@thegrandpalace.com",
        instagram = "https://instagram.com/thegrandpalace"
    ),
    Venue(
        id = 2,
        name = "Neemrana Fort-Palace",
        location = "Alwar, Rajasthan",
        rating = 4.8,
        capacity = 200,
        price = "₹12,50,000",
        imageUrl = R.drawable.venue_2,
        website = "https://neemranahotels.com",
        phone = "+91 9876543211",
        email = "reservations@neemranahotels.com"
    ),
    Venue(
        id = 3,
        name = "The Leela Palace",
        location = "New Delhi, Delhi",
        rating = 4.9,
        capacity = 800,
        price = "₹25,00,000",
        imageUrl = R.drawable.venue_3,
        website = "https://theleela.com",
        phone = "+91 9876543212",
        email = "delhi@theleela.com",
        instagram = "https://instagram.com/theleelapalace"
    ),
    Venue(
        id = 4,
        name = "Park Hyatt Resort and Spa",
        location = "Cansaulim, Goa",
        rating = 4.7,
        capacity = 300,
        price = "₹18,00,000",
        imageUrl = R.drawable.venue_4,
        website = "https://hyatt.com/parkhyatt",
        phone = "+91 9876543213",
        email = "goa.parkhyatt@hyatt.com"
    ),
    Venue(
        id = 5,
        name = "Taj Falaknuma Palace",
        location = "Hyderabad, Telangana",
        rating = 5.0,
        capacity = 150,
        price = "₹30,00,000",
        imageUrl = R.drawable.venue_5,
        website = "https://tajhotels.com/falaknuma",
        phone = "+91 9876543214",
        email = "falaknuma.hyderabad@tajhotels.com",
        instagram = "https://instagram.com/tajfalaknuma"
    ),
    Venue(
        id = 6,
        name = "The Oberoi Amarvilas",
        location = "Agra, Uttar Pradesh",
        rating = 4.9,
        capacity = 250,
        price = "₹22,00,000",
        imageUrl = R.drawable.venue_6,
        website = "https://oberoihotels.com/amarvilas",
        phone = "+91 9876543215",
        email = "reservations.amarvilas@oberoihotels.com"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VenueScreen(
    onBackClicked: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    VivahSutraTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            // Background Image
            Image(
                painter = painterResource(id = R.drawable.app_bg2),
                contentDescription = "Background",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )

            // Foreground UI
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Find Your Dream Venue") },
                        navigationIcon = {
                            IconButton(
                                onClick = { onBackClicked() },
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Close Venue",
                                    tint = colorResource(id = R.color.button_primary)
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = colorResource(id = R.color.primary_dark)
                        )
                    )
                },
                containerColor = Color.Transparent
            ) { paddingValues ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 0.dp)
                ) {
                    item {
                        SearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it }
                        )
                    }
                    items(
                        dummyVenues.filter {
                            it.name.contains(searchQuery, ignoreCase = true) ||
                                    it.location.contains(searchQuery, ignoreCase = true)
                        }
                    ) { venue ->
                        VenueListItem(venue = venue)
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBar(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Search by name or location...", color = colorResource(id = R.color.text_secondary) ) },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = "Search Icon")
        },
        textStyle = LocalTextStyle.current.copy(
            color = colorResource(id = R.color.primary_dark)
        ),
        shape = RoundedCornerShape(30.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colorResource(id = R.color.accent_gold),
            unfocusedBorderColor = colorResource(id = R.color.input_unfocused),
            focusedContainerColor = colorResource(id = R.color.bg_card),
            unfocusedContainerColor = colorResource(id = R.color.bg_card)
        )
    )
}

@Composable
fun VenueListItem(venue: Venue) {
    var isBookmarked by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                // Navigate to venue details or open website
                venue.website?.let { website ->
                    uriHandler.openUri(website)
                }
            },
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, colorResource(id = R.color.input_unfocused)),
        colors = CardDefaults.cardColors(containerColor = colorResource(id = R.color.bg_card))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Image(
                    painter = painterResource(id = venue.imageUrl),
                    contentDescription = venue.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { isBookmarked = !isBookmarked },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = Color.White
                    )
                }
            }
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = venue.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(id = R.color.primary_dark),
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = colorResource(id = R.color.accent_gold),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = venue.rating.toString(),
                            fontWeight = FontWeight.Bold,
                            color = colorResource(id = R.color.primary_dark)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = "Location",
                        tint = colorResource(id = R.color.text_secondary),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = venue.location,
                        fontSize = 14.sp,
                        color = colorResource(id = R.color.text_secondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = colorResource(id = R.color.input_unfocused)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Capacity: ${venue.capacity} guests",
                        fontSize = 13.sp,
                        color = colorResource(id = R.color.text_secondary)
                    )
                    Text(
                        text = venue.price,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(id = R.color.accent_rose)
                    )
                }

                // Contact Links Section
                Spacer(modifier = Modifier.height(12.dp))
                ContactLinksSection(venue = venue)
            }
        }
    }
}

@Composable
fun ContactLinksSection(venue: Venue) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Website Link
        venue.website?.let { website ->
            ContactLinkButton(
                icon = Icons.Default.Language,
                contentDescription = "Website",
                onClick = { uriHandler.openUri(website) }
            )
        }

        // Phone Link
        venue.phone?.let { phone ->
            ContactLinkButton(
                icon = Icons.Default.Phone,
                contentDescription = "Call",
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL).apply {
                        data = "tel:$phone".toUri()
                    }
                    context.startActivity(intent)
                }
            )
        }

        // Email Link
        venue.email?.let { email ->
            ContactLinkButton(
                icon = Icons.Default.Email,
                contentDescription = "Email",
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = "mailto:$email".toUri()
                    }
                    context.startActivity(intent)
                }
            )
        }

        // Instagram Link
        venue.instagram?.let { instagram ->
            ContactLinkButton(
                icon = Icons.Default.Camera, // Using Camera icon as Instagram placeholder
                contentDescription = "Instagram",
                onClick = { uriHandler.openUri(instagram) }
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Main Action Button
        OutlinedButton(
            onClick = {
                venue.website?.let { website ->
                    uriHandler.openUri(website)
                }
            },
            modifier = Modifier.height(36.dp),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, colorResource(id = R.color.accent_rose)),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = colorResource(id = R.color.accent_rose)
            )
        ) {
            Text(
                text = "View Details",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun ContactLinkButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(36.dp)
            .background(
                color = colorResource(id = R.color.accent_rose).copy(alpha = 0.1f),
                shape = CircleShape
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = colorResource(id = R.color.accent_rose),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun VenueScreenPrev() {
    VenueScreen(onBackClicked = {})
}