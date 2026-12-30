# TENU backend

Mobil uygulamanın konuştuğu sunucu tarafı. Emre ve Zeynep aynı projede, ayrı klasörlerde çalışır.

> **Durum:** Proje boştur. Uygulama açılır, veritabanına bağlanır ve örnek testler geçer. Sağlık ucu dışında uç ve veritabanı tablosu yoktur.

## İçindekiler

- [Neyin içinde ne var](#neyin-içinde-ne-var)
- [Kurulum](#kurulum)
- [Çalıştırma](#çalıştırma)
- [Testler](#testler)
- [Kim nerede çalışır](#kim-nerede-çalışır)
- [Kod kuralları](#kod-kuralları)
- [Hata döndürmek ve iz kodu](#hata-döndürmek-ve-iz-kodu)
- [Sayfalı liste döndürmek](#sayfalı-liste-döndürmek)
- [API'yi belirteçle denemek](#apiyi-belirteçle-denemek)
- [Ayarlar](#ayarlar)
- [Sorun giderme](#sorun-giderme)

## Neyin içinde ne var

```
backend/
  basla.sh          Bütün geliştirici komutları
  uygulama/         Spring Boot uygulaması (Java 21, Spring Boot 4.2)
  model-servisi/    Sesi yazıya döken ayrı program (Python, FastAPI)
  gelistirme/       Geliştiricinin bilgisayarındaki veritabanı, Keycloak ve ses deposu
```

`uygulama/` tek bir uygulamadır, ama iki ayrı süreç olarak açılır:

| Süreç | Görevi | Web sunucusu |
| --- | --- | --- |
| `api` | Telefondan gelen isteklere yanıt verir | Var, 8080 |
| `isci` | Uzun süren ses işlerini arka planda yapar | Yok |

Böylece bir saatlik bir kayıt işlenirken telefonun istekleri beklemez.

## Kurulum

Gerekenler:

| Araç | Sürüm | Mac'te kurulum |
| --- | --- | --- |
| Java | 21 | `brew install openjdk@21` |
| Docker | Compose v2 içeren güncel bir sürüm | Docker Desktop, OrbStack veya Colima |
| Python | 3.11 veya üstü, `test` ve `model` komutları için | `brew install python` |

Maven kurmanız gerekmez, proje kendi sürümünü indirir. Docker Desktop büyük şirketlerde ücretlidir; kurmadan önce lisans koşullarına bakın.

Docker'ı açın ve şu komutları sırayla çalıştırın:

```bash
cd backend
./basla.sh
./basla.sh test
```

İlki veritabanını, Keycloak'ı ve ses deposunu açar. İkincisi bütün testleri çalıştırır ve sonunda `Bütün testler geçti.` yazar. İlk seferde dosyalar indiği için birkaç dakika sürebilir.

## Çalıştırma

Her süreç kendi terminal penceresinde açılır ve Ctrl+C ile kapanır.

| Komut | Ne yapar |
| --- | --- |
| `./basla.sh` | Geliştirici ortamını açar ve adresleri yazar |
| `./basla.sh api` | Ortamı ve API sürecini açar |
| `./basla.sh isci` | Ortamı ve işçi sürecini açar |
| `./basla.sh model` | Model servisini açar |
| `./basla.sh test` | Java ve Python testlerini ve kural denetimlerini çalıştırır |
| `./basla.sh duzelt` | Kod biçimini kendiliğinden düzeltir |
| `./basla.sh durum` | Ortamdaki programların durumunu gösterir |
| `./basla.sh durdur` | Ortamı kapatır, veriler kalır |

API'nin açıldığını denemek için:

```bash
curl http://localhost:8080/actuator/health
```

Yanıtta `"status":"UP"` yazmalıdır.

Geliştirici ortamının adresleri:

| Program | Adres | Giriş |
| --- | --- | --- |
| API | http://localhost:8080 | Belirteç gerekir |
| Model servisi | http://localhost:8100 | Yok |
| PostgreSQL | `localhost:5433`, veritabanı `tenu` | `tenu` / `tenu` |
| Keycloak yönetimi | http://localhost:8180 | `admin` / `admin` |
| Ses deposu (S3) | http://localhost:8333 | `tenu` / `tenu-gelistirme` |

Bu parolalar yalnızca kendi bilgisayarınız içindir, sunucuda kullanılmaz. PostgreSQL'in kapısı, bilgisayarda kurulu başka bir PostgreSQL ile çakışmasın diye 5432 değil 5433'tür.

### IntelliJ IDEA ile açmak

1. **Open** ile `backend/uygulama` klasörünü seçin.
2. Proje SDK'sını Java 21 yapın.
3. Terminalde `./basla.sh` ile ortamı açın.
4. `TenuUygulamasi` sınıfını çalıştırın. Profil verilmezse `api` açılır. İşçi için ortam değişkenlerine `SPRING_PROFILES_ACTIVE=isci` ekleyin.

## Testler

Bütün testler:

```bash
./basla.sh test
```

Yalnızca bir Java test sınıfı:

```bash
cd uygulama
./mvnw test -Dtest=ApiAcilisTest
```

Veritabanı kullanan testler gerçek PostgreSQL ile çalışır. Testcontainers her çalıştırmada boş bir veritabanı açar ve bitince siler; geliştirici veritabanınıza dokunmaz. Bu yüzden Docker açık olmalıdır.

Hazır örnekler `uygulama/src/test/java/tr/com/tein/tenu/` altındadır:

| Dosya | Ne dener |
| --- | --- |
| `ApiAcilisTest` | API açılıyor, sağlık ucu herkese açık, diğer adresler belirteçsiz reddediliyor |
| `IsciAcilisTest` | İşçi, web sunucusu açmadan başlıyor |
| `kurallar/` | Kod, KURALLAR.md dosyasındaki yapıya uyuyor |
| `VeritabaniKabi` | Test değildir; veritabanı isteyen testler `@Import(VeritabaniKabi.class)` ile kullanır |

## Kim nerede çalışır

Java paketleri `uygulama/src/main/java/tr/com/tein/tenu/` altındadır. Her paketin `package-info.java` dosyasında içeriği ve sahibi yazar.

**Emre**

| Paket | İçerik |
| --- | --- |
| `ortak` | Hata gövdesi, sayfalama, zaman, iz kodu |
| `kimlik` | Belirteç doğrulama, oturumdaki kişi |
| `kurum` | Kurum, davet, proje, üyelik, yetki kuralları |
| `toplanti` | Toplantı, katılımcı, onay, durum makinesi |
| `kayit` | Yükleme oturumu, ses deposu, saklama |
| `bildirim` | Olay tablosu, anlık bildirim, e-posta |
| `dogrulama` | Madde onayı ve geçmişi, konuşmacı eşleme |
| `denetim` | Kimin ne yaptığını tutan denetim kaydı |

**Zeynep**

| Paket veya klasör | İçerik |
| --- | --- |
| `isleme` | İş kuyruğu, işçi, yeniden deneme |
| `model` | Model yönlendirici ve sağlayıcı adaptörleri |
| `konusma` | Transkript, segment, terim sözlüğü |
| `cikarim` | İstem, şema, kanıt denetimi, maddeler |
| `hafiza` | Bana Özel, arama, karar ilişkisi |
| [`model-servisi/`](model-servisi/README.md) | Sesi yazıya döken ayrı Python programı |

## Kod kuralları

Bütün kurallar numaralı olarak **[KURALLAR.md](KURALLAR.md)** dosyasındadır ve istisnası yoktur. Kod yazmaya başlamadan önce okuyun; yeni bir paketin nasıl yazılacağı oradaki örnekte gösterilir.

Kuralların çoğunu `./basla.sh test` ve her PR'da çalışan GitHub denetimi yakalar. Kod biçimini kendiliğinden düzeltmek için `./basla.sh duzelt` çalıştırın.

Veritabanı değişiklikleri için ayrıca [veritabanı README dosyasına](uygulama/src/main/resources/db/migration/README.md) bakın.

## Hata döndürmek ve iz kodu

Bütün hatalar `{code, message, traceId}` gövdesiyle döner. Servis yalnızca hatayı fırlatır, yanıta `ortak` paketi çevirir:

```java
throw new UygulamaHatasi(HataTuru.BULUNAMADI);
```

Mobil uygulamanın ayrı davranması gereken durumda paket kendi hatasını türetir ve özel bir kod verir:

```java
class DavetSuresiHatasi extends UygulamaHatasi {
    private static final long serialVersionUID = 1L;

    DavetSuresiHatasi() {
        super(HataTuru.CAKISMA, "DAVET_SURESI_DOLDU", "Davetin süresi dolmuş.");
    }
}
```

`traceId`, isteğin günlükteki satırlarında `[iz:…]` olarak yazar. Hata mesajları kişisel veri taşıyabildiği için günlüğe yalnızca hatanın sınıfı ve kod satırları yazılır (B-13).

## Sayfalı liste döndürmek

Bütün listeler `{icerik, sonraki}` gövdesiyle döner. Mobil uygulama sonraki sayfayı, aldığı `sonraki` değerini geri göndererek ister; değer boşsa liste bitmiştir. Depo bir `Window` döner, gerisini `ortak` paketindeki `SayfaSirasi` yapar:

```java
interface ToplantiDeposu extends JpaRepository<Toplanti, UUID> {
    Window<Toplanti> findByKurumId(UUID kurumId, ScrollPosition konum, Limit adet, Sort siralama);
}
```

```java
private static final SayfaSirasi SIRA = SayfaSirasi.azalan("olusturma", Instant::parse);

SayfaYaniti<ToplantiYaniti> listele(UUID kurumId, String sonraki) {
    return SIRA.yanit(
            depo.findByKurumId(kurumId, SIRA.konum(sonraki), Limit.of(50), SIRA.siralama()),
            toplanti -> new ToplantiYaniti(toplanti.id(), toplanti.baslik()));
}
```

- Sıralanan alan `NOT NULL` olmalıdır. Eşit değerler `id` ile sıralanır; tabloya süzülen alan, sıralanan alan ve `id` için birlikte bir dizin ekleyin.
- `sonraki` içindeki sıralama değeri istemciye görünür. Başkasının görmemesi gereken bir alana göre sıralamayın.
- Bozuk `sonraki` 400 döner.

## API'yi belirteçle denemek

Geliştirici ortamında hazır bir kullanıcı vardır: `deneme@ornek.com`, parolası `deneme`. Ortam açıkken belirteç alın:

```bash
BELIRTEC=$(curl -s http://localhost:8180/realms/tenu/protocol/openid-connect/token \
  -d grant_type=password -d client_id=tenu-gelistirme \
  -d username=deneme@ornek.com -d password=deneme \
  | python3 -c 'import json, sys; print(json.load(sys.stdin)["access_token"])')
```

Sonra isteğe ekleyin:

```bash
curl -i -H "Authorization: Bearer $BELIRTEC" http://localhost:8080/api/v1/deneme
```

Henüz uç yazılmadığı için yanıt 404 olur. Belirteç göndermezseniz 401 döner. Belirteç kısa sürede geçersiz olur; tekrar 401 alırsanız yenisini alın.

Parolayla belirteç alan `tenu-gelistirme` istemcisi yalnızca bu ortamdadır. Mobil uygulama `tenu-mobil` istemcisini kullanır ve girişi tarayıcıda açar.

## Ayarlar

Ayar dosyaları `uygulama/src/main/resources/` altındadır:

| Dosya | Kapsamı |
| --- | --- |
| `application.yml` | İki süreç |
| `application-api.yml` | Yalnızca `api` |
| `application-isci.yml` | Yalnızca `isci` |

Sunucuya göre değişen değerler ortam değişkeniyle verilir. Verilmezse geliştirici ortamının değeri kullanılır.

| Değişken | Varsayılan |
| --- | --- |
| `TENU_VERITABANI_ADRESI` | `jdbc:postgresql://localhost:5433/tenu` |
| `TENU_VERITABANI_KULLANICI` | `tenu` |
| `TENU_VERITABANI_PAROLA` | `tenu` |
| `TENU_KIMLIK_ADRESI` | `http://localhost:8180/realms/tenu` |
| `TENU_API_PORT` | `8080` |

## Sorun giderme

| Belirti | Yapılacak |
| --- | --- |
| `Docker kurulu ama çalışmıyor` | Docker uygulamasını açın, hazır olmasını bekleyip komutu yineleyin |
| `Java 21 bulunamadı` | `brew install openjdk@21` çalıştırın |
| `The following files had format violations` | `./basla.sh duzelt` çalıştırın |
| `B-04 (backend/KURALLAR.md)` gibi bir ileti | Kod o numaralı kurala uymuyor, [KURALLAR.md](KURALLAR.md) dosyasında kuralı okuyup kodu düzeltin |
| `port is already allocated` veya `Port 8080 was already in use` | O kapıyı kullanan programı `lsof -i :8080` ile bulup kapatın. API için başka kapı: `TENU_API_PORT=8090 ./basla.sh api` |
| İlk açılış uzun sürüyor | İndirme sürüyordur. Başka bir terminalde `./basla.sh durum` ile bakın |
| `No migrations found` uyarısı | Henüz tablo olmadığı için beklenir, ilk Flyway dosyasıyla kaybolur |
| `tenu-realm.json` değişti ama Keycloak'a yansımadı | Dosya yalnızca ilk açılışta okunur. `./basla.sh durdur` sonrası `./basla.sh` ile yeniden açın |

Geliştirici veritabanını ve ses deposunu tamamen boşaltmak için aşağıdaki komutu çalıştırın. **Bilgisayarınızdaki geliştirme verisi geri gelmez biçimde silinir.**

```bash
docker compose -f gelistirme/docker-compose.yml down -v
```
