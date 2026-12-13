# Kontrak plugin

## Discovery

OpenZ mencari service dengan:

```
action: org.openz.plugin.BIND
meta-data org.openz.plugin.api = 1        (wajib, integer > 0)
meta-data org.openz.plugin.description    (opsional, string)
```

Yang dipakai dari hasil query: `serviceInfo.packageName`, `serviceInfo.name`,
`serviceInfo.loadLabel()`, kedua meta-data, dan `versionName` paket.

Service **harus** `android:exported="true"`; tanpa itu aplikasi lain tidak bisa mem-bind.
OpenZ tidak memeriksa signature atau izin apa pun.

Satu paket hanya bisa menyumbang satu plugin: entri pertama per `packageName` yang dipakai,
sisanya diabaikan.

## Aktivasi

Hasil discovery disimpan sebagai daftar di dialog **⋮ → Plugins**, semuanya nonaktif.
Hanya paket yang ada di preferensi `plugins.enabled` yang di-bind. Menyalakan sakelar
menulis paket itu ke preferensi; mematikan sakelar memanggil `destroy()` lalu `unbindService`.

## Bind

```
intent = Intent("org.openz.plugin.BIND").setComponent(ComponentName(pkg, service))
context.bindService(intent, connection, BIND_AUTO_CREATE)
```

OpenZ menunggu maksimum 7 detik untuk `onServiceConnected`. Bila service tidak terhubung,
plugin ditandai `Cannot start plugin` dan tidak ada command yang dijalankan.

Setelah binder didapat:

1. `apiVersion()` — bila lebih besar dari API host, plugin ditandai `Needs a newer OpenZ`
   dan tidak dipanggil lebih jauh.
2. `pluginName()`, `pluginDescription()` — menggantikan label dari manifest.
3. `onLoad(IPluginHost)` — host binder berlaku sampai `destroy()`.
4. `commands()` — array `"id\tlabel"`.

Semua panggilan berjalan di thread background OpenZ, tidak pernah di main thread.

## Menjalankan command

`onCommand(commandId, path)` dipanggil dengan:

- path berkas yang sedang dipilih (satu entri), atau
- path folder yang sedang dibuka bila tidak ada yang dipilih.

`path` adalah path filesystem absolut, bukan `content://`. Untuk berkas di dalam arsip,
OpenZ mengekstraknya ke cache dulu sehingga path yang diberikan sudah bisa dibaca.

## Lifecycle

| Kejadian | Panggilan OpenZ |
| --- | --- |
| Plugin diaktifkan | `bindService` → `apiVersion` → `onLoad` → `commands` |
| Command dijalankan | `onCommand` |
| Plugin dinonaktifkan | `destroy` → `unbindService` |
| OpenZ ditutup | `destroy` → `unbindService` untuk semua plugin aktif |
| Service plugin mati | binder dideteksi mati, binding berikutnya membuat sesi baru |

`destroy()` harus menghentikan thread/pekerjaan plugin. Plugin yang tetap hidup setelah
`unbind` tidak dijamin mendapat panggilan lagi.

## Kesalahan

OpenZ tidak punya channel error khusus. Bila method melempar exception, OpenZ menangkapnya
dan menampilkan pesan singkat (`<plugin> failed`). Gunakan `host.toast()` untuk memberi
umpan balik yang berarti ke pengguna.

## Versi

`apiVersion` di plugin dan `hostApiVersion` di host dibandingkan satu arah: plugin menolak
host yang lebih lama, OpenZ menolak plugin yang meminta API lebih baru. Nomor API dinaikkan
hanya untuk perubahan yang tidak kompatibel; penambahan method baru di `IPluginHost` tetap
menaikkan nomor karena AIDL lama tidak mengenal transaksi baru.
