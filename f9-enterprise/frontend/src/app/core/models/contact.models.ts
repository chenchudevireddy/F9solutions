export type BudgetRange = 'UNDER_10K' | 'TEN_TO_50K' | 'FIFTY_TO_100K' | 'OVER_100K';
export type InquiryStatus = 'NEW' | 'IN_REVIEW' | 'RESPONDED' | 'CLOSED';
export type InquiryPriority = 'LOW' | 'NORMAL' | 'HIGH' | 'URGENT';

export interface ContactRequest {
  name: string;
  email: string;
  phone?: string;
  company?: string;
  service: string;
  budget: BudgetRange;
  message: string;
  source?: string;
}

export interface ContactResponse {
  id: number;
  name: string;
  email: string;
  phone?: string;
  company?: string;
  service: string;
  budget: BudgetRange;
  message: string;
  status: InquiryStatus;
  priority: InquiryPriority;
  assignedTo?: string;
  notes?: string;
  ipAddress?: string;
  createdAt: string;
  updatedAt: string;
}

export interface UpdateInquiry {
  status?: InquiryStatus;
  priority?: InquiryPriority;
  assignedTo?: string;
  notes?: string;
}

export interface InquiryStats {
  NEW: number;
  IN_REVIEW: number;
  RESPONDED: number;
  CLOSED: number;
  total: number;
  newToday: number;
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}
