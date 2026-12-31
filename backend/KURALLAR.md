# Backend kod kuralları

Bu kurallar `backend/` altındaki bütün kod için geçerlidir. Amaç, kodu kim yazarsa yazsın aynı yapıda olmasıdır.

- **İstisna yoktur.** Kurala uymayan kod `main` dalına girmez.
- **Kural yanlışsa kural değişir.** Önce bu dosyayı ve denetimini değiştiren ayrı bir PR açılır, onaylanınca kod yazılır. Kuralı değiştiren PR'da başka değişiklik olmaz.
- **Numara kullanılır.** İnceleme yorumları kuralı numarasıyla gösterir, örneğin "B-04".

**Denetim** satırı: *Otomatik* kuralı `./basla.sh test` ve her PR'da çalışan GitHub denetimi yakalar. *İnceleme* kuralına PR'ı inceleyen bakar.

## Örnek paket

Her paket bu düzende yazılır. Yeni bir özelliğe başlarken bu listeyi izleyin.

```
toplanti/
  package-info.java               Paketin içeriği ve sahibi
  Toplanti.java                   Varlık: tablo satırı            paket içi
  ToplantiDurumu.java             Enum                            public olabilir
  ToplantiDeposu.java             Veritabanı erişimi              paket içi
  ToplantiServisi.java            İş kuralları                    public
  ToplantiDenetleyici.java        HTTP uçları                     paket içi
  ToplantiOlusturmaIstegi.java    Gelen gövde, record             paket içi olabilir
  ToplantiYaniti.java             Dönen gövde, record             public olabilir
```

```java
@RestController
@RequestMapping("/api/v1/toplantilar")
class ToplantiDenetleyici {

    private final ToplantiServisi servis;

    ToplantiDenetleyici(ToplantiServisi servis) {
        this.servis = servis;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ToplantiYaniti olustur(@Valid @RequestBody ToplantiOlusturmaIstegi istek) {
        return servis.olustur(istek);
    }
}
```

```java
@Service
public class ToplantiServisi {

    private final ToplantiDeposu depo;
    private final Clock saat;

    ToplantiServisi(ToplantiDeposu depo, Clock saat) {
        this.depo = depo;
        this.saat = saat;
    }

    @Transactional
    ToplantiYaniti olustur(ToplantiOlusturmaIstegi istek) {
        Toplanti toplanti = depo.save(new Toplanti(istek.baslik(), saat.instant()));
        return new ToplantiYaniti(toplanti.id(), toplanti.baslik());
    }
}
```

## Yapı

### B-01 Kod yalnızca tanımlı paketlerde durur

Paketler: `ortak`, `kimlik`, `kurum`, `toplanti`, `kayit`, `bildirim`, `dogrulama`, `denetim`, `isleme`, `model`, `konusma`, `cikarim`, `hafiza`. Yeni paket ve alt paket açılmaz. `util`, `helper`, `common` gibi paketler de yoktur; ortak kod `ortak` paketine girer.

**Denetim:** Otomatik

### B-02 Sınıf adı görevini söyler

| Görev | Ad | İşaret |
| --- | --- | --- |
| HTTP uçları | `…Denetleyici` | `@RestController` |
| İş kuralı, arka plan işi, dış sisteme bağlanan sınıf | `…Servisi` | `@Service` |
| Veritabanı erişimi | `…Deposu` | Spring Data arayüzü |
| Spring ayarı | `…Ayari` | `@Configuration` |
| Ayar değerleri | `…Ayarlari` | `@ConfigurationProperties` |
| Gelen gövde, dönen gövde | `…Istegi`, `…Yaniti` | `record` |
| Hata | `…Hatasi` | `RuntimeException` alt sınıfı |

Bu ekler başka işte kullanılmaz. `@Component` kullanılmaz. `Manager`, `Helper`, `Util`, `Impl` adları verilmez.

**Denetim:** Otomatik (son cümle: inceleme)

### B-03 Paketin iç işleri dışarı açılmaz

Varlık, depo, denetleyici ve Spring ayarı sınıfları `public` yapılmaz. Başka paket yalnızca servisi ve servisin kullandığı record, enum ve hataları görür. Böylece kimse başkasının tablosuna erişemez.

Sorgu metni de aynı sınıra uyar:

- Bir tablonun sahibi, varlığının bulunduğu pakettir. SQL ve JPQL sorgusu yalnızca kendi paketinin tablolarını okur ve yazar. Varlığı olmayan tablo sorguda kullanılmaz, çünkü sahibi belli değildir.
- Sorgu metni yalnızca depodaki `@Query` veya `@NativeQuery` içinde yazılır. `@NamedQuery`, `@Procedure`, `JdbcTemplate`, `JdbcClient`, `EntityManager`, Hibernate `Session`, `JpaSort` ve `java.sql` kullanılmaz; kaynak dosyalarına adlandırılmış sorgu ve varlık eşlemesi konmaz, çünkü oralardaki sorgu denetlenemez.

