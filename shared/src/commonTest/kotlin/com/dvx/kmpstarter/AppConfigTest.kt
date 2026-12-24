package com.dvx.kmpstarter

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AppConfigTest {
    @Test
    fun devVersionShowsEnvironment() {
        assertEquals("1.2.0 (7) · dev", AppConfig(AppEnvironment.Dev, "1.2.0", "7").displayVersion)
    }

    @Test
    fun prodVersionHidesEnvironment() {
        assertEquals("1.2.0 (7)", AppConfig(AppEnvironment.Prod, "1.2.0", "7").displayVersion)
    }

    @Test
    fun unknownEnvironmentFails() {
        assertEquals(AppEnvironment.Prod, AppEnvironment.fromId("prod"))
        assertFailsWith<IllegalArgumentException> { AppEnvironment.fromId("") }
    }
}
