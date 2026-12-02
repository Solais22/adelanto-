package com.amaranto.app.navigation

import android.net.Uri
import com.amaranto.core.ui.MainDestination
import com.amaranto.feature.editor.DocumentIdArgument

internal const val OriginArgument = "origin"

internal object Routes {
    const val Home = "home"
    const val Library = "library"
    const val Templates = "templates"
    const val Settings = "settings"

    const val Appearance = "settings/appearance"
    const val Editing = "settings/editing"
    const val Saving = "settings/saving"
    const val Backup = "settings/backup"
    const val Logs = "settings/logs"
    const val About = "settings/about"
    const val WhatsNew = "settings/novedades"
    const val Lab = "settings/lab"

    private const val EditorBase = "editor"
    const val Editor = "$EditorBase/{$DocumentIdArgument}?$OriginArgument={$OriginArgument}"

    fun editor(documentId: String, origin: String): String =
        "$EditorBase/${Uri.encode(documentId)}?$OriginArgument=${Uri.encode(origin)}"
}

internal val MainDestination.route: String
    get() = when (this) {
        MainDestination.Home -> Routes.Home
        MainDestination.Library -> Routes.Library
        MainDestination.Templates -> Routes.Templates
        MainDestination.Settings -> Routes.Settings
    }

/** Pestaña a la que pertenece una ruta; nula en el editor. */
internal fun destinationOf(route: String?): MainDestination? =
    MainDestination.entries.firstOrNull { destination ->
        route == destination.route || route?.startsWith("${destination.route}/") == true
    }
