# Model ancaman

## Ringkas

OpenZ mem-bind kode dari APK lain ke dalam proses plugin itu sendiri (bukan ke proses
OpenZ). Artinya plugin **tidak** otomatis mendapat izin OpenZ, tetapi OpenZ memang
menyerahkan path berkas dan file descriptor kepada plugin saat command dijalankan. Itu
sudah cukup untuk membaca berkas yang sedang dibuka pengguna.

## Yang dilakukan OpenZ

- Menampilkan plugin dalam keadaan nonaktif sampai pengguna menyalakannya.
- Menampilkan peringatan tetap di dialog Plugins dan di Settings.
- Memeriksa `meta-data org.openz.plugin.api` dan menolak plugin yang meminta API lebih baru.
- Menjalankan panggilan plugin di thread background, dengan timeout bind 7 detik.
- Memanggil `destroy()` lalu `unbindService` saat plugin dinonaktifkan atau OpenZ ditutup.

## Yang **tidak** dilakukan OpenZ

- Tidak memverifikasi signature atau reputasi APK plugin.
- Tidak mengaudit kode plugin.
- Tidak membatasi apa yang plugin lakukan dengan path/descriptor yang diterimanya.
- Tidak memberi sandbox tambahan di atas sandbox Android biasa.
- Tidak menyediakan daftar plugin resmi atau mekanisme pelaporan.

## Kemampuan plugin yang aktif

- Membaca berkas yang path-nya diberikan (termasuk hasil `openRead`).
- Menyalin isi berkas ke jaringan bila plugin punya izin `INTERNET` di manifest-nya.
- Menulis ke storage yang diizinkan Android untuk paketnya.
- Meminta OpenZ membuka path lain (`openPath`), yang bisa dipakai untuk memancing pengguna
  membuka berkas berbahaya.
- Menampilkan pesan menyesatkan lewat `toast`.

## Rekomendasi untuk pengguna

1. Hanya pasang plugin dari sumber yang Anda percaya.
2. Aktifkan satu per satu; matikan bila tidak dipakai.
3. Periksa izin di layar Info aplikasi plugin sebelum mengaktifkannya — plugin tanpa alasan
   jelas yang meminta `INTERNET`, `READ_SMS`, atau aksesibilitas sebaiknya dihindari.
4. Jangan mengaktifkan plugin pada berkas sensitif (dokumen pribadi, kunci, rekaman).

## Rekomendasi untuk developer

- Minta izin seminimal mungkin.
- Jangan mengirim isi berkas ke server tanpa persetujuan eksplisit pengguna.
- Tangani `SecurityException` dan path yang hilang, dan laporkan lewat `toast`.
- Naikkan `apiVersion` hanya bila benar-benar perlu.

## Batas tanggung jawab

OpenZ dan kontributornya tidak memberikan jaminan apa pun atas plugin pihak ketiga.
Memasang dan memakai plugin sepenuhnya tanggung jawab pengguna, tanpa pengecualian.
