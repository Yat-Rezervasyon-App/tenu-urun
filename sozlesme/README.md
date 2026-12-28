# API sözleşmesi

[`openapi.yaml`](openapi.yaml), mobil uygulamanın backend'den ne isteyebileceğini ve ne yanıt alacağını tarif eder. Backend de mobil de bu dosyaya uyar.

Dosya verinin kendisi değil, tarifidir. Bu tariften iki şey üretilir:

- mobil uygulamanın kullandığı TypeScript türleri
- backend hazır olmadan ekran yapabilmek için sahte yanıtlar

İki üretimin aracı henüz projede kurulu değildir; Alp'in A1 işinde eklenir.

Şu an dosyada yalnızca ortak hata gövdesi ve oturum tanımı bulunur. Uçlar, işler başladıkça eklenir.

## Yeni uç nasıl eklenir

1. Ucu yazacak kişi (Emre veya Zeynep) `openapi.yaml` dosyasını değiştirir. Kod yazmadan önce bu değişikliği ayrı bir PR olarak açar.
2. Alp, ekranın ihtiyacını karşılayıp karşılamadığına bakar ve onaylar.
3. PR birleşince iki taraf aynı anda başlar: backend ucu yazar, mobil sahte yanıtla ekranı yapar.
4. Backend bitince mobil gerçek sunucuya bağlanır.

## Örnek

Aşağıdaki parça, bir toplantının ayrıntısını döndüren ucu tarif eder. Yalnızca yazım örneğidir.

```yaml
paths:
  /toplantilar/{id}:
    get:
      operationId: toplantiAyrintisi
      summary: Toplantının ayrıntısı
      parameters:
        - name: id
          in: path
          required: true
          schema: { type: string, format: uuid }
      responses:
        "200":
          description: Toplantı bulundu
          content:
            application/json:
              schema: { $ref: "#/components/schemas/Toplanti" }
        "404":
          description: Toplantı yok veya başka kurumun
          content:
            application/json:
              schema: { $ref: "#/components/schemas/Hata" }

components:
  schemas:
    Toplanti:
      type: object
      required: [id, baslik, baslangic]
      properties:
        id: { type: string, format: uuid }
        baslik: { type: string }
        baslangic: { type: string, format: date-time }
```

## Yazım kuralları

Numaralı kuralların tamamı [KURALLAR.md](KURALLAR.md) dosyasındadır. En sık gerekenler:

| Konu | Kural |
| --- | --- |
| Temel yol | `/api/v1` |
| Alan adları | Türkçe ve camelCase, örneğin `teslimTarihi` |
| Zaman | ISO 8601 ve UTC, örneğin `2027-01-18T10:30:00Z` |
| Süre | Milisaniye |
| Liste | `{icerik, sonraki}` döner. `sonraki` boşsa liste bitmiştir |
| Hata | `{code, message, traceId}` döner. Uygulama davranışını `code` belirler |
| Kayıt oluşturma | `POST` istekleri `Idempotency-Key` başlığı alır, böylece tekrarlanan istek ikinci kayıt açmaz |
| Uyumluluk | Yayınlanmış alan silinmez ve anlamı değişmez, yalnızca yeni alan eklenir |

## Durum kodları

| Kod | Anlamı |
| --- | --- |
| 400 | Geçersiz alan |
| 401 | Oturum yok veya süresi dolmuş |
| 403 | Kişinin yetkisi yok |
| 404 | Kayıt yok veya başka kurumun |
| 409 | Durum ya da sürüm çakışması |
| 413 | Dosya çok büyük |
| 415 | Desteklenmeyen dosya türü |
