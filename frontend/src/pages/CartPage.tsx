import { Link } from 'react-router-dom';
import { api } from '../api/client';
import { formatCents } from '../config/branding';
import { useCart } from '../context/CartContext';

export function CartPage() {
  const { cart, refresh } = useCart();

  async function updateQty(itemId: string, quantity: number) {
    if (quantity <= 0) {
      await api.removeCartItem(itemId);
    } else {
      await api.updateCartItem(itemId, { quantity });
    }
    await refresh();
  }

  if (!cart?.items.length) {
    return (
      <div className="mx-auto max-w-2xl px-4 py-16 text-center">
        <h1 className="font-serif text-2xl font-semibold text-ink">Carrinho</h1>
        <p className="mt-4 text-ink-muted">Seu carrinho está vazio.</p>
        <Link to="/" className="mt-6 inline-block text-champagne transition hover:text-champagne-hover">
          Continuar comprando
        </Link>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-2xl px-4 py-8">
      <h1 className="font-serif text-2xl font-semibold text-ink">Carrinho</h1>
      <ul className="mt-6 space-y-4">
        {cart.items.map((item) => (
          <li key={item.itemId} className="flex gap-4 rounded-xl border border-border bg-surface p-4 shadow-sm">
            {item.imageUrl && (
              <img src={item.imageUrl} alt="" className="h-20 w-20 rounded-lg bg-cream-100 object-cover" />
            )}
            <div className="flex-1">
              <p className="font-medium text-ink">{item.productName}</p>
              <p className="text-sm font-semibold text-ink">{formatCents(item.unitPriceCents)}</p>
              <div className="mt-3 flex items-center gap-3">
                <button
                  type="button"
                  className="flex h-8 w-8 items-center justify-center rounded border border-border text-ink-muted transition hover:border-champagne"
                  onClick={() => void updateQty(item.itemId, item.quantity - 1)}
                >
                  −
                </button>
                <span className="text-ink">{item.quantity}</span>
                <button
                  type="button"
                  className="flex h-8 w-8 items-center justify-center rounded border border-border text-ink-muted transition hover:border-champagne"
                  onClick={() => void updateQty(item.itemId, item.quantity + 1)}
                >
                  +
                </button>
                <button
                  type="button"
                  className="ml-auto text-xs text-ink-subtle transition hover:text-error"
                  onClick={() => void updateQty(item.itemId, 0)}
                >
                  Remover
                </button>
              </div>
            </div>
          </li>
        ))}
      </ul>
      <div className="mt-6 flex items-center justify-between border-t border-border pt-6">
        <span className="text-ink-muted">Subtotal</span>
        <span className="text-xl font-semibold text-ink">{formatCents(cart.subtotalCents)}</span>
      </div>
      <Link
        to="/checkout"
        className="mt-6 block w-full rounded-lg bg-ink py-3 text-center font-semibold text-surface transition hover:bg-ink/90"
      >
        Ir para checkout
      </Link>
    </div>
  );
}
