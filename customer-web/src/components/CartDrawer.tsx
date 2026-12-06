import React, { useEffect, useState } from 'react';
import {
  X,
  Trash2,
  Plus,
  Minus,
  QrCode,
  Banknote,
  ArrowRight,
  Loader2,
  MapPin,
  User,
  AlertCircle,
  Check,
  Utensils,
  ShoppingBag,
  Sparkles,
  PencilLine,
} from 'lucide-react';
import { CartItem, OrderType, PaymentMethod, Product } from '../types';
import { formatRupiah, formatTableLabel } from '../utils/format';
import { EmptyPlateIllustration, PerforationDivider, Plate } from './brand/AromaBrand';

interface CartDrawerProps {
  isOpen: boolean;
  onClose: () => void;
  items: CartItem[];
  pairingSuggestions: Product[];
  orderType: OrderType;
  onOrderTypeChange: (type: OrderType) => void;
  tableNumber: string | null;
  onQuickAddPairing: (product: Product) => void;
  onUpdateQuantity: (productId: string, quantity: number) => void;
  onUpdateNotes: (productId: string, notes: string) => void;
  onRemoveItem: (productId: string) => void;
  onClearCart: () => void;
  onCheckout: (
    customerName: string,
    paymentMethod: PaymentMethod,
    manualTableNumber?: string,
    orderNotes?: string
  ) => Promise<void>;
}

