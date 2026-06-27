import type {
  ApiError,
  AuthSessionResponse,
  CustomerProfile,
  LoginRequest,
  OpsOverview,
  OrderSummary,
  SyncStatusResponse,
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
  login: (payload: LoginRequest) =>
    request<AuthSessionResponse>('/api/v1/auth/login', { method: 'POST', body: JSON.stringify(payload) }),

  logout: () => request<void>('/api/v1/auth/logout', { method: 'POST' }),

  me: () => request<CustomerProfile>('/api/v1/auth/me'),

  getOpsOverview: () => request<OpsOverview>('/api/v1/admin/ops/overview'),

  triggerCatalogSync: () =>
    request<SyncStatusResponse>('/api/v1/admin/catalog/sync', { method: 'POST' }),

  getCatalogSyncStatus: () => request<SyncStatusResponse>('/api/v1/admin/catalog/sync/status'),

  listAdminOrders: (status?: string) => {
    const qs = status ? `?status=${encodeURIComponent(status)}` : '';
    return request<OrderSummary[]>(`/api/v1/admin/orders${qs}`);
  },

  reprocessWebhook: (orderId: string) =>
    request<void>(`/api/v1/admin/orders/${orderId}/reprocess-webhook`, { method: 'POST' }),
};
