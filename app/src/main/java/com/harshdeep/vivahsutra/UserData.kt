package com.harshdeep.vivahsutra.model

data class UserData(
    val brideName: String = "",
    val groomName: String = "",
    val weddingDate: String = "",
    val budget: String = "",
    val email: String = "",
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val progressPercent: Int = 0,
    val checklist: Map<String, List<ChecklistItemData>> = emptyMap()
)
data class ChecklistItemData(
    val id: Int = 0,
    val title: String = "",
    val completed: Boolean = false,
    val priority: String = ""
)
