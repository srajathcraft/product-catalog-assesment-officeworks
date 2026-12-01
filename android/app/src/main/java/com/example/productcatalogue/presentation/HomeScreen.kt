package com.example.productcatalogue.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.productcatalogue.presentation.components.CategoryCard
import com.example.productcatalogue.presentation.components.ErrorText
import com.example.productcatalogue.presentation.components.LoadingScreen
import com.example.productcatalogue.presentation.components.ProductGrid
import com.example.productcatalogue.presentation.components.SearchBar
import com.example.productcatalogue.presentation.components.SectionTitle

@Composable
internal fun HomeScreen(
    vm: CatalogueViewModel,
    onCategory: (String) -> Unit,
    onProduct: (Int) -> Unit
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        vm.loadHome()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {

        // Show full-screen loading during the initial API request.
        if (state.homeLoading) {
            LoadingScreen()
        } else if (
            state.error != null &&
            state.featured.isEmpty() &&
            state.categories.isEmpty()
        ) {

            // Show error if initial Home data could not be loaded.
            ErrorText(state.error!!) {
                vm.loadHome()
            }

        } else {
            // Main Home screen content.
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {

                // Screen title
                AppTopBar(
                    title = "Product Catalogue",
                    showBack = false,
                    onBack = {}
                )

                Text(
                    text = "Discover products you'll love",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(20.dp))

                Spacer(modifier = Modifier.height(16.dp))

                // Global catalogue search
                SearchBar(
                    query = query,
                    onQuery = { query = it },
                    onSearch = { vm.search(query) },
                    onClear = {
                        query = ""
                        vm.clearSearch()
                    },
                    categories = state.categories
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Search results
                if (state.searchResults != null) {

                    SectionTitle("Search Results")

                    if (state.searchLoading) {
                        CircularProgressIndicator()
                    } else if (state.searchResults!!.isEmpty()) {
                        Text("No matching products found.")
                    } else {
                        ProductGrid(
                            state.searchResults!!,
                            onProduct
                        )
                    }

                } else {

                    // Category section
                    SectionTitle("Shop by Category")


                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(
                            horizontal = 2.dp,
                            vertical = 4.dp
                        )
                    ) {
                        items(
                            items = state.categories,
                            key = { category -> category }
                        ) { category ->
                            CategoryCard(
                                category = category,
                                onClick = {
                                    onCategory(category)
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Featured products
                    SectionTitle("Featured Products")

                    ProductGrid(
                        state.featured,
                        onProduct
                    )
                }
            }
        }
    }
}