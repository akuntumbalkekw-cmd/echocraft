# EchoCraft 0.1.0 (Tahap 1)

Mod suara client-side untuk Minecraft **Java** 1.21.11 (Fabric). Tidak berjalan di Bedrock.

## Status
- Sudah dites: cooldown, arah hotbar, config (`CoreTests`), dan semua file audio.
- **Belum dikompilasi terhadap Minecraft dan belum dites di game.** Build pertama bisa gagal.

## Isi Tahap 1
Hotbar kiri/kanan, buka/tutup inventory, drop Q (satu dan satu stack), ambil item,
hit sword/axe/mace ke player/mob, mace smash. Tiap suara punya 3 variasi.

## Build
GitHub: push project ini, buka tab Actions, unduh artifact `echocraft-jar`.
Lokal (JDK 21, Gradle 9.2): `gradle build`, hasil di `build/libs/`.
Pasang JAR (bukan yang `-sources`) bersama Fabric API 0.141.3+1.21.11 di folder `mods`.

## Config
`config/echocraft.json`: volume master, kategori, dan per suara (aktif, volume, pitch,
variasi pitch, cooldown). Dibaca saat game dibuka.

## Menambah suara
1. Simpan OGG Vorbis **mono** di `assets/echocraft/sounds/<kategori>/`.
2. Daftarkan di `sounds.json`.
3. Tambah konstanta di `SoundKey` dan panggil `playUi` atau `playAt`.
4. Tambah subtitle di `lang/en_us.json`.

Suara bawaan dibuat ulang dengan `python3 tools/generate_sounds.py` (menimpa `sounds.json`).
File hilang atau rusak ditangani loader suara vanilla (tercatat di log); belum dites.

## Batasan client-side
- Suara vanilla tetap berbunyi; suara EchoCraft ditambahkan di atasnya.
- Hit dipastikan dari paket damage server, jadi tertunda sebesar ping.
- Senjata dibaca saat konfirmasi tiba: ganti slot sangat cepat bisa memberi suara salah.
- Critical tidak dikirim pasti ke client; tidak ada di Tahap 1.
- Server dengan combat custom mungkin tidak mengirim data damage seperti vanilla.
- Drop dari dalam layar inventory belum didukung.

## Tahap berikutnya
2: GUI, preview, profil. 3: gerak dan elytra. 4: senjata lain. 5: blok/GUI blok.
6: item dan ambience.

## Tes manual di game
Ganti slot (dua arah), buka/tutup inventory, Q dan Ctrl+Q, ambil item, pukul mob dan player
dengan tiap senjata, smash dari ketinggian, ayunan meleset (harus diam), F3+T, keluar-masuk world.
