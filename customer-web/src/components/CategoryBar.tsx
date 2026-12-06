import React, { useEffect, useRef, useState } from 'react';
import { Search, X, ChevronRight, SlidersHorizontal } from 'lucide-react';
import { Category } from '../types';

export type QuickMenuFilter = 'all' | 'available' | 'under20k';

interface CategoryBarProps {
  categories: Category[];
  activeCategoryId: string | null;
  onSelectCategory: (id: string) => void;
  searchQuery: string;
  onSearchChange: (q: string) => void;
  quickFilter: QuickMenuFilter;
  onQuickFilterChange: (f: QuickMenuFilter) => void;
}

export const CategoryBar: React.FC<CategoryBarProps> = ({
  categories,
  activeCategoryId,
  onSelectCategory,
  searchQuery,
  onSearchChange,
  quickFilter,
  onQuickFilterChange,
}) => {
  const [mobileSearchOpen, setMobileSearchOpen] = useState(false);
  const [canScrollRight, setCanScrollRight] = useState(false);
  const railRef = useRef<HTMLDivElement>(null);
  const mobileInputRef = useRef<HTMLInputElement>(null);

  const checkOverflow = () => {
    const el = railRef.current;
    if (!el) return;
    setCanScrollRight(el.scrollLeft + el.clientWidth < el.scrollWidth - 8);
  };

  useEffect(() => {
    checkOverflow();
    window.addEventListener('resize', checkOverflow);
    return () => window.removeEventListener('resize', checkOverflow);
  }, [categories]);

  useEffect(() => {
    if (!activeCategoryId || !railRef.current) return;
    const activeBtn = railRef.current.querySelector<HTMLButtonElement>(
      `[data-cat-tab="${activeCategoryId}"]`
    );
    if (activeBtn) {
      activeBtn.scrollIntoView({ behavior: 'smooth', inline: 'nearest', block: 'nearest' });
    }
  }, [activeCategoryId]);

  useEffect(() => {
    if (mobileSearchOpen) {
      mobileInputRef.current?.focus();
    }
  }, [mobileSearchOpen]);

  const showMobileSearch = mobileSearchOpen || searchQuery.trim().length > 0;

  return (
    <nav
      aria-label="Navigasi kategori dan pencarian menu"
      className="sticky top-[64px] z-30 bg-nasi-100/95 backdrop-blur-md border-y border-nasi-200"
    >
      <div className="max-w-6xl mx-auto px-4 sm:px-6 h-[54px] flex items-center justify-between gap-3">
        {/* Mobile Expanded Search View */}
        {showMobileSearch ? (
          <div className="flex md:hidden flex-1 items-center gap-2">
            <Search className="w-4 h-4 text-arang-500 shrink-0" />
            <input
              ref={mobileInputRef}
              type="text"
              value={searchQuery}
              onChange={(e) => onSearchChange(e.target.value)}
              placeholder="Cari ayam lengkuas, bebek, es teh..."
              aria-label="Cari menu"
              className="flex-1 bg-transparent text-sm text-arang-900 placeholder:text-arang-500 focus:outline-none py-2"
            />
            <button
              type="button"
              onClick={() => {
                onSearchChange('');
                setMobileSearchOpen(false);
              }}
              aria-label="Tutup pencarian"
              className="w-9 h-9 rounded-full hover:bg-nasi-200 text-arang-700 flex items-center justify-center shrink-0"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
        ) : null}

        {/* Category Tabs Rail (Hidden on mobile only when search is expanded) */}
        <div
          className={`relative flex-1 min-w-0 items-center ${
            showMobileSearch ? 'hidden md:flex' : 'flex'
          }`}
        >
          <div
            ref={railRef}
            onScroll={checkOverflow}
            className={`flex items-center gap-1 sm:gap-2 overflow-x-auto no-scrollbar pr-8 ${
              canScrollRight ? 'rail-fade-mask' : ''
            }`}
          >
            {categories.map((cat, idx) => {
              const isActive = activeCategoryId === cat.id && !searchQuery.trim();
              const count = cat._count?.products;
              return (
                <button
                  key={cat.id}
                  type="button"
                  data-cat-tab={cat.id}
                  onClick={() => {
                    if (searchQuery.trim()) onSearchChange('');
                    onSelectCategory(cat.id);
                  }}
                  aria-current={isActive ? 'true' : undefined}
                  className={`relative h-[54px] inline-flex items-center gap-1.5 px-2.5 sm:px-3 whitespace-nowrap text-xs sm:text-[13px] transition-colors shrink-0 ${
                    isActive
                      ? 'text-arang-900 font-bold'
                      : 'text-arang-500 font-medium hover:text-arang-900'
                  }`}
                >
                  <span className="font-mono text-[10px] text-kremes-700 font-semibold">
                    {String(idx + 1).padStart(2, '0')}
                  </span>
                  <span>{cat.name}</span>
                  {typeof count === 'number' && count > 0 && (
                    <span
                      className={`font-mono text-[10px] tabular-nums ${
                        isActive ? 'text-sambal-600 font-bold' : 'text-arang-400'
                      }`}
                    >
                      {count}
                    </span>
                  )}

                  <span
                    aria-hidden="true"
                    className={`absolute bottom-0 inset-x-2 h-[2.5px] rounded-t-full transition-all duration-200 ${
                      isActive ? 'bg-sambal-600 opacity-100' : 'bg-transparent opacity-0'
                    }`}
                  />
                </button>
              );
            })}
          </div>

          {canScrollRight && (
            <button
              type="button"
              onClick={() => railRef.current?.scrollBy({ left: 160, behavior: 'smooth' })}
              aria-label="Geser kategori ke kanan"
              className="absolute right-0 top-1/2 -translate-y-1/2 w-7 h-7 rounded-full bg-nasi-50 border border-nasi-300 text-arang-700 flex items-center justify-center shadow-sm"
            >
              <ChevronRight className="w-3.5 h-3.5" />
            </button>
          )}
        </div>

        {/* Right Controls: Quick Filters + Always-ready Desktop Search / Mobile Search Button */}
        <div
          className={`items-center gap-2 shrink-0 ${
            showMobileSearch ? 'hidden md:flex' : 'flex'
          }`}
        >
          {/* Quick Filter Chips (Desktop) */}
          <div className="hidden lg:flex items-center gap-1.5 pr-1">
            <button
              type="button"
              onClick={() =>
                onQuickFilterChange(quickFilter === 'available' ? 'all' : 'available')
              }
              aria-pressed={quickFilter === 'available'}
              className={`h-[34px] px-3 rounded-full text-[11px] font-bold border transition-colors ${
                quickFilter === 'available'
                  ? 'bg-arang-900 text-nasi-50 border-arang-900'
                  : 'bg-nasi-50 text-arang-700 border-nasi-200 hover:border-nasi-300'
              }`}
            >
              Tersedia saja
            </button>
            <button
              type="button"
              onClick={() =>
                onQuickFilterChange(quickFilter === 'under20k' ? 'all' : 'under20k')
              }
              aria-pressed={quickFilter === 'under20k'}
              className={`h-[34px] px-3 rounded-full text-[11px] font-bold border transition-colors ${
                quickFilter === 'under20k'
                  ? 'bg-arang-900 text-nasi-50 border-arang-900'
                  : 'bg-nasi-50 text-arang-700 border-nasi-200 hover:border-nasi-300'
              }`}
            >
              &le; Rp20rb
            </button>
          </div>

          {/* Mobile Quick Filter Toggle (Available Only) */}
          <button
            type="button"
            onClick={() =>
              onQuickFilterChange(quickFilter === 'available' ? 'all' : 'available')
            }
            aria-label="Filter menu tersedia"
            aria-pressed={quickFilter === 'available'}
            className={`lg:hidden w-[36px] h-[36px] rounded-full border flex items-center justify-center transition-colors ${
              quickFilter !== 'all'
                ? 'bg-arang-900 text-kremes-400 border-arang-900'
                : 'bg-nasi-50 text-arang-700 border-nasi-200'
            }`}
          >
            <SlidersHorizontal className="w-3.5 h-3.5" />
          </button>

          {/* Desktop Inline Search Field */}
          <div className="hidden md:flex items-center gap-2 h-[36px] w-[220px] xl:w-[250px] px-3 rounded-full bg-nasi-50 border border-nasi-200 focus-within:border-arang-900 transition-colors">
            <Search className="w-3.5 h-3.5 text-arang-500 shrink-0" />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => onSearchChange(e.target.value)}
              placeholder="Cari menu..."
              aria-label="Cari menu"
              className="w-full bg-transparent text-xs text-arang-900 placeholder:text-arang-500 focus:outline-none"
            />
            {searchQuery && (
              <button
                type="button"
                onClick={() => onSearchChange('')}
                aria-label="Hapus pencarian"
                className="text-arang-500 hover:text-arang-900"
              >
                <X className="w-3.5 h-3.5" />
              </button>
            )}
          </div>

          {/* Mobile Search Icon Button */}
          <button
            type="button"
            onClick={() => setMobileSearchOpen(true)}
            aria-label="Cari menu"
            className="md:hidden press-tactile w-[36px] h-[36px] rounded-full bg-nasi-50 hover:bg-nasi-200/70 border border-nasi-200 text-arang-700 flex items-center justify-center shrink-0"
          >
            <Search className="w-3.5 h-3.5" />
          </button>
        </div>
      </div>
    </nav>
  );
};
