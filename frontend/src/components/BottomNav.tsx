import { Link, useLocation } from 'react-router-dom';
import { useCart } from '../context/CartContext';

const tabs = [
  { to: '/', label: 'Início', match: (p: string) => p === '/' },
  { to: '/colecao/nordestina-chic', label: 'Loja', match: (p: string) => p.startsWith('/colecao') || p.startsWith('/produto') },
  { to: '/busca', label: 'Busca', match: (p: string) => p.startsWith('/busca') },
  { to: '/pedidos', label: 'Pedidos', match: (p: string) => p.startsWith('/pedidos') },
];

export function BottomNav() {
  const location = useLocation();
  const { setDrawerOpen, itemCount } = useCart();

  return (
    <nav
      className="fixed inset-x-0 bottom-0 z-50 border-t border-white/10 bg-pitch-950/95 backdrop-blur-md pb-[env(safe-area-inset-bottom)] sm:hidden"
      aria-label="Navegação principal"
    >
      <div className="grid grid-cols-5">
        {tabs.map((tab) => {
          const active = tab.match(location.pathname);
          return (
            <Link
              key={tab.to}
              to={tab.to}
              className={`flex flex-col items-center gap-0.5 py-2.5 text-[10px] ${
                active ? 'text-gold-400' : 'text-zinc-500'
              }`}
            >
              <span className="text-lg leading-none">●</span>
              {tab.label}
            </Link>
          );
        })}
        <button
          type="button"
          onClick={() => setDrawerOpen(true)}
          className="relative flex flex-col items-center gap-0.5 py-2.5 text-[10px] text-zinc-500"
        >
          <span className="text-lg leading-none">●</span>
          Carrinho
          {itemCount > 0 && (
            <span className="absolute right-4 top-1 h-4 min-w-4 rounded-full bg-gold-500 px-1 text-[9px] font-bold text-pitch-950">
              {itemCount}
            </span>
          )}
        </button>
      </div>
    </nav>
  );
}
