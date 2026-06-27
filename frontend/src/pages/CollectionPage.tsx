import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { api } from '../api/client';
import { ProductCard } from '../components/ProductCard';
import { COLLECTIONS } from '../config/branding';
import type { ProductSummary } from '../types/api';

export function CollectionPage() {
  const { slug = '' } = useParams();
  const [products, setProducts] = useState<ProductSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const meta = COLLECTIONS.find((c) => c.slug === slug);

  useEffect(() => {
    setLoading(true);
    setError(null);
    api
      .listProductsByCollection(slug)
      .then(setProducts)
      .catch((err) => setError(err instanceof Error ? err.message : 'Erro ao carregar produtos'))
      .finally(() => setLoading(false));
  }, [slug]);

  return (
    <div className="mx-auto max-w-6xl px-4 py-8">
      <h1 className="text-3xl font-bold text-zinc-50">{meta?.name ?? slug}</h1>
      {meta?.description && <p className="mt-2 text-zinc-400">{meta.description}</p>}

      {loading && <p className="mt-8 text-sm text-zinc-400">Carregando produtos...</p>}
      {error && <p className="mt-8 text-sm text-red-400">{error}</p>}

      {!loading && !error && (
        <div className="mt-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {products.length === 0 ? (
            <p className="text-sm text-zinc-400">Nenhum produto nesta coleção.</p>
          ) : (
            products.map((p) => <ProductCard key={p.id} product={p} />)
          )}
        </div>
      )}
    </div>
  );
}
