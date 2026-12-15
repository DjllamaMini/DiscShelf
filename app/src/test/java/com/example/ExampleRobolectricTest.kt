package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ConsoleCatalog
import com.example.data.GameEncyclopedia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("DiscShelf", appName)
    }

    @Test
    fun `every post-1995 console has catalog coverage and valid metadata`() {
        assertTrue(ConsoleCatalog.consoles.size >= 22)
        ConsoleCatalog.consoles.forEach { console ->
            assertTrue("Console ${console.name} must be 1995+", console.releaseYear >= 1995)
            val games = GameEncyclopedia.gamesForConsole(console.id)
            assertTrue("Console ${console.name} should have catalog games", games.isNotEmpty())
        }
    }
}
