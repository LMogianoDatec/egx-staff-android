package com.datec.egx.staff.feature.events.presentation

import com.datec.egx.staff.feature.events.domain.model.Event
import com.datec.egx.staff.feature.events.domain.model.EventStatus
import com.datec.egx.staff.feature.events.domain.repository.EventsRepository
import com.datec.egx.staff.feature.events.domain.usecase.FetchAssignedEventsUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EventsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: EventsRepository
    private lateinit var sut: EventsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        sut = EventsViewModel(FetchAssignedEventsUseCase(repository))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // MARK: - Initial state

    @Test
    fun `initial state is idle with empty events`() {
        val state = sut.state.value
        assertEquals(EventsStatus.Idle, state.status)
        assertTrue(state.events.isEmpty())
        assertEquals("", state.query)
        assertNull(state.selectedEventId)
    }

    // MARK: - Load

    @Test
    fun `Appeared when idle triggers load`() = runTest {
        val events = listOf(makeEvent("ev_1"), makeEvent("ev_2"))
        coEvery { repository.fetchAssignedEvents() } returns Result.success(events)

        sut.handle(EventsIntent.Appeared)
        advanceUntilIdle()

        val state = sut.state.value
        assertEquals(EventsStatus.Loaded, state.status)
        assertEquals(2, state.events.size)
    }

    @Test
    fun `Appeared when already loaded does not reload`() = runTest {
        coEvery { repository.fetchAssignedEvents() } returns Result.success(listOf(makeEvent("ev_1")))
        sut.handle(EventsIntent.Appeared)
        advanceUntilIdle()

        coEvery { repository.fetchAssignedEvents() } returns Result.success(listOf(makeEvent("ev_new")))
        sut.handle(EventsIntent.Appeared)
        advanceUntilIdle()

        assertEquals(listOf("ev_1"), sut.state.value.events.map { it.id })
    }

    @Test
    fun `Retry triggers reload`() = runTest {
        coEvery { repository.fetchAssignedEvents() } returns Result.failure(RuntimeException("Error"))
        sut.handle(EventsIntent.Appeared)
        advanceUntilIdle()
        assertTrue(sut.state.value.status is EventsStatus.Failure)

        coEvery { repository.fetchAssignedEvents() } returns Result.success(listOf(makeEvent("ev_1")))
        sut.handle(EventsIntent.Retry)
        advanceUntilIdle()

        assertEquals(EventsStatus.Loaded, sut.state.value.status)
    }

    @Test
    fun `fetch failure when no events sets Failure status`() = runTest {
        coEvery { repository.fetchAssignedEvents() } returns Result.failure(RuntimeException("Network"))

        sut.handle(EventsIntent.Appeared)
        advanceUntilIdle()

        assertTrue(sut.state.value.status is EventsStatus.Failure)
    }

    @Test
    fun `refresh failure with existing events keeps events visible`() = runTest {
        coEvery { repository.fetchAssignedEvents() } returns Result.success(listOf(makeEvent("ev_1")))
        sut.handle(EventsIntent.Appeared)
        advanceUntilIdle()

        coEvery { repository.fetchAssignedEvents() } returns Result.failure(RuntimeException("Error"))
        sut.handle(EventsIntent.Refresh)
        advanceUntilIdle()

        assertEquals(1, sut.state.value.events.size)
        assertEquals(EventsStatus.Loaded, sut.state.value.status)
        assertFalse(sut.state.value.isRefreshing)
    }

    // MARK: - Query filter

    @Test
    fun `QueryChanged updates query field`() {
        sut.handle(EventsIntent.QueryChanged("Tech"))
        assertEquals("Tech", sut.state.value.query)
    }

    @Test
    fun `filteredEvents empty query returns all`() = runTest {
        coEvery { repository.fetchAssignedEvents() } returns Result.success(
            listOf(makeEvent("ev_1", "Tech Summit"), makeEvent("ev_2", "Art Fair"))
        )
        sut.handle(EventsIntent.Appeared)
        advanceUntilIdle()

        sut.handle(EventsIntent.QueryChanged(""))
        assertEquals(2, sut.state.value.filteredEvents.size)
    }

    @Test
    fun `filteredEvents matching query returns subset`() = runTest {
        coEvery { repository.fetchAssignedEvents() } returns Result.success(
            listOf(makeEvent("ev_1", "Tech Summit"), makeEvent("ev_2", "Art Fair"))
        )
        sut.handle(EventsIntent.Appeared)
        advanceUntilIdle()

        sut.handle(EventsIntent.QueryChanged("tech"))
        assertEquals(listOf("ev_1"), sut.state.value.filteredEvents.map { it.id })
    }

    @Test
    fun `hasNoSearchResults true when nothing matches`() = runTest {
        coEvery { repository.fetchAssignedEvents() } returns Result.success(
            listOf(makeEvent("ev_1", "Tech Summit"))
        )
        sut.handle(EventsIntent.Appeared)
        advanceUntilIdle()

        sut.handle(EventsIntent.QueryChanged("zzznomatch"))
        assertTrue(sut.state.value.hasNoSearchResults)
    }

    // MARK: - SelectEvent

    @Test
    fun `SelectEvent sets selectedEventId`() = runTest {
        coEvery { repository.fetchAssignedEvents() } returns Result.success(listOf(makeEvent("ev_1")))
        sut.handle(EventsIntent.Appeared)
        advanceUntilIdle()

        sut.handle(EventsIntent.SelectEvent("ev_1"))
        assertEquals("ev_1", sut.state.value.selectedEventId)
    }

    @Test
    fun `selectedEvent returns matching event`() = runTest {
        coEvery { repository.fetchAssignedEvents() } returns Result.success(
            listOf(makeEvent("ev_target", "Target Event"))
        )
        sut.handle(EventsIntent.Appeared)
        advanceUntilIdle()

        sut.handle(EventsIntent.SelectEvent("ev_target"))
        assertEquals("Target Event", sut.state.value.selectedEvent?.name)
    }

    // MARK: - Helpers

    private fun makeEvent(id: String, name: String = "Event $id") = Event(
        id = id,
        name = name,
        summary = "Summary",
        logoUrl = null,
        status = EventStatus.ASSIGNED,
        assignedAt = null,
        sessions = emptyList()
    )
}
