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



## 1. System Overview



This repository contains three core applications:



| Component | Directory | Target Users | Core Technologies |
| :--- | :--- | :--- | :--- |
| **Customer Web** | `customer-web/` | Diners (*Dine In* via table QR & *Take Away*) | React 18, Vite 5, TypeScript, Tailwind CSS 3, Lucide React |
| **Admin Android POS** | `admin-android/` | Cashiers & restaurant operations managers | Native Kotlin, Jetpack Compose, Material 3, Retrofit 2, Coil |
| **Backend REST API** | `backend/` | Centralized API for Web & Android clients | NestJS 10, TypeScript, Prisma ORM 5, PostgreSQL 16, JWT, Multer + Cloudinary |



---



## 2. Implemented Features



### Customer Web (`customer-web`)

- **Automatic Table Detection via QR URL:** Automatically reads `?table=Meja 01` when customers scan a table QR code, with manual table input fallback for *Dine In* orders without a QR parameter.

- **Order Type Selection:** Supports both *Dine In* and *Take Away* flows.

- **Responsive Menu Browsing:** Sticky category filter bar (ordered by backend `sortOrder`), real-time search, responsive product cards (mobile-first to desktop), and live availability badges (*Available* / *Sold Out*).

- **Product Details & Kitchen Notes:** Detail modal with quantity controls and per-item special kitchen notes.

- **Cart & Checkout:** Interactive order ticket drawer with quantity editing, item removal, optional customer name, and payment method selection (**QRIS** or **Cash / Pay at Cashier**).

- **Live Order Tracking & Digital Receipt:** Automatic status polling every 5 seconds (`GET /api/orders/track/:orderNumber`), kitchen progress stages, QRIS display for cashier verification, and a digital receipt summary once paid.



### Admin Android POS (`admin-android`)

- **Cashier/Admin Authentication:** JWT-based login (`TokenManager` + `AuthInterceptor`) and **Profile & Account** screen with logout confirmation.

- **Operations Dashboard:** Real-time summary of today's paid revenue, paid transaction count, completed orders, active kitchen queue, unpaid bills, and quick-access operational shortcuts.

- **Manual Cashier POS:** Walk-in order creation for *Dine In* (table picker) and *Take Away* with a bottom-sheet cart and Cash/QRIS payment options.

- **Order Management & Kitchen Workflow:** Status filtering (`Unpaid`, `Queued`, `Cooking`, `Ready`, `Completed`, `Cancelled`), order details, step-by-step kitchen status transitions for paid orders, unpaid order cancellation, and digital receipts.

- **Payment Confirmation & History:** Unpaid order queue for cashier Cash/QRIS verification alongside a paid transaction history tab.

- **Menu & Custom Order Management:** Create/edit/delete menu items, real-time availability toggle synced to Customer Web, gallery photo uploads (Cloudinary / local fallback), and custom product ordering (`PATCH /api/products/reorder`).

- **Category & Table QR Management:** Full CRUD for menu categories and dining tables, including generated table QR ordering links.

- **Operational Expenses & Surplus Reports:** Daily operational expense tracking and daily/monthly financial surplus reports (*Operational Surplus = Total Paid Revenue − Total Expenses*).

- **Digital Receipt, Printing & PDF Export:** Branded *Ayam Goreng Lengkuas Aroma* receipt view, direct printing via Android `PrintManager`, and PDF export to `Downloads`.

- **Incoming Order Alerts & Notification Center:** Background order monitoring via `OrderMonitorService`, unread navigation badges, and a dedicated `NotificationsScreen`.



### Backend REST API (`backend`)

- **Modular NestJS Architecture:** Dedicated modules for `auth`, `categories`, `products`, `tables`, `orders`, `payments`, `expenses`, and `reports`.

- **Dual-Mode Image Uploads:** Automatically uploads menu photos to Cloudinary when credentials are present, falling back to local `/uploads` during local development.

