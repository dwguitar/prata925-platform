import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { api } from '../api/client';
import { ProductCard } from '../components/ProductCard';
import { ProductGridSkeleton } from '../components/skeletons';
import type { ProductSummary } from '../types/api';

export function SearchPage() {
  const [params, setParams] = useSearchParams();
  const q = params.get('q') ?? '';
  const [input, setInput] = useState(q);
  const [results, setResults] = useState<ProductSummary[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setInput(q);
    if (!q.trim()) {
      setResults([]);
      return;
    }
    setLoading(true);
    setError(null);
    api
      .search(q.trim())
      .then(setResults)
      .catch((err) => setError(err instanceof Error ? err.message : 'Erro na busca'))
      .finally(() => setLoading(false));
  }, [q]);

  return (
    <div className="mx-auto max-w-6xl px-4 py-8">
      <h1 className="font-serif text-2xl font-semibold text-ink">Buscar</h1>
      <form
        className="mt-4 flex gap-2"
        onSubmit={(e) => {
          e.preventDefault();
          const term = input.trim();
          setParams(term ? { q: term } : {});
        }}
      >
        <input
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Anéis, colares, pulseiras..."
          className="flex-1 rounded-lg border border-border bg-surface px-4 py-3 text-sm text-ink focus:border-champagne focus:outline-none focus:ring-2 focus:ring-champagne/20"
        />
        <button
          type="submit"
          className="rounded-lg bg-ink px-5 py-3 text-sm font-semibold text-surface transition hover:bg-ink/90"
        >
          Buscar
        </button>
      </form>

      {loading && <div className="mt-6"><ProductGridSkeleton count={6} /></div>}
      {error && <p className="mt-6 text-sm text-error">{error}</p>}

      {!loading && q && !error && (
        <>
          <p className="mt-6 text-sm text-ink-muted">{results.length} resultado(s) para &quot;{q}&quot;</p>
          {results.length > 0 ? (
            <div className="mt-6 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
              {results.map((p) => (
                <ProductCard key={p.id} product={p} />
              ))}
            </div>
          ) : (
            <p className="mt-6 text-sm text-ink-muted">Nenhum resultado encontrado.</p>
          )}
        </>
      )}
    </div>
  );
}
