import { useEffect, useState } from 'react';
import { api } from '../api/client';
import { formatCents } from '../utils/format';
import type { OpsOverview } from '../types/api';

const STATUS_LABELS = {
  OPERATIONAL: { label: 'Operacional', className: 'bg-emerald-500/20 text-emerald-300' },
  ATTENTION: { label: 'Atenção', className: 'bg-amber-500/20 text-amber-300' },
  CRITICAL: { label: 'Crítico', className: 'bg-red-500/20 text-red-300' },
} as const;

export function OpsDashboard() {
  const [data, setData] = useState<OpsOverview | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api.getOpsOverview()
      .then(setData)
      .catch((err) => setError(err instanceof Error ? err.message : 'Erro'));
  }, []);

  if (error) return <p className="text-sm text-red-400">{error}</p>;
  if (!data) return <p className="text-sm text-zinc-400">Carregando overview...</p>;

  const pill = STATUS_LABELS[data.systemStatus];

  return (
    <div>
      <div className="flex flex-wrap items-center gap-3">
        <h1 className="text-2xl font-bold">Ops Overview</h1>
        <span className={`rounded-full px-3 py-1 text-xs font-semibold ${pill.className}`}>
          {pill.label}
        </span>
      </div>

      <div className="mt-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <Kpi title="Pedidos hoje" value={String(data.ordersToday)} />
        <Kpi title="Pedidos no mês" value={String(data.ordersThisMonth)} />
        <Kpi title="GMV mês" value={formatCents(data.gmvThisMonthCents)} />
        <Kpi title="Ticket médio" value={formatCents(data.averageTicketCents)} />
        <Kpi title="Break-even (meta)" value={String(data.breakEvenOrders)} />
        <Kpi title="Faltam p/ break-even" value={String(data.ordersToBreakEven)} />
        {data.conversionRatePercent != null && (
          <Kpi title="Conversão" value={`${data.conversionRatePercent.toFixed(1)}%`} />
        )}
        {data.lowStockProducts != null && (
          <Kpi title="Baixo estoque" value={String(data.lowStockProducts)} />
        )}
      </div>

      <div className="mt-8 rounded-xl border border-white/10 p-4 text-sm text-zinc-400">
        <p>Sync catálogo: {data.catalogSyncStatus ?? '—'}</p>
        <p>Fila RabbitMQ: {data.rabbitQueueDepth ?? 0}</p>
        <p>Taxa HTTP 5xx: {data.http5xxRate != null ? `${(data.http5xxRate * 100).toFixed(2)}%` : '—'}</p>
      </div>
    </div>
  );
}

function Kpi({ title, value }: { title: string; value: string }) {
  return (
    <div className="rounded-xl border border-white/10 bg-pitch-900/60 p-4">
      <p className="text-xs uppercase tracking-wide text-zinc-500">{title}</p>
      <p className="mt-2 text-2xl font-semibold text-gold-400">{value}</p>
    </div>
  );
}
