import { Link } from 'react-router-dom';
import { api } from '../api/client';
import { formatCents } from '../config/branding';
import { useCart } from '../context/CartContext';

export function CartDrawer() {
  const { cart, drawerOpen, setDrawerOpen, refresh } = useCart();

  if (!drawerOpen) return null;

  async function updateQty(itemId: string, quantity: number) {
    if (quantity <= 0) {
      await api.removeCartItem(itemId);
    } else {
      await api.updateCartItem(itemId, { quantity });
    }
    await refresh();
  }

  return (
    <div className="fixed inset-0 z-50 flex justify-end">
      <button
        type="button"
        className="absolute inset-0 bg-ink/30"
        aria-label="Fechar carrinho"
        onClick={() => setDrawerOpen(false)}
      />
      <aside className="relative flex h-full w-full max-w-md flex-col bg-elevated shadow-xl">
        <div className="flex items-center justify-between border-b border-border px-4 py-4">
          <h2 className="font-serif text-lg font-semibold text-ink">Carrinho</h2>
          <button
            type="button"
            onClick={() => setDrawerOpen(false)}
            className="text-sm text-ink-muted transition hover:text-ink"
          >
            Fechar
          </button>
        </div>

        <div className="flex-1 overflow-y-auto p-4">
          {!cart?.items.length ? (
            <p className="text-sm text-ink-muted">Seu carrinho está vazio.</p>
          ) : (
            <ul className="space-y-4">
              {cart.items.map((item) => (
                <li key={item.itemId} className="flex gap-3 rounded-xl border border-border bg-surface p-3">
                  {item.imageUrl && (
                    <img src={item.imageUrl} alt="" className="h-16 w-16 rounded-lg bg-cream-100 object-cover" />
                  )}
                  <div className="flex-1">
                    <p className="text-sm font-medium text-ink">{item.productName}</p>
                    <p className="text-sm font-semibold text-ink">{formatCents(item.unitPriceCents)}</p>
                    <div className="mt-2 flex items-center gap-2">
                      <button
                        type="button"
                        className="flex h-7 w-7 items-center justify-center rounded border border-border text-ink-muted transition hover:border-champagne hover:text-ink"
                        onClick={() => void updateQty(item.itemId, item.quantity - 1)}
                      >
                        −
                      </button>
                      <span className="w-6 text-center text-sm text-ink">{item.quantity}</span>
                      <button
                        type="button"
                        className="flex h-7 w-7 items-center justify-center rounded border border-border text-ink-muted transition hover:border-champagne hover:text-ink"
                        onClick={() => void updateQty(item.itemId, item.quantity + 1)}
                      >
                        +
                      </button>
                    </div>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </div>

        {cart && cart.items.length > 0 && (
          <div className="border-t border-border p-4">
            <div className="mb-4 flex justify-between text-sm">
              <span className="text-ink-muted">Subtotal</span>
              <span className="font-semibold text-ink">{formatCents(cart.subtotalCents)}</span>
            </div>
            <Link
              to="/checkout"
              onClick={() => setDrawerOpen(false)}
              className="block w-full rounded-lg bg-ink py-3 text-center text-sm font-semibold text-surface transition hover:bg-ink/90"
            >
              Finalizar compra
            </Link>
            <Link
              to="/carrinho"
              onClick={() => setDrawerOpen(false)}
              className="mt-2 block text-center text-xs text-ink-muted transition hover:text-champagne"
            >
              Ver carrinho completo
            </Link>
          </div>
        )}
      </aside>
    </div>
  );
}
