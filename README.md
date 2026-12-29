# Kalkulator Umur & Tanggal — APK Aja

Aplikasi Android offline buatan [APK Aja](https://apkaja.com/apk/kalkulator-umur/). Perhitungan memakai kalender Gregorian murni, tanpa kalender Jawa/weton. Tanpa iklan, tanpa pelacakan.

## Fitur

- **Hitung umur** dari tanggal lahir: tahun, bulan, hari; total hari, minggu, jam, dan menit; nama hari kelahiran.
- **Ulang tahun berikutnya**: tanggal, nama hari, dan jumlah hari yang tersisa (atau peringatan “Hari ini!”).
- **Selisih dua tanggal** (jumlah hari, minggu + hari, dan tahun/bulan/hari).
- **Tambah / kurang hari** dari sebuah tanggal (misalnya 100 hari lagi, batas waktu 30 hari, atau tanggal pengembalian).
- Kalender Gregorian dengan validasi tanggal (tanggal 31 Februari ditolak) dan tahun kabisat; isian tersimpan otomatis; **tanpa iklan, tanpa izin, tanpa internet**.

## Patokan perhitungan

| Bagian | Patokan |
|---|---|
| Umur | selisih kalender Januari–Desember antara tanggal lahir dan hari ini (tahun, lalu bulan, lalu hari) |
| Total hari | selisih tanggal lahir → hari ini dibagi 86.400.000 ms per hari |
| Ulang tahun berikutnya | tahun ini bila belum lewat, tahun depan bila sudah lewat; 29 Februari mengikuti kalender |
| Selisih tanggal | tanggal 2 − tanggal 1, bisa negatif |



## Unduh

APK resmi hanya dirilis lewat **GitHub Releases** repositori ini:

- [Rilis terbaru](../../releases/latest) — `apkaja-umur-1.0.0.apk` + `.sha256`
- Halaman informasi & tautan: https://apkaja.com/apk/kalkulator-umur/

Verifikasi file setelah diunduh:

```bash
sha256sum apkaja-umur-1.0.0.apk
```

Bandingkan dengan isi `apkaja-umur-1.0.0.apk.sha256` di halaman rilis.

## Kompatibilitas

| | |
|---|---|
| Paket | `com.apkaja.umur` |
| Versi | 1.0.0 (versionCode 1) |
| Android minimal | 7.0 (API 24) |
| Target SDK | 35 (Android 15) |
| Lisensi | MIT |
| Izin | tidak ada |
| Ukuran APK | lihat aset rilis |

## Privasi

Semua isian disimpan lokal memakai `SharedPreferences`. Aplikasi tidak punya izin apa pun (termasuk internet) dan tidak mengirim data ke mana pun.

## Struktur proyek

```
AndroidManifest.xml          manifest
app.json                     metadata build (versionCode/versionName/minSdk/targetSdk)
res/values/strings.xml       nama aplikasi
res/mipmap-*/ic_launcher.png ikon peluncur
src/com/apkaja/umur/MainActivity.java
```

Aplikasi ini ditulis dengan **Java 8 murni + Android framework** (tanpa AndroidX, tanpa Gradle) agar mudah diaudit dan APK-nya kecil. UI disusun programatik di `MainActivity.java`.

## Cara build

Prasyarat: JDK 17, Android SDK build-tools 35.0.0 + platform `android-35`. Skrip yang dipakai APK Aja ada di `tools/build_apk.py` (aapt2 → javac → d8 → zipalign → apksigner):

```bash
python build_apk.py path/ke/proyek-ini
# hasil: dist/umur-1.0.0.apk + dist/umur-1.0.0.apk.sha256
```

APK publik ditandatangani dengan kunci rilis APK Aja (bukan kunci debug). Jika kamu build sendiri, tanda tangan akan berbeda sehingga harus uninstall dulu sebelum memasang build lain.

## English

**Age & Date Calculator** — offline Android app for age (years/months/days), total days, next birthday countdown, date difference and add/subtract days. No ads, no permissions, no internet. MIT.

## Lisensi

[MIT](LICENSE) © 2026 APK Aja (apkaja.com)
