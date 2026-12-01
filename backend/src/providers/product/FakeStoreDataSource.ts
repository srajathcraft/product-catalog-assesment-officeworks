import type { Product } from "../../types.js";
import type { ProductDataSource } from "./ProductDataSource.js";

const BASE_URL = process.env.FAKE_STORE_BASE_URL ?? "https://fakestoreapi.com";

async function getJson<T>(url: string): Promise<T> {
  const response = await fetch(url, { signal: AbortSignal.timeout(10000) });
  if (!response.ok) throw new Error(`Product provider returned ${response.status}`);
  return response.json() as Promise<T>;
}

export class FakeStoreDataSource implements ProductDataSource {
  getAllProducts(): Promise<Product[]> {
    return getJson<Product[]>(`${BASE_URL}/products`);
  }

  getCategories(): Promise<string[]> {
    return getJson<string[]>(`${BASE_URL}/products/categories`);
  }

  getProductsByCategory(category: string): Promise<Product[]> {
    return getJson<Product[]>(
      `${BASE_URL}/products/category/${encodeURIComponent(category)}`
    );
  }

  getProductById(id: number): Promise<Product> {
    return getJson<Product>(`${BASE_URL}/products/${id}`);
  }
}
