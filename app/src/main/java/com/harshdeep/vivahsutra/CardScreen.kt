package com.harshdeep.vivahsutra

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import coil.compose.AsyncImage

data class WeddingCard(
    val id: String,
    val title: String,
    val imageUrl: String,
    val canvaUrl: String,
    val category: String,
    val likes: Int,
    val isPremium: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val trendingCards = remember {
        listOf(
            WeddingCard(
                id = "1",
                title = "Pink Watercolor Wedding Invitation Card Portrait",
                imageUrl = "https://marketplace.canva.com/EAGcC_kyXLo/1/0/568w/canva-4epqSIjcFJY.jpg",
                canvaUrl = "https://www.canva.com/design/DAGyrgFfoBg/hcbNcmyx5Gpy-y78LMDgig/edit",
                category = "Invitations",
                likes = 1200,
                isPremium = false
            ),
            WeddingCard(
                id = "2",
                title = "Colorful Creative Watercolor Floral Free Wedding Invitation Card",
                imageUrl = "https://marketplace.canva.com/EAFQ81co-GI/1/0/600w/canva-D6BTtk0quZM.jpg",
                canvaUrl = "https://www.canva.com/design/DAGyr_S_zLY/Wzf_T6Va5LGtu2UooevzuQ/edit",
                category = "Save the Date",
                likes = 980,
                isPremium = false
            ),
            WeddingCard(
                id = "3",
                title = "Pink Simple Wedding Invitation Card",
                imageUrl = "https://marketplace.canva.com/EAGIVDhpe1s/1/0/571w/canva-ZKO1Fj4lPqM.jpg",
                canvaUrl = "https://www.canva.com/design/DAGyr5vkBAQ/IYqLaUuGNLSM9mpHhIkpNA/edit",
                category = "Invitation Cards",
                likes = 750,
                isPremium = true
            ),
            WeddingCard(
                id = "4",
                title = "Brown and Green Watercolour Wedding Card",
                imageUrl = "https://marketplace.canva.com/EAFxIITHPoE/1/0/568w/canva-g-iRANOAFKY.jpg",
                canvaUrl = "https://www.canva.com/design/DAGyr0wnd8c/pZel-PIZd9Vnm1zGtsJ9Aw/edit",
                category = "Save the date",
                likes = 620,
                isPremium = false
            ),
            WeddingCard(
                id = "5",
                title = "Purple Simple Wedding Invitation Card",
                imageUrl = "https://marketplace.canva.com/EAGVOqk5mHg/1/0/568w/canva-bhQdPi42m8k.jpg",
                canvaUrl = "https://www.canva.com/design/DAGyr41FR-U/ZaRh0rLZ7_25HrevQOSesw/edit",
                category = "Save the date",
                likes = 810,
                isPremium = true
            ),
            WeddingCard(
                id = "6",
                title = "Beige Simple Elegant Wedding Invitation Card",
                imageUrl = "https://marketplace.canva.com/EAF3aV16xQY/1/0/533w/canva-7bZ4b9iOBuQ.jpg",
                canvaUrl = "https://www.canva.com/design/DAGyrwSmC7Y/RR4iZvYjYhJVDSL16_wTxA/edit",
                category = "Invite You",
                likes = 490,
                isPremium = false
            )
        )
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Background Image
        Image(
            painter = painterResource(id = R.drawable.app_bg3), // <-- put your drawable image here
            contentDescription = "Background",
            modifier = Modifier.fillMaxSize()
                .alpha(0.75f),
            contentScale = ContentScale.Crop
        )

        // Overlay content
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Modern Header Design
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.9f))
                    .padding(20.dp)
            ) {
                Column {
                    Spacer(modifier = Modifier.height(30.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Accent bar
                        Box(
                            modifier = Modifier
                                .size(width = 4.dp, height = 24.dp)
                                .background(
                                    Color(0xFF6A1B9A),
                                    RoundedCornerShape(2.dp)
                                )
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "Trending Cards",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1A1A)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Discover beautiful wedding designs for your wedding.",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 14.sp,
                        color = Color(0xFF666666),
                        modifier = Modifier.padding(start = 20.dp)
                    )
                }
            }

            // Cards Grid - 2 cards per row
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(trendingCards) { card ->
                    WeddingCardItem(
                        card = card,
                        onCardClick = { selectedCard ->
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(selectedCard.canvaUrl))
                            context.startActivity(intent)
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.fillMaxWidth())
                    Text(
                        text = "Coming Soon...",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Light,
                        color = Color(0xFF696666),

                    )
                }
            }

        }
    }
}


@Composable
fun WeddingCardItem(
    card: WeddingCard,
    onCardClick: (WeddingCard) -> Unit
) {
    var isFavorited by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .border(
                width = 1.dp,
                color = Color(0xFFE0E0E0),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onCardClick(card) },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, colorResource(id = R.color.input_unfocused))
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column {
                // Card Image
                AsyncImage(
                    model = card.imageUrl,
                    contentDescription = card.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(android.R.drawable.ic_menu_gallery),
                    error = painterResource(android.R.drawable.ic_menu_report_image)
                )

                // Card Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    // Category chip
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFF3E5F5)
                    ) {
                        Text(
                            text = card.category,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF6A1B9A),
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Title
                    Text(
                        text = card.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = Color(0xFF2E2E2E),
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Bottom row with likes and actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${card.likes} likes",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF999999)
                        )

                        Row {
                            IconButton(
                                onClick = { isFavorited = !isFavorited },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Default.Favorite,
                                    contentDescription = "Favorite",
                                    tint = if (isFavorited) Color(0xFFE91E63) else Color(0xFFCCCCCC),
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            IconButton(
                                onClick = { /* Handle share */ },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Default.Share,
                                    contentDescription = "Share",
                                    tint = Color(0xFF6A1B9A),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Premium Badge
            if (card.isPremium) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFFF6F00)
                ) {
                    Text(
                        text = "PRO",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

