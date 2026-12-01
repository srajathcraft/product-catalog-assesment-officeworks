package com.example.productcatalogue.presentation

import com.example.productcatalogue.domain.model.Product
import com.example.productcatalogue.domain.model.CategoryProducts

data class CatalogueUiState(
    val homeLoading: Boolean = true,
    val categoryLoading: Boolean = false,
    val productLoading: Boolean = false,
    val searchLoading: Boolean = false,
    val error: String? = null,
    val featured: List<Product> = emptyList(),
    val categories: List<String> = emptyList(),
    val categoryData: CategoryProducts? = null,
    val searchResults: List<Product>? = null,
    val selectedProduct: Product? = null,
    val submitting: Boolean = false,
    val enquirySuccess: Boolean = false,
    val enquiryError: String? = null
)