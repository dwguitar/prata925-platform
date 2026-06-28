import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../api/client';
import { formatCents } from '../config/branding';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';
import { formatZipCode } from '../utils/format';
import type { Address, PaymentInitResponse, ShippingOption } from '../types/api';

const inputClass =
  'w-full rounded-lg border border-border bg-surface px-4 py-3 text-sm text-ink placeholder:text-ink-subtle focus:border-champagne focus:outline-none focus:ring-2 focus:ring-champagne/20';

type CheckoutStep = 'address' | 'shipping' | 'payment' | 'done';

const CHECKOUT_STEPS: { id: CheckoutStep; label: string }[] = [
  { id: 'address', label: 'Endereço' },
  { id: 'shipping', label: 'Frete' },
  { id: 'payment', label: 'Pagamento' },
  { id: 'done', label: 'Confirmação' },
];

const ADDRESS_FIELDS = [
  { name: 'street' as const, label: 'Rua', placeholder: 'Ex.: Rua da Aurora', autoComplete: 'street-address' },
  { name: 'number' as const, label: 'Número', placeholder: '123', autoComplete: 'off' },
  { name: 'complement' as const, label: 'Complemento', placeholder: 'Apto, bloco (opcional)', autoComplete: 'off', optional: true },
  { name: 'neighborhood' as const, label: 'Bairro', placeholder: 'Ex.: Boa Viagem', autoComplete: 'off' },
  { name: 'city' as const, label: 'Cidade', placeholder: 'Recife', autoComplete: 'address-level2' },
  { name: 'state' as const, label: 'Estado', placeholder: 'PE', autoComplete: 'address-level1', maxLength: 2 },
  { name: 'zipCode' as const, label: 'CEP', placeholder: '50000-000', autoComplete: 'postal-code', inputMode: 'numeric' as const },
];

