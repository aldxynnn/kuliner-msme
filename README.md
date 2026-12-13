# AROMA POS — Culinary MSME Ordering & Android POS Platform

AROMA POS is a full-stack ordering and cashier operations system built for **AROMA – Ayam Goreng Lengkuas**, a local culinary MSME. It pairs a **native Kotlin / Jetpack Compose Android POS app** for cashiers and kitchen staff with a **React + TypeScript QR self-ordering web app** for diners and a **NestJS + Prisma + PostgreSQL** REST API.

[![CI](https://github.com/aldxynnn/kuliner-msme/actions/workflows/ci.yml/badge.svg)](https://github.com/aldxynnn/kuliner-msme/actions/workflows/ci.yml)
[![Android](https://img.shields.io/badge/Android_POS-Kotlin%20%7C%20Jetpack%20Compose-3DDC84?logo=android&logoColor=white)](admin-android)
[![Backend](https://img.shields.io/badge/Backend-NestJS%2010%20%7C%20Prisma%205-E0234E?logo=nestjs&logoColor=white)](backend)
[![Customer Web](https://img.shields.io/badge/Customer_Web-React%2018%20%7C%20Vite%20%7C%20TS-0284C7?logo=react&logoColor=white)](customer-web)
[![Database](https://img.shields.io/badge/Database-PostgreSQL%2016-336791?logo=postgresql&logoColor=white)](backend/prisma/schema.prisma)
[![Release](https://img.shields.io/badge/Release-v1.2.0-1B1411)](https://github.com/aldxynnn/kuliner-msme/releases/tag/v1.2.0)
[![License](https://img.shields.io/badge/License-MIT-475569)](LICENSE)

- **Live Customer Web App:** [https://aroma-ayam-goreng-lengkuas.vercel.app](https://aroma-ayam-goreng-lengkuas.vercel.app)
- **Live Backend Health Endpoint:** [https://kuliner-msme-production.up.railway.app/api/health](https://kuliner-msme-production.up.railway.app/api/health)

---

## System Overview

| Application | Directory | Users | Tech Stack |
| :--- | :--- | :--- | :--- |
| **Admin Android POS** | [`admin-android/`](admin-android) | Cashiers & outlet managers | Kotlin, Jetpack Compose Material 3, Retrofit 2, OkHttp 4, Coil, Android `PrintManager` |
| **Customer Web** | [`customer-web/`](customer-web) | Dine-in (table QR) & take-away customers | React 18, TypeScript, Vite 5, Tailwind CSS 3 |
| **Backend REST API** | [`backend/`](backend) | Unified API & business logic | NestJS 10, Prisma ORM 5, PostgreSQL 16, JWT + bcrypt, Multer + Cloudinary |

```mermaid
flowchart TD
    subgraph Clients["Clients"]
        Android["Admin Android POS (Kotlin + Jetpack Compose)"]
        Web["Customer Web (React + Vite + Tailwind)"]
    end

    subgraph Server["Backend & Data"]
        API["NestJS 10 REST API (/api/*)"]
        PG[("PostgreSQL 16 (Prisma ORM)")]
        Media[("Cloudinary CDN / Local /uploads")]
    end

    Android -->|"Retrofit 2 + Bearer JWT"| API
    Web -->|"REST (Public Menu, Order, Tracking)"| API
    API -->|"Atomic Prisma Transactions"| PG
    API -->|"Menu Photo Uploads"| Media
    Android -.-> Media
    Web -.-> Media
```

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for data flows and the relational schema diagram.

---

## Product Screenshots

### Admin Android POS (`admin-android`)

| Operations Dashboard | Cashier POS | Table QR Cards & A5 Printing |
| :---: | :---: | :---: |
| <img src="docs/screenshots/android-pos-dashboard.png" width="240" alt="Android POS Operations Dashboard" /> | <img src="docs/screenshots/android-pos-kasir.png" width="240" alt="Android POS Cashier Screen" /> | <img src="docs/screenshots/android-pos-tables-qr.png" width="240" alt="Android POS Table QR Cards" /> |

### Customer Web (`customer-web`)

| Table QR Menu & Category Rail | Order Ticket Drawer |
| :---: | :---: |
| <img src="docs/screenshots/customer-web-mobile.png" width="260" alt="Customer Web Menu" /> | <img src="docs/screenshots/customer-web-nota.png" width="260" alt="Customer Web Order Drawer" /> |

---

## Core Features

### Admin Android POS (`admin-android/`)
- **Cashier & Walk-In POS:** Create dine-in (table picker) or take-away orders with live cart totals, per-item kitchen notes, cash change calculation, and optional immediate payment confirmation (`paymentStatus: "PAID"`).
- **Kitchen Workflow & Payment Guard:** Filter orders by stage (`Unpaid`, `Queued`, `Cooking`, `Ready`, `Completed`, `Cancelled`). Unpaid orders are prevented from entering kitchen preparation until payment is confirmed.
- **Payment Confirmation & Audit Trail:** Dedicated unpaid queue for Cash/QRIS confirmation (preventing duplicate confirmations) alongside a paid transaction history log showing which cashier confirmed each payment.
- **Menu, Categories & Table QR Cards:** CRUD for categories, menu items, live stock availability toggle, custom sort order (`PATCH /api/products/reorder`), Cloudinary photo uploads, and printable A5 PDF table QR cards via Android `PrintManager`.
- **Expenses & Surplus Reports:** Record daily operational expenses and inspect daily or monthly operating surplus (`Total Paid Revenue − Total Expenses`).
- **Receipt Printing & Order Alerts:** Branded digital receipts exportable to PDF or printable via `PrintManager`, plus background new-order monitoring (`OrderMonitorService`).

### Customer Web (`customer-web/`)
- **QR Table Resolution:** Automatically reads `?table=Meja%2001` from scanned table QR links with a manual table fallback for dine-in orders.
- **Browsing & Cart:** Scroll-spy category bar, live search, real-time stock badges, per-item kitchen notes, and Cash or QRIS payment selection.
- **Live Order Tracking:** Polls `GET /api/orders/track/:orderNumber` every 5 seconds to show kitchen progress and a digital receipt once paid.

### Backend REST API (`backend/`)
- **Atomic Prisma Transactions:** Multi-step mutations (cashier paid order creation and payment confirmation + kitchen queue transition) execute inside `prisma.$transaction`.
- **Health Check (`GET /api/health`):** Verifies live PostgreSQL connectivity (`SELECT 1`) and returns service status and uptime (`503` if the database is unreachable).
- **Dual-Mode Media Storage:** Uploads menu images to Cloudinary when credentials are configured, falling back to local `/uploads` in development.
- **Input Validation & Auth:** Global `ValidationPipe` (`whitelist: true`, `transform: true`), `bcrypt` password hashing, and `JwtAuthGuard` on all administrative mutations.

---

## Architecture Decisions & Trade-offs

1. **Single relational PostgreSQL database as source of truth across Web and Android:**
   - *Why:* Stock toggles, menu price updates, payment confirmations, and kitchen stage changes immediately reflect across both the customer web app and cashier tablets without synchronization conflicts.
   - *Trade-off:* Cashiers require an active network connection to submit orders and confirm payments; offline POS caching is not yet implemented.
2. **Short-interval HTTP polling (`5s` customer tracking, background service on Android) instead of WebSockets:**
   - *Why:* Keeps the NestJS backend stateless and resilient on low-cost single-container hosting where idle WebSocket connections drop behind load balancers.
   - *Trade-off:* Adds ~3–5 seconds of update latency compared to push notifications or WebSockets, and generates steady polling requests during busy shifts.
3. **Server-side total calculation & payment guard (`OrdersService` / `PaymentsService`):**
   - *Why:* Client carts submit only `productId` and `quantity`; the backend looks up authoritative prices and availability in PostgreSQL and enforces that unpaid orders cannot advance into kitchen preparation.
   - *Trade-off:* Price snapshots are copied into `OrderDetail` at order time, so historical receipts remain accurate even when menu prices change later.
4. **Domain logic extraction (`PosDomainLogic.kt` + `TokenProvider` interface) in Android:**
   - *Why:* Separating cart math, cash change calculation, kitchen transition rules, and token retrieval from Jetpack Compose screens and Android `SharedPreferences` enables fast JVM unit testing without an emulator.

---

## Known Limitations

- **No offline Android POS mode:** The Android app calls the REST API directly via Retrofit and does not queue walk-in orders locally if Wi-Fi/cellular drops.
- **Polling-based real-time updates:** Customer order tracking and Android incoming-order alerts poll the API rather than using WebSockets or Firebase Cloud Messaging (FCM).
- **Single-outlet data model:** Categories, products, tables, orders, and expenses assume one restaurant branch rather than a multi-tenant franchise hierarchy.
- **Thermal ESC/POS Bluetooth printing not included:** Receipts and table QR cards print via Android's standard `PrintManager` / PDF pipeline rather than direct Bluetooth ESC/POS commands.
- **Permissive CORS default (`origin: '*'`):** Simplifies local development and mobile access; production deployments behind a fixed web origin should restrict `CORS` to explicit allowlisted domains.

---

## API Endpoint Summary (`/api`)

| Module | Endpoints | Auth |
| :--- | :--- | :--- |
| **Health** | `GET /api/health` | Public |
| **Auth** | `POST /api/auth/login`, `GET /api/auth/me` | Public login / JWT |
| **Categories** | `GET /api/categories`, `GET /:id`, `POST`, `PUT /:id`, `DELETE /:id` | Public GET, JWT mutations |
| **Products** | `GET /api/products`, `GET /:id`, `POST`, `PUT /:id`, `PATCH /:id/availability`, `PATCH /reorder`, `POST /upload`, `DELETE /:id` | Public GET, JWT mutations |
| **Tables** | `GET /api/tables`, `GET /by-number/:tableNumber`, `GET /:id`, `POST`, `PUT /:id`, `DELETE /:id` | Public GET, JWT mutations |
| **Orders** | `POST /api/orders`, `POST /cashier`, `GET`, `GET /track/:orderNumber`, `GET /:id`, `GET /:id/receipt`, `PATCH /:id/status`, `POST /:id/cancel` | Public customer create & track; JWT cashier/admin |
| **Payments** | `POST /api/payments/confirm`, `GET /api/payments/unpaid`, `GET /api/payments/history` | JWT |
| **Expenses** | `GET /api/expenses`, `GET /:id`, `POST`, `PUT /:id`, `DELETE /:id` | JWT |
| **Reports** | `GET /api/reports/dashboard`, `GET /api/reports/financial?period=daily\|monthly` | JWT |

---

## Automated Tests & CI

[`.github/workflows/ci.yml`](.github/workflows/ci.yml) runs three parallel jobs on every push and pull request to `main`:

| Stack | Checks | Test Count | Command |
| :--- | :--- | :---: | :--- |
| **Backend (`backend/`)** | Prisma client generation, Jest unit & HTTP integration tests (`OrdersService`, `PaymentsService`, `ReportsService`, `HealthController`), TypeScript build | **15 tests** | `cd backend && npx prisma generate && npm test && npm run build` |
| **Android POS (`admin-android/`)** | JUnit 4 + OkHttp `MockWebServer` unit tests (`PosDomainLogic`, `ModelsAndUrlFormatter`, `AuthInterceptor`) & Debug APK build | **11 unit tests** | `cd admin-android && gradle testDebugUnitTest assembleDebug` |
| **Customer Web (`customer-web/`)** | TypeScript typecheck (`tsc`) & Vite production build | Build check | `cd customer-web && npm run build` |

---

## Running Locally

### Option 1 — Docker Compose

```bash
cp .env.example .env
docker compose up --build -d
docker compose exec backend npm run prisma:seed
```

- Customer Web: `http://localhost:5173` (test table QR: `http://localhost:5173/?table=Meja%2001`)
- Backend Health: `http://localhost:3000/api/health`

### Option 2 — Manual Local Run

```bash
# Backend
cd backend
cp .env.example .env
npm install
npx prisma generate
npx prisma migrate deploy
npx prisma db seed
npm test
npm run start:dev

# Customer Web (separate terminal)
cd customer-web
cp .env.example .env
npm install
npm run dev
```

### Android POS (`admin-android/`)
1. Copy `admin-android/local.properties.example` to `admin-android/local.properties` and set `sdk.dir`.
2. By default, `BuildConfig.API_BASE_URL` points to the live Railway API. To target a local backend, add `aroma.apiBaseUrl=http://10.0.2.2:3000/api/` (emulator) in `admin-android/local.properties`.
3. Seeded local dev accounts: `admin@kuliner.com` / `admin123` and `kasir@kuliner.com` / `kasir123`.

See [docs/INSTALLATION.md](docs/INSTALLATION.md) and [FEATURES.md](FEATURES.md) for additional setup details and business rules.
