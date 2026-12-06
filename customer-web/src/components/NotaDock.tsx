import React from 'react';
import { ArrowRight } from 'lucide-react';
import { CartItem } from '../types';
import { formatRupiah } from '../utils/format';
import { Plate } from './brand/AromaBrand';

interface NotaDockProps {
  items: CartItem[];
  totalCount: number;
  totalPrice: number;
  pulseCount: number;
  onOpenNota: () => void;
}

/**
 * Floating bottom command dock for both mobile & desktop (only visible when cart has items).
 * Replaces the old permanent right-side sidebar so the dining canvas breathes freely.
 */
export const NotaDock: React.FC<NotaDockProps> = ({
  items,
  totalCount,
  totalPrice,
  pulseCount,
  onOpenNota,
}) => {
  if (totalCount <= 0) return null;

  const previewItems = items.slice(0, 3);

  return (
    <div className="fixed bottom-4 inset-x-3 sm:inset-x-6 max-w-lg mx-auto z-30 pb-[env(safe-area-inset-bottom)] animate-desis-dock pointer-events-none">
      <button
        type="button"
        onClick={onOpenNota}
        className="pointer-events-auto press-tactile w-full min-h-[62px] rounded-full bg-arang-900 text-nasi-50 pl-2.5 pr-2 py-2 shadow-dock flex items-center justify-between gap-3 border border-arang-700/80"
      >
        <div className="flex items-center gap-3 min-w-0">
          {/* Split-Flap Golden Kremes Counter + Stacked Mini Plates */}
          <div className="flex items-center shrink-0">
            <div className="w-10 h-10 rounded-full bg-kremes-400 text-arang-900 flex items-center justify-center font-mono font-bold text-sm tabular-nums shrink-0 overflow-hidden z-10">
              <span key={pulseCount} className="animate-split-flap inline-block">
                {totalCount}
              </span>
            </div>
            <div className="hidden sm:flex items-center -space-x-2.5 pl-1">
              {previewItems.map((item) => (
                <Plate
                  key={item.product.id}
                  image={item.product.image}
                  alt={item.product.name}
                  sizeClass="w-8 h-8"
                  ringClass="ring-2 ring-arang-900 border border-nasi-300/60"
                />
              ))}
            </div>
          </div>

          <div className="text-left min-w-0">
            <p className="font-mono text-[10px] font-semibold uppercase tracking-[0.14em] text-kremes-400 leading-none">
              Nota kamu &middot; {totalCount} porsi
            </p>
            <p className="font-mono font-bold text-sm sm:text-base text-nasi-50 tabular-nums mt-1 leading-none">
              {formatRupiah(totalPrice)}
            </p>
          </div>
        </div>

        <span className="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-full bg-sambal-600 hover:bg-sambal-700 text-nasi-50 font-bold text-xs shrink-0 transition-colors">
          <span>Buka nota</span>
          <ArrowRight className="w-3.5 h-3.5" />
        </span>
      </button>
    </div>
  );
};
