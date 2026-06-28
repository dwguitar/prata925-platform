import { TRUST_ITEMS } from '../config/branding';

function TrustIcon({ type }: { type: (typeof TRUST_ITEMS)[number]['icon'] }) {
  const className = 'h-5 w-5 shrink-0 text-champagne opacity-80';

  if (type === 'certificate') {
    return (
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.75" className={className} aria-hidden>
        <path d="M8 4h8v16l-4-2-4 2V4Z" strokeLinejoin="round" />
        <path d="M10 8h4M10 12h4" strokeLinecap="round" />
      </svg>
    );
  }

  if (type === 'truck') {
    return (
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.75" className={className} aria-hidden>
        <path d="M3 7h11v9H3V7Z" strokeLinejoin="round" />
        <path d="M14 10h4l3 3v3h-7v-6Z" strokeLinejoin="round" />
        <circle cx="7" cy="18" r="2" />
        <circle cx="18" cy="18" r="2" />
      </svg>
    );
  }

  return (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.75" className={className} aria-hidden>
      <path d="M12 3 4 7v6c0 5 3.5 7.5 8 9 4.5-1.5 8-4 8-9V7l-8-4Z" strokeLinejoin="round" />
      <path d="m9 12 2 2 4-4" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

export function TrustBar() {
  return (
    <section className="border-b border-border bg-surface" aria-label="Garantias da loja">
      <div className="mx-auto grid max-w-6xl gap-4 px-4 py-5 sm:grid-cols-3 sm:gap-6">
        {TRUST_ITEMS.map((item) => (
          <div key={item.label} className="flex items-center justify-center gap-3 sm:justify-start">
            <TrustIcon type={item.icon} />
            <span className="text-sm text-ink-muted">{item.label}</span>
          </div>
        ))}
      </div>
    </section>
  );
}
