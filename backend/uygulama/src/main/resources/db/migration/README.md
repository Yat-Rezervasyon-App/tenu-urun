# Veritabanı değişiklikleri

Veritabanındaki tablolar elle değil, bu klasördeki SQL dosyalarıyla oluşturulur. Uygulama açılırken Flyway henüz çalışmamış dosyaları sırayla çalıştırır. Böylece herkesin bilgisayarında ve sunucuda aynı tablolar olur.

Klasörde henüz SQL dosyası yoktur.

## Dosya adı

```
V20270118_1030__davet.sql
```

| Parça | Anlamı |
| --- | --- |
| `V` | Bir kez çalışacak değişiklik |
| `20270118_1030` | Dosyanın yazıldığı tarih ve saat, 18 Ocak 2027 10.30 |
| `__` | İki alt çizgi; tek yazılırsa Flyway dosyayı tanımaz |
| `davet` | Kısa konu, Türkçe karakter kullanmadan |

Sıra numarası yerine tarih kullanılır, çünkü iki kişi aynı gün `V5` adını alabilir.

## Yeni değişiklik eklemek

1. Bu klasörde yeni bir SQL dosyası açın.
2. `./basla.sh api` ile uygulamayı açın. Dosya kendiliğinden çalışır.
3. `./basla.sh test` ile boş bir veritabanında da çalıştığını görün.

Örnek:

```sql
CREATE TABLE davet (
    id          uuid PRIMARY KEY,
    kurum_id    uuid        NOT NULL,
    e_posta     text        NOT NULL,
    olusturma   timestamptz NOT NULL DEFAULT now()
);
```

## Kurallar

1. **`main` dalına girmiş dosya değiştirilmez.** Flyway dosyanın değiştiğini görür ve uygulama açılmaz. Düzeltme için yeni dosya yazılır.
2. **Her tabloda** UUID birincil anahtar ve `olusturma` zamanı bulunur.
3. **`kurum` dışındaki her tabloda** `kurum_id` zorunludur.
4. **Başkasının tablosu** o tablonun sahibiyle konuşulmadan değiştirilmez.

## Kendi dalınızda dosyayı değiştirdiyseniz

`main` dalına girmemiş bir dosyayı düzelttiğinizde uygulama `checksum mismatch` hatasıyla açılmayabilir. `backend/` klasöründe geliştirme verisini silip yeniden açın. **Bilgisayarınızdaki geliştirme verisi silinir.**

```bash
docker compose -f gelistirme/docker-compose.yml down -v
./basla.sh api
```
