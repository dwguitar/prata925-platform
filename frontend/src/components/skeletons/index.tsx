export function ProductCardSkeleton() {
  return (
    <div className="flex flex-col overflow-hidden rounded-xl border border-border bg-surface shadow-sm">
      <div className="aspect-square animate-pulse bg-cream-100" />
      <div className="space-y-2 p-4">
        <div className="h-4 w-full max-w-[85%] animate-pulse rounded bg-cream-100" />
        <div className="h-4 w-full max-w-[50%] animate-pulse rounded bg-cream-100" />
        <div className="h-5 w-20 animate-pulse rounded bg-cream-100" />
      </div>
    </div>
  );
}

interface ProductGridSkeletonProps {
  count?: number;
  columns?: '2' | '3' | '4';
}

export function ProductGridSkeleton({ count = 6, columns = '3' }: ProductGridSkeletonProps) {
  const gridClass =
    columns === '4'
      ? 'sm:grid-cols-2 lg:grid-cols-4'
      : columns === '2'
        ? 'sm:grid-cols-2'
        : 'sm:grid-cols-2 lg:grid-cols-3';

  return (
    <div className={`grid gap-4 ${gridClass}`} aria-busy="true" aria-label="Carregando produtos">
      {Array.from({ length: count }).map((_, i) => (
        <ProductCardSkeleton key={i} />
      ))}
    </div>
  );
}

export function ProductPageSkeleton() {
  return (
    <div className="mx-auto max-w-6xl px-4 py-8" aria-busy="true" aria-label="Carregando produto">
      <div className="mb-6 h-4 w-48 animate-pulse rounded bg-cream-100" />
      <div className="grid gap-8 lg:grid-cols-2 lg:gap-12">
        <div className="aspect-square animate-pulse rounded-xl bg-cream-100" />
        <div className="space-y-4">
          <div className="h-9 w-full max-w-md animate-pulse rounded bg-cream-100" />
          <div className="h-8 w-32 animate-pulse rounded bg-cream-100" />
          <div className="h-6 w-40 animate-pulse rounded-full bg-cream-100" />
          <div className="space-y-2 pt-4">
            <div className="h-4 w-full animate-pulse rounded bg-cream-100" />
            <div className="h-4 w-full animate-pulse rounded bg-cream-100" />
            <div className="h-4 w-full max-w-sm animate-pulse rounded bg-cream-100" />
          </div>
          <div className="h-12 w-full max-w-xs animate-pulse rounded-lg bg-cream-100" />
        </div>
      </div>
    </div>
  );
}

export function OrderListSkeleton() {
  return (
    <ul className="mt-6 space-y-3" aria-busy="true" aria-label="Carregando pedidos">
      {Array.from({ length: 4 }).map((_, i) => (
        <li key={i} className="flex items-center justify-between rounded-xl border border-border p-4">
          <div className="space-y-2">
            <div className="h-4 w-24 animate-pulse rounded bg-cream-100" />
            <div className="h-3 w-32 animate-pulse rounded bg-cream-100" />
          </div>
          <div className="space-y-2 text-right">
            <div className="ml-auto h-4 w-20 animate-pulse rounded bg-cream-100" />
            <div className="ml-auto h-3 w-16 animate-pulse rounded bg-cream-100" />
          </div>
        </li>
      ))}
    </ul>
  );
}

export function PageTitleSkeleton() {
  return (
    <div className="space-y-2" aria-hidden>
      <div className="h-9 w-56 animate-pulse rounded bg-cream-100" />
      <div className="h-4 w-72 max-w-full animate-pulse rounded bg-cream-100" />
    </div>
  );
}
