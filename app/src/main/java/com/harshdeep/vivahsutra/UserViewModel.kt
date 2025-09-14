package com.harshdeep.vivahsutra

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.ktx.Firebase
import com.harshdeep.vivahsutra.model.ChecklistItemData
import com.harshdeep.vivahsutra.model.UserData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * A comprehensive state class for all user-related data observed by the UI.
 */
data class UserProfileState(
    val currentUser: FirebaseUser? = null,
    val userData: UserData? = null, // Profile data from Realtime DB
    val isLoading: Boolean = true,
    val authError: String? = null
)

/**
 * Central ViewModel for authentication, onboarding, profile data, and checklist progress.
 */
open class UserViewModel : ViewModel() {

    private val auth: FirebaseAuth = Firebase.auth
    private val database = FirebaseDatabase.getInstance().reference.child("users")

    // --- Auth + Profile State ---
    private val _userProfileState = MutableStateFlow(UserProfileState())
    val userProfileState: StateFlow<UserProfileState> = _userProfileState.asStateFlow()

    // --- Onboarding State ---
    private val _onboardingState = MutableStateFlow(UserData())
    val onboardingState: StateFlow<UserData> = _onboardingState.asStateFlow()

    // --- Checklist State ---
    private val _checklistCategories = mutableStateOf(getWeddingCategories())
    val checklistCategories: State<List<ChecklistCategory>> = _checklistCategories

    init {
        // Observe Firebase auth state
        auth.addAuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            _userProfileState.update { it.copy(currentUser = user, isLoading = false) }

            if (user != null) {
                _userProfileState.update { it.copy(authError = null) }
                fetchUserData(user.uid)
            } else {
                // If user logs out, reset everything to its initial state
                logout()
            }
        }
    }

    // ---------------- AUTH ----------------

    fun signUp(email: String, password: String, onComplete: (Boolean) -> Unit) {
        _userProfileState.update { it.copy(isLoading = true, authError = null) }
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    _userProfileState.update { it.copy(authError = task.exception?.message) }
                }
                _userProfileState.update { it.copy(isLoading = false) }
                onComplete(task.isSuccessful)
            }
    }

    fun login(email: String, password: String, onComplete: (Boolean) -> Unit) {
        _userProfileState.update { it.copy(isLoading = true, authError = null) }
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    _userProfileState.update { it.copy(authError = task.exception?.message) }
                }
                _userProfileState.update { it.copy(isLoading = false) }
                onComplete(task.isSuccessful)
            }
    }

    fun logout() {
        auth.signOut()
        _userProfileState.update { UserProfileState(isLoading = false) } // Reset state
        _onboardingState.update { UserData() }
        _checklistCategories.value = getWeddingCategories() // Reset checklist to default
    }

    // ---------------- ONBOARDING ----------------

    fun updateOnboardingBride(name: String) {
        val formattedName = name.trim().replaceFirstChar {
            if (it.isLowerCase()) it.titlecase() else it.toString()
        }
        _onboardingState.update { it.copy(brideName = formattedName) }
    }

    fun updateOnboardingGroom(name: String) {
        val formattedName = name.trim().replaceFirstChar {
            if (it.isLowerCase()) it.titlecase() else it.toString()
        }
        _onboardingState.update { it.copy(groomName = formattedName) }
    }

    fun updateOnboardingDate(date: LocalDate) {
        val dateString = date.format(DateTimeFormatter.ofPattern("MMMM dd, yyyy"))
        _onboardingState.update { it.copy(weddingDate = dateString) }
    }
    fun updateOnboardingBudget(budget: Float) =
        _onboardingState.update { it.copy(budget = budget.toInt().toString()) }

    fun saveOnboardingData(onComplete: (Boolean) -> Unit) {
        val userId = _userProfileState.value.currentUser?.uid
        if (userId == null) {
            Log.e("UserViewModel", "Cannot save data: User is not logged in.")
            return onComplete(false)
        }

        val userEmail = _userProfileState.value.currentUser?.email ?: ""
        val finalUserData = _onboardingState.value.copy(email = userEmail)

        database.child(userId).setValue(finalUserData)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _userProfileState.update { it.copy(userData = finalUserData) }
                } else {
                    Log.e("UserViewModel", "Failed to save user data.", task.exception)
                }
                onComplete(task.isSuccessful)
            }
    }

    // ---------------- CHECKLIST ----------------

    fun toggleChecklistItem(categoryTitle: String, itemId: Int) {
        _checklistCategories.value = _checklistCategories.value.map { cat ->
            if (cat.title == categoryTitle) {
                cat.copy(
                    items = cat.items.map { item ->
                        if (item.id == itemId) item.copy(isCompleted = !item.isCompleted) else item
                    }
                )
            } else cat
        }
        // After updating the local state, immediately save it to Firebase.
        saveChecklistProgress()
    }

    private fun saveChecklistProgress() {
        val userId = _userProfileState.value.currentUser?.uid ?: return
        val currentData = _userProfileState.value.userData ?: UserData(email = _userProfileState.value.currentUser?.email ?: "")
        val categories = _checklistCategories.value

        val totalTasks = categories.sumOf { it.items.size }
        val completedTasks = categories.sumOf { it.items.count { it.isCompleted } }
        val progressPercent = if (totalTasks > 0) (completedTasks * 100) / totalTasks else 0

        val checklistMap = categories.associate { category ->
            category.title to category.items.map { item ->
                ChecklistItemData(
                    id = item.id,
                    title = item.title,
                    completed = item.isCompleted, // FIXED: Map UI state 'isCompleted' to data model 'completed'
                    priority = item.priority.name
                )
            }
        }

        val updatedUserData = currentData.copy(
            totalTasks = totalTasks,
            completedTasks = completedTasks,
            progressPercent = progressPercent,
            checklist = checklistMap
        )

        database.child(userId).setValue(updatedUserData)
            .addOnSuccessListener {
                _userProfileState.update { it.copy(userData = updatedUserData) }
                Log.d("UserViewModel", "Successfully saved checklist progress.")
            }
            .addOnFailureListener {
                Log.e("UserViewModel", "Failed to save checklist progress", it)
            }
    }

    // ---------------- FETCH PROFILE ----------------

    private fun fetchUserData(userId: String) {
        database.child(userId).get()
            .addOnSuccessListener { snapshot ->
                val userData = snapshot.getValue(UserData::class.java)
                _userProfileState.update { it.copy(userData = userData) }
                _loadChecklistFromUserData(userData)
                Log.d("UserViewModel", "Fetched user data for $userId")
            }
            .addOnFailureListener {
                _userProfileState.update { it.copy(authError = "Failed to load profile data.") }
                Log.e("UserViewModel", "Failed to fetch user data.", it)
            }
    }

    private fun _loadChecklistFromUserData(userData: UserData?) {
        val savedChecklist = userData?.checklist
        if (savedChecklist == null || savedChecklist.isEmpty()) {
            _checklistCategories.value = getWeddingCategories()
            return
        }

        val defaultCategories = getWeddingCategories()
        val updatedCategories = defaultCategories.map { category ->
            val savedItems = savedChecklist[category.title]
            if (savedItems != null) {
                val updatedItems = category.items.map { item ->
                    val savedItem = savedItems.find { it.id == item.id }
                    // FIXED: Map data model 'completed' back to UI state 'isCompleted'
                    item.copy(isCompleted = savedItem?.completed ?: item.isCompleted)
                }
                category.copy(items = updatedItems)
            } else {
                category
            }
        }
        _checklistCategories.value = updatedCategories
    }
}

