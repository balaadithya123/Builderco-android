package com.balaadithya123.app1.ui.screens.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.balaadithya123.app1.ui.components.design.*
import com.balaadithya123.app1.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialsScreen(
    data: PersistedAppData,
    initialCategory: String = "All",
    onBack: () -> Unit,
    onAddSupplier: (String, String, String, String, String, String, String, List<SupplierProduct>) -> Unit,
    onOpenSupplier: (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var category by remember(initialCategory) {
        mutableStateOf(if (initialCategory in MaterialsLogic.categories) initialCategory else "All")
    }
    // Pre-fill from the city already chosen in the header instead of showing every depot.
    val defaultPlace = remember(data.selectedLocation) {
        data.selectedLocation.substringAfterLast(",").trim()
    }
    var place by remember(data.selectedLocation) { mutableStateOf(defaultPlace) }
    var pincode by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = remember(data.suppliers, category, place, pincode) {
        MaterialsLogic.filterSuppliers(data.suppliers, category, place, pincode)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BcTopBar(
                title = "Materials",
                onBack = onBack,
                actionLabel = "+ Supplier",
                actionTestTag = "add_supplier_button",
                onAction = { showAddDialog = true }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isTablet = maxWidth >= 680.dp

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .widthIn(max = BcContentMaxWidth)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BcLabeledField(
                                label = "Area / City",
                                value = place,
                                onValueChange = { place = it },
                                placeholder = "e.g. Chennai",
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("materials_place_input")
                            )
                            BcLabeledField(
                                label = "Pincode",
                                value = pincode,
                                onValueChange = { pincode = it.filter { ch -> ch.isDigit() }.take(6) },
                                placeholder = "6 digits",
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("materials_pincode_input")
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MaterialsLogic.categories.forEach { cat ->
                                FilterChip(
                                    selected = category == cat,
                                    onClick = { category = cat },
                                    label = {
                                        Text(
                                            cat,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    shape = BcPillShape,
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        selectedContainerColor = BrandOrange,
                                        selectedLabelColor = OnAccentInk
                                    )
                                )
                            }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .widthIn(max = BcContentMaxWidth)
                                .fillMaxWidth(),
                            shape = BcCardShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    "No suppliers deliver to those filters yet",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    "Clear the pincode or pick 'All' categories to view regional suppliers.",
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else if (isTablet) {
                    val supplierPairs = filtered.chunked(2)
                    items(supplierPairs, key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
                        Row(
                            modifier = Modifier
                                .widthIn(max = BcContentMaxWidth)
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { supplier ->
                                BcSupplierCard(
                                    supplier = supplier,
                                    onClick = { onOpenSupplier(supplier.id, pincode) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { supplier ->
                        BcSupplierCard(
                            supplier = supplier,
                            onClick = { onOpenSupplier(supplier.id, pincode) },
                            modifier = Modifier.widthIn(max = BcContentMaxWidth)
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
        var city by remember { mutableStateOf(data.selectedLocation.split(",").last().trim()) }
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
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = ContactValidation.sanitizeMobileInput(it) },
                            label = { Text("Phone") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            isError = phone.isNotBlank() && !ContactValidation.isValidMobile(phone),
                            supportingText = {
                                Text(if (phone.isNotBlank() && !ContactValidation.isValidMobile(phone)) "10 digits needed" else "10 digits")
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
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
                        val product = SupplierProduct(
                            id = "p-${System.currentTimeMillis()}",
                            name = prodName.trim(),
                            unit = unit.trim(),
                            indicativePrice = price.toIntOrNull(),
                            priceUpdatedAt = java.time.LocalDate.now().toString()
                        )
                        onAddSupplier(name, cat, area, city, pins, contact.ifBlank { name }, ContactValidation.normalizeMobile(phone), listOf(product))
                        showAddDialog = false
                    },
                    enabled = name.isNotBlank() && ContactValidation.isValidMobile(phone),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandOrange,
                        contentColor = OnAccentInk
                    )
                ) { Text("Publish", color = OnAccentInk, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}

/** Label above the field, never placeholder-only. */
@Composable
private fun BcLabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, fontSize = 15.sp) },
            singleLine = true,
            shape = BcControlShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = BrandOrange,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
