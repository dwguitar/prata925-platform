import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api/client';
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
    return <p className="mx-auto max-w-2xl px-4 py-8 text-sm text-zinc-400">Carregando...</p>;
  }

  if (!user) {
    return (
      <div className="mx-auto max-w-md px-4 py-12 text-center">
        <p className="text-zinc-400">Faça login para ver seus pedidos.</p>
        <Link to="/login" className="mt-4 inline-block text-gold-400">Entrar</Link>
      </div>
    );
  }

  if (orderId && detail) {
    return (
      <div className="mx-auto max-w-2xl px-4 py-8">
        <Link to="/pedidos" className="text-sm text-gold-400 hover:underline">← Voltar</Link>
        <h1 className="mt-4 text-2xl font-bold">Pedido #{detail.orderId.slice(0, 8)}</h1>
        <p className="mt-1 text-sm text-zinc-400">{formatDate(detail.createdAt)} · {detail.status}</p>
        <p className="mt-4 text-xl font-semibold text-gold-400">{formatCents(detail.totalCents)}</p>

        {detail.timeline && detail.timeline.length > 0 && (
          <ol className="mt-8 space-y-4 border-l border-white/10 pl-6">
            {detail.timeline.map((entry, i) => (
              <li key={i} className="relative">
                <span className="absolute -left-[1.6rem] top-1 h-3 w-3 rounded-full bg-gold-500" />
                <p className="font-medium">{entry.status}</p>
                {entry.message && <p className="text-sm text-zinc-400">{entry.message}</p>}
                <p className="text-xs text-zinc-500">{formatDate(entry.occurredAt)}</p>
              </li>
            ))}
          </ol>
        )}

        {detail.items && detail.items.length > 0 && (
          <ul className="mt-8 space-y-3">
            {detail.items.map((item) => (
              <li key={item.itemId} className="flex justify-between text-sm">
                <span>{item.productName} × {item.quantity}</span>
                <span className="text-gold-400">{formatCents(item.unitPriceCents * item.quantity)}</span>
              </li>
            ))}
          </ul>
        )}
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-2xl px-4 py-8">
      <h1 className="text-2xl font-bold">Meus pedidos</h1>
      {error && <p className="mt-4 text-sm text-red-400">{error}</p>}
      {!error && orders.length === 0 && (
        <p className="mt-6 text-sm text-zinc-400">Nenhum pedido ainda.</p>
      )}
      <ul className="mt-6 space-y-3">
        {orders.map((o) => (
          <li key={o.orderId}>
            <Link
              to={`/pedidos/${o.orderId}`}
              className="flex items-center justify-between rounded-xl border border-white/10 p-4 hover:border-gold-500/30"
            >
              <div>
                <p className="font-medium">#{o.orderId.slice(0, 8)}</p>
                <p className="text-xs text-zinc-500">{formatDate(o.createdAt)}</p>
              </div>
              <div className="text-right">
                <p className="text-gold-400">{formatCents(o.totalCents)}</p>
                <p className="text-xs text-zinc-400">{o.status}</p>
              </div>
            </Link>
          </li>
        ))}
      </ul>
    </div>
  );
}
