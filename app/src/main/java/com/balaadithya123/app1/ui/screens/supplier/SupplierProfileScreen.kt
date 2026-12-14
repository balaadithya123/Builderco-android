package com.balaadithya123.app1.ui.screens.supplier

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.remote.*
import com.balaadithya123.app1.data.seed.*
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.components.LocalContactGate
import com.balaadithya123.app1.ui.components.RatingReviewSheet
import com.balaadithya123.app1.ui.components.design.*
import com.balaadithya123.app1.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupplierProfileScreen(
    supplierId: String,
    pincode: String,
    data: PersistedAppData,
    onBack: () -> Unit,
    onAddRating: (String, String, Int, String) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gate = LocalContactGate.current
    val supplier = remember(data.suppliers, supplierId) {
        data.suppliers.find { it.id == supplierId }
    } ?: return

    val quantities = remember { mutableStateMapOf<String, Int>() }
    val selectedPairs = supplier.products.mapNotNull { product ->
        val qty = quantities[product.id] ?: 0
        if (qty > 0) product to qty else null
    }
    val hasSelection = selectedPairs.isNotEmpty()

    val pin = pincode.trim()
    val validPin = MaterialsLogic.isValidPincode(pin)
    val deliversToPin = validPin && MaterialsLogic.supplierCoversPincode(supplier, pin)
    var showRatingSheet by remember { mutableStateOf(false) }
    val supplierReviews = remember(data.ratingReviews, supplier.id) {
        data.ratingReviews.filter { it.targetType == "supplier" && it.targetId == supplier.id }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BcTopBar(
                title = "Supplier profile",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                SupplierHeaderCard(
                    supplier = supplier,
                    pincode = pin,
                    validPincode = validPin,
                    deliversToPincode = deliversToPin,
                    modifier = Modifier
                        .widthIn(max = BcContentMaxWidth)
                        .fillMaxWidth()
                )
            }
            item {
                Surface(
                    modifier = Modifier.widthIn(max = BcContentMaxWidth).fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = BcCardShape
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { showRatingSheet = true }.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("★ ${"%.1f".format(supplier.rating)} · ${supplier.reviewsCount} reviews",
                            fontWeight = FontWeight.Bold, color = BrandOrange)
                    }
                }
            }

            item {
                Text(
                    text = "Items",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .widthIn(max = BcContentMaxWidth)
                        .fillMaxWidth()
                )
            }

            items(supplier.products, key = { it.id }) { product ->
                val qty = quantities[product.id] ?: 0
                SupplierItemRow(
                    product = product,
                    quantity = qty,
                    onDecrease = { if (qty > 0) quantities[product.id] = qty - 1 },
                    onIncrease = { quantities[product.id] = qty + 1 },
                    modifier = Modifier
                        .widthIn(max = BcContentMaxWidth)
                        .fillMaxWidth()
                )
            }

            item {
                Text(
                    text = if (hasSelection) {
                        "Your selection is ready. Send it on WhatsApp to confirm today's rate and delivery."
                    } else {
                        "Set a quantity to request a quote. Prices are indicative and refreshed by the depot."
                    },
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .widthIn(max = BcContentMaxWidth)
                        .fillMaxWidth()
                )
            }

            item(key = "supplier_actions") {
                BcActionRow(
                    onCall = { IntentActions.dialWorker(context, supplier.phone) },
                    onWhatsApp = {
                        val message = MaterialsLogic.buildQuoteMessage(supplier, selectedPairs, pin)
                        IntentActions.openWhatsApp(context, supplier.phone, message)
                    },
                    callLabel = "Call",
                    whatsAppLabel = "Get quote",
                    whatsAppEnabled = hasSelection,
                    callTestTag = "supplier_call_button",
                    whatsAppTestTag = "supplier_whatsapp_quote_button",
                    modifier = Modifier
                        .widthIn(max = BcContentMaxWidth)
                        .fillMaxWidth()
                )
            }
        }
    }
    if (showRatingSheet) {
        RatingReviewSheet(
            targetName = supplier.name,
            reviews = supplierReviews,
            isAuthenticated = data.authSession != null,
            onDismiss = { showRatingSheet = false },
            onSubmit = { rating, feedback ->
                onAddRating("supplier", supplier.id, rating, feedback)
            },
            onRequestSignIn = { gate.requireSignIn("leave a rating") }
        )
    }
}

@Composable
private fun SupplierHeaderCard(
    supplier: Supplier,
    pincode: String,
    validPincode: Boolean,
    deliversToPincode: Boolean,
    modifier: Modifier = Modifier
) {
    BcCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = supplier.name,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                lineHeight = 27.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            BcRating(supplier.rating.toString())

            Text(
                text = "${supplier.category} · ${supplier.area}, ${supplier.city} · Delivers ${supplier.deliveryRadiusKm} km",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = supplier.description,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            when {
                deliversToPincode -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = VerifiedEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Delivers to $pincode",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VerifiedEmerald
                    )
                }

                validPincode -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = WarningAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "$pincode is outside the usual delivery radius",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WarningAmber
                    )
                }

                else -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalShipping,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Delivers within ${supplier.deliveryRadiusKm} km of ${supplier.area}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SupplierItemRow(
    product: SupplierProduct,
    quantity: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stale = MaterialsLogic.isPriceStale(product.priceUpdatedAt)

    BcCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (product.indicativePrice != null) {
                    BcPrice(
                        amount = PassbookLogic.formatRupees(product.indicativePrice),
                        unit = "/${product.unit}",
                        numberSize = 20
                    )
                } else {
                    Text(
                        text = "Quote on request",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (stale) {
                    Spacer(modifier = Modifier.height(8.dp))
                    BcPill("Older quote (>14d)", tone = BcTone.Accent)
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onDecrease,
                    enabled = quantity > 0,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("supplier_item_decrease_${product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RemoveCircleOutline,
                        contentDescription = "Decrease ${product.name} quantity",
                        tint = if (quantity > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
                Text(
                    text = quantity.toString(),
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.widthIn(min = 28.dp)
                )
                IconButton(
                    onClick = onIncrease,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("supplier_item_increase_${product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddCircleOutline,
                        contentDescription = "Increase ${product.name} quantity",
                        tint = BrandOrange
                    )
                }
            }
        }
    }
}
