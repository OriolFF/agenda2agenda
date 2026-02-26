package com.uriolus.agenda2agenda.core.domain.usecase

import com.uriolus.agenda2agenda.core.domain.model.AgendaEvent
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculateOverlapsUseCaseTest {

    private val useCase = CalculateOverlapsUseCase()

    private fun createEvent(id: String, startHour: Int, endHour: Int): AgendaEvent {
        val baseDate = LocalDateTime.of(2024, 1, 1, 0, 0)
        return AgendaEvent(
                id = id,
                title = "Event $id",
                description = "Description",
                startTime = baseDate.plusHours(startHour.toLong()),
                endTime = baseDate.plusHours(endHour.toLong()),
                sourceUrl = "http://example.com"
        )
    }

    @Test
    fun `when no events, returns empty set`() {
        val result = useCase(emptyList())
        assertTrue(result.isEmpty())
    }

    @Test
    fun `when single event, returns empty set`() {
        val events = listOf(createEvent("1", 9, 10))
        val result = useCase(events)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `when events do not overlap, returns empty set`() {
        val events =
                listOf(
                        createEvent("1", 9, 10),
                        createEvent(
                                "2",
                                10,
                                11
                        ) // Ends exactly when next starts (boundary condition)
                )
        val result = useCase(events)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `when events overlap partially, returns both ids`() {
        val events = listOf(createEvent("1", 9, 11), createEvent("2", 10, 12))
        val result = useCase(events)
        assertEquals(setOf("1", "2"), result)
    }

    @Test
    fun `when events overlap completely, returns both ids`() {
        val events = listOf(createEvent("1", 9, 12), createEvent("2", 10, 11))
        val result = useCase(events)
        assertEquals(setOf("1", "2"), result)
    }

    @Test
    fun `when three events overlap in a chain, returns all ids`() {
        // 1 overlaps with 2, 2 overlaps with 3
        val events =
                listOf(createEvent("1", 9, 11), createEvent("2", 10, 12), createEvent("3", 11, 13))
        val result = useCase(events)
        // Note: 1 and 3 don't overlap, but 2 overlaps with both.
        // The use case should flag 1, 2, and 3 because they are involved in overlaps.
        assertEquals(setOf("1", "2", "3"), result)
    }
}
