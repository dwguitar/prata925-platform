import { Link, useLocation } from 'react-router-dom';
import { IconCart, IconHome, IconOrders, IconSearch, IconShop } from './icons/NavIcons';
import { useCart } from '../context/CartContext';

const tabs = [
  {
    to: '/',
    label: 'Início',
    match: (p: string) => p === '/',
    icon: IconHome,
  },
  {
    to: '/colecao/nordestina-chic',
    label: 'Loja',
    match: (p: string) => p.startsWith('/colecao') || p.startsWith('/produto'),
    icon: IconShop,
  },
  {
    to: '/busca',
    label: 'Busca',
    match: (p: string) => p.startsWith('/busca'),
    icon: IconSearch,
  },
  {
    to: '/pedidos',
    label: 'Pedidos',
    match: (p: string) => p.startsWith('/pedidos'),
    icon: IconOrders,
  },
];

export function BottomNav() {
  const location = useLocation();
  const { setDrawerOpen, itemCount } = useCart();

  return (
    <nav
      className="fixed inset-x-0 bottom-0 z-50 border-t border-border bg-surface/95 pb-[env(safe-area-inset-bottom)] backdrop-blur-md sm:hidden"
      aria-label="Navegação principal"
    >
      <div className="grid grid-cols-5">
        {tabs.map((tab) => {
          const active = tab.match(location.pathname);
          const Icon = tab.icon;
          return (
            <Link
              key={tab.to}
              to={tab.to}
              aria-current={active ? 'page' : undefined}
              className={`flex flex-col items-center gap-1 py-2.5 text-[10px] font-medium transition ${
                active ? 'text-champagne' : 'text-ink-subtle'
              }`}
            >
              <Icon className="h-5 w-5" />
              {tab.label}
            </Link>
          );
        })}
        <button
          type="button"
          onClick={() => setDrawerOpen(true)}
          className="relative flex flex-col items-center gap-1 py-2.5 text-[10px] font-medium text-ink-subtle transition hover:text-ink"
          aria-label={`Carrinho${itemCount > 0 ? `, ${itemCount} itens` : ''}`}
        >
          <IconCart className="h-5 w-5" />
          Carrinho
          {itemCount > 0 && (
            <span className="absolute right-4 top-1.5 flex h-4 min-w-4 items-center justify-center rounded-full bg-ink px-1 text-[9px] font-bold text-surface">
              {itemCount}
            </span>
          )}
        </button>
      </div>
    </nav>
  );
}
