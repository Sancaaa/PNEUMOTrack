# PNEUMOTrack

Aplikasi Android untuk deteksi dini sinyal pneumonia pada anak dari suara batuk. Rekam batuk → kirim ke server AI → tampilkan hasil (Pneumonia / Bukan Pneumonia) beserta riwayat dan waveform.

## Struktur Repo

| Folder | Isi |
|---|---|
| **`app/`** | Aplikasi Android (Kotlin + Jetpack Compose). Kode utama di `app/src/main/java/com/sancasite/pneumotrack/`. |
| **`server_side/`** | Kode server AI (FastAPI + TensorFlow). Memproses audio dan mengembalikan prediksi. |
| **`UI_reference/`** | Mockup desain & aset gambar (referensi tampilan, bukan kode). |

## Android (`app/`)

- `data/audio/` — akuisisi audio (`AudioRecord` → WAV), playback, waveform, noise check
- `data/db/` — Room (riwayat recording + hasil)
- `data/network/` — Retrofit client ke server
- `data/repository/` — penghubung DB + jaringan
- `work/` — upload background (WorkManager)
- `ui/` — layar Compose (Home, Guidance, Recording, Loading, Result, List, Profile) + tema

Build: `./gradlew assembleDebug` (minSdk 26).

## Server (`server_side/`)

| File | Fungsi |
|---|---|
| `app.py` | FastAPI — endpoint `POST /predict` (multipart field `audio`) |
| `predictor.py` | Pipeline audio: preprocessing, segmentasi batuk, ekstraksi MFCC, inferensi |
| `model.py` | Loader model (encoder, autoencoder, One-Class SVM) |
| `deployment_v3/` | Bobot model & scaler terlatih |
| `requirements.txt` | Dependency Python |

Jalankan:

```bash
cd server_side
pip install -r requirements.txt
uvicorn app:app --host 0.0.0.0 --port 8777
```

Response `/predict`:

```json
{
  "status": "success",
  "prediction": "Pneumonia",
  "confidence": 1.0,
  "chunks": 5,
  "svm": { "label": "...", "score": 0.0 },
  "autoencoder": { "label": "...", "error": 0.0, "threshold": 0.0 }
}
```

> Base URL server di-set di `app/src/main/java/com/sancasite/pneumotrack/data/network/NetworkModule.kt`. Karena HTTP plain, host-nya juga harus terdaftar di `app/src/main/res/xml/network_security_config.xml`.

## UI Reference (`UI_reference/`)

Hanya berisi mockup (`*.png`) dan aset gambar (anak, dokter, logo) yang dipakai di aplikasi. **Bukan kode** — murni referensi desain.
