# Mobil kod kuralları

Bu kurallar `mobil/` altındaki bütün kod için geçerlidir. Amaç, kodu kim yazarsa yazsın aynı yapıda olmasıdır.

- **İstisna yoktur.** Kurala uymayan kod `main` dalına girmez.
- **Kural yanlışsa kural değişir.** Önce bu dosyayı ve denetimini değiştiren ayrı bir PR açılır, onaylanınca kod yazılır. Kuralı değiştiren PR'da başka değişiklik olmaz.
- **Numara kullanılır.** İnceleme yorumları kuralı numarasıyla gösterir, örneğin "M-04".

**Denetim** satırı: *Otomatik* kuralı `npm run denetle` ve her PR'da çalışan GitHub denetimi yakalar. *İnceleme* kuralına PR'ı inceleyen bakar.

## Örnek özellik

Her özellik bu düzende yazılır:

```
src/ekranlar/toplanti/
  ToplantiListesiEkrani.tsx      Ekran
  ToplantiAyrintisiEkrani.tsx    Ekran
  toplantiSorgulari.ts           Bu özelliğin bütün sunucu çağrıları
  bilesenler/
    ToplantiSatiri.tsx           Yalnızca bu özelliğin kullandığı parça
__tests__/ekranlar/toplanti/
  ToplantiListesiEkrani.test.tsx
```

```ts
// toplantiSorgulari.ts
export function useToplantilar() {
  return useQuery({ queryKey: ['toplantilar'], queryFn: toplantilariGetir });
}
```

```tsx
// ToplantiListesiEkrani.tsx
export function ToplantiListesiEkrani() {
  const { data, isPending, isError, refetch } = useToplantilar();

  if (isPending) {
    return <Yukleniyor />;
  }
  if (isError) {
    return <HataGorunumu yenidenDene={refetch} />;
  }
  return <ToplantiListesi toplantilar={data.icerik} />;
}
```

`Yukleniyor` ve `HataGorunumu` örnek adlardır, A3 işinde `src/ui` içinde yazılacaktır.

## Yapı

### M-01 Kod yalnızca tanımlı klasörlerde durur

`src/` altında yalnızca şu klasörler bulunur: `api`, `oturum`, `kayit`, `ui`, `gezinme`, `ekranlar`. `utils`, `helpers`, `common`, `hooks` gibi klasörler açılmaz. `src/` köküne dosya konmaz.

**Denetim:** Otomatik

### M-02 Bağımlılık tek yönlüdür

| Klasör | Kullanabileceği klasörler |
| --- | --- |
| `ui` | Hiçbiri |
| `api` | Hiçbiri |
| `oturum` | `api` |
| `kayit` | `api`, `oturum` |
| `ekranlar` | `api`, `oturum`, `kayit`, `ui` ve yalnızca `gezinme/turler.ts` |
| `gezinme` | `ekranlar`, `oturum`, `ui` |

Böylece kayıt, ekran kapansa da çalışır ve bileşen kiti hiçbir özelliğe bağlanmaz.

**Denetim:** Otomatik

### M-03 Her özellik aynı düzendedir

`ekranlar/<ozellik>/` klasöründe yalnızca `…Ekrani.tsx`, camelCase adlı `.ts` dosyaları ve `bilesenler/` bulunur. Bir özellik diğerinin dosyasını kullanmaz; iki özelliğin kullandığı parça `ui/` klasörüne taşınır.

**Denetim:** Otomatik

### M-04 Sunucuya tek yoldan gidilir

- `fetch`, `XMLHttpRequest`, `WebSocket` ve HTTP kitaplıkları yalnızca `src/api` içinde kullanılır.
- `useQuery` ve `useMutation` yalnızca `…Sorgulari.ts` dosyalarında yazılır. Ekran bu dosyadaki kancayı çağırır.
- Sunucu verisi `useState` ile kopyalanmaz, TanStack Query önbelleğinden okunur.

**Denetim:** İlk iki madde otomatik, sonuncu inceleme

### M-05 API türleri elle yazılmaz

Türler [`sozlesme/openapi.yaml`](../sozlesme/openapi.yaml) dosyasından `src/api/turler.ts` içine üretilir ve bu dosya elle değiştirilmez. Üretim komutu A1 işinde eklenir. Sözleşmede olmayan alan veya uç kullanılmaz.

**Denetim:** İnceleme

### M-06 Hassas işler tek yerdedir

- `react-native-keychain` ve `react-native-app-auth` yalnızca `src/oturum` içinde kullanılır.
- Ses kaydı kitaplığı yalnızca `src/kayit` içinde kullanılır.
- Belirteç Keychain ve Keystore dışında bir yere yazılmaz.

**Denetim:** İlk iki madde otomatik, sonuncu inceleme

## Bileşenler

### M-07 Bileşen tek biçimde yazılır

