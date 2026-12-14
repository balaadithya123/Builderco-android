package com.balaadithya123.app1.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.balaadithya123.app1.data.model.RatingReview
import com.balaadithya123.app1.ui.theme.BrandOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatingReviewSheet(
    targetName: String,
    reviews: List<RatingReview>,
    isAuthenticated: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit,
    onRequestSignIn: () -> Unit = {}
) {
    var selectedRating by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("") }
    var showAddRating by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Ratings for $targetName", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (reviews.isEmpty()) {
                Text("No written reviews yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 180.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(reviews.asReversed().take(10), key = { it.id }) { review ->
                        Text("${"★".repeat(review.rating)}  ${review.feedback.ifBlank { "Rated without feedback" }}",
                            color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            TextButton(
                onClick = {
                    if (isAuthenticated) showAddRating = true else onRequestSignIn()
                },
                modifier = Modifier.testTag("add_rating_button")
            ) {
                Text("Add rating")
            }
            if (showAddRating) {
                Text("Leave a rating", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..5).forEach { value ->
                        IconButton(onClick = { selectedRating = value }) {
                            Icon(Icons.Rounded.Star, contentDescription = "$value stars",
                                tint = if (value <= selectedRating) BrandOrange else Color.LightGray)
                        }
                    }
                }
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    label = { Text("Feedback (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                Button(
                    onClick = { onSubmit(selectedRating, feedback); onDismiss() },
                    enabled = selectedRating > 0,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save rating") }
            }
        }
    }
}
