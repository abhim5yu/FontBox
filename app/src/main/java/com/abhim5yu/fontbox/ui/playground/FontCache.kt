@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package com.abhim5yu.fontbox.ui.playground

import android.util.LruCache
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import java.io.File

/** Caches FontFamily objects. Files are validated by the ViewModel before they reach here. */
object FontCache {
    private val cache = LruCache<String, FontFamily>(50)

    fun get(path: String?, weight: Int = 400): FontFamily {
        if (path == null) return FontFamily.Default
        val key = "${path}_$weight"
        cache.get(key)?.let { return it }
        val family = try {
            FontFamily(
                Font(
                    file = File(path),
                    weight = FontWeight(weight),
                    variationSettings = FontVariation.Settings(FontVariation.weight(weight))
                )
            )
        } catch (e: Exception) {
            FontFamily.Default
        }
        cache.put(key, family)
        return family
    }
}
