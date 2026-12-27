package com.m57.hermescontrol.ui.bots.group

import com.m57.hermescontrol.data.ws.HostedRoomMember
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The room screen's roster gate must render a row for every seated member. It used to drop any
 * member whose `member_id` was null, so such a member never got a row even though the wire
 * contract marks `member_id` optional. [hostedRosterRows] is the pure decision the screen uses.
 */
class HostedRosterGateTest {
    @Test
    fun `every seated member renders a row, including one without a member id`() {
        val members =
            listOf(
                HostedRoomMember(memberId = "alice", profile = "probe2", handle = "alice"),
                HostedRoomMember(memberId = null, profile = "legacy", displayName = "Legacy Bot"),
            )

        val rows = hostedRosterRows(members)

        assertEquals(2, rows.size)
        assertEquals("alice", rows[0].label)
        assertEquals("alice", rows[0].memberId)
        assertTrue(rows[0].actionable)
        // The null-member-id member still gets a row, labelled by display name, actions disabled.
        assertEquals("Legacy Bot", rows[1].label)
        assertEquals(null, rows[1].memberId)
        assertFalse(rows[1].actionable)
    }

    @Test
    fun `label falls back through handle, display name, then member id`() {
        val rows =
            hostedRosterRows(
                listOf(
                    HostedRoomMember(memberId = "m1", handle = "Handle", displayName = "Name"),
                    HostedRoomMember(memberId = "m2", displayName = "Name"),
                    HostedRoomMember(memberId = "m3"),
                ),
            )

        assertEquals(listOf("Handle", "Name", "m3"), rows.map { it.label })
        assertTrue(rows.all { it.actionable })
    }

    @Test
    fun `an empty roster renders no rows`() {
        assertEquals(0, hostedRosterRows(emptyList()).size)
    }
}
