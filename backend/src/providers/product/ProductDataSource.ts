import type { Product } from "../../types.js";

export interface ProductDataSource {
  getAllProducts(): Promise<Product[]>;
  getCategories(): Promise<string[]>;
  getProductsByCategory(category: string): Promise<Product[]>;
  getProductById(id: number): Promise<Product>;
}
