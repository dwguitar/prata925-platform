import { useCallback, useEffect, useState } from 'react';

interface ProductGalleryProps {
  images: string[];
  productName: string;
}

export function ProductGallery({ images, productName }: ProductGalleryProps) {
  const [activeIndex, setActiveIndex] = useState(0);
  const [lightboxOpen, setLightboxOpen] = useState(false);

  const activeImage = images[activeIndex] ?? images[0];
  const hasMultiple = images.length > 1;

  const goNext = useCallback(() => {
    setActiveIndex((i) => (i + 1) % images.length);
  }, [images.length]);

  const goPrev = useCallback(() => {
    setActiveIndex((i) => (i - 1 + images.length) % images.length);
  }, [images.length]);

  useEffect(() => {
    if (!lightboxOpen) return;

    function onKeyDown(e: KeyboardEvent) {
      if (e.key === 'Escape') setLightboxOpen(false);
      if (e.key === 'ArrowRight' && hasMultiple) goNext();
      if (e.key === 'ArrowLeft' && hasMultiple) goPrev();
    }

    document.body.style.overflow = 'hidden';
    window.addEventListener('keydown', onKeyDown);
    return () => {
      document.body.style.overflow = '';
      window.removeEventListener('keydown', onKeyDown);
    };
  }, [lightboxOpen, hasMultiple, goNext, goPrev]);

  if (!activeImage) return null;

  return (
    <>
      <div className="space-y-3">
        <button
          type="button"
          onClick={() => setLightboxOpen(true)}
          className="group relative block w-full overflow-hidden rounded-xl border border-border bg-cream-100 shadow-sm"
          aria-label={`Ampliar imagem de ${productName}`}
        >
          <img
            src={activeImage}
            alt={productName}
            className="aspect-square w-full object-cover transition duration-300 group-hover:scale-[1.02]"
          />
          <span className="absolute bottom-3 right-3 flex items-center gap-1.5 rounded-lg border border-border bg-surface/90 px-2.5 py-1.5 text-xs font-medium text-ink-muted backdrop-blur-sm">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.75" className="h-3.5 w-3.5" aria-hidden>
              <circle cx="11" cy="11" r="6" />
              <path d="m21 21-4.5-4.5M11 8v6M8 11h6" strokeLinecap="round" />
            </svg>
            Ampliar
          </span>
        </button>

        {hasMultiple && (
          <div
            className="flex gap-2 overflow-x-auto pb-1"
            role="tablist"
            aria-label="Miniaturas do produto"
          >
            {images.map((url, index) => (
              <button
                key={`${url}-${index}`}
                type="button"
                role="tab"
                aria-selected={index === activeIndex}
                aria-label={`Imagem ${index + 1} de ${images.length}`}
                onClick={() => setActiveIndex(index)}
                className={`shrink-0 overflow-hidden rounded-lg border-2 transition ${
                  index === activeIndex
                    ? 'border-champagne'
                    : 'border-transparent opacity-70 hover:opacity-100'
                }`}
              >
                <img
                  src={url}
                  alt=""
                  className="h-16 w-16 object-cover sm:h-20 sm:w-20"
                  loading="lazy"
                />
              </button>
            ))}
          </div>
        )}
      </div>

      {lightboxOpen && (
        <div
          className="fixed inset-0 z-[60] flex items-center justify-center bg-ink/90 p-4"
          role="dialog"
          aria-modal="true"
          aria-label={`Galeria de ${productName}`}
        >
          <button
            type="button"
            onClick={() => setLightboxOpen(false)}
            className="absolute right-4 top-4 z-10 rounded-lg border border-white/20 bg-white/10 px-3 py-2 text-sm text-surface backdrop-blur-sm transition hover:bg-white/20"
            style={{ top: 'max(1rem, env(safe-area-inset-top))' }}
          >
            Fechar
          </button>

          {hasMultiple && (
            <>
              <button
                type="button"
                onClick={goPrev}
                className="absolute left-2 z-10 flex h-10 w-10 items-center justify-center rounded-full bg-white/10 text-surface backdrop-blur-sm transition hover:bg-white/20 sm:left-4"
                aria-label="Imagem anterior"
              >
                ‹
              </button>
              <button
                type="button"
                onClick={goNext}
                className="absolute right-2 z-10 flex h-10 w-10 items-center justify-center rounded-full bg-white/10 text-surface backdrop-blur-sm transition hover:bg-white/20 sm:right-4"
                aria-label="Próxima imagem"
              >
                ›
              </button>
            </>
          )}

          <button
            type="button"
            className="absolute inset-0"
            aria-label="Fechar galeria"
            onClick={() => setLightboxOpen(false)}
          />

          <img
            src={activeImage}
            alt={productName}
            className="relative z-[1] max-h-[85dvh] max-w-full object-contain"
            onClick={(e) => e.stopPropagation()}
          />

          {hasMultiple && (
            <p className="absolute bottom-4 left-0 right-0 z-10 text-center text-sm text-surface/80">
              {activeIndex + 1} / {images.length}
            </p>
          )}
        </div>
      )}
    </>
  );
}
