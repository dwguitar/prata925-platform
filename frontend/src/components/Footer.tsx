import { Link } from 'react-router-dom';
import { BRAND, COLLECTIONS } from '../config/branding';

export function Footer() {
  return (
    <footer className="mt-auto border-t border-border bg-surface pb-[calc(var(--app-mobile-nav-height)+1rem)] pt-10 sm:pb-10">
      <div className="mx-auto grid max-w-6xl gap-8 px-4 sm:grid-cols-3">
        <div>
          <p className="font-serif text-lg font-semibold text-ink">{BRAND.name}</p>
          <p className="mt-2 text-sm text-ink-muted">{BRAND.tagline}</p>
          <p className="mt-4 text-xs text-ink-subtle">Entrega expressa em Recife e região metropolitana.</p>
        </div>
        <div>
          <p className="text-sm font-semibold text-ink">Coleções</p>
          <ul className="mt-3 space-y-2">
            {COLLECTIONS.map((c) => (
              <li key={c.slug}>
                <Link to={`/colecao/${c.slug}`} className="text-sm text-ink-muted transition hover:text-champagne">
                  {c.name}
                </Link>
              </li>
            ))}
          </ul>
        </div>
        <div>
          <p className="text-sm font-semibold text-ink">Conta</p>
          <ul className="mt-3 space-y-2 text-sm text-ink-muted">
            <li><Link to="/login" className="transition hover:text-champagne">Entrar</Link></li>
            <li><Link to="/cadastro" className="transition hover:text-champagne">Criar conta</Link></li>
            <li><Link to="/pedidos" className="transition hover:text-champagne">Meus pedidos</Link></li>
          </ul>
        </div>
      </div>
      <p className="mx-auto mt-10 max-w-6xl px-4 text-center text-xs text-ink-subtle">
        © {new Date().getFullYear()} {BRAND.name}. Prata 925 certificada.
      </p>
    </footer>
  );
}
