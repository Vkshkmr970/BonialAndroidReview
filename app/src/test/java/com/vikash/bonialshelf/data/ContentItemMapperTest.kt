package com.vikash.bonialshelf.data

import com.vikash.bonialshelf.data.BrochureContentDto
import com.vikash.bonialshelf.data.ContentItemDto
import com.vikash.bonialshelf.data.PublisherDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentItemMapperTest {

    @Test
    fun `isBrochureContent returns true for brochure`() =
        assertTrue(item("brochure").isBrochureContent())

    @Test
    fun `isBrochureContent returns true for brochurePremium`() =
        assertTrue(item("brochurePremium").isBrochureContent())

    @Test
    fun `isBrochureContent returns false for other types`() {
        listOf("superBannerCarousel", "ad", "", null, "BROCHURE").forEach {
            assertFalse("Expected false for '$it'", item(it).isBrochureContent())
        }
    }

    @Test
    fun `toDomain maps all fields correctly`() {
        val result = item(
            type = "brochure",
            id = 42L,
            imageUrl = "https://cdn.example.com/42.jpg",
            retailerName = "REWE",
            distance = 1.5
        ).toDomain()

        assertNotNull(result)
        assertEquals(42L, result!!.id)
        assertEquals("https://cdn.example.com/42.jpg", result.imageUrl)
        assertEquals("REWE", result.retailerName)
        assertEquals(1.5, result.distanceKm, 0.001)
        assertFalse(result.isPremium)
    }

    @Test
    fun `toDomain sets isPremium true for brochurePremium`() =
        assertTrue(item("brochurePremium").toDomain()!!.isPremium)

    @Test
    fun `toDomain returns null when content block is null`() {
        val dto = ContentItemDto(contentType = "brochure", content = null)
        assertNull(dto.toDomain())
    }

    @Test
    fun `toDomain returns null when publisher name is null`() =
        assertNull(item(retailerName = null).toDomain())

    @Test
    fun `toDomain returns null when publisher name is blank`() =
        assertNull(item(retailerName = "   ").toDomain())

    @Test
    fun `toDomain sets imageUrl null when brochureImage is blank`() =
        assertNull(item(imageUrl = "").toDomain()!!.imageUrl)

    @Test
    fun `toDomain uses MAX_VALUE distance when distance field is null`() =
        assertEquals(Double.MAX_VALUE, item(distance = null).toDomain()!!.distanceKm, 0.0)

    private fun item(
        type: String? = "brochure",
        id: Long = 1L,
        imageUrl: String? = "https://example.com/img.jpg",
        retailerName: String? = "Test Retailer",
        distance: Double? = 1.0
    ) = ContentItemDto(
        contentType = type,
        content = BrochureContentDto(
            id = id,
            brochureImage = imageUrl,
            publisher = retailerName?.let { PublisherDto("DE-1", it, "RETAILER") },
            distance = distance
        )
    )
}
