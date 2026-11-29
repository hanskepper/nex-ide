package com.nexide.data.model

data class Project(
    val id: String,
    val name: String,
    val description: String?,
    val packageName: String?,
    val ownerId: String
)