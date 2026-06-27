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
        className="absolute inset-0 bg-black/60"
        aria-label="Fechar carrinho"
        onClick={() => setDrawerOpen(false)}
      />
      <aside className="relative flex h-full w-full max-w-md flex-col bg-pitch-900 shadow-2xl">
        <div className="flex items-center justify-between border-b border-white/10 px-4 py-4">
          <h2 className="text-lg font-semibold">Carrinho</h2>
          <button type="button" onClick={() => setDrawerOpen(false)} className="text-zinc-400 hover:text-zinc-200">
            Fechar
          </button>
        </div>

        <div className="flex-1 overflow-y-auto p-4">
          {!cart?.items.length ? (
            <p className="text-sm text-zinc-400">Seu carrinho está vazio.</p>
          ) : (
            <ul className="space-y-4">
              {cart.items.map((item) => (
                <li key={item.itemId} className="flex gap-3 rounded-xl border border-white/10 p-3">
                  {item.imageUrl && (
                    <img src={item.imageUrl} alt="" className="h-16 w-16 rounded-lg object-cover" />
                  )}
                  <div className="flex-1">
                    <p className="text-sm font-medium">{item.productName}</p>
                    <p className="text-sm text-gold-400">{formatCents(item.unitPriceCents)}</p>
                    <div className="mt-2 flex items-center gap-2">
                      <button
                        type="button"
                        className="h-7 w-7 rounded border border-white/20"
                        onClick={() => void updateQty(item.itemId, item.quantity - 1)}
                      >
                        −
                      </button>
                      <span className="w-6 text-center text-sm">{item.quantity}</span>
                      <button
                        type="button"
                        className="h-7 w-7 rounded border border-white/20"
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
          <div className="border-t border-white/10 p-4">
            <div className="mb-4 flex justify-between text-sm">
              <span className="text-zinc-400">Subtotal</span>
              <span className="font-semibold text-gold-400">{formatCents(cart.subtotalCents)}</span>
            </div>
            <Link
              to="/checkout"
              onClick={() => setDrawerOpen(false)}
              className="block w-full rounded-full bg-gold-500 py-3 text-center text-sm font-semibold text-pitch-950 hover:bg-gold-400"
            >
              Finalizar compra
            </Link>
            <Link
              to="/carrinho"
              onClick={() => setDrawerOpen(false)}
              className="mt-2 block text-center text-xs text-zinc-400 hover:text-zinc-200"
            >
              Ver carrinho completo
            </Link>
          </div>
        )}
      </aside>
    </div>
  );
}
