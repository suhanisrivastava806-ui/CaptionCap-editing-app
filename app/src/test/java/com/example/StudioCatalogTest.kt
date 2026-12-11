package com.example

import com.example.data.FeatureCatalog
import com.example.data.SubtitleStyleCatalog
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
        assertEquals(8, SubtitleStyleCatalog.featuredStyles.size)
        assertTrue(
            "Expected at least 1000 subtitle styles, got ${SubtitleStyleCatalog.allStyles.size}",
            SubtitleStyleCatalog.allStyles.size >= 1000
        )
    }
}
