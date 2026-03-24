package com.vikash.bonialshelf.domain

import com.vikash.bonialshelf.domain.Brochure
import com.vikash.bonialshelf.domain.BrochureRepository
import com.vikash.bonialshelf.domain.GetBrochuresUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetBrochuresUseCaseTest {

    private lateinit var repository: BrochureRepository
    private lateinit var useCase: GetBrochuresUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetBrochuresUseCase(repository)
    }

    @Test
    fun `returns only brochures within 5 km`() = runTest {
        coEvery { repository.getBrochures() } returns Result.success(listOf(
            brochure(1, 0.22),
            brochure(2, 3.95),
            brochure(3, 5.00), // boundary – included
            brochure(4, 5.01), // just outside – excluded
            brochure(5, 14.28)
        ))

        val ids = useCase().getOrThrow().map { it.id }
        assertEquals(listOf(1L, 2L, 3L), ids)
    }

    @Test
    fun `returns empty list when all brochures exceed 5 km`() = runTest {
        coEvery { repository.getBrochures() } returns Result.success(listOf(
            brochure(1, 8.0), brochure(2, 14.0)
        ))
        assertTrue(useCase().getOrThrow().isEmpty())
    }

    @Test
    fun `returns all brochures when all are within 5 km`() = runTest {
        coEvery { repository.getBrochures() } returns Result.success(
            (1..5).map { brochure(it.toLong(), it * 0.9) }
        )
        assertEquals(5, useCase().getOrThrow().size)
    }

    @Test
    fun `handles empty repository list`() = runTest {
        coEvery { repository.getBrochures() } returns Result.success(emptyList())
        assertTrue(useCase().getOrThrow().isEmpty())
    }

    @Test
    fun `respects custom maxDistanceKm parameter`() = runTest {
        coEvery { repository.getBrochures() } returns Result.success(listOf(
            brochure(1, 1.0), brochure(2, 3.0)
        ))
        assertEquals(listOf(1L), useCase(maxDistanceKm = 2.0).getOrThrow().map { it.id })
    }

    @Test
    fun `propagates repository failure`() = runTest {
        coEvery { repository.getBrochures() } returns Result.failure(RuntimeException("Timeout"))
        val result = useCase()
        assertTrue(result.isFailure)
        assertEquals("Timeout", result.exceptionOrNull()?.message)
    }

    @Test
    fun `preserves order returned by repository`() = runTest {
        coEvery { repository.getBrochures() } returns Result.success(listOf(
            brochure(30, 4.9), brochure(10, 1.0), brochure(20, 2.5)
        ))
        assertEquals(listOf(30L, 10L, 20L), useCase().getOrThrow().map { it.id })
    }

    @Test
    fun `calls repository exactly once per invocation`() = runTest {
        coEvery { repository.getBrochures() } returns Result.success(emptyList())
        useCase()
        coVerify(exactly = 1) { repository.getBrochures() }
    }

    private fun brochure(id: Long, distance: Double) = Brochure(
        id = id, imageUrl = null, retailerName = "Retailer $id",
        distanceKm = distance, isPremium = false
    )
}
