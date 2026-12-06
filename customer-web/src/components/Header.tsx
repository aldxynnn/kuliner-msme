import React from 'react';
import { ReceiptText, ShoppingBag, Utensils, Receipt } from 'lucide-react';
import { OrderStatus, OrderType } from '../types';
import { AromaLockup } from './brand/AromaBrand';
import { formatRupiah, formatTableLabel, formatTableStub } from '../utils/format';

interface HeaderProps {
  tableNumber: string | null;
  orderType: OrderType;
  onOrderTypeChange: (type: OrderType) => void;
  activeOrderNumber: string | null;
  activeOrderStatus?: OrderStatus;
  cartCount: number;
  cartTotal: number;
  pulseCount: number;
  onOpenOrderTracking: () => void;
  onOpenCart: () => void;
}

const getCompactStatusLabel = (status?: OrderStatus): string => {
  switch (status) {
    case 'MENUNGGU_PEMBAYARAN':
      return 'Belum bayar';
    case 'MENUNGGU_DIPROSES':
      return 'Antre';
    case 'DIPROSES':
      return 'Digoreng';
    case 'SIAP_DISAJIKAN':
      return 'Siap saji';
    case 'SELESAI':
      return 'Selesai';
    case 'DIBATALKAN':
      return 'Batal';
    default:
      return 'Lacak';
  }
};

const getStatusDotClass = (status?: OrderStatus): string => {
  switch (status) {
    case 'MENUNGGU_PEMBAYARAN':
      return 'bg-kremes-600';
    case 'MENUNGGU_DIPROSES':
      return 'bg-blirik-600';
    case 'DIPROSES':
      return 'bg-sambal-600';
    case 'SIAP_DISAJIKAN':
      return 'bg-daun-600';
    case 'DIBATALKAN':
      return 'bg-cabai-800';
    default:
      return 'bg-daun-600';
  }
};