**Denetim:** Otomatik

### B-04 Katman atlanmaz

Sıra her zaman denetleyici, servis, depo şeklindedir. Denetleyici depoya erişmez ve yalnızca kendi paketinin servisini çağırır; tek istisna oturumdaki kişiyi veren `kimlik` paketidir. Başka paketin verisi gerekiyorsa bunu servis, diğer paketin servisinden ister. Denetleyicide iş kuralı yazılmaz.

**Denetim:** Otomatik (son cümle: inceleme)

### B-05 Varlık API'ye çıkmaz

Uçlar gövdede yalnızca `…Istegi` alır, `…Yaniti` veya `void` döner; ikisi de `record` olur. `Map`, `List` ve `ResponseEntity` dönülmez: liste için `icerik` ve `sonraki` alanlı bir `…Yaniti` yazılır, durum kodu `@ResponseStatus` ile verilir. Varlık sınıfı bu sınıflarda ve denetleyicide geçmez.

**Denetim:** Otomatik

### B-06 `ortak` kimseye bağlı değildir

`ortak` paketi başka paketi kullanmaz. İçine yalnızca en az iki paketin gerçekten kullandığı kod girer.

**Denetim:** Otomatik (ikinci cümle: inceleme)

### B-07 Dış bağlantı tek yerden yapılır

HTTP istemcisi yalnızca `model` ve `bildirim` paketlerinde, S3 istemcisi yalnızca `kayit` paketinde kullanılır. Dil ve konuşma modellerine giden tek paket `model`'dir.

**Denetim:** Otomatik (son cümle: inceleme)

### B-08 İşlem sınırı servistedir

`@Transactional` yalnızca `…Servisi` sınıflarında ve Spring'in kendi işaretiyle kullanılır. İşlem içinden HTTP isteği yapılmaz, dosya yüklenmez.

**Denetim:** Otomatik (son cümle: inceleme)

## Kod

### B-09 Bağımlılık kurucudan gelir

Alanlara `@Autowired` ve `@Value` yazılmaz. Bağımlılıklar `private final` alandır ve kurucudan verilir. Ayar değerleri `…Ayarlari` record'u ile okunur. Lombok kullanılmaz.

**Denetim:** Otomatik (Lombok: inceleme)

### B-10 Zaman saatten okunur

Şimdiki zaman, kurucudan gelen `Clock` ile alınır: `saat.instant()`. `Instant.now()`, `LocalDate.now(ZoneId)`, `Clock.systemUTC()` ve `System.currentTimeMillis()` kullanılmaz, yoksa süreye bağlı kod test edilemez. Zaman `Instant`, yalnızca gün `LocalDate`, süre `Duration` türündedir. `Date`, `Calendar` ve `LocalDateTime` kullanılmaz.

**Denetim:** Otomatik

### B-11 Enum veritabanında metindir

Varlıktaki her enum alanı `@Enumerated(EnumType.STRING)` taşır.

**Denetim:** Otomatik

### B-12 Hatalar tek biçimdedir

- Kendi hata sınıflarımız `…Hatasi` adını taşır ve `RuntimeException` alt sınıfıdır.
- `throw new RuntimeException(...)` ve `throw new Exception(...)` yazılmaz.
- Hatayı HTTP yanıtına yalnızca `ortak` paketi çevirir. Denetleyici `try/catch` ile yanıt üretmez.
- Hata yakalanıp yutulmaz: ya işlenir ya da yeniden fırlatılır.

**Denetim:** Otomatik (son iki madde: inceleme)

### B-13 Günlükte içerik yoktur

Günlük yalnızca SLF4J ile yazılır; `System.out` ve `printStackTrace` kullanılmaz. Ses, transkript, madde metni, toplantı başlığı, e-posta, parola ve belirteç günlüğe yazılmaz. Kayıt, kimliğiyle anılır: `log.info("Toplantı işlendi: {}", toplantiId)`.

**Denetim:** İlk cümle otomatik, içerik inceleme

### B-14 Adlar Türkçedir

Sınıf, metot, alan ve tablo adları Türkçe yazılır ama Türkçe karakter içermez: `olusturmaZamani`. `Clock`, `id`, `url` gibi yerleşik teknik adlar kalabilir. Kısaltma yapılmaz: `tplSrv` değil `toplantiServisi`.

**Denetim:** Karakterler otomatik, dil inceleme

### B-15 Biçim tartışılmaz

- Kodu Spotless biçimler. Düzeltmek için `./basla.sh duzelt` çalıştırın.
- Derleyici uyarısı hatadır.
- Yıldızlı `import` yazılmaz.
- Dosya, testler dahil en çok 400 satırdır, uzarsa bölünür.

