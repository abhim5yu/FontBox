package com.abhim5yu.fontbox.ui.navigation

import kotlinx.serialization.Serializable

/** Type-safe Navigation Compose routes (no string paths, IDs only). */
@Serializable
object FontList

@Serializable
data class FontDetail(val fontId: String)

@Serializable
object Settings

@Serializable
object Playground

@Serializable
object Collections

@Serializable
data class CollectionDetail(val collectionId: String)
