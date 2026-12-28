# TENU

Toplantı kayıtlarından karar ve görev çıkaran TENU ürününün kodu. Backend ve mobil uygulama bu tek depodadır.

| Klasör | Yazan | İçerik |
| --- | --- | --- |
| [`backend/`](backend/README.md) | Emre ve Zeynep | Spring Boot uygulaması, model servisi, geliştirici ortamı |
| [`mobil/`](mobil/README.md) | Alp | React Native CLI uygulaması (iOS ve Android) |
| `sozlesme/` | Emre ve Zeynep yazar, Alp onaylar | Backend ile mobil arasındaki API sözleşmesi |

Kurulum adımları her klasörün kendi README dosyasındadır.

## Ortak kurallar

1. Herkes kendi dalında çalışır, `main` dalına başka birinin onayıyla girilir.
2. Bir PR mümkünse yalnızca `backend/` veya yalnızca `mobil/` içinde değişiklik yapar.
3. Yeni uç önce `sozlesme/openapi.yaml` dosyasına yazılır.
4. Parola, anahtar ve gerçek toplantı kaydı depoya girmez.
