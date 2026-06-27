import { Link } from 'react-router-dom';
import { BRAND, COLLECTIONS } from '../config/branding';

export function Footer() {
  return (
    <footer className="mt-auto border-t border-white/10 bg-pitch-900/50 pb-[calc(var(--app-mobile-nav-height)+1rem)] pt-10 sm:pb-10">
      <div className="mx-auto grid max-w-6xl gap-8 px-4 sm:grid-cols-3">
        <div>
          <p className="text-lg font-semibold text-gold-400">{BRAND.name}</p>
          <p className="mt-2 text-sm text-zinc-400">{BRAND.tagline}</p>
          <p className="mt-4 text-xs text-zinc-500">Entrega expressa em Recife e região metropolitana.</p>
        </div>
        <div>
          <p className="text-sm font-semibold text-zinc-200">Coleções</p>
          <ul className="mt-3 space-y-2">
            {COLLECTIONS.map((c) => (
              <li key={c.slug}>
                <Link to={`/colecao/${c.slug}`} className="text-sm text-zinc-400 hover:text-gold-400">
                  {c.name}
                </Link>
              </li>
            ))}
          </ul>
        </div>
        <div>
          <p className="text-sm font-semibold text-zinc-200">Conta</p>
          <ul className="mt-3 space-y-2 text-sm text-zinc-400">
            <li><Link to="/login" className="hover:text-gold-400">Entrar</Link></li>
            <li><Link to="/cadastro" className="hover:text-gold-400">Criar conta</Link></li>
            <li><Link to="/pedidos" className="hover:text-gold-400">Meus pedidos</Link></li>
          </ul>
        </div>
      </div>
      <p className="mx-auto mt-10 max-w-6xl px-4 text-center text-xs text-zinc-600">
        © {new Date().getFullYear()} {BRAND.name}. Prata 925 certificada.
      </p>
    </footer>
  );
}
