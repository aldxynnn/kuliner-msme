import React, { useState } from 'react';
import { Minus, Plus } from 'lucide-react';
import { Product } from '../types';
import { cleanDishDescription, formatRupiah } from '../utils/format';
import { KremesBurst, KremesCrumbIcon, Plate } from './brand/AromaBrand';

export type DishLayoutVariant = 'feature' | 'row' | 'tray';

interface ProductCardProps {
  product: Product;
  cartQuantity: number;
  variant?: DishLayoutVariant;
  isTopSignature?: boolean;
  onSelectProduct: (product: Product) => void;
  onQuickAdd: (product: Product) => void;
  onUpdateQuantity: (productId: string, quantity: number) => void;
}

interface DishTagInfo {
  label: string;
  toneClass: string;
}

function inferDishTag(product: Product, isTopSignature: boolean): DishTagInfo | null {
  const lower = product.name.toLowerCase();
  const isCombo =
    (lower.includes('paket') || lower.includes('+')) && !lower.includes('tanpa nasi');
  const isRiceOrNoodleSingle =
    !isCombo &&
    (lower.includes('nasi goreng') ||
      lower.includes('mie ') ||
      lower.includes('soto') ||
      lower.includes('bakmi'));
  const isStandaloneLauk =
    !isCombo &&
    !isRiceOrNoodleSingle &&
    (lower.includes('ayam') ||
      lower.includes('bebek') ||
      lower.includes('lele') ||
      lower.includes('ikan') ||
      lower.includes('ati') ||
      lower.includes('ampela') ||
      lower.includes('kepala') ||
      lower.includes('ceker') ||
      lower.includes('empal') ||
      lower.includes('paru'));

  if (isTopSignature) {
    return {
      label: isCombo ? 'Andalan · Paket' : 'Andalan Dapur',
      toneClass: 'text-sambal-600',
    };
  }
  if (isCombo) {
    return { label: 'Paket Lengkap', toneClass: 'text-kremes-700' };
  }
  if (isStandaloneLauk) {
    return { label: 'Lauk Saja', toneClass: 'text-arang-500' };
  }
  if (lower.includes('sambal')) {
    return { label: 'Pedas Gurih', toneClass: 'text-sambal-600' };
  }
  return null;
}

