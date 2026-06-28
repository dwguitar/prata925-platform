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
      className="group flex flex-col overflow-hidden rounded-xl border border-border bg-surface shadow-sm transition hover:border-border-strong hover:shadow-md"
    >
      <div className="aspect-square overflow-hidden bg-cream-100">
        <img
          src={image}
          alt={product.name}
          className="h-full w-full object-cover transition duration-300 group-hover:scale-105"
          loading="lazy"
        />
      </div>
      <div className="flex flex-1 flex-col gap-1 p-4">
        <h3 className="line-clamp-2 text-sm font-medium text-ink">{product.name}</h3>
        <p className="mt-auto text-base font-semibold text-ink">{formatCents(product.priceCents)}</p>
        {product.inStock === false && (
          <span className="text-xs text-error">Indisponível</span>
        )}
      </div>
    </Link>
  );
}
