package com.countai.app.data

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.ImageBitmap

/** App state that isn't stored yet: saved counts and credits live in memory until storage is built. */
object Demo {
    data class Saved(
        val label: String,
        val labelAm: String,
        val count: Int,
        val hour: Int,
        val minute: Int,
        val dayAgo: Int,
        val waiting: Boolean = false,
        /** Small copy of the counted photo. */
        val thumb: ImageBitmap? = null,
    )

    /** Saved counts, newest first. Empty until the user saves one. */
    val history = mutableStateListOf<Saved>()

    /** The count just saved, shown briefly on the camera. */
    val lastSaved = androidx.compose.runtime.mutableStateOf<Int?>(null)

    /** Debug credits: buying adds locally, no payment is made. */
    val credits = mutableIntStateOf(18)
}
