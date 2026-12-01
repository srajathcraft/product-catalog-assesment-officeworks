import type { EnquiryInput } from "../types.js";
import type { EmailProvider } from "../providers/email/EmailProvider.js";

export class EnquiryService {
  constructor(private readonly emailProvider: EmailProvider) {}

  async submit(productId: number, input: EnquiryInput): Promise<void> {
    await this.emailProvider.sendProductEnquiry(productId, input);
  }
}
