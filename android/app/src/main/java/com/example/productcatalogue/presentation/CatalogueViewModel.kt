package com.example.productcatalogue.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.productcatalogue.data.remote.dto.EnquiryRequestDto
import com.example.productcatalogue.domain.model.CategoryProducts
import com.example.productcatalogue.domain.model.Product
import com.example.productcatalogue.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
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

@HiltViewModel
class CatalogueViewModel @Inject constructor(
    private val repository: ProductRepository
) : ViewModel() {
    private val _state = MutableStateFlow(CatalogueUiState())
    val state = _state.asStateFlow()

    fun loadHome() {
        if (_state.value.featured.isNotEmpty()) return

        viewModelScope.launch {
            _state.update {
                it.copy(
                    homeLoading = true,
                    error = null
                )
            }

            try {
                val products = repository.featured()
                val categories = repository.categories()

                _state.update {
                    it.copy(
                        homeLoading = false,
                        featured = products,
                        categories = categories
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        homeLoading = false,
                        error = "Unable to load catalogue. Check the backend and retry."
                    )
                }
            }
        }
    }

    fun loadCategory(category: String) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    categoryLoading = true,
                    error = null,
                    searchResults = null,
                    categoryData = null
                )
            }

            try {
                val data = repository.categoryProducts(category)

                _state.update {
                    it.copy(
                        categoryLoading = false,
                        categoryData = data
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        categoryLoading = false,
                        error = "Unable to load this category."
                    )
                }
            }
        }
    }

    fun search(query: String, category: String? = null) {
        if (query.isBlank()) {
            _state.update {
                it.copy(
                    searchResults = null,
                    error = null
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update {
                it.copy(
                    searchLoading = true,
                    error = null
                )
            }

            try {
                val results = repository.search(query.trim(), category)

                _state.update {
                    it.copy(
                        searchLoading = false,
                        searchResults = results
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        searchLoading = false,
                        error = "Search failed. Please try again."
                    )
                }
            }
        }
    }

    fun clearSearch() { _state.update { it.copy(searchResults = null, error = null) } }

    fun loadProduct(id: Int) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    productLoading = true,
                    error = null,
                    selectedProduct = null,
                    enquirySuccess = false
                )
            }

            try {
                val product = repository.product(id)

                _state.update {
                    it.copy(
                        productLoading = false,
                        selectedProduct = product
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        productLoading = false,
                        error = "Unable to load product details."
                    )
                }
            }
        }
    }

    fun submitEnquiry(id: Int, name: String, email: String, message: String) {
        if (_state.value.submitting) return

        viewModelScope.launch {
            _state.update {
                it.copy(
                    submitting = true,
                    enquiryError = null,
                    enquirySuccess = false
                )
            }

            try {
                repository.enquire(
                    id,
                    EnquiryRequestDto(
                        name.trim(),
                        email.trim(),
                        message.trim()
                    )
                )

                _state.update {
                    it.copy(
                        submitting = false,
                        enquirySuccess = true
                    )
                }

            } catch (e: Exception) {

                android.util.Log.e(
                    "Enquiry",
                    "Enquiry submission failed",
                    e
                )

                val errorMessage = when (e) {
                    is java.io.IOException ->
                        "Unable to connect to the server. Please check your internet connection and try again."

                    is retrofit2.HttpException ->
                        when (e.code()) {
                            400 -> "Please check your enquiry details and try again."
                            404 -> "This product could not be found."
                            500 -> "We're unable to process your enquiry right now. Please try again later."
                            else -> "Something went wrong while submitting your enquiry. Please try again."
                        }

                    else ->
                        "We couldn't send your enquiry. Please try again later."
                }

                _state.update {
                    it.copy(
                        submitting = false,
                        enquiryError = errorMessage
                    )
                }
            }
        }
    }

    fun resetEnquiry() { _state.update { it.copy(enquirySuccess = false, enquiryError = null) } }
}