**Denetim:** Otomatik

### B-16 Denetim susturulmaz

`@SuppressWarnings`, `@Disabled`, `spotless:off` ve `NOSONAR` kullanılmaz. Geçmeyen test silinmez, düzeltilir. `kurallar` testleri, `pom.xml` içindeki denetimler ve GitHub denetimi gevşetilmez.

**Denetim:** Otomatik (son iki cümle: inceleme)

## Veritabanı

### B-17 Şemayı yalnızca Flyway değiştirir

Dosya adı tarih ve saatle başlar: `V20270118_1030__davet.sql`. `main` dalına girmiş dosya değiştirilmez ve silinmez, düzeltme yeni dosyayla yapılır.

**Denetim:** Otomatik

### B-18 Her tablo ortak alanları taşır

- `id uuid PRIMARY KEY`
- `olusturma timestamptz NOT NULL`
- `kurum` dışında `kurum_id uuid NOT NULL`
- Zaman alanları `timestamptz` olur.
- Tablo ve alan adları tekil, küçük harfli ve alt çizgilidir: `proje_uyeligi`.
- Yabancı anahtar ve sık süzülen alanlar için dizin eklenir.

**Denetim:** İlk dört madde otomatik, son ikisi inceleme

## API ve güvenlik

### B-19 Sözleşmede olmayan uç yazılmaz

Her uç önce [`sozlesme/openapi.yaml`](../sozlesme/openapi.yaml) dosyasına girer. Koddaki yol, metot, alan adları ve durum kodları sözleşmeyle aynıdır.

**Denetim:** Yol ve metot otomatik, gövde ve durum kodu inceleme

### B-20 Yetki servistedir

- Her servis metodu, kişinin o kaydı görmeye veya değiştirmeye yetkisi olduğunu denetler.
- Her sorgu kurumla sınırlanır. Başka kurumun kaydı 404 döner.
- Kurum ve kişi kimliği istekten değil oturumdan alınır.
- Belirteçsiz açık uç yalnızca `GuvenlikAyari` içinde ve gerekçesiyle tanımlanır.

**Denetim:** İnceleme

### B-21 Gelen veri doğrulanır

İstek record'larında doğrulama işaretleri (`@NotBlank`, `@Size`) bulunur ve denetleyici `@Valid` kullanır. SQL ve JPQL metin birleştirerek yazılmaz, parametre kullanılır.

**Denetim:** İnceleme

## Test ve değişiklik

### B-22 Testsiz kod girmez

- Her `…Servisi` ve `…Denetleyici` için aynı pakette `…Test` sınıfı bulunur.
- Denetleyici testi başarılı yanıtı, yetkisiz kişiyi ve başka kurumdan kişiyi dener.
- Hata düzeltmesi, hatayı gösteren testle birlikte gelir.
- Veritabanı isteyen test gerçek PostgreSQL ile çalışır (`VeritabaniKabi`), H2 kullanılmaz.
- Test adı Türkçedir ve beklenen davranışı söyler: `suresiDolanDavetReddedilir`.

**Denetim:** İlk madde otomatik, diğerleri inceleme

### B-23 Yeni kitaplık gerekçeyle eklenir

`pom.xml` ve `requirements.txt` dosyasına eklenen her kitaplığın neden gerektiği PR açıklamasında yazar. Spring Boot'un veya Java'nın yaptığı iş için kitaplık eklenmez.

**Denetim:** İnceleme

### B-24 Yorum nedeni anlatır

Kodun ne yaptığı adlardan anlaşılır, yorum yalnızca nedeni açıklar. Kullanılmayan kod ve yorum satırına alınmış kod bırakılmaz.

**Denetim:** İnceleme

## Python: `model-servisi/`

| No | Kural | Denetim |
| --- | --- | --- |
| P-01 | Kodu ruff biçimler ve denetler, ayarı `ruff.toml` dosyasındadır. Düzeltmek için `./basla.sh duzelt`. | Otomatik |
| P-02 | Her işlevin parametre ve dönüş türü yazılır. `print` kullanılmaz, günlük `logging` ile yazılır. | Otomatik |
| P-03 | `noqa` ve `type: ignore` ile denetim susturulmaz. | Otomatik |
| P-04 | Dosya en çok 400 satırdır. | Otomatik |
| P-05 | Kitaplık sürümü `==` ile sabitlenir. | Otomatik |
| P-06 | Uçlar yalnızca `servis/uygulama.py` içindedir ve iş yapmaz. Model kodu `servis/` altında konusuna göre ayrı dosyadadır. | İnceleme |
| P-07 | İstek ve yanıtlar pydantic modelidir. | İnceleme |
| P-08 | Adlar Türkçedir, Türkçe karakter içermez. B-13, B-22 (ilk madde dışında), B-23 ve B-24 burada da geçerlidir. | İnceleme |
