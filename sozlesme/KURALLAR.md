# API sözleşmesi kuralları

Bu kurallar `openapi.yaml` dosyası içindir. İstisnası yoktur; kural yanlışsa önce kural değişir, sonra sözleşme.

**Denetim** sütunu: *Otomatik* kural her PR'da denetlenir ve bozulursa PR'ın denetimi kırmızı olur. *İnceleme* kuralına PR'ı inceleyen bakar.

| No | Kural | Denetim |
| --- | --- | --- |
| S-01 | Yeni uç veya değişiklik önce burada, ayrı bir PR'da yazılır. Mobil sorumlusu onaylamadan kod yazılmaz. | İnceleme |
| S-02 | Yollar küçük harf ve tire ile, çoğul adla yazılır: `/toplantilar/{id}`, `/kvkk-basvurulari`. Temel yol `/api/v1` yalnızca `servers` alanında durur. | Otomatik (çoğul ad: inceleme) |
| S-03 | Alan adları camelCase, şema adları PascalCase yazılır. İkisi de Türkçedir ve Türkçe karakter içermez: `teslimTarihi`, `ToplantiYaniti`. | Otomatik (Türkçe ad: inceleme) |
| S-04 | Her uçta `summary`, benzersiz `operationId`, en az bir 2xx ve bir 4xx yanıtı bulunur. | Otomatik |
| S-05 | Bütün 4xx ve 5xx yanıtları `Hata` şemasını döner. Başka hata gövdesi yazılmaz. | İnceleme |
| S-06 | Liste uçları `{icerik, sonraki}` döner. | İnceleme |
| S-07 | Zaman `format: date-time` ve UTC, yalnızca gün `format: date`, süre milisaniye ve adı `Ms` ile biter: `baslangicMs`. | İnceleme |
| S-08 | Kayıt oluşturan `POST` uçları `Idempotency-Key` başlığını tanımlar. | İnceleme |
| S-09 | Başkası tarafından değiştirilebilen kaydın güncellenmesi `surum` ister ve çakışmada 409 döner. | İnceleme |
| S-10 | Yayınlanmış alan silinmez, adı, türü ve anlamı değişmez. Yalnızca yeni alan eklenir. | İnceleme |
| S-11 | Belirteç istemeyen uç `security: []` yazar ve nedenini açıklamasında belirtir. | İnceleme |
| S-12 | Zorunlu alanlar `required` listesinde, boş gelebilen alanlar `type: [string, "null"]` biçiminde açıkça yazılır. | İnceleme |

Bilgisayarınızda denetlemek için bu klasörde:

```bash
npx @redocly/cli@2.99.0 lint
```
