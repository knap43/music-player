package io.github.knap43.musicplayer.ui.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first

private const val SETTLE_MS = 300L

/** Brings the item at [index] into view, a third of the way down, unless it is already fully visible. */
@OptIn(FlowPreview::class)
suspend fun LazyListState.reveal(index: Int) {
    withFrameNanos {} // let the list lay itself out first
    if (!shows(index)) scrollToItem(index, -layoutInfo.viewportSize.height / 3)
    // On the way from the Player tab the mini player slides in and may cover the item after all.
    snapshotFlow { layoutInfo.viewportSize.height }.debounce(SETTLE_MS).first()
    if (!shows(index)) animateScrollToItem(index, -layoutInfo.viewportSize.height / 3)
}

private fun LazyListState.shows(index: Int): Boolean {
    val layout = layoutInfo
    return layout.visibleItemsInfo.any {
        it.index == index && it.offset >= layout.viewportStartOffset && it.offset + it.size <= layout.viewportEndOffset
    }
}
