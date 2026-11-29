package com.nexide.data.model

data class NexFile(
    val id: String,
    val projectId: String,
    val path: String,
    val content: String?
)