package com.nuvio.app.features.streams

import com.nuvio.app.AppScreenTab
import com.nuvio.app.orderedPrimaryTabs
import com.nuvio.app.resolveLandingTab
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StreamQualityPolicyTest {

    private fun stream(
        title: String,
        name: String = "1080p",
        url: String? = "https://example.com/${title.hashCode()}.mp4",
        infoHash: String? = null,
        addonName: String = "ProviderA",
        addonId: String = "provider_a",
    ) = StreamItem(
        name = name,
        title = title,
        url = url,
        infoHash = infoHash,
        addonName = addonName,
        addonId = addonId,
    )

    @Test
    fun `landing tab swaps to omni when available and falls back to home when unavailable`() {
        assertEquals(AppScreenTab.Omni, resolveLandingTab(AppScreenTab.Home, omniAvailable = true))
        assertEquals(AppScreenTab.Home, resolveLandingTab(AppScreenTab.Home, omniAvailable = false))
        assertEquals(AppScreenTab.Home, resolveLandingTab(AppScreenTab.Omni, omniAvailable = false))
        assertEquals(
            listOf(AppScreenTab.Omni, AppScreenTab.Search, AppScreenTab.Home, AppScreenTab.Library, AppScreenTab.Settings),
            orderedPrimaryTabs(omniAvailable = true),
        )
    }

    @Test
    fun `default preferred audio codes are hindi then english`() {
        assertEquals(listOf("hi", "en"), resolvePreferredAudioCodes(null, null))
        assertEquals(listOf("ta", "en"), resolvePreferredAudioCodes("ta", "en"))
    }

    @Test
    fun `desktop allows 4k while phone width caps 4k with fallback`() {
        val mixed = listOf(
            AddonStreamGroup(
                addonId = "a",
                addonName = "A",
                streams = listOf(
                    stream(title = "Hindi 4K UHD", name = "2160p"),
                    stream(title = "Hindi 1080p", name = "1080p"),
                ),
            ),
        )
        assertTrue(curateStreamGroups(mixed, null, null, null, allowFourK = true, expanded = true).hasFourKVisible)
        val capped = curateStreamGroups(mixed, null, null, null, allowFourK = false, expanded = true)
        assertFalse(capped.hasFourKVisible)
        assertFalse(capped.onlyFourKFallback)
        assertEquals(1, capped.visibleCount)

        val onlyFourK = listOf(
            AddonStreamGroup(addonId = "a", addonName = "A", streams = listOf(stream("Only 4K", "2160p"))),
        )
        val fallback = curateStreamGroups(onlyFourK, null, null, null, allowFourK = false, expanded = true)
        assertTrue(fallback.onlyFourKFallback)
        assertEquals(1, fallback.visibleCount)
    }

    @Test
    fun `deduplicates caps and prioritizes fast playable links over p2p`() {
        val groups = listOf(
            AddonStreamGroup(
                addonId = "a",
                addonName = "Torrentio",
                streams = listOf(
                    stream(title = "Movie Hindi Torrent", name = "1080p", url = null, infoHash = "abcdef1234567890"),
                    stream(title = "Movie Direct HTTP", name = "1080p", url = "https://cdn.example.com/1.mp4"),
                    stream(title = "Movie Direct Dup", name = "1080p", url = "https://cdn.example.com/1.mp4"),
                    stream(title = "Movie Direct 720p", name = "720p", url = "https://cdn.example.com/2.mp4"),
                    stream(title = "Movie Direct 480p", name = "480p", url = "https://cdn.example.com/3.mp4"),
                ),
            ),
        )
        val curated = curateStreamGroups(groups, null, "hi", null, allowFourK = true, expanded = false)
        assertEquals(4, curated.totalAvailableCount)
        assertEquals(2, curated.visibleCount)
        assertEquals(2, curated.hiddenCount)
        assertEquals("https://cdn.example.com/1.mp4", curated.groups.first().streams.first().url)
    }
}
