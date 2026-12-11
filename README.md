# AROMA POS

QR table ordering and an Android cashier app for a real culinary MSME.

[![CI](https://github.com/aldxynnn/kuliner-msme/actions/workflows/ci.yml/badge.svg)](https://github.com/aldxynnn/kuliner-msme/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
![NestJS](https://img.shields.io/badge/NestJS-10-E0234E?logo=nestjs&logoColor=white)
![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=black)
![Kotlin](https://img.shields.io/badge/Android-Kotlin_Compose-7F52FF?logo=kotlin&logoColor=white)

**Links:** [Live Customer Web](https://aroma-ayam-goreng-lengkuas.vercel.app) · [Android POS APK](https://github.com/aldxynnn/kuliner-msme/releases/latest)

---

**What:** A QR table-ordering web app and an Android cashier (POS) app for **Ayam Goreng Lengkuas Aroma**, a local culinary MSME.

**Why:** Before this app, orders were written manually on paper — they often got mixed up or missed during rush hour, daily sales recaps were hard to track, and customers had to queue when the stall got busy. Table QR self-ordering lets diners order directly from their seat without queuing. This started as a university project built for the owner as a real client and was tested with the business.

**Key decisions**
- **One shared API for web and Android** — menu, orders, and status stay consistent no matter where an order comes from.
- **PostgreSQL + Prisma** — orders and payments need reliable transactions (`prisma.$transaction`).
- **Native Android for the cashier** — cashiers operate from an Android phone or tablet at the counter, so a native Jetpack Compose app fits their workflow better than a mobile browser tab.
- **Kept the UI simple** — the users are cashiers and a restaurant owner, not technical staff.

**What I learned**
- Building for a real MSME taught me that clear workflows for non-technical users matter more than adding extra features.
- Keeping web and mobile clients aligned on a single REST API and shared data model avoids duplicate business logic.

**How I built this:** AI-assisted development. I owned the requirements with the client, the database design and architecture, and I reviewed, tested, and deployed the result.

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

- **Table QR self-ordering (Customer Web):** Scanning a table QR (`?table=Meja 01`) pre-fills the table number for dine-in orders, with take-away and manual table fallback.
- **Live order tracking & digital receipt:** Customers track kitchen status (queued, cooking, ready) with automatic polling and receive a digital receipt once paid.
- **Walk-in cashier POS (Android):** Cashiers create dine-in or take-away orders, confirm Cash or QRIS payments, and print or export PDF receipts via Android `PrintManager`.
- **Kitchen queue & status workflow:** Staff move paid orders through `Queued → Cooking → Ready → Completed`, with background order notifications (`OrderMonitorService`).
- **Menu & table QR management:** Full CRUD for categories, dishes, real-time stock toggles, Cloudinary photo uploads, and printable A5 table QR cards.
- **Daily expenses & surplus reports:** Tracks daily operational expenses and calculates daily/monthly operational surplus (`paid revenue − expenses`).

Full feature specification and business rules are in [FEATURES.md](FEATURES.md).

---

## Architecture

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

Detailed architecture, API endpoints, and database ERD are in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

---

## Tech Stack

- **Customer Web:** React 18, Vite 5, TypeScript, Tailwind CSS 3
- **Admin Android POS:** Kotlin, Jetpack Compose, Material 3, Retrofit 2, Coil
- **Backend:** NestJS 10, TypeScript, Prisma ORM 5, PostgreSQL 16, JWT, Cloudinary
- **Deployment:** Vercel (Customer Web), Railway (Backend API), Neon (PostgreSQL)

---

## Getting Started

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
2. To point debug builds at a local backend instead of Railway, add `aroma.apiBaseUrl=http://10.0.2.2:3000/api/` (Emulator) in `local.properties`.
3. Sign in with seeded dev accounts: `admin@kuliner.com` / `admin123` or `kasir@kuliner.com` / `kasir123`.

Full manual setup, environment variables, and troubleshooting are in [docs/INSTALLATION.md](docs/INSTALLATION.md).

---

## Testing

Automated tests are not added yet; CI currently verifies backend, web, and Android builds.
- **Roadmap:** Add backend API tests (Jest) covering order creation, status transitions, payment confirmation, and daily surplus reports.

---

## Related Documentation

- [PROJECT.md](PROJECT.md) — Project goals, tech stack, and scope.
- [FEATURES.md](FEATURES.md) — Feature specification and business rules.
- [DESIGN.md](DESIGN.md) — Visual design system for Web and Android.
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — Architecture diagrams and database ERD.
- [docs/INSTALLATION.md](docs/INSTALLATION.md) — Local setup guide.

## License

MIT — see [LICENSE](LICENSE).
