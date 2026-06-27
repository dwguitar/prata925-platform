import type {
  AddCartItemRequest,
  Address,
  AddressRequest,
  ApiError,
  AuthSessionResponse,
  CartView,
  CollectionSummary,
  CreateOrderRequest,
  CustomerProfile,
  LoginRequest,
  OrderDetail,
  OrderSummary,
  PaymentInitRequest,
  PaymentInitResponse,
  PaymentStatusResponse,
  ProductDetail,
  ProductSummary,
  RegisterRequest,
  ShippingQuoteResponse,
  UpdateCartItemRequest,
} from '../types/api';

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? '';

export class ApiClientError extends Error {
  constructor(
    message: string,
    public status: number,
    public body?: ApiError,
  ) {
    super(message);
    this.name = 'ApiClientError';
  }
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers);
  if (init.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }
  if (!headers.has('Accept')) {
    headers.set('Accept', 'application/json');
  }

  const res = await fetch(`${API_BASE}${path}`, {
    ...init,
    credentials: 'include',
    headers,
  });

  if (!res.ok) {
    let body: ApiError | undefined;
    try {
      body = (await res.json()) as ApiError;
    } catch {
      /* empty */
    }
    throw new ApiClientError(body?.message ?? res.statusText, res.status, body);
  }

  if (res.status === 204) {
    return undefined as T;
  }

  return (await res.json()) as T;
}

export const api = {
  register: (payload: RegisterRequest) =>
    request<{ message: string }>('/api/v1/auth/register', { method: 'POST', body: JSON.stringify(payload) }),

  login: (payload: LoginRequest) =>
    request<AuthSessionResponse>('/api/v1/auth/login', { method: 'POST', body: JSON.stringify(payload) }),

  logout: () => request<void>('/api/v1/auth/logout', { method: 'POST' }),

  me: () => request<CustomerProfile>('/api/v1/auth/me'),

  listCollections: () => request<CollectionSummary[]>('/api/v1/catalog/collections'),

  listProductsByCollection: (slug: string) =>
    request<ProductSummary[]>(`/api/v1/catalog/collections/${encodeURIComponent(slug)}/products`),

  getProduct: (slug: string) =>
    request<ProductDetail>(`/api/v1/catalog/products/${encodeURIComponent(slug)}`),

  getRecommendations: (slug: string) =>
    request<ProductSummary[]>(`/api/v1/catalog/products/${encodeURIComponent(slug)}/recommendations`),

  search: (q: string, limit = 20) =>
    request<ProductSummary[]>(`/api/v1/search?q=${encodeURIComponent(q)}&limit=${limit}`),

  getCart: () => request<CartView>('/api/v1/cart'),

  addCartItem: (payload: AddCartItemRequest) =>
    request<CartView>('/api/v1/cart/items', { method: 'POST', body: JSON.stringify(payload) }),

  updateCartItem: (itemId: string, payload: UpdateCartItemRequest) =>
    request<CartView>(`/api/v1/cart/items/${itemId}`, { method: 'PATCH', body: JSON.stringify(payload) }),

  removeCartItem: (itemId: string) =>
    request<CartView>(`/api/v1/cart/items/${itemId}`, { method: 'DELETE' }),

  listAddresses: () => request<Address[]>('/api/v1/customers/addresses'),

  createAddress: (payload: AddressRequest) =>
    request<Address>('/api/v1/customers/addresses', { method: 'POST', body: JSON.stringify(payload) }),

  quoteShipping: (zipCode: string, cartId?: string) =>
    request<ShippingQuoteResponse>('/api/v1/checkout/shipping-quote', {
      method: 'POST',
      body: JSON.stringify({ zipCode, cartId }),
    }),

  createOrder: (payload: CreateOrderRequest, idempotencyKey?: string) =>
    request<OrderDetail>('/api/v1/checkout/orders', {
      method: 'POST',
      body: JSON.stringify(payload),
      headers: idempotencyKey ? { 'Idempotency-Key': idempotencyKey } : undefined,
    }),

  initiatePayment: (orderId: string, payload: PaymentInitRequest) =>
    request<PaymentInitResponse>(`/api/v1/checkout/orders/${orderId}/payment`, {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  getPaymentStatus: (orderId: string) =>
    request<PaymentStatusResponse>(`/api/v1/checkout/orders/${orderId}/payment/status`),

  listOrders: () => request<OrderSummary[]>('/api/v1/orders'),

  getOrder: (orderId: string) => request<OrderDetail>(`/api/v1/orders/${orderId}`),
};