export const Header: React.FC<HeaderProps> = ({
  tableNumber,
  orderType,
  onOrderTypeChange,
  activeOrderNumber,
  activeOrderStatus,
  cartCount,
  cartTotal,
  pulseCount,
  onOpenOrderTracking,
  onOpenCart,
}) => {
  const tableStub = formatTableStub(tableNumber);
  const tableLabel = formatTableLabel(tableNumber);

  return (
    <header className="sticky top-0 z-40 h-[64px] bg-nasi-50/95 backdrop-blur-md border-b border-nasi-200">
      <div className="max-w-6xl mx-auto px-3 md:px-6 h-full flex items-center justify-between gap-1.5 md:gap-3">
        {/* Bespoke TAMPAH Brand Lockup (Light variant matching airy warm masthead) */}
        <a
          href="#top"
          aria-label="Aroma Ayam Goreng Lengkuas"
          className="inline-flex items-center min-w-0 focus:outline-none focus-visible:ring-2 focus-visible:ring-sambal-600 rounded-sm shrink-0"
        >
          <AromaLockup variant="light" size="sm" showSubtitle={false} className="md:hidden" />
          <AromaLockup variant="light" size="md" showSubtitle className="hidden md:inline-flex" />
        </a>

        {/* Dining Context Switch (Single source of truth in top navbar across all viewports) */}
        <div
          role="group"
          aria-label="Pilih cara makan"
          className="flex items-center gap-0.5 md:gap-1 p-0.5 md:p-1 rounded-full bg-nasi-100 border border-nasi-200 shrink-0"
        >
          <button
            type="button"
            onClick={() => onOrderTypeChange('DINE_IN')}
            aria-pressed={orderType === 'DINE_IN'}
            className={`px-2 md:px-3.5 py-1 md:py-1.5 rounded-full text-[11px] md:text-xs font-bold inline-flex items-center gap-1 md:gap-1.5 transition-colors whitespace-nowrap ${
              orderType === 'DINE_IN'
                ? 'bg-nasi-50 text-arang-900 shadow-sm border border-nasi-200'
                : 'text-arang-500 hover:text-arang-900 border border-transparent'
            }`}
          >
            <Utensils className="hidden md:block w-3.5 h-3.5 text-sambal-600 shrink-0" />
            <span className="md:hidden">{tableStub ? tableStub : 'Di sini'}</span>
            <span className="hidden md:inline">
              {tableLabel ? `Makan di sini · ${tableLabel}` : 'Makan di sini'}
            </span>
          </button>
          <button
            type="button"
            onClick={() => onOrderTypeChange('TAKE_AWAY')}
            aria-pressed={orderType === 'TAKE_AWAY'}
            className={`px-2 md:px-3.5 py-1 md:py-1.5 rounded-full text-[11px] md:text-xs font-bold inline-flex items-center gap-1 md:gap-1.5 transition-colors whitespace-nowrap ${
              orderType === 'TAKE_AWAY'
                ? 'bg-nasi-50 text-arang-900 shadow-sm border border-nasi-200'
                : 'text-arang-500 hover:text-arang-900 border border-transparent'
            }`}
          >
            <ShoppingBag className="hidden md:block w-3.5 h-3.5 text-sambal-600 shrink-0" />
            <span className="md:hidden">Bungkus</span>
            <span className="hidden md:inline">Bawa pulang</span>
          </button>
        </div>

        {/* Right Actions: Ticket Tracking + Nota Drawer Trigger */}
        <div className="flex items-center gap-1.5 md:gap-2 shrink-0">
          {/* Active Ticket or Order Lookup Trigger */}
          <button
            type="button"
            onClick={onOpenOrderTracking}
            aria-label={activeOrderNumber ? `Lihat status pesanan ${activeOrderNumber}` : 'Lacak tiket pesanan'}
            className={`press-tactile inline-flex items-center gap-1.5 md:gap-2 h-[34px] md:h-[38px] px-2.5 md:px-3 rounded-full border text-xs font-bold transition-colors ${
              activeOrderNumber
                ? 'bg-kremes-100 hover:bg-kremes-200/70 border-kremes-400/60 text-arang-900'
                : 'bg-nasi-100 hover:bg-nasi-200/70 border-nasi-200 text-arang-700'
            }`}
          >
            {activeOrderNumber ? (
              <>
                <span className="relative flex h-2 w-2 shrink-0">
                  {activeOrderStatus !== 'SELESAI' && activeOrderStatus !== 'DIBATALKAN' && (
                    <span
                      className={`animate-ping absolute inline-flex h-full w-full rounded-full opacity-75 ${getStatusDotClass(
                        activeOrderStatus
                      )}`}
                    />
                  )}
                  <span
                    className={`relative inline-flex rounded-full h-2 w-2 ${getStatusDotClass(
                      activeOrderStatus
                    )}`}
                  />
                </span>
                <span className="font-mono text-[11px] font-bold uppercase tracking-wide">
                  {getCompactStatusLabel(activeOrderStatus)}
                </span>
              </>
            ) : (
              <>
                <ReceiptText className="w-3.5 h-3.5 text-arang-500 shrink-0" />
                <span className="hidden md:inline">Lacak tiket</span>
              </>
            )}
          </button>

          {/* Nota Trigger (Opens Slide-Over Drawer on ALL screen sizes) */}
          <button
            type="button"
            onClick={onOpenCart}
            aria-label={cartCount > 0 ? `Buka nota, ${cartCount} porsi` : 'Buka nota pesanan'}
            className={`press-tactile inline-flex items-center gap-1.5 md:gap-2 h-[34px] md:h-[38px] pl-2.5 pr-3 md:pl-3 md:pr-3.5 rounded-full font-bold text-xs transition-colors ${
              cartCount > 0
                ? 'bg-sambal-600 hover:bg-sambal-700 text-nasi-50 shadow-press'
                : 'bg-nasi-50 hover:bg-nasi-100 border border-nasi-300 text-arang-900'
            }`}
          >
            {cartCount > 0 ? (
              <>
                <span
                  key={pulseCount}
                  className="animate-split-flap inline-flex items-center justify-center min-w-[20px] h-[20px] px-1.5 rounded-full bg-nasi-50 text-sambal-700 font-mono text-[11px] font-bold tabular-nums"
                >
                  {cartCount}
                </span>
                <span className="hidden md:inline font-mono text-xs font-bold tabular-nums">
                  {formatRupiah(cartTotal)}
                </span>
                <span className="md:hidden">Nota</span>
              </>
            ) : (
              <>
                <Receipt className="w-3.5 h-3.5 text-sambal-600" />
                <span>Nota</span>
              </>
            )}
          </button>
        </div>
      </div>
    </header>
  );
};
