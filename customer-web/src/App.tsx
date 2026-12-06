import React, { useEffect, useMemo, useRef, useState } from 'react';
import { RefreshCw, X } from 'lucide-react';
import { Product } from './types';
import {
  isDrinkProduct,
  isExtraProduct,
  useMenu,
  useNota,
  useOrderContext,
} from './hooks/useOrderFlow';
import { Header } from './components/Header';
import { HeroSection } from './components/HeroSection';
import { CategoryBar, QuickMenuFilter } from './components/CategoryBar';
import { ProductCard } from './components/ProductCard';
import { ProductDetailModal } from './components/ProductDetailModal';
import { CartDrawer } from './components/CartDrawer';
import { OrderTrackingModal } from './components/OrderTrackingModal';
import { NotaDock } from './components/NotaDock';
import { AromaLockup, EmptyPlateIllustration } from './components/brand/AromaBrand';

function getCategoryKitchenNote(name: string): string {
  const lower = name.toLowerCase();
  if (lower.includes('makan') || lower.includes('ayam') || lower.includes('bebek')) {
    return 'Digoreng hangat saat dipesan, lengkap dengan kremes lengkuas renyah.';
  }
  if (lower.includes('minum')) {
    return 'Segar menemani gurihnya sambal dan kremesan.';
  }
  if (lower.includes('tambahan') || lower.includes('lauk') || lower.includes('camilan')) {
    return 'Pelengkap pas buat satu meja.';
  }
  return 'Racikan dapur Aroma, siap dinikmati hangat.';
}

function isTrayCategory(name: string): boolean {
  const lower = name.toLowerCase();
  return (
    lower.includes('minum') ||
    lower.includes('tambahan') ||
    lower.includes('camilan') ||
    lower.includes('pelengkap')
  );
}

function getTrayGridColsClass(count: number): string {
  if (count === 5 || count === 10) {
    return 'grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-3.5 sm:gap-4';
  }
  if (count === 3 || count === 6) {
    return 'grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-3 gap-3.5 sm:gap-4';
  }
  return 'grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-3.5 sm:gap-4';
}

function getMainGridColsClass(count: number): string {
  if (count === 4) {
    return 'grid grid-cols-1 md:grid-cols-2 gap-4';
  }
  return 'grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4';
}

