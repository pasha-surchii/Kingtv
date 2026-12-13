package com.example.data

// A phone that logged in with the user code 66780
data class DeviceInfo(
    val id: String,
    val name: String,
    val androidVersion: String,
    val appVersion: String,
    val firstSeen: Long,
    val lastSeen: Long,
    val blocked: Boolean
)
