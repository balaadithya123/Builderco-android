package com.balaadithya123.app1.ui.screens.supplier

import com.balaadithya123.app1.ui.design.riseItems
import com.balaadithya123.app1.ui.design.riseItem
import com.balaadithya123.app1.ui.design.BcPillFab
import com.balaadithya123.app1.ui.design.BcGlassButton
import com.balaadithya123.app1.ui.design.BcButton
import com.balaadithya123.app1.R
import androidx.compose.ui.res.vectorResource
import com.balaadithya123.app1.ui.design.LocalBarClearance
import com.balaadithya123.app1.ui.design.ThemeSetting
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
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
import com.balaadithya123.app1.ui.components.design.*
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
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
        containerColor = Color.Transparent,
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp + LocalBarClearance.current),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            riseItem(0) {
                BcCard {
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
                                fontFamily = DisplayFontFamily,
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
                            BcPill("Verified", tone = BcTone.Trust)
                        }
                    }
                }
            }

            riseItem(1) {
                val staleCount = products.count { it.isStale() }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BcStatTile(
                        value = "0",
                        label = "Quote Requests",
                        icon = Icons.Rounded.ReceiptLong,
                        modifier = Modifier.weight(1f)
                    )
                    BcStatTile(
                        value = "${products.size}",
                        label = "Products",
                        icon = Icons.Rounded.Inventory2,
                        modifier = Modifier.weight(1f)
                    )
                    BcStatTile(
                        value = "$staleCount",
                        label = "Stale Prices",
                        icon = Icons.Rounded.WarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                    BcStatTile(
                        value = "${supplier?.servicePincodes?.size ?: 0}",
                        label = "Pincodes",
                        icon = Icons.Rounded.LocationOn,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            riseItem(2) {
                BcSectionHeading(
                    title = "Quote Requests",
                    actionLabel = "View all",
                    onAction = { onNavigate(AppRoute.SupplierQuotes) }
                )
            }
            riseItem(3) {
                PortalEmptyCard(
                    "No quote requests yet",
                    "Customer quote requests will appear here once your catalogue is live."
                )
            }

            riseItem(4) {
                BcSectionHeading(
                    title = "Price board",
                    actionLabel = "Manage",
                    onAction = { onNavigate(AppRoute.SupplierCatalogue) }
                )
            }

            if (products.isEmpty()) {
                riseItem(5) {
                    PortalEmptyCard(
                        "No products listed",
                        "Open the Catalogue tab to add your first product with price and unit."
                    )
                }
            } else {
                riseItems(products, key = { it.id }) { product ->
                    val stale = product.isStale()
                    BcCard(
                        modifier = Modifier.clickable { onNavigate(AppRoute.SupplierCatalogue) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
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
                            BcPill(
                                text = if (stale) "Stale" else "Fresh",
                                tone = if (stale) BcTone.Accent else BcTone.Trust
                            )
                        }
                    }
                }
            }

            riseItem(6) {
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
        containerColor = Color.Transparent,
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        topBar = {
            PortalTopAppBar(
                portalBadge = "CATALOGUE",
                isRefreshing = false,
                onRefresh = onRefresh,
                refreshTestTag = "supplier_catalogue_refresh"
            )
        },
        floatingActionButton = {
            BcPillFab(
                onClick = { openEditor(null) },
                containerColor = BrandOrange,
                contentColor = OnAccentInk,
                modifier = Modifier
                    .padding(bottom = LocalBarClearance.current)
                    .testTag("supplier_add_product_fab")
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp + LocalBarClearance.current),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            riseItem(0) {
                BcSectionHeading(
                    title = "Products",
                    subtitle = "Manage your listings, prices and availability"
                )
            }

            if (products.isEmpty()) {
                riseItem(1) {
                    PortalEmptyCard(
                        "No products yet",
                        "Tap Add Product to list your first item with a name, unit and price."
                    )
                }
            } else {
                riseItems(products, key = { it.id }) { product ->
                    val stale = product.isStale()
                    BcCard {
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
                                    BcPrice(
                                        amount = PassbookLogic.formatRupees(product.indicativePrice ?: 0),
                                        unit = "/${product.unit}",
                                        numberSize = 18,
                                        color = BrandOrange
                                    )
                                }
                                if (stale) {
                                    BcPill("Stale >14d", tone = BcTone.Accent)
                                }
                            }
                            Text(
                                "Last updated: ${product.priceUpdatedAt ?: "unknown"}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BcGlassButton(
                                    onClick = { openEditor(product) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Edit Price", fontSize = 12.sp)
                                }
                                BcGlassButton(
                                    onClick = { onDeleteProduct(product.id) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(ImageVector.vectorResource(R.drawable.ph_trash_regular), contentDescription = null, tint = DangerRose, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Delete", color = DangerRose, fontSize = 12.sp)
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
                    BcFormField(
                        value = productName,
                        onValueChange = { productName = it },
                        label = "Product name",
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BcFormField(
                            value = productUnit,
                            onValueChange = { productUnit = it },
                            label = "Unit (bag, tonne…)",
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        BcFormField(
                            value = productPrice,
                            onValueChange = { productPrice = it.filter { ch -> ch.isDigit() } },
                            label = "Price ₹",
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
                BcButton(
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
        riseItem(0) {
            BcSectionHeading(
                title = "Quote requests",
                subtitle = "Customer requests for your products"
            )
        }
        riseItem(1) {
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
    onSignOut: () -> Unit,
    onVerifyPhone: () -> Unit = {},
    onSaveProfile: (
        name: String,
        category: String,
        addressLine1: String,
        addressLine2: String,
        area: String,
        city: String,
        state: String,
        postalPincode: String,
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
    var addressLine1 by remember(supplier) { mutableStateOf(supplier?.addressLine1.orEmpty()) }
    var addressLine2 by remember(supplier) { mutableStateOf(supplier?.addressLine2.orEmpty()) }
    var stateName by remember(supplier) { mutableStateOf(supplier?.state.orEmpty()) }
    var postalPincode by remember(supplier) { mutableStateOf(supplier?.postalPincode.orEmpty()) }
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
        riseItem(0) { BcCard { ThemeSetting(Modifier.padding(16.dp)) } }
        riseItem(2) {
            BcSolidButton(
                label = LocalAppStrings.current.signOutButton,
                icon = Icons.Rounded.Logout,
                onClick = onSignOut,
                container = DangerRose.copy(alpha = 0.12f),
                content = DangerRose,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("supplier_sign_out_button")
            )
        }

        riseItem(0) {
            BcCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BcSectionHeading(title = "Business details")

                    BcFormField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Depot / Business Name",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    BcFormField(
                        value = category,
                        onValueChange = { category = it },
                        label = "Material Category",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BcFormField(
                            value = area,
                            onValueChange = { area = it },
                            label = "Area",
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        BcFormField(
                            value = city,
                            onValueChange = { city = it },
                            label = "City",
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    BcFormField(
                        value = addressLine1,
                        onValueChange = { addressLine1 = it },
                        label = "Shop / Street Address",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    BcFormField(
                        value = addressLine2,
                        onValueChange = { addressLine2 = it },
                        label = "Landmark (optional)",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BcFormField(
                            value = stateName,
                            onValueChange = { stateName = it },
                            label = "State",
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        BcFormField(
                            value = postalPincode,
                            onValueChange = { postalPincode = it.filter { ch -> ch.isDigit() }.take(6) },
                            label = "PIN Code",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = postalPincode.isNotBlank() && postalPincode.length != 6,
                            supportingText = if (postalPincode.isNotBlank() && postalPincode.length != 6) {
                                "Use a six-digit pincode."
                            } else null,
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    BcFormField(
                        value = pincodes,
                        onValueChange = { pincodes = it },
                        label = "Service Pincodes (comma-separated)",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    BcFormField(
                        value = contactName,
                        onValueChange = { contactName = it },
                        label = "Contact Person",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    BcFormField(
                        value = phone,
                        onValueChange = { phone = ContactValidation.sanitizeMobileInput(it) },
                        label = "10-digit Phone",
                        singleLine = true,
                        isError = phone.isNotBlank() && !ContactValidation.isValidMobile(phone),
                        supportingText = if (phone.isNotBlank() && !ContactValidation.isValidMobile(phone)) {
                            "Enter the full 10-digit number"
                        } else {
                            "Digits only, no +91"
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    BcFormField(
                        value = deliveryRadius,
                        onValueChange = { deliveryRadius = it.filter { ch -> ch.isDigit() } },
                        label = "Delivery Radius (km)",
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    BcFormField(
                        value = description,
                        onValueChange = { description = it },
                        label = "Description",
                        singleLine = false,
                        minHeight = 96.dp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    VerifyPhoneRow(
                        phone = state.data.userProfile?.phone ?: supplier?.phone.orEmpty(),
                        verified = state.data.userProfile?.phoneVerified ?: false,
                        onVerify = onVerifyPhone
                    )

                    BcButton(
                        onClick = {
                            onSaveProfile(
                                name,
                                category,
                                addressLine1,
                                addressLine2,
                                area,
                                city,
                                stateName,
                                postalPincode,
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

        riseItem(1) {
            BcCard {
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
                        BcPill("Verified", tone = BcTone.Trust)
                    } else {
                        BcPill("Pending", tone = BcTone.Accent)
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
        containerColor = Color.Transparent,
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp + LocalBarClearance.current),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}
