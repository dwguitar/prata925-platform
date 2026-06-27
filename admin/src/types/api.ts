export interface ApiError {
  code?: string;
  message?: string;
  timestamp?: string;
}

export interface CustomerProfile {
  customerId: string;
  email: string;
  displayName: string;
  role: string;
}

export interface AuthSessionResponse extends CustomerProfile {}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface OrderSummary {
  orderId: string;
  status: string;
  totalCents: number;
  createdAt: string;
}

export interface SyncStatusResponse {
  status: string;
  lastSyncAt?: string;
  productsSynced?: number;
  message?: string;
}

export interface OpsOverview {
  systemStatus: 'OPERATIONAL' | 'ATTENTION' | 'CRITICAL';
  ordersToday: number;
  ordersThisMonth: number;
  gmvThisMonthCents: number;
  averageTicketCents: number;
  breakEvenOrders: number;
  ordersToBreakEven: number;
  conversionRatePercent?: number;
  http5xxRate?: number;
  catalogSyncStatus?: string;
  rabbitQueueDepth?: number;
  lowStockProducts?: number;
}
