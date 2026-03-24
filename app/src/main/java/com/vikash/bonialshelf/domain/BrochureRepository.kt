package com.vikash.bonialshelf.domain

interface BrochureRepository {
    suspend fun getBrochures(): Result<List<Brochure>>
}
