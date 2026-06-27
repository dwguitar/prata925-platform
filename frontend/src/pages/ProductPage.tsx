import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { api } from '../api/client';
import { ProductCard } from '../components/ProductCard';
import { formatCents } from '../config/branding';
import { useCart } from '../context/CartContext';
import type { ProductDetail, ProductSummary } from '../types/api';

export function ProductPage() {
  const { slug = '' } = useParams();
  const { refresh, setDrawerOpen } = useCart();
  const [product, setProduct] = useState<ProductDetail | null>(null);
  const [recommendations, setRecommendations] = useState<ProductSummary[]>([]);
  const [variantId, setVariantId] = useState<string | undefined>();
  const [loading, setLoading] = useState(true);
  const [adding, setAdding] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setLoading(true);
    setError(null);
    Promise.all([api.getProduct(slug), api.getRecommendations(slug)])
      .then(([detail, recs]) => {
        setProduct(detail);
        setRecommendations(recs);
        setVariantId(detail.variants?.[0]?.id);
      })
      .catch((err) => setError(err instanceof Error ? err.message : 'Produto não encontrado'))
      .finally(() => setLoading(false));
  }, [slug]);

  async function handleAddToCart() {
    if (!product) return;
    setAdding(true);
    try {
      await api.addCartItem({
        productId: product.id,
        variantId,
        quantity: 1,
      });
      await refresh();
      setDrawerOpen(true);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao adicionar');
    } finally {
      setAdding(false);
    }
  }

  if (loading) {
    return <p className="mx-auto max-w-6xl px-4 py-8 text-sm text-zinc-400">Carregando...</p>;
  }

  if (error || !product) {
    return <p className="mx-auto max-w-6xl px-4 py-8 text-sm text-red-400">{error ?? 'Produto não encontrado'}</p>;
  }

  const image = product.images?.[0] ?? product.imageUrl ?? '/placeholder-product.svg';

  return (
    <div className="mx-auto max-w-6xl px-4 py-8">
      <div className="grid gap-8 lg:grid-cols-2">
        <div className="overflow-hidden rounded-2xl border border-white/10 bg-pitch-900">
          <img src={image} alt={product.name} className="aspect-square w-full object-cover" />
        </div>
        <div>
          <h1 className="text-3xl font-bold text-zinc-50">{product.name}</h1>
          <p className="mt-3 text-2xl font-semibold text-gold-400">{formatCents(product.priceCents)}</p>
          {product.certification925 && (
            <span className="mt-2 inline-block rounded-full bg-gold-500/10 px-3 py-1 text-xs font-medium text-gold-400">
              Prata 925 certificada
            </span>
          )}
          {product.description && <p className="mt-6 text-zinc-300 leading-relaxed">{product.description}</p>}

          {product.variants && product.variants.length > 0 && (
            <div className="mt-6">
              <p className="text-sm font-medium text-zinc-300">Variação</p>
              <div className="mt-2 flex flex-wrap gap-2">
                {product.variants.map((v) => (
                  <button
                    key={v.id}
                    type="button"
                    onClick={() => setVariantId(v.id)}
                    className={`rounded-full border px-4 py-2 text-sm ${
                      variantId === v.id
                        ? 'border-gold-500 bg-gold-500/10 text-gold-400'
                        : 'border-white/20 text-zinc-300'
                    }`}
                  >
                    {v.label ?? v.sku}
                  </button>
                ))}
              </div>
            </div>
          )}

          <button
            type="button"
            disabled={adding}
            onClick={() => void handleAddToCart()}
            className="mt-8 w-full rounded-full bg-gold-500 py-3 text-sm font-semibold text-pitch-950 hover:bg-gold-400 disabled:opacity-60 sm:w-auto sm:px-10"
          >
            {adding ? 'Adicionando...' : 'Adicionar ao carrinho'}
          </button>
        </div>
      </div>

      {recommendations.length > 0 && (
        <section className="mt-16">
          <h2 className="text-xl font-semibold">Você também pode gostar</h2>
          <div className="mt-6 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {recommendations.map((p) => (
              <ProductCard key={p.id} product={p} />
            ))}
          </div>
        </section>
      )}
    </div>
  );
}
