package com.vikash.bonialshelf.domain

data class Brochure(
    val id: Long,
    val imageUrl: String?,
    val retailerName: String,
    val distanceKm: Double,
    val isPremium: Boolean
)
