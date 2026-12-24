package com.dvx.kmpstarter.books

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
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
import com.dvx.kmpstarter.network.ApiResult
import com.dvx.kmpstarter.shared.resources.Res
import com.dvx.kmpstarter.shared.resources.action_back
import com.dvx.kmpstarter.shared.resources.action_retry
import com.dvx.kmpstarter.shared.resources.book_cover
import com.dvx.kmpstarter.shared.resources.book_no_description
import com.dvx.kmpstarter.shared.resources.book_published
import com.dvx.kmpstarter.shared.resources.loading
import org.jetbrains.compose.resources.stringResource

@Composable
fun BookDetailsScreen(
    state: ApiResult<BookDetails>?,
    onRetry: () -> Unit,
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
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(padding),
        ) {
            when (state) {
                null -> {
                    LoadingState(stringResource(Res.string.loading))
                }

                is ApiResult.Failure -> {
                    MessageState(
                        message = state.error.message(),
                        actionLabel = stringResource(Res.string.action_retry),
                        onAction = onRetry,
                    )
                }

                is ApiResult.Success -> {
                    Details(state.value)
                }
            }
        }
    }
}

@Composable
private fun Details(details: BookDetails) {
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
        Text(
            text = details.description ?: stringResource(Res.string.book_no_description),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