function CheckoutStepper({ current }: { current: CheckoutStep }) {
  const currentIndex = CHECKOUT_STEPS.findIndex((s) => s.id === current);

  return (
    <ol className="mt-6 flex gap-1" aria-label="Etapas do checkout">
      {CHECKOUT_STEPS.map((step, index) => {
        const done = index < currentIndex;
        const active = step.id === current;
        return (
          <li key={step.id} className="flex flex-1 flex-col items-center gap-1.5">
            <span
              className={`flex h-7 w-7 items-center justify-center rounded-full text-xs font-semibold ${
                active
                  ? 'bg-ink text-surface'
                  : done
                    ? 'bg-champagne-soft text-champagne'
                    : 'bg-cream-100 text-ink-subtle'
              }`}
              aria-current={active ? 'step' : undefined}
            >
              {done ? '✓' : index + 1}
            </span>
            <span className={`hidden text-center text-[10px] sm:block ${active ? 'text-ink' : 'text-ink-subtle'}`}>
              {step.label}
            </span>
          </li>
        );
      })}
    </ol>
  );
}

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
  const [step, setStep] = useState<CheckoutStep>('address');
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
        <p className="text-ink-muted">Carrinho vazio.</p>
        <Link to="/" className="mt-4 inline-block text-champagne transition hover:text-champagne-hover">
          Voltar à loja
        </Link>
      </div>
    );
  }

  if (!user) {
    return (
      <div className="mx-auto max-w-lg px-4 py-16 text-center">
        <p className="text-ink-muted">Faça login para finalizar a compra.</p>
        <Link to="/login" state={{ from: '/checkout' }} className="mt-4 inline-block text-champagne transition hover:text-champagne-hover">
          Entrar
        </Link>
      </div>
    );
  }

  function updateField(name: keyof typeof addressForm, value: string) {
    const next = name === 'zipCode' ? formatZipCode(value) : value;
    setAddressForm((prev) => ({ ...prev, [name]: next }));
  }

  async function saveAddress() {
    setLoading(true);
    setError(null);
    try {
      const addr = await api.createAddress({
        ...addressForm,
        state: addressForm.state.toUpperCase(),
      });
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
      <h1 className="font-serif text-2xl font-semibold text-ink">Finalizar compra</h1>
      <p className="mt-1 text-sm text-ink-muted">Subtotal: {formatCents(cart.subtotalCents)}</p>

      <CheckoutStepper current={step} />

      {error && <p className="mt-4 text-sm text-error">{error}</p>}

      {step === 'address' && (
        <div className="mt-6 space-y-4">
          {ADDRESS_FIELDS.map((field) => (
            <div key={field.name}>
              <label htmlFor={`address-${field.name}`} className="mb-1.5 block text-sm font-medium text-ink">
                {field.label}
                {field.optional && <span className="font-normal text-ink-subtle"> (opcional)</span>}
              </label>
              <input
                id={`address-${field.name}`}
                name={field.name}
                type="text"
                autoComplete={field.autoComplete}
                inputMode={field.inputMode}
                maxLength={field.maxLength}
                required={!field.optional}
                placeholder={field.placeholder}
                value={addressForm[field.name]}
                onChange={(e) => updateField(field.name, e.target.value)}
                className={inputClass}
              />
            </div>
          ))}
          <button
            type="button"
            disabled={loading}
            onClick={() => void saveAddress()}
            className="w-full rounded-lg bg-ink py-3 font-semibold text-surface transition hover:bg-ink/90 disabled:opacity-60"
          >
            {loading ? 'Salvando...' : 'Continuar para frete'}
          </button>
        </div>
      )}

      {step === 'shipping' && (
        <div className="mt-6 space-y-4">
          <p className="text-sm text-ink-muted">Escolha a forma de entrega:</p>
          {shippingOptions.map((opt) => (
            <label
              key={opt.code}
              className="flex cursor-pointer items-center gap-3 rounded-xl border border-border bg-surface p-4 transition hover:border-champagne"
            >
              <input
                type="radio"
                name="shipping"
                checked={shippingCode === opt.code}
                onChange={() => setShippingCode(opt.code)}
              />
              <div>
                <p className="font-medium text-ink">{opt.label}</p>
                <p className="text-sm text-ink-muted">
                  {formatCents(opt.priceCents)} · {opt.estimatedDays ?? '?'} dias úteis
                </p>
              </div>
            </label>
          ))}
          <button
            type="button"
            disabled={loading || !shippingCode}
            onClick={() => void createOrder()}
            className="w-full rounded-lg bg-ink py-3 font-semibold text-surface transition hover:bg-ink/90 disabled:opacity-60"
          >
            {loading ? 'Processando...' : 'Continuar para pagamento'}
          </button>
        </div>
      )}

      {step === 'payment' && (
        <div className="mt-6 space-y-4">
          <p className="text-sm text-ink-muted">Como deseja pagar?</p>
          <div className="flex gap-2">
            {(['PIX', 'CARD'] as const).map((m) => (
              <button
                key={m}
                type="button"
                onClick={() => setPayMethod(m)}
                className={`flex-1 rounded-lg border py-3 text-sm font-medium transition ${
                  payMethod === m
                    ? 'border-champagne bg-champagne-soft text-ink'
                    : 'border-border text-ink-muted hover:border-champagne'
                }`}
              >
                {m === 'PIX' ? 'PIX' : 'Cartão'}
              </button>
            ))}
          </div>
          <button
            type="button"
            disabled={loading}
            onClick={() => void pay()}
            className="w-full rounded-lg bg-ink py-3 font-semibold text-surface transition hover:bg-ink/90 disabled:opacity-60"
          >
            {loading ? 'Processando...' : 'Confirmar pagamento'}
          </button>
        </div>
      )}

      {step === 'done' && payment && (
        <div className="mt-6 rounded-xl border border-champagne/40 bg-champagne-soft p-6">
          <p className="font-semibold text-champagne">
            Pagamento iniciado ({payment.method === 'PIX' ? 'PIX' : 'Cartão'})
          </p>
          <p className="mt-2 text-sm text-ink-muted">Status: {payment.status}</p>
          {payment.pixCopyPaste && (
            <>
              <p className="mt-4 text-xs font-medium text-ink">Código PIX copia e cola:</p>
              <p className="mt-1 break-all rounded-lg border border-border bg-surface p-3 text-xs text-ink-muted">
                {payment.pixCopyPaste}
              </p>
            </>
          )}
          <button
            type="button"
            onClick={() => navigate(`/pedidos/${orderId}`)}
            className="mt-6 w-full rounded-lg border border-champagne py-3 text-sm text-champagne transition hover:bg-champagne-soft"
          >
            Ver pedido
          </button>
        </div>
      )}
    </div>
  );
}
