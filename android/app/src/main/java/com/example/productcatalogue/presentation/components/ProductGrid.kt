package com.example.productcatalogue.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.productcatalogue.domain.model.Product

@Composable
fun ProductGrid(
    products: List<Product>,
    onProduct: (Int) -> Unit
) {
    products.chunked(2).forEach { rowProducts ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
        ) {
            rowProducts.forEach { product ->
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onProduct(product.id) }
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp)
                    ) {
                        AsyncImage(
                            model = product.imageUrl,
                            contentDescription = product.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        )

                        Text(
                            text = product.title,
                            maxLines = 2,
                            style = MaterialTheme.typography.titleSmall
                        )

                        Text(
                            text = "$" + "%.2f".format(product.price),
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "★ ${product.rating}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            if (rowProducts.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
