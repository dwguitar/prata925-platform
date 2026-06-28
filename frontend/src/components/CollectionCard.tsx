import { Link } from 'react-router-dom';
import { COLLECTIONS } from '../config/branding';

type Collection = (typeof COLLECTIONS)[number];

interface CollectionCardProps {
  collection: Collection;
}

export function CollectionCard({ collection }: CollectionCardProps) {
  return (
    <Link
      to={`/colecao/${collection.slug}`}
      className="group relative flex min-h-[280px] flex-col justify-end overflow-hidden rounded-xl border border-border bg-surface shadow-sm transition hover:border-border-strong hover:shadow-md"
    >
      <img
        src={collection.image}
        alt=""
        className="absolute inset-0 h-full w-full object-cover transition duration-500 group-hover:scale-105"
        loading="lazy"
      />
      <div className="absolute inset-0 bg-gradient-to-t from-cream-50/95 via-cream-50/50 to-transparent" />
      <div className="relative p-6">
        <h3 className="font-serif text-xl font-semibold text-ink">{collection.name}</h3>
        <p className="mt-2 text-sm text-ink-muted">{collection.description}</p>
        <span className={`mt-4 inline-block text-sm font-medium ${collection.accent} group-hover:underline`}>
          Explorar →
        </span>
      </div>
    </Link>
  );
}
