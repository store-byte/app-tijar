package com.tijar.app.presentation.modules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tijar.app.R
import com.tijar.app.domain.repository.BusinessRepository
import com.tijar.app.domain.repository.BusinessSummary
import com.tijar.app.domain.repository.ProductRepository
import com.tijar.app.domain.repository.ProductSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private enum class ProductAction { EDIT, STOCK_IN, STOCK_OUT, ARCHIVE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsInventoryScreen(
    businessRepository: BusinessRepository,
    productRepository: ProductRepository
) {
    var businesses by remember { mutableStateOf<List<BusinessSummary>>(emptyList()) }
    var selectedBusiness by remember { mutableStateOf<BusinessSummary?>(null) }
    var products by remember { mutableStateOf<List<ProductSummary>>(emptyList()) }
    var loadingBusinesses by remember { mutableStateOf(true) }
    var loadingProducts by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var retry by remember { mutableStateOf(0) }
    var productName by remember { mutableStateOf("") }
    var barcode by remember { mutableStateOf("") }
    var purchasePrice by remember { mutableStateOf("") }
    var sellingPrice by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("0") }
    var minimumStock by remember { mutableStateOf("0") }
    var unit by remember { mutableStateOf("piece") }
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var saveMessage by remember { mutableStateOf<String?>(null) }
    var actionProduct by remember { mutableStateOf<ProductSummary?>(null) }
    var action by remember { mutableStateOf<ProductAction?>(null) }
    var editName by remember { mutableStateOf("") }
    var editBarcode by remember { mutableStateOf("") }
    var editBuy by remember { mutableStateOf("") }
    var editSell by remember { mutableStateOf("") }
    var editMinimum by remember { mutableStateOf("") }
    var editUnit by remember { mutableStateOf("") }
    var movementQuantity by remember { mutableStateOf("") }
    var actionError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(businessRepository, retry) {
        loadingBusinesses = true
        error = null
        businessRepository.fetchOwnedBusinesses().fold(
            onSuccess = { loaded ->
                businesses = loaded
                if (loaded.size == 1) selectedBusiness = loaded.first()
                else if (selectedBusiness?.id !in loaded.map { it.id }) selectedBusiness = null
            },
            onFailure = { throwable ->
                if (throwable is CancellationException) throw throwable
                error = throwable.message ?: "Unable to load businesses."
            }
        )
        loadingBusinesses = false
    }

    LaunchedEffect(selectedBusiness?.id, productRepository, retry) {
        val businessId = selectedBusiness?.id ?: return@LaunchedEffect
        loadingProducts = true
        error = null
        productRepository.fetchActiveProducts(businessId).fold(
            onSuccess = { products = it },
            onFailure = { throwable ->
                if (throwable is CancellationException) throw throwable
                error = throwable.message ?: "Unable to load products."
            }
        )
        loadingProducts = false
    }

    fun closeAction() {
        action = null
        actionProduct = null
        actionError = null
        movementQuantity = ""
    }

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.module_products_title)) }) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when {
                loadingBusinesses -> CircularProgressIndicator()
                error != null && selectedBusiness == null -> {
                    Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { retry += 1 }) { Text(stringResource(R.string.action_retry)) }
                }
                businesses.isEmpty() -> Text(stringResource(R.string.products_no_business))
                businesses.size > 1 && selectedBusiness == null -> {
                    Text(stringResource(R.string.products_choose_business), style = MaterialTheme.typography.titleMedium)
                    businesses.forEach { business ->
                        TextButton(onClick = { selectedBusiness = business }, modifier = Modifier.fillMaxWidth()) {
                            Text(business.displayName)
                        }
                    }
                }
                else -> {
                    selectedBusiness?.let { Text(it.displayName, style = MaterialTheme.typography.titleMedium) }
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text(stringResource(R.string.products_add_title), style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(productName, { productName = it }, modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.products_name)) }, singleLine = true)
                            OutlinedTextField(barcode, { barcode = it }, modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.products_barcode_input)) }, singleLine = true)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(purchasePrice, { purchasePrice = it }, modifier = Modifier.weight(1f), label = { Text(stringResource(R.string.products_purchase_price)) }, singleLine = true)
                                OutlinedTextField(sellingPrice, { sellingPrice = it }, modifier = Modifier.weight(1f), label = { Text(stringResource(R.string.products_selling_price)) }, singleLine = true)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(stock, { stock = it }, modifier = Modifier.weight(1f), label = { Text(stringResource(R.string.products_stock_input)) }, singleLine = true)
                                OutlinedTextField(minimumStock, { minimumStock = it }, modifier = Modifier.weight(1f), label = { Text(stringResource(R.string.products_min_stock)) }, singleLine = true)
                            }
                            OutlinedTextField(unit, { unit = it }, modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.products_unit)) }, singleLine = true)
                            saveMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                            Button(
                                onClick = {
                                    val businessId = selectedBusiness?.id ?: return@Button
                                    val buy = purchasePrice.toDoubleOrNull()
                                    val sell = sellingPrice.toDoubleOrNull()
                                    val qty = stock.toDoubleOrNull()
                                    val minQty = minimumStock.toDoubleOrNull()
                                    if (productName.isBlank() || buy == null || sell == null || qty == null || minQty == null || unit.isBlank() ||
                                        !buy.isFinite() || !sell.isFinite() || !qty.isFinite() || !minQty.isFinite() ||
                                        buy < 0 || sell < 0 || qty < 0 || minQty < 0
                                    ) {
                                        saveMessage = "Check the product fields and numeric values."
                                    } else {
                                        saving = true
                                        saveMessage = null
                                        scope.launch {
                                            val result = productRepository.createProduct(businessId, productName, barcode, buy, sell, qty, minQty, unit)
                                            saving = false
                                            result.fold(
                                                onSuccess = {
                                                    productName = ""; barcode = ""; purchasePrice = ""; sellingPrice = ""; stock = "0"; minimumStock = "0"; unit = "piece"
                                                    retry += 1
                                                },
                                                onFailure = { saveMessage = it.message ?: "Save failed" }
                                            )
                                        }
                                    }
                                },
                                enabled = !saving,
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(if (saving) stringResource(R.string.loading) else stringResource(R.string.products_add_button)) }
                        }
                    }
                    error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = { retry += 1 }) { Text(stringResource(R.string.action_retry)) }
                    }
                    if (loadingProducts) CircularProgressIndicator()
                    else if (error == null && products.isEmpty()) Text(stringResource(R.string.products_empty))
                    else if (error == null) {
                        Text(stringResource(R.string.products_count, products.size), style = MaterialTheme.typography.labelLarge)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(products, key = { it.id }) { product ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                        Text(product.name, style = MaterialTheme.typography.titleMedium)
                                        product.barcode?.takeIf { it.isNotBlank() }?.let {
                                            Text(stringResource(R.string.products_barcode, it), style = MaterialTheme.typography.bodySmall)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                            Text(stringResource(R.string.products_stock, product.stockQuantity, product.unit))
                                            Text(stringResource(R.string.products_price, product.sellingPrice))
                                        }
                                        if (product.stockQuantity <= product.minimumStockQuantity) {
                                            Text(stringResource(R.string.products_low_stock), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            TextButton(onClick = {
                                                actionProduct = product
                                                editName = product.name
                                                editBarcode = product.barcode.orEmpty()
                                                editBuy = product.purchasePrice.toString()
                                                editSell = product.sellingPrice.toString()
                                                editMinimum = product.minimumStockQuantity.toString()
                                                editUnit = product.unit
                                                actionError = null
                                                action = ProductAction.EDIT
                                            }) { Text("Edit") }
                                            TextButton(onClick = {
                                                actionProduct = product
                                                movementQuantity = ""
                                                actionError = null
                                                action = ProductAction.STOCK_IN
                                            }) { Text("Stock +") }
                                            TextButton(onClick = {
                                                actionProduct = product
                                                movementQuantity = ""
                                                actionError = null
                                                action = ProductAction.STOCK_OUT
                                            }) { Text("Stock −") }
                                            TextButton(onClick = {
                                                actionProduct = product
                                                actionError = null
                                                action = ProductAction.ARCHIVE
                                            }) { Text("Archive", color = MaterialTheme.colorScheme.error) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val selected = actionProduct
    val selectedAction = action
    if (selected != null && selectedAction != null) {
        AlertDialog(
            onDismissRequest = { if (!saving) closeAction() },
            title = {
                Text(when (selectedAction) {
                    ProductAction.EDIT -> "Edit product"
                    ProductAction.STOCK_IN -> "Add stock"
                    ProductAction.STOCK_OUT -> "Remove stock"
                    ProductAction.ARCHIVE -> "Archive product?"
                })
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (selectedAction) {
                        ProductAction.EDIT -> {
                            OutlinedTextField(editName, { editName = it }, label = { Text("Name") }, singleLine = true)
                            OutlinedTextField(editBarcode, { editBarcode = it }, label = { Text("Barcode") }, singleLine = true)
                            OutlinedTextField(editBuy, { editBuy = it }, label = { Text("Purchase price (required)") }, singleLine = true)
                            OutlinedTextField(editSell, { editSell = it }, label = { Text("Selling price") }, singleLine = true)
                            OutlinedTextField(editMinimum, { editMinimum = it }, label = { Text("Minimum stock") }, singleLine = true)
                            OutlinedTextField(editUnit, { editUnit = it }, label = { Text("Unit") }, singleLine = true)
                        }
                        ProductAction.STOCK_IN, ProductAction.STOCK_OUT ->
                            OutlinedTextField(movementQuantity, { movementQuantity = it }, label = { Text("Quantity") }, singleLine = true)
                        ProductAction.ARCHIVE ->
                            Text("The product will be hidden from the active inventory. Existing sales history is not deleted.")
                    }
                    actionError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    if (saving) CircularProgressIndicator()
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !saving,
                    onClick = {
                        val businessId = selectedBusiness?.id ?: return@TextButton
                        saving = true
                        actionError = null
                        scope.launch {
                            val result = when (selectedAction) {
                                ProductAction.EDIT -> {
                                    val buy = editBuy.toDoubleOrNull()
                                    val sell = editSell.toDoubleOrNull()
                                    val min = editMinimum.toDoubleOrNull()
                                    if (editName.isBlank() || buy == null || sell == null || min == null ||
                                        !buy.isFinite() || !sell.isFinite() || !min.isFinite() ||
                                        buy < 0 || sell < 0 || min < 0 || editUnit.isBlank()
                                    ) {
                                        Result.failure(IllegalArgumentException("Enter valid product details and purchase price."))
                                    } else productRepository.updateProduct(
                                        businessId, selected.id, selected.categoryId, selected.description,
                                        editName, editBarcode, buy, sell, min, editUnit
                                    )
                                }
                                ProductAction.STOCK_IN, ProductAction.STOCK_OUT -> {
                                    val qty = movementQuantity.toDoubleOrNull()
                                    if (qty == null || !qty.isFinite() || qty <= 0) {
                                        Result.failure(IllegalArgumentException("Enter a quantity greater than zero."))
                                    } else productRepository.adjustStock(
                                        businessId, selected.id,
                                        if (selectedAction == ProductAction.STOCK_IN) "in" else "out",
                                        qty, "Inventory adjustment from TIJAR Android"
                                    )
                                }
                                ProductAction.ARCHIVE -> productRepository.archiveProduct(businessId, selected.id)
                            }
                            saving = false
                            result.fold(
                                onSuccess = { closeAction(); retry += 1 },
                                onFailure = { actionError = it.message ?: "Operation failed." }
                            )
                        }
                    }
                ) { Text(if (selectedAction == ProductAction.ARCHIVE) "Archive" else "Save") }
            },
            dismissButton = {
                TextButton(enabled = !saving, onClick = { closeAction() }) { Text("Cancel") }
            }
        )
    }
}
