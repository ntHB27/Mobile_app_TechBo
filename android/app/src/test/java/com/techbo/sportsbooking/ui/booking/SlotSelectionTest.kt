package com.techbo.sportsbooking.ui.booking

import com.techbo.sportsbooking.data.Slot
import org.junit.Assert.assertEquals
import org.junit.Test

class SlotSelectionTest {
    // 6 slots, the one at index 3 is already booked
    private val slots = List(6) { i -> Slot("%02d:00".format(i), "%02d:30".format(i), 50_000.0, if (i == 3) "booked" else "available") }

    @Test fun firstTapSelectsOneSlot() = assertEquals(1..1, tapSlot(null, 1, slots))

    @Test fun tapNextToRunGrowsIt() {
        assertEquals(1..2, tapSlot(1..1, 2, slots))
        assertEquals(0..2, tapSlot(1..2, 0, slots))
    }

    @Test fun tapAnEndShrinksIt() {
        assertEquals(1..1, tapSlot(0..1, 0, slots))
        assertEquals(0..0, tapSlot(0..1, 1, slots))
        assertEquals(null, tapSlot(2..2, 2, slots))
    }

    @Test fun bookedSlotCannotBeAdded() = assertEquals(1..2, tapSlot(1..2, 3, slots))

    @Test fun tapFarAwayStartsNewRun() = assertEquals(5..5, tapSlot(0..1, 5, slots))
}