export const ProductCard: React.FC<ProductCardProps> = ({
  product,
  cartQuantity,
  variant = 'row',
  isTopSignature = false,
  onSelectProduct,
  onQuickAdd,
  onUpdateQuantity,
}) => {
  const [burstKey, setBurstKey] = useState(0);
  const description = cleanDishDescription(product.description);
  const dishTag = inferDishTag(product, isTopSignature);

  const handleQuickAddClick = (e: React.MouseEvent) => {
    e.stopPropagation();
    if (!product.isAvailable) return;
    setBurstKey((k) => k + 1);
    onQuickAdd(product);
  };

  const handleStep = (e: React.MouseEvent, delta: number) => {
    e.stopPropagation();
    if (!product.isAvailable) return;
    if (delta > 0) setBurstKey((k) => k + 1);
    onUpdateQuantity(product.id, cartQuantity + delta);
  };

  /* ----------------------------------------------------------------------
   * VARIANT 1: FEATURE (Full-width Editorial Signature Card)
   * -------------------------------------------------------------------- */
  if (variant === 'feature') {
    return (
      <article
        onClick={() => product.isAvailable && onSelectProduct(product)}
        className={`group relative rounded-[18px] bg-nasi-50 border p-5 sm:p-6 transition-all ${
          cartQuantity > 0
            ? 'border-sambal-600/60 shadow-paper'
            : 'border-nasi-200 hover:border-nasi-300 hover:shadow-paper'
        } ${product.isAvailable ? 'cursor-pointer' : 'opacity-70 cursor-not-allowed'}`}
      >
        <div className="flex flex-col sm:flex-row sm:items-center gap-5 sm:gap-7">
          <div className="relative shrink-0 self-center sm:self-auto">
            <Plate
              image={product.image}
              alt={product.name}
              available={product.isAvailable}
              sizeClass="w-[120px] h-[120px] sm:w-[148px] sm:h-[148px]"
              ringClass="ring-[4px] ring-nasi-50 border border-nasi-300 shadow-plate"
            />
          </div>

          <div className="flex-1 min-w-0 flex flex-col justify-between gap-3">
            <div>
              <div className="inline-flex items-center gap-1.5 mb-1.5">
                <KremesCrumbIcon className="w-3.5 h-3.5 shrink-0" />
                <span className="font-mono text-[10px] font-bold uppercase tracking-[0.15em] text-kremes-700">
                  Andalan Dapur
                </span>
              </div>

              <h3 className="font-display text-[22px] sm:text-[26px] leading-[1.15] text-arang-900 group-hover:text-sambal-600 transition-colors">
                {product.name}
              </h3>

              {description && (
                <p className="text-xs sm:text-[14px] text-arang-500 mt-1.5 leading-relaxed line-clamp-2 max-w-2xl">
                  {description}
                </p>
              )}
            </div>

            <div className="flex flex-wrap items-center justify-between gap-3 pt-1">
              <div className="flex items-center gap-2.5">
                <span className="font-mono text-base sm:text-lg font-bold text-arang-900 tabular-nums">
                  {formatRupiah(product.price)}
                </span>
                {cartQuantity > 0 && (
                  <span className="font-mono text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded-full bg-sambal-100 text-sambal-700 tabular-nums">
                    {cartQuantity} di nota
                  </span>
                )}
              </div>

              {product.isAvailable ? (
                <div className="relative">
                  <KremesBurst burstKey={burstKey} />
                  {cartQuantity > 0 ? (
                    <div
                      onClick={(e) => e.stopPropagation()}
                      className="inline-flex items-center gap-1 bg-arang-900 text-nasi-50 rounded-full p-1"
                    >
                      <button
                        type="button"
                        onClick={(e) => handleStep(e, -1)}
                        aria-label={`Kurangi ${product.name}`}
                        className="press-tactile w-8 h-8 rounded-full bg-arang-800 hover:bg-arang-700 flex items-center justify-center"
                      >
                        <Minus className="w-3.5 h-3.5" />
                      </button>
                      <span className="w-7 text-center font-mono text-xs font-bold tabular-nums text-kremes-400">
                        {cartQuantity}
                      </span>
                      <button
                        type="button"
                        onClick={(e) => handleStep(e, 1)}
                        aria-label={`Tambah ${product.name}`}
                        className="press-tactile w-8 h-8 rounded-full bg-sambal-600 hover:bg-sambal-700 text-white flex items-center justify-center"
                      >
                        <Plus className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  ) : (
                    <button
                      type="button"
                      onClick={handleQuickAddClick}
                      aria-label={`Tambah ${product.name} ke nota`}
                      className="press-tactile min-h-[42px] px-5 py-2 rounded-full bg-sambal-600 hover:bg-sambal-700 text-nasi-50 font-bold text-xs inline-flex items-center gap-1.5 shadow-press"
                    >
                      <Plus className="w-3.5 h-3.5" />
                      <span>Tambah ke nota</span>
                    </button>
                  )}
                </div>
              ) : (
                <span className="font-mono text-[11px] font-bold uppercase tracking-widest text-cabai-800">
                  Habis hari ini
                </span>
              )}
            </div>
          </div>
        </div>
      </article>
    );
  }

  /* ----------------------------------------------------------------------
   * VARIANT 2: TRAY (Compact Circular Saucer Card for Drinks & Sides)
   * -------------------------------------------------------------------- */
  if (variant === 'tray') {
    return (
      <article
        onClick={() => product.isAvailable && onSelectProduct(product)}
        className={`group rounded-[16px] bg-nasi-50 border p-3.5 sm:p-4 flex flex-col items-center text-center transition-all ${
          cartQuantity > 0
            ? 'border-sambal-600/60 shadow-paper'
            : 'border-nasi-200 hover:border-nasi-300 hover:shadow-paper'
        } ${product.isAvailable ? 'cursor-pointer' : 'opacity-65 cursor-not-allowed'}`}
      >
        <div className="relative mb-3.5">
          <Plate
            image={product.image}
            alt={product.name}
            available={product.isAvailable}
            compactStamp
            sizeClass="w-[88px] h-[88px] sm:w-[96px] sm:h-[96px]"
            ringClass="ring-[3px] ring-nasi-50 border border-nasi-300 shadow-plate"
          />

          {product.isAvailable && (
            <div className="absolute -bottom-2 left-1/2 -translate-x-1/2 z-10">
              <KremesBurst burstKey={burstKey} />
              {cartQuantity > 0 ? (
                <div
                  onClick={(e) => e.stopPropagation()}
                  className="inline-flex items-center gap-0.5 bg-arang-900 text-nasi-50 rounded-full p-0.5 border-2 border-nasi-50 shadow-paper"
                >
                  <button
                    type="button"
                    onClick={(e) => handleStep(e, -1)}
                    aria-label={`Kurangi ${product.name}`}
                    className="press-tactile w-7 h-7 rounded-full hover:bg-arang-700 flex items-center justify-center"
                  >
                    <Minus className="w-3 h-3" />
                  </button>
                  <span className="w-5 text-center font-mono text-[11px] font-bold tabular-nums text-kremes-400">
                    {cartQuantity}
                  </span>
                  <button
                    type="button"
                    onClick={(e) => handleStep(e, 1)}
                    aria-label={`Tambah ${product.name}`}
                    className="press-tactile w-7 h-7 rounded-full bg-sambal-600 text-white flex items-center justify-center"
                  >
                    <Plus className="w-3 h-3" />
                  </button>
                </div>
              ) : (
                <button
                  type="button"
                  onClick={handleQuickAddClick}
                  aria-label={`Tambah ${product.name}`}
                  className="press-tactile w-9 h-9 rounded-full bg-sambal-600 hover:bg-sambal-700 text-nasi-50 border-2 border-nasi-50 shadow-paper flex items-center justify-center"
                >
                  <Plus className="w-4 h-4" />
                </button>
              )}
            </div>
          )}
        </div>

        <h3 className="font-bold text-[13px] sm:text-sm text-arang-900 group-hover:text-sambal-600 transition-colors leading-snug line-clamp-2 mt-1">
          {product.name}
        </h3>

        <p className="font-mono text-xs font-bold text-kremes-700 tabular-nums mt-1.5">
          {formatRupiah(product.price)}
        </p>
      </article>
    );
  }

  /* ----------------------------------------------------------------------
   * VARIANT 3: EDITORIAL ROW (Spacious Dish Card in 2-col / 3-col Grid)
   * -------------------------------------------------------------------- */
  return (
    <article
      onClick={() => product.isAvailable && onSelectProduct(product)}
      className={`group rounded-[16px] bg-nasi-50 border p-4 sm:p-4.5 flex items-center justify-between gap-4 transition-all ${
        cartQuantity > 0
          ? 'border-sambal-600/60 shadow-paper'
          : 'border-nasi-200 hover:border-nasi-300 hover:shadow-paper'
      } ${product.isAvailable ? 'cursor-pointer' : 'opacity-65 cursor-not-allowed'}`}
    >
      <div className="flex-1 min-w-0 flex flex-col justify-between self-stretch py-0.5">
        <div>
          {dishTag && (
            <span
              className={`inline-block font-mono text-[9.5px] font-bold uppercase tracking-[0.12em] mb-1 ${dishTag.toneClass}`}
            >
              {dishTag.label}
            </span>
          )}
          <h3 className="font-bold text-[15px] sm:text-[16px] text-arang-900 group-hover:text-sambal-600 transition-colors leading-snug line-clamp-2">
            {product.name}
          </h3>
          {description && (
            <p className="text-xs sm:text-[13px] text-arang-500 mt-1 line-clamp-2 leading-relaxed">
              {description}
            </p>
          )}
        </div>

        <div className="mt-3 flex items-center gap-2">
          <span className="font-mono text-sm sm:text-[15px] font-bold text-arang-900 tabular-nums">
            {formatRupiah(product.price)}
          </span>
          {cartQuantity > 0 && (
            <span className="font-mono text-[10px] font-bold uppercase tracking-wider px-1.5 py-0.5 rounded-full bg-sambal-100 text-sambal-700 tabular-nums">
              {cartQuantity} di nota
            </span>
          )}
        </div>
      </div>

      <div className="relative shrink-0 pb-2">
        <Plate
          image={product.image}
          alt={product.name}
          available={product.isAvailable}
          compactStamp
          sizeClass="w-[90px] h-[90px] sm:w-[100px] sm:h-[100px]"
          ringClass="ring-[3px] ring-nasi-50 border border-nasi-300 shadow-plate"
        />

        {product.isAvailable && (
          <div className="absolute -bottom-0.5 right-0 z-10">
            <KremesBurst burstKey={burstKey} />
            {cartQuantity > 0 ? (
              <div
                onClick={(e) => e.stopPropagation()}
                className="inline-flex items-center gap-0.5 bg-arang-900 text-nasi-50 rounded-full p-0.5 border-2 border-nasi-50 shadow-paper"
              >
                <button
                  type="button"
                  onClick={(e) => handleStep(e, -1)}
                  aria-label={`Kurangi ${product.name}`}
                  className="press-tactile w-7 h-7 rounded-full hover:bg-arang-700 flex items-center justify-center"
                >
                  <Minus className="w-3 h-3" />
                </button>
                <span className="w-5 text-center font-mono text-[11px] font-bold tabular-nums text-kremes-400">
                  {cartQuantity}
                </span>
                <button
                  type="button"
                  onClick={(e) => handleStep(e, 1)}
                  aria-label={`Tambah ${product.name}`}
                  className="press-tactile w-7 h-7 rounded-full bg-sambal-600 text-white flex items-center justify-center"
                >
                  <Plus className="w-3 h-3" />
                </button>
              </div>
            ) : (
              <button
                type="button"
                onClick={handleQuickAddClick}
                aria-label={`Tambah ${product.name}`}
                className="press-tactile w-10 h-10 rounded-full bg-sambal-600 hover:bg-sambal-700 text-nasi-50 border-2 border-nasi-50 shadow-paper flex items-center justify-center"
              >
                <Plus className="w-4 h-4" />
              </button>
            )}
          </div>
        )}
      </div>
    </article>
  );
};
