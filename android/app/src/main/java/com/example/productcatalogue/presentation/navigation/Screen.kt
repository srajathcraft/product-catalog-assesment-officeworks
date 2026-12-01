package com.example.productcatalogue.presentation.navigation

import android.net.Uri

object Screen {

    const val HOME = "home"
    const val CATEGORY = "category/{category}"
    const val PRODUCT = "product/{id}"

    fun category(category: String): String {
        return "category/${Uri.encode(category)}"
    }

    fun product(id: Int): String {
        return "product/$id"
    }
}