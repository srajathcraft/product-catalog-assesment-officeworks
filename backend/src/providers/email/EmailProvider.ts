import type { EnquiryInput } from "../../types.js";

export interface EmailProvider {
  sendProductEnquiry(productId: number, enquiry: EnquiryInput): Promise<void>;
}
