package com.dvx.kmpstarter

data class Platform(
    val name: String,
    val version: String,
) {
    val displayName: String = "$name $version".trim()
}

expect fun currentPlatform(): Platform
