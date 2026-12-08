package com.example.productcatalogue.domain.repository

import com.example.productcatalogue.data.remote.dto.EnquiryRequestDto
import com.example.productcatalogue.data.remote.dto.EnquiryResponseDto
import com.example.productcatalogue.domain.model.CategoryProducts
import com.example.productcatalogue.domain.model.Products

interface ProductRepository {
    suspend fun featured(): List<Products>
    suspend fun categories(): List<String>
    suspend fun categoryProducts(category: String): CategoryProducts
    suspend fun search(query: String, category: String? = null): List<Products>
    suspend fun product(id: Int): Products
    suspend fun enquire(id: Int, request: EnquiryRequestDto): EnquiryResponseDto
}
