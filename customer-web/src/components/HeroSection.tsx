import React, { useEffect, useState } from 'react';
import { ArrowUpRight, Flame, MapPin, Minus, Plus, Utensils } from 'lucide-react';
import { OrderType, Product } from '../types';
import { cleanDishDescription, formatRupiah, formatTableLabel } from '../utils/format';
import {
  AromaMark,
  KremesBurst,
  KremesCrumbIcon,
  Plate,
  SteamWisps,
} from './brand/AromaBrand';

interface HeroSectionProps {
  tableNumber?: string | null;
  orderType: OrderType;
  featuredProducts: Product[];
  isLoading?: boolean;
  getCartQty: (productId: string) => number;
  onSelectFeatured: (product: Product) => void;
  onQuickAdd: (product: Product) => void;
  onUpdateQuantity: (productId: string, qty: number) => void;
}

export const HeroSection: React.FC<HeroSectionProps> = ({
  tableNumber,
  orderType,
  featuredProducts,
  isLoading = false,
  getCartQty,
  onSelectFeatured,
  onQuickAdd,
  onUpdateQuantity,
}) => {
  const [activeIndex, setActiveIndex] = useState(0);
  const [burstKey, setBurstKey] = useState(0);

  useEffect(() => {
    if (activeIndex >= featuredProducts.length) {
      setActiveIndex(0);
    }
  }, [featuredProducts.length, activeIndex]);

  const currentFeatured = featuredProducts[activeIndex] || null;
  const currentQty = currentFeatured ? getCartQty(currentFeatured.id) : 0;
  const featuredDesc = cleanDishDescription(currentFeatured?.description);
  const tableLabel = formatTableLabel(tableNumber);

  const handleQuickAdd = () => {
    if (!currentFeatured || !currentFeatured.isAvailable) return;
    setBurstKey((k) => k + 1);
    onQuickAdd(currentFeatured);
  };

  return (
    <section id="top" aria-label="Sorotan dapur Aroma" className="pt-3.5 sm:pt-5 pb-4 sm:pb-5">
      <div className="max-w-6xl mx-auto px-4 sm:px-6 space-y-3">
        {/* Compact Real Venue & Table Context Strip */}
        <div className="flex flex-wrap items-center justify-between gap-x-4 gap-y-1.5 text-xs text-arang-500">
          <div className="flex flex-wrap items-center gap-x-3 gap-y-1">
            <span className="inline-flex items-center gap-1.5 font-semibold text-arang-700">
              <MapPin className="w-3.5 h-3.5 text-sambal-600 shrink-0" />
              <span>Ruko Puri Cempaka, Serang</span>
            </span>
            <span className="hidden sm:inline text-nasi-300" aria-hidden="true">
              &middot;
            </span>
            <span className="hidden sm:inline-flex items-center gap-1 text-arang-500">
              <Flame className="w-3.5 h-3.5 text-kremes-700 shrink-0" />
              <span>Digoreng hangat setiap pesanan</span>
            </span>
          </div>

          <div className="flex items-center gap-2">
            {tableLabel && orderType === 'DINE_IN' ? (
              <span className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-daun-100 border border-daun-200 font-mono text-[10px] font-bold uppercase tracking-[0.1em] text-daun-700">
                <Utensils className="w-3 h-3 shrink-0" />
                <span>{tableLabel} · Pesan di meja</span>
              </span>
            ) : (
              <span className="font-mono text-[10px] font-semibold uppercase tracking-[0.12em] text-arang-500">
                {orderType === 'DINE_IN'
                  ? 'Pesan di meja · QRIS & Tunai'
                  : 'Ambil di kasir · QRIS & Tunai'}
              </span>
            )}
          </div>
        </div>

        {/* Compact Food-First Signature Dish Spotlight */}
        <div className="rounded-[20px] bg-nasi-50 border border-nasi-200 shadow-paper px-4 py-4 sm:px-6 sm:py-5">
          <div className="flex flex-col md:flex-row md:items-center gap-4 sm:gap-6">
            {/* Dish Plate Photograph */}
            <div className="relative shrink-0 self-center md:self-auto flex flex-col items-center">
              <SteamWisps className="w-20 h-5 -mb-1 opacity-75 hidden sm:block" />
              <div className="p-2 rounded-full border border-dashed border-nasi-300 bg-nasi-100/60">
                {currentFeatured ? (
                  <button
                    type="button"
                    onClick={() => onSelectFeatured(currentFeatured)}
                    aria-label={`Lihat detail ${currentFeatured.name}`}
                    className="group block rounded-full focus:outline-none focus-visible:ring-2 focus-visible:ring-sambal-600"
                  >
                    <Plate
                      image={currentFeatured.image}
                      alt={currentFeatured.name}
                      available={currentFeatured.isAvailable}
                      priority
                      sizeClass="w-[116px] h-[116px] sm:w-[138px] sm:h-[138px]"
                      ringClass="ring-[4px] ring-nasi-50 border border-nasi-300 shadow-plate"
                    />
                  </button>
                ) : isLoading ? (
                  <div className="w-[116px] h-[116px] sm:w-[138px] sm:h-[138px] rounded-full skeleton-sheen ring-[4px] ring-nasi-50 border border-nasi-300 flex items-center justify-center">
                    <AromaMark variant="light" className="w-10 h-10 opacity-25" />
                  </div>
                ) : (
                  <div className="w-[116px] h-[116px] sm:w-[138px] sm:h-[138px] rounded-full bg-nasi-50 ring-[4px] ring-nasi-50 border border-nasi-300 flex items-center justify-center">
                    <AromaMark variant="light" className="w-12 h-12 opacity-40" />
                  </div>
                )}
              </div>
            </div>

            {/* Dish Story, Switcher & Direct Add Controls */}
            {currentFeatured ? (
              <div className="flex-1 min-w-0 flex flex-col gap-3">
                <div className="flex items-center justify-between gap-3">
                  <div className="inline-flex items-center gap-1.5">
                    <KremesCrumbIcon className="w-3.5 h-3.5 shrink-0" />
                    <span className="font-mono text-[10px] font-bold uppercase tracking-[0.16em] text-kremes-700">
                      Pilihan Dapur
                    </span>
                  </div>

                  {featuredProducts.length > 1 && (
                    <div
                      role="tablist"
                      aria-label="Ganti sajian andalan"
                      className="inline-flex items-center gap-1 bg-nasi-100 p-0.5 rounded-full border border-nasi-200"
                    >
                      {featuredProducts.map((item, idx) => {
                        const active = idx === activeIndex;
                        return (
                          <button
                            key={item.id}
                            type="button"
                            role="tab"
                            aria-selected={active}
                            onClick={() => setActiveIndex(idx)}
                            className={`px-2 py-0.5 rounded-full font-mono text-[10px] font-bold transition-colors ${
                              active
                                ? 'bg-arang-900 text-kremes-400'
                                : 'text-arang-500 hover:text-arang-900'
                            }`}
                          >
                            0{idx + 1}
                          </button>
                        );
                      })}
                    </div>
                  )}
                </div>

                <div>
                  <h1 className="font-display text-[22px] sm:text-[28px] leading-[1.12] tracking-[-0.015em] text-arang-900">
                    {currentFeatured.name}
                  </h1>
                  {featuredDesc && (
                    <p className="text-xs sm:text-[13.5px] text-arang-500 mt-1 leading-relaxed line-clamp-2 max-w-2xl">
                      {featuredDesc}
                    </p>
                  )}
                </div>

                <div className="pt-1 flex flex-wrap items-center justify-between gap-3">
                  <div className="flex items-center gap-2.5">
                    <span className="font-mono text-base sm:text-lg font-bold text-arang-900 tabular-nums">
                      {formatRupiah(currentFeatured.price)}
                    </span>
                    {currentQty > 0 && (
                      <span className="font-mono text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded-full bg-sambal-100 text-sambal-700 tabular-nums">
                        {currentQty} di nota
                      </span>
                    )}
                  </div>

                  <div className="flex items-center gap-2 w-full sm:w-auto">
                    <button
                      type="button"
                      onClick={() => onSelectFeatured(currentFeatured)}
                      className="press-tactile h-[40px] px-3.5 rounded-full bg-nasi-100 hover:bg-nasi-200/80 border border-nasi-200 text-arang-900 font-bold text-xs inline-flex items-center justify-center gap-1 transition-colors shrink-0"
                    >
                      <span>Catatan</span>
                      <ArrowUpRight className="w-3.5 h-3.5 text-arang-500" />
                    </button>

                    <div className="relative flex-1 sm:flex-initial">
                      <KremesBurst burstKey={burstKey} />
                      {currentQty > 0 ? (
                        <div className="h-[40px] px-1 rounded-full bg-arang-900 text-nasi-50 inline-flex items-center justify-between gap-2 w-full sm:w-auto sm:min-w-[144px]">
                          <button
                            type="button"
                            onClick={() => onUpdateQuantity(currentFeatured.id, currentQty - 1)}
                            aria-label={`Kurangi ${currentFeatured.name}`}
                            className="press-tactile w-8 h-8 rounded-full bg-arang-800 hover:bg-arang-700 flex items-center justify-center"
                          >
                            <Minus className="w-3.5 h-3.5" />
                          </button>
                          <span className="font-mono text-xs font-bold text-kremes-400 tabular-nums">
                            {currentQty} porsi
                          </span>
                          <button
                            type="button"
                            onClick={() => {
                              setBurstKey((k) => k + 1);
                              onUpdateQuantity(currentFeatured.id, currentQty + 1);
                            }}
                            aria-label={`Tambah ${currentFeatured.name}`}
                            className="press-tactile w-8 h-8 rounded-full bg-sambal-600 hover:bg-sambal-700 text-nasi-50 flex items-center justify-center"
                          >
                            <Plus className="w-3.5 h-3.5" />
                          </button>
                        </div>
                      ) : (
                        <button
                          type="button"
                          disabled={!currentFeatured.isAvailable}
                          onClick={handleQuickAdd}
                          className="press-tactile w-full sm:w-auto h-[40px] px-5 rounded-full bg-sambal-600 hover:bg-sambal-700 disabled:opacity-45 text-nasi-50 font-bold text-xs inline-flex items-center justify-center gap-1.5 shadow-press"
                        >
                          <Plus className="w-3.5 h-3.5" />
                          <span>Tambah ke nota</span>
                        </button>
                      )}
                    </div>
                  </div>
                </div>
              </div>
            ) : (
              <div className="flex-1 space-y-2.5 py-1">
                <div className="h-3 w-24 rounded-ticket skeleton-sheen" />
                <div className="h-6 w-2/3 rounded-ticket skeleton-sheen" />
                <div className="h-3.5 w-full max-w-md rounded-ticket skeleton-sheen" />
                <div className="h-9 w-44 rounded-full skeleton-sheen mt-2" />
              </div>
            )}
          </div>
        </div>
      </div>
    </section>
  );
};
