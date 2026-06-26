package com.datec.egx.staff.feature.events.domain

import com.datec.egx.staff.feature.events.domain.model.Event
import com.datec.egx.staff.feature.events.domain.model.EventStatus
import com.datec.egx.staff.feature.events.domain.repository.EventsRepository
import com.datec.egx.staff.feature.events.domain.usecase.FetchAssignedEventsUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FetchAssignedEventsUseCaseTest {

    private lateinit var repository: EventsRepository
    private lateinit var sut: FetchAssignedEventsUseCase

    @Before
    fun setUp() {
        repository = mockk()
        sut = FetchAssignedEventsUseCase(repository)
    }

    @Test
    fun `success returns list of events`() = runTest {
        val events = listOf(makeEvent("ev_1"), makeEvent("ev_2"))
        coEvery { repository.fetchAssignedEvents() } returns Result.success(events)

        val result = sut()

        assertTrue(result.isSuccess)
        assertEquals(listOf("ev_1", "ev_2"), result.getOrNull()?.map { it.id })
    }

    @Test
    fun `empty list returns success with empty result`() = runTest {
        coEvery { repository.fetchAssignedEvents() } returns Result.success(emptyList())

        val result = sut()

        assertTrue(result.isSuccess)
        assertTrue(result.getOrNull()?.isEmpty() == true)
    }

    @Test
    fun `repository failure propagates`() = runTest {
        coEvery { repository.fetchAssignedEvents() } returns Result.failure(RuntimeException("Network error"))

        val result = sut()

        assertTrue(result.isFailure)
    }

    private fun makeEvent(id: String) = Event(
        id = id,
        name = "Event $id",
        summary = "Summary",
        logoUrl = null,
        status = EventStatus.ASSIGNED,
        assignedAt = null,
        sessions = emptyList()
    )
}
