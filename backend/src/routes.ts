import { Router } from "express";
import type { Request, Response, NextFunction } from "express";
import type { ProductService } from "./services/ProductService.js";
import type { EnquiryService } from "./services/EnquiryService.js";

export function createRoutes(products: ProductService, enquiries: EnquiryService): Router {
  const router = Router();

  router.get("/products/featured", async (_req, res, next) => {
    try { res.json(await products.getFeaturedProducts()); } catch (e) { next(e); }
  });

  router.get("/categories", async (_req, res, next) => {
    try { res.json(await products.getCategories()); } catch (e) { next(e); }
  });

  router.get("/categories/:category/products", async (req, res, next) => {
    try {
      res.json(await products.getCategoryProducts(req.params.category));
    } catch (e) { next(e); }
  });

  router.get("/products", async (req, res, next) => {
    try {
      const query = String(req.query.search ?? "");
      const category = req.query.category ? String(req.query.category) : undefined;
      if (!query.trim()) {
        res.status(400).json({ message: "search query is required" });
        return;
      }
      res.json(await products.searchProducts(query, category));
    } catch (e) { next(e); }
  });

  router.get("/products/:id", async (req, res, next) => {
    try {
      const id = Number(req.params.id);
      if (!Number.isInteger(id) || id <= 0) {
        res.status(400).json({ message: "Invalid product id" });
        return;
      }
      res.json(await products.getProduct(id));
    } catch (e) { next(e); }
  });

  router.post("/products/:id/enquiries", async (req: Request, res: Response, next: NextFunction) => {
    try {
      const id = Number(req.params.id);
      const { name, email, message } = req.body ?? {};
      if (!Number.isInteger(id) || id <= 0 ||
          typeof name !== "string" || name.trim().length < 2 || name.length > 100 ||
          typeof email !== "string" || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email) || email.length > 254 ||
          typeof message !== "string" || message.trim().length < 5 || message.length > 2000) {
        res.status(400).json({ message: "Please provide a valid name, email and message." });
        return;
      }

      await enquiries.submit(id, {
        name: name.trim(),
        email: email.trim(),
        message: message.trim()
      });
      res.status(200).json({ success: true, message: "Enquiry submitted successfully." });
    } catch (e) { next(e); }
  });

  return router;
}
