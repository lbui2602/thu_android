package com.example.thu_android

data class Task(
    val id: Int,
    var title: String,
    var description: String,
    var createdAt: String = System.currentTimeMillis().toString(),
    var status: Int = 0
)
