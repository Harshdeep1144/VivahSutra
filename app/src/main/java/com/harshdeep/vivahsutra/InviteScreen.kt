package com.harshdeep.vivahsutra

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// ---------------- Data Models ----------------
data class Contact(
    val id: String,
    val name: String,
    val phone: String,
    val email: String? = null,
    val relation: String,
    val isInvited: Boolean = false,
    val rsvpStatus: RSVPStatus = RSVPStatus.PENDING
)

enum class RSVPStatus {
    PENDING, ACCEPTED, DECLINED, MAYBE
}

// ---------------- Main Screen ----------------
@Composable
fun InviteScreen(modifier: Modifier = Modifier) {
    var showAddContactDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // Sample contacts data - replace with your actual data source
    var contacts by remember {
        mutableStateOf(
            listOf(
                Contact("1", "Rajesh Kumar", "+91 98765 43210", "rajesh@email.com", "Uncle", true, RSVPStatus.ACCEPTED),
                Contact("2", "Priya Sharma", "+91 87654 32109", "priya@email.com", "Friend", true, RSVPStatus.PENDING),
                Contact("3", "Amit Singh", "+91 76543 21098", "amit@email.com", "Cousin", false),
                Contact("4", "Sunita Devi", "+91 65432 10987", "sunita@email.com", "Aunt", true, RSVPStatus.DECLINED),
                Contact("5", "Rohit Verma", "+91 54321 09876", "rohit@email.com", "Friend", false),
                Contact("6", "Kavita Gupta", "+91 43210 98765", "kavita@email.com", "Colleague", true, RSVPStatus.MAYBE)
            )
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Background with gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF6CC2E8).copy(alpha = 0.9f),
                            Color(0xFF89C8E5).copy(alpha = 0.8f),
                            Color(0xFFBAD0DA).copy(alpha = 0.9f)
                        )
                    )
                )
        )


        Column(modifier = Modifier.fillMaxSize()) {

            Spacer(modifier = Modifier.height(26.dp))
            // Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .border(
                        width = 1.dp,
                        color = colorResource(R.color.card_border),
                        shape = RoundedCornerShape(12.dp)
                    ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(containerColor = colorResource(R.color.primary_light)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Wedding Invitations",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.text_primary)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${contacts.size}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6B73FF)
                            )
                            Text(
                                text = "Total Contacts",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorResource(R.color.text_primary)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${contacts.count { it.isInvited }}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4CAF50)
                            )
                            Text(
                                text = "Invited",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorResource(R.color.text_primary)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${contacts.count { it.rsvpStatus == RSVPStatus.ACCEPTED }}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorResource(R.color.text_primary)
                            )
                            Text(
                                text = "Confirmed",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorResource(R.color.text_primary)
                            )
                        }
                    }
                }
            }

            // Only Contacts Tab (Removed Templates)
            ContactsTab(
                contacts = contacts,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onAddContact = { showAddContactDialog = true },
                onInviteContact = { contactId ->
                    contacts = contacts.map { contact ->
                        if (contact.id == contactId) contact.copy(isInvited = true)
                        else contact
                    }
                }
            )
        }
    }
}

// ---------------- Contacts Tab ----------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContactsTab(
    contacts: List<Contact>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAddContact: () -> Unit,
    onInviteContact: (String) -> Unit
) {
    val filteredContacts = contacts.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.phone.contains(searchQuery) ||
                it.relation.contains(searchQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search contacts...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colorResource(R.color.primary_light),
                        unfocusedContainerColor = colorResource(R.color.primary_light)
                    )
                )

                FloatingActionButton(
                    onClick = onAddContact,
                    modifier = Modifier.size(48.dp),
                    containerColor = Color(0xFF6B73FF),
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Contact")
                }
            }
        }

        items(filteredContacts) { contact ->
            ContactCard(
                contact = contact,
                onInvite = { onInviteContact(contact.id) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

// ---------------- Contact Card ----------------
@Composable
private fun ContactCard(
    contact: Contact,
    onInvite: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                shape = RoundedCornerShape(8.dp)
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.primary_light)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF6B73FF).copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = contact.name.first().toString().uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B73FF)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = contact.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = contact.phone,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(id = R.color.text_primary)
                    )
                    Text(
                        text = contact.relation,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF6B73FF)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    if (contact.isInvited) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Invited",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Invited",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF4CAF50)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        RSVPStatusChip(contact.rsvpStatus)
                    } else {
                        Button(
                            onClick = onInvite,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF6B73FF)
                            ),
                            modifier = Modifier.height(38.dp)
                        ) {
                            Text(
                                "Invite",
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------- RSVP Chip ----------------
@Composable
private fun RSVPStatusChip(status: RSVPStatus) {
    val (color, text) = when (status) {
        RSVPStatus.ACCEPTED -> Color(0xFF4CAF50) to "Confirmed"
        RSVPStatus.DECLINED -> Color(0xFFFF5252) to "Declined"
        RSVPStatus.MAYBE -> Color(0xFFFF9800) to "Maybe"
        RSVPStatus.PENDING -> Color(0xFF9E9E9E) to "Pending"
    }

    Box(
        modifier = Modifier
            .background(
                color.copy(alpha = 0.1f),
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}
