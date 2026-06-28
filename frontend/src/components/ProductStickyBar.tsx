import { formatCents } from '../config/branding';

interface ProductStickyBarProps {
  priceCents: number;
  adding: boolean;
  onAddToCart: () => void;
  visible: boolean;
}

export function ProductStickyBar({ priceCents, adding, onAddToCart, visible }: ProductStickyBarProps) {
  return (
    <div
      className={`fixed inset-x-0 z-30 border-t border-border bg-surface/95 backdrop-blur-md transition-transform duration-300 sm:hidden ${
        visible ? 'translate-y-0' : 'translate-y-full'
      }`}
      style={{ bottom: 'var(--app-mobile-nav-height)' }}
      aria-hidden={!visible}
    >
      <div className="flex items-center gap-4 px-4 py-3">
        <div className="min-w-0 flex-1">
          <p className="text-xs text-ink-muted">Total</p>
          <p className="text-lg font-semibold text-ink">{formatCents(priceCents)}</p>
        </div>
        <button
          type="button"
          disabled={adding}
          onClick={onAddToCart}
          className="shrink-0 rounded-lg bg-ink px-6 py-3 text-sm font-semibold text-surface transition hover:bg-ink/90 disabled:opacity-60"
        >
          {adding ? 'Adicionando...' : 'Adicionar'}
        </button>
      </div>
    </div>
  );
}
