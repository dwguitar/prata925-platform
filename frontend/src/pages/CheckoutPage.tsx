import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../api/client';
import { formatCents } from '../config/branding';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';
import type { Address, PaymentInitResponse, ShippingOption } from '../types/api';

export function CheckoutPage() {
  const { user } = useAuth();
  const { cart, refresh } = useCart();
  const navigate = useNavigate();

  const [addressForm, setAddressForm] = useState({
    label: 'Casa',
    street: '',
    number: '',
    complement: '',
    neighborhood: '',
    city: 'Recife',
    state: 'PE',
    zipCode: '',
  });
  const [savedAddress, setSavedAddress] = useState<Address | null>(null);
  const [shippingOptions, setShippingOptions] = useState<ShippingOption[]>([]);
  const [shippingCode, setShippingCode] = useState('');
  const [step, setStep] = useState<'address' | 'shipping' | 'payment' | 'done'>('address');
  const [orderId, setOrderId] = useState<string | null>(null);
  const [payment, setPayment] = useState<PaymentInitResponse | null>(null);
  const [payMethod, setPayMethod] = useState<'PIX' | 'CARD'>('PIX');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (user) {
      api.listAddresses().then((addrs) => {
        if (addrs[0]) setSavedAddress(addrs[0]);
      }).catch(() => undefined);
    }
  }, [user]);

  if (!cart?.items.length) {
    return (
      <div className="mx-auto max-w-lg px-4 py-16 text-center">
        <p className="text-zinc-400">Carrinho vazio.</p>
        <Link to="/" className="mt-4 inline-block text-gold-400">Voltar à loja</Link>
      </div>
    );
  }

  if (!user) {
    return (
      <div className="mx-auto max-w-lg px-4 py-16 text-center">
        <p className="text-zinc-300">Faça login para finalizar a compra.</p>
        <Link to="/login" state={{ from: '/checkout' }} className="mt-4 inline-block text-gold-400">
          Entrar
        </Link>
      </div>
    );
  }

  async function saveAddress() {
    setLoading(true);
    setError(null);
    try {
      const addr = await api.createAddress(addressForm);
      setSavedAddress(addr);
      const quote = await api.quoteShipping(addr.zipCode, cart!.cartId);
      setShippingOptions(quote.options);
      setShippingCode(quote.options[0]?.code ?? '');
      setStep('shipping');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao salvar endereço');
    } finally {
      setLoading(false);
    }
  }

  async function createOrder() {
    if (!savedAddress || !shippingCode) return;
    setLoading(true);
    setError(null);
    try {
      const order = await api.createOrder(
        { cartId: cart!.cartId, addressId: savedAddress.id, shippingCode },
        crypto.randomUUID(),
      );
      setOrderId(order.orderId);
      setStep('payment');
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao criar pedido');
    } finally {
      setLoading(false);
    }
  }

  async function pay() {
    if (!orderId) return;
    setLoading(true);
    setError(null);
    try {
      const res = await api.initiatePayment(orderId, {
        method: payMethod,
        cardToken: payMethod === 'CARD' ? 'mock-card-token' : undefined,
      });
      setPayment(res);
      setStep('done');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro no pagamento');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="mx-auto max-w-lg px-4 py-8">
      <h1 className="text-2xl font-bold">Checkout</h1>
      <p className="mt-1 text-sm text-zinc-400">Subtotal: {formatCents(cart.subtotalCents)}</p>

      {error && <p className="mt-4 text-sm text-red-400">{error}</p>}

      {step === 'address' && (
        <div className="mt-6 space-y-3">
          {(['street', 'number', 'complement', 'neighborhood', 'city', 'state', 'zipCode'] as const).map((field) => (
            <input
              key={field}
              placeholder={field}
              value={addressForm[field]}
              onChange={(e) => setAddressForm({ ...addressForm, [field]: e.target.value })}
              className="w-full rounded-xl border border-white/10 bg-pitch-900 px-4 py-3 text-sm"
            />
          ))}
          <button
            type="button"
            disabled={loading}
            onClick={() => void saveAddress()}
            className="w-full rounded-full bg-gold-500 py-3 font-semibold text-pitch-950 disabled:opacity-60"
          >
            Continuar para frete
          </button>
        </div>
      )}

      {step === 'shipping' && (
        <div className="mt-6 space-y-4">
          {shippingOptions.map((opt) => (
            <label key={opt.code} className="flex cursor-pointer items-center gap-3 rounded-xl border border-white/10 p-4">
              <input
                type="radio"
                name="shipping"
                checked={shippingCode === opt.code}
                onChange={() => setShippingCode(opt.code)}
              />
              <div>
                <p className="font-medium">{opt.label}</p>
                <p className="text-sm text-zinc-400">
                  {formatCents(opt.priceCents)} · {opt.estimatedDays ?? '?'} dias
                </p>
              </div>
            </label>
          ))}
          <button
            type="button"
            disabled={loading || !shippingCode}
            onClick={() => void createOrder()}
            className="w-full rounded-full bg-gold-500 py-3 font-semibold text-pitch-950 disabled:opacity-60"
          >
            Criar pedido
          </button>
        </div>
      )}

      {step === 'payment' && (
        <div className="mt-6 space-y-4">
          <div className="flex gap-2">
            {(['PIX', 'CARD'] as const).map((m) => (
              <button
                key={m}
                type="button"
                onClick={() => setPayMethod(m)}
                className={`flex-1 rounded-xl border py-3 text-sm font-medium ${
                  payMethod === m ? 'border-gold-500 bg-gold-500/10 text-gold-400' : 'border-white/20'
                }`}
              >
                {m === 'PIX' ? 'PIX' : 'Cartão (mock)'}
              </button>
            ))}
          </div>
          <button
            type="button"
            disabled={loading}
            onClick={() => void pay()}
            className="w-full rounded-full bg-gold-500 py-3 font-semibold text-pitch-950 disabled:opacity-60"
          >
            Pagar
          </button>
        </div>
      )}

      {step === 'done' && payment && (
        <div className="mt-6 rounded-xl border border-gold-500/30 bg-gold-500/5 p-6">
          <p className="font-semibold text-gold-400">Pagamento iniciado ({payment.method})</p>
          <p className="mt-2 text-sm text-zinc-300">Status: {payment.status}</p>
          {payment.pixCopyPaste && (
            <p className="mt-4 break-all rounded-lg bg-pitch-900 p-3 text-xs text-zinc-400">
              {payment.pixCopyPaste}
            </p>
          )}
          <button
            type="button"
            onClick={() => navigate(`/pedidos/${orderId}`)}
            className="mt-6 w-full rounded-full border border-gold-500/40 py-3 text-sm text-gold-400"
          >
            Ver pedido
          </button>
        </div>
      )}
    </div>
  );
}
