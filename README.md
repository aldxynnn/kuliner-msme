# AROMA POS

QR table self-ordering and Android cashier operations platform built for **Ayam Goreng Lengkuas Aroma**, a local culinary MSME.

[![CI](https://github.com/aldxynnn/kuliner-msme/actions/workflows/ci.yml/badge.svg)](https://github.com/aldxynnn/kuliner-msme/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
![NestJS](https://img.shields.io/badge/NestJS-10-E0234E?logo=nestjs&logoColor=white)
![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=black)
![Kotlin](https://img.shields.io/badge/Android-Kotlin_Compose-7F52FF?logo=kotlin&logoColor=white)

**Live Customer Web:** [aroma-ayam-goreng-lengkuas.vercel.app](https://aroma-ayam-goreng-lengkuas.vercel.app) · **Android POS APK:** [GitHub Releases](https://github.com/aldxynnn/kuliner-msme/releases/latest)

---

## Overview & Problem Context

Started as a university project working directly with the owner of **Ayam Goreng Lengkuas Aroma** (and tested directly with the business). Previously, customer orders were recorded manually on paper — leading to misread or missed orders during peak hours, long counter queues when the stall got busy, and difficult end-of-day sales reconciliation.

AROMA POS addresses these bottlenecks with three unified components backed by a single **NestJS + Prisma + PostgreSQL** API:

| Component | Directory | Target Users | Core Technologies |
| :--- | :--- | :--- | :--- |
| **Customer Web** | `customer-web/` | Diners (*Dine-in* via table QR & *Take-away*) | React 18, Vite 5, TypeScript, Tailwind CSS 3 |
| **Admin Android POS** | `admin-android/` | Cashiers & restaurant owner | Native Kotlin, Jetpack Compose, Material 3, Retrofit 2, Coil |
| **Backend REST API** | `backend/` | Shared transactional API for Web & Android | NestJS 10, TypeScript, Prisma ORM 5, PostgreSQL 16, JWT, Cloudinary |

### Key Technical Decisions
- **Single REST API as the source of truth:** Web self-orders and walk-in cashier orders hit the same NestJS endpoints and Prisma transactions (`prisma.$transaction`), keeping menu availability, order states, and payment totals consistent across devices.
- **Native Android POS for counter staff:** Cashiers work from an Android phone or tablet at the counter, so a dedicated Jetpack Compose app with background order alerts (`OrderMonitorService`) and native `PrintManager` receipt/QR printing fits their daily flow better than a browser tab.
- **Low-friction UI for non-technical users:** Kept table QR ordering zero-login for diners and streamlined cashier actions into clear one-tap status transitions.

---

## Screenshots

### Customer Web (`customer-web`)
| Menu & Featured Dishes | Order Ticket Drawer |
| :---: | :---: |
| <img src="docs/screenshots/customer-web-mobile.png" width="280" alt="Customer Web — Menu" /> | <img src="docs/screenshots/customer-web-nota.png" width="280" alt="Customer Web — Order Ticket" /> |

### Admin Android POS (`admin-android`)
| Operations Dashboard | Cashier POS | Tables & Printable QR Cards |
| :---: | :---: | :---: |
| <img src="docs/screenshots/android-pos-dashboard.png" width="250" alt="Android POS — Dashboard" /> | <img src="docs/screenshots/android-pos-kasir.png" width="250" alt="Android POS — Cashier" /> | <img src="docs/screenshots/android-pos-tables-qr.png" width="250" alt="Android POS — Tables and QR" /> |

---

## Core Features

- **QR Table Self-Ordering (`customer-web`):** Automatically detects the table from `?table=Meja 01` (with manual dine-in and take-away fallback), supports per-item kitchen notes, Cash/QRIS payment selection, and live 5-second kitchen status tracking with digital receipts.
- **Cashier POS & Priority Queue (`admin-android`):** Walk-in order entry with change calculator, unpaid payment confirmation queue, live kitchen workflow (`Unpaid → Queued → Cooking → Ready → Completed`), and background incoming-order notifications.
- **Menu, Stock & Table QR Management:** Full CRUD for categories, menu items, real-time stock toggles, Cloudinary photo uploads (with local `/uploads` fallback), and printable A5 PDF table QR cards.
- **Operational Expenses & Financial Surplus:** Daily expense logging and daily/monthly operational surplus reporting (`Total Paid Revenue − Total Expenses`), plus printable/exportable PDF receipts.

Detailed business rules and specifications are documented in [FEATURES.md](FEATURES.md).

---

## System Architecture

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

Detailed sequence diagrams and database ERD are in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

---

## Repository Structure

```text
kuliner-msme/
├── .github/workflows/ci.yml             # Parallel CI (Backend, Customer Web & Android POS)
├── admin-android/                       # Native Android POS App (Kotlin + Jetpack Compose)
│   └── app/src/main/java/com/kuliner/msme/admin/
│       ├── data/                        # ApiService, RetrofitClient, AuthInterceptor, models
│       ├── notification/                # OrderMonitorService, NotificationCenter
│       └── ui/                          # Screens (Dashboard, Orders, Cashier, Payments, Tables, Reports)
├── backend/                             # NestJS + Prisma REST API
│   ├── prisma/                          # schema.prisma, migrations/, seed.ts
│   └── src/                             # auth, categories, products, tables, orders, payments, expenses, reports
├── customer-web/                        # React + Vite + Tailwind customer ordering web app
│   └── src/                             # components/, api.ts, types.ts, App.tsx
├── docs/                                # ARCHITECTURE.md, INSTALLATION.md, screenshots/
├── docker-compose.yml                   # Local PostgreSQL, Backend, and Customer Web stack
├── DESIGN.md                            # Visual design system for Web & Android
├── FEATURES.md                          # Implemented features & business rules
└── PROJECT.md                           # Project goals & scope
```

---

## API Endpoint Summary (`/api`)

| Module | Key Endpoints | Auth |
| :--- | :--- | :--- |
| **Auth** | `POST /api/auth/login`, `GET /api/auth/me` | Public / JWT |
| **Categories & Products** | `GET/POST/PUT/DELETE /api/categories`, `/api/products`, `PATCH /api/products/:id/availability`, `POST /api/products/upload` | Public GET, JWT Mutations |
| **Tables** | `GET/POST/PUT/DELETE /api/tables`, `GET /api/tables/by-number/:tableNumber` | Public GET, JWT Mutations |
| **Orders** | `POST /api/orders`, `POST /api/orders/cashier`, `GET /api/orders/track/:orderNumber`, `PATCH /api/orders/:id/status`, `POST /api/orders/:id/cancel` | Public Customer, JWT Staff |
| **Payments** | `POST /api/payments/confirm`, `GET /api/payments/unpaid`, `GET /api/payments/history` | JWT |
| **Expenses & Reports** | `GET/POST/PUT/DELETE /api/expenses`, `GET /api/reports/dashboard`, `GET /api/reports/financial` | JWT |

---

## Running Locally

### Docker Compose (Full Stack)

```bash
git clone https://github.com/aldxynnn/kuliner-msme.git
cd kuliner-msme
cp .env.example .env
docker compose up --build -d
docker compose exec backend npm run prisma:seed
```

- **Customer Web:** `http://localhost:5173` (sample table QR: `http://localhost:5173/?table=Meja%2001`)
- **Backend API:** `http://localhost:3000/api/products`

### Admin Android (`admin-android`)

1. Open `admin-android/` in Android Studio (or copy `admin-android/local.properties.example` to `admin-android/local.properties`).
2. To override the default Railway backend during local dev, set `aroma.apiBaseUrl=http://10.0.2.2:3000/api/` in `local.properties`.
3. Seeded development accounts: `admin@kuliner.com` / `admin123` or `kasir@kuliner.com` / `kasir123`.

See [docs/INSTALLATION.md](docs/INSTALLATION.md) for manual setup without Docker and environment variable details.

---

## Production Deployment & Testing

| Component | Platform | Endpoint / URL |
| :--- | :--- | :--- |
| **Customer Web** | Vercel | `https://aroma-ayam-goreng-lengkuas.vercel.app` |
| **Backend REST API** | Railway | `https://kuliner-msme-production.up.railway.app/api` |
| **Database** | Neon PostgreSQL | Managed PostgreSQL (Pooled + Direct URL) |
| **Media Storage** | Cloudinary CDN | Menu image uploads |

- **CI & Testing:** GitHub Actions currently verifies Backend, Customer Web, and Android POS builds on every push. Automated backend unit/integration tests (Jest) for order transitions, payment confirmation, and surplus reports are planned next.

## License

MIT — see [LICENSE](LICENSE).
