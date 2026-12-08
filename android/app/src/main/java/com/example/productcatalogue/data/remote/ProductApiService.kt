package com.example.productcatalogue.data.remote

import com.example.productcatalogue.data.remote.dto.*
import retrofit2.http.*

interface ProductsApiService {
    @GET("api/products/featured")
    suspend fun getFeaturedProducts(): List<ProductDto>

    @GET("api/categories")
    suspend fun getCategories(): List<String>

    @GET("api/categories/{category}/products")
    suspend fun getCategoryProducts(@Path(value = "category", encoded = true) category: String): CategoryProductsDto

    @GET("api/products")
    suspend fun searchProducts(
        @Query("search") query: String,
        @Query("category") category: String? = null
    ): List<ProductDto>

    @GET("api/products/{id}")
    suspend fun getProduct(@Path("id") id: Int): ProductDto

    @POST("api/products/{id}/enquiries")
    suspend fun submitEnquiry(
        @Path("id") id: Int,
        @Body request: EnquiryRequestDto
    ): EnquiryResponseDto
}
