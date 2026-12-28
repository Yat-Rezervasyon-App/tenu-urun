# TENU mobil

Alp'in çalıştığı iOS ve Android uygulaması. React Native 0.89 CLI ve TypeScript ile kuruldu. Şu an boştur: tek bir başlangıç ekranı açar.

## Gerekenler

- Node.js 22.11 veya üstü
- iOS için Xcode ve CocoaPods (`brew install cocoapods`)
- Android için Android Studio, SDK ve bir emülatör

## İlk açılış

```bash
cd mobil
npm ci
```

iOS:

```bash
(cd ios && pod install)
npm run ios
```

Android:

```bash
npm run android
```

`ios/` içindeki `Podfile.lock` ilk `pod install` sonunda oluşur ve depoya eklenir. Yerel kod içeren bir kitaplık eklenince `pod install` yinelenir.

## Denetimler

```bash
npm test
npm run lint
npm run tur-denetle
```

## Klasörler

| Klasör | İçerik |
| --- | --- |
| `src/api` | Sözleşmeden üretilen türler, istemci, hata çevirisi |
| `src/oturum` | Giriş, belirteç yenileme, çıkış |
| `src/kayit` | Ses kaydı, parça dosyaları, yükleme kuyruğu |
| `src/ui` | Bileşen kiti, tema, yazı ve renkler |
| `src/gezinme` | Yığınlar, sekmeler, derin bağlantı |
| `src/ekranlar` | Özellik başına ekranlar |
| `testler` | Maestro ile uçtan uca akışlar |

Uygulama kimliği iki platformda da `tr.com.tein.tenu` şeklindedir.
