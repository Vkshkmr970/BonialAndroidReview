package com.vikash.bonialshelf.data

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName
import com.vikash.bonialshelf.domain.Brochure
import retrofit2.http.GET
import java.lang.reflect.Type

// --- API ---

interface ShelfApiService {

    @GET("shelf.json")
    suspend fun fetchShelf(): ShelfResponseDto
}

// --- DTOs ---

data class ShelfResponseDto(
    @SerializedName("_embedded") val embedded: EmbeddedDto
)

data class EmbeddedDto(
    @SerializedName("contents") val contents: List<ContentItemDto>
)

@JsonAdapter(ContentItemDtoDeserializer::class)
data class ContentItemDto(
    @SerializedName("contentType") val contentType: String?,
    @SerializedName("content") val content: BrochureContentDto?
)

data class BrochureContentDto(
    @SerializedName("id") val id: Long,
    @SerializedName("brochureImage") val brochureImage: String?,
    @SerializedName("publisher") val publisher: PublisherDto?,
    @SerializedName("distance") val distance: Double?
)

data class PublisherDto(
    @SerializedName("id") val id: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("type") val type: String?
)

// --- Deserializer ---

// The API returns `content` as an array for carousel items and as an object for brochures.
// We only care about the object case; anything else gets mapped to null and dropped later.
internal class ContentItemDtoDeserializer : JsonDeserializer<ContentItemDto> {

    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): ContentItemDto {
        val obj = json.asJsonObject
        val contentType = obj.get("contentType")?.takeIf { !it.isJsonNull }?.asString
        val contentEl = obj.get("content")
        val content = if (contentEl != null && contentEl.isJsonObject) {
            context.deserialize<BrochureContentDto>(contentEl, BrochureContentDto::class.java)
        } else null
        return ContentItemDto(contentType, content)
    }
}

// --- Mapper ---

private const val TYPE_BROCHURE = "brochure"
private const val TYPE_BROCHURE_PREMIUM = "brochurePremium"

fun ContentItemDto.isBrochureContent(): Boolean =
    contentType == TYPE_BROCHURE || contentType == TYPE_BROCHURE_PREMIUM

// Returns null for entries missing required fields so callers can use mapNotNull
fun ContentItemDto.toDomain(): Brochure? {
    val c = content ?: return null
    val retailerName = c.publisher?.name?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return Brochure(
        id = c.id,
        imageUrl = c.brochureImage?.trim()?.takeIf { it.isNotEmpty() },
        retailerName = retailerName,
        distanceKm = c.distance ?: Double.MAX_VALUE,
        isPremium = contentType == TYPE_BROCHURE_PREMIUM
    )
}
