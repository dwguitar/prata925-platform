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

export interface RegisterRequest {
  email: string;
  password: string;
  displayName: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface CollectionSummary {
  slug: string;
  name: string;
  description?: string;
  imageUrl?: string;
}

export interface ProductSummary {
  id: string;
  slug: string;
  name: string;
  priceCents: number;
  imageUrl?: string;
  inStock?: boolean;
  collectionSlug?: string;
}

export interface ProductVariant {
  id: string;
  sku?: string;
  label?: string;
  priceCents?: number;
  stock?: number;
}

export interface ProductDetail {
  id: string;
  slug: string;
  name: string;
  priceCents: number;
  imageUrl?: string;
  collectionSlug?: string;
  description?: string;
  certification925?: boolean;
  inStock?: number;
  images?: string[];
  variants?: ProductVariant[];
}

export interface CartItemView {
  itemId: string;
  productId: string;
  productName: string;
  variantId?: string;
  quantity: number;
  unitPriceCents: number;
  imageUrl?: string;
}

export interface CartView {
  cartId: string;
  items: CartItemView[];
  subtotalCents: number;
}

export interface AddCartItemRequest {
  productId: string;
  variantId?: string;
  quantity: number;
}

export interface UpdateCartItemRequest {
  quantity: number;
}

export interface Address {
  id: string;
  label?: string;
  street: string;
  number: string;
  complement?: string;
  neighborhood: string;
  city: string;
  state: string;
  zipCode: string;
}

export interface AddressRequest {
  label?: string;
  street: string;
  number: string;
  complement?: string;
  neighborhood: string;
  city: string;
  state: string;
  zipCode: string;
}

export interface ShippingOption {
  code: string;
  label: string;
  priceCents: number;
  estimatedDays?: number;
}

export interface ShippingQuoteResponse {
  options: ShippingOption[];
}

export interface CreateOrderRequest {
  cartId: string;
  addressId: string;
  shippingCode: string;
}

export interface PaymentInitRequest {
  method: 'PIX' | 'CARD';
  cardToken?: string;
}

export interface PaymentInitResponse {
  paymentId: string;
  method: string;
  pixQrCode?: string;
  pixCopyPaste?: string;
  status: string;
}

export interface PaymentStatusResponse {
  orderId: string;
  status: string;
  paidAt?: string;
}

export interface OrderSummary {
  orderId: string;
  status: string;
  totalCents: number;
  createdAt: string;
}

export interface OrderTimelineEntry {
  status: string;
  message?: string;
  occurredAt: string;
}

export interface OrderDetail extends OrderSummary {
  subtotalCents?: number;
  shippingCents?: number;
  items?: CartItemView[];
  timeline?: OrderTimelineEntry[];
  trackingCode?: string;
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
