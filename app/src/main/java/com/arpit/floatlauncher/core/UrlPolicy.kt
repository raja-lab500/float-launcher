package com.arpit.floatlauncher.core

import java.net.URLEncoder

sealed class UrlDecision {
    data class Load(val url: String, val secure: Boolean) : UrlDecision()
    data class Search(val url: String, val query: String) : UrlDecision()
    data class Blocked(val reason: String) : UrlDecision()
    object Empty : UrlDecision()
}

object UrlPolicy {
    const val SEARCH_BASE = "https://duckduckgo.com/?q="

    private val schemeRegex = Regex("^([a-zA-Z][a-zA-Z0-9+.-]*):(.*)$", RegexOption.DOT_MATCHES_ALL)
    private val portAndPath = Regex("^\\d+([/?#].*)?$")
    private val hostRegex = Regex(
        "^((?:[a-zA-Z0-9](?:[a-zA-Z0-9-]*[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,}|localhost)(:\\d{1,5})?([/?#].*)?$",
        RegexOption.IGNORE_CASE,
    )

    /** Only http and https are loaded. Anything else (file, javascript, data, ...) is blocked. */
    fun decide(raw: String): UrlDecision {
        val input = raw.trim()
        if (input.isEmpty()) return UrlDecision.Empty

        val scheme = schemeRegex.matchEntire(input)
        if (scheme != null) {
            val name = scheme.groupValues[1].lowercase()
            val rest = scheme.groupValues[2]
            if (name == "http" || name == "https") {
                if (!rest.startsWith("//") || rest.removePrefix("//").isBlank()) {
                    return UrlDecision.Blocked("That web address is not complete.")
                }
                if (input.any { it.isWhitespace() }) return search(input)
                return UrlDecision.Load(input, secure = name == "https")
            }
            // "localhost:8080" and "example.com:8080" look like a scheme but are host:port.
            if (!portAndPath.matches(rest)) {
                return UrlDecision.Blocked("Only web addresses starting with http or https can be opened.")
            }
        }

        if (input.any { it.isWhitespace() }) return search(input)
        if (hostRegex.matches(input)) return UrlDecision.Load("https://$input", secure = true)
        return search(input)
    }

    private fun search(query: String): UrlDecision.Search =
        UrlDecision.Search(SEARCH_BASE + URLEncoder.encode(query, "UTF-8"), query)
}
