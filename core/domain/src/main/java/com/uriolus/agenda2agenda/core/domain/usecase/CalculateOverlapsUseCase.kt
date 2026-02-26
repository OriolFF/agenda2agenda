package com.uriolus.agenda2agenda.core.domain.usecase

import com.uriolus.agenda2agenda.core.domain.model.AgendaEvent

class CalculateOverlapsUseCase {
    /**
     * Finds overlaps in a list of selected events. Returns a set of event IDs that are in
     * overlapping time slots.
     */
    operator fun invoke(selectedEvents: List<AgendaEvent>): Set<String> {
        val overlappingIds = mutableSetOf<String>()
        val sortedEvents = selectedEvents.sortedBy { it.startTime }

        for (i in sortedEvents.indices) {
            val eventA = sortedEvents[i]
            for (j in i + 1 until sortedEvents.size) {
                val eventB = sortedEvents[j]
                // Given they are sorted by start time, eventB starts after or at the same time as
                // eventA.
                // An overlap occurs if eventA's endTime is strictly after eventB's startTime.
                // (Assuming events touching at exact boundaries don't overlap. E.g., 10:00-11:00
                // and 11:00-12:00)
                if (eventA.endTime.isAfter(eventB.startTime)) {
                    overlappingIds.add(eventA.id)
                    overlappingIds.add(eventB.id)
                } else {
                    // Since the list is sorted, subsequents will also not overlap with eventA
                    break
                }
            }
        }

        return overlappingIds
    }
}
