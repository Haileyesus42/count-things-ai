package com.countai.app.data

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.geometry.Offset
import kotlin.math.sqrt

/** Demo data for the debug build. No network, no camera, no model calls. */
object Demo {
    /** Hex-packed rebar bundle, centred on 0,0, in design units (390-wide phone). */
    val bundle: List<Offset> = run {
        val r = 138f
        val step = 30f
        val rowH = step * sqrt(3f) / 2f
        val pts = mutableListOf<Offset>()
        var row = 0
        var y = -r
        while (y <= r) {
            val shift = if (row % 2 == 0) 0f else step / 2f
            var x = -r + shift
            while (x <= r) {
                if (x * x + y * y <= (r - 10f) * (r - 10f)) pts.add(Offset(x, y))
                x += step
            }
            y += rowH
            row++
        }
        pts
    }

    /** Indices the AI is less sure about: drawn as hollow rings. */
    val unsure: Set<Int> = setOf(4, bundle.size / 2, bundle.size - 6)

    data class Saved(
        val label: String,
        val labelAm: String,
        val count: Int,
        val hour: Int,
        val minute: Int,
        val dayAgo: Int,
        val waiting: Boolean = false,
    )

    val history = mutableStateListOf(
        Saved("Rebar ends", "የፌሮ ጫፎች", 0, 9, 14, 0, waiting = true),
        Saved("Rebar ends", "የፌሮ ጫፎች", bundle.size, 8, 40, 0),
        Saved("Egg trays", "የእንቁላል ትሪ", 24, 16, 5, 1),
        Saved("Cement sacks", "የሲሚንቶ ጆንያ", 120, 11, 30, 1),
    )

    val credits = mutableIntStateOf(18)

    /** Corrections made on the Fix screen, shared with Result. */
    val removed = mutableStateListOf<Int>()
    val added = mutableStateListOf<Offset>()

    val total: Int get() = bundle.size - removed.size + added.size

    fun resetCorrections() {
        removed.clear()
        added.clear()
    }
}