- Fonksiyon bildirimi ve adlı dışa aktarma kullanılır: `export function ToplantiSatiri({ toplanti }: Ozellikler)`. Varsayılan dışa aktarma yalnızca `App.tsx` içindedir.
- Sınıf bileşeni yazılmaz.
- Bir dosyada bir bileşen bulunur.
- Alınan değerlerin türü `Ozellikler` adını taşır.

**Denetim:** İlk üç madde otomatik, sonuncu inceleme

### M-08 Görünüm `ui/` klasöründen gelir

- `Text`, `TextInput`, `Pressable`, `Switch`, `Modal` ve `ActivityIndicator` yalnızca `src/ui` içinde kullanılır. Ekran bunların `ui/` karşılığını kullanır, örneğin `Yazi`.
- `Button` ve `Touchable…` bileşenleri hiçbir yerde kullanılmaz.
- Ekrana renk kodu ve satır içi stil yazılmaz. Renk, boşluk ve yazı ölçüsü `src/ui/tema.ts` dosyasından alınır.
- Her görünüm açık ve koyu temada çalışır.

**Denetim:** Otomatik (boşluk, yazı ölçüsü ve temalar: inceleme)

## Kod

### M-09 Türler gevşetilmez

`any`, `!`, `@ts-ignore`, `@ts-expect-error` ve `enum` kullanılmaz. Seçenekler metin birleşimiyle yazılır: `'ACIK' | 'TAMAMLANDI'`. `as` ile tür zorlanmaz.

**Denetim:** Otomatik (`as`: inceleme)

### M-10 Adlar Türkçedir

- Adlar Türkçe yazılır ama Türkçe karakter içermez. `use`, `ref`, `props` gibi yerleşik adlar kalabilir. Kancalar `use` ile başlar: `useToplantilar`.
- Bileşen dosyası `PascalCase.tsx`, diğerleri `camelCase.ts` olur.
- Kısaltma yapılmaz.

**Denetim:** Karakterler ve dosya adları otomatik, dil inceleme

### M-11 Biçim tartışılmaz

Kodu Prettier biçimler, düzeltmek için `npm run bicim-duzelt` çalıştırın. ESLint uyarısı hatadır. Dosya, boş ve yorum satırları dışında en çok 300 satırdır.

**Denetim:** Otomatik

### M-12 Günlükte ve çökme raporunda içerik yoktur

`console` kullanılmaz. Toplantı başlığı, kişi adı, transkript, madde metni ve belirteç hiçbir günlüğe veya çökme raporuna yazılmaz.

**Denetim:** İlk cümle otomatik, içerik inceleme

### M-13 Denetim susturulmaz

`eslint-disable` yazılmaz, test atlanmaz (`skip`, `only`). ESLint, TypeScript, Prettier ayarları, `kurallar.test.ts` ve GitHub denetimi gevşetilmez.

**Denetim:** İlk cümle otomatik, ikincisi inceleme

### M-14 Testsiz ekran girmez

- Her `…Ekrani.tsx` için `__tests__` altında aynı yolda test bulunur.
- Test dolu, boş, yüklenen ve hatalı görünümü dener.
- `kayit`, `oturum` ve `api` içindeki mantık ayrıca test edilir.
- Hata düzeltmesi, hatayı gösteren testle birlikte gelir.

**Denetim:** İlk madde otomatik, diğerleri inceleme

## Ürün

### M-15 Durum ve yetki sunucudan gelir

Durum adları sunucudaki gibi kullanılır, uygulama kendi toplantı durumunu türetmez. Uygulama, yetkisi olmayan kişiye düğmeyi göstermez ama asıl denetimi sunucunun yaptığını varsayar.

**Denetim:** İnceleme

### M-16 Her ekran dört durumu gösterir

Yüklenme, hata, boş liste ve dolu görünüm yazılır. Hata görünümünde "yeniden dene" bulunur. Sunucudan gelen `message` alanı kullanıcıya gösterilir, davranışı `code` belirler.

**Denetim:** İnceleme

### M-17 Erişilebilirlik baştan yazılır

Dokunulan her parçanın `accessibilityRole` ve gerekiyorsa `accessibilityLabel` değeri vardır. Dokunma alanı en az 44 birimdir. Yazı büyütme kapatılmaz.

**Denetim:** İnceleme

### M-18 Önce Figma

Yeni ekran önce Figma'da çizilir, PR açıklamasına Figma bağlantısı ve iki platformdan ekran görüntüsü eklenir.

**Denetim:** İnceleme

### M-19 Yeni kitaplık gerekçeyle eklenir

`package.json` dosyasına eklenen her kitaplığın neden gerektiği PR açıklamasında yazar. Yerel kod içeren kitaplık iki platformda da denenir. `package-lock.json` aynı PR'da güncellenir.

**Denetim:** İnceleme

### M-20 Yorum nedeni anlatır

Kodun ne yaptığı adlardan anlaşılır, yorum yalnızca nedeni açıklar. Kullanılmayan kod ve yorum satırına alınmış kod bırakılmaz.

**Denetim:** İnceleme
