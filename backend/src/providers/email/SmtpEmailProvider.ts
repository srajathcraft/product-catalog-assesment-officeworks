import nodemailer from "nodemailer";
import type { EmailProvider } from "./EmailProvider.js";
import type { EnquiryInput } from "../../types.js";

export class SmtpEmailProvider implements EmailProvider {
  private transporter = nodemailer.createTransport({
    host: process.env.SMTP_HOST ?? "localhost",
    port: Number(process.env.SMTP_PORT ?? 1025),
    secure: process.env.SMTP_SECURE === "true",
    ...(process.env.SMTP_USER
      ? { auth: { user: process.env.SMTP_USER, pass: process.env.SMTP_PASS ?? "" } }
      : {})
  });

  async sendProductEnquiry(productId: number, enquiry: EnquiryInput): Promise<void> {
    const salesEmail = process.env.SALES_EMAIL;
    if (!salesEmail) throw new Error("SALES_EMAIL is not configured");

    await this.transporter.sendMail({
      from: process.env.EMAIL_FROM ?? "Product Catalogue <no-reply@example.com>",
      to: salesEmail,
      replyTo: enquiry.email,
      subject: `Product enquiry #${productId}`,
      text: [
        `Product ID: ${productId}`,
        `Customer: ${enquiry.name}`,
        `Email: ${enquiry.email}`,
        "",
        enquiry.message
      ].join("\n")
    });
  }
}