export const CartDrawer: React.FC<CartDrawerProps> = ({
  isOpen,
  onClose,
  items,
  pairingSuggestions,
  orderType,
  onOrderTypeChange,
  tableNumber,
  onQuickAddPairing,
  onUpdateQuantity,
  onUpdateNotes,
  onRemoveItem,
  onClearCart,
  onCheckout,
}) => {
  const [customerName, setCustomerName] = useState('');
  const [paymentMethod, setPaymentMethod] = useState<PaymentMethod>('QRIS');
  const [manualTable, setManualTable] = useState('');
  const [editingNoteId, setEditingNoteId] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  useEffect(() => {
    if (!isOpen) return;
    setErrorMsg(null);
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
  }, [isOpen, onClose]);

  if (!isOpen) return null;

  const totalItems = items.reduce((acc, i) => acc + i.quantity, 0);
  const total = items.reduce((acc, i) => acc + i.product.price * i.quantity, 0);
  const tableLabel = formatTableLabel(tableNumber);

  const handleProcessCheckout = async () => {
    setErrorMsg(null);
    if (items.length === 0) return;

    if (orderType === 'DINE_IN' && !tableNumber && !manualTable.trim()) {
      setErrorMsg('Isi nomor meja dulu ya untuk pesanan makan di sini.');
      return;
    }

    try {
      setIsSubmitting(true);
      await onCheckout(
        customerName.trim() || 'Pelanggan AROMA',
        paymentMethod,
        tableNumber || manualTable.trim()
      );
      onClose();
    } catch (err: any) {
      setErrorMsg(err.message || 'Gagal mengirim pesanan ke dapur. Coba lagi sebentar.');
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="cart-drawer-title"
      onClick={onClose}
      className="fixed inset-0 z-50 bg-arang-900/55 backdrop-blur-[2px] flex items-end sm:items-stretch sm:justify-end animate-desis-fade"
    >
      <div
        onClick={(e) => e.stopPropagation()}
        className="bg-nasi-50 w-full sm:max-w-[460px] h-[92vh] sm:h-full rounded-t-[24px] sm:rounded-none sm:border-l border-nasi-200 flex flex-col shadow-dock overflow-hidden animate-desis-sheet sm:animate-desis-drawer-right"
      >
        {/* Bright Refined Paper Header */}
        <div className="px-5 py-4 bg-nasi-50 border-b border-nasi-200 flex items-center justify-between gap-3 shrink-0">
          <div className="min-w-0">
            <div className="flex items-center gap-2">
              <h2
                id="cart-drawer-title"
                className="font-display text-2xl text-arang-900 leading-none"
              >
                Nota Pesanan
              </h2>
              {totalItems > 0 && (
                <span className="font-mono text-[10px] font-bold px-2.5 py-0.5 rounded-full bg-sambal-100 text-sambal-700 tabular-nums">
                  {totalItems} porsi
                </span>
              )}
            </div>
            <p className="font-mono text-[10px] uppercase tracking-[0.14em] text-arang-500 truncate mt-1">
              {orderType === 'DINE_IN'
                ? `Makan di sini${tableLabel ? ` · ${tableLabel}` : ''}`
                : 'Bawa pulang'}
            </p>
          </div>

          <div className="flex items-center gap-1.5 shrink-0">
            {items.length > 0 && (
              <button
                type="button"
                onClick={onClearCart}
                className="h-9 px-3 rounded-full text-[11px] font-bold text-arang-500 hover:text-cabai-800 hover:bg-cabai-100 transition-colors"
              >
                Kosongkan
              </button>
            )}
            <button
              type="button"
              onClick={onClose}
              aria-label="Tutup nota"
              className="press-tactile w-9 h-9 rounded-full bg-nasi-100 hover:bg-nasi-200 border border-nasi-200 text-arang-900 flex items-center justify-center"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
        </div>

        {items.length === 0 ? (
          <div className="flex-1 p-8 text-center flex flex-col items-center justify-center gap-4">
            <EmptyPlateIllustration className="w-24 h-24" />
            <div className="space-y-1.5">
              <p className="font-display text-2xl text-arang-900">Nota masih kosong</p>
              <p className="text-xs sm:text-sm text-arang-500 leading-relaxed max-w-xs mx-auto">
                Pilih ayam goreng lengkuas, minuman segar, atau pelengkap dari menu untuk mulai
                mencatat pesananmu.
              </p>
            </div>
            <button
              type="button"
              onClick={onClose}
              className="press-tactile mt-1 px-5 py-2.5 rounded-full bg-sambal-600 hover:bg-sambal-700 text-nasi-50 text-xs font-bold shadow-press"
            >
              Pilih menu dulu
            </button>
          </div>
        ) : (
          <div className="flex flex-col flex-1 min-h-0">
            <div className="p-5 space-y-5 flex-1 min-h-0 overflow-y-auto">
              {/* Inline Error Banner */}
              {errorMsg && (
                <div
                  role="alert"
                  className="p-3 rounded-xl bg-cabai-100 border border-cabai-200 text-cabai-800 text-xs font-semibold flex items-start gap-2 leading-relaxed"
                >
                  <AlertCircle className="w-4 h-4 shrink-0 mt-0.5" />
                  <span>{errorMsg}</span>
                </div>
              )}

              {/* Order Mode Segmented Control */}
              <div
                role="group"
                aria-label="Ubah cara makan"
                className="grid grid-cols-2 gap-1 p-1 rounded-full bg-nasi-100 border border-nasi-200"
              >
                <button
                  type="button"
                  onClick={() => onOrderTypeChange('DINE_IN')}
                  aria-pressed={orderType === 'DINE_IN'}
                  className={`min-h-[38px] px-3 py-1.5 rounded-full text-xs font-bold inline-flex items-center justify-center gap-1.5 transition-colors ${
                    orderType === 'DINE_IN'
                      ? 'bg-nasi-50 text-arang-900 shadow-sm border border-nasi-200'
                      : 'text-arang-500 hover:text-arang-900 border border-transparent'
                  }`}
                >
                  <Utensils className="w-3.5 h-3.5 text-sambal-600 shrink-0" />
                  <span>Makan di sini</span>
                </button>
                <button
                  type="button"
                  onClick={() => onOrderTypeChange('TAKE_AWAY')}
                  aria-pressed={orderType === 'TAKE_AWAY'}
                  className={`min-h-[38px] px-3 py-1.5 rounded-full text-xs font-bold inline-flex items-center justify-center gap-1.5 transition-colors ${
                    orderType === 'TAKE_AWAY'
                      ? 'bg-nasi-50 text-arang-900 shadow-sm border border-nasi-200'
                      : 'text-arang-500 hover:text-arang-900 border border-transparent'
                  }`}
                >
                  <ShoppingBag className="w-3.5 h-3.5 text-sambal-600 shrink-0" />
                  <span>Bawa pulang</span>
                </button>
              </div>

              {/* Cart Items List with Inline Note Editing */}
              <div className="divide-y divide-nasi-200">
                {items.map((item) => {
                  const isEditingNote = editingNoteId === item.product.id;
                  return (
                    <div key={item.product.id} className="py-3.5 first:pt-0 space-y-2.5">
                      <div className="flex gap-3 items-start">
                        <Plate
                          image={item.product.image}
                          alt={item.product.name}
                          sizeClass="w-12 h-12"
                          ringClass="ring-2 ring-nasi-50 border border-nasi-300"
                        />

                        <div className="flex-1 min-w-0">
                          <h4 className="font-bold text-sm text-arang-900 leading-snug line-clamp-2">
                            {item.product.name}
                          </h4>
                          <p className="font-mono text-[11px] text-arang-500 mt-0.5 tabular-nums">
                            {formatRupiah(item.product.price)} / porsi
                          </p>
                          {item.notes && !isEditingNote && (
                            <p className="text-[11px] italic text-arang-700 bg-nasi-100 border-l-2 border-kremes-400 px-2 py-0.5 mt-1.5 line-clamp-2">
                              “{item.notes}”
                            </p>
                          )}
                        </div>

                        <button
                          type="button"
                          onClick={() => onRemoveItem(item.product.id)}
                          aria-label={`Hapus ${item.product.name}`}
                          className="w-8 h-8 rounded-full text-arang-400 hover:text-cabai-800 hover:bg-cabai-100 flex items-center justify-center transition-colors shrink-0"
                        >
                          <Trash2 className="w-3.5 h-3.5" />
                        </button>
                      </div>

                      {isEditingNote && (
                        <div className="pl-15 flex items-center gap-2">
                          <input
                            type="text"
                            autoFocus
                            value={item.notes || ''}
                            onChange={(e) => onUpdateNotes(item.product.id, e.target.value)}
                            onKeyDown={(e) => {
                              if (e.key === 'Enter') setEditingNoteId(null);
                            }}
                            placeholder="Misal: sambal dipisah, es sedikit..."
                            className="flex-1 px-3 py-1.5 rounded-lg border border-nasi-300 bg-white text-xs text-arang-900 focus:outline-none focus:border-arang-900"
                          />
                          <button
                            type="button"
                            onClick={() => setEditingNoteId(null)}
                            className="px-2.5 py-1.5 rounded-lg bg-arang-900 text-nasi-50 text-[11px] font-bold"
                          >
                            Simpan
                          </button>
                        </div>
                      )}

                      <div className="flex items-center justify-between pl-14">
                        <div className="flex items-center gap-2">
                          <span className="font-mono font-bold text-xs text-arang-900 tabular-nums">
                            {formatRupiah(item.product.price * item.quantity)}
                          </span>
                          <button
                            type="button"
                            onClick={() =>
                              setEditingNoteId(isEditingNote ? null : item.product.id)
                            }
                            className="inline-flex items-center gap-1 text-[11px] font-semibold text-arang-500 hover:text-sambal-600 transition-colors"
                          >
                            <PencilLine className="w-3 h-3" />
                            <span>{item.notes ? 'Ubah catatan' : 'Catatan'}</span>
                          </button>
                        </div>

                        <div className="inline-flex items-center gap-1 bg-nasi-100 border border-nasi-200 rounded-full p-0.5">
                          <button
                            type="button"
                            onClick={() => onUpdateQuantity(item.product.id, item.quantity - 1)}
                            aria-label="Kurangi jumlah"
                            className="press-tactile w-7 h-7 flex items-center justify-center text-arang-900 hover:bg-nasi-200 rounded-full transition-colors"
                          >
                            <Minus className="w-3 h-3" />
                          </button>
                          <span className="w-6 text-center font-mono text-xs font-bold text-arang-900 tabular-nums">
                            {item.quantity}
                          </span>
                          <button
                            type="button"
                            onClick={() => onUpdateQuantity(item.product.id, item.quantity + 1)}
                            aria-label="Tambah jumlah"
                            className="press-tactile w-7 h-7 flex items-center justify-center bg-arang-900 text-kremes-400 hover:bg-arang-800 rounded-full transition-colors"
                          >
                            <Plus className="w-3 h-3" />
                          </button>
                        </div>
                      </div>
                    </div>
                  );
                })}
              </div>

              {/* Smart Pairing Strip (real available items not yet in cart) */}
              {pairingSuggestions.length > 0 && (
                <div className="p-3.5 rounded-2xl bg-nasi-100/80 border border-nasi-200 space-y-2.5">
                  <div className="flex items-center gap-1.5">
                    <Sparkles className="w-3.5 h-3.5 text-kremes-600" />
                    <span className="font-mono text-[10px] font-bold uppercase tracking-[0.14em] text-arang-700">
                      Lengkapi mejamu
                    </span>
                  </div>
                  <div className="space-y-2">
                    {pairingSuggestions.slice(0, 2).map((pair) => (
                      <div
                        key={pair.id}
                        className="flex items-center justify-between gap-2.5 bg-nasi-50 rounded-xl p-2 border border-nasi-200/80"
                      >
                        <div className="flex items-center gap-2.5 min-w-0">
                          <Plate
                            image={pair.image}
                            alt={pair.name}
                            sizeClass="w-9 h-9"
                            ringClass="ring-2 ring-nasi-50 border border-nasi-300"
                          />
                          <div className="min-w-0">
                            <p className="text-xs font-bold text-arang-900 truncate">
                              {pair.name}
                            </p>
                            <p className="font-mono text-[11px] font-bold text-kremes-700 tabular-nums">
                              {formatRupiah(pair.price)}
                            </p>
                          </div>
                        </div>
                        <button
                          type="button"
                          onClick={() => onQuickAddPairing(pair)}
                          className="press-tactile h-8 px-3 rounded-full bg-nasi-100 hover:bg-sambal-600 hover:text-nasi-50 border border-nasi-200 text-arang-900 font-bold text-[11px] inline-flex items-center gap-1 shrink-0 transition-colors"
                        >
                          <Plus className="w-3 h-3" />
                          <span>Tambah</span>
                        </button>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              <PerforationDivider notchBgClass="bg-nasi-50" />

              {/* Customer Details & Payment Method */}
              <div className="space-y-4">
                <p className="font-mono text-[10px] font-bold text-arang-500 uppercase tracking-[0.16em]">
                  Detail Pemesan &amp; Pembayaran
                </p>

                {orderType === 'DINE_IN' && tableLabel && (
                  <div className="px-3.5 py-2.5 rounded-xl bg-daun-100 border border-daun-200 flex items-center gap-2.5 text-xs font-semibold text-daun-700">
                    <span className="w-5 h-5 rounded-full bg-daun-600 text-nasi-50 flex items-center justify-center shrink-0">
                      <Check className="w-3 h-3" />
                    </span>
                    <span>
                      Meja terdeteksi:{' '}
                      <strong className="font-mono font-bold text-arang-900">{tableLabel}</strong>
                    </span>
                  </div>
                )}

                {orderType === 'DINE_IN' && !tableNumber && (
                  <div className="space-y-1.5">
                    <label
                      htmlFor="drawer-manual-table"
                      className="text-xs font-bold text-arang-900 flex items-center gap-1.5"
                    >
                      <MapPin className="w-3.5 h-3.5 text-sambal-600" />
                      <span>Nomor meja</span>
                      <span className="text-cabai-800">*</span>
                    </label>
                    <input
                      id="drawer-manual-table"
                      type="text"
                      placeholder="Contoh: 1 atau Meja 1"
                      value={manualTable}
                      onChange={(e) => {
                        setManualTable(e.target.value);
                        if (errorMsg) setErrorMsg(null);
                      }}
                      className="w-full px-3.5 py-2.5 rounded-xl border border-nasi-300 bg-nasi-100/60 text-sm text-arang-900 placeholder:text-arang-500 focus:outline-none focus:bg-white focus:border-arang-900 transition-colors"
                    />
                  </div>
                )}

                <div className="space-y-1.5">
                  <label
                    htmlFor="drawer-customer-name"
                    className="text-xs font-bold text-arang-900 flex items-center gap-1.5"
                  >
                    <User className="w-3.5 h-3.5 text-sambal-600" />
                    <span>Atas nama</span>
                    <span className="font-normal text-arang-500">(opsional)</span>
                  </label>
                  <input
                    id="drawer-customer-name"
                    type="text"
                    placeholder="Biar gampang dipanggil kasir"
                    value={customerName}
                    onChange={(e) => setCustomerName(e.target.value)}
                    className="w-full px-3.5 py-2.5 rounded-xl border border-nasi-300 bg-nasi-100/60 text-sm text-arang-900 placeholder:text-arang-500 focus:outline-none focus:bg-white focus:border-arang-900 transition-colors"
                  />
                </div>

                <div className="space-y-2">
                  <span className="block text-xs font-bold text-arang-900">Metode pembayaran</span>
                  <div className="grid grid-cols-2 gap-2.5">
                    <button
                      type="button"
                      onClick={() => setPaymentMethod('QRIS')}
                      aria-pressed={paymentMethod === 'QRIS'}
                      className={`press-tactile relative p-3.5 rounded-xl border text-left transition-colors ${
                        paymentMethod === 'QRIS'
                          ? 'border-sambal-600 bg-sambal-50 text-arang-900'
                          : 'border-nasi-200 bg-nasi-50 text-arang-700 hover:border-nasi-300'
                      }`}
                    >
                      {paymentMethod === 'QRIS' && (
                        <span className="absolute top-2.5 right-2.5 w-4 h-4 rounded-full bg-sambal-600 text-nasi-50 flex items-center justify-center">
                          <Check className="w-2.5 h-2.5" />
                        </span>
                      )}
                      <div className="flex items-center gap-1.5">
                        <QrCode
                          className={`w-4 h-4 shrink-0 ${
                            paymentMethod === 'QRIS' ? 'text-sambal-600' : 'text-arang-500'
                          }`}
                        />
                        <span className="text-xs font-bold">QRIS</span>
                      </div>
                      <p className="text-[11px] text-arang-500 mt-1 leading-snug">
                        Scan QR, lalu tunjukkan ke kasir
                      </p>
                    </button>

                    <button
                      type="button"
                      onClick={() => setPaymentMethod('CASH')}
                      aria-pressed={paymentMethod === 'CASH'}
                      className={`press-tactile relative p-3.5 rounded-xl border text-left transition-colors ${
                        paymentMethod === 'CASH'
                          ? 'border-sambal-600 bg-sambal-50 text-arang-900'
                          : 'border-nasi-200 bg-nasi-50 text-arang-700 hover:border-nasi-300'
                      }`}
                    >
                      {paymentMethod === 'CASH' && (
                        <span className="absolute top-2.5 right-2.5 w-4 h-4 rounded-full bg-sambal-600 text-nasi-50 flex items-center justify-center">
                          <Check className="w-2.5 h-2.5" />
                        </span>
                      )}
                      <div className="flex items-center gap-1.5">
                        <Banknote
                          className={`w-4 h-4 shrink-0 ${
                            paymentMethod === 'CASH' ? 'text-sambal-600' : 'text-arang-500'
                          }`}
                        />
                        <span className="text-xs font-bold">Tunai</span>
                      </div>
                      <p className="text-[11px] text-arang-500 mt-1 leading-snug">
                        Bayar langsung di meja kasir
                      </p>
                    </button>
                  </div>
                </div>
              </div>
            </div>

            {/* Ticket Footer Total & Primary Submit CTA */}
            <div className="p-5 border-t border-nasi-200 bg-nasi-100/75 space-y-3 shrink-0">
              <div className="flex items-baseline justify-between gap-2">
                <div>
                  <p className="font-mono text-[10px] font-bold uppercase tracking-[0.14em] text-arang-500">
                    Total Tagihan
                  </p>
                  <p className="font-mono text-xs text-arang-700 tabular-nums mt-0.5">
                    {totalItems} porsi
                  </p>
                </div>
                <span className="font-display text-2xl text-arang-900 tabular-nums leading-none">
                  {formatRupiah(total)}
                </span>
              </div>

              <button
                type="button"
                onClick={handleProcessCheckout}
                disabled={isSubmitting}
                className="press-tactile w-full min-h-[50px] py-3 px-5 rounded-full bg-sambal-600 hover:bg-sambal-700 text-nasi-50 font-bold text-sm flex items-center justify-center gap-2 shadow-press disabled:opacity-55"
              >
                {isSubmitting ? (
                  <>
                    <Loader2 className="w-4 h-4 animate-spin" />
                    <span>Mengirim ke dapur...</span>
                  </>
                ) : (
                  <>
                    <span>Kirim pesanan ke dapur</span>
                    <ArrowRight className="w-4 h-4" />
                  </>
                )}
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
