import { Link, useNavigate } from 'react-router-dom';
import { BRAND } from '../config/branding';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';
import { IconCart, IconOrders } from './icons/NavIcons';

export function Header() {
  const { user, logout } = useAuth();
  const { itemCount, setDrawerOpen } = useCart();
  const navigate = useNavigate();

  return (
    <header className="sticky top-0 z-40 border-b border-border bg-surface/95 pt-[env(safe-area-inset-top)] backdrop-blur-md">
      <div className="mx-auto flex max-w-6xl items-center justify-between gap-4 px-4 py-3">
        <Link to="/" className="flex flex-col leading-tight">
          <span className="font-serif text-xl font-semibold tracking-tight text-ink">{BRAND.name}</span>
          <span className="hidden text-xs text-ink-muted sm:block">{BRAND.tagline}</span>
        </Link>

        <form
          className="hidden max-w-md flex-1 sm:block"
          onSubmit={(e) => {
            e.preventDefault();
            const fd = new FormData(e.currentTarget);
            const q = String(fd.get('q') ?? '').trim();
            if (q) navigate(`/busca?q=${encodeURIComponent(q)}`);
          }}
        >
          <input
            name="q"
            type="search"
            placeholder="Buscar joias..."
            className="w-full rounded-lg border border-border bg-cream-50 px-4 py-2 text-sm text-ink placeholder:text-ink-subtle focus:border-champagne focus:outline-none focus:ring-2 focus:ring-champagne/20"
          />
        </form>

        <div className="flex items-center gap-1 sm:gap-2">
          {user && (
            <Link
              to="/pedidos"
              className="hidden items-center gap-1.5 rounded-lg px-2.5 py-2 text-sm text-ink-muted transition hover:text-champagne sm:inline-flex"
            >
              <IconOrders className="h-4 w-4 opacity-80" />
              Pedidos
            </Link>
          )}
          <button
            type="button"
            onClick={() => setDrawerOpen(true)}
            className="relative flex items-center gap-1.5 rounded-lg border border-border px-2.5 py-2 text-sm text-ink-muted transition hover:border-champagne hover:text-ink"
            aria-label={`Abrir carrinho${itemCount > 0 ? `, ${itemCount} itens` : ''}`}
          >
            <IconCart className="h-4 w-4" />
            <span className="hidden sm:inline">Carrinho</span>
            {itemCount > 0 && (
              <span className="absolute -right-1 -top-1 flex h-5 min-w-5 items-center justify-center rounded-full bg-ink px-1 text-xs font-semibold text-surface sm:static sm:h-auto sm:min-w-0 sm:rounded-none sm:bg-transparent sm:px-0 sm:font-medium sm:text-ink">
                <span className="sm:hidden">{itemCount}</span>
                <span className="hidden sm:inline">({itemCount})</span>
              </span>
            )}
          </button>
          {user ? (
            <button
              type="button"
              onClick={() => void logout()}
              className="hidden text-sm text-ink-subtle transition hover:text-ink sm:inline"
            >
              Sair
            </button>
          ) : (
            <Link to="/login" className="text-sm font-medium text-champagne transition hover:text-champagne-hover">
              Entrar
            </Link>
          )}
        </div>
      </div>
    </header>
  );
}
