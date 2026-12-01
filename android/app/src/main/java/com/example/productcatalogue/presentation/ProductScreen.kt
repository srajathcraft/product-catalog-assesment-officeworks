package com.example.productcatalogue.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.productcatalogue.presentation.components.AppTopBar
import com.example.productcatalogue.presentation.components.ErrorText
import com.example.productcatalogue.presentation.components.LoadingScreen


@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProductScreen(
    vm: CatalogueViewModel,
    id: Int,
    onBack: () -> Unit
) {
    val state by vm.state.collectAsStateWithLifecycle()

    var showForm by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    LaunchedEffect(id) {
        vm.loadProduct(id)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {

        // Product loading and error handling
        if (state.productLoading) {

            LoadingScreen()

        } else if (state.error != null && state.selectedProduct == null) {

            ErrorText(state.error!!) {
                vm.loadProduct(id)
            }

        } else {

            // Product details
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {

                AppTopBar(
                    title = "Product Details",
                    showBack = true,
                    onBack = onBack
                )

                state.selectedProduct?.let { product ->

                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = product.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "$" + "%.2f".format(product.price),
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text("★ ${product.rating} (${product.ratingCount} ratings)")

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(product.description)

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            vm.resetEnquiry()
                            showForm = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Enquire")
                    }
                }
            }
        }

        // Enquiry bottom sheet
        if (showForm) {

            ModalBottomSheet(
                modifier = Modifier.imePadding(),
                onDismissRequest = {
                    showForm = false
                    vm.resetEnquiry()
                }
            ) {

                if (state.enquirySuccess) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp)
                    ) {

                        Text(
                            "Thank you!",
                            style = MaterialTheme.typography.headlineMedium
                        )

                        Text("Your enquiry has been submitted successfully.")

                        Button(
                            onClick = {
                                showForm = false
                                vm.resetEnquiry()
                            }
                        ) {
                            Text("Done")
                        }
                    }

                } else {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {

                        Text(
                            "Product Enquiry",
                            style = MaterialTheme.typography.headlineSmall
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it },
                            label = { Text("Message") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )

                        state.enquiryError?.let { error ->
                            Text(
                                text = error,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                vm.submitEnquiry(id, name, email, message)
                            },
                            enabled = !state.submitting &&
                                    name.isNotBlank() &&
                                    android.util.Patterns.EMAIL_ADDRESS
                                        .matcher(email)
                                        .matches() &&
                                    message.trim().length >= 5,
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            if (state.submitting) {
                                CircularProgressIndicator()
                            } else {
                                Text("Submit Enquiry")
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}