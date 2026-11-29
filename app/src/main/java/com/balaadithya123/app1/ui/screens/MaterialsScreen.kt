package com.balaadithya123.app1.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.*
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialsScreen(
    data: PersistedAppData,
    initialCategory: String = "All",
    onBack: () -> Unit,
    onAddSupplier: (String, String, String, String, String, String, String, String, String, Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var category by remember(initialCategory) {
        mutableStateOf(if (initialCategory in MaterialsLogic.categories) initialCategory else "All")
    }
    var place by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    // Map of productId -> quantity
    val quantities = remember { mutableStateMapOf<String, Int>() }

    val filtered = remember(data.suppliers, category, place, pincode) {
        MaterialsLogic.filterSuppliers(data.suppliers, category, place, pincode)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Materials & Suppliers", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold)
                        Text("Direct wholesale depots • No middlemen", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("materials_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = { showAddDialog = true }, modifier = Modifier.testTag("add_supplier_button")) {
                        Text("+ Supplier", color = BrandOrange, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isTablet = maxWidth >= 680.dp
            val maxContentWidth = 960.dp

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = if (isTablet) 24.dp else 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Row(
                        modifier = Modifier.widthIn(max = maxContentWidth).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = place,
                            onValueChange = { place = it },
                            label = { Text("Area / City") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("materials_place_input"),
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = pincode,
                            onValueChange = { pincode = it.filter { ch -> ch.isDigit() }.take(6) },
                            label = { Text("6-digit Pincode") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("materials_pincode_input"),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .widthIn(max = maxContentWidth)
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MaterialsLogic.categories.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BrandOrange, selectedLabelColor = Color.White)
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.widthIn(max = maxContentWidth).fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("No suppliers deliver to those filters yet", fontWeight = FontWeight.Bold)
                                Text("Clear the pincode or pick 'All' categories to view regional suppliers.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else if (isTablet) {
                    val supplierPairs = filtered.chunked(2)
                    items(supplierPairs, key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
                        Row(
                            modifier = Modifier.widthIn(max = maxContentWidth).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { supplier ->
                                SupplierCardItem(
                                    supplier = supplier,
                                    quantities = quantities,
                                    pincode = pincode,
                                    onCall = { IntentActions.dialWorker(context, supplier.phone) },
                                    onSendQuote = { selectedPairs ->
                                        val msg = MaterialsLogic.buildQuoteMessage(supplier, selectedPairs, pincode)
                                        IntentActions.openWhatsApp(context, supplier.phone, msg)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { supplier ->
                        SupplierCardItem(
                            supplier = supplier,
                            quantities = quantities,
                            pincode = pincode,
                            onCall = { IntentActions.dialWorker(context, supplier.phone) },
                            onSendQuote = { selectedPairs ->
                                val msg = MaterialsLogic.buildQuoteMessage(supplier, selectedPairs, pincode)
                                IntentActions.openWhatsApp(context, supplier.phone, msg)
                            },
                            modifier = Modifier.widthIn(max = maxContentWidth)
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf("Sand") }
        var area by remember { mutableStateOf("") }
        var city by remember { mutableStateOf(data.selectedLocation.split(",").first()) }
        var pins by remember { mutableStateOf("600020, 600032") }
        var contact by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var prodName by remember { mutableStateOf("Double-Washed M-Sand") }
        var unit by remember { mutableStateOf("cubic ft") }
        var price by remember { mutableStateOf("60") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Material Supplier", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Depot Name") }, singleLine = true)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MaterialsLogic.categories.drop(1).take(5).forEach { c ->
                            FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c, fontSize = 11.sp) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    OutlinedTextField(value = pins, onValueChange = { pins = it }, label = { Text("Service Pincodes (comma-sep)") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Contact") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    OutlinedTextField(value = prodName, onValueChange = { prodName = it }, label = { Text("Primary Material") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price ₹") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && phone.filter { it.isDigit() }.length >= 10) {
                            onAddSupplier(name, cat, area, city, pins, contact.ifBlank { name }, phone, prodName, unit, price.toIntOrNull())
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
                ) { Text("Publish", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SupplierCardItem(
    supplier: Supplier,
    quantities: MutableMap<String, Int>,
    pincode: String,
    onCall: () -> Unit,
    onSendQuote: (List<Pair<SupplierProduct, Int>>) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(supplier.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("${supplier.category} • ${supplier.area}, ${supplier.city} (${supplier.deliveryRadiusKm} km radius)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = StarAmber, modifier = Modifier.size(16.dp))
                    Text("${supplier.rating}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            Text(supplier.description, fontSize = 13.sp)
            if (supplier.servicePincodes.isNotEmpty()) {
                Text("Pincodes: ${supplier.servicePincodes.joinToString(", ")}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            HorizontalDivider()

            supplier.products.forEach { prod ->
                val qty = quantities[prod.id] ?: 0
                val stale = MaterialsLogic.isPriceStale(prod.priceUpdatedAt)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prod.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = prod.indicativePrice?.let { "${PassbookLogic.formatRupees(it)} / ${prod.unit}" } ?: "Quote on request",
                                fontSize = 12.sp,
                                color = BrandOrange,
                                fontWeight = FontWeight.Bold
                            )
                            if (stale) {
                                Surface(color = WarningAmber.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        "Older quote (>14d)",
                                        fontSize = 10.sp,
                                        color = Color(0xFF92400E),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (qty > 0) quantities[prod.id] = qty - 1 },
                            modifier = Modifier.size(40.dp)
                        ) { Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = "Decrease quantity") }
                        Text("$qty", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        IconButton(
                            onClick = { quantities[prod.id] = qty + 1 },
                            modifier = Modifier.size(40.dp)
                        ) { Icon(Icons.Rounded.AddCircleOutline, contentDescription = "Increase quantity", tint = BrandOrange) }
                    }
                }
            }

            val selectedPairs = supplier.products.mapNotNull { prod ->
                val q = quantities[prod.id] ?: 0
                if (q > 0) prod to q else null
            }.ifEmpty {
                supplier.products.take(1).map { it to 1 }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onCall,
                    modifier = Modifier.weight(0.42f).height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Phone, contentDescription = "Call", tint = BrandOrange, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call")
                }
                Button(
                    onClick = { onSendQuote(selectedPairs) },
                    modifier = Modifier.weight(0.58f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen)
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp Quote", tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (pincode.length == 6) "Quote ($pincode)" else "WhatsApp Quote",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
