package com.harshdeep.vivahsutra

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

// ---------------- Data Models ----------------
data class ChecklistItem(
    val id: Int,
    val title: String,
    val isCompleted: Boolean = false,
    val priority: Priority = Priority.MEDIUM
)

data class ChecklistCategory(
    val title: String,
    val icon: ImageVector,
    val items: List<ChecklistItem>,
    val color: Color
)

enum class Priority { HIGH, MEDIUM, LOW }

// ---------------- Main Screen ----------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistScreen(
    viewModel: UserViewModel = viewModel()
) {
    val categories by viewModel.checklistCategories
    val userProfileState by viewModel.userProfileState.collectAsState()
    val userData = userProfileState.userData

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // ---------- Background Image ----------
        Image(
            painter = painterResource(id = R.drawable.card_bg1),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // ---------- Foreground Content ----------
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // ---------- Header ----------
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF6366F1),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Spacer(modifier = Modifier.height(44.dp))
                    Text(
                        text = "Wedding Checklist",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    val totalItems = userData?.totalTasks ?: 0
                    val completedItems = userData?.completedTasks ?: 0
                    val progress = if (totalItems > 0) {
                        completedItems.toFloat() / totalItems
                    } else {
                        0f
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$completedItems of $totalItems completed",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 14.sp
                        )
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.3f)
                    )
                }
            }

            // ---------- Checklist Content ----------
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(categories, key = { it.title }) { category ->
                    ChecklistCategoryCard(
                        category = category,
                        onItemToggle = { itemId ->
                            viewModel.toggleChecklistItem(category.title, itemId)
                        }
                    )
                }
            }
        }
    }
}

// ---------------- Category Card ----------------
@Composable
fun ChecklistCategoryCard(
    category: ChecklistCategory,
    onItemToggle: (Int) -> Unit
) {
    val completedCount = category.items.count { it.isCompleted }
    val totalCount = category.items.size
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.button_text_disabled)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Category Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = null,
                        tint = category.color,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = category.color.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = "$completedCount/$totalCount",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = category.color,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress Bar
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = category.color,
                trackColor = category.color.copy(alpha = 0.2f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Checklist Items
            category.items.forEach { item ->
                ChecklistItemRow(
                    item = item,
                    onToggle = { onItemToggle(item.id) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

// ---------------- Item Row ----------------
@Composable
fun ChecklistItemRow(
    item: ChecklistItem,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.isCompleted,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = Color(0xFF10B981),
                uncheckedColor = Color(0xFF6B7280)
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = item.title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            textDecoration = if (item.isCompleted) TextDecoration.LineThrough else null,
            color = if (item.isCompleted) Color(0xFF6B7280) else Color(0xFF111827)
        )
        val priorityColor = when (item.priority) {
            Priority.HIGH -> Color(0xFFEF4444)
            Priority.MEDIUM -> Color(0xFFF59E0B)
            Priority.LOW -> Color(0xFF10B981)
        }
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(100))
                .background(priorityColor)
        )
    }
}

// ---------------- Default Categories ----------------
fun getWeddingCategories(): List<ChecklistCategory> {
    return listOf(
        ChecklistCategory(
            title = "Venue & Catering",
            icon = Icons.Default.Home,
            color = Color(0xFF8B5CF6),
            items = listOf(
                ChecklistItem(1, "Book wedding venue", priority = Priority.HIGH),
                ChecklistItem(2, "Finalize catering menu", priority = Priority.HIGH),
                ChecklistItem(3, "Arrange tables and seating", priority = Priority.MEDIUM),
                ChecklistItem(4, "Book bar service", priority = Priority.MEDIUM),
                ChecklistItem(5, "Confirm venue decorations", priority = Priority.LOW)
            )
        ),
        ChecklistCategory(
            title = "Photography & Video",
            icon = Icons.Default.CameraAlt,
            color = Color(0xFF06B6D4),
            items = listOf(
                ChecklistItem(6, "Hire wedding photographer", priority = Priority.HIGH),
                ChecklistItem(7, "Book videographer", priority = Priority.HIGH),
                ChecklistItem(8, "Plan photo shoot locations", priority = Priority.MEDIUM),
                ChecklistItem(9, "Create shot list", priority = Priority.MEDIUM)
            )
        ),
        ChecklistCategory(
            title = "Attire & Beauty",
            icon = Icons.Default.Face,
            color = Color(0xFFEC4899),
            items = listOf(
                ChecklistItem(10, "Choose wedding dress/suit", priority = Priority.HIGH),
                ChecklistItem(11, "Book hair and makeup artist", priority = Priority.HIGH),
                ChecklistItem(12, "Buy wedding shoes", priority = Priority.MEDIUM),
                ChecklistItem(13, "Select jewelry and accessories", priority = Priority.MEDIUM),
                ChecklistItem(14, "Schedule final fittings", priority = Priority.LOW)
            )
        ),
        ChecklistCategory(
            title = "Invitations & Guests",
            icon = Icons.Default.Mail,
            color = Color(0xFF10B981),
            items = listOf(
                ChecklistItem(15, "Finalize guest list", priority = Priority.HIGH),
                ChecklistItem(16, "Send wedding invitations", priority = Priority.HIGH),
                ChecklistItem(17, "Track RSVP responses", priority = Priority.MEDIUM),
                ChecklistItem(18, "Plan seating arrangements", priority = Priority.MEDIUM)
            )
        ),
        ChecklistCategory(
            title = "Music & Entertainment",
            icon = Icons.Default.MusicNote,
            color = Color(0xFFF59E0B),
            items = listOf(
                ChecklistItem(19, "Book DJ or band", priority = Priority.HIGH),
                ChecklistItem(20, "Create playlist for ceremony", priority = Priority.MEDIUM),
                ChecklistItem(21, "Plan reception entertainment", priority = Priority.MEDIUM),
                ChecklistItem(22, "Arrange sound system", priority = Priority.LOW)
            )
        ),
        ChecklistCategory(
            title = "Flowers & Decoration",
            icon = Icons.Default.LocalFlorist,
            color = Color(0xFFEF4444),
            items = listOf(
                ChecklistItem(23, "Choose bridal bouquet", priority = Priority.HIGH),
                ChecklistItem(24, "Order ceremony decorations", priority = Priority.MEDIUM),
                ChecklistItem(25, "Plan centerpieces", priority = Priority.MEDIUM),
                ChecklistItem(26, "Book florist for venue", priority = Priority.LOW)
            )
        )
    )
}
