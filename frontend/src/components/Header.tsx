import { Link, useNavigate } from 'react-router-dom';
import { BRAND } from '../config/branding';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';

export function Header() {
  const { user, logout } = useAuth();
  const { itemCount, setDrawerOpen } = useCart();
  const navigate = useNavigate();

  return (
    <header className="sticky top-0 z-40 border-b border-white/10 bg-pitch-950/95 backdrop-blur-md pt-[env(safe-area-inset-top)]">
      <div className="mx-auto flex max-w-6xl items-center justify-between gap-4 px-4 py-3">
        <Link to="/" className="flex flex-col leading-tight">
          <span className="text-lg font-bold tracking-tight text-gold-400">{BRAND.name}</span>
          <span className="hidden text-xs text-zinc-400 sm:block">{BRAND.tagline}</span>
        </Link>

        <form
          className="hidden flex-1 max-w-md sm:block"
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
            className="w-full rounded-full border border-white/10 bg-pitch-900 px-4 py-2 text-sm text-zinc-100 placeholder:text-zinc-500 focus:border-gold-500/50 focus:outline-none"
          />
        </form>

        <div className="flex items-center gap-2 sm:gap-3">
          <button
            type="button"
            onClick={() => setDrawerOpen(true)}
            className="relative rounded-full border border-white/10 px-3 py-2 text-sm hover:border-gold-500/40"
            aria-label="Abrir carrinho"
          >
            Carrinho
            {itemCount > 0 && (
              <span className="absolute -right-1 -top-1 flex h-5 min-w-5 items-center justify-center rounded-full bg-gold-500 px-1 text-xs font-semibold text-pitch-950">
                {itemCount}
              </span>
            )}
          </button>
          {user ? (
            <>
              <Link to="/pedidos" className="hidden text-sm text-zinc-300 hover:text-gold-400 sm:inline">
                Pedidos
              </Link>
              <button
                type="button"
                onClick={() => void logout()}
                className="hidden text-sm text-zinc-400 hover:text-zinc-200 sm:inline"
              >
                Sair
              </button>
            </>
          ) : (
            <Link to="/login" className="text-sm font-medium text-gold-400 hover:text-gold-300">
              Entrar
            </Link>
          )}
        </div>
      </div>
    </header>
  );
}
