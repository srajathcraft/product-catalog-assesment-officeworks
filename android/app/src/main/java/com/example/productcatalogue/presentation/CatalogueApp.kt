package com.example.productcatalogue.presentation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.Crossfade
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.text.input.ImeAction
import kotlinx.coroutines.delay
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.example.productcatalogue.domain.model.Product
import com.example.productcatalogue.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import kotlin.time.Duration.Companion.milliseconds


@Composable
fun CatalogueApp(
    viewModel: CatalogueViewModel = hiltViewModel()
) {
    val nav = rememberNavController()

    NavHost(
        navController = nav,
        startDestination = "home",

        enterTransition = {
            fadeIn(animationSpec = tween(300))
        },

        exitTransition = {
            fadeOut(animationSpec = tween(300))
        },

        popEnterTransition = {
            fadeIn(animationSpec = tween(300))
        },

        popExitTransition = {
            fadeOut(animationSpec = tween(300))
        }

    ) {

        composable("home") {
            HomeScreen(
                viewModel,
                onCategory = {
                    nav.navigate("category/${android.net.Uri.encode(it)}")
                },
                onProduct = {
                    nav.navigate("product/$it")
                }
            )
        }

        composable(
            "category/{category}",
            arguments = listOf(
                navArgument("category") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val category = android.net.Uri.decode(
                entry.arguments?.getString("category").orEmpty()
            )

            CategoryScreen(
                viewModel,
                category,
                onBack = { nav.popBackStack() },
                onProduct = {
                    nav.navigate("product/$it")
                }
            )
        }

        composable(
            "product/{id}",
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                }
            )
        ) { entry ->

            ProductScreen(
                viewModel,
                entry.arguments?.getInt("id") ?: 0,
                onBack = { nav.popBackStack() }
            )
        }
    }
}


