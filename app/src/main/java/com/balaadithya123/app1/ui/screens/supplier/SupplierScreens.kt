package com.balaadithya123.app1.ui.screens.supplier

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.remote.*
import com.balaadithya123.app1.data.seed.*
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.components.*
import com.balaadithya123.app1.ui.navigation.AppRoute
import com.balaadithya123.app1.ui.theme.*
import java.time.LocalDate

/** A price is stale when the supplier has not touched it in 14 days. */
private fun SupplierProduct.isStale(): Boolean {
    val updated = priceUpdatedAt ?: return true
    val date = runCatching { LocalDate.parse(updated) }.getOrNull() ?: return true
    return date.plusDays(14).isBefore(LocalDate.now())
}

private fun supplierFor(state: AppUiState): Supplier? {
    val session = state.data.authSession
    return state.data.suppliers.firstOrNull { it.id == session?.userId }
        ?: state.data.suppliers.firstOrNull {
            session != null && session.name.isNotBlank() &&
                it.contactName.equals(session.name, ignoreCase = true)
        }
}

@Composable
fun SupplierDashboardScreen(
    state: AppUiState,
    onRefresh: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val supplier = remember(state.data.suppliers, state.data.authSession) { supplierFor(state) }
    val products = supplier?.products.orEmpty()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PortalTopAppBar(
                portalBadge = "SUPPLIER DASHBOARD",
                isRefreshing = false,
                onRefresh = onRefresh,
                refreshTestTag = "supplier_dash_refresh"
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                supplier?.name ?: "Supplier Depot",
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                            Text(
                                listOfNotNull(
                                    supplier?.category,
                                    supplier?.area?.takeIf { it.isNotBlank() },
                                    supplier?.city?.takeIf { it.isNotBlank() }
                                ).joinToString(" · ").ifBlank { "Set up your business profile" },
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if ((supplier?.rating ?: 0.0) >= 4.0) {
                            Surface(color = VerifiedEmerald.copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = VerifiedEmerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Verified", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = VerifiedEmerald)
                                }
                            }
                        }
                    }
                }
            }

            item {
                val staleCount = products.count { it.isStale() }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiCard("Quote Requests", "0", Icons.Rounded.ReceiptLong, BrandOrange, Modifier.weight(1f))
                    KpiCard("Products", "${products.size}", Icons.Rounded.Inventory2, VerifiedEmerald, Modifier.weight(1f))
                    KpiCard("Stale Prices", "$staleCount", Icons.Rounded.WarningAmber, WarningAmber, Modifier.weight(1f))
                    KpiCard(
                        "Pincodes",
                        "${supplier?.servicePincodes?.size ?: 0}",
                        Icons.Rounded.LocationOn,
                        VerifiedBlue,
                        Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Quote Requests", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    TextButton(onClick = { onNavigate(AppRoute.SupplierQuotes) }) {
                        Text("View All", color = BrandOrange, fontWeight = FontWeight.Bold)
                    }
                }
            }
            item {
                PortalEmptyCard(
                    "No quote requests yet",
                    "Customer quote requests will appear here once your catalogue is live."
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Price Board", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    TextButton(onClick = { onNavigate(AppRoute.SupplierCatalogue) }) {
                        Text("Manage", color = BrandOrange, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (products.isEmpty()) {
                item {
                    PortalEmptyCard(
                        "No products listed",
                        "Open the Catalogue tab to add your first product with price and unit."
                    )
                }
            } else {
                items(products, key = { it.id }) { product ->
                    val stale = product.isStale()
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (stale) WarningAmber.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigate(AppRoute.SupplierCatalogue) }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    "${product.unit} · ${PassbookLogic.formatRupees(product.indicativePrice ?: 0)}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = if (stale) WarningAmber.copy(alpha = 0.15f) else VerifiedEmerald.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    if (stale) "STALE" else "FRESH",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (stale) WarningAmber else VerifiedEmerald,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                ProfileCompletenessCard(
                    title = "Profile Completeness",
                    items = listOf(
                        CompletenessCheckItem("Business name", supplier?.name.isNullOrBlank().not()),
                        CompletenessCheckItem("Category", supplier?.category.isNullOrBlank().not()),
                        CompletenessCheckItem("Area & city", !supplier?.area.isNullOrBlank() && !supplier?.city.isNullOrBlank()),
                        CompletenessCheckItem("Delivery pincodes", supplier?.servicePincodes?.isNotEmpty() == true),
                        CompletenessCheckItem("Contact phone", (supplier?.phone?.length ?: 0) >= 10),
                        CompletenessCheckItem("Products", products.isNotEmpty())
                    ),
                    actionLabel = "Edit Profile",
                    actionTestTag = "supplier_edit_profile",
                    onActionClick = { onNavigate(AppRoute.SupplierBusinessProfile) }
                )
            }
        }
    }
}

