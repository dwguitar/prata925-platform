import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { api } from '../api/client';
import { ProductCard } from '../components/ProductCard';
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
      <h1 className="text-2xl font-bold">Buscar</h1>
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
          className="flex-1 rounded-xl border border-white/10 bg-pitch-900 px-4 py-3 text-sm focus:border-gold-500/50 focus:outline-none"
        />
        <button type="submit" className="rounded-xl bg-gold-500 px-5 py-3 text-sm font-semibold text-pitch-950">
          Buscar
        </button>
      </form>

      {loading && <p className="mt-6 text-sm text-zinc-400">Buscando...</p>}
      {error && <p className="mt-6 text-sm text-red-400">{error}</p>}

      {!loading && q && !error && (
        <>
          <p className="mt-6 text-sm text-zinc-400">{results.length} resultado(s) para &quot;{q}&quot;</p>
          <div className="mt-6 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {results.map((p) => (
              <ProductCard key={p.id} product={p} />
            ))}
          </div>
        </>
      )}
    </div>
  );
}
