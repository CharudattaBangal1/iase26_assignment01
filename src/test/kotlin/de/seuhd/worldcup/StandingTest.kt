package de.seuhd.worldcup

import kotlin.test.*

class StandingsServiceTest {

    @Test
    fun `calculate standings for a simple group`() {
        //TODO
        val group = Group(
            name = "Test Group",
            teams = listOf(
                Team("A", "Team A"),
                Team("B", "Team B")
            ),
            matches = listOf(
                Match(1, "Matchday 1", "2026-06-11", "A", "B", 2, 0, "Stadium")
            )
        )
        val result = calculateStandings(group)

        assertEquals(3, result[0].pts)   // Team A won → 3 points
        assertEquals("A", result[0].id)  // Team A should be first
        assertEquals(0, result[1].pts)   // Team B lost → 0 points
    }
}