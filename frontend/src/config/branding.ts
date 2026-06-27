export const BRAND = {
  name: 'Prata 925',
  tagline: 'Joias em prata 925 do Nordeste',
  heroTitle: 'Entrega expressa Recife',
  heroSubtitle: 'Peças autênticas com certificação 925 — do mar ao sertão.',
} as const;

export const COLLECTIONS = [
  {
    slug: 'nordestina-chic',
    name: 'Nordestina Chic',
    description: 'Elegância contemporânea com referências regionais.',
    gradient: 'from-emerald-900/80 to-pitch-900',
  },
  {
    slug: 'mar-conexao',
    name: 'Mar & Conexão',
    description: 'Inspirado no litoral e nas marés do Nordeste.',
    gradient: 'from-teal-900/80 to-pitch-900',
  },
  {
    slug: 'fe-tradicao',
    name: 'Fé & Tradição',
    description: 'Peças clássicas com simbolismo e artesanato local.',
    gradient: 'from-amber-900/40 to-pitch-900',
  },
] as const;

export function formatCents(cents: number): string {
  return (cents / 100).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

export function formatDate(iso: string): string {
  return new Date(iso).toLocaleString('pt-BR', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}