@Composable
fun SupplierCatalogueScreen(
    state: AppUiState,
    onRefresh: () -> Unit,
    onSaveProduct: (productId: String?, name: String, unit: String, price: Int?) -> Unit,
    onDeleteProduct: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val supplier = remember(state.data.suppliers, state.data.authSession) { supplierFor(state) }
    val products = supplier?.products.orEmpty()

    var showDialog by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var productName by remember { mutableStateOf("") }
    var productUnit by remember { mutableStateOf("bag") }
    var productPrice by remember { mutableStateOf("") }

    fun openEditor(product: SupplierProduct?) {
        editingId = product?.id
        productName = product?.name.orEmpty()
        productUnit = product?.unit?.ifBlank { "bag" } ?: "bag"
        productPrice = product?.indicativePrice?.toString().orEmpty()
        showDialog = true
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PortalTopAppBar(
                portalBadge = "CATALOGUE",
                isRefreshing = false,
                onRefresh = onRefresh,
                refreshTestTag = "supplier_catalogue_refresh"
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { openEditor(null) },
                containerColor = BrandOrange,
                contentColor = OnAccentInk,
                modifier = Modifier.testTag("supplier_add_product_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Product", fontWeight = FontWeight.Bold)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Products", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    "Manage your listings, prices and availability",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (products.isEmpty()) {
                item {
                    PortalEmptyCard(
                        "No products yet",
                        "Tap Add Product to list your first item with a name, unit and price."
                    )
                }
            } else {
                items(products, key = { it.id }) { product ->
                    val stale = product.isStale()
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (stale) WarningAmber.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(product.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        "${product.unit} · ${PassbookLogic.formatRupees(product.indicativePrice ?: 0)}",
                                        fontSize = 13.sp,
                                        color = BrandOrange,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (stale) {
                                    Surface(color = WarningAmber.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            "STALE >14d",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = WarningAmber,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                "Last updated: ${product.priceUpdatedAt ?: "unknown"}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { openEditor(product) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Edit Price", fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = { onDeleteProduct(product.id) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRose)
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Delete", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editingId == null) "Add Product" else "Edit Product", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = productName,
                        onValueChange = { productName = it },
                        label = { Text("Product name") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = productUnit,
                            onValueChange = { productUnit = it },
                            label = { Text("Unit (bag, tonne…)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = productPrice,
                            onValueChange = { productPrice = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Price ₹") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                    Text(
                        "Prices older than 14 days are flagged as stale on the dashboard.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveProduct(editingId, productName.trim(), productUnit.trim(), productPrice.toIntOrNull())
                        showDialog = false
                    },
                    enabled = productName.isNotBlank() && productUnit.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange, contentColor = OnAccentInk)
                ) {
                    Text(if (editingId == null) "Add" else "Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun SupplierQuotesScreen(
    state: AppUiState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    SupplierScaffold(
        badge = "QUOTES",
        onRefresh = onRefresh,
        refreshTestTag = "supplier_quotes_refresh",
        modifier = modifier
    ) {
        item {
            Text("Quote Requests", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(
                "Customer requests for your products",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            PortalEmptyCard(
                "No quote requests yet",
                "When customers request quotes for your products they will appear here, with status updates and direct contact."
            )
        }
    }
}

@Composable
fun SupplierBusinessProfileScreen(
    state: AppUiState,
    onSaveProfile: (
        name: String,
        category: String,
        area: String,
        city: String,
        pincodes: String,
        contactName: String,
        phone: String,
        description: String,
        deliveryRadiusKm: Int
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val supplier = remember(state.data.suppliers, state.data.authSession) { supplierFor(state) }

    var name by remember(supplier) { mutableStateOf(supplier?.name.orEmpty()) }
    var category by remember(supplier) { mutableStateOf(supplier?.category ?: "Cement") }
    var area by remember(supplier) { mutableStateOf(supplier?.area.orEmpty()) }
    var city by remember(supplier) { mutableStateOf(supplier?.city.orEmpty()) }
    var pincodes by remember(supplier) { mutableStateOf(supplier?.servicePincodes?.joinToString(", ").orEmpty()) }
    var contactName by remember(supplier) { mutableStateOf(supplier?.contactName.orEmpty()) }
    var phone by remember(supplier) { mutableStateOf(supplier?.phone.orEmpty()) }
    var deliveryRadius by remember(supplier) { mutableStateOf((supplier?.deliveryRadiusKm ?: 20).toString()) }
    var description by remember(supplier) { mutableStateOf(supplier?.description.orEmpty()) }

    val formValid = name.isNotBlank() && ContactValidation.isValidMobile(phone)

    SupplierScaffold(
        badge = "BUSINESS PROFILE",
        onRefresh = {},
        refreshTestTag = "supplier_profile_refresh",
        modifier = modifier
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Business Details", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Depot / Business Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Material Category") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = area,
                            onValueChange = { area = it },
                            label = { Text("Area") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("City") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    OutlinedTextField(
                        value = pincodes,
                        onValueChange = { pincodes = it },
                        label = { Text("Service Pincodes (comma-separated)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = contactName,
                        onValueChange = { contactName = it },
                        label = { Text("Contact Person") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = ContactValidation.sanitizeMobileInput(it) },
                        label = { Text("10-digit Phone") },
                        singleLine = true,
                        isError = phone.isNotBlank() && !ContactValidation.isValidMobile(phone),
                        supportingText = {
                            Text(
                                if (phone.isNotBlank() && !ContactValidation.isValidMobile(phone)) {
                                    "Enter the full 10-digit number"
                                } else {
                                    "Digits only, no +91"
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = deliveryRadius,
                        onValueChange = { deliveryRadius = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Delivery Radius (km)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onSaveProfile(
                                name,
                                category,
                                area,
                                city,
                                pincodes,
                                contactName,
                                phone,
                                description,
                                deliveryRadius.toIntOrNull() ?: 20
                            )
                        },
                        enabled = formValid,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange, contentColor = OnAccentInk),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("supplier_save_profile_button")
                    ) {
                        Text("Save Changes", fontWeight = FontWeight.Bold)
                    }
                    if (!formValid) {
                        Text(
                            "Add a business name and a valid 10-digit phone to save.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Verification", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            "Verified suppliers rank higher in search and win more quotes.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    if ((supplier?.rating ?: 0.0) >= 4.0) {
                        Surface(color = VerifiedEmerald.copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                "Verified",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = VerifiedEmerald,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    } else {
                        Surface(color = WarningAmber.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                "Pending",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = WarningAmber,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SupplierScaffold(
    badge: String,
    onRefresh: () -> Unit,
    refreshTestTag: String,
    modifier: Modifier = Modifier,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PortalTopAppBar(
                portalBadge = badge,
                isRefreshing = false,
                onRefresh = onRefresh,
                refreshTestTag = refreshTestTag
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(92.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            Text(
                value,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = color
            )
            Text(
                title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
