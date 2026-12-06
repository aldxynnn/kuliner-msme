import React, { useEffect, useState } from 'react';
import {
  X,
  QrCode,
  Check,
  Clock,
  Banknote,
  Flame,
  CheckCircle2,
  XCircle,
  Utensils,
  Search,
  Copy,
  RotateCcw,
  Loader2,
  AlertCircle,
} from 'lucide-react';
import { Order, OrderStatus } from '../types';
import { formatDate, formatRupiah, formatTableLabel } from '../utils/format';
import { AromaLockup, PerforationDivider } from './brand/AromaBrand';

interface OrderTrackingModalProps {
  order: Order | null;
  onClose: () => void;
  onLookupOrder: (orderNumber: string) => Promise<Order>;
  onClearActiveOrder?: () => void;
  onReorder?: (order: Order) => void;
}

const KITCHEN_STEPS: { key: OrderStatus; label: string; hint: string }[] = [
  { key: 'MENUNGGU_PEMBAYARAN', label: 'Bayar', hint: 'Menunggu konfirmasi kasir' },
  { key: 'MENUNGGU_DIPROSES', label: 'Antre', hint: 'Tiket sudah masuk dapur' },
  { key: 'DIPROSES', label: 'Digoreng', hint: 'Ayam & kremes disiapkan hangat' },
  { key: 'SIAP_DISAJIKAN', label: 'Siap saji', hint: 'Segera diantar atau diambil' },
  { key: 'SELESAI', label: 'Selesai', hint: 'Selamat menikmati sajian Aroma' },
];

