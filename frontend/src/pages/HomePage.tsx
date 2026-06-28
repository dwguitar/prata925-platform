import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api/client';
import { CollectionCard } from '../components/CollectionCard';
import { ProductCard } from '../components/ProductCard';
import { ProductCardSkeleton } from '../components/skeletons';
import { TrustBar } from '../components/TrustBar';
import { BRAND, COLLECTIONS } from '../config/branding';
import type { ProductSummary } from '../types/api';

const FEATURED_LIMIT = 6;

export function HomePage() {
  const [featured, setFeatured] = useState<ProductSummary[]>([]);
  const [loadingFeatured, setLoadingFeatured] = useState(true);

  useEffect(() => {
    let cancelled = false;

    Promise.all(
      COLLECTIONS.map((c) =>
        api.listProductsByCollection(c.slug).catch(() => [] as ProductSummary[]),
      ),
    )
      .then((results) => {
        if (cancelled) return;
        const seen = new Set<string>();
        const products: ProductSummary[] = [];
        for (const list of results) {
          for (const product of list) {
            if (!seen.has(product.id)) {
              seen.add(product.id);
              products.push(product);
            }
          }
        }
        setFeatured(products.slice(0, FEATURED_LIMIT));
      })
      .finally(() => {
        if (!cancelled) setLoadingFeatured(false);
      });

    return () => {
      cancelled = true;
    };
  }, []);

  return (
    <div>
      <section className="relative overflow-hidden border-b border-border bg-surface">
        <div className="absolute inset-0 bg-gradient-to-br from-champagne-soft/80 via-surface to-cream-50" />
        <div className="relative mx-auto grid max-w-6xl items-center gap-10 px-4 py-12 sm:py-16 lg:grid-cols-2 lg:gap-16 lg:py-20">
          <div>
            <p className="text-sm font-medium uppercase tracking-widest text-champagne">
              Nordeste em prata 925
            </p>
            <h1 className="mt-3 max-w-xl font-serif text-4xl font-semibold leading-tight text-ink sm:text-5xl lg:text-[3.25rem]">
              {BRAND.heroTitle}
            </h1>
            <p className="mt-4 max-w-lg text-lg leading-relaxed text-ink-muted">
              {BRAND.heroSubtitle}
            </p>
            <div className="mt-8 flex flex-wrap gap-3">
              <Link
                to="/colecao/nordestina-chic"
                className="rounded-lg bg-ink px-6 py-3 text-sm font-semibold text-surface transition hover:bg-ink/90"
              >
                Ver coleções
              </Link>
              <Link
                to="/busca"
                className="rounded-lg border border-border bg-surface px-6 py-3 text-sm font-medium text-ink transition hover:border-champagne"
              >
                Buscar joias
              </Link>
            </div>
          </div>

          <div className="relative mx-auto w-full max-w-md lg:max-w-none">
            <div className="overflow-hidden rounded-2xl border border-border bg-cream-100 shadow-md">
              <img
                src={BRAND.heroImage}
                alt="Joias em prata 925 — coleção editorial"
                className="aspect-[4/5] w-full object-cover sm:aspect-[5/6]"
                width={640}
                height={768}
                fetchPriority="high"
              />
            </div>
            <div className="absolute -bottom-4 -left-4 hidden rounded-xl border border-border bg-surface px-4 py-3 shadow-sm sm:block">
              <p className="font-serif text-sm font-semibold text-ink">Certificação 925</p>
              <p className="text-xs text-ink-muted">Autenticidade garantida</p>
            </div>
          </div>
        </div>
      </section>

      <TrustBar />

      <section className="mx-auto max-w-6xl px-4 py-14">
        <div className="flex items-end justify-between gap-4">
          <div>
            <h2 className="font-serif text-2xl font-semibold text-ink">Destaques</h2>
            <p className="mt-1 text-sm text-ink-muted">Peças selecionadas das nossas coleções.</p>
          </div>
          <Link
            to="/colecao/nordestina-chic"
            className="hidden text-sm font-medium text-champagne transition hover:text-champagne-hover sm:inline"
          >
            Ver tudo →
          </Link>
        </div>

        <div className="mt-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {loadingFeatured
            ? Array.from({ length: 3 }).map((_, i) => <ProductCardSkeleton key={i} />)
            : featured.length > 0
              ? featured.map((product) => <ProductCard key={product.id} product={product} />)
              : (
                <p className="col-span-full text-sm text-ink-muted">
                  Em breve novas peças. Explore as{' '}
                  <Link to="/colecao/nordestina-chic" className="text-champagne hover:underline">
                    coleções
                  </Link>
                  .
                </p>
              )}
        </div>
      </section>

      <section className="border-t border-border bg-cream-50">
        <div className="mx-auto max-w-6xl px-4 py-14">
          <h2 className="font-serif text-2xl font-semibold text-ink">Coleções</h2>
          <p className="mt-1 text-sm text-ink-muted">Três linhas que celebram a identidade nordestina.</p>
          <div className="mt-8 grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
            {COLLECTIONS.map((collection) => (
              <CollectionCard key={collection.slug} collection={collection} />
            ))}
          </div>
        </div>
      </section>

      <section className="border-t border-border">
        <div className="mx-auto max-w-6xl px-4 py-14 text-center">
          <p className="text-sm font-medium uppercase tracking-widest text-champagne">Nordeste brasileiro</p>
          <h2 className="mx-auto mt-3 max-w-2xl font-serif text-3xl font-semibold text-ink">
            Artesanato em prata com alma regional
          </h2>
          <p className="mx-auto mt-4 max-w-xl text-ink-muted">
            Cada peça carrega referências do litoral, do sertão e da tradição — com a leveza e o brilho da prata 925.
          </p>
          <Link
            to="/busca"
            className="mt-8 inline-block rounded-lg border border-border bg-surface px-8 py-3 text-sm font-medium text-ink transition hover:border-champagne"
          >
            Descobrir joias
          </Link>
        </div>
      </section>
    </div>
  );
}
