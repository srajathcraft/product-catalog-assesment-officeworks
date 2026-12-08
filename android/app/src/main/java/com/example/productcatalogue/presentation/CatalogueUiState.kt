package com.example.productcatalogue.presentation

import com.example.productcatalogue.domain.model.Products
import com.example.productcatalogue.domain.model.CategoryProducts

data class CatalogueUiState(
    val homeLoading: Boolean = true,
    val categoryLoading: Boolean = false,
    val productLoading: Boolean = false,
    val searchLoading: Boolean = false,
    val error: String? = null,
    val featured: List<Products> = emptyList(),
    val categories: List<String> = emptyList(),
    val categoryData: CategoryProducts? = null,
    val searchResults: List<Products>? = null,
    val selectedProduct: Products? = null,
    val submitting: Boolean = false,
    val enquirySuccess: Boolean = false,
    val enquiryError: String? = null
)