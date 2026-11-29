package com.nexide.data.model

data class Build(
    val id: String,
    val projectId: String,
    val status: String,
    val artifactUrl: String?
)