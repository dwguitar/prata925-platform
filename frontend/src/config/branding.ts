export const BRAND = {
  name: 'Prata 925',
  tagline: 'Joias em prata 925 do Nordeste',
  heroTitle: 'Entrega expressa Recife',
  heroSubtitle: 'Peças autênticas com certificação 925 — do mar ao sertão.',
  heroImage: '/images/hero-editorial.svg',
} as const;

export const TRUST_ITEMS = [
  {
    label: 'Prata 925 certificada',
    icon: 'certificate',
  },
  {
    label: 'Entrega expressa Recife',
    icon: 'truck',
  },
  {
    label: 'Pagamento seguro via PIX',
    icon: 'shield',
  },
] as const;

export const COLLECTIONS = [
  {
    slug: 'nordestina-chic',
    name: 'Nordestina Chic',
    description: 'Elegância contemporânea com referências regionais.',
    gradient: 'from-palm/25 via-champagne-soft to-cream-100',
    accent: 'text-palm',
    image: '/images/collection-nordestina-chic.svg',
  },
  {
    slug: 'mar-conexao',
    name: 'Mar & Conexão',
    description: 'Inspirado no litoral e nas marés do Nordeste.',
    gradient: 'from-ocean/25 via-champagne-soft to-cream-100',
    accent: 'text-ocean',
    image: '/images/collection-mar-conexao.svg',
  },
  {
    slug: 'fe-tradicao',
    name: 'Fé & Tradição',
    description: 'Peças clássicas com simbolismo e artesanato local.',
    gradient: 'from-terracotta/25 via-champagne-soft to-cream-100',
    accent: 'text-terracotta',
    image: '/images/collection-fe-tradicao.svg',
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