export const OrderTrackingModal: React.FC<OrderTrackingModalProps> = ({
  order,
  onClose,
  onLookupOrder,
  onClearActiveOrder,
  onReorder,
}) => {
  const [qrLoaded, setQrLoaded] = useState(false);
  const [showLookupForm, setShowLookupForm] = useState(!order);
  const [lookupInput, setLookupInput] = useState('');
  const [lookupError, setLookupError] = useState<string | null>(null);
  const [isLookingUp, setIsLookingUp] = useState(false);
  const [copied, setCopied] = useState(false);

  useEffect(() => {
    setQrLoaded(false);
    setShowLookupForm(!order);
    setLookupError(null);
  }, [order?.orderNumber]);

  useEffect(() => {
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
  }, [onClose]);

  const handleLookupSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLookupError(null);
    try {
      setIsLookingUp(true);
      await onLookupOrder(lookupInput);
      setShowLookupForm(false);
      setLookupInput('');
    } catch (err: any) {
      setLookupError(err.message || 'Nomor tiket tidak ditemukan. Periksa kembali kode ORD-...');
    } finally {
      setIsLookingUp(false);
    }
  };

  const handleCopyCode = async () => {
    if (!order) return;
    try {
      await navigator.clipboard.writeText(order.orderNumber);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {
      // ignore clipboard errors
    }
  };

  const isCancelled = order?.orderStatus === 'DIBATALKAN';
  const isPaid = order?.paymentStatus === 'PAID';
  const isComplete = order?.orderStatus === 'SELESAI';
  const currentStepIndex = order
    ? KITCHEN_STEPS.findIndex((s) => s.key === order.orderStatus)
    : -1;
  const tableLabel = formatTableLabel(order?.table?.tableNumber);

  const getStatusHeadline = () => {
    switch (order?.orderStatus) {
      case 'MENUNGGU_PEMBAYARAN':
        return {
          title: 'Menunggu pembayaran',
          desc:
            order.paymentMethod === 'QRIS'
              ? 'Scan QRIS di bawah, lalu tunjukkan bukti transfer ke kasir ya.'
              : 'Sebutkan nomor tiket di bawah ke kasir untuk menyelesaikan pembayaran tunai.',
          tone: 'bg-kremes-100 border-kremes-200 text-arang-900',
          icon: <Clock className="w-4 h-4 text-kremes-700 shrink-0" />,
        };
      case 'MENUNGGU_DIPROSES':
        return {
          title: 'Sudah masuk antrean dapur',
          desc: 'Pembayaran beres. Pesananmu sedang menunggu giliran wajan.',
          tone: 'bg-blirik-100 border-blirik-200 text-blirik-600',
          icon: <Utensils className="w-4 h-4 shrink-0" />,
        };
      case 'DIPROSES':
        return {
          title: 'Lagi digoreng hangat',
          desc: 'Koki sedang menggoreng ayam & menabur kremes lengkuas untukmu.',
          tone: 'bg-sambal-50 border-sambal-200 text-sambal-700',
          icon: <Flame className="w-4 h-4 shrink-0" />,
        };
      case 'SIAP_DISAJIKAN':
        return {
          title: 'Siap disajikan',
          desc: 'Hidangan sudah siap! Pelayan segera mengantar atau bisa diambil di kasir.',
          tone: 'bg-daun-100 border-daun-200 text-daun-700',
          icon: <CheckCircle2 className="w-4 h-4 shrink-0" />,
        };
      case 'SELESAI':
        return {
          title: 'Pesanan selesai',
          desc: 'Terima kasih sudah menikmati Aroma. Sampai ketemu lagi!',
          tone: 'bg-daun-100 border-daun-200 text-daun-700',
          icon: <CheckCircle2 className="w-4 h-4 shrink-0" />,
        };
      case 'DIBATALKAN':
        return {
          title: 'Pesanan dibatalkan',
          desc: 'Tiket ini dibatalkan oleh kasir.',
          tone: 'bg-cabai-100 border-cabai-200 text-cabai-800',
          icon: <XCircle className="w-4 h-4 shrink-0" />,
        };
      default:
        return {
          title: order?.orderStatus || '',
          desc: '',
          tone: 'bg-nasi-100 border-nasi-200 text-arang-900',
          icon: <Clock className="w-4 h-4 shrink-0" />,
        };
    }
  };

  const statusMeta = getStatusHeadline();

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="tracking-modal-title"
      onClick={onClose}
      className="fixed inset-0 z-50 bg-arang-900/55 backdrop-blur-[2px] flex items-end sm:items-center justify-center p-0 sm:p-4 animate-desis-fade"
    >
      <div
        onClick={(e) => e.stopPropagation()}
        className="bg-nasi-50 w-full sm:max-w-lg rounded-t-[24px] sm:rounded-[22px] border border-nasi-200 overflow-hidden shadow-dock flex flex-col max-h-[92vh] animate-desis-sheet sm:animate-desis-dialog"
      >
        {/* Bright Clean Header */}
        <div className="px-5 py-4 bg-nasi-50 border-b border-nasi-200 flex items-start justify-between gap-3 shrink-0">
          <div className="min-w-0 flex-1">
            <div className="flex items-center gap-2">
              <span className="inline-flex items-center gap-1.5 font-mono text-[10px] font-bold uppercase tracking-[0.16em] text-kremes-700">
                {order && !showLookupForm && !isCancelled && !isComplete && (
                  <span className="w-2 h-2 rounded-full bg-sambal-600 animate-pulse" />
                )}
                {showLookupForm ? 'Lacak Pesanan' : 'Tiket Dapur'}
              </span>
              {order && !showLookupForm && (
                <span className="font-mono text-[10px] text-arang-400">
                  &middot; Auto-update 5 dtk
                </span>
              )}
            </div>

            {showLookupForm ? (
              <h3
                id="tracking-modal-title"
                className="font-display text-2xl text-arang-900 leading-tight mt-1"
              >
                Cek status tiketmu
              </h3>
            ) : order ? (
              <div className="flex items-center gap-2 mt-1">
                <h3
                  id="tracking-modal-title"
                  className="font-mono font-bold text-lg sm:text-xl text-arang-900 tracking-tight break-all leading-tight tabular-nums"
                >
                  {order.orderNumber}
                </h3>
                <button
                  type="button"
                  onClick={handleCopyCode}
                  aria-label="Salin nomor tiket"
                  className="w-7 h-7 rounded-full bg-nasi-100 hover:bg-nasi-200 text-arang-700 flex items-center justify-center shrink-0 transition-colors"
                >
                  {copied ? (
                    <Check className="w-3.5 h-3.5 text-daun-600" />
                  ) : (
                    <Copy className="w-3.5 h-3.5" />
                  )}
                </button>
              </div>
            ) : null}
          </div>

          <button
            type="button"
            onClick={onClose}
            aria-label="Tutup pelacakan pesanan"
            className="press-tactile w-9 h-9 rounded-full bg-nasi-100 hover:bg-nasi-200 border border-nasi-200 text-arang-900 flex items-center justify-center shrink-0"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Body: Either Lookup Form or Active Ticket */}
        {showLookupForm || !order ? (
          <form onSubmit={handleLookupSubmit} className="p-5 sm:p-6 space-y-4">
            <p className="text-xs sm:text-sm text-arang-500 leading-relaxed">
              Masukkan nomor tiket (contoh: <span className="font-mono font-semibold text-arang-700">ORD-20261206-1234</span>) untuk melihat antrean dapur dan status pembayaranmu secara langsung.
            </p>

            {lookupError && (
              <div
                role="alert"
                className="p-3 rounded-xl bg-cabai-100 border border-cabai-200 text-cabai-800 text-xs font-semibold flex items-start gap-2"
              >
                <AlertCircle className="w-4 h-4 shrink-0 mt-0.5" />
                <span>{lookupError}</span>
              </div>
            )}

            <div className="space-y-1.5">
              <label
                htmlFor="lookup-order-code"
                className="font-mono text-[10px] font-bold uppercase tracking-[0.14em] text-arang-500"
              >
                Nomor Tiket Pesanan
              </label>
              <div className="flex items-center gap-2">
                <div className="flex-1 flex items-center gap-2 px-3.5 h-[46px] rounded-xl border border-nasi-300 bg-nasi-100/60 focus-within:bg-white focus-within:border-arang-900 transition-colors">
                  <Search className="w-4 h-4 text-arang-500 shrink-0" />
                  <input
                    id="lookup-order-code"
                    type="text"
                    value={lookupInput}
                    onChange={(e) => setLookupInput(e.target.value)}
                    placeholder="ORD-..."
                    className="w-full bg-transparent font-mono text-sm text-arang-900 placeholder:text-arang-400 focus:outline-none uppercase"
                  />
                </div>
                <button
                  type="submit"
                  disabled={isLookingUp || !lookupInput.trim()}
                  className="press-tactile h-[46px] px-5 rounded-full bg-sambal-600 hover:bg-sambal-700 disabled:opacity-45 text-nasi-50 font-bold text-xs inline-flex items-center justify-center gap-1.5 shadow-press shrink-0"
                >
                  {isLookingUp ? <Loader2 className="w-4 h-4 animate-spin" /> : <span>Cari</span>}
                </button>
              </div>
            </div>

            {order && (
              <button
                type="button"
                onClick={() => setShowLookupForm(false)}
                className="text-xs font-bold text-sambal-600 hover:underline"
              >
                &larr; Kembali ke tiket aktif ({order.orderNumber})
              </button>
            )}
          </form>
        ) : (
          <>
            <div className="p-5 sm:p-6 overflow-y-auto space-y-5 flex-1">
              {/* Status Summary Banner */}
              <div className={`p-4 rounded-2xl border ${statusMeta.tone} space-y-1`}>
                <div className="flex items-center justify-between gap-2">
                  <div className="flex items-center gap-2 font-bold text-sm">
                    {statusMeta.icon}
                    <span>{statusMeta.title}</span>
                  </div>
                  <span className="font-mono text-[10px] opacity-80 tabular-nums">
                    {formatDate(order.createdAt)}
                  </span>
                </div>
                <p className="text-xs leading-relaxed opacity-90">{statusMeta.desc}</p>
              </div>

              {/* QRIS Card (when pending) */}
              {order.paymentMethod === 'QRIS' &&
                order.paymentStatus === 'PENDING' &&
                !isCancelled && (
                  <div className="p-5 rounded-2xl bg-nasi-100 border border-nasi-200 text-center space-y-3.5">
                    <div className="inline-flex items-center justify-center gap-1.5 font-mono text-[11px] font-bold uppercase tracking-[0.14em] text-arang-900">
                      <QrCode className="w-4 h-4 text-sambal-600" />
                      <span>Pindai QRIS untuk Bayar</span>
                    </div>

                    <div className="relative w-44 h-44 mx-auto bg-white p-3 rounded-2xl border border-nasi-300 shadow-paper flex items-center justify-center">
                      {!qrLoaded && (
                        <svg
                          viewBox="0 0 21 21"
                          aria-hidden="true"
                          className="w-full h-full text-arang-900"
                          shapeRendering="crispEdges"
                        >
                          <path
                            fill="currentColor"
                            d="M0 0h7v7H0V0zm1 1v5h5V1H1zm1 1h3v3H2V2zm12-2h7v7h-7V0zm1 1v5h5V1h-5zm1 1h3v3h-3V2zM0 14h7v7H0v-7zm1 1v5h5v-5H1zm1 1h3v3H2v-3zm6-14h1v2H8V2zm2 0h2v1h-2V2zm1 2h2v2h-2V4zM8 6h2v2H8V6zm3 1h2v1h-2V7zM1 9h2v2H1V9zm3 0h3v1H4V9zm4 0h2v2H8V9zm3 0h2v2h-2V9zm4 0h3v1h-3V9zm4 0h2v2h-2V9zM2 11h2v2H2v-2zm4 1h2v1H6v-1zm3 0h3v2H9v-2zm5-1h2v3h-2v-3zm3 1h3v2h-3v-2zm-9 3h2v2H8v-2zm3 1h3v2h-3v-2zm4-1h2v2h-2v-2zm3 1h2v2h-2v-2zm-9 3h2v2H9v-2zm4 0h2v2h-2v-2zm3 0h4v2h-4v-2z"
                          />
                        </svg>
                      )}
                      <img
                        src="https://api.qrserver.com/v1/create-qr-code/?size=180x180&data=AROMA-MSME-QRIS-MOCK"
                        alt="Kode QRIS Pembayaran Aroma"
                        onLoad={() => setQrLoaded(true)}
                        className={`w-full h-full object-contain ${qrLoaded ? 'block' : 'hidden'}`}
                      />
                    </div>

                    <div className="space-y-1">
                      <p className="font-display text-2xl text-arang-900 tabular-nums">
                        {formatRupiah(order.total)}
                      </p>
                      <p className="text-xs text-arang-500 max-w-xs mx-auto leading-relaxed">
                        Setelah transfer, tunjukkan bukti ke kasir agar dapur langsung menggoreng.
                      </p>
                    </div>
                  </div>
                )}

              {/* Tunai Stub (when pending) */}
              {order.paymentMethod === 'CASH' &&
                order.paymentStatus === 'PENDING' &&
                !isCancelled && (
                  <div className="p-5 rounded-2xl bg-nasi-100 border border-nasi-300 text-center space-y-1.5">
                    <div className="inline-flex items-center gap-1.5 font-mono text-[10px] font-bold uppercase tracking-[0.16em] text-kremes-700">
                      <Banknote className="w-4 h-4 text-sambal-600" />
                      <span>Sebut nomor ini di kasir</span>
                    </div>
                    <p className="font-mono text-2xl font-bold tracking-wider text-arang-900 tabular-nums">
                      {order.orderNumber}
                    </p>
                    <p className="font-display text-xl text-sambal-600 tabular-nums">
                      {formatRupiah(order.total)}
                    </p>
                  </div>
                )}

              {/* Horizontal / Vertical Kitchen Journey */}
              {!isCancelled && currentStepIndex >= 0 && (
                <div className="space-y-0.5 pl-1">
                  <p className="font-mono text-[10px] font-bold uppercase tracking-[0.16em] text-arang-500 mb-3">
                    Perjalanan Pesanan
                  </p>
                  {KITCHEN_STEPS.map((step, index) => {
                    const isDone = index < currentStepIndex || isComplete;
                    const isActive = index === currentStepIndex && !isComplete;
                    const isLast = index === KITCHEN_STEPS.length - 1;
                    return (
                      <div key={step.key} className="flex items-start gap-3">
                        <div className="flex flex-col items-center">
                          <div
                            className={`w-6 h-6 rounded-full flex items-center justify-center font-mono text-[10px] font-bold shrink-0 transition-colors ${
                              isDone
                                ? 'bg-daun-600 text-nasi-50'
                                : isActive
                                ? 'bg-sambal-600 text-nasi-50 animate-oil-ripple'
                                : 'bg-nasi-100 text-arang-400 border border-nasi-300'
                            }`}
                          >
                            {isDone ? <Check className="w-3.5 h-3.5" /> : index + 1}
                          </div>
                          {!isLast && (
                            <div
                              className={`w-0.5 h-6 my-0.5 ${
                                index < currentStepIndex ? 'bg-daun-600' : 'bg-nasi-200'
                              }`}
                            />
                          )}
                        </div>

                        <div className="pt-0.5 pb-2 min-w-0">
                          <p
                            className={`text-xs font-bold leading-none ${
                              isActive
                                ? 'text-sambal-600'
                                : isDone
                                ? 'text-arang-900'
                                : 'text-arang-400'
                            }`}
                          >
                            {step.label}
                          </p>
                          {(isActive || isDone) && (
                            <p className="text-[11px] text-arang-500 mt-1">{step.hint}</p>
                          )}
                        </div>
                      </div>
                    );
                  })}
                </div>
              )}

              {/* Crisp Thermal Paper Receipt */}
              <div className="rounded-2xl border border-nasi-200 bg-white overflow-hidden">
                <div className="px-4 py-3.5 border-b border-nasi-200 flex items-center justify-between gap-3">
                  <AromaLockup
                    variant="mono"
                    size="sm"
                    showSubtitle={false}
                    className="text-arang-900"
                  />
                  {isPaid ? (
                    <span className="font-mono text-[10px] font-bold uppercase tracking-[0.14em] px-2.5 py-0.5 rounded-full bg-daun-100 text-daun-700 border border-daun-200">
                      LUNAS
                    </span>
                  ) : isCancelled ? (
                    <span className="font-mono text-[10px] font-bold uppercase tracking-[0.14em] px-2.5 py-0.5 rounded-full bg-cabai-100 text-cabai-800 border border-cabai-200">
                      BATAL
                    </span>
                  ) : (
                    <span className="font-mono text-[10px] font-bold uppercase tracking-[0.12em] px-2.5 py-0.5 rounded-full bg-kremes-100 text-kremes-700 border border-kremes-200">
                      BELUM BAYAR
                    </span>
                  )}
                </div>

                <div className="divide-y divide-nasi-200/70">
                  {order.orderDetails.map((detail) => (
                    <div
                      key={detail.id}
                      className="px-4 py-2.5 flex items-start justify-between gap-3 text-xs"
                    >
                      <div className="min-w-0 flex-1">
                        <p className="text-arang-900 leading-snug">
                          <span className="font-mono font-bold tabular-nums">
                            {detail.quantity}×
                          </span>{' '}
                          <span className="font-semibold break-words">{detail.productName}</span>
                        </p>
                        {detail.notes && (
                          <p className="text-[11px] italic text-arang-500 mt-0.5 break-words">
                            Catatan: {detail.notes}
                          </p>
                        )}
                      </div>
                      <span className="font-mono font-bold text-arang-900 shrink-0 tabular-nums">
                        {formatRupiah(detail.subtotal)}
                      </span>
                    </div>
                  ))}
                </div>

                <PerforationDivider notchBgClass="bg-nasi-50" />

                <div className="px-4 pb-4 pt-2 space-y-1.5 text-xs">
                  {order.customerName && (
                    <div className="flex justify-between gap-2">
                      <span className="text-arang-500">Atas nama</span>
                      <span className="font-bold text-arang-900 text-right">
                        {order.customerName}
                      </span>
                    </div>
                  )}
                  <div className="flex justify-between gap-2">
                    <span className="text-arang-500">Cara makan</span>
                    <span className="font-bold text-arang-900 text-right">
                      {order.orderType === 'DINE_IN'
                        ? `Makan di sini${tableLabel ? ` · ${tableLabel}` : ''}`
                        : 'Bawa pulang'}
                    </span>
                  </div>
                  <div className="flex justify-between gap-2">
                    <span className="text-arang-500">Pembayaran</span>
                    <span className="font-bold text-arang-900 text-right">
                      {order.paymentMethod === 'CASH' ? 'Tunai di kasir' : 'QRIS'}
                    </span>
                  </div>
                  <div className="pt-2.5 mt-1 border-t border-nasi-200 flex items-baseline justify-between">
                    <span className="font-mono text-[11px] font-bold uppercase tracking-[0.12em] text-arang-700">
                      Total Bayar
                    </span>
                    <span className="font-display text-xl text-arang-900 tabular-nums">
                      {formatRupiah(order.total)}
                    </span>
                  </div>
                </div>
              </div>

              <div className="flex items-center justify-between text-xs pt-1">
                <button
                  type="button"
                  onClick={() => setShowLookupForm(true)}
                  className="font-bold text-arang-500 hover:text-arang-900 inline-flex items-center gap-1"
                >
                  <Search className="w-3.5 h-3.5" />
                  <span>Cari nomor tiket lain</span>
                </button>
                {(isComplete || isCancelled) && onClearActiveOrder && (
                  <button
                    type="button"
                    onClick={() => {
                      onClearActiveOrder();
                      onClose();
                    }}
                    className="font-bold text-sambal-600 hover:underline"
                  >
                    Tutup riwayat ini
                  </button>
                )}
              </div>
            </div>

            {/* Footer */}
            <div className="p-4 sm:p-5 border-t border-nasi-200 bg-nasi-50 flex items-center gap-2.5 shrink-0">
              {onReorder && (
                <button
                  type="button"
                  onClick={() => {
                    onReorder(order);
                    onClose();
                  }}
                  className="press-tactile min-h-[46px] px-4 py-2.5 rounded-full bg-nasi-100 hover:bg-nasi-200 border border-nasi-200 text-arang-900 font-bold text-xs inline-flex items-center justify-center gap-1.5 shrink-0"
                >
                  <RotateCcw className="w-3.5 h-3.5 text-sambal-600" />
                  <span>Pesan lagi</span>
                </button>
              )}
              <button
                type="button"
                onClick={onClose}
                className="press-tactile flex-1 min-h-[46px] py-2.5 rounded-full bg-arang-900 hover:bg-arang-800 text-nasi-50 font-bold text-sm transition-colors"
              >
                Kembali ke menu
              </button>
            </div>
          </>
        )}
      </div>
    </div>
  );
};
