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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.balaadithya123.app1.ui.components.design.BcCardShape
import com.balaadithya123.app1.ui.components.design.BcProCardSkeleton
import com.balaadithya123.app1.ui.components.design.BcSkeleton

/**
 * Placeholder shown while the persisted session is being restored on launch.
 * Mirrors the redesigned Home layout: header, hero, search + filter, the 4x2
 * service grid, the same-day banner, the 2x2 materials grid, sort tabs and a
 * professional card, so nothing jumps when the real data lands.
 */
@Composable
fun BcHomeSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Brand + language/location/profile controls.
        Row(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BcSkeleton(modifier = Modifier.size(34.dp), height = 34.dp, shape = RoundedCornerShape(10.dp))
                BcSkeleton(modifier = Modifier.width(78.dp), height = 18.dp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                BcSkeleton(modifier = Modifier.size(44.dp), height = 44.dp, shape = CircleShape)
                BcSkeleton(modifier = Modifier.width(104.dp), height = 44.dp, shape = RoundedCornerShape(22.dp))
                BcSkeleton(modifier = Modifier.size(44.dp), height = 44.dp, shape = CircleShape)
            }
        }

        // Hero heading + subtitle.
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BcSkeleton(modifier = Modifier.fillMaxWidth(0.66f), height = 34.dp, shape = RoundedCornerShape(8.dp))
            BcSkeleton(modifier = Modifier.fillMaxWidth(0.5f), height = 34.dp, shape = RoundedCornerShape(8.dp))
            BcSkeleton(modifier = Modifier.fillMaxWidth(0.78f), height = 15.dp)
            BcSkeleton(modifier = Modifier.fillMaxWidth(0.52f), height = 15.dp)
        }

        // Search pill + accent filter square.
        Row(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BcSkeleton(modifier = Modifier.weight(1f), height = 56.dp, shape = RoundedCornerShape(28.dp))
            BcSkeleton(modifier = Modifier.size(56.dp), height = 56.dp, shape = RoundedCornerShape(20.dp))
        }

        // "Explore services" grid.
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BcSkeleton(modifier = Modifier.width(168.dp), height = 21.dp)
                BcSkeleton(modifier = Modifier.width(58.dp), height = 14.dp)
            }
            repeat(2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(4) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BcSkeleton(modifier = Modifier.size(64.dp), height = 64.dp, shape = RoundedCornerShape(22.dp))
                            BcSkeleton(modifier = Modifier.width(48.dp), height = 12.dp)
                        }
                    }
                }
            }
        }

        // Same-day banner.
        BcSkeleton(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth(),
            height = 186.dp,
            shape = RoundedCornerShape(28.dp)
        )

        // Materials & suppliers.
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BcSkeleton(modifier = Modifier.width(196.dp), height = 21.dp)
            BcSkeleton(modifier = Modifier.width(214.dp), height = 14.dp)
            repeat(2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(2) {
                        BcSkeleton(
                            modifier = Modifier.weight(1f),
                            height = 74.dp,
                            shape = BcCardShape
                        )
                    }
                }
            }
        }

        // Professionals heading + sort tabs.
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BcSkeleton(modifier = Modifier.width(196.dp), height = 21.dp)
                BcSkeleton(modifier = Modifier.width(58.dp), height = 14.dp)
            }
            BcSkeleton(modifier = Modifier.fillMaxWidth(), height = 52.dp, shape = RoundedCornerShape(28.dp))
        }

        // Professional card, same silhouette as the real one.
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
        ) {
            BcProCardSkeleton()
        }
        Spacer(modifier = Modifier.height(8.dp))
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
