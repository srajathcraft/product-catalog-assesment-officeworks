package com.example.productcatalogue.domain.model

data class Products(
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
    val featured: List<Products>,
    val products: List<Products>
)
