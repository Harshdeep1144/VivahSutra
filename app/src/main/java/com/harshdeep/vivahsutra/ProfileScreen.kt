package com.harshdeep.vivahsutra

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter

@Composable
fun ProfileScreen(
    viewModel: UserViewModel,
    onLogoutClicked: () -> Unit
) {
    val state by viewModel.userProfileState.collectAsState()
    val user = state.currentUser
    val userData = state.userData

    Box(
        modifier = Modifier.fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF340814).copy(alpha = 0.9f),
                        Color(0xFF3A0430).copy(alpha = 0.8f),
                        Color(0xFFA67C8C).copy(alpha = 0.9f)
                    )
                )
            )
    ) {

//        Image(
//            painter = painterResource(id = R.drawable.bg_image1),
//            contentDescription = "App Background",
//            modifier = Modifier.fillMaxSize().alpha(0.7f),
//            contentScale = ContentScale.Crop
//        )

        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF8B0000))
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(40.dp))
                // --- Profile Card with background image ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(6.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box {
                        Image(
                            painter = painterResource(id = R.drawable.card_bg3),
                            contentDescription = "Profile Card Background",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(20.dp)),
                            contentScale = ContentScale.Crop
                        )

                            Spacer(modifier = Modifier.width(50.dp))
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .padding(24.dp)
                                .fillMaxWidth()
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Image(
                                painter = if (user?.photoUrl != null) {
                                    rememberAsyncImagePainter(user.photoUrl)
                                } else {
                                    painterResource(id = R.drawable.default_user)
                                },
                                contentDescription = "Profile Picture",
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(CircleShape)
                                    .shadow(8.dp, CircleShape),
                                contentScale = ContentScale.Crop
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            val displayName = user?.displayName?.takeIf { it.isNotBlank() }
                                ?: if (userData != null && userData.brideName.isNotBlank() && userData.groomName.isNotBlank()) {
                                    "${userData.brideName} 💗 ${userData.groomName}"
                                } else {
                                    "Guest User"
                                }

                            Text(
                                text = displayName,
                                fontSize = 22.sp,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                color = Color.White
                            )

                            Text(
                                text = user?.email ?: "No email provided",
                                fontSize = 14.sp,
                                color = Color.LightGray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // --- Wedding Details Card ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = colorResource(R.color.card_border)),
                    border = BorderStroke(2.dp, colorResource(id = R.color.input_unfocused))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Wedding Details",
                            fontSize = 18.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = Color(0xFF8B0000)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        DetailItem(
                            icon = Icons.Default.Favorite,
                            label = "Bride",
                            value = userData?.brideName
                        )
                        DetailItem(
                            icon = Icons.Default.FavoriteBorder,
                            label = "Groom",
                            value = userData?.groomName
                        )
                        DetailItem(
                            icon = Icons.Default.DateRange,
                            label = "Wedding Date",
                            value = userData?.weddingDate
                        )
                        DetailItem(
                            icon = Icons.Default.AccountBalanceWallet,
                            label = "Budget",
                            value = "₹${userData?.budget ?: "N/A"}"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // --- Logout Button ---
                Button(
                    onClick = onLogoutClicked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF8B0000),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Logout",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Logout",
                        fontSize = 16.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun DetailItem(icon: ImageVector, label: String, value: String?) {
    Row(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color(0xFF8B0000),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = label, fontSize = 13.sp, color = Color.Gray)
            Text(
                text = if (!value.isNullOrEmpty()) value else "Not set",
                fontSize = 15.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                color = Color(0xFF333333)
            )
        }
    }
}
