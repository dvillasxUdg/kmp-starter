package com.dvx.kmpstarter.books

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dvx.kmpstarter.designsystem.AppIconButton
import com.dvx.kmpstarter.designsystem.AppIcons
import com.dvx.kmpstarter.designsystem.AppScaffold
import com.dvx.kmpstarter.designsystem.LoadingState
import com.dvx.kmpstarter.designsystem.MessageState
import com.dvx.kmpstarter.designsystem.SearchField
import com.dvx.kmpstarter.designsystem.SectionTitle
import com.dvx.kmpstarter.designsystem.Spacing
import com.dvx.kmpstarter.shared.resources.Res
import com.dvx.kmpstarter.shared.resources.action_clear
import com.dvx.kmpstarter.shared.resources.action_retry
import com.dvx.kmpstarter.shared.resources.action_settings
import com.dvx.kmpstarter.shared.resources.home_title
import com.dvx.kmpstarter.shared.resources.library_title
import com.dvx.kmpstarter.shared.resources.loading
import com.dvx.kmpstarter.shared.resources.search_empty
import com.dvx.kmpstarter.shared.resources.search_hint
import com.dvx.kmpstarter.shared.resources.search_saved
import com.dvx.kmpstarter.shared.resources.search_start
import org.jetbrains.compose.resources.stringResource

@Composable
fun SearchScreen(
    query: String,
    state: SearchState,
    library: List<Book>,
    onQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onLoadNextPage: () -> Unit,
    onOpenBook: (String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    AppScaffold(
        title = stringResource(Res.string.home_title),
        actions = {
            AppIconButton(
                icon = AppIcons.settings,
                contentDescription = stringResource(Res.string.action_settings),
                onClick = onOpenSettings,
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            SearchField(
                value = query,
                onValueChange = onQueryChange,
                label = stringResource(Res.string.search_hint),
                clearDescription = stringResource(Res.string.action_clear),
                modifier = Modifier.padding(horizontal = Spacing.medium, vertical = Spacing.small),
            )
            when (state) {
                SearchState.Start -> {
                    Library(library, onOpenBook)
                }

                SearchState.Loading -> {
                    LoadingState(stringResource(Res.string.loading))
                }

                is SearchState.Empty -> {
                    MessageState(stringResource(Res.string.search_empty, state.query))
                }

                is SearchState.Failed -> {
                    MessageState(
                        message = state.error.message(),
                        actionLabel = stringResource(Res.string.action_retry),
                        onAction = onRetry,
                    )
                }

                is SearchState.Results -> {
                    BookList(state, onRetry, onLoadNextPage, onOpenBook)
                }
            }
        }
    }
}

@Composable
private fun Library(
    books: List<Book>,
    onOpenBook: (String) -> Unit,
) {
    if (books.isEmpty()) {
        MessageState(stringResource(Res.string.search_start))
        return
    }
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item { SectionTitle(stringResource(Res.string.library_title)) }
        items(items = books, key = { it.id }) { book ->
            BookRow(book = book, onClick = { onOpenBook(book.id) })
        }
    }
}

@Composable
private fun BookList(
    state: SearchState.Results,
    onRetry: () -> Unit,
    onLoadNextPage: () -> Unit,
    onOpenBook: (String) -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        if (state.isOutdated) {
            item {
                MessageState(
                    message = stringResource(Res.string.search_saved),
                    actionLabel = stringResource(Res.string.action_retry),
                    onAction = onRetry,
                )
            }
        }
        items(items = state.books, key = { it.id }) { book ->
            BookRow(book = book, onClick = { onOpenBook(book.id) })
        }
        if (state.nextPageError != null) {
            item {
                MessageState(
                    message = state.nextPageError.message(),
                    actionLabel = stringResource(Res.string.action_retry),
                    onAction = onLoadNextPage,
                )
            }
        } else if (state.hasMore && !state.isOutdated) {
            item {
                // Este elemento solo existe al llegar al final de la lista.
                LaunchedEffect(state.page, state.isLoadingMore) {
                    if (!state.isLoadingMore) onLoadNextPage()
                }
                LoadingState(stringResource(Res.string.loading))
            }
        }
    }
}

@Composable
private fun BookRow(
    book: Book,
    onClick: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = Spacing.medium, vertical = Spacing.small),
    ) {
        BookCover(
            coverId = book.coverId,
            size = CoverSize.Medium,
            contentDescription = null,
            modifier = Modifier.width(56.dp),
        )
        Column {
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val summary = listOfNotNull(book.authors.firstOrNull(), book.firstPublishYear?.toString())
            if (summary.isNotEmpty()) {
                Text(
                    text = summary.joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
