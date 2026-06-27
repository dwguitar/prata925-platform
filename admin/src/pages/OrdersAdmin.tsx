import { useEffect, useState } from 'react';
import { api } from '../api/client';
import { formatCents, formatDate } from '../utils/format';
import type { OrderSummary } from '../types/api';

export function OrdersAdmin() {
  const [orders, setOrders] = useState<OrderSummary[]>([]);
  const [statusFilter, setStatusFilter] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [busyId, setBusyId] = useState<string | null>(null);

  async function load() {
    setLoading(true);
    setError(null);
    try {
      const data = await api.listAdminOrders(statusFilter || undefined);
      setOrders(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void load();
  }, [statusFilter]);

  async function reprocess(orderId: string) {
    setBusyId(orderId);
    try {
      await api.reprocessWebhook(orderId);
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao reprocessar');
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div>
      <h1 className="text-2xl font-bold">Pedidos (admin)</h1>
      <div className="mt-4 flex gap-2">
        <input
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
          placeholder="Filtrar por status"
          className="rounded-lg border border-white/10 bg-pitch-900 px-3 py-2 text-sm"
        />
        <button type="button" onClick={() => void load()} className="rounded-lg border border-white/20 px-3 py-2 text-sm">
          Atualizar
        </button>
      </div>

      {loading && <p className="mt-6 text-sm text-zinc-400">Carregando...</p>}
      {error && <p className="mt-6 text-sm text-red-400">{error}</p>}

      <div className="mt-6 overflow-x-auto">
        <table className="w-full text-left text-sm">
          <thead>
            <tr className="border-b border-white/10 text-zinc-500">
              <th className="py-2 pr-4">ID</th>
              <th className="py-2 pr-4">Status</th>
              <th className="py-2 pr-4">Total</th>
              <th className="py-2 pr-4">Criado</th>
              <th className="py-2">Ações</th>
            </tr>
          </thead>
          <tbody>
            {orders.map((o) => (
              <tr key={o.orderId} className="border-b border-white/5">
                <td className="py-3 pr-4 font-mono text-xs">{o.orderId.slice(0, 8)}</td>
                <td className="py-3 pr-4">{o.status}</td>
                <td className="py-3 pr-4 text-gold-400">{formatCents(o.totalCents)}</td>
                <td className="py-3 pr-4 text-zinc-400">{formatDate(o.createdAt)}</td>
                <td className="py-3">
                  <button
                    type="button"
                    disabled={busyId === o.orderId}
                    onClick={() => void reprocess(o.orderId)}
                    className="rounded border border-white/20 px-2 py-1 text-xs hover:border-gold-500/40 disabled:opacity-50"
                  >
                    Reprocessar webhook
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {!loading && orders.length === 0 && (
          <p className="mt-4 text-sm text-zinc-500">Nenhum pedido encontrado.</p>
        )}
      </div>
    </div>
  );
}
