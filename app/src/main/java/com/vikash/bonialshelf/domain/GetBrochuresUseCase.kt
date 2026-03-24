package com.vikash.bonialshelf.domain

import javax.inject.Inject

class GetBrochuresUseCase @Inject constructor(
    private val repository: BrochureRepository
) {
    suspend operator fun invoke(
        maxDistanceKm: Double = MAX_DISTANCE_KM
    ): Result<List<Brochure>> =
        repository.getBrochures().map { list ->
            list.filter { it.distanceKm <= maxDistanceKm }
        }

    companion object {
        const val MAX_DISTANCE_KM = 5.0
    }
}
