# AROMA POS — Culinary MSME Ordering & Android POS

**AROMA POS is an ordering and cashier platform built for AROMA – Ayam Goreng Lengkuas, connecting a QR self-ordering web menu for diners with a native Android POS app for cashiers and kitchen staff.**

Customers scan a table QR code to browse dishes, customize kitchen notes, and track order progress from their browser. Cashiers use the Jetpack Compose Android app to ring up walk-in orders, confirm Cash/QRIS payments, advance kitchen tickets, and print A5 table QR cards or receipts.

[![CI](https://github.com/aldxynnn/kuliner-msme/actions/workflows/ci.yml/badge.svg)](https://github.com/aldxynnn/kuliner-msme/actions/workflows/ci.yml)
[![Release](https://img.shields.io/badge/Release-v1.2.1-1B1411)](https://github.com/aldxynnn/kuliner-msme/releases/latest)
[![License](https://img.shields.io/badge/License-MIT-475569)](LICENSE)

**Stack:** Android (Kotlin, Jetpack Compose, ViewModel, Retrofit) · Backend (NestJS 10, Prisma 5, PostgreSQL 16) · Web (React 18, TypeScript, Vite, Tailwind CSS)

---

## Try it in 1 minute

| What | Link | Access |
| :--- | :--- | :--- |
| **Customer Web** (table QR menu) | [aroma-ayam-goreng-lengkuas.vercel.app/?table=Meja%2001](https://aroma-ayam-goreng-lengkuas.vercel.app/?table=Meja%2001) | Open directly — no login required |
| **Android POS** (cashier & kitchen) | [Download APK from Releases](https://github.com/aldxynnn/kuliner-msme/releases/latest) | Local seed accounts: `admin@kuliner.com` / `admin123` or `kasir@kuliner.com` / `kasir123` |
| **Backend health** | [/api/health](https://kuliner-msme-production.up.railway.app/api/health) | — |

> [!NOTE]
> The backend and PostgreSQL database run on free/hobby cloud tiers; the first request after an idle period may take a few seconds to wake up.

**Suggested walkthrough:** open the Customer Web link above (pre-selected for `Meja 01`) → add a dish with custom kitchen notes → open **Nota** and switch between *Makan di sini* and *Bawa pulang* → inspect live menu data from [`/api/products`](https://kuliner-msme-production.up.railway.app/api/products).

---

## Screenshots

### Admin Android POS (`admin-android/`)

| Operations Dashboard | Cashier POS | Table QR Cards & A5 Printing |
| :---: | :---: | :---: |
| <img src="docs/screenshots/android-pos-dashboard.png" width="230" alt="Android POS Operations Dashboard" /> | <img src="docs/screenshots/android-pos-kasir.png" width="230" alt="Android POS Cashier Screen" /> | <img src="docs/screenshots/android-pos-tables-qr.png" width="230" alt="Android POS Table QR Cards" /> |

### Customer Web (`customer-web/`)

| Table QR Menu & Category Rail | Order Ticket Drawer |
| :---: | :---: |
| <img src="docs/screenshots/customer-web-mobile.png" width="250" alt="Customer Web Menu" /> | <img src="docs/screenshots/customer-web-nota.png" width="250" alt="Customer Web Order Drawer" /> |

---

## What I built

### Admin Android POS (`admin-android/`)
- **ViewModel + StateFlow architecture:** Operational screens observe `SessionViewModel`, `DashboardViewModel`, `CashierOrderViewModel`, `OrdersViewModel`, `PaymentsViewModel`, and `ManageViewModel` backed by pure-JVM domain rules (`PosDomainLogic.kt`).
- **Cashier & Kitchen Workflow:** Walk-in/dine-in POS with cash change calculator, optional immediate `PAID` ticket creation, forward-only kitchen progression, and batch dish counts (*Ringkasan Wajan*).
- **Payment Confirmation & Receipts:** Dedicated unpaid verification queue, thermal receipt printing via `PrintManager`, and Android 10+ `MediaStore.Downloads` PDF export.
- **Menu & Table QR Management:** Category/dish CRUD, live stock toggles, transactional menu reordering, Cloudinary image upload, and A5 table QR tent printing/sharing.
- **Order Alerts & Session Safety:** 15-second foreground order monitor (`OrderMonitorService`), singleton `RetrofitClient`, debug-only HTTP body logs, and automatic logout on `401`.

### Backend REST API (`backend/`)
- **Server-side pricing & payment guard:** Public checkout (`POST /api/orders`) uses `CreateOrderDto` without `paymentStatus` and always computes totals from PostgreSQL; unpaid orders cannot enter kitchen stages.
- **Atomic payment claim:** `PaymentsService.confirmPayment` uses conditional `updateMany` inside `prisma.$transaction` so concurrent confirmations cannot insert duplicate `Payment` rows.
- **Auth, RBAC & Upload Validation:** `JwtAuthGuard` + `RolesGuard`, fail-fast `JWT_SECRET` validation in production, explicit CORS allowlist, login/order rate limiting, and image magic-byte checks before Cloudinary/disk storage.

### Customer Web (`customer-web/`)
- **QR self-ordering:** Reads `?table=...` from table QR codes, supports *Dine In* and *Take Away*, scroll-spy categories, debounced search, smart pairing suggestions, and 5-second kitchen ticket polling.

```mermaid
flowchart LR
    W["Customer Web<br/>React + TypeScript"] -->|"HTTPS REST"| API["NestJS 10 API"]
    A["Android POS<br/>Compose + ViewModel"] -->|"HTTPS + Bearer JWT"| API
    API -->|"Atomic Prisma Tx"| PG[("PostgreSQL 16")]
    API -->|"Images"| CDN[("Cloudinary / /uploads")]
```

Full diagrams, endpoint tables, relational schema, and security controls are in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

---

## Problems I ran into

- **Public order payment-status bypass.** `CreateOrderDto` initially included `paymentStatus` for both public checkout (`POST /api/orders`) and cashier checkout (`POST /api/orders/cashier`). Any client could send `paymentStatus: "PAID"` unauthenticated and push unpaid tickets straight into the kitchen. Splitting `CreateCashierOrderDto` and gating `PAID` creation on `confirmedByUserId` in `OrdersService` closed the hole.
- **Double payment confirmation race.** `PaymentsService.confirmPayment` originally read the order and checked `paymentStatus === PAID` before opening `prisma.$transaction`, allowing two simultaneous taps to create duplicate `Payment` rows. Replacing that check with an atomic conditional `updateMany` (`where: { id, paymentStatus: PENDING }`) inside the transaction prevented double confirmation under concurrency.
- **Android scoped storage & Composable networking.** Saving PDF receipts directly to `Environment.DIRECTORY_DOWNLOADS` fails on Android 10+ scoped storage (`targetSdk 34`), and early Compose screens instantiated `RetrofitClient` on every API call. Moving PDF export to `MediaStore.Downloads`, caching a singleton `RetrofitClient` with `401` session handling, and extracting `StateFlow` ViewModels resolved both lifecycle and testability issues.

---

## Known limitations

- **No offline Android POS queue:** Orders and payment confirmations require live network connectivity to the NestJS API.
- **Polling-based updates:** Customer tracking polls every 5 seconds and Android order monitoring polls every 15 seconds rather than using WebSockets or FCM.
- **Single-outlet schema & rate limiter:** Data models assume one restaurant branch, and request rate-limit buckets live in process memory.
- **Standard PDF/PrintManager receipts:** Receipts print via Android `PrintManager` / PDF rather than direct Bluetooth ESC/POS commands.

---

## Tests & CI

GitHub Actions runs all three stacks on every push and pull request to `main`: [`.github/workflows/ci.yml`](.github/workflows/ci.yml).

| App | What is tested | Tests |
| :--- | :--- | :---: |
| **Backend (`backend/`)** | Auth/RBAC, fail-fast JWT secret, public payment-bypass guard, atomic payment claim, order state machine, reports, `/api/health` HTTP integration | 26 |
| **Android POS (`admin-android/`)** | Domain cart/workflow rules, ViewModels (`Session`, `CashierOrder`, `Orders`, `Payments`), `AuthInterceptor` + 401 expiry (`MockWebServer`), URL/name formatters | 16 |
| **Customer Web (`customer-web/`)** | Currency/table/description formatters, image URL resolution, drink/side classification (`Vitest`) + `tsc` & Vite production build | 5 |

---

## Run locally

**Requirements:** Docker (for Compose) or Node.js 20+, PostgreSQL 16, Java 17/21, Android SDK 34.

```bash
# Docker Compose: starts PostgreSQL (:5433), Backend (:3000), Customer Web (:5173)
cp .env.example .env
docker compose up --build -d
docker compose exec backend npm run prisma:seed
```

Open `http://localhost:5173/?table=Meja%2001` or check `http://localhost:3000/api/health`.

```bash
# Backend manual run
cd backend && cp .env.example .env && npm install
npx prisma generate && npx prisma migrate deploy && npx prisma db seed
npm test && npm run start:dev

# Customer Web manual run
cd customer-web && cp .env.example .env && npm install
npm test && npm run dev

# Android POS (requires Gradle 8.5 on PATH or Android Studio)
cd admin-android && cp local.properties.example local.properties
gradle testDebugUnitTest assembleDebug --no-daemon
```

See [docs/INSTALLATION.md](docs/INSTALLATION.md) and [FEATURES.md](FEATURES.md) for environment variables, emulator API overrides, and full business rules.

---

Built by [Aldiyanto](https://github.com/aldxynnn) · MIT License
