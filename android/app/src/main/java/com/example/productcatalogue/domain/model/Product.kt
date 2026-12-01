package com.example.productcatalogue.domain.model

data class Product(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val imageUrl: String,
    val rating: Double,
    val ratingCount: Int
)

data class CategoryProducts(
    val featured: List<Product>,
    val products: List<Product>
)
