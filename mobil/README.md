# TENU mobil

TENU'nun iOS ve Android uygulaması. Alp yazar. React Native 0.89 CLI ve TypeScript ile kurulmuştur.

> **Durum:** Proje boştur. Uygulama açılınca "Boş proje çalışıyor." yazan tek bir ekran gösterir. iOS ve Android'de ilk gerçek derleme henüz yapılmamıştır.

## İçindekiler

- [Kurulum](#kurulum)
- [Çalıştırma](#çalıştırma)
- [Denetimler](#denetimler)
- [Klasörler](#klasörler)
- [Kod kuralları](#kod-kuralları)
- [Backend'e bağlanmak](#backende-bağlanmak)
- [Yeni kitaplık eklemek](#yeni-kitaplık-eklemek)
- [Uygulama kimliği](#uygulama-kimliği)
- [Sorun giderme](#sorun-giderme)

## Kurulum

### Ortak

| Araç | Sürüm | Mac'te kurulum |
| --- | --- | --- |
| Node.js | 22.13 veya üstü 22, ya da 24.3 veya üstü 24 | `brew install node@24` veya nodejs.org |
| Watchman | Güncel | `brew install watchman` |

Kitaplıkları kurun:

```bash
cd mobil
npm ci
```

`npm ci`, `package-lock.json` dosyasındaki sürümleri aynen kurar. Depoyu ilk aldığınızda ve bu dosya değiştiğinde çalıştırın.

### iOS

Yalnızca Mac'te derlenir.

1. App Store'dan güncel Xcode'u kurun ve bir kez açın.
2. Xcode'da **Settings > Components** bölümünden bir iOS simülatörü indirin.
3. CocoaPods'u kurun: `brew install cocoapods`
4. iOS bağımlılıklarını kurun:

   ```bash
   cd ios
   pod install
   cd ..
   ```

İlk `pod install`, `ios/Podfile.lock` dosyasını oluşturur. Bu dosyayı depoya ekleyin, herkes aynı sürümleri kullansın. `ios/Pods/` klasörü depoya girmez.

### Android

1. Android Studio'yu kurun.
2. **SDK Manager** bölümünden şunları indirin (sürümler `android/build.gradle` dosyasında yazar):
   - Android SDK Platform 37
   - Android SDK Build-Tools 37.0.0
   - NDK 28.2.13676358
3. **Device Manager** bölümünden bir emülatör oluşturun.
4. JDK 17 kurun. React Native bu sürümü önerir; daha yeni sürümlerde sorun çıkabilir.
5. `~/.zshrc` dosyasına SDK yolunu ekleyin ve yeni bir terminal açın:

   ```bash
   export ANDROID_HOME=$HOME/Library/Android/sdk
   export PATH=$PATH:$ANDROID_HOME/emulator:$ANDROID_HOME/platform-tools
   ```

## Çalıştırma

İki komut da gerekirse Metro'yu kendisi açar. Metro, JavaScript kodunu uygulamaya gönderen programdır ve çalışırken açık kalmalıdır.

| Komut | Ne yapar |
| --- | --- |
| `npm run ios` | Uygulamayı derler ve iOS simülatöründe açar |
| `npm run android` | Uygulamayı derler ve açık emülatörde veya bağlı telefonda başlatır |
| `npm start` | Yalnızca Metro'yu açar |

İlk derleme uzun sürer, sonrakiler daha kısadır. Ekran kodunu değiştirip kaydedince uygulama kendini yeniler. `ios/` veya `android/` içinde değişiklik yaparsanız yeniden derlemeniz gerekir.

Xcode ile açarken `ios/Tenu.xcworkspace` dosyasını seçin, `Tenu.xcodeproj` dosyasını değil.

## Denetimler

PR açmadan önce üçü de geçmelidir:

| Komut | Ne denetler |
| --- | --- |
| `npm test` | Jest testleri |
| `npm run lint` | Kod düzeni ve yaygın hatalar |
| `npm run tur-denetle` | TypeScript türleri |

Örnek test `__tests__/App.test.tsx` dosyasındadır. Testler telefon olmadan çalıştığı için yerel kod isteyen kitaplıklar `jest.setup.js` dosyasında taklit edilir.

## Klasörler

```
mobil/
  App.tsx          Uygulamanın giriş noktası
  src/
    api/           Sözleşmeden üretilen türler, istemci, hata çevirisi
    oturum/        Giriş, belirteç yenileme, çıkış
    kayit/         Ses kaydı, parça dosyaları, yükleme kuyruğu
    ui/            Bileşen kiti, tema, yazı ve renkler
    gezinme/       Ekranlar arası geçiş, sekmeler, derin bağlantı
    ekranlar/      Özellik başına ekranlar
  __tests__/       Jest testleri
  testler/         Maestro ile uçtan uca akışlar
  ios/ android/    Yerel projeler
```

`src/ekranlar/BaslangicEkrani.tsx` geçici ekrandır, ilk gerçek ekran gelince silinir. Boş klasörlerdeki `.gitkeep` dosyaları, klasöre ilk dosya girince silinebilir.

## Kod kuralları

1. **Ekran doğrudan istek atmaz.** Sunucu çağrıları her özelliğin kendi sorgu dosyasında durur.
2. **API türleri elle yazılmaz.** Türler [sözleşmeden](../sozlesme/README.md) üretilir.
3. **`kayit/` ekranlardan bağımsızdır.** Ekran kapansa da kayıt ve yükleme sürer.
4. **Durum adları sunucudan geldiği gibi kullanılır.** Uygulama kendi toplantı durumunu türetmez.
5. **Renk, yazı ve boşluk `ui/` içinden alınır.** Ekrana elle renk kodu yazılmaz.
6. **Yeni ekran önce Figma'da çizilir, sonra kodlanır.**
7. **Belirteç güvenli alanda saklanır.** Keychain ve Keystore dışında bir yere yazılmaz.

## Backend'e bağlanmak

Proje henüz sunucuya bağlanmaz. Bağlantı ve sahte yanıtlar A1 işinde yazılır. Backend kendi bilgisayarınızda açıksa adresler şöyledir:

| Uygulama nerede | Backend adresi |
| --- | --- |
| iOS simülatörü | `http://localhost:8080` |
| Android emülatörü | `http://10.0.2.2:8080` |

Android emülatöründe `localhost` bilgisayarı değil emülatörün kendisini gösterir, bu yüzden `10.0.2.2` kullanılır. Test ve gerçek kullanımda bağlantı yalnızca HTTPS ile kurulur.

## Yeni kitaplık eklemek

```bash
npm install <kitaplık>
(cd ios && pod install)
```

İkinci satır yalnızca iOS yerel kodu içeren kitaplıklar için gereklidir. Ardından uygulamayı yeniden derleyin ve `package.json`, `package-lock.json` ile değiştiyse `ios/Podfile.lock` dosyalarını birlikte kaydedin.

## Uygulama kimliği

Uygulama kimliği iOS ve Android'de `tr.com.tein.tenu`, görünen adı TENU'dur. Aynı kimlikle kurulmuş başka bir TENU uygulaması varsa yeni kurulum onun yerine geçer. Geliştirme, test ve gerçek kullanım için ayrı kimlikler A1 işinde hazırlanır.

## Sorun giderme

| Belirti | Yapılacak |
| --- | --- |
| iOS derlemesi `with-environment.sh: No such file` veya `sandbox is not in sync` ile duruyor | `ios/` içinde `pod install` çalıştırın |
| iOS derlemesinde Node bulunamıyor | `echo "export NODE_BINARY=$(command -v node)" > ios/.xcode.env.local` |
| Android `SDK location not found` diyor | `ANDROID_HOME` tanımını denetleyin ve yeni bir terminal açın |
| Android derlemesi Java sürümünden yakınıyor | `java -version` ile bakın, `JAVA_HOME` JDK 17'yi göstermeli. Backend Java 21 kullanır, ikisi aynı bilgisayarda durabilir |
| 8081 kapısı dolu | Başka bir Metro açıktır. Onu kapatın veya `npm start -- --port 8082` ile açıp `npm run ios -- --port 8082` çalıştırın |
| Kod değişti ama ekran eski | `npm start -- --reset-cache` |
