package com.karelisio.mijote

import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    @Test
    fun launchesWithApplicationContainer() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            assertEquals(Lifecycle.State.RESUMED, scenario.state)
        }
        val app = RuntimeEnvironment.getApplication()
        assertTrue(app is MijoteApp)
        assertEquals("com.karelisio.mijote", app.packageName)
    }
}
