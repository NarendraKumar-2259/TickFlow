package com.tickflow.core.common

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Guards the rule that `core:common` is pure Kotlin. If anyone adds an Android dependency,
 * the Android framework classes appear on the test classpath and this test fails.
 */
class ModulePurityTest {
    @Test
    fun `android framework is not on the classpath`() {
        assertThrows<ClassNotFoundException> { Class.forName("android.os.Build") }
    }
}
