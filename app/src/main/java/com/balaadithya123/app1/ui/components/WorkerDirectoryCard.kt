package com.balaadithya123.app1.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.balaadithya123.app1.data.model.Worker
import com.balaadithya123.app1.ui.components.design.BcWorkerRow

/**
 * Shared worker row used by Home, Search and Saved. The visual implementation now
 * lives in the Quiet Workshop design system so every directory list matches.
 */
@Composable
fun WorkerDirectoryCard(
    worker: Worker,
    onOpen: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier,
    highlight: String? = null,
    testTagPrefix: String = "worker_card"
) {
    BcWorkerRow(
        worker = worker,
        onOpen = onOpen,
        onCall = onCall,
        onWhatsApp = onWhatsApp,
        modifier = modifier,
        highlight = highlight,
        testTagPrefix = testTagPrefix
    )
}
