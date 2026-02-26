package com.uriolus.agenda2agenda.core.data.repository

import arrow.core.Either
import com.uriolus.agenda2agenda.core.data.local.AgendaDao
import com.uriolus.agenda2agenda.core.data.local.AgendaEventEntity
import com.uriolus.agenda2agenda.core.domain.model.AgendaEvent
import com.uriolus.agenda2agenda.core.domain.model.DomainError
import com.uriolus.agenda2agenda.core.network.AgendaRemoteDataSource
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.time.LocalDateTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AgendaRepositoryImplTest {

    private lateinit var remoteDataSource: AgendaRemoteDataSource
    private lateinit var localDataSource: AgendaDao
    private lateinit var repository: AgendaRepositoryImpl

    private val testUrl = "http://example.com"
    private val baseDate = LocalDateTime.of(2024, 1, 1, 10, 0)

    private val testDomainEvent =
            AgendaEvent(
                    id = "1",
                    title = "Test Event",
                    description = "Test Description",
                    startTime = baseDate,
                    endTime = baseDate.plusHours(1),
                    sourceUrl = testUrl,
                    notes = ""
            )

    private val testEntityEvent =
            AgendaEventEntity(
                    id = "1",
                    title = "Test Event",
                    description = "Test Description",
                    startTime = baseDate.toString(),
                    endTime = baseDate.plusHours(1).toString(),
                    sourceUrl = testUrl,
                    notes = ""
            )

    @Before
    fun setUp() {
        remoteDataSource = mockk()
        localDataSource = mockk(relaxed = true)
        repository = AgendaRepositoryImpl(remoteDataSource, localDataSource)
    }

    @Test
    fun `when refresh is false and local source has data, returns local data`() = runTest {
        // Arrange
        coEvery { localDataSource.getEventsByUrl(testUrl) } returns listOf(testEntityEvent)

        // Act
        val result = repository.extractFromUrl(testUrl, refresh = false)

        // Assert
        assertTrue(result.isRight())
        result.onRight { events ->
            assertEquals(1, events.size)
            assertEquals("Test Event", events[0].title)
        }
        coVerify(exactly = 0) { remoteDataSource.extractEvents(any()) }
    }

    @Test
    fun `when refresh is false but local source is empty, fetches from remote`() = runTest {
        // Arrange
        coEvery { localDataSource.getEventsByUrl(testUrl) } returns emptyList()
        coEvery { remoteDataSource.extractEvents(testUrl) } returns
                Either.Right(listOf(testDomainEvent))

        // Act
        val result = repository.extractFromUrl(testUrl, refresh = false)

        // Assert
        assertTrue(result.isRight())
        coVerify(exactly = 1) { remoteDataSource.extractEvents(testUrl) }
        coVerify { localDataSource.deleteEventsByUrl(testUrl) }
        coVerify { localDataSource.insertEvents(any()) }
    }

    @Test
    fun `when refresh is true, always fetches from remote ignoring local`() = runTest {
        // Arrange
        coEvery { remoteDataSource.extractEvents(testUrl) } returns
                Either.Right(listOf(testDomainEvent))

        // Act
        val result = repository.extractFromUrl(testUrl, refresh = true)

        // Assert
        assertTrue(result.isRight())
        coVerify(exactly = 0) { localDataSource.getEventsByUrl(testUrl) }
        coVerify(exactly = 1) { remoteDataSource.extractEvents(testUrl) }
        coVerify { localDataSource.deleteEventsByUrl(testUrl) }
        coVerify { localDataSource.insertEvents(any()) }
    }

    @Test
    fun `when remote extraction fails, returns Left Error`() = runTest {
        // Arrange
        val expectedError = DomainError.ExtractionFailed("AI Failed")
        coEvery { localDataSource.getEventsByUrl(testUrl) } returns emptyList()
        coEvery { remoteDataSource.extractEvents(testUrl) } returns Either.Left(expectedError)

        // Act
        val result = repository.extractFromUrl(testUrl, refresh = false)

        // Assert
        assertTrue(result.isLeft())
        result.onLeft { error -> assertEquals(expectedError, error) }
        coVerify(exactly = 0) { localDataSource.insertEvents(any()) }
    }
}
