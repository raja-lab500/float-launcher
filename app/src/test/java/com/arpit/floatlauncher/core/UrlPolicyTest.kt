package com.arpit.floatlauncher.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlPolicyTest {
    @Test fun blankIsEmpty() = assertEquals(UrlDecision.Empty, UrlPolicy.decide("   "))

    @Test fun httpsLoadsSecure() =
        assertEquals(UrlDecision.Load("https://example.com", true), UrlPolicy.decide("https://example.com"))

    @Test fun httpLoadsNotSecure() =
        assertEquals(UrlDecision.Load("http://example.com/a", false), UrlPolicy.decide("http://example.com/a"))

    @Test fun schemeIsCaseInsensitive() =
        assertEquals(UrlDecision.Load("HTTPS://EXAMPLE.COM", true), UrlPolicy.decide(" HTTPS://EXAMPLE.COM "))

    @Test fun fileScheme() = assertTrue(UrlPolicy.decide("file:///etc/passwd") is UrlDecision.Blocked)

    @Test fun javascriptScheme() = assertTrue(UrlPolicy.decide("javascript:alert(1)") is UrlDecision.Blocked)

    @Test fun dataScheme() = assertTrue(UrlPolicy.decide("data:text/html,hi") is UrlDecision.Blocked)

    @Test fun mailtoScheme() = assertTrue(UrlPolicy.decide("mailto:a@b.com") is UrlDecision.Blocked)

    @Test fun incompleteHttps() =
        assertEquals(UrlDecision.Blocked("That web address is not complete."), UrlPolicy.decide("https://"))

    @Test fun bareDomainLoadsAsHttps() =
        assertEquals(UrlDecision.Load("https://example.com", true), UrlPolicy.decide("example.com"))

    @Test fun localhostWithPort() =
        assertEquals(UrlDecision.Load("https://localhost:8080", true), UrlPolicy.decide("localhost:8080"))

    @Test fun domainWithPortAndPath() =
        assertEquals(UrlDecision.Load("https://example.com:8080/x", true), UrlPolicy.decide("example.com:8080/x"))

    @Test fun spacesMeanSearch() {
        val d = UrlPolicy.decide("weather in paris")
        assertEquals(UrlDecision.Search("https://duckduckgo.com/?q=weather+in+paris", "weather in paris"), d)
    }

    @Test fun plainWordIsSearch() {
        val d = UrlPolicy.decide("cats")
        assertTrue(d is UrlDecision.Search)
    }

    @Test fun spacedHttpsIsSearch() = assertTrue(UrlPolicy.decide("https://a b.com") is UrlDecision.Search)

    @Test fun dottedWordLoads() =
        assertEquals(UrlDecision.Load("https://hello.world", true), UrlPolicy.decide("hello.world"))
}