@Composable
private fun HomeScreen(
    vm: CatalogueViewModel,
    onCategory: (String) -> Unit,
    onProduct: (Int) -> Unit
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        vm.loadHome()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {

    // Show full-screen loading during the initial API request.
    if (state.homeLoading) {
        LoadingScreen()
    } else if (
        state.error != null &&
        state.featured.isEmpty() &&
        state.categories.isEmpty()
    ) {

        // Show error if initial Home data could not be loaded.
        ErrorText(state.error!!) {
            vm.loadHome()
        }

    } else {
        // Main Home screen content.
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {

            // Screen title
            AppTopBar(
                title = "Product Catalogue",
                showBack = false,
                onBack = {}
            )

            Text(
                text = "Discover products you'll love",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            Spacer(modifier = Modifier.height(16.dp))

            // Global catalogue search
            SearchBar(
                query = query,
                onQuery = { query = it },
                onSearch = { vm.search(query) },
                onClear = {
                    query = ""
                    vm.clearSearch()
                },
                categories = state.categories
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Search results
            if (state.searchResults != null) {

                SectionTitle("Search Results")

                if (state.searchLoading) {
                    CircularProgressIndicator()
                } else if (state.searchResults!!.isEmpty()) {
                    Text("No matching products found.")
                } else {
                    ProductGrid(
                        state.searchResults!!,
                        onProduct
                    )
                }

            } else {

                // Category section
                SectionTitle("Shop by Category")


                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(
                        horizontal = 2.dp,
                        vertical = 4.dp
                    )
                ) {
                    items(
                        items = state.categories,
                        key = { category -> category }
                    ) { category ->
                        CategoryCard(
                            category = category,
                            onClick = {
                                onCategory(category)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Featured products
                SectionTitle("Featured Products")

                ProductGrid(
                    state.featured,
                    onProduct
                )
            }
        }
    }
}
}



@Composable
private fun CategoryScreen(
    vm: CatalogueViewModel,
    category: String,
    onBack: () -> Unit,
    onProduct: (Int) -> Unit
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var query by remember(category) { mutableStateOf("") }

    LaunchedEffect(category) {
        vm.loadCategory(category)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {

        if (state.categoryLoading) {

            // Full-screen loading while category data loads.
            LoadingScreen()

        } else if (
            state.error != null &&
            state.categoryData == null
        ) {

            // Show error if category API fails.
            ErrorText(state.error!!) {
                vm.loadCategory(category)
            }

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {

                // Back button
                AppTopBar(
                    title = category.replaceFirstChar { it.uppercase() },
                    showBack = true,
                    onBack = onBack
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Category-specific search
                SearchBar(
                    query = query,
                    onQuery = { query = it },
                    onSearch = { vm.search(query, category) },
                    onClear = {
                        query = ""
                        vm.clearSearch()
                    },
                    categories = listOf(category)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Search results
                if (state.searchResults != null) {

                    SectionTitle("Matching Products")

                    if (state.searchLoading) {
                        CircularProgressIndicator()
                    } else if (state.searchResults!!.isEmpty()) {
                        Text("No matching products in this category.")
                    } else {
                        ProductGrid(
                            state.searchResults!!,
                            onProduct
                        )
                    }

                } else {

                    // Category products
                    state.categoryData?.let { data ->

                        SectionTitle("Top Rated Products")

                        ProductGrid(
                            data.featured,
                            onProduct
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        SectionTitle("More Products")

                        if (data.products.isEmpty()) {
                            Text("No additional products.")
                        } else {
                            ProductGrid(
                                data.products,
                                onProduct
                            )
                        }
                    }
                }
            }
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductScreen(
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

@Composable
private fun SearchBar(
    query: String,
    onQuery: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    categories: List<String>
) {
    var hintIndex by remember {
        mutableIntStateOf(0)
    }

    LaunchedEffect(categories, query.isBlank()) {
        if (categories.isNotEmpty() && query.isBlank()) {
            while (true) {
                delay(2200.milliseconds)
                hintIndex = (hintIndex + 1) % categories.size
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier.weight(1f),
            placeholder = {
                Crossfade(
                    targetState = categories.getOrNull(hintIndex) ?: "products",
                    animationSpec = tween(durationMillis = 600),
                    label = "Search hint transition"
                ) { category ->
                    Text(
                        text = "Search \"$category\"",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            alpha = 0.65f
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = onClear) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search"
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(
                onSearch = {
                    onSearch()
                }
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                    alpha = 0.65f
                ),
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                cursorColor = MaterialTheme.colorScheme.primary
            )
        )

        Button(
            onClick = onSearch,
            enabled = query.isNotBlank(),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 16.dp
            )
        ) {
            Text("Search")
        }
    }
}

@Composable
private fun ProductGrid(products: List<Product>, onProduct: (Int) -> Unit) {
    products.chunked(2).forEach { rowProducts ->
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            rowProducts.forEach { product ->
                Card(
                    Modifier.weight(1f).clickable { onProduct(product.id) }
                ) {
                    Column(Modifier.padding(10.dp)) {
                        AsyncImage(
                            model = product.imageUrl,
                            contentDescription = product.title,
                            modifier = Modifier.fillMaxWidth().height(130.dp)
                        )
                        Text(
                            product.title,
                            maxLines = 2,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text("$" + "%.2f".format(product.price), fontWeight = FontWeight.Bold)
                        Text("★ ${product.rating}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            if (rowProducts.size == 1) {
                Spacer(Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))
}

@Composable
private fun ErrorText(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            TextButton(onClick = onRetry) {
                Text("Try again")
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Loading catalogue...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@DrawableRes
private fun getCategoryImage(category: String): Int {
    return when (category.lowercase()) {
        "electronics" ->
            R.drawable.category_electronics

        "jewelery" ->
            R.drawable.category_jewelery

        "men's clothing" ->
            R.drawable.category_men_clothing

        "women's clothing" ->
            R.drawable.category_women_clothing

        else ->
            R.drawable.category_electronics
    }
}

@Composable
private fun CategoryCard(
    category: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(112.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(
            painter = painterResource(
                id = getCategoryImage(category)
            ),
            contentDescription = category,
            modifier = Modifier.size(64.dp),
            contentScale = ContentScale.Fit
        )

        Text(
            text = category.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AppTopBar(
    title: String,
    showBack: Boolean,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(40.dp)
            .offset(x = (-10).dp)
        ) {
            Icon(
                imageVector = if (showBack) {
                    Icons.AutoMirrored.Filled.ArrowBack
                } else {
                    Icons.Outlined.Menu
                },
                contentDescription = if (showBack) "Back" else "Menu"
            )
        }

        Text(
            text = title,
            modifier = Modifier
                .weight(1f),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )

        IconButton(
            onClick = { /* Cart action can be connected later */ },
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.ShoppingCart,
                contentDescription = "Shopping cart"
            )
        }
    }
}
