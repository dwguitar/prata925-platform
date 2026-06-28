import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api/client';
import { OrderListSkeleton } from '../components/skeletons';
import { formatCents, formatDate } from '../config/branding';
import { useAuth } from '../context/AuthContext';
import type { OrderDetail, OrderSummary } from '../types/api';

export function OrdersPage() {
  const { orderId } = useParams();
  const { user, loading: authLoading } = useAuth();
  const [orders, setOrders] = useState<OrderSummary[]>([]);
  const [detail, setDetail] = useState<OrderDetail | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (authLoading) return;
    if (!user) {
      setLoading(false);
      return;
    }
    if (orderId) {
      api
        .getOrder(orderId)
        .then(setDetail)
        .catch((err) => setError(err instanceof Error ? err.message : 'Erro'))
        .finally(() => setLoading(false));
    } else {
      api
        .listOrders()
        .then(setOrders)
        .catch((err) => setError(err instanceof Error ? err.message : 'Erro'))
        .finally(() => setLoading(false));
    }
  }, [user, authLoading, orderId]);

  if (authLoading || loading) {
    return (
      <div className="mx-auto max-w-2xl px-4 py-8">
        <h1 className="font-serif text-2xl font-semibold text-ink">Meus pedidos</h1>
        <OrderListSkeleton />
      </div>
    );
  }

  if (!user) {
    return (
      <div className="mx-auto max-w-md px-4 py-12 text-center">
        <p className="text-ink-muted">Faça login para ver seus pedidos.</p>
        <Link to="/login" className="mt-4 inline-block text-champagne transition hover:text-champagne-hover">
          Entrar
        </Link>
      </div>
    );
  }

  if (orderId && detail) {
    return (
      <div className="mx-auto max-w-2xl px-4 py-8">
        <Link to="/pedidos" className="text-sm text-champagne transition hover:text-champagne-hover">
          ← Voltar
        </Link>
        <h1 className="mt-4 font-serif text-2xl font-semibold text-ink">
          Pedido #{detail.orderId.slice(0, 8)}
        </h1>
        <p className="mt-1 text-sm text-ink-muted">
          {formatDate(detail.createdAt)} · {detail.status}
        </p>
        <p className="mt-4 text-xl font-semibold text-ink">{formatCents(detail.totalCents)}</p>

        {detail.timeline && detail.timeline.length > 0 && (
          <ol className="mt-8 space-y-4 border-l border-border pl-6">
            {detail.timeline.map((entry, i) => (
              <li key={i} className="relative">
                <span className="absolute -left-[1.6rem] top-1 h-3 w-3 rounded-full bg-champagne" />
                <p className="font-medium text-ink">{entry.status}</p>
                {entry.message && <p className="text-sm text-ink-muted">{entry.message}</p>}
                <p className="text-xs text-ink-subtle">{formatDate(entry.occurredAt)}</p>
              </li>
            ))}
          </ol>
        )}

        {detail.items && detail.items.length > 0 && (
          <ul className="mt-8 space-y-3">
            {detail.items.map((item) => (
              <li key={item.itemId} className="flex justify-between text-sm text-ink">
                <span>
                  {item.productName} × {item.quantity}
                </span>
                <span className="font-semibold">{formatCents(item.unitPriceCents * item.quantity)}</span>
              </li>
            ))}
          </ul>
        )}
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-2xl px-4 py-8">
      <h1 className="font-serif text-2xl font-semibold text-ink">Meus pedidos</h1>
      {error && <p className="mt-4 text-sm text-error">{error}</p>}
      {!error && orders.length === 0 && (
        <p className="mt-6 text-sm text-ink-muted">Nenhum pedido ainda.</p>
      )}
      <ul className="mt-6 space-y-3">
        {orders.map((o) => (
          <li key={o.orderId}>
            <Link
              to={`/pedidos/${o.orderId}`}
              className="flex items-center justify-between rounded-xl border border-border bg-surface p-4 shadow-sm transition hover:border-champagne"
            >
              <div>
                <p className="font-medium text-ink">#{o.orderId.slice(0, 8)}</p>
                <p className="text-xs text-ink-subtle">{formatDate(o.createdAt)}</p>
              </div>
              <div className="text-right">
                <p className="font-semibold text-ink">{formatCents(o.totalCents)}</p>
                <p className="text-xs text-ink-muted">{o.status}</p>
              </div>
            </Link>
          </li>
        ))}
      </ul>
    </div>
  );
}