- **Security & Data Integrity:** `bcrypt` password hashing, `JwtAuthGuard` route protection, global DTO validation (`ValidationPipe`), and atomic Prisma transactions (`prisma.$transaction`) for critical operations.



---



## 3. Visual Identity (Aroma POS Design System)



Customer Web and Admin Android share a unified design language:



| Token | Hex Code | Usage |
| :--- | :--- | :--- |
| **Deep Roast Ink** | `#171311` | Primary text, active controls, order ticket & ledger headers |
| **Lengkuas Vermilion (Primary)** | `#C84319` | Primary actions, brand highlights, checkout & POS CTAs |
| **Pandan Leaf Green (Success)** | `#14533C` | Active table tags, paid status, payment confirmations |
| **Alabaster Paper (Canvas)** | `#FBF9F5` | Main page and screen background |
| **Pure White (Surface)** | `#FFFFFF` | Cards, ticket panels, form inputs, modals, drawers |
| **Warning / Error / Info** | `#B4690E` / `#B92D26` / `#1D5A7E` | Pending payment, cancellations/expenses, kitchen queue |



Full design specifications are documented in [DESIGN.md](DESIGN.md).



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



Detailed system architecture and database ERD are available in [docs/ARCHITECTURE.md](https://www.google.com/search?q=docs/ARCHITECTURE.md).



---



## 5. Repository Structure



```text

kuliner-msme/

├── .github/workflows/ci.yml             # Parallel GitHub Actions CI (Backend + Customer Web)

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

│   │       │                            # Products, Categories, Tables, Expenses, Reports,

│   │       │                            # ReceiptDialog, Notifications, Profile

│   │       ├── theme/                   # Color.kt, Type.kt, Theme.kt (Aroma POS Design System)

│   │       └── util/                    # UserDisplay.kt

│   ├── local.properties.example         # Template for sdk.dir & local aroma.apiBaseUrl

│   └── app/build.gradle.kts             # BuildConfig API_BASE_URL (debug: 10.0.2.2:3000)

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

│   ├── public/logo-aroma.png

│   ├── src/

│   │   ├── components/                  # Header, HeroSection, CategoryBar, ProductCard,

│   │   │                                # ProductDetailModal, CartDrawer, OrderTrackingModal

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

│   ├── ARCHITECTURE.md                  # System architecture & database ERD

│   └── INSTALLATION.md                  # Local setup guide (Docker, manual, Android Studio)

├── .env.example                         # Local full-stack environment template

├── docker-compose.yml                   # PostgreSQL, Backend, and Customer Web orchestration

├── PROJECT.md                           # Project goals & tech stack summary

├── FEATURES.md                          # Implemented feature specification & business rules

├── DESIGN.md                            # Aroma POS Design System guide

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

   - **Debug (default Emulator to local backend):** `http://10.0.2.2:3000/api/`

   - **Local override (optional in `admin-android/local.properties`):** add `aroma.apiBaseUrl=http://<LOCAL-PC-IP>:3000/api/` for physical devices on the same Wi-Fi

   - **Release:** `https://kuliner-msme-production.up.railway.app/api/`

3. Run the app on an Emulator/physical device and sign in with the seeded development accounts:

   - Admin: `admin@kuliner.com` / `admin123`

   - Cashier: `kasir@kuliner.com` / `kasir123`



Full installation steps, Prisma Studio usage, and troubleshooting are documented in [docs/INSTALLATION.md](https://www.google.com/search?q=docs/INSTALLATION.md).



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

- [DESIGN.md](DESIGN.md) — Aroma POS visual design system for Web & Android.

- [docs/ARCHITECTURE.md](https://www.google.com/search?q=docs/ARCHITECTURE.md) — Architecture diagrams, data flows, and database ERD.

- [docs/INSTALLATION.md](https://www.google.com/search?q=docs/INSTALLATION.md) — Local setup guide for Docker, database, and Android Studio.
