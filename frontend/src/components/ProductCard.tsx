import { Link } from 'react-router-dom';
import { formatCents } from '../config/branding';
import type { ProductSummary } from '../types/api';

interface ProductCardProps {
  product: ProductSummary;
}

export function ProductCard({ product }: ProductCardProps) {
  const image = product.imageUrl ?? '/placeholder-product.svg';

  return (
    <Link
      to={`/produto/${product.slug}`}
      className="group flex flex-col overflow-hidden rounded-2xl border border-white/10 bg-pitch-900/60 transition hover:border-gold-500/30"
    >
      <div className="aspect-square overflow-hidden bg-pitch-800">
        <img
          src={image}
          alt={product.name}
          className="h-full w-full object-cover transition group-hover:scale-105"
          loading="lazy"
        />
      </div>
      <div className="flex flex-1 flex-col gap-1 p-4">
        <h3 className="line-clamp-2 text-sm font-medium text-zinc-100">{product.name}</h3>
        <p className="mt-auto text-base font-semibold text-gold-400">{formatCents(product.priceCents)}</p>
        {product.inStock === false && (
          <span className="text-xs text-red-400">Indisponível</span>
        )}
      </div>
    </Link>
  );
}
