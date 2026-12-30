package com.techbo.sportsbooking.ui.booking

import com.techbo.sportsbooking.data.Slot

/**
 * Next selection after tapping slot [index]. A booking is one unbroken run of free 30-minute slots:
 * tapping next to the run grows it, tapping an end shrinks it, anything else starts a new run.
 */
fun tapSlot(selected: IntRange?, index: Int, slots: List<Slot>): IntRange? {
    if (!slots[index].available) return selected
    return when {
        selected == null -> index..index
        index == selected.first - 1 -> index..selected.last
        index == selected.last + 1 -> selected.first..index
        selected.first == selected.last && index == selected.first -> null
        index == selected.first -> selected.first + 1..selected.last
        index == selected.last -> selected.first..selected.last - 1
        else -> index..index
    }
}
