package com.datec.egx.staff.feature.events.domain

import com.datec.egx.staff.feature.events.domain.model.EventSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class EventSessionTest {

    // MARK: - accessState (using dates far from now for determinism)

    @Test
    fun `no access dates returns Unknown`() {
        val s = makeSession(accessStart = null, accessEnd = null)
        assertEquals(EventSession.AccessState.Unknown, s.accessState())
    }

    @Test
    fun `only accessStart set returns Unknown`() {
        val s = makeSession(accessStart = Date(0), accessEnd = null)
        assertEquals(EventSession.AccessState.Unknown, s.accessState())
    }

    @Test
    fun `both dates in distant past returns Closed`() {
        val s = makeSession(
            accessStart = Date(1_000),
            accessEnd   = Date(2_000)
        )
        assertEquals(EventSession.AccessState.Closed, s.accessState())
    }

    @Test
    fun `both dates in distant future returns Upcoming`() {
        val s = makeSession(
            accessStart = Date(Long.MAX_VALUE - 2000),
            accessEnd   = Date(Long.MAX_VALUE - 1000)
        )
        assertEquals(EventSession.AccessState.Upcoming, s.accessState())
    }

    @Test
    fun `window spanning now returns OpenNow`() {
        val s = makeSession(
            accessStart = Date(1_000),
            accessEnd   = Date(Long.MAX_VALUE - 1_000)
        )
        assertEquals(EventSession.AccessState.OpenNow, s.accessState())
    }

    // MARK: - isScannable

    @Test
    fun `OpenNow is scannable`() {
        val s = makeSession(Date(1_000), Date(Long.MAX_VALUE - 1_000))
        assertTrue(s.isScannable())
    }

    @Test
    fun `Unknown is scannable`() {
        val s = makeSession(null, null)
        assertTrue(s.isScannable())
    }

    @Test
    fun `Upcoming is not scannable`() {
        val s = makeSession(Date(Long.MAX_VALUE - 2000), Date(Long.MAX_VALUE - 1000))
        assertFalse(s.isScannable())
    }

    @Test
    fun `Closed is not scannable`() {
        val s = makeSession(Date(1_000), Date(2_000))
        assertFalse(s.isScannable())
    }

    // MARK: - Helpers

    private fun makeSession(accessStart: Date?, accessEnd: Date?) = EventSession(
        id = "s1",
        name = "Test",
        start = Date(),
        end = Date(),
        accessStart = accessStart,
        accessEnd = accessEnd
    )
}
