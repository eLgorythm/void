# Referensi: Analisis Seal (JunkFood02/Seal)

> Disimpan dari sesi 2026-08-15. Perbandingan arsitektur downloader Android berbasis yt-dlp.
> Konteks: Seal adalah salah satu aplikasi yang menginspirasi YTDLnis, dan arsitekturnya
> justru paling mirip dengan VOID versi lama (sebelum migrasi full-RapidAPI).

## Ringkasan
Seal (GPL-3.0) adalah video/audio downloader Android berbasis yt-dlp. UI Compose,
app single-module. Poin penting: **menggunakan API stock youtubedl-android**, bukan
proses runner kustom seperti YTDLnis.

## Dependensi inti (gradle/libs.versions.toml)
- `io.github.junkfood02.youtubedl-android:library:0.17.3`
- `io.github.junkfood02.youtubedl-android:ffmpeg:0.17.3`
- `io.github.junkfood02.youtubedl-android:aria2c:0.17.3`
- (bundle `youtubedlAndroid` = library + ffmpeg + aria2c)

## Eksekusi download
- Stock API: `YoutubeDL.getInstance().execute(request, taskKey, null)` (`DownloadUtil.kt:135`).
- Build request via `YoutubeDLRequest` + `addOption(...)` — pola yang sama dengan YTDLnis.
- Auto-update yt-dlp saat startup: `YtdlpUpdater` → `UpdateUtil.updateYtDlp()`
  (`YoutubeDL.getInstance().updateYoutubeDL(...)`, channel STABLE/NIGHTLY).
- Opsi umum: `--no-playlist`, `--socket-timeout 5`, `-R 1`, `--restrict-filenames`,
  `--dump-single-json`, `--write-auto-subs`, format sorter, `-4`, proxy, download-archive.

## Penanganan YouTube — KETERBATASAN
- **TIDAK ada penanganan JS runtime**: tidak ada `--js-runtimes`, tidak ada node/deno/quickjs.
- Tidak ada `--remote-components ejs:github`, tidak ada PO-token generator.
- Bergantung pada: **cookies browser** (`--cookies <file>` + `--add-header User-Agent`)
  + yt-dlp terbaru.
- Implikasi: di era JS-challenge YouTube (2026), Seal akan menghadapi hal yang sama seperti
  VOID lama — warning "No supported JavaScript runtime". Namun yt-dlp masih bisa fallback ke
  klien android/ios/tv (mis. `android_vr`) sehingga banyak video tetap terunduh.

## Perbandingan dengan YTDLnis
| Aspek | Seal | YTDLnis |
|---|---|---|
| Runner | Stock `YoutubeDL.execute()` | `ProcessBuilder` kustom (RuntimeManager) |
| Kontrol env | Tidak | `LD_LIBRARY_PATH`, `PYTHONHOME`, `SSL_CERT_FILE` dll |
| JS runtime | Tidak | Node/Deno/QuickJS (`--js-runtimes node:<path>`) |
| Solve JS challenge/PO-token | Tidak | Ya (via runtime) |
| Update yt-dlp | Ya (stable/nightly) | Ya + channel master |
| Cookies | Ya | Ya |
| Plugin paket terpisah | Tidak | Ya (Python/FFmpeg/Node/Deno/Aria2) |
| Kompleksitas | Lebih ringan/sederhana | Jauh lebih kompleks |

## Relevansi untuk VOID
Arsitektur Seal = arsitektur VOID versi lama (stock youtubedl-android API + auto-update
yt-dlp + cookies). Ini membenarkan bahwa masalah YouTube di VOID **bukan** karena salah
pakai API, melainkan karena YouTube 2026 menuntut JS runtime yang tidak dibundel. Seal pun
tidak menyelesaikannya — hanya fallback ke klien non-web. YTDLnis menyelesaikannya dengan
runtime + control penuh. VOID saat ini full-RapidAPI, jadi tidak perlu keduanya untuk
sekarang; dokumen ini sebagai referensi bila nanti ingin opsi yt-dlp.

## Catatan lisensi
GPL-3.0. Mengadopsi kode Seal mengharuskan project turut GPL.