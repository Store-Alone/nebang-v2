# AutoChop 1.2 (UI + kamera smooth + mode produktif)

Build:
    gradle wrapper --gradle-version 9.2   # sekali saja, kalau belum ada gradlew
    ./gradlew build                       # Windows: gradlew.bat build
Hasil: build/libs/autochop-1.2.0.jar (bukan yang -sources)
(atau push ke GitHub, workflow "build" menghasilkan jar di Artifacts)

Pasang: taruh jar di folder mods bersama Fabric API 0.141.3+1.21.11.

Tombol (bisa diubah di Controls > AutoChop):
- Right Shift : buka menu
- R           : start / stop
- END         : panic (stop semua)

Menu: Start/Stop, Auto Makan, Auto Tanam, Mode Produktif, Hancurkan Daun, Stop jika bahaya,
radius Depan/Kiri/Kanan/Belakang (dihitung dari posisi & arah hadap saat START),
kehalusan kamera, ambang lapar. Pengaturan tersimpan di config/autochop.json.

Mode produktif: tebang -> langsung pohon berikutnya (daftar pohon di-scan sekali), daun penghalang
dihancurkan, lari saat jalan, lapar -> makan sampai kenyang -> lanjut tebang. Kecepatan menebang
tetap normal (vanilla).
