package com.tijar.app.presentation.modules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
