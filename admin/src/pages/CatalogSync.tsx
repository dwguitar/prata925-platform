import { useEffect, useState } from 'react';
import { api } from '../api/client';
import { formatDate } from '../utils/format';
import type { SyncStatusResponse } from '../types/api';

export function CatalogSync() {
  const [status, setStatus] = useState<SyncStatusResponse | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function load() {
    try {
      const data = await api.getCatalogSyncStatus();
      setStatus(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro');
    }
  }

  useEffect(() => {
    void load();
  }, []);

  async function trigger() {
    setLoading(true);
    setError(null);
    try {
      const data = await api.triggerCatalogSync();
      setStatus(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao sincronizar');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div>
      <h1 className="text-2xl font-bold">Sincronização de catálogo</h1>
      <p className="mt-1 text-sm text-zinc-400">Dispara sync com ERP/fornecedor e acompanha status.</p>

      {error && <p className="mt-4 text-sm text-red-400">{error}</p>}

      <button
        type="button"
        disabled={loading}
        onClick={() => void trigger()}
        className="mt-6 rounded-lg bg-gold-500 px-5 py-2.5 text-sm font-semibold text-pitch-950 disabled:opacity-60"
      >
        {loading ? 'Sincronizando...' : 'Disparar sync'}
      </button>

      {status && (
        <div className="mt-8 rounded-xl border border-white/10 p-4 text-sm">
          <p><span className="text-zinc-500">Status:</span> {status.status}</p>
          {status.lastSyncAt && (
            <p className="mt-2"><span className="text-zinc-500">Último sync:</span> {formatDate(status.lastSyncAt)}</p>
          )}
          {status.productsSynced != null && (
            <p className="mt-2"><span className="text-zinc-500">Produtos:</span> {status.productsSynced}</p>
          )}
          {status.message && <p className="mt-2 text-zinc-400">{status.message}</p>}
        </div>
      )}
    </div>
  );
}
