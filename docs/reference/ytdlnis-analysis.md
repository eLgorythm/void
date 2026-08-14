# Referensi: Analisis YTDLnis (deniscerri/ytdlnis)

> Disimpan dari sesi 2026-08-15. Konteks: evaluasi kenapa implementasi yt-dlp YTDLnis
> "jalan" sementara VOID gagal (403 YouTube / PO-token / JS challenge), sebagai bahan
> referensi jika ingin mengaktifkan kembali yt-dlp opsional di VOID.

## Ringkasan
YTDLnis (GPL-3.0, ~9.6k star, 3.851 commit) adalah downloader Android berbasis yt-dlp.
Arsitektur MVVM + WorkManager. Anti-pattern yang membedakan: **tidak memakai API
`YoutubeDL.execute()` bawaan youtubedl-android**, melainkan membangun proses runner sendiri.

## Dependensi inti (build.gradle)
- `io.github.junkfood02.youtubedl-android:library:0.18.1` (lebih baru dari 0.17.2 di VOID)
- `io.github.junkfood02.youtubedl-android:ffmpeg:0.17.2` (di-pin lebih lama, sengaja)
- `io.github.junkfood02.youtubedl-android:aria2c:0.18.1` (download paralel)

## Kenapa implementasinya jalan — 6 faktor kunci
1. **yt-dlp selalu versi terbaru.** Ekstrak file `yt-dlp` mentah (`R.raw.ytdlp`) ke
   `noBackupFilesDir/ytdlnis/yt-dlp/yt-dlp`, update dari GitHub (stable/nightly/master)
   via `YTDLUpdater`. VOID macet karena bundel 2024.09.27 tanpa fitur JS-runtime/PO-token.
2. **JS runtime sebagai binary spawnable.** Node/Deno/QuickJS dikirim sebagai
   `libnode.so`/`libdeno.so` di jniLibs (atau plugin APK), di-extract, dijalankan langsung
   dengan `LD_LIBRARY_PATH` diset. Lalu:
   ```kotlin
   request.addOption("--js-runtimes", "node:<path>")
   request.addOption("--js-runtimes", "deno:<path>")
   ```
   Ini membuat yt-dlp solve JS challenge + generate PO token.
3. **Cookies.** Import cookies browser (`--cookies <file netscape>`). `po_token` hanya
   dipakai bila `use_cookies` aktif.
4. **Manajemen PO token & player client.** Set `player_client=...`, `po_token=...`,
   `visitor_data=...`, `data_sync_id=...`, `player_skip=webpage,configs`.
5. **Paket plugin terpisah.** Python/FFmpeg/Node/Deno/Aria2c adalah `PackageBase`:
   bundel (`lib<name>.zip.so`) ATAU APK terpisah (`com.deniscerri.ytdl.deno`, dst dari
   repo `ytdlnis-packages`). Komponen bisa naik/turun versi tanpa update APK utama.
6. **Cache diaktifkan.** Pakai `--cache-dir` default (bukan `--no-cache-dir`) agar cache
   JS runtime & PO token tersimpan.

## Kunci teknis proses spawn (RuntimeManager.kt)
- Spawn langsung: `[python, yt-dlp, ...args]` via `ProcessBuilder`.
- Env lengkap yang diatur: `LD_LIBRARY_PATH`, `PYTHONHOME`, `SSL_CERT_FILE`,
  `OPENSSL_CONF`, `PATH`, `TMPDIR` — agar python/binary runtime menemukan `.so` + sertifikat TLS.
- `--ffmpeg-location`, `--js-runtimes node/deno/quickjs`, `--external-downloader-args`
  (bila pakai aria2), `--progress-delta 0.1`.

## Relevansi untuk VOID
VOID saat ini full-RapidAPI (yt-dlp/FFmpeg/MP3 telah dihapus). Jika suatu saat ingin
yt-dlp sebagai backend OPSIONAL tanpa membesar-besarkan APK, tiru pola ini:
1. Bundel `libnode.so`/`libdeno.so` (spawnable, bukan JNI) + extract + set `LD_LIBRARY_PATH`.
2. Pass `--js-runtimes node:<path>` + `--remote-components ejs:github`.
3. Selalu update yt-dlp ke terbaru (update channel).
4. Dukung cookies browser.

## Catatan lisensi
GPL-3.0; nama "YTDLnis" dan turunannya dilarang untuk app lain. Adopsi kode mengharuskan
project turut GPL.