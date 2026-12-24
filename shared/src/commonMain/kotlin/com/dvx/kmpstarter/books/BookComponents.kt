package com.dvx.kmpstarter.books

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.dvx.kmpstarter.designsystem.AppIcons
import com.dvx.kmpstarter.network.ApiError
import com.dvx.kmpstarter.shared.resources.Res
import com.dvx.kmpstarter.shared.resources.error_connection
import com.dvx.kmpstarter.shared.resources.error_invalid
import com.dvx.kmpstarter.shared.resources.error_not_found
import com.dvx.kmpstarter.shared.resources.error_server
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val COVERS_URL = "https://covers.openlibrary.org/b/id"
private const val COVER_RATIO = 2f / 3f

enum class CoverSize(
    val suffix: String,
) {
    Medium("M"),
    Large("L"),
}

/** El icono queda debajo de la imagen y se ve mientras carga, si falla o si no hay portada. */
@Composable
fun BookCover(
    coverId: Long?,
    size: CoverSize,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            modifier
                .aspectRatio(COVER_RATIO)
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Icon(
            painter = painterResource(AppIcons.book),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (coverId != null) {
            AsyncImage(
                model = "$COVERS_URL/$coverId-${size.suffix}.jpg",
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun ApiError.message(): String =
    stringResource(
        when (this) {
            ApiError.Connection -> Res.string.error_connection
            ApiError.NotFound -> Res.string.error_not_found
            ApiError.Server -> Res.string.error_server
            ApiError.InvalidResponse -> Res.string.error_invalid
        },
    )
