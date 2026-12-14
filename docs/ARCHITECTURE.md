# AROMA POS — System Architecture

This document describes the technical architecture, data synchronization flows, relational schema, security controls, and deployment topology for **AROMA POS — Ayam Goreng Lengkuas**.

---

## 1. High-Level Topology

AROMA POS uses a centralized **Client-Server REST API** architecture where **Customer Web** and **Admin Android POS** share a single PostgreSQL source of truth.

```mermaid
flowchart TB
    subgraph Clients["Clients"]
        Web["Customer Web (React 18 + TypeScript + Vite + Tailwind)"]
        Android["Admin Android POS (Kotlin + Jetpack Compose + ViewModel + StateFlow)"]
    end

    subgraph Hosting["Server & Storage"]
        CDN["Vercel CDN (Customer Web Static Assets)"]
        API["Railway Container (NestJS 10 REST API, /api/*)"]
        PG[("PostgreSQL 16 (Prisma ORM + Query Indexes)")]
        Media[("Cloudinary CDN / Local /uploads")]
    end

    Web -->|"HTTPS REST + Origin Allowlist"| API
    Android -->|"Retrofit 2 + Singleton OkHttp + Bearer JWT"| API
    CDN -->|"Serves Web App"| Web
    API -->|"Atomic Prisma Transactions"| PG
    API -->|"Image Upload (Magic-Byte Verified)"| Media
    Web -.->|"Direct Image Display"| Media
    Android -.->|"Coil Image Loading"| Media
```

---

## 2. Data Flows & Client Architecture

### A. Customer Self-Ordering Flow (`customer-web/`)
1. **Table QR Detection:** Scanning a table QR opens `/?table=Meja%2001`, automatically locking `orderType = DINE_IN` and pre-filling the table label (with manual table input fallback when no query parameter is present).
2. **Menu & Search:** Fetches `GET /api/categories` and `GET /api/products` (ordered by `sortOrder asc`, `isAvailable desc`, `name asc`) with cold-start retry handling (`503`).
3. **Public Order Submission:** Checkout calls `POST /api/orders` with `CreateOrderDto` (`customerName`, `orderType`, `tableNumber`, `paymentMethod`, and item `{ productId, quantity, notes }`). Prices and totals are computed strictly on the server from PostgreSQL; `paymentStatus` is forbidden on public requests and always initialized to `PENDING`.
4. **Live Kitchen Tracking:** Active `orderNumber` is persisted in `localStorage` (`kuliner_active_order_number`) and polled every 5 seconds via `GET /api/orders/track/:orderNumber` until `SELESAI` or `DIBATALKAN`.

### B. Android Cashier & Kitchen Operations (`admin-android/`)
1. **Unidirectional Data Flow (`ViewModel` + `StateFlow`):**
   - `SessionViewModel`, `DashboardViewModel`, `CashierOrderViewModel`, `OrdersViewModel`, `PaymentsViewModel`, and `ManageViewModel` isolate network calls, loading/error states, and business rules from Jetpack Compose UI screens.
   - Pure-JVM domain helpers in `PosDomainLogic.kt` (`CashierCalculator`, `OrderWorkflowPolicy`) govern cart totals, cash change, payload construction, and kitchen stage transitions across both UI and unit tests.
2. **Networking & Session Lifecycle:**
   - `RetrofitClient` maintains a single cached `ApiService` / `OkHttpClient` instance per `applicationContext`, gating `HttpLoggingInterceptor.Level.BODY` behind `BuildConfig.DEBUG`.
   - `AuthInterceptor` injects `Authorization: Bearer <token>` from `TokenManager` and emits a `SessionEvents.unauthorized` signal on `401` responses from protected endpoints so `MainActivity` clears stale credentials and returns to `LoginScreen`.
3. **Background Order Alerts:** `OrderMonitorService` runs as a foreground data-sync service polling `GET /api/orders` every 15 seconds to raise Android system notifications (`OrderNotifier`) and refresh `NotificationCenter` badges.
4. **Printing & PDF Export:**
   - `TableQrPrinter` renders branded ISO A5 table-tent PDFs via `PrintManager` and exports high-DPI PNGs via `MediaStore` (`Pictures/Aroma POS`).
   - `ReceiptDialog` prints thermal HTML receipts via `PrintManager` and saves PDFs using `MediaStore.Downloads` on Android 10+ (API 29+).

---

## 3. Relational Schema (`backend/prisma/schema.prisma`)

