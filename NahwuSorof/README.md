# Belajar Nahwu Shorof

Aplikasi Android untuk belajar dasar nahwu dan shorof secara bertahap, dengan penjelasan bahasa Indonesia.

## Fitur
- Materi Nahwu (Jilid 1–3) dan Shorof
- Latihan i'rab, hafalan kaidah, dan kuis
- Kamus istilah dan daftar favorit
- Kosakata Harian dari REST (HTTP GET + JSON), dengan data cadangan saat offline
- Progres belajar tersimpan di perangkat
- Tema emas gelap dengan animasi pembuka

## Teknologi
- Kotlin, Android WebView, `WebViewAssetLoader`
- HTML, CSS, dan JavaScript di `app/src/main/assets/index.html`
- minSdk 26, targetSdk 34

## Kosakata Harian
1. `KosakataClient.java` mengirim `GET` ke `data/kosakata.json` di GitHub (timeout 10 detik).
2. JSON diubah menjadi objek Java `Kosakata` dengan `org.json`.
3. Jaringan berjalan di `ExecutorService`, hasilnya dikirim ke main thread lewat `Handler`.
4. Kalau gagal, dipakai `assets/kosakata_contoh.json`.

## Menjalankan
1. Clone repositori ini.
2. Buka folder proyek di Android Studio, lalu tunggu Gradle Sync.
3. Pilih HP atau emulator, lalu tekan **Run**.

## Sumber materi
- النحو الواضح ١–٣ (Ali al-Jarim dan Mustafa Amin)
- التطبيق الصرفي (Abduh ar-Rajihi)

Penjelasan Nahwu Jilid 1 mengikuti terjemahan kitab. Bab lain ditulis penyusun dan masih perlu diverifikasi.

## Penyusun
- Nama:
- NPM:
- Kelas:
