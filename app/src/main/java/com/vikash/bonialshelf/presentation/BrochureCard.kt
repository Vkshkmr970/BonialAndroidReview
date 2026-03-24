package com.vikash.bonialshelf.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.vikash.bonialshelf.R
import com.vikash.bonialshelf.domain.Brochure
import com.vikash.bonialshelf.presentation.theme.BonialShelfTheme

private const val ASPECT_STANDARD = 3f / 4f
private const val ASPECT_PREMIUM = 16f / 9f
private const val CROSSFADE_MS = 300

@Composable
fun BrochureCard(
    brochure: Brochure,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            ImageSection(brochure)
            FooterSection(brochure)
        }
    }
}

@Composable
private fun ImageSection(brochure: Brochure) {
    val aspectRatio = if (brochure.isPremium) ASPECT_PREMIUM else ASPECT_STANDARD
    Box {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(brochure.imageUrl)
                .crossfade(CROSSFADE_MS)
                .build(),
            contentDescription = stringResource(R.string.cd_brochure_image, brochure.retailerName),
            placeholder = painterResource(R.drawable.ic_brochure_placeholder),
            error = painterResource(R.drawable.ic_brochure_placeholder),
            fallback = painterResource(R.drawable.ic_brochure_placeholder),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatio)
                .clip(MaterialTheme.shapes.medium)
        )

        if (brochure.isPremium) {
            Text(
                text = stringResource(R.string.badge_premium),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = MaterialTheme.shapes.small
                    )
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun FooterSection(brochure: Brochure) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = brochure.retailerName,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (brochure.distanceKm < Double.MAX_VALUE) {
            Spacer(Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.label_distance, brochure.distanceKm),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                maxLines = 1
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 180, name = "Standard card")
@Composable
private fun PreviewStandard() {
    BonialShelfTheme {
        BrochureCard(Brochure(1, null, "Lidl", 0.93, false))
    }
}

@Preview(showBackground = true, widthDp = 380, name = "Premium card")
@Composable
private fun PreviewPremium() {
    BonialShelfTheme {
        BrochureCard(Brochure(2, null, "MediaMarkt Saturn", 1.87, true))
    }
}
