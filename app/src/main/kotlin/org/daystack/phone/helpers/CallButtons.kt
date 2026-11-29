package org.daystack.phone.helpers

import org.daystack.phone.R

object CallButtons {
    val labels = linkedMapOf(
        "mic" to R.string.call_btn_mute,
        "speaker" to R.string.call_btn_speaker,
        "keypad" to R.string.dialpad,
        "record" to R.string.call_record,
        "hold" to R.string.call_btn_hold,
        "add" to R.string.call_add,
        "note" to R.string.call_note,
        "manage" to R.string.call_btn_manage,
        "swap" to R.string.call_swap,
        "merge" to R.string.call_merge
    )

    /** Saved order first, then any key it lacks, so new buttons still appear. */
    fun order(saved: String): List<String> {
        val keys = saved.split(',').filter { it in labels }.distinct()
        return keys + labels.keys.filter { it !in keys }
    }
}
