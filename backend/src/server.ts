console.log("***** SERVER.TS UPDATED CODE IS RUNNING *****");
import "dotenv/config";
import express from "express";
import cors from "cors";
import { FakeStoreDataSource } from "./providers/product/FakeStoreDataSource.js";
import { SmtpEmailProvider } from "./providers/email/SmtpEmailProvider.js";
import { ProductService } from "./services/ProductService.js";
import { EnquiryService } from "./services/EnquiryService.js";
import { createRoutes } from "./routes.js";
import dotenv from "dotenv";
import path from "path";

const result = dotenv.config({
    path: path.resolve(process.cwd(), ".env")
});

console.log("Current directory:", process.cwd());
console.log("ENV loading error:", result.error);
console.log("SALES_EMAIL:", process.env.SALES_EMAIL);

const app = express();
app.use(cors());
app.use(express.json({ limit: "20kb" }));

app.get("/health", (_req, res) => res.json({ status: "ok" }));

const productService = new ProductService(new FakeStoreDataSource());
const enquiryService = new EnquiryService(new SmtpEmailProvider());

app.use("/api", createRoutes(productService, enquiryService));

app.use((error: unknown, _req: express.Request, res: express.Response, _next: express.NextFunction) => {
  // Do not log request bodies or customer contact details.
  console.error("Request failed:", error instanceof Error ? error.message : "Unknown error");
  res.status(502).json({ message: "The request could not be completed. Please try again." });
});

const port = Number(process.env.PORT ?? 3000);
app.listen(port, "0.0.0.0", () => {
  console.log(`Product Catalogue API listening on port ${port}`);
});
