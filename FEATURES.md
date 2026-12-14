# SYSTEM FEATURES — AROMA POS

Implemented capabilities and enforced business rules across **Customer Web**, **Admin Android POS**, and **Backend API**.

---

## A. Customer Ordering Website (`customer-web/`)

1. **QR Table Context & Order Mode**
   - Reads `?table=<Table Name>` automatically from scanned table QR links and locks `DINE_IN` mode.
   - Supports **Dine In** (`Makan di sini`, with manual table fallback if opened without `?table=`) and **Take Away** (`Bawa pulang`).
2. **Menu Catalog & Search**
   - Displays categories (`GET /api/categories`) and dishes (`GET /api/products`) ordered by `sortOrder`.
   - Spotlight hero selector (`Pilihan Dapur`), sticky scroll-spy `CategoryBar`, quick filters (`Tersedia saja`, `<= Rp20rb`), and debounced keyword search.
   - Dish detail modal with portion quantity controls and quick kitchen note chips.
3. **Order Ticket & Checkout**
   - Floating `NotaDock` and slide-over `CartDrawer` with pairing suggestions, inline item notes, and Cash or QRIS payment selection.
4. **Live Kitchen Tracking**
   - Persists the active `orderNumber` in `localStorage` and polls `GET /api/orders/track/:orderNumber` every 5 seconds until completion or cancellation.
   - QRIS display shows a scan prompt and falls back cleanly to an inline SVG placeholder while the QR image loads; payment confirmation is performed by the cashier in the POS app.

---

## B. Admin Android POS (`admin-android/`)

1. **Authentication & Shift Session**
   - Signs in via `POST /api/auth/login` with JWT persistence in `TokenManager` (excluded from cloud backup).
   - Automatic `401` session-expiry handling via `AuthInterceptor` + `SessionEvents` clears tokens, stops `OrderMonitorService`, and returns to `LoginScreen`.
   - `ProfileScreen` displays live role (`Admin / Pemilik` or `Kasir`) and provides safe shift logout.
2. **Operations Cockpit (`DashboardScreen`)**
   - Live daily paid revenue, transaction count, completed orders, average ticket value, kitchen stage counts, and one-tap priority ticket actions.
3. **Cashier Register (`CashierOrderScreen`)**
   - Fast walk-in and dine-in order entry (`POST /api/orders/cashier`) with table picker, split-screen tablet layout, quick kitchen notes, cash change calculator, and optional immediate `PAID` confirmation.
4. **Kitchen Queue Board (`OrdersScreen`)**
   - Filterable order board (`Aktif`, `Belum bayar`, `Antre`, `Digoreng`, `Siap saji`, `Selesai`, `Semua`) plus tablet 4-lane view and active batch ingredient summary (`Ringkasan Wajan Aktif`).
   - Enforces forward-only kitchen progression (`OrderWorkflowPolicy`) and allows cancelling unpaid tickets.
5. **Payments (`PaymentsScreen`)**
   - Dedicated unpaid queue (`GET /api/payments/unpaid`) with cash change calculator and QRIS checklist, plus paid history log (`GET /api/payments/history`).
6. **Digital Receipts & PDF Export (`ReceiptDialog`)**
   - Fetches authoritative snapshots from `GET /api/orders/:id/receipt`, prints via Android `PrintManager`, and exports PDFs to `Downloads/Aroma POS` via `MediaStore.Downloads` on Android 10+.
7. **Menu, Categories & Table QR Cards (`ManageHubScreen`)**
   - Full CRUD for categories and dishes, live stock toggles (`PATCH /api/products/:id/availability`), drag/step custom sort ordering (`PATCH /api/products/reorder`), and photo uploads (`POST /api/products/upload`).
   - Table management (`TablesScreen`) with branded A5 QR card printing, gallery PNG export, and Android Share Sheet (`TableQrPrinter`).
8. **Expenses & Cash Surplus Reports (`ExpensesScreen`, `ReportsScreen`)**
   - Daily/monthly operating surplus calculation (`Total Paid Revenue - Total Recorded Expenses`) and itemized expense tracking.
9. **Order Alerts (`OrderMonitorService`, `NotificationCenter`)**
   - Background 15-second order polling with system notifications and unread route badges.

---

## C. Enforced Business Rules

1. Each QR link identifies a specific dining table (`?table=...`); dine-in orders require a valid table while take-away orders omit `tableId`.
2. Public checkout (`POST /api/orders`) always creates `PENDING` / `MENUNGGU_PEMBAYARAN` orders using server-side menu prices and availability.
3. Unpaid orders cannot enter kitchen preparation (`MENUNGGU_DIPROSES`, `DIPROSES`, `SIAP_DISAJIKAN`, `SELESAI`).
4. Payment confirmation is atomic (`prisma.$transaction` + conditional `updateMany`), preventing duplicate `Payment` records under concurrent requests.
5. Only `PAID` orders contribute to revenue; `DIBATALKAN` orders are excluded from revenue and active kitchen queues.