export const App: React.FC = () => {
  const {
    categories,
    allProducts,
    sections,
    searchResults,
    searchQuery,
    setSearchQuery,
    isLoading,
    isSearching,
    loadError,
    featuredProducts,
    reload,
  } = useMenu();

  const {
    cartItems,
    totalCount,
    totalPrice,
    pulseCount,
    addToCart,
    updateQuantity,
    updateItemNotes,
    removeItem,
    clearCart,
    reorderFromOrder,
  } = useNota();

  const {
    orderType,
    setOrderType,
    tableNumber,
    activeOrder,
    isTrackingModalOpen,
    setIsTrackingModalOpen,
    submitOrder,
    lookupOrder,
    clearActiveOrder,
  } = useOrderContext();

  const [activeCategoryId, setActiveCategoryId] = useState<string | null>(null);
  const [quickFilter, setQuickFilter] = useState<QuickMenuFilter>('all');
  const [isCartOpen, setIsCartOpen] = useState(false);
  const [selectedProductForModal, setSelectedProductForModal] = useState<Product | null>(null);

  const sectionRefs = useRef<Record<string, HTMLElement | null>>({});

  const applyQuickFilter = (list: Product[]): Product[] => {
    if (quickFilter === 'available') return list.filter((p) => p.isAvailable);
    if (quickFilter === 'under20k') return list.filter((p) => p.isAvailable && p.price <= 20000);
    return list;
  };

  const filteredSections = useMemo(() => {
    return sections
      .map((sec) => ({
        category: sec.category,
        products: applyQuickFilter(sec.products),
      }))
      .filter((sec) => sec.products.length > 0);
  }, [sections, quickFilter]);

  const filteredSearchResults = useMemo(() => {
    if (!searchResults) return null;
    return applyQuickFilter(searchResults);
  }, [searchResults, quickFilter]);

  // Smart pairing suggestions for Cart Drawer & Dish Detail Modal
  const cartPairingSuggestions = useMemo(() => {
    const inCartIds = new Set(cartItems.map((i) => i.product.id));
    const hasDrink = cartItems.some((i) => isDrinkProduct(i.product));
    const candidates = allProducts.filter((p) => p.isAvailable && !inCartIds.has(p.id));
    const drinks = candidates.filter((p) => isDrinkProduct(p));
    const extras = candidates.filter((p) => isExtraProduct(p));
    const prioritized = !hasDrink ? [...drinks, ...extras] : [...extras, ...drinks];
    return prioritized.slice(0, 3);
  }, [allProducts, cartItems]);

  const modalPairingSuggestions = useMemo(() => {
    if (!selectedProductForModal) return [];
    const targetIsDrink = isDrinkProduct(selectedProductForModal);
    const candidates = allProducts.filter(
      (p) => p.isAvailable && p.id !== selectedProductForModal.id
    );
    const matches = targetIsDrink
      ? candidates.filter((p) => !isDrinkProduct(p))
      : candidates.filter((p) => isDrinkProduct(p) || isExtraProduct(p));
    return matches.slice(0, 2);
  }, [allProducts, selectedProductForModal]);

  useEffect(() => {
    if (!activeCategoryId && filteredSections.length > 0) {
      setActiveCategoryId(filteredSections[0].category.id);
    }
  }, [filteredSections, activeCategoryId]);

  // Scroll-spy synced cleanly with Header (64px) + CategoryBar (54px) = 118px
  useEffect(() => {
    if (filteredSections.length === 0 || searchQuery.trim()) return;

    let rafId = 0;
    const updateActiveFromScroll = () => {
      rafId = 0;
      const threshold = 164;
      let currentId = filteredSections[0].category.id;

      for (const { category } of filteredSections) {
        const el = sectionRefs.current[category.id];
        if (!el) continue;
        if (el.getBoundingClientRect().top <= threshold) {
          currentId = category.id;
        }
      }

      const nearBottom =
        window.innerHeight + window.scrollY >= document.documentElement.scrollHeight - 40;
      if (nearBottom) {
        currentId = filteredSections[filteredSections.length - 1].category.id;
      }

      setActiveCategoryId((prev) => (prev === currentId ? prev : currentId));
    };

    const onScroll = () => {
      if (!rafId) {
        rafId = window.requestAnimationFrame(updateActiveFromScroll);
      }
    };

    updateActiveFromScroll();
    window.addEventListener('scroll', onScroll, { passive: true });
    return () => {
      window.removeEventListener('scroll', onScroll);
      if (rafId) window.cancelAnimationFrame(rafId);
    };
  }, [filteredSections, searchQuery]);

  const handleSelectCategory = (catId: string) => {
    setActiveCategoryId(catId);
    const el = sectionRefs.current[catId];
    if (el) {
      const top = el.getBoundingClientRect().top + window.scrollY - 134;
      window.scrollTo({ top: Math.max(0, top), behavior: 'smooth' });
    }
  };

  const handleCheckout = async (
    customerName: string,
    paymentMethod: 'QRIS' | 'CASH',
    manualTableNumber?: string,
    orderNotes?: string
  ) => {
    await submitOrder(cartItems, customerName, paymentMethod, manualTableNumber, orderNotes);
    clearCart();
  };

  const getCartQty = (productId: string) =>
    cartItems.find((i) => i.product.id === productId)?.quantity || 0;

  const isSearchMode = searchQuery.trim().length > 0;
  const topSignatureId = featuredProducts[0]?.id || null;

  return (
    <div className="min-h-screen flex flex-col canvas-grain text-arang-900 font-sans">
      {/* Airy Translucent Top Masthead (Zero Overlap) */}
      <Header
        tableNumber={tableNumber}
        orderType={orderType}
        onOrderTypeChange={setOrderType}
        activeOrderNumber={activeOrder?.orderNumber || null}
        activeOrderStatus={activeOrder?.orderStatus}
        cartCount={totalCount}
        cartTotal={totalPrice}
        pulseCount={pulseCount}
        onOpenOrderTracking={() => setIsTrackingModalOpen(true)}
        onOpenCart={() => setIsCartOpen(true)}
      />

      {/* Compact Food-First Restaurant Ordering Header */}
      <HeroSection
        tableNumber={tableNumber}
        orderType={orderType}
        featuredProducts={featuredProducts}
        isLoading={isLoading}
        getCartQty={getCartQty}
        onSelectFeatured={(p) => setSelectedProductForModal(p)}
        onQuickAdd={(p) => addToCart(p, 1, '')}
        onUpdateQuantity={updateQuantity}
      />

      {/* Sticky Category Rail (stays pinned at y=64px) */}
      <div id="menu-catalog" aria-hidden="true" />
      {categories.length > 0 && (
        <CategoryBar
          categories={
            filteredSections.length > 0
              ? filteredSections.map((s) => s.category)
              : categories
          }
          activeCategoryId={activeCategoryId}
          onSelectCategory={handleSelectCategory}
          searchQuery={searchQuery}
          onSearchChange={setSearchQuery}
          quickFilter={quickFilter}
          onQuickFilterChange={setQuickFilter}
        />
      )}

      {/* Full-Width Editorial Menu Workspace (NO Always-Visible Desktop Sidebar) */}
      <main
        className={`flex-1 w-full max-w-6xl mx-auto px-4 sm:px-6 pt-6 sm:pt-8 ${
          totalCount > 0 ? 'pb-28' : 'pb-16'
        }`}
      >
        {/* Active Filter Pill Banner */}
        {quickFilter !== 'all' && !isLoading && (
          <div className="mb-6 flex items-center justify-between gap-3 px-4 py-2.5 rounded-xl bg-nasi-50 border border-nasi-200">
            <p className="text-xs font-semibold text-arang-700">
              Menampilkan:{' '}
              <strong className="text-arang-900">
                {quickFilter === 'available' ? 'Menu tersedia hari ini' : 'Menu hemat ≤ Rp20.000'}
              </strong>
            </p>
            <button
              type="button"
              onClick={() => setQuickFilter('all')}
              className="inline-flex items-center gap-1 text-xs font-bold text-sambal-600 hover:underline"
            >
              <X className="w-3.5 h-3.5" />
              <span>Reset filter</span>
            </button>
          </div>
        )}

        <div className="space-y-10 sm:space-y-12">
          {isLoading ? (
            <div aria-label="Memuat menu" className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
              {Array.from({ length: 6 }).map((_, i) => (
                <div
                  key={i}
                  className="rounded-[16px] bg-nasi-50 border border-nasi-200 p-4 flex items-center justify-between gap-4"
                >
                  <div className="flex-1 space-y-2.5">
                    <div className="h-4 w-3/4 rounded-ticket skeleton-sheen" />
                    <div className="h-3 w-full rounded-ticket skeleton-sheen" />
                    <div className="h-4 w-20 rounded-ticket skeleton-sheen" />
                  </div>
                  <div className="w-[88px] h-[88px] rounded-full skeleton-sheen shrink-0" />
                </div>
              ))}
            </div>
          ) : loadError ? (
            <div className="rounded-[20px] bg-nasi-50 border border-nasi-200 shadow-paper p-8 sm:p-12 text-center flex flex-col items-center gap-4">
              <EmptyPlateIllustration className="w-24 h-24" />
              <div className="space-y-1.5">
                <h2 className="font-display text-2xl text-arang-900">
                  Dapur lagi susah dihubungi
                </h2>
                <p className="text-xs sm:text-sm text-arang-500 max-w-sm mx-auto leading-relaxed">
                  {loadError}
                </p>
              </div>
              <button
                type="button"
                onClick={reload}
                className="press-tactile min-h-[44px] inline-flex items-center gap-2 px-5 py-2.5 rounded-full bg-sambal-600 hover:bg-sambal-700 text-nasi-50 text-xs font-bold shadow-press"
              >
                <RefreshCw className="w-4 h-4" />
                <span>Coba lagi</span>
              </button>
            </div>
          ) : isSearchMode ? (
            <section aria-label="Hasil pencarian" className="space-y-5">
              <div className="flex items-end justify-between gap-3 pb-3 border-b border-nasi-200">
                <div>
                  <span className="font-mono text-[10px] font-bold uppercase tracking-[0.16em] text-kremes-700">
                    Hasil Pencarian
                  </span>
                  <h2 className="font-display text-2xl sm:text-3xl text-arang-900 mt-0.5">
                    “{searchQuery.trim()}”
                  </h2>
                </div>
                <button
                  type="button"
                  onClick={() => setSearchQuery('')}
                  className="press-tactile inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full bg-nasi-50 border border-nasi-300 text-xs font-bold text-arang-700 hover:text-arang-900"
                >
                  <X className="w-3.5 h-3.5" />
                  <span>Reset</span>
                </button>
              </div>

              {isSearching ? (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                  {Array.from({ length: 3 }).map((_, idx) => (
                    <div
                      key={idx}
                      className="rounded-[16px] bg-nasi-50 border border-nasi-200 p-4 flex items-center justify-between gap-4"
                    >
                      <div className="flex-1 space-y-2">
                        <div className="h-4 w-2/3 rounded-ticket skeleton-sheen" />
                        <div className="h-4 w-20 rounded-ticket skeleton-sheen" />
                      </div>
                      <div className="w-[84px] h-[84px] rounded-full skeleton-sheen shrink-0" />
                    </div>
                  ))}
                </div>
              ) : filteredSearchResults && filteredSearchResults.length > 0 ? (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                  {filteredSearchResults.map((product) => (
                    <ProductCard
                      key={product.id}
                      product={product}
                      cartQuantity={getCartQty(product.id)}
                      variant="row"
                      isTopSignature={product.id === topSignatureId}
                      onSelectProduct={(p) => setSelectedProductForModal(p)}
                      onQuickAdd={(p) => addToCart(p, 1, '')}
                      onUpdateQuantity={updateQuantity}
                    />
                  ))}
                </div>
              ) : (
                <div className="rounded-[20px] bg-nasi-50 border border-nasi-200 p-10 text-center flex flex-col items-center gap-3">
                  <EmptyPlateIllustration className="w-20 h-20" />
                  <div className="space-y-1">
                    <h3 className="font-display text-xl text-arang-900">
                      Belum ketemu yang itu
                    </h3>
                    <p className="text-xs text-arang-500 max-w-xs mx-auto">
                      Coba cari kata lain seperti ayam, bebek, es teh, atau lihat semua menu dapur.
                    </p>
                  </div>
                  <button
                    type="button"
                    onClick={() => {
                      setSearchQuery('');
                      setQuickFilter('all');
                    }}
                    className="press-tactile mt-1 px-4 py-2 rounded-full bg-arang-900 text-nasi-50 text-xs font-bold"
                  >
                    Lihat semua menu
                  </button>
                </div>
              )}
            </section>
          ) : filteredSections.length === 0 ? (
            <div className="rounded-[20px] bg-nasi-50 border border-nasi-200 p-10 text-center flex flex-col items-center gap-3">
              <EmptyPlateIllustration className="w-20 h-20" />
              <h3 className="font-display text-xl text-arang-900">
                Belum ada menu untuk filter ini
              </h3>
              <button
                type="button"
                onClick={() => setQuickFilter('all')}
                className="press-tactile px-4 py-2 rounded-full bg-arang-900 text-nasi-50 text-xs font-bold"
              >
                Tampilkan semua menu
              </button>
            </div>
          ) : (
            filteredSections.map(({ category, products }, sectionIndex) => {
              const useTray = isTrayCategory(category.name);

              return (
                <section
                  key={category.id}
                  data-section-id={category.id}
                  ref={(el) => {
                    sectionRefs.current[category.id] = el;
                  }}
                  aria-labelledby={`cat-heading-${category.id}`}
                  className="space-y-5 scroll-mt-[132px]"
                >
                  {/* Section Editorial Header */}
                  <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-2 pb-3 border-b border-nasi-300/70">
                    <div>
                      <div className="flex items-center gap-2">
                        <span className="font-mono text-[11px] font-bold text-kremes-700 tracking-wider">
                          {String(sectionIndex + 1).padStart(2, '0')}
                        </span>
                        <span className="w-4 h-px bg-kremes-400" aria-hidden="true" />
                        <span className="font-mono text-[10px] uppercase tracking-[0.14em] text-arang-500 tabular-nums">
                          {products.length} sajian
                        </span>
                      </div>
                      <h2
                        id={`cat-heading-${category.id}`}
                        className="font-display text-[28px] sm:text-[34px] leading-[1.08] text-arang-900 mt-1"
                      >
                        {category.name}
                      </h2>
                    </div>
                    <p className="text-xs sm:text-[13px] text-arang-500 max-w-md sm:text-right">
                      {category.description?.trim() || getCategoryKitchenNote(category.name)}
                    </p>
                  </div>

                  {/* Full-Width Responsive Culinary Grids */}
                  {useTray ? (
                    <div className={getTrayGridColsClass(products.length)}>
                      {products.map((product) => (
                        <ProductCard
                          key={product.id}
                          product={product}
                          cartQuantity={getCartQty(product.id)}
                          variant="tray"
                          onSelectProduct={(p) => setSelectedProductForModal(p)}
                          onQuickAdd={(p) => addToCart(p, 1, '')}
                          onUpdateQuantity={updateQuantity}
                        />
                      ))}
                    </div>
                  ) : (
                    <div className={getMainGridColsClass(products.length)}>
                      {products.map((product) => (
                        <ProductCard
                          key={product.id}
                          product={product}
                          cartQuantity={getCartQty(product.id)}
                          variant="row"
                          isTopSignature={product.id === topSignatureId}
                          onSelectProduct={(p) => setSelectedProductForModal(p)}
                          onQuickAdd={(p) => addToCart(p, 1, '')}
                          onUpdateQuantity={updateQuantity}
                        />
                      ))}
                    </div>
                  )}
                </section>
              );
            })
          )}
        </div>
      </main>

      {/* Clean Light Editorial Footer */}
      <footer className="border-t border-nasi-200 bg-nasi-50 py-8 px-4">
        <div className="max-w-6xl mx-auto flex flex-col sm:flex-row items-center justify-between gap-4 text-center sm:text-left">
          <AromaLockup variant="light" size="sm" showSubtitle />
          <div className="space-y-0.5">
            <p className="text-xs font-semibold text-arang-700">
              Ruko Puri Cempaka Blok R1 No. 10, Panancangan, Cipocok Jaya
            </p>
            <p className="font-mono text-[10px] uppercase tracking-[0.14em] text-arang-500">
              Kota Serang, Banten &middot; Goreng Hangat Setiap Hari
            </p>
          </div>
        </div>
      </footer>

      {/* Floating Nota Command Dock (Mobile & Desktop — hidden while drawer is open) */}
      {!isCartOpen && (
        <NotaDock
          items={cartItems}
          totalCount={totalCount}
          totalPrice={totalPrice}
          pulseCount={pulseCount}
          onOpenNota={() => setIsCartOpen(true)}
        />
      )}

      {/* Dish Detail & Customization Modal */}
      <ProductDetailModal
        product={selectedProductForModal}
        pairingSuggestions={modalPairingSuggestions}
        getCartQty={getCartQty}
        onClose={() => setSelectedProductForModal(null)}
        onAddToCart={addToCart}
      />

      {/* Slide-Over Nota & Checkout Drawer (All Viewports) */}
      <CartDrawer
        isOpen={isCartOpen}
        onClose={() => setIsCartOpen(false)}
        items={cartItems}
        pairingSuggestions={cartPairingSuggestions}
        orderType={orderType}
        onOrderTypeChange={setOrderType}
        tableNumber={tableNumber}
        onQuickAddPairing={(p) => addToCart(p, 1, '')}
        onUpdateQuantity={updateQuantity}
        onUpdateNotes={updateItemNotes}
        onRemoveItem={removeItem}
        onClearCart={clearCart}
        onCheckout={handleCheckout}
      />

      {/* Kitchen Ticket Order Tracking & Manual Lookup */}
      {isTrackingModalOpen && (
        <OrderTrackingModal
          order={activeOrder}
          onClose={() => setIsTrackingModalOpen(false)}
          onLookupOrder={lookupOrder}
          onClearActiveOrder={clearActiveOrder}
          onReorder={(ord) => {
            const added = reorderFromOrder(ord, allProducts);
            if (added > 0) setIsCartOpen(true);
          }}
        />
      )}
    </div>
  );
};
