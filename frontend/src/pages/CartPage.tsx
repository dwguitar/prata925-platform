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
        <h1 className="text-2xl font-bold">Carrinho</h1>
        <p className="mt-4 text-zinc-400">Seu carrinho está vazio.</p>
        <Link to="/" className="mt-6 inline-block text-gold-400 hover:underline">
          Continuar comprando
        </Link>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-2xl px-4 py-8">
      <h1 className="text-2xl font-bold">Carrinho</h1>
      <ul className="mt-6 space-y-4">
        {cart.items.map((item) => (
          <li key={item.itemId} className="flex gap-4 rounded-xl border border-white/10 p-4">
            {item.imageUrl && (
              <img src={item.imageUrl} alt="" className="h-20 w-20 rounded-lg object-cover" />
            )}
            <div className="flex-1">
              <p className="font-medium">{item.productName}</p>
              <p className="text-sm text-gold-400">{formatCents(item.unitPriceCents)}</p>
              <div className="mt-3 flex items-center gap-3">
                <button
                  type="button"
                  className="h-8 w-8 rounded border border-white/20"
                  onClick={() => void updateQty(item.itemId, item.quantity - 1)}
                >
                  −
                </button>
                <span>{item.quantity}</span>
                <button
                  type="button"
                  className="h-8 w-8 rounded border border-white/20"
                  onClick={() => void updateQty(item.itemId, item.quantity + 1)}
                >
                  +
                </button>
                <button
                  type="button"
                  className="ml-auto text-xs text-zinc-500 hover:text-red-400"
                  onClick={() => void updateQty(item.itemId, 0)}
                >
                  Remover
                </button>
              </div>
            </div>
          </li>
        ))}
      </ul>
      <div className="mt-6 flex items-center justify-between border-t border-white/10 pt-6">
        <span className="text-zinc-400">Subtotal</span>
        <span className="text-xl font-semibold text-gold-400">{formatCents(cart.subtotalCents)}</span>
      </div>
      <Link
        to="/checkout"
        className="mt-6 block w-full rounded-full bg-gold-500 py-3 text-center font-semibold text-pitch-950 hover:bg-gold-400"
      >
        Ir para checkout
      </Link>
    </div>
  );
}
