# OpenZ-Api

API plugin untuk **[OpenZ](https://github.com/sunandar3221/OpenZ)** — arsip manager Android
(GPL-3.0). Plugin berbentuk APK biasa, dibuat oleh developer mana pun, dan dihubungkan ke
OpenZ lewat interface AIDL `IPlugin` / `IPluginHost`.

Repo ini berisi kontrak API (AIDL), dokumentasi, dan contoh plugin yang bisa langsung
di-build.

```
aidl/org/openz/plugin/IPlugin.aidl        # yang dipanggil OpenZ di dalam APK plugin
aidl/org/openz/plugin/IPluginHost.aidl    # yang dipanggil plugin balik ke OpenZ
docs/plugin-contract.md                   # alur discovery, bind, dan lifecycle
docs/host-api.md                          # arti setiap method host
docs/security.md                          # model ancaman
sample/                                   # contoh plugin APK (Gradle)
```

## Peringatan keamanan

**Plugin adalah kode pihak ketiga. OpenZ tidak memverifikasi, mengaudit, menandatangani,
atau menjamin plugin apa pun.** Tidak ada direktori resmi, tidak ada kurasi, tidak ada
review. Siapa pun bisa membuat APK plugin, termasuk pihak yang berniat jahat.

Plugin yang aktif berjalan dengan izin aplikasinya sendiri dan bisa:

- membaca berkas yang Anda buka di OpenZ (path dan file descriptor diberikan oleh OpenZ),
- menyalin atau mengirim isi berkas ke jaringan,
- menulis ke folder cache plugin dan ke storage yang diizinkan Android untuknya,
- memanggil `openPath` sehingga OpenZ membuka berkas lain atas namanya.

Memasang, mengaktifkan, dan memakai plugin **sepenuhnya tanggung jawab pengguna, tanpa
pengecualian**. Segala kerusakan, kehilangan data, kebocoran data, atau akibat hukum
ditanggung pengguna. Jika Anda tidak yakin dengan asal-usul sebuah plugin, jangan pasang.

## Cara kerja singkat

1. Plugin APK mengekspor `<service>` dengan intent filter `org.openz.plugin.BIND` dan
   `meta-data org.openz.plugin.api` berisi versi API (saat ini `1`).
2. OpenZ menemukan service itu lewat `PackageManager.queryIntentServices`.
3. Plugin tampil di **⋮ → Plugins** dalam keadaan **nonaktif**. OpenZ tidak mem-bind
   plugin yang belum diaktifkan pengguna.
4. Setelah diaktifkan, OpenZ `bindService`, memanggil `onLoad(host)`, lalu menanyakan
   `commands()`. Setiap command dijalankan dengan `onCommand(id, path)` pada berkas yang
   dipilih atau folder yang sedang dibuka.

Detail lengkap: [docs/plugin-contract.md](docs/plugin-contract.md).

## API

| Interface | Arah | Method |
| --- | --- | --- |
| `IPlugin` | OpenZ → plugin | `apiVersion`, `pluginName`, `pluginDescription`, `commands`, `onLoad`, `onCommand`, `destroy` |
| `IPluginHost` | plugin → OpenZ | `hostApiVersion`, `hostVersion`, `toast`, `openPath`, `openRead`, `cacheDir` |

Referensi parameter dan perilaku: [docs/host-api.md](docs/host-api.md).

## Membuat plugin

```kotlin
class MyPluginService : IPlugin.Stub() {
    private var host: IPluginHost? = null

    override fun apiVersion() = 1
    override fun pluginName() = "My Plugin"
    override fun pluginDescription() = "Does one useful thing"
    override fun commands(): Array<String> = arrayOf("run\tRun on this path")

    override fun onLoad(host: IPluginHost?) { this.host = host }

    override fun onCommand(commandId: String?, path: String?) {
        host?.toast("$commandId on $path")
    }

    override fun destroy() { host = null }
}
```

`AndroidManifest.xml`:

```xml
<service
    android:name=".MyPluginService"
    android:exported="true"
    android:label="My Plugin">
    <intent-filter>
        <action android:name="org.openz.plugin.BIND" />
    </intent-filter>
    <meta-data android:name="org.openz.plugin.api" android:value="1" />
    <meta-data
        android:name="org.openz.plugin.description"
        android:value="Does one useful thing" />
</service>
```

Langkah build:

1. Salin `aidl/org/openz/plugin/*.aidl` ke `app/src/main/aidl/org/openz/plugin/`
   di project plugin Anda (atau arahkan `sourceSets["main"].aidl.srcDirs` ke folder ini).
2. Aktifkan `buildFeatures { aidl = true }` di `build.gradle.kts`.
3. Build APK, pasang di perangkat, buka OpenZ → **⋮ → Plugins**, nyalakan plugin.

Tidak ada dependency library OpenZ yang perlu ditambahkan: kontraknya murni AIDL, jadi
plugin tidak terikat ke versi OpenZ tertentu selain `apiVersion` yang dicek saat bind.

### Contoh yang bisa di-build

Folder [`sample/`](sample) adalah plugin utuh (menghitung jumlah berkas dan membuka berkas
pertama). Workflow `Build sample plugin` membangun APK-nya dan mengunggahnya sebagai
artifact. Untuk build lokal:

```
cd sample
gradle wrapper --gradle-version 8.9   # sekali saja; wrapper tidak di-commit
./gradlew :app:assembleDebug
```

## Kompatibilitas

| Versi API | OpenZ | Status |
| --- | --- | --- |
| `1` | 1.2.0+ | stabil |

Plugin wajib menolak berjalan bila `host.hostApiVersion()` lebih kecil dari `apiVersion`
plugin. Sebaliknya OpenZ menampilkan "Needs a newer OpenZ" bila plugin meminta API yang
belum dikenal.

## Batasan saat ini

- Plugin tidak bisa menggambar UI di dalam OpenZ. Kontraknya command + host callbacks.
- Tidak ada mekanisme izin per-plugin; sakelar aktif/nonaktif adalah satu-satunya kontrol.
- Tidak ada penandatanganan atau reputasi plugin. OpenZ hanya memeriksa action dan
  `meta-data` versi API.

## Lisensi

GNU General Public License v3.0 — lihat [LICENSE](LICENSE). Plugin buatan pihak ketiga
adalah karya terpisah dan tidak otomatis berlisensi GPL; masing-masing developer menentukan
lisensinya sendiri.

OpenZ-Api bukan bagian dari proyek ZArchiver dan tidak berafiliasi dengannya.
