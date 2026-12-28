# Model servisi

Toplantı sesini yazıya döken ve konuşmacıları ayıran ayrı bir Python programı. Zeynep yazar.

> **Durum:** Yalnızca sağlık ucu vardır, henüz hiçbir model bağlı değildir.

## Neden ayrı bir program

Ses modelleri Python ile çalışır ve ekran kartı (GPU) ister. Ayrı durduğu için GPU sunucusuna tek başına kurulabilir. Java uygulamasının `isci` süreci ona HTTP ile bağlanır; telefon bu servise hiçbir zaman doğrudan erişmez.

## Çalıştırma

`backend/` klasöründe:

```bash
./basla.sh model
```

Komut ilk seferde `.venv` klasörünü kurar ve kitaplıkları indirir. Servis http://localhost:8100 adresinde açılır ve kod değişince kendini yeniler. Docker gerekmez.

Denemek için:

```bash
curl http://localhost:8100/saglik
```

Yanıt:

```json
{"durum":"CALISIYOR","modeller":[]}
```

Uçların denenebildiği sayfa http://localhost:8100/docs adresindedir.

## Testler

Önce ortam bir kez `./basla.sh model` veya `./basla.sh test` ile kurulmuş olmalıdır. Sonra bu klasörde:

```bash
.venv/bin/python -m pytest
```

## Dosyalar

| Dosya | İçerik |
| --- | --- |
| `servis/uygulama.py` | FastAPI uygulaması ve uçlar |
| `testler/` | pytest testleri |
| `requirements.txt` | Servisin çalışması için gereken kitaplıklar |
| `requirements-gelistirme.txt` | Bunlara ek olarak test kitaplıkları |

Yeni kitaplık sürümüyle birlikte yazılır, örneğin `fastapi==0.169.1`. Böylece herkes aynı sürümü kurar.

## Kurallar

- Model dosyaları ve ses kayıtları depoya girmez.
- Günlüğe ses veya transkript içeriği yazılmaz.
- Testler gerçek toplantı kaydı kullanmaz.
