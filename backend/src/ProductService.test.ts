import test from "node:test";
import assert from "node:assert/strict";
import { ProductService } from "./services/ProductService.js";
import type { Product } from "./types.js";
import type { ProductDataSource } from "./providers/product/ProductDataSource.js";

const sample: Product[] = Array.from({ length: 7 }, (_, i) => ({
  id: i + 1, title: `Product ${i + 1}`, price: 10,
  description: i === 0 ? "A useful phone" : "General item",
  category: "electronics", image: "",
  rating: { rate: 5 - i * 0.2, count: 10 }
}));

const source: ProductDataSource = {
  getAllProducts: async () => sample,
  getCategories: async () => ["electronics"],
  getProductsByCategory: async () => sample,
  getProductById: async id => sample.find(p => p.id === id)!
};

test("returns five configured featured products", async () => {
  const result = await new ProductService(source).getFeaturedProducts();
  assert.equal(result.length, 5);
});

test("search matches product description", async () => {
  const result = await new ProductService(source).searchProducts("PHONE");
  assert.equal(result.length, 1);
  assert.equal(result[0].id, 1);
});

test("splits category into five featured and remaining products", async () => {
  const result = await new ProductService(source).getCategoryProducts("electronics");
  assert.equal(result.featured.length, 5);
  assert.equal(result.products.length, 2);
});
