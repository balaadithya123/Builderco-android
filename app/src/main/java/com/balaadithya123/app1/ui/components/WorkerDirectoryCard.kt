package com.balaadithya123.app1.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.balaadithya123.app1.data.model.Worker
import com.balaadithya123.app1.ui.components.design.BcWorkerRow

/**
 * Shared worker card used by Search. The visual implementation lives in the
 * prototype design system so every directory list matches Home.
 */
@Composable
fun WorkerDirectoryCard(
    worker: Worker,
    onOpen: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier,
    highlight: String? = null,
    testTagPrefix: String = "worker_card",
    saved: Boolean = false,
    onToggleSave: (() -> Unit)? = null,
    onOpenRating: (() -> Unit)? = null
) {
    BcWorkerRow(
        worker = worker,
        onOpen = onOpen,
        onCall = onCall,
        onWhatsApp = onWhatsApp,
        modifier = modifier,
        highlight = highlight,
        testTagPrefix = testTagPrefix,
        saved = saved,
        onToggleSave = onToggleSave,
        onOpenRating = onOpenRating
    )
}
