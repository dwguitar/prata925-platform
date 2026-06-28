import { useEffect, useRef, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api/client';
import { ProductCard } from '../components/ProductCard';
import { ProductPageSkeleton } from '../components/skeletons';
import { ProductGallery } from '../components/ProductGallery';
import { ProductStickyBar } from '../components/ProductStickyBar';
import { COLLECTIONS, formatCents } from '../config/branding';
import { useCart } from '../context/CartContext';
import type { ProductDetail, ProductSummary } from '../types/api';

function collectImages(product: ProductDetail): string[] {
  const fromList = product.images?.filter(Boolean) ?? [];
  if (fromList.length > 0) return fromList;
  if (product.imageUrl) return [product.imageUrl];
  return ['/placeholder-product.svg'];
}

export function ProductPage() {
  const { slug = '' } = useParams();
  const { refresh, setDrawerOpen } = useCart();
  const [product, setProduct] = useState<ProductDetail | null>(null);
  const [recommendations, setRecommendations] = useState<ProductSummary[]>([]);
  const [variantId, setVariantId] = useState<string | undefined>();
  const [loading, setLoading] = useState(true);
  const [adding, setAdding] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [showStickyBar, setShowStickyBar] = useState(false);
  const ctaRef = useRef<HTMLButtonElement>(null);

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

  useEffect(() => {
    const el = ctaRef.current;
    if (!el || !product) return;

    const observer = new IntersectionObserver(
      ([entry]) => setShowStickyBar(!entry.isIntersecting),
      { threshold: 0, rootMargin: '0px' },
    );
    observer.observe(el);
    return () => observer.disconnect();
  }, [product]);

  async function handleAddToCart() {
    if (!product) return;
    setAdding(true);
    setError(null);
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
    return <ProductPageSkeleton />;
  }

  if (error || !product) {
    return <p className="mx-auto max-w-6xl px-4 py-8 text-sm text-error">{error ?? 'Produto não encontrado'}</p>;
  }

  const images = collectImages(product);
  const collection = COLLECTIONS.find((c) => c.slug === product.collectionSlug);
  const displayPrice =
    product.variants?.find((v) => v.id === variantId)?.priceCents ?? product.priceCents;

  return (
    <>
      <div className="mx-auto max-w-6xl px-4 py-8 pb-28 sm:pb-8">
        {collection && (
          <nav className="mb-6 text-sm text-ink-muted" aria-label="Breadcrumb">
            <Link to="/" className="transition hover:text-champagne">
              Início
            </Link>
            <span className="mx-2 text-ink-subtle">/</span>
            <Link to={`/colecao/${collection.slug}`} className="transition hover:text-champagne">
              {collection.name}
            </Link>
            <span className="mx-2 text-ink-subtle">/</span>
            <span className="text-ink">{product.name}</span>
          </nav>
        )}

        <div className="grid gap-8 lg:grid-cols-2 lg:gap-12">
          <ProductGallery images={images} productName={product.name} />

          <div>
            <h1 className="font-serif text-3xl font-semibold text-ink">{product.name}</h1>
            <p className="mt-3 text-2xl font-semibold text-ink">{formatCents(displayPrice)}</p>
            {product.certification925 && (
              <span className="mt-2 inline-block rounded-full bg-champagne-soft px-3 py-1 text-xs font-medium text-champagne">
                Prata 925 certificada
              </span>
            )}
            {product.description && (
              <p className="mt-6 leading-relaxed text-ink-muted">{product.description}</p>
            )}

            {product.variants && product.variants.length > 0 && (
              <div className="mt-6">
                <p className="text-sm font-medium text-ink">Variação</p>
                <div className="mt-2 flex flex-wrap gap-2">
                  {product.variants.map((v) => (
                    <button
                      key={v.id}
                      type="button"
                      onClick={() => setVariantId(v.id)}
                      className={`rounded-lg border px-4 py-2 text-sm transition ${
                        variantId === v.id
                          ? 'border-champagne bg-champagne-soft text-ink'
                          : 'border-border text-ink-muted hover:border-champagne'
                      }`}
                    >
                      {v.label ?? v.sku}
                    </button>
                  ))}
                </div>
              </div>
            )}

            {error && <p className="mt-4 text-sm text-error">{error}</p>}

            <button
              ref={ctaRef}
              type="button"
              disabled={adding}
              onClick={() => void handleAddToCart()}
              className="mt-8 w-full rounded-lg bg-ink py-3 text-sm font-semibold text-surface transition hover:bg-ink/90 disabled:opacity-60 sm:w-auto sm:px-10"
            >
              {adding ? 'Adicionando...' : 'Adicionar ao carrinho'}
            </button>
          </div>
        </div>

        {recommendations.length > 0 && (
          <section className="mt-16">
            <h2 className="font-serif text-xl font-semibold text-ink">Você também pode gostar</h2>
            <div className="mt-6 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
              {recommendations.map((p) => (
                <ProductCard key={p.id} product={p} />
              ))}
            </div>
          </section>
        )}
      </div>

      <ProductStickyBar
        priceCents={displayPrice}
        adding={adding}
        onAddToCart={() => void handleAddToCart()}
        visible={showStickyBar}
      />
    </>
  );
}
