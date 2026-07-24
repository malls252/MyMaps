# My Maps - Route Finder Application

Aplikasi Android berbasis Jetpack Compose untuk menampilkan peta dan mencari rute perjalanan (Directions) antara dua lokasi menggunakan Google Maps API.

## Screenshots
Berikut adalah tampilan dari aplikasi:

|                 My Maps                 |
|:---------------------------------------:|
| ![Screenshot 1](screenshots/MyMaps.png) |

---
## Fitur Utama
- **Integrasi Google Maps**: Menampilkan peta interaktif menggunakan `Maps Compose`.
- **Pencarian Rute (Directions)**: Menghitung dan menggambar rute perjalanan dari titik asal (Origin) ke titik tujuan (Destination).
- **Mode Transportasi**: Pilihan moda transportasi antara Mobil (Car) dan Sepeda Motor (Motorcycle).
- **Informasi Perjalanan**: Menampilkan estimasi jarak (km) dan waktu tempuh (menit/jam) secara real-time.
- **Custom Markers**: Penanda lokasi awal (Biru) dan tujuan (Hijau) yang berbeda.
- **Visualisasi Rute**: Garis rute berwarna merah yang tebal untuk visibilitas optimal.
- **Fitur Reset**: Membersihkan input dan peta dalam satu klik.

## Teknologi yang Digunakan
- **Jetpack Compose**: Untuk membangun UI yang modern dan deklaratif.
- **Google Maps SDK for Android**: Library peta utama.
- **Maps Compose Library**: Integrasi Google Maps khusus untuk Jetpack Compose.
- **Retrofit & GSON**: Untuk komunikasi dengan Google Directions API (REST API).
- **Google Directions API**: Layanan backend untuk mendapatkan data rute.
- **Android Maps Utils**: Untuk mendekode polyline dari API menjadi titik koordinat di peta.

## Cara Penggunaan
1. Masukkan koordinat (Lat,Lng) atau nama tempat pada kolom **Origin**.
2. Masukkan koordinat atau nama tempat pada kolom **Destination**.
3. Pilih moda transportasi yang diinginkan.
4. Klik tombol **Cari Rute**.
5. Informasi jarak dan waktu akan muncul di bawah tombol, dan garis rute akan tergambar di peta.
6. Gunakan tombol **Reset** untuk memulai pencarian baru.

**Catatan**: Aplikasi ini memerlukan API Key yang valid dengan layanan **Directions API** dan **Maps SDK for Android** yang sudah diaktifkan di Google Cloud Console.
