import React, { useEffect, useState } from 'react';
import { X, Minus, Plus, FileText, Sparkles } from 'lucide-react';
import { Product } from '../types';
import { cleanDishDescription, formatRupiah } from '../utils/format';
import { isDrinkProduct } from '../hooks/useOrderFlow';
import { PerforationDivider, Plate } from './brand/AromaBrand';

interface ProductDetailModalProps {
  product: Product | null;
  pairingSuggestions: Product[];
  getCartQty: (productId: string) => number;
  onClose: () => void;
  onAddToCart: (product: Product, quantity: number, notes: string) => void;
  initialQuantity?: number;
  initialNotes?: string;
}

const FOOD_PREF_GROUPS = [
  {
    label: 'Sambal & Kremes',
    chips: ['Sambal dipisah', 'Ekstra sambal', 'Tanpa sambal', 'Kremes banyak'],
  },
  {
    label: 'Potongan & Masak',
    chips: ['Bagian paha', 'Bagian dada', 'Goreng agak kering'],
  },
];

const DRINK_PREF_GROUPS = [
  {
    label: 'Es & Manis',
    chips: ['Es sedikit', 'Tanpa es', 'Gula sedikit', 'Tawar', 'Hangat'],
  },
];

export const ProductDetailModal: React.FC<ProductDetailModalProps> = ({
  product,
  pairingSuggestions,
  getCartQty,
  onClose,
  onAddToCart,
  initialQuantity = 1,
  initialNotes = '',
}) => {
  const [quantity, setQuantity] = useState(initialQuantity);
  const [notes, setNotes] = useState(initialNotes);

  useEffect(() => {
    if (product) {
      setQuantity(initialQuantity);
      setNotes(initialNotes);
    }
  }, [product?.id, initialQuantity, initialNotes]);

  useEffect(() => {
    if (!product) return;
    const prevBodyOverflow = document.body.style.overflow;
    const prevHtmlOverflow = document.documentElement.style.overflow;
    document.body.style.overflow = 'hidden';
    document.documentElement.style.overflow = 'hidden';
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => {
      document.body.style.overflow = prevBodyOverflow;
      document.documentElement.style.overflow = prevHtmlOverflow;
      window.removeEventListener('keydown', handleKeyDown);
    };
  }, [product, onClose]);

  if (!product) return null;

  const description = cleanDishDescription(product.description);
  const isDrink = isDrinkProduct(product);
  const prefGroups = isDrink ? DRINK_PREF_GROUPS : FOOD_PREF_GROUPS;

  const toggleQuickNote = (chip: string) => {
    const parts = notes
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean);
    const exists = parts.some((p) => p.toLowerCase() === chip.toLowerCase());
    if (exists) {
      setNotes(parts.filter((p) => p.toLowerCase() !== chip.toLowerCase()).join(', '));
    } else {
      setNotes([...parts, chip].join(', '));
    }
  };

  const hasQuickNote = (chip: string) =>
    notes
      .split(',')
      .map((s) => s.trim().toLowerCase())
      .includes(chip.toLowerCase());

  const handleAdd = () => {
    onAddToCart(product, quantity, notes.trim());
    onClose();
  };

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="product-detail-title"
      onClick={onClose}
      className="fixed inset-0 z-50 bg-arang-900/55 backdrop-blur-[2px] flex items-end sm:items-center justify-center p-0 sm:p-4 animate-desis-fade"
    >
      <div
        onClick={(e) => e.stopPropagation()}
        className="bg-nasi-50 w-full sm:max-w-lg rounded-t-[24px] sm:rounded-[22px] border border-nasi-200 overflow-hidden max-h-[90vh] flex flex-col shadow-dock animate-desis-sheet sm:animate-desis-dialog"
      >
        {/* Clean Bright Header with Tampah Plate */}
        <div className="relative px-5 sm:px-6 pt-5 pb-4 bg-nasi-100/70 border-b border-nasi-200 shrink-0">
          <button
            type="button"
            onClick={onClose}
            aria-label="Tutup detail menu"
            className="press-tactile absolute top-4 right-4 w-9 h-9 rounded-full bg-nasi-50 hover:bg-nasi-200 border border-nasi-200 text-arang-900 flex items-center justify-center transition-colors"
          >
            <X className="w-4 h-4" />
          </button>

          <div className="flex items-center gap-4 sm:gap-5 pr-10">
            <Plate
              image={product.image}
              alt={product.name}
              available={product.isAvailable}
              priority
              sizeClass="w-[88px] h-[88px] sm:w-[104px] sm:h-[104px]"
              ringClass="ring-[4px] ring-nasi-50 border border-nasi-300 shadow-plate"
            />
            <div className="min-w-0 space-y-1">
              {product.category?.name && (
                <span className="inline-block font-mono text-[10px] font-bold uppercase tracking-[0.15em] text-kremes-700">
                  {product.category.name}
                </span>
              )}
              <h2
                id="product-detail-title"
                className="font-display text-[22px] sm:text-[24px] leading-[1.15] text-arang-900"
              >
                {product.name}
              </h2>
              <p className="font-mono text-base font-bold text-sambal-600 tabular-nums">
                {formatRupiah(product.price)}
              </p>
            </div>
          </div>

          {description && (
            <p className="text-xs sm:text-[13px] text-arang-500 leading-relaxed mt-3">
              {description}
            </p>
          )}
        </div>

        {/* Scrollable Customization & Pairings Body */}
        <div className="px-5 sm:px-6 py-4 overflow-y-auto space-y-5 flex-1">
          {/* Interactive Kitchen Preference Builder */}
          <div className="space-y-3">
            <div className="flex items-center justify-between">
              <label
                htmlFor="product-notes"
                className="text-xs font-bold text-arang-900 flex items-center gap-1.5"
              >
                <FileText className="w-3.5 h-3.5 text-sambal-600" />
                <span>Racik catatan dapur</span>
              </label>
              <span className="font-mono text-[10px] uppercase tracking-wider text-arang-400">
                Opsional
              </span>
            </div>

            {prefGroups.map((group) => (
              <div key={group.label} className="space-y-1.5">
                <p className="font-mono text-[10px] font-semibold uppercase tracking-[0.12em] text-arang-500">
                  {group.label}
                </p>
                <div className="flex flex-wrap gap-1.5">
                  {group.chips.map((chip) => {
                    const selected = hasQuickNote(chip);
                    return (
                      <button
                        key={chip}
                        type="button"
                        onClick={() => toggleQuickNote(chip)}
                        aria-pressed={selected}
                        className={`press-tactile px-3 py-1.5 rounded-full text-xs font-semibold border transition-colors ${
                          selected
                            ? 'bg-sambal-600 text-nasi-50 border-sambal-600'
                            : 'bg-nasi-100/80 text-arang-700 border-nasi-200 hover:border-nasi-300'
                        }`}
                      >
                        {chip}
                      </button>
                    );
                  })}
                </div>
              </div>
            ))}

            <input
              id="product-notes"
              type="text"
              placeholder="Atau tulis permintaan khusus ke dapur..."
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
              className="w-full px-3.5 py-2.5 rounded-xl border border-nasi-300 bg-nasi-100/60 text-sm text-arang-900 placeholder:text-arang-500 focus:outline-none focus:bg-white focus:border-arang-900 transition-colors"
            />
          </div>

          {/* Smart Real-Menu Pairing Suggestions */}
          {pairingSuggestions.length > 0 && (
            <>
              <PerforationDivider notchBgClass="bg-nasi-50" />
              <div className="space-y-2.5">
                <div className="flex items-center gap-1.5">
                  <Sparkles className="w-3.5 h-3.5 text-kremes-600" />
                  <span className="font-mono text-[10px] font-bold uppercase tracking-[0.14em] text-arang-700">
                    Cocok ditemani
                  </span>
                </div>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                  {pairingSuggestions.map((pair) => {
                    const qty = getCartQty(pair.id);
                    return (
                      <div
                        key={pair.id}
                        className="p-2.5 rounded-xl bg-nasi-100/75 border border-nasi-200 flex items-center gap-2.5"
                      >
                        <Plate
                          image={pair.image}
                          alt={pair.name}
                          sizeClass="w-10 h-10"
                          ringClass="ring-2 ring-nasi-50 border border-nasi-300"
                        />
                        <div className="flex-1 min-w-0">
                          <p className="text-xs font-bold text-arang-900 truncate">{pair.name}</p>
                          <p className="font-mono text-[11px] font-bold text-kremes-700 tabular-nums">
                            {formatRupiah(pair.price)}
                          </p>
                        </div>
                        <button
                          type="button"
                          onClick={() => onAddToCart(pair, 1, '')}
                          aria-label={`Tambah pasangan ${pair.name}`}
                          className={`press-tactile h-8 px-2.5 rounded-full font-mono text-[11px] font-bold inline-flex items-center gap-1 shrink-0 transition-colors ${
                            qty > 0
                              ? 'bg-arang-900 text-kremes-400'
                              : 'bg-nasi-50 hover:bg-sambal-600 hover:text-nasi-50 border border-nasi-300 text-arang-900'
                          }`}
                        >
                          <Plus className="w-3 h-3" />
                          <span>{qty > 0 ? qty : 'Tambah'}</span>
                        </button>
                      </div>
                    );
                  })}
                </div>
              </div>
            </>
          )}
        </div>

        {/* Sticky Bottom Quantity & Add Action */}
        <div className="p-4 sm:p-5 border-t border-nasi-200 bg-nasi-50 flex items-center gap-3 shrink-0">
          <div className="inline-flex items-center gap-1.5 bg-nasi-100 p-1 rounded-full border border-nasi-200 shrink-0">
            <button
              type="button"
              onClick={() => setQuantity((q) => Math.max(1, q - 1))}
              aria-label="Kurangi porsi"
              disabled={quantity <= 1}
              className="press-tactile w-9 h-9 rounded-full bg-nasi-50 border border-nasi-200 text-arang-900 flex items-center justify-center hover:bg-nasi-200 disabled:opacity-40"
            >
              <Minus className="w-3.5 h-3.5" />
            </button>
            <span className="w-7 text-center font-mono font-bold text-sm text-arang-900 tabular-nums">
              {quantity}
            </span>
            <button
              type="button"
              onClick={() => setQuantity((q) => q + 1)}
              aria-label="Tambah porsi"
              className="press-tactile w-9 h-9 rounded-full bg-arang-900 text-kremes-400 flex items-center justify-center hover:bg-arang-800"
            >
              <Plus className="w-3.5 h-3.5" />
            </button>
          </div>

          <button
            type="button"
            onClick={handleAdd}
            className="press-tactile flex-1 min-h-[48px] py-3 px-4 rounded-full bg-sambal-600 hover:bg-sambal-700 text-nasi-50 font-bold text-xs sm:text-sm flex items-center justify-between gap-2 shadow-press"
          >
            <span>Masukkan nota</span>
            <span className="font-mono font-bold tabular-nums">
              {formatRupiah(product.price * quantity)}
            </span>
          </button>
        </div>
      </div>
    </div>
  );
};
