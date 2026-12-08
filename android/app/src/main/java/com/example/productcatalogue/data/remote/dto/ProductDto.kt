package com.example.productcatalogue.data.remote.dto

import com.example.productcatalogue.domain.model.Products

data class ProductDto(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val image: String,
    val rating: RatingDto?
) {
    fun toDomain(): Products {
        return Products(
            id = id,
            title = title,
            price = price,
            description = description,
            category = category,
            imageUrl = image,
            rating = rating?.rate ?: 0.0,
            ratingCount = rating?.count ?: 0
        )
    }
}

data class RatingDto(
    val rate: Double,
    val count: Int
)

data class CategoryProductsDto(
    val featured: List<ProductDto>,
    val products: List<ProductDto>
)

data class EnquiryRequestDto(
    val name: String,
    val email: String,
    val message: String
)

data class EnquiryResponseDto(
    val success: Boolean,
    val message: String
)
