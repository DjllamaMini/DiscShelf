package com.example

import com.example.data.ConsoleCatalog
import com.example.data.GameEncyclopedia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun allPost1995ConsolesHaveGamesAndRatings() {
        assertTrue(ConsoleCatalog.consoles.size >= 22)
        ConsoleCatalog.consoles.forEach { console ->
            assertTrue("Console ${console.name} must be 1995+", console.releaseYear >= 1995)
            val games = GameEncyclopedia.gamesForConsole(console.id)
            assertTrue("Console ${console.name} must have curated games", games.isNotEmpty())
            games.forEach { game ->
                assertTrue(game.title.isNotBlank())
                assertTrue(game.description.isNotBlank())
                assertTrue(game.releaseDate.isNotBlank())
                assertTrue(game.achievements.isNotEmpty())
            }
        }
    }
}