```mermaid
erDiagram
    User ||--o{ Payment : "confirms"
    Category ||--o{ Product : "contains"
    Table ||--o{ Order : "placed_at"
    Order ||--|{ OrderDetail : "includes"
    Order ||--o{ Payment : "has"
    Product ||--o{ OrderDetail : "ordered_in"

    User {
        string id PK
        string email UK
        string password
        string name
        enum role
        datetime createdAt
        datetime updatedAt
    }

    Category {
        string id PK
        string name
        string description
        datetime createdAt
        datetime updatedAt
    }

    Product {
        string id PK
        string categoryId FK
        string name
        string description
        int price
        string image
        boolean isAvailable
        int sortOrder
    }

    Table {
        string id PK
        string tableNumber UK
        string qrCode
        boolean isAvailable
    }

    Order {
        string id PK
        string orderNumber UK
        string customerName
        enum orderType
        string tableId FK
        enum paymentMethod
        enum paymentStatus
        enum orderStatus
        int subtotal
        int total
        string notes
    }

    OrderDetail {
        string id PK
        string orderId FK
        string productId FK
        string productName
        int price
        int quantity
        string notes
        int subtotal
    }

    Payment {
        string id PK
        string orderId FK
        int amount
        enum paymentMethod
        enum status
        datetime confirmedAt
        string confirmedByUserId FK
    }

    Expense {
        string id PK
        string description
        int amount
        string category
        datetime date
        string notes
    }
```

### Query Indexes (`20261214000000_add_query_indexes`)
- `Product(categoryId, sortOrder)` — catalog filtering & sort ordering.
- `Order(orderStatus)`, `Order(paymentStatus, createdAt)`, `Order(createdAt)`, `Order(tableId)` — kitchen queue boards, unpaid queues, and daily/monthly financial reports.
- `OrderDetail(orderId)` — order ticket hydration.
- `Payment(orderId)`, `Payment(status, confirmedAt)` — payment history and duplicate-payment guards.
- `Expense(date)` — daily/monthly expense filtering.

---

## 4. API Endpoint Summary (`/api`)

| Module | Endpoints | Auth |
| :--- | :--- | :--- |
| **Health** | `GET /api/health` | Public |
| **Auth** | `POST /api/auth/login`, `GET /api/auth/me` | Public login / JWT |
| **Categories** | `GET /api/categories`, `GET /:id`, `POST`, `PUT /:id`, `DELETE /:id` | Public GET, JWT + Role mutations |
| **Products** | `GET /api/products`, `GET /:id`, `POST`, `PUT /:id`, `PATCH /:id/availability`, `PATCH /reorder`, `POST /upload`, `DELETE /:id` | Public GET, JWT + Role mutations |
| **Tables** | `GET /api/tables`, `GET /by-number/:tableNumber`, `GET /:id`, `POST`, `PUT /:id`, `DELETE /:id` | Public GET, JWT + Role mutations |
| **Orders** | `POST /api/orders`, `GET /track/:orderNumber`, `POST /cashier`, `GET`, `GET /:id`, `GET /:id/receipt`, `PATCH /:id/status`, `POST /:id/cancel` | Public customer create & track; JWT + Role for cashier/receipts/kitchen |
| **Payments** | `POST /api/payments/confirm`, `GET /api/payments/unpaid`, `GET /api/payments/history` | JWT + Role (`ADMIN`, `CASHIER`) |
| **Expenses** | `GET /api/expenses`, `GET /:id`, `POST`, `PUT /:id`, `DELETE /:id` | JWT + Role (`ADMIN`, `CASHIER`) |
| **Reports** | `GET /api/reports/dashboard`, `GET /api/reports/financial?period=daily\|monthly` | JWT + Role (`ADMIN`, `CASHIER`) |

---

## 5. Security Controls & Hardening

- **Public vs. Cashier Order DTO Separation:** `POST /api/orders` binds `CreateOrderDto` (no `paymentStatus` field) and strips unknown fields via `ValidationPipe({ whitelist: true })`. Only `POST /api/orders/cashier` (`JwtAuthGuard` + `RolesGuard`) accepts `CreateCashierOrderDto` with `paymentStatus: "PAID"`.
- **Atomic Payment Claim (`PaymentsService`):** Inside `prisma.$transaction`, `confirmPayment` executes an atomic conditional `updateMany` (`where: { id, paymentStatus: PENDING, orderStatus: { not: DIBATALKAN } }`) before inserting the `Payment` row, preventing duplicate payments under concurrent requests.
- **Forward-Only Kitchen State Machine:** `OrdersService.updateOrderStatus` prevents unpaid orders from entering kitchen stages, blocks backward transitions, and prevents modifications to `SELESAI` or `DIBATALKAN` tickets.
- **Fail-Fast Production Secrets & CORS:** `resolveJwtSecret` aborts startup when `NODE_ENV=production` and `JWT_SECRET` is missing, placeholder, or set to the dev fallback. `main.ts` restricts browser `Origin` headers to `FRONTEND_URL` / `CORS_ORIGINS` (allowing originless native Android/curl clients), attaches security headers, bounds JSON bodies to `1mb`, and rate-limits `POST /api/auth/login` and public `POST /api/orders`.
- **Upload Integrity (`ProductsController`):** Derives disk extensions strictly from validated MIME types and inspects file magic bytes (JPEG, PNG, GIF, WEBP) before returning or forwarding to Cloudinary.
- **Android Hardening:** Release builds disable `usesCleartextTraffic`, omit pre-filled login credentials, disable `HttpLoggingInterceptor` body logs, and exclude `kuliner_pos_prefs.xml` from cloud backup and device transfer.
