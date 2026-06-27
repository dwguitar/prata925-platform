import { Link } from 'react-router-dom';
import { BRAND, COLLECTIONS } from '../config/branding';

export function HomePage() {
  return (
    <div>
      <section className="relative overflow-hidden border-b border-white/10">
        <div className="absolute inset-0 bg-gradient-to-br from-pitch-800 via-pitch-950 to-pitch-950" />
        <div className="relative mx-auto max-w-6xl px-4 py-16 sm:py-24">
          <p className="text-sm font-medium uppercase tracking-widest text-gold-500">Nordeste em prata 925</p>
          <h1 className="mt-3 max-w-2xl text-4xl font-bold leading-tight text-zinc-50 sm:text-5xl">
            {BRAND.heroTitle}
          </h1>
          <p className="mt-4 max-w-xl text-lg text-zinc-400">{BRAND.heroSubtitle}</p>
          <div className="mt-8 flex flex-wrap gap-3">
            <Link
              to="/colecao/nordestina-chic"
              className="rounded-full bg-gold-500 px-6 py-3 text-sm font-semibold text-pitch-950 hover:bg-gold-400"
            >
              Ver coleções
            </Link>
            <Link
              to="/busca"
              className="rounded-full border border-white/20 px-6 py-3 text-sm font-medium text-zinc-200 hover:border-gold-500/40"
            >
              Buscar joias
            </Link>
          </div>
        </div>
      </section>

      <section className="mx-auto max-w-6xl px-4 py-12">
        <h2 className="text-2xl font-semibold text-zinc-100">Coleções</h2>
        <p className="mt-1 text-sm text-zinc-400">Três linhas que celebram a identidade nordestina.</p>
        <div className="mt-8 grid gap-6 sm:grid-cols-3">
          {COLLECTIONS.map((collection) => (
            <Link
              key={collection.slug}
              to={`/colecao/${collection.slug}`}
              className={`group relative overflow-hidden rounded-2xl border border-white/10 bg-gradient-to-br ${collection.gradient} p-6 min-h-[220px] flex flex-col justify-end`}
            >
              <div className="absolute inset-0 bg-pitch-950/20 transition group-hover:bg-pitch-950/10" />
              <div className="relative">
                <h3 className="text-xl font-semibold text-zinc-50">{collection.name}</h3>
                <p className="mt-2 text-sm text-zinc-300">{collection.description}</p>
                <span className="mt-4 inline-block text-sm font-medium text-gold-400 group-hover:underline">
                  Explorar →
                </span>
              </div>
            </Link>
          ))}
        </div>
      </section>
    </div>
  );
}
