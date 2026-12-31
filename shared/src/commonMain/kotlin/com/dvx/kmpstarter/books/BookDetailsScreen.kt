package com.dvx.kmpstarter.books

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dvx.kmpstarter.designsystem.AppIconButton
import com.dvx.kmpstarter.designsystem.AppIcons
import com.dvx.kmpstarter.designsystem.AppScaffold
import com.dvx.kmpstarter.designsystem.LoadingState
import com.dvx.kmpstarter.designsystem.MessageState
import com.dvx.kmpstarter.designsystem.Spacing
import com.dvx.kmpstarter.shared.resources.Res
import com.dvx.kmpstarter.shared.resources.action_back
import com.dvx.kmpstarter.shared.resources.action_favorite_add
import com.dvx.kmpstarter.shared.resources.action_favorite_remove
import com.dvx.kmpstarter.shared.resources.action_retry
import com.dvx.kmpstarter.shared.resources.book_cover
import com.dvx.kmpstarter.shared.resources.book_no_description
import com.dvx.kmpstarter.shared.resources.book_published
import com.dvx.kmpstarter.shared.resources.loading
import com.dvx.kmpstarter.shared.resources.note_label
import org.jetbrains.compose.resources.stringResource

@Composable
fun BookDetailsScreen(
    state: BookDetailsState,
    onRetry: () -> Unit,
    onFavoriteChange: (Boolean) -> Unit,
    onNoteChange: (String) -> Unit,
    onBack: () -> Unit,
) {
    AppScaffold(
        title = "",
        navigationIcon = {
            AppIconButton(
                icon = AppIcons.back,
                contentDescription = stringResource(Res.string.action_back),
                onClick = onBack,
            )
        },
        actions = {
            state.details?.let { FavoriteButton(it.isFavorite, onFavoriteChange) }
        },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
        ) {
            if (state.details == null) {
                LoadStatus(state, onRetry)
            } else {
                Details(state.details, state, onRetry, onNoteChange)
            }
        }
    }
}

@Composable
private fun FavoriteButton(
    isFavorite: Boolean,
    onFavoriteChange: (Boolean) -> Unit,
) {
    AppIconButton(
        icon = if (isFavorite) AppIcons.favorite else AppIcons.favoriteBorder,
        contentDescription =
            stringResource(if (isFavorite) Res.string.action_favorite_remove else Res.string.action_favorite_add),
        onClick = { onFavoriteChange(!isFavorite) },
    )
}

/** Carga o error de lo que todavía no está guardado en el dispositivo. */
@Composable
private fun LoadStatus(
    state: BookDetailsState,
    onRetry: () -> Unit,
) {
    if (state.error != null) {
        MessageState(
            message = state.error.message(),
            actionLabel = stringResource(Res.string.action_retry),
            onAction = onRetry,
        )
    } else {
        LoadingState(stringResource(Res.string.loading))
    }
}

@Composable
private fun Details(
    details: BookDetails,
    state: BookDetailsState,
    onRetry: () -> Unit,
    onNoteChange: (String) -> Unit,
) {
    val book = details.book
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(Spacing.medium),
    ) {
        BookCover(
            coverId = book.coverId,
            size = CoverSize.Large,
            contentDescription = stringResource(Res.string.book_cover, book.title),
            modifier = Modifier.width(160.dp),
        )
        Text(
            text = book.title,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        if (book.authors.isNotEmpty()) {
            Text(text = book.authors.joinToString(), textAlign = TextAlign.Center)
        }
        if (book.firstPublishYear != null) {
            Text(
                text = stringResource(Res.string.book_published, book.firstPublishYear.toString()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        OutlinedTextField(
            value = details.note,
            onValueChange = onNoteChange,
            label = { Text(stringResource(Res.string.note_label)) },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
        if (details.description != null) {
            Text(
                text = details.description.text ?: stringResource(Res.string.book_no_description),
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            LoadStatus(state, onRetry)
        }
    }
}
