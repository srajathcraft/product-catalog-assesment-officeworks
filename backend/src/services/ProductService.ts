import type { Product, CategoryProducts } from "../types.js";
import type { ProductDataSource } from "../providers/product/ProductDataSource.js";

export class ProductService {
  constructor(private readonly source: ProductDataSource) {}

  async getFeaturedProducts(): Promise<Product[]> {
    const all = await this.source.getAllProducts();
    const ids = (process.env.FEATURED_PRODUCT_IDS ?? "1,2,3,4,5")
      .split(",").map(Number).filter(Number.isFinite);
    return ids.map(id => all.find(p => p.id === id)).filter((p): p is Product => !!p);
  }

  getCategories(): Promise<string[]> {
    return this.source.getCategories();
  }

  async getCategoryProducts(category: string): Promise<CategoryProducts> {
    const products = await this.source.getProductsByCategory(category);
    const sorted = [...products].sort((a, b) => b.rating.rate - a.rating.rate);
    return { featured: sorted.slice(0, 5), products: sorted.slice(5) };
  }

  async searchProducts(query: string, category?: string): Promise<Product[]> {
    const normalized = query.trim().toLocaleLowerCase();
    if (!normalized) return [];
    const products = category
      ? await this.source.getProductsByCategory(category)
      : await this.source.getAllProducts();
    return products.filter(p =>
      p.title.toLocaleLowerCase().includes(normalized) ||
      p.description.toLocaleLowerCase().includes(normalized)
    );
  }

  getProduct(id: number): Promise<Product> {
    return this.source.getProductById(id);
  }
}
