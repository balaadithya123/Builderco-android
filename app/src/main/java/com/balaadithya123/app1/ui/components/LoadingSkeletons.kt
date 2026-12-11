package com.balaadithya123.app1.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.balaadithya123.app1.ui.components.design.BcCardShape
import com.balaadithya123.app1.ui.components.design.BcSkeleton

/**
 * Placeholder shown while the persisted session is being restored on launch.
 * Mirrors the Home layout so there is no logo/spinner "black page" flash.
 */
@Composable
fun BcHomeSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Brand + language/location/profile pills.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BcSkeleton(modifier = Modifier.width(132.dp), height = 30.dp, shape = RoundedCornerShape(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                BcSkeleton(modifier = Modifier.width(52.dp), height = 32.dp, shape = RoundedCornerShape(999.dp))
                BcSkeleton(modifier = Modifier.width(84.dp), height = 32.dp, shape = RoundedCornerShape(999.dp))
                BcSkeleton(modifier = Modifier.size(34.dp), height = 34.dp, shape = CircleShape)
            }
        }

        // Hero heading.
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BcSkeleton(modifier = Modifier.fillMaxWidth(0.62f), height = 30.dp, shape = RoundedCornerShape(8.dp))
            BcSkeleton(modifier = Modifier.fillMaxWidth(0.46f), height = 30.dp, shape = RoundedCornerShape(8.dp))
            BcSkeleton(modifier = Modifier.fillMaxWidth(0.9f), height = 16.dp)
        }

        // Search field.
        BcSkeleton(
            modifier = Modifier.fillMaxWidth(),
            height = 58.dp,
            shape = RoundedCornerShape(16.dp)
        )

        // Category chips.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) {
                BcSkeleton(modifier = Modifier.weight(1f), height = 40.dp, shape = RoundedCornerShape(999.dp))
            }
        }

        // Section title.
        BcSkeleton(modifier = Modifier.width(190.dp), height = 22.dp, shape = RoundedCornerShape(6.dp))

        // Pro cards.
        repeat(2) {
            BcHomeCardSkeleton()
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun BcHomeCardSkeleton() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp),
        shape = BcCardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                BcSkeleton(modifier = Modifier.size(48.dp), height = 48.dp, shape = CircleShape)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BcSkeleton(modifier = Modifier.fillMaxWidth(0.55f), height = 18.dp)
                    BcSkeleton(modifier = Modifier.fillMaxWidth(0.8f), height = 14.dp)
                    BcSkeleton(modifier = Modifier.fillMaxWidth(0.4f), height = 14.dp)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BcSkeleton(modifier = Modifier.width(96.dp), height = 28.dp, shape = RoundedCornerShape(6.dp))
                BcSkeleton(modifier = Modifier.width(108.dp), height = 26.dp, shape = RoundedCornerShape(999.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BcSkeleton(modifier = Modifier.weight(1f), height = 48.dp, shape = RoundedCornerShape(12.dp))
                BcSkeleton(modifier = Modifier.weight(1f), height = 48.dp, shape = RoundedCornerShape(12.dp))
            }
        }
    }
}

/**
 * Generic list skeleton for the worker/agency dashboards while their first
 * payload loads. Use inside the existing LazyColumn when data is still empty.
 */
@Composable
fun BcDashboardSkeleton(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    rows: Int = 3
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BcSkeleton(modifier = Modifier.fillMaxWidth(0.42f), height = 28.dp, shape = RoundedCornerShape(8.dp))
        BcSkeleton(modifier = Modifier.fillMaxWidth(), height = 92.dp, shape = BcCardShape)
        repeat(rows) {
            BcSkeleton(modifier = Modifier.fillMaxWidth(), height = 78.dp, shape = BcCardShape)
        }
    }
}
