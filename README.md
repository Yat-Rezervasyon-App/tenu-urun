# TENU

TENU, toplantı kaydını dinler, konuşmaları yazıya döker ve içinden kararları, görevleri, riskleri ve açık konuları çıkarır. Her madde, toplantıda söylendiği cümleye bağlıdır ve yetkili bir kişi onaylamadan kesinleşmez.

Bu depoda ürünün bütün kodu bulunur: backend, mobil uygulama ve ikisinin arasındaki API sözleşmesi.

> **Durum:** Proje boştur. Backend ve mobil uygulama açılır, örnek testler geçer, ama henüz hiçbir ürün özelliği yazılmamıştır.

## İçindekiler

- [Parçalar birlikte nasıl çalışır](#parçalar-birlikte-nasıl-çalışır)
- [Klasörler ve sorumlular](#klasörler-ve-sorumlular)
- [İlk kurulum](#ilk-kurulum)
- [Günlük çalışma](#günlük-çalışma)
- [Güvenlik taraması](#güvenlik-taraması)
- [Ortak kurallar](#ortak-kurallar)
- [Sık kullanılan terimler](#sık-kullanılan-terimler)

## Parçalar birlikte nasıl çalışır

```
Telefon (mobil/)
   │  HTTPS, sozlesme/openapi.yaml dosyasındaki uçlar
   ▼
Backend: api süreci ─────► PostgreSQL ◄───── Backend: isci süreci
   │                       (veri ve iş            │
   ▼                        kuyruğu)              ├──► Ses deposu: kaydı okur
Ses deposu (S3)                                   ├──► Model servisi: sesi yazıya döker
                                                  └──► Dil modeli: maddeleri çıkarır
```

1. Kullanıcı telefonda toplantıyı açar, katılımcılar kayda onay verir ve kayıt alınır.
2. Telefon kaydı `api` sürecine yükler. Ses depoya, yapılacak iş kuyruğa yazılır.
3. `isci` süreci kuyruktan işi alır, sesi model servisine yazdırır, sonra dil modeliyle maddeleri çıkarır.
4. Yetkili kişi maddeleri telefondan onaylar, düzeltir veya reddeder.

Kullanıcı girişi ayrı bir programda, Keycloak'ta yapılır. Backend parola saklamaz.

## Klasörler ve sorumlular

| Klasör | Yazan | İçerik | Ayrıntı |
| --- | --- | --- | --- |
| `backend/` | Emre ve Zeynep | Spring Boot uygulaması, model servisi ve geliştirici ortamı | [backend/README.md](backend/README.md) |
| `mobil/` | Alp | iOS ve Android için React Native CLI uygulaması | [mobil/README.md](mobil/README.md) |
| `sozlesme/` | Emre ve Zeynep yazar, Alp onaylar | Backend ile mobilin uyduğu API tanımı | [sozlesme/README.md](sozlesme/README.md) |

Sunucuların kurulumu ve işletimi Ahmet'tedir.

<a id="ilk-kurulum"></a>

## İlk kurulum

Depoyu bilgisayarınıza alın:

```bash
git clone <depo adresi>
cd <depo klasörü>
```

Sonra yalnızca çalışacağınız bölümü kurun:

| Kim | Ne kurar | Nereye bakar |
| --- | --- | --- |
| Emre | Java 21, Docker | [Backend kurulumu](backend/README.md#kurulum) |
| Zeynep | Java 21, Docker, Python | [Backend kurulumu](backend/README.md#kurulum) ve [model servisi](backend/model-servisi/README.md) |
| Alp | Node.js, Xcode, Android Studio | [Mobil kurulum](mobil/README.md#kurulum) |

Alp'in backend'i bilgisayarına kurması gerekmez. Bir uç hazır olana kadar sözleşmeden üretilen sahte yanıtlarla çalışır.

## Günlük çalışma

1. Güncel kodu alın ve kendi dalınızı açın:

   ```bash
   git switch main
   git pull
   git switch -c emre/e3-davet
   ```

   Dal adı örnektir: kişi, iş numarası ve kısa konu.

2. Değişikliği yapın ve ilgili klasörün testlerini çalıştırın:

   ```bash
   (cd backend && ./basla.sh test)
   (cd mobil && npm run denetle)
   ```

3. Değişikliği kaydedip gönderin ve GitHub'da bir birleştirme isteği (PR) açın:

   ```bash
   git add -A
   git commit -m "Davet: süresi dolan kod reddediliyor"
   git push -u origin HEAD
   ```

4. GitHub'daki **Denetim** ve **Güvenlik** yeşil olunca ve başka biri onaylayınca PR `main` dalına alınır.

## Güvenlik taraması

GitHub'daki **Güvenlik** denetimi, Java, Python ve npm bağımlılıklarını dolaylı olanlarla ve testte kullanılanlarla birlikte bilinen güvenlik açıklarına karşı tarar. Her PR'da, `main` dalında ve hafta içi her sabah çalışır.

CVSS puanı 7,0 ve üstünde olan (yüksek, kritik) veya puanı olmayan açık denetimi kırmızı yapar. Daha düşük puanlılar yalnızca çalışmanın özet sayfasında listelenir. Açık yeni yayımlanmışsa denetim, bağımlılığa dokunmayan bir PR'da da kırmızı olabilir.

Kırmızı olunca:

1. Paketi düzeltilmiş sürüme yükseltin. Sürüm, özet sayfasındaki bağlantıda yazar.
2. Düzeltilmiş sürüm yoksa `.github/osv-scanner.toml` dosyasına nedeni ve bitiş tarihi olan bir istisna ekleyin. Bu dosyayı Ahmet onaylar.

## Ortak kurallar

Kod, aşağıdaki numaralı kurallara uyar. İstisnası yoktur; her PR'da otomatik denetlenir.

- [Backend kod kuralları](backend/KURALLAR.md)
- [Mobil kod kuralları](mobil/KURALLAR.md)
- [API sözleşmesi kuralları](sozlesme/KURALLAR.md)

Bunların yanında herkes için geçerli çalışma kuralları:

1. **`main` her zaman çalışır durumdadır.** Doğrudan `main` dalına yazılmaz, bir başkasının onayıyla girilir.
2. **PR küçük tutulur.** 400 satırı geçen değişiklik bölünür. Bir PR mümkünse yalnızca `backend/` veya yalnızca `mobil/` içinde kalır.
3. **Önce sözleşme, sonra kod.** Yeni uç önce `sozlesme/openapi.yaml` dosyasına ayrı bir PR olarak yazılır ve Alp onaylar.
4. **Sırlar depoya girmez.** Parola, anahtar ve sertifika yüklenmez. Bu depodaki parolalar yalnızca geliştiricinin bilgisayarındaki ortam içindir.
5. **Gerçek toplantı kaydı kullanılmaz.** Geliştirme ve test yalnızca üretilmiş örnek seslerle yapılır.
6. **Günlüğe içerik yazılmaz.** Ses, transkript ve madde metni günlüklere, bildirimlere ve çökme raporlarına girmez.

Bir iş, testi yazılmış, sözleşmesi güncel, yetki kontrolü yapılmış ve başka biri tarafından denenmişse bitmiş sayılır.

## Sık kullanılan terimler

| Terim | Anlamı |
| --- | --- |
| Uç | API'de bir adres ve yaptığı iş, örneğin `GET /toplantilar` |
| Belirteç | Giriş yapan kişiyi tanıtan ve her istekle gönderilen kod (token) |
| Transkript | Konuşmanın yazıya dökülmüş hâli |
| Segment | Transkriptin tek bir konuşmacıya ait kısa parçası |
| Madde | Toplantıdan çıkarılan karar, görev, risk veya açık konu |
| Kanıt | Maddenin dayandığı cümle, konuşmacı ve zaman |
| Bana Özel | Kişinin kendi görev ve kararlarını gördüğü ekran |
