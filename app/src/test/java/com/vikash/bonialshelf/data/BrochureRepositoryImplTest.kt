package com.vikash.bonialshelf.data

import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BrochureRepositoryImplTest {

    private lateinit var api: ShelfApiService
    private lateinit var repo: BrochureRepositoryImpl

    @Before
    fun setUp() {
        api = mockk()
        repo = BrochureRepositoryImpl(api, UnconfinedTestDispatcher())
    }

    @Test
    fun `successful response maps to domain list`() = runTest {
        coEvery { api.fetchShelf() } returns shelf(
            item("brochure", 1L, "https://img.example.com/1.jpg", "REWE", 1.2),
            item("brochure", 2L, "https://img.example.com/2.jpg", "Lidl", 3.4)
        )

        val result = repo.getBrochures()

        assertTrue(result.isSuccess)
        val brochures = result.getOrThrow()
        assertEquals(2, brochures.size)
        assertEquals(1L, brochures[0].id)
        assertEquals("REWE", brochures[0].retailerName)
        assertEquals(1.2, brochures[0].distanceKm, 0.001)
    }

    @Test
    fun `non-brochure content types are filtered out`() = runTest {
        coEvery { api.fetchShelf() } returns shelf(
            item("brochure", 1L, name = "Keep"),
            item("superBannerCarousel", 2L, name = "Drop"),
            item("brochurePremium", 3L, name = "Keep Too"),
            item("ad", 4L, name = "Drop too")
        )

        val ids = repo.getBrochures().getOrThrow().map { it.id }
        assertEquals(listOf(1L, 3L), ids)
    }

    @Test
    fun `brochurePremium items have isPremium true`() = runTest {
        coEvery { api.fetchShelf() } returns shelf(
            item("brochure", 1L, name = "Regular"),
            item("brochurePremium", 2L, name = "Premium")
        )

        val brochures = repo.getBrochures().getOrThrow()
        assertTrue(!brochures[0].isPremium)
        assertTrue(brochures[1].isPremium)
    }

    @Test
    fun `items with no publisher name are silently dropped`() = runTest {
        coEvery { api.fetchShelf() } returns shelf(
            item("brochure", 1L, name = "EDEKA"),
            ContentItemDto("brochure", BrochureContentDto(2L, null, publisher = null, distance = 0.5)),
            ContentItemDto("brochure", BrochureContentDto(3L, null, PublisherDto(null, "  ", null), 0.5))
        )

        val ids = repo.getBrochures().getOrThrow().map { it.id }
        assertEquals(listOf(1L), ids)
    }

    @Test
    fun `network exception wraps into Result failure`() = runTest {
        coEvery { api.fetchShelf() } throws RuntimeException("Connection refused")

        val result = repo.getBrochures()
        assertTrue(result.isFailure)
        assertEquals("Connection refused", result.exceptionOrNull()?.message)
    }

    @Test
    fun `empty shelf returns empty list`() = runTest {
        coEvery { api.fetchShelf() } returns shelf()

        val result = repo.getBrochures()
        assertTrue(result.isSuccess)
        assertTrue(result.getOrThrow().isEmpty())
    }

    @Test
    fun `null distance falls back to MAX_VALUE`() = runTest {
        coEvery { api.fetchShelf() } returns shelf(
            item("brochure", 1L, distance = null, name = "Saturn")
        )

        assertEquals(Double.MAX_VALUE, repo.getBrochures().getOrThrow()[0].distanceKm, 0.0)
    }

    private fun shelf(vararg items: ContentItemDto) = ShelfResponseDto(EmbeddedDto(items.toList()))

    private fun item(
        type: String,
        id: Long = 1L,
        imageUrl: String? = null,
        name: String = "Retailer",
        distance: Double? = 1.0
    ) = ContentItemDto(
        contentType = type,
        content = BrochureContentDto(
            id = id,
            brochureImage = imageUrl,
            publisher = PublisherDto("DE-$id", name, "RETAILER"),
            distance = distance
        )
    )
}
