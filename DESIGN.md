# AROMA — Sistem Desain TAMPAH (*Warung Rempah, Dirakit Presisi*)

Panduan sistem desain resmi **Aroma — Ayam Goreng Lengkuas** untuk **Customer Web** (`customer-web`) dan **Admin Android POS** (`admin-android`).

---

## 1. DNA Brand & Logo Bespoke

Identitas **TAMPAH** berakar pada tiga benda nyata dari dapur Nusantara:
1. **Tampah** — nampan anyaman bambu bundar beralas daun pisang. Setiap foto hidangan hadir di dalam **piring melingkar (`Plate`)** berbingkai `nasi-50` + hairline `nasi-300`.
2. **Kremes Lengkuas** — taburan lengkuas keemasan yang renyah; menjadi aksen emas **Kremes (`#E2A03A`)** untuk harga, penanda unggulan, dan partikel *Desis* saat menambah menu.
3. **Nota & Tiket Dapur** — kertas hangat dengan garis perforasi berlubang samping dan nomor pesanan monospace; menjadi bahasa arsitektur keranjang (*Nota*), pelacakan (*Tiket Dapur*), dan struk (*Struk Thermal*).

### Logo Vector TAMPAH
- **Emblem:** Cincin tampah terbuka + lengkungan irisan rimpang lengkuas + monogram **'A'** bergaya nyala api/daun + intan bara sambal di pusat.
- **Lockup:** Emblem + wordmark **Aroma** (Gloock) + subjudul `AYAM GORENG LENGKUAS` (IBM Plex Mono).
- **Varian:** `dark` (di atas Arang `#1B1411`), `light` (di atas Nasi `#F4ECDD`/`#FBF7EF`), `mono` (struk termal & watermark), serta Android Adaptive Icon + Monochrome Icon (`mipmap-anydpi-v26`).

---

## 2. Palet Warna Dapur

| Token | Hex | Web (Tailwind) | Android (Compose) | Peran |
| :--- | :--- | :--- | :--- | :--- |
| **Arang 900** | `#1B1411` | `arang-900` | `Arang900` | Teks utama, spanduk masthead, nota dock, nav bar & ledger POS |
| **Arang 700 / 500** | `#3B2F28` / `#6F6056` | `arang-700` / `arang-500` | `Arang700` / `Arang500` | Teks sekunder & metadata (kontras ≥ 5.1:1 di atas Nasi) |
| **Nasi 100** | `#F4ECDD` | `nasi-100` | `Nasi100` | Kanvas utama hangat anti-silau saat jam sibuk |
| **Nasi 50** | `#FBF7EF` | `nasi-50` | `Nasi50` | Permukaan kertas nota, kartu tiket, bottom sheet |
| **Nasi 200 / 300** | `#E7DCC6` / `#D3C3A5` | `nasi-200` / `nasi-300` | `Nasi200` / `Nasi300` | Hairline border, perforasi titik tiket |
| **Plate White** | `#FFFFFF` | `white` | `PlateWhite` | Khusus alas foto piring hidangan & kode QR |
| **Sambal 600 / 700** | `#C2361F` / `#9E2716` | `sambal-600` / `sambal-700` | `Sambal600` / `Sambal700` | Satu-satunya warna aksi primer (+, Kirim pesanan, Buka Kasir) |
| **Kremes 400 / 700** | `#E2A03A` / `#8A5A12` | `kremes-400` / `kremes-700` | `Kremes400` / `Kremes700` | Sorotan emas omzet/harga, indikator tab aktif, status Belum bayar |
| **Daun 600** | `#2F6B3E` | `daun-600` | `Daun600` | Lunas, Siap saji, meja QR terdeteksi, switch Tersedia |
| **Blirik 600** | `#1F4A52` | `blirik-600` | `Blirik600` | Status Antre (masuk antrean dapur) |
| **Cabai 800** | `#7E1A10` | `cabai-800` | `Cabai800` | Error, Batal, hapus/keluar (selalu disertai ikon & outline) |

---

## 3. Tipografi (Sinkron Web & Android Offline)

- **Display:** `Gloock` — wordmark, tajuk spanduk, nama hidangan andalan, angka omzet & total tagihan.
- **UI & Body:** `Plus Jakarta Sans` (400–800) — buatan foundry Indonesia Tokotype; jernih, hangat, angka tabular.
- **Tiket & Kode:** `IBM Plex Mono` (500–700) — nomor tiket, kartu meja, jam dapur, rincian struk.

Semua font Android dibundel langsung sebagai TTF di `admin-android/app/src/main/res/font/`.

---

## 4. Gerak (*Desis*) & Ergonomi

- **Web (Mobile-First):** Spanduk Arang dengan *Anyaman* bambu + piring andalan menjorok melewati tepi dengan uap hangat (`SteamWisps`), menu pertama langsung tampil di atas lipatan, rail kategori *scroll-spy* sekali muat dengan *fade mask*, tombol `+` di tepi piring memicu percikan 6 remah emas (`KremesBurst`), serta `NotaDock` arang dengan penghitung *split-flap*.
- **Android POS (*Mode Dapur*):** Adaptif ponsel (`BottomBar` Arang + tombol tengah **KASIR**) dan tablet (`NavigationRail` kiri, Papan Dapur 4 kolom, serta Kasir POS layar terpisah dengan panel Nota persisten), penanda umur pesanan real-time (`OrderAgeBadge`), dan lembar konfirmasi bayar tunai dengan tombol cepat & kalkulator kembalian langsung.
