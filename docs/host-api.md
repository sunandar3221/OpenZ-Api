# Host API (`IPluginHost`)

Binder yang diberikan OpenZ ke plugin pada `IPlugin.onLoad`. Berlaku sampai `destroy()`
dipanggil atau OpenZ melepas binding. Semua method aman dipanggil dari thread mana pun di
proses plugin.

| Method | Return | Keterangan |
| --- | --- | --- |
| `hostApiVersion()` | `int` | Versi API host. Saat ini `1`. |
| `hostVersion()` | `String` | `versionName` OpenZ, mis. `"1.2.0"`. |
| `toast(message)` | – | Menampilkan pesan singkat (snackbar) di OpenZ. |
| `openPath(path)` | – | Meminta OpenZ membuka path dengan perilaku tap biasa. |
| `openRead(path)` | `ParcelFileDescriptor?` | Descriptor read-only, atau `null` bila tidak bisa dibaca. |
| `cacheDir()` | `String` | Path absolut folder cache yang boleh ditulis plugin. |

## `toast`

Pesan dipotong seperti snackbar biasa; jangan kirim teks panjang. Berguna untuk hasil
singkat ("12 berkas dihitung") atau pesan galat.

## `openPath`

OpenZ menerapkan logika tap yang sama seperti bila pengguna mengetuk entri itu sendiri:

- folder → membuka folder tersebut di browser,
- arsip yang dikenal → membuka isi arsip,
- gambar/teks → penampil bawaan,
- tipe lain → aplikasi eksternal via `ACTION_VIEW`.

Path divalidasi keberadaannya oleh OpenZ. Bila tidak ada, OpenZ menampilkan
`Plugin asked for a missing path`.

## `openRead`

Urutan yang dilakukan OpenZ:

1. `ParcelFileDescriptor.open(path, MODE_READ_ONLY)` langsung.
2. Bila gagal (mis. `Android/data` di Android 11+), memakai jembatan Shizuku bila izinnya
   ada, menyalin isi ke `cacheDir()`, lalu membuka salinan itu.

Karena itu descriptor yang diterima plugin bisa menunjuk ke salinan cache, bukan berkas
aslinya. Plugin tidak boleh menulis ke descriptor tersebut.

Descriptor tetap hidup selama plugin memegangnya; plugin wajib menutupnya.

## `cacheDir`

Folder `cache/plugin` milik OpenZ. Isinya bisa dihapus kapan saja oleh sistem, jadi jangan
simpan state permanen di sana. Nama berkas sebaiknya diawali id plugin untuk menghindari
tabrakan antar-plugin.

## Pola yang disarankan

```kotlin
override fun onCommand(commandId: String?, path: String?) {
    val file = File(path ?: return)
    if (!file.canRead()) {
        host?.toast("Tidak bisa membaca ${file.name}")
        return
    }
    // lakukan pekerjaan di thread plugin sendiri, jangan blokir binder call lama-lama
}
```

Panggilan AIDL bersifat sinkron: pekerjaan berat di dalam `onCommand` akan menahan thread
OpenZ yang memanggilnya. Untuk tugas panjang, mulai thread/executor di plugin dan kembalilah
segera, lalu laporkan hasil lewat `toast` atau `openPath`.

## Yang tidak tersedia

- Tidak ada akses ke daftar pilihan pengguna, arsip yang sedang dibuka, atau state UI OpenZ.
- Tidak ada API untuk menggambar UI di dalam OpenZ.
- Tidak ada akses tulis ke berkas pengguna; plugin menulis lewat `cacheDir()` dan bisa
  meminta OpenZ membuka hasilnya.
