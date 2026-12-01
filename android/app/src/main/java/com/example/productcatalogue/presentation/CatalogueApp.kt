package com.example.productcatalogue.presentation

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.runtime.Composable
import com.example.productcatalogue.presentation.navigation.CatalogueNavHost


@Composable
fun CatalogueApp(
    viewModel: CatalogueViewModel = hiltViewModel()
) {
    CatalogueNavHost(viewModel)
}
