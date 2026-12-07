NGAWI-CYBER MOBILE SHIELD V1.0
==============================

Isi paket:
- Aplikasi Android dasar untuk audit lokal.
- Pemeriksaan status kunci layar.
- Inventaris aplikasi yang terlihat oleh aplikasi.
- Peninjauan izin sensitif yang diminta aplikasi.
- Tidak mengirim data ke server dan tidak meminta akun/kata sandi.

BATASAN PENTING
---------------
Ini bukan antivirus penuh dan bukan alat penghapus malware.
Izin sensitif bukan bukti aplikasi jahat. Android membatasi aplikasi
agar tidak dapat membaca data privat aplikasi lain, memindai seluruh
file privat, atau mengendalikan seluruh sistem tanpa hak khusus.
Tidak ada jaminan keamanan 100%.

CARA MEMBANGUN APK TANPA KOMPUTER (GITHUB ACTIONS)
--------------------------------------------------
1. Buat akun GitHub jika belum punya.
2. Buat repositori baru bernama ngawi-cyber-mobile-shield.
3. Unggah seluruh isi folder ZIP ini ke repositori (termasuk folder
   .github/workflows; aktifkan tampilan file tersembunyi bila perlu).
4. Buka tab Actions di repositori.
5. Pilih "Build Android APK", lalu tekan "Run workflow".
6. Setelah proses selesai, buka hasil workflow dan unduh artifact
   "ngawi-cyber-mobile-shield-apk".
7. Ekstrak ZIP artifact, lalu pasang app-debug.apk di Android.
8. Jika diminta, izinkan pemasangan dari sumber tersebut hanya untuk
   aplikasi/file yang baru saja Anda bangun sendiri.

Pemeriksaan dasar yang dilakukan:
- Apakah Android melaporkan kunci layar aman.
- Jumlah aplikasi yang terlihat.
- Aplikasi yang meminta izin sensitif seperti SMS, kontak, mikrofon,
  kamera, lokasi, log panggilan, dan status telepon.

Privasi:
- Aplikasi tidak meminta akses internet.
- Hasil pemeriksaan hanya ditampilkan di perangkat.
- Jangan memasang APK dari sumber yang tidak dipercaya.
