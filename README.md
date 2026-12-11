# AROMA POS — Culinary MSME Self-Ordering & Cashier Operations Platform

[![CI](https://github.com/aldxynnn/kuliner-msme/actions/workflows/ci.yml/badge.svg)](https://github.com/aldxynnn/kuliner-msme/actions/workflows/ci.yml)

[![NestJS](https://img.shields.io/badge/Backend-NestJS_v10-E0234E?logo=nestjs&logoColor=white)](https://nestjs.com)
[![React](https://img.shields.io/badge/Customer_Web-React_v18-61DAFB?logo=react&logoColor=black)](https://react.dev)
[![Kotlin](https://img.shields.io/badge/Android_POS-Native_Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI_Framework-Jetpack_Compose-4285F4?logo=android&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Prisma ORM](https://img.shields.io/badge/Database_ORM-Prisma_v5-2D3748?logo=prisma&logoColor=white)](https://www.prisma.io)
[![PostgreSQL](https://img.shields.io/badge/Database-PostgreSQL_v16-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org)
[![Tailwind CSS](https://img.shields.io/badge/Styling-Tailwind_CSS_v3-06B6D4?logo=tailwindcss&logoColor=white)](https://tailwindcss.com)
[![Cloudinary](https://img.shields.io/badge/Media_Storage-Cloudinary_CDN-3448C5?logo=cloudinary&logoColor=white)](https://cloudinary.com)

**AROMA POS** is an integrated self-ordering and cashier operations platform built for the culinary MSME **AROMA – Ayam Goreng Lengkuas**. Every client connects to a unified **NestJS + Prisma REST API** backed by a single **PostgreSQL** database as the *Single Source of Truth*.

**Live Customer Web Demo:** [https://aroma-ayam-goreng-lengkuas.vercel.app](https://aroma-ayam-goreng-lengkuas.vercel.app)

---

## Screenshots (TAMPAH Redesign)

### Customer Web (`customer-web`)
| Menu & Pilihan Dapur | Nota Pesanan Drawer |
| :---: | :---: |
| <img src="docs/screenshots/customer-web-mobile.png" width="280" alt="Customer Web — Menu & Pilihan Dapur" /> | <img src="docs/screenshots/customer-web-nota.png" width="280" alt="Customer Web — Nota Pesanan Drawer" /> |

### Admin Android POS (`admin-android`)
| Operations Dashboard | Kasir POS | Meja & Kartu QR (Cetak A5 PDF) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/android-pos-dashboard.png" width="250" alt="Android POS — Operations Dashboard" /> | <img src="docs/screenshots/android-pos-kasir.png" width="250" alt="Android POS — Kasir POS" /> | <img src="docs/screenshots/android-pos-tables-qr.png" width="250" alt="Android POS — Kartu QR Meja & Cetak QR" /> |

---

## 1. System Overview

This repository contains three core applications:

| Component | Directory | Target Users | Core Technologies |
| :--- | :--- | :--- | :--- |
| **Customer Web** | `customer-web/` | Diners (*Makan di sini* via table QR & *Bawa pulang*) | React 18, Vite 5, TypeScript, Tailwind CSS 3, Lucide React |
| **Admin Android POS** | `admin-android/` | Cashiers & restaurant operations managers | Native Kotlin, Jetpack Compose, Material 3, Retrofit 2, Coil |
| **Backend REST API** | `backend/` | Centralized API for Web & Android clients | NestJS 10, TypeScript, Prisma ORM 5, PostgreSQL 16, JWT, Multer + Cloudinary |

---

## 2. Implemented Features

### Customer Web (`customer-web`)

- **Automatic Table Detection via QR URL:** Automatically reads `?table=Meja 01` when customers scan a table QR code, with manual table input fallback for *Makan di sini* (*Dine In*) orders without a QR parameter.
- **Order Type Selection:** Supports both *Makan di sini* (*Dine In*) and *Bawa pulang* (*Take Away*) flows directly from the header and Nota drawer.
- **Compact *Pilihan Dapur* Spotlight & Scroll-Spy Menu:** Featured *Pilihan Dapur* spotlight with quick-switch `01 / 02 / 03` tabs, circular *Plate* dish framing, *Kremes* burst feedback, sticky scroll-spy category rail (`CategoryBar`) with live counts, real-time search, and *Available* / *Sold Out* badges.
- **Product Details & Kitchen Notes:** Detail modal with quantity controls and per-item special kitchen notes (*Catatan*).
- **Interactive *Nota Pesanan* Drawer & *NotaDock*:** Perforated-ticket style cart drawer with quantity editing, item removal, *Lengkapi Mejamu* add-on suggestions, optional customer name, and payment method selection (**QRIS** or **Cash / Bayar di Kasir**).
- **Live *Tiket Dapur* Tracking & Digital Receipt:** Automatic status polling every 5 seconds (`GET /api/orders/track/:orderNumber`), kitchen progress stages, QRIS display for cashier verification, and a digital receipt summary once paid.

### Admin Android POS (`admin-android`)

- **Cashier/Admin Authentication:** JWT-based login (`TokenManager` + `AuthInterceptor`) and **Profile & Account** screen with logout confirmation.
- **Light Operations Dashboard & Priority Queue:** Real-time summary of today's paid revenue, transaction count, completed orders, average ticket, kitchen stage counters (*Bayar*, *Antre*, *Goreng*, *Siap*), and an **Antrean Prioritas** (*Priority Queue*) with real-time order age badges, one-tap kitchen actions, and quick-access shortcuts.
- **Manual Kasir POS:** Walk-in order creation for *Di sini* (table picker) and *Bungkus* (*Take Away*) with circular *Plate* menu cards, fast search, category pills, and a bottom-sheet Nota with Cash/QRIS payment and change calculator.
- **Order Management & Kitchen Workflow:** Status filtering (`Unpaid`, `Queued`, `Cooking`, `Ready`, `Completed`, `Cancelled`), order details, step-by-step kitchen status transitions for paid orders, unpaid order cancellation, and digital receipts.
- **Payment Confirmation & History:** Unpaid order queue for cashier Cash/QRIS verification alongside a paid transaction history tab.
- **Menu & Custom Order Management:** Create/edit/delete menu items, real-time availability toggle synced to Customer Web, gallery photo uploads (Cloudinary / local fallback), and custom product ordering (`PATCH /api/products/reorder`).
- **Category & Table QR Management (`Meja & QR`):** Full CRUD for menu categories and dining tables (`TERISI` / `KOSONG`), plus a branded **Kartu QR Meja** dialog with native A5 PDF **Cetak QR** (`PrintManager`), **Simpan** (save image), and **Bagikan** (share QR card).
- **Operational Expenses & Surplus Reports:** Daily operational expense tracking and daily/monthly financial surplus reports (*Operational Surplus = Total Paid Revenue − Total Expenses*).
- **Digital Receipt, Printing & PDF Export:** Branded *Ayam Goreng Lengkuas Aroma* receipt view, direct printing via Android `PrintManager`, and PDF export to `Downloads`.
- **Incoming Order Alerts & Notification Center:** Background order monitoring via `OrderMonitorService`, unread navigation badges, and a dedicated `NotificationsScreen`.

### Backend REST API (`backend`)

- **Modular NestJS Architecture:** Dedicated modules for `auth`, `categories`, `products`, `tables`, `orders`, `payments`, `expenses`, and `reports`.
- **Dual-Mode Image Uploads:** Automatically uploads menu photos to Cloudinary when credentials are present, falling back to local `/uploads` during local development.
- **Security & Data Integrity:** `bcrypt` password hashing, `JwtAuthGuard` route protection, global DTO validation (`ValidationPipe`), and atomic Prisma transactions (`prisma.$transaction`) for critical operations.

---

## 3. Visual Identity (TAMPAH Design System)

Customer Web and Admin Android share the unified **TAMPAH** (*Warung Rempah, Dirakit Presisi*) design language and bespoke **Aroma** vector logo (`dark`, `light`, `mono`, and Android Adaptive Icon):

| Token | Hex Code | Usage |
| :--- | :--- | :--- |
| **Arang 900** | `#1B1411` | Primary text, masthead accents, NotaDock, navigation bar & ledger headers |
| **Nasi 100 / Nasi 50** | `#F4ECDD` / `#FBF7EF` | Warm anti-glare canvas, Nota paper surfaces, ticket cards, bottom sheets |
| **Plate White** | `#FFFFFF` | Circular *Plate* dish framing & high-contrast QR codes |
| **Sambal 600** | `#C2361F` | Primary actions (`+`, *Kirim pesanan*, *Kasir*, *Cetak QR*) |
| **Kremes 400** | `#E2A03A` | Gold highlights, *Pilihan Dapur* accents, *Kremes* burst particles |
| **Daun 600 / Blirik 600 / Cabai 800** | `#2F6B3E` / `#1F4A52` / `#7E1A10` | Paid/ready/detected table, kitchen queue, cancellations & expenses |

Typography uses **Gloock** (display & wordmark), **Plus Jakarta Sans** (UI & body), and **IBM Plex Mono** (ticket IDs, table codes, receipts). Full design specifications are documented in [DESIGN.md](DESIGN.md).

---

## 4. System Architecture

```mermaid
flowchart TD
    subgraph Clients["Client Applications"]
        A["Customer Web\n(React + Vite + Tailwind)"]
        B["Admin Android POS\n(Kotlin + Jetpack Compose)"]
    end

    subgraph Server["Backend & Storage"]
        C["Backend REST API\n(NestJS + Prisma ORM)"]
        D["PostgreSQL 16\n(Neon / Local Docker)"]
        E["Media Storage\n(Cloudinary CDN / Local /uploads)"]
    end

    A -->|REST API| C
    B -->|Retrofit 2 + JWT| C
    C -->|Prisma Client| D
    C -->|Upload Menu Photos| E
    A -.->|Render Menu Photos| E
    B -.->|Render Menu Photos| E
```

Detailed system architecture and database ERD are available in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

---

## 5. Repository Structure

```text
kuliner-msme/
├── .github/workflows/ci.yml             # Parallel GitHub Actions CI (Backend, Customer Web & Android POS)
├── admin-android/                       # Native Android POS App (Kotlin + Compose + Material 3)
│   ├── app/src/main/java/com/kuliner/msme/admin/
│   │   ├── MainActivity.kt              # Entry point & auth session handling
│   │   ├── data/
│   │   │   ├── api/                     # ApiService, RetrofitClient, AuthInterceptor, TokenManager
│   │   │   └── model/                   # Data models & image/QR URL helpers
│   │   ├── notification/                # OrderMonitorService, NotificationCenter, OrderNotifier
│   │   └── ui/
│   │       ├── MainScreen.kt            # Main navigation shell & bottom navigation bar
│   │       ├── components/              # AromaComponents, NotificationComponents
│   │       ├── screens/                 # Login, Dashboard, Orders, CashierOrder, Payments,
│   │       │                            # ManageHub, Products, Categories, Tables, Expenses,
│   │       │                            # Reports, ReceiptDialog, Notifications, Profile
│   │       ├── theme/                   # Color.kt, Type.kt, Theme.kt (TAMPAH Design System)
│   │       └── util/                    # UserDisplay.kt
│   ├── local.properties.example         # Template for sdk.dir & local aroma.apiBaseUrl
│   └── app/build.gradle.kts             # BuildConfig API_BASE_URL (default: Railway production)
│
├── backend/                             # Backend REST API (NestJS + Prisma ORM)
│   ├── prisma/                          # schema.prisma, migrations/, seed.ts
│   ├── src/
│   │   ├── auth/                        # JWT login, guards, decorators
│   │   ├── categories/                  # Menu category CRUD
│   │   ├── products/                    # Product CRUD, photo uploads, stock toggle, reorder
│   │   ├── tables/                      # Table CRUD & QR ordering link generator
│   │   ├── orders/                      # Customer/cashier orders, live tracking, kitchen flow, receipts
│   │   ├── payments/                    # Payment confirmation, unpaid queue, payment history
│   │   ├── expenses/                    # Operational expense CRUD
│   │   ├── reports/                     # Dashboard KPIs & daily/monthly surplus reports
│   │   └── prisma/                      # PrismaService & PrismaModule
│   ├── .env.example                     # Local backend env template
│   ├── Dockerfile
│   └── package.json
│
├── customer-web/                        # Customer Ordering Website (React + Vite + Tailwind)
│   ├── public/                          # favicon.svg, apple-touch-icon.png
│   ├── src/
│   │   ├── components/                  # Header, HeroSection, CategoryBar, ProductCard,
│   │   │                                # ProductDetailModal, CartDrawer, NotaDock,
│   │   │                                # OrderTrackingModal, brand/ (AromaLogo, Plate, etc.)
│   │   ├── utils/format.ts              # IDR currency & Indonesian date formatting
│   │   ├── api.ts                       # REST API client & getImageUrl() resolver
│   │   ├── types.ts                     # TypeScript interfaces
│   │   ├── App.tsx                      # Main ordering interface
│   │   └── index.css                    # Design tokens & transitions
│   ├── .env.example                     # Local VITE_API_BASE_URL template
│   ├── Dockerfile
│   ├── tailwind.config.js
│   └── package.json
│
├── docs/
│   ├── screenshots/                     # Redesigned Customer Web & Android POS screenshots
│   ├── ARCHITECTURE.md                  # System architecture & database ERD
│   └── INSTALLATION.md                  # Local setup guide (Docker, manual, Android Studio)
├── .env.example                         # Local full-stack environment template
├── docker-compose.yml                   # PostgreSQL, Backend, and Customer Web orchestration
├── PROJECT.md                           # Project goals & tech stack summary
├── FEATURES.md                          # Implemented feature specification & business rules
├── DESIGN.md                            # TAMPAH visual design system guide for Web & Android
├── LICENSE                              # MIT License
└── README.md                            # Main repository documentation
```

---

## 6. Running Locally

### Option A: Docker Compose (Recommended for Full Stack)

```bash
# 1. Clone the repository
git clone https://github.com/aldxynnn/kuliner-msme.git
cd kuliner-msme

# 2. Copy environment configuration
cp .env.example .env

# 3. Build and start PostgreSQL, Backend, and Customer Web
docker compose up --build -d

# 4. Seed initial data (idempotent)
docker compose exec backend npm run prisma:seed
```

Local service endpoints:
- **Customer Web:** `http://localhost:5173` (test table QR: `http://localhost:5173/?table=Meja%2001`)
- **Backend API:** `http://localhost:3000/api/products`

### Option B: Run Backend & Customer Web Without Docker

```bash
# 1. Backend (ensure PostgreSQL is running & copy .env template)
cd backend
cp .env.example .env    # adjust DATABASE_URL / DIRECT_URL if needed
npm install
npx prisma generate
npx prisma migrate deploy
npx prisma db seed      # automatically loads .env & seeds idempotently
npm run build
npm run start:dev       # or: node dist/src/main.js

# 2. Customer Web (separate terminal)
cd customer-web
cp .env.example .env    # VITE_API_BASE_URL=http://localhost:3000/api
npm install
npm run dev             # available at http://localhost:5173
```

### Running Admin Android (`admin-android`)
1. Copy `admin-android/local.properties.example` to `admin-android/local.properties` and set `sdk.dir` (or let Android Studio generate it automatically when opening `admin-android/`).
2. `BuildConfig.API_BASE_URL` in `admin-android/app/build.gradle.kts` is configured per build type:
   - **Debug (default):** `https://kuliner-msme-production.up.railway.app/api/`
   - **Local override (optional in `admin-android/local.properties`):** add `aroma.apiBaseUrl=http://10.0.2.2:3000/api/` for Emulator or `http://<LOCAL-PC-IP>:3000/api/` for physical devices on the same Wi-Fi
   - **Release:** `https://kuliner-msme-production.up.railway.app/api/`
3. Run the app on an Emulator/physical device and sign in with the seeded development accounts:
   - Admin: `admin@kuliner.com` / `admin123`
   - Cashier: `kasir@kuliner.com` / `kasir123`

Full installation steps, Prisma Studio usage, and troubleshooting are documented in [docs/INSTALLATION.md](docs/INSTALLATION.md).

---

## 7. Environment Configuration

`.env.example` provides the baseline local development variables:

```env
# Database Configuration (Docker Compose / PostgreSQL)
POSTGRES_USER=kuliner_user
POSTGRES_PASSWORD=kuliner_pass
POSTGRES_DB=kuliner_db
POSTGRES_PORT=5433
DATABASE_URL="postgresql://kuliner_user:kuliner_pass@localhost:5433/kuliner_db?schema=public"
DIRECT_URL="postgresql://kuliner_user:kuliner_pass@localhost:5433/kuliner_db?schema=public"

# Backend Configuration
PORT=3000
JWT_SECRET=kuliner_msme_jwt_secret_dev_key_2025
FRONTEND_URL=http://localhost:5173

# Frontend Configuration (Build-time Vite API URL)
VITE_API_BASE_URL=http://localhost:3000/api
```

For production cloud image uploads, add the optional Cloudinary credentials to the backend environment (never commit real secrets to Git):

```env
CLOUDINARY_CLOUD_NAME=<cloud_name>
CLOUDINARY_API_KEY=<api_key>
CLOUDINARY_API_SECRET=<api_secret>
```

---

## 8. API Endpoint Summary (`/api`)

| Module | Methods & Paths | Auth | Description |
| :--- | :--- | :--- | :--- |
| **Auth** | `POST /api/auth/login`, `GET /api/auth/me` | Public / JWT | Cashier/admin login & active user profile |
| **Categories** | `GET /api/categories`, `GET /api/categories/:id`, `POST /api/categories`, `PUT /api/categories/:id`, `DELETE /api/categories/:id` | Public GET, JWT Mutations | Menu category management |
| **Products** | `GET /api/products`, `GET /api/products/:id`, `POST /api/products`, `PUT /api/products/:id`, `PATCH /api/products/:id/availability`, `PATCH /api/products/reorder`, `POST /api/products/upload`, `DELETE /api/products/:id` | Public GET, JWT Mutations | Menu catalog, photo upload, stock toggle, and custom ordering |
| **Tables** | `GET /api/tables`, `GET /api/tables/by-number/:tableNumber`, `GET /api/tables/:id`, `POST /api/tables`, `PUT /api/tables/:id`, `DELETE /api/tables/:id` | Public GET, JWT Mutations | Dining table & QR ordering URL management |
| **Orders** | `POST /api/orders`, `POST /api/orders/cashier`, `GET /api/orders`, `GET /api/orders/track/:orderNumber`, `GET /api/orders/:id`, `GET /api/orders/:id/receipt`, `PATCH /api/orders/:id/status`, `POST /api/orders/:id/cancel` | Public Customer, JWT Cashier/Admin | Ordering, live tracking, kitchen transitions, cancellations, and receipts |
| **Payments** | `POST /api/payments/confirm`, `GET /api/payments/unpaid`, `GET /api/payments/history` | JWT | Payment confirmation & paid transaction history |
| **Expenses** | `GET /api/expenses`, `GET /api/expenses/:id`, `POST /api/expenses`, `PUT /api/expenses/:id`, `DELETE /api/expenses/:id` | JWT | Operational expense tracking |
| **Reports** | `GET /api/reports/dashboard`, `GET /api/reports/financial?period=daily\|monthly` | JWT | Dashboard KPIs & daily/monthly operational surplus reports |

---

## 9. Production Deployment

| Component | Platform | Endpoint / URL |
| :--- | :--- | :--- |
| **Customer Web** | Vercel | `https://aroma-ayam-goreng-lengkuas.vercel.app` |
| **Backend REST API** | Railway | `https://kuliner-msme-production.up.railway.app/api` |
| **Database** | Neon PostgreSQL | Serverless PostgreSQL (Pooled + Direct URL) |
| **Media Storage** | Cloudinary CDN | Production menu image storage |

---

## 10. Related Documentation

- [PROJECT.md](PROJECT.md) — Project goals, actual tech stack, and scope.
- [FEATURES.md](FEATURES.md) — Implemented feature specification & business rules.
- [DESIGN.md](DESIGN.md) — TAMPAH visual design system for Web & Android.
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — Architecture diagrams, data flows, and database ERD.
- [docs/INSTALLATION.md](docs/INSTALLATION.md) — Local setup guide for Docker, database, and Android Studio.
