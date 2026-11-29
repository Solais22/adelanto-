package com.amaranto.data.preferences

data class ProfilePreferences(
    /** Vacío mientras no se escriba uno: la app saluda entonces sin nombre. */
    val name: String = "",
    val supportBarDismissed: Boolean = false,
)
