package com.arpit.floatlauncher.core

/** One launchable app. activityName is the launcher activity class, used for the intent. */
data class AppEntry(val label: String, val packageName: String, val activityName: String)

object AppCatalog {
    fun filter(apps: List<AppEntry>, query: String): List<AppEntry> {
        val q = query.trim()
        if (q.isEmpty()) return apps
        return apps.filter {
            it.label.contains(q, ignoreCase = true) || it.packageName.contains(q, ignoreCase = true)
        }
    }

    /** Favourites first, then A to Z ignoring case. */
    fun arrange(apps: List<AppEntry>, favourites: Set<String>): List<AppEntry> =
        apps.sortedWith(compareBy<AppEntry>({ it.packageName !in favourites }, { it.label.lowercase() }))

    fun visible(apps: List<AppEntry>, favourites: Set<String>, query: String): List<AppEntry> =
        arrange(filter(apps, query), favourites)
}
