# Local Installation & Operations Guide — AROMA POS

Complete instructions for running **AROMA POS** (PostgreSQL, NestJS Backend, Customer Web, and Admin Android POS) in a local development environment.

---

## 1. Prerequisites

- **Git** (2.30+)
- **Docker Desktop** (for Docker Compose setup)
- **Node.js 20+** and **npm** (for running `backend` and `customer-web` manually)
- **Android Studio** + **JDK 17 / 21** + **Android SDK 34** (for `admin-android`)

---

## 2. Option 1 — Docker Compose (Full Backend + Web Stack)

Docker Compose starts three containers: `kuliner-postgres` (host port `5433`), `kuliner-backend` (port `3000`), and `customer-web` (port `5173`).

```bash
cp .env.example .env
docker compose up --build -d
docker compose exec backend npm run prisma:seed
```

Verify running services:
- **Customer Web:** `http://localhost:5173` (simulate table QR: `http://localhost:5173/?table=Meja%2001`)
- **Backend Health:** `http://localhost:3000/api/health`
- **Backend Products:** `http://localhost:3000/api/products`

View backend logs:
```bash
docker compose logs -f backend
```

Stop containers without deleting database volumes:
```bash
docker compose down
```
> Avoid `docker compose down -v` if you want to preserve `postgres_data` and `backend_uploads`.

---

## 3. Option 2 — Manual Local Setup

### Backend (`backend/`)
Ensure PostgreSQL is running, then configure `backend/.env`:

```bash
cd backend
cp .env.example .env
npm install
npx prisma generate
npx prisma migrate deploy
npx prisma db seed
npm test
npm run start:dev
```

For production builds locally:
```bash
npm run build
npm run start:prod
```

### Customer Web (`customer-web/`)
```bash
cd customer-web
cp .env.example .env
npm install
npm test
npm run dev
```

To verify the production bundle locally:
```bash
npm run build
npx vite preview --host 127.0.0.1 --port 5173
```

---

## 4. Seed Data (`backend/prisma/seed.ts`)

`npx prisma db seed` is idempotent (*create-missing-only*) and creates:
- 2 staff accounts (`admin@kuliner.com` / `admin123` and `kasir@kuliner.com` / `kasir123`)
- 3 categories (`Makanan`, `Minuman`, `Tambahan`)
- 10 initial menu items (using local `/uploads/*` paths only if present on disk, otherwise `null` so UI brand placeholders render cleanly)
- 10 dining tables (`Meja 01` – `Meja 10`) using `FRONTEND_URL`

---

## 5. Admin Android POS (`admin-android/`)

1. Copy `admin-android/local.properties.example` to `admin-android/local.properties` and set `sdk.dir` to your local Android SDK path (or open `admin-android/` in Android Studio to generate it automatically).
2. Configure backend target URL (optional):
   - **Default (`debug` and `release`):** `https://kuliner-msme-production.up.railway.app/api/`
   - **Local backend from Android Emulator:** add `aroma.apiBaseUrl=http://10.0.2.2:3000/api/` to `admin-android/local.properties`
   - **Physical Android device on the same LAN:** add `aroma.apiBaseUrl=http://<LAN_IP>:3000/api/` to `admin-android/local.properties`
3. Run unit tests and build the debug APK (requires Gradle 8.5 on `PATH`, or open in Android Studio):
   ```bash
   cd admin-android
   gradle testDebugUnitTest assembleDebug --no-daemon
   ```
4. Sign in with seeded local accounts (`admin@kuliner.com` / `admin123` or `kasir@kuliner.com` / `kasir123`).

---

## 6. Database Inspection

```bash
cd backend
npx prisma studio
```

---

## 7. Troubleshooting

- **Ports `3000`, `5173`, or `5433` already in use:** Stop conflicting local processes or change `PORT` / `POSTGRES_PORT` in `.env`.
- **Android emulator cannot reach local backend:** Confirm the backend is running on port `3000`, `aroma.apiBaseUrl` is set to `http://10.0.2.2:3000/api/`, and rebuild the debug APK.
- **Production boot error about `JWT_SECRET`:** When `NODE_ENV=production`, `JWT_SECRET` must be at least 16 characters and cannot be a placeholder or the dev fallback key.
