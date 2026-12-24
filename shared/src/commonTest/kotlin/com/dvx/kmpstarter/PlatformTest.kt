package com.dvx.kmpstarter

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlatformTest {
    @Test
    fun displayNameJoinsNameAndVersion() {
        assertEquals("iOS 26.0", Platform(name = "iOS", version = "26.0").displayName)
    }

    @Test
    fun displayNameOmitsMissingVersion() {
        assertEquals("Android", Platform(name = "Android", version = "").displayName)
    }

    @Test
    fun currentPlatformHasName() {
        assertTrue(currentPlatform().name.isNotBlank())
    }
}
