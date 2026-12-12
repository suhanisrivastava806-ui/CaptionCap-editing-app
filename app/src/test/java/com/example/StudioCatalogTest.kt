package com.example

import com.example.data.FeatureCatalog
import com.example.data.SubtitleStyleCatalog
import com.example.data.TextEffectCatalog
import com.example.media.LinkAndCaptionEngine
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioCatalogTest {
    @Test
    fun featureCatalogHasOver2000FeaturesAndImg1Tools() {
        assertEquals(2, FeatureCatalog.heroPrimaryTools.size)
        assertEquals(12, FeatureCatalog.homeGridTools.size)
        assertTrue(
            "Expected at least 2000 features, got ${FeatureCatalog.allFeatures.size}",
            FeatureCatalog.allFeatures.size >= 2000
        )
    }

    @Test
    fun subtitleCatalogHasOver1000StylesAndFeaturedStyles() {
        assertEquals(13, SubtitleStyleCatalog.featuredStyles.size)
        assertTrue(
            "Expected at least 1000 subtitle styles, got ${SubtitleStyleCatalog.allStyles.size}",
            SubtitleStyleCatalog.allStyles.size >= 1000
        )
    }

    @Test
    fun textEffectCatalogAndTrendingArePopulated() {
        assertTrue(TextEffectCatalog.allEffects.size >= 40)
        assertTrue(TextEffectCatalog.trendingCards.size >= 4)
        assertTrue(TextEffectCatalog.materialPackItems.size >= 6)
    }

    @Test
    fun alignScriptProducesWordTimedCuesWithoutFirebase() {
        val engine = LinkAndCaptionEngine()
        val cues = engine.alignScriptToSubtitles(
            script = "It's written here whatever I'm saying on the timeline",
            durationMs = 6000L
        )
        assertTrue(cues.isNotEmpty())
        assertTrue(cues.all { it.words.isNotEmpty() })
        assertTrue(cues.last().endMs <= 6000L)
    }

    @Test
    fun autoSubtitlesBuildsSyncedTimelineCues() = runBlocking {
        val engine = LinkAndCaptionEngine()
        val cues = engine.generateAutoSubtitles(
            videoMedia = null,
            topicOrScriptHint = "Watch this cool CapCut edit right now",
            targetLanguage = "English"
        )
        assertTrue(cues.isNotEmpty())
        assertTrue(cues.all { it.words.isNotEmpty() })
    }
}
