package com.vikash.bonialshelf.data

import com.vikash.bonialshelf.di.IoDispatcher
import com.vikash.bonialshelf.domain.Brochure
import com.vikash.bonialshelf.domain.BrochureRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class BrochureRepositoryImpl @Inject constructor(
    private val api: ShelfApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : BrochureRepository {

    override suspend fun getBrochures(): Result<List<Brochure>> =
        withContext(ioDispatcher) {
            runCatching {
                api.fetchShelf()
                    .embedded
                    .contents
                    .filter { it.isBrochureContent() }
                    .mapNotNull { it.toDomain() }
            }
        }
}
