package com.example.productcatalogue.data.repository

import com.example.productcatalogue.data.remote.ProductApiService
import com.example.productcatalogue.data.remote.dto.EnquiryRequestDto
import com.example.productcatalogue.data.remote.dto.EnquiryResponseDto
import com.example.productcatalogue.domain.model.CategoryProducts
import com.example.productcatalogue.domain.model.Product
import com.example.productcatalogue.domain.repository.ProductRepository
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val api: ProductApiService
) : ProductRepository {
    override suspend fun featured() = api.getFeaturedProducts().map { it.toDomain() }
    override suspend fun categories() = api.getCategories()

    override suspend fun categoryProducts(category: String): CategoryProducts {
        val result = api.getCategoryProducts(category)
        return CategoryProducts(
            featured = result.featured.map { it.toDomain() },
            products = result.products.map { it.toDomain() }
        )
    }

    override suspend fun search(query: String, category: String?) =
        api.searchProducts(query, category).map { it.toDomain() }

    override suspend fun product(id: Int) = api.getProduct(id).toDomain()

    override suspend fun enquire(id: Int, request: EnquiryRequestDto) =
        api.submitEnquiry(id, request)
}
