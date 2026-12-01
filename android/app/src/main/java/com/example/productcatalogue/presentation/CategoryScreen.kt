
package com.example.productcatalogue.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.productcatalogue.presentation.components.AppTopBar
import com.example.productcatalogue.presentation.components.ErrorText
import com.example.productcatalogue.presentation.components.LoadingScreen
import com.example.productcatalogue.presentation.components.ProductGrid
import com.example.productcatalogue.presentation.components.SearchBar
import com.example.productcatalogue.presentation.components.SectionTitle

@Composable
fun CategoryScreen(
    vm: CatalogueViewModel,
    category: String,
    onBack: () -> Unit,
    onProduct: (Int) -> Unit
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var query by remember(category) { mutableStateOf("") }

    LaunchedEffect(category) {
        vm.loadCategory(category)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = category.replaceFirstChar { it.uppercase() },
            showBack = true,
            onBack = onBack
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
        ) {
            when {
                state.categoryLoading -> {
                    LoadingScreen()
                }

                state.error != null && state.categoryData == null -> {
                    ErrorText(state.error!!) {
                        vm.loadCategory(category)
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(
                                horizontal = 16.dp,
                                vertical = 16.dp
                            )
                    ) {
                        SearchBar(
                            query = query,
                            onQuery = { query = it },
                            onSearch = {
                                vm.search(query, category)
                            },
                            onClear = {
                                query = ""
                                vm.clearSearch()
                            },
                            categories = listOf(category)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (state.searchResults != null) {
                            SectionTitle("Matching Products")

                            if (state.searchLoading) {
                                CircularProgressIndicator()
                            } else if (state.searchResults!!.isEmpty()) {
                                Text(
                                    text = "No matching products in this category.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                ProductGrid(
                                    state.searchResults!!,
                                    onProduct
                                )
                            }
                        } else {
                            state.categoryData?.let { data ->
                                SectionTitle("Top Rated Products")

                                ProductGrid(
                                    data.featured,
                                    onProduct
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                SectionTitle("More Products")

                                if (data.products.isEmpty()) {
                                    Text(
                                        text = "No additional products.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    ProductGrid(
                                        data.products,
                                        onProduct
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
