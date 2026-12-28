# TENU backend

Emre ve Zeynep'in birlikte çalıştığı backend projesi. Şu an boştur: açılır, testleri geçer, iş kodu içermez.

## Gerekenler

- Java 21 (`brew install openjdk@21`)
- Docker (Docker Desktop, OrbStack veya Colima)
- Python 3.11 veya üstü (yalnızca model servisi için)

## İlk açılış

```bash
cd backend
./basla.sh        # veritabanı, kimlik sunucusu ve ses deposunu açar
./basla.sh test   # bütün testleri çalıştırır
./basla.sh api    # API'yi açar
```

API açıkken http://localhost:8080/actuator/health adresi `"status":"UP"` döner.

| Komut | Ne yapar |
| --- | --- |
| `./basla.sh` | Geliştirici ortamını açar |
| `./basla.sh api` | API sürecini açar (8080) |
| `./basla.sh isci` | İşçi sürecini açar |
| `./basla.sh model` | Model servisini açar (8100) |
| `./basla.sh test` | Java ve Python testlerini çalıştırır |
| `./basla.sh durdur` | Ortamı kapatır; veriler kalır |

## Kim nerede çalışır

Java klasörleri `backend/uygulama/src/main/java/tr/com/tein/tenu/` altındadır.

| Klasör | Yazan | İçerik |
| --- | --- | --- |
| `ortak` | Emre | Hata gövdesi, sayfalama, zaman, iz kodu |
| `kimlik` | Emre | Belirteç doğrulama, oturumdaki kişi |
| `kurum` | Emre | Kurum, davet, proje, üyelik, yetki kuralları |
| `toplanti` | Emre | Toplantı, katılımcı, onay, durum makinesi |
| `kayit` | Emre | Yükleme oturumu, ses deposu, saklama |
| `bildirim` | Emre | Olay tablosu, anlık bildirim, e-posta |
| `dogrulama` | Emre | Madde onayı, geçmiş, konuşmacı eşleme |
| `denetim` | Emre | Denetim kaydı |
| `isleme` | Zeynep | İş kuyruğu, işçi, yeniden deneme |
| `model` | Zeynep | Model yönlendirici ve sağlayıcı adaptörleri |
| `konusma` | Zeynep | Transkript, segment, terim sözlüğü |
| `cikarim` | Zeynep | İstem, şema, kanıt denetimi, maddeler |
| `hafiza` | Zeynep | Bana Özel, arama, karar ilişkisi |
| `backend/model-servisi` | Zeynep | Sesi yazıya döken ayrı Python programı |

API sözleşmesi depo kökündeki `sozlesme/` klasöründedir. `backend/gelistirme/` yalnızca geliştiricinin bilgisayarındaki ortam içindir.

## Kurallar

1. Herkes kendi dalında çalışır; `main` dalına diğerinin onayıyla girilir.
2. Bir paket diğerinin tablosuna erişmez, servisini çağırır.
3. Yeni uç önce depo kökündeki `sozlesme/openapi.yaml` dosyasına yazılır ve Alp onaylar.
4. Veritabanını yalnızca Flyway dosyaları değiştirir. Ad tarihle başlar: `V20270118_1030__davet.sql`.
5. Parola, anahtar ve gerçek toplantı kaydı depoya girmez.

## API'yi belirteçle denemek

Sağlık ucu dışındaki her istek belirteç ister. Geliştirme ortamında deneme kullanıcısı `deneme@ornek.com`, parolası `deneme`:

```bash
curl -s http://localhost:8180/realms/tenu/protocol/openid-connect/token \
  -d grant_type=password -d client_id=tenu-gelistirme \
  -d username=deneme@ornek.com -d password=deneme
```

Yanıttaki `access_token`, `Authorization: Bearer ...` başlığıyla gönderilir.
