package com.balaadithya123.app1.ui.screens.shared

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.domain.ContactValidation
import com.balaadithya123.app1.data.local.PersistedAppData
import com.balaadithya123.app1.data.model.SupplierProduct
import com.balaadithya123.app1.ui.theme.*
import java.time.LocalDate

data class SupplierProductInput(val name: String, val unit: String, val price: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterRoleScreen(
    data: PersistedAppData,
    onBack: () -> Unit,
    onRegisterWorker: (name: String, category: String, locality: String, phone: String, exp: Int, rate: Int, agencyCode: String, email: String, password: String) -> Unit,
    onRegisterAgency: (name: String, contact: String, phone: String, email: String, location: String, categories: List<String>, band: String, desc: String, password: String) -> Unit,
    onRegisterSupplier: (name: String, category: String, area: String, city: String, pincodes: String, contactName: String, phone: String, products: List<SupplierProduct>) -> Unit,
    modifier: Modifier = Modifier
) {
    var roleTab by remember { mutableStateOf(0) } // 0 = Worker, 1 = Agency, 2 = Supplier

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Register on Builderco", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("register_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(selected = roleTab == 0, onClick = { roleTab = 0 }, shape = SegmentedButtonDefaults.itemShape(0, 3)) { Text("Worker") }
                    SegmentedButton(selected = roleTab == 1, onClick = { roleTab = 1 }, shape = SegmentedButtonDefaults.itemShape(1, 3)) { Text("Agency") }
                    SegmentedButton(selected = roleTab == 2, onClick = { roleTab = 2 }, shape = SegmentedButtonDefaults.itemShape(2, 3)) { Text("Supplier") }
                }
            }

            item {
                when (roleTab) {
                    0 -> {
                        var name by remember { mutableStateOf("") }
                        var email by remember { mutableStateOf("") }
                        var password by remember { mutableStateOf("") }
                        var cat by remember { mutableStateOf("Electrician") }
                        var loc by remember { mutableStateOf(data.selectedLocation) }
                        var phone by remember { mutableStateOf("") }
                        var exp by remember { mutableStateOf("5") }
                        var rate by remember { mutableStateOf("800") }
                        var agencyCode by remember { mutableStateOf("") }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Create your own Worker account so your leads and availability stay private to your login.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Account Email") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Password (min 6 chars)") },
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Electrician", "Plumber", "Cleaning", "Painting", "Carpenter", "AC Repair").forEach { c ->
                                    FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) })
                                }
                            }
                            OutlinedTextField(value = loc, onValueChange = { loc = it }, label = { Text("Primary Area / City") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = ContactValidation.sanitizeMobileInput(it) },
                                label = { Text("10-digit WhatsApp Phone") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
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
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = exp, onValueChange = { exp = it }, label = { Text("Experience (Yrs)") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = rate, onValueChange = { rate = it }, label = { Text("Daily Rate ₹") }, modifier = Modifier.weight(1f))
                            }
                            OutlinedTextField(value = agencyCode, onValueChange = { agencyCode = it }, label = { Text("Optional Agency Invite Code (AGN-XXXX)") }, modifier = Modifier.fillMaxWidth())
                            val workerFormValid = name.isNotBlank() &&
                                email.isNotBlank() && password.length >= 6 &&
                                ContactValidation.isValidMobile(phone)
                            Button(
                                onClick = {
                                    onRegisterWorker(name, cat, loc, ContactValidation.normalizeMobile(phone), exp.toIntOrNull() ?: 3, rate.toIntOrNull() ?: 800, agencyCode, email, password)
                                    onBack()
                                },
                                enabled = workerFormValid,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_register_worker")
                            ) { Text("Create Worker Account", color = OnAccentInk, fontWeight = FontWeight.Bold) }
                            if (!workerFormValid) {
                                Text("Fill name, email, a 6+ character password and a 10-digit phone to continue.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    1 -> {
                        var name by remember { mutableStateOf("") }
                        var contact by remember { mutableStateOf("") }
                        var phone by remember { mutableStateOf("") }
                        var email by remember { mutableStateOf("") }
                        var password by remember { mutableStateOf("") }
                        var loc by remember { mutableStateOf(data.selectedLocation) }
                        var band by remember { mutableStateOf("6-15") }
                        var desc by remember { mutableStateOf("") }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Create a dedicated Agency login to manage your team roster, AGN invite code, and projects.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Agency / Company Name") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Contact Person Name") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = ContactValidation.sanitizeMobileInput(it) },
                                label = { Text("10-digit Phone") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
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
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Agency Login Email") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Password (min 6 chars)") },
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(value = loc, onValueChange = { loc = it }, label = { Text("Base City / Area") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = band, onValueChange = { band = it }, label = { Text("Team Size (e.g. 6-15)") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("About Your Crew") }, modifier = Modifier.fillMaxWidth())
                            val agencyFormValid = name.isNotBlank() &&
                                email.isNotBlank() && password.length >= 6 &&
                                ContactValidation.isValidMobile(phone)
                            Button(
                                onClick = {
                                    onRegisterAgency(name, contact.ifBlank { name }, ContactValidation.normalizeMobile(phone), email, loc, listOf("Electrician", "Plumber"), band, desc, password)
                                    onBack()
                                },
                                enabled = agencyFormValid,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) { Text("Create Agency Account & Join", color = OnAccentInk, fontWeight = FontWeight.Bold) }
                            if (!agencyFormValid) {
                                Text("Fill agency name, email, a 6+ character password and a 10-digit phone to continue.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    else -> {
                        var name by remember { mutableStateOf("") }
                        var cat by remember { mutableStateOf("Cement") }
                        var area by remember { mutableStateOf("Adyar") }
                        var city by remember { mutableStateOf("Chennai") }
                        var pins by remember { mutableStateOf("600020") }
                        var phone by remember { mutableStateOf("") }
                        var products by remember { mutableStateOf(listOf<SupplierProductInput>()) }
                        var showAddProduct by remember { mutableStateOf(false) }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Supplier Depot Name") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = cat, onValueChange = { cat = it }, label = { Text("Material Category") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, modifier = Modifier.weight(1f))
                            }
                            OutlinedTextField(value = pins, onValueChange = { pins = it }, label = { Text("Service Pincodes (comma-separated)") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = ContactValidation.sanitizeMobileInput(it) },
                                label = { Text("10-digit Phone") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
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

                            Text("Products", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            if (products.isEmpty()) {
                                Text("Add at least one product", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                products.forEachIndexed { idx, p ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${p.name} • ${p.unit} • ₹${p.price}", fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                                        IconButton(onClick = {
                                            products = products.filterIndexed { i, _ -> i != idx }
                                        }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove product", tint = DangerRose)
                                        }
                                    }
                                }
                            }
                            if (showAddProduct) {
                                var newName by remember { mutableStateOf("") }
                                var newUnit by remember { mutableStateOf("bag") }
                                var newPrice by remember { mutableStateOf("") }
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Product Name") }, modifier = Modifier.fillMaxWidth())
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(value = newUnit, onValueChange = { newUnit = it }, label = { Text("Unit (bag, kg, piece, etc.)") }, modifier = Modifier.weight(1f))
                                        OutlinedTextField(value = newPrice, onValueChange = { newPrice = it }, label = { Text("Price ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = {
                                            if (newName.isNotBlank() && newPrice.isNotBlank()) {
                                                products = products + SupplierProductInput(newName, newUnit, newPrice.toIntOrNull() ?: 0)
                                                newName = ""
                                                newPrice = ""
                                                showAddProduct = false
                                            }
                                        }, colors = ButtonDefaults.buttonColors(containerColor = BrandOrange), modifier = Modifier.weight(1f)) {
                                            Text("Add Product", color = OnAccentInk, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(onClick = { showAddProduct = false }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                                    }
                                }
                            } else {
                                OutlinedButton(onClick = { showAddProduct = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text("+ Add Product", fontWeight = FontWeight.Medium)
                                }
                            }

                            val supplierFormValid = name.isNotBlank() && ContactValidation.isValidMobile(phone) && products.isNotEmpty()
                            Button(
                                onClick = {
                                    val productList = products.map { p ->
                                        SupplierProduct(
                                            id = "sp-${System.currentTimeMillis()}-${p.name.hashCode()}",
                                            name = p.name,
                                            unit = p.unit,
                                            indicativePrice = p.price,
                                            priceUpdatedAt = LocalDate.now().toString()
                                        )
                                    }
                                    onRegisterSupplier(name, cat, area, city, pins, name, ContactValidation.normalizeMobile(phone), productList)
                                    onBack()
                                },
                                enabled = supplierFormValid,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) { Text("List Material Depot", color = OnAccentInk, fontWeight = FontWeight.Bold) }
                            if (!supplierFormValid) {
                                Text("Fill the depot name, a 10-digit phone, and add at least one product.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
