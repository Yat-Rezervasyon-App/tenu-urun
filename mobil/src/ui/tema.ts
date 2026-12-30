import { useColorScheme } from 'react-native';

/** Geçici değerler. A3 işinde Figma'daki renk, boşluk ve yazı ölçüleriyle değiştirilir. */
const acikRenkler = {
  zemin: '#F3F9FB',
  yuzey: '#FFFFFF',
  yazi: '#0A1628',
  ikincilYazi: '#3C5566',
  metinMarka: '#0D55A8',
  logoRenkGecisi:
    'linear-gradient(135deg, #57E0FF 0%, #00A8E6 50%, #0D55A8 100%)',
  logoZemin: '#E8F4F8',
  marka: '#00D4FF',
  markaYazi: '#0B1220',
  butonZemin: '#0B74C4',
  butonYazi: '#FFFFFF',
  ters: '#FFFFFF',
  karartma: '#00000066',
  kenar: '#D3E4EC',
  kartKenari: '#132A49',
  oynaticiZemin: '#FFFFFF',
  oynaticiKenari: '#D3E4EC',
  oynaticiYazi: '#0B1220',
  golge: '#00000029',
  yerTutucu: '#667085',
  kapaliZemin: '#F2F4F7',
  girisBosZemin: '#E8F4F8',
  kapaliYazi: '#667085',
  bilgi: '#026AA2',
  bilgiKenari: '#93C5FD',
  bilgiZemin: '#F0F9FF',
  tehlike: '#EF4444',
  tehlikeKenari: '#EF4444',
  tehlikeZemin: '#FEF2F2',
  uyari: '#B54708',
  uyariKenari: '#FCD34D',
  uyariZemin: '#FFFAEB',
};
const koyuRenkler: typeof acikRenkler = {
  zemin: '#0B1220',
  yuzey: '#1D2939',
  yazi: '#FFFFFF',
  ikincilYazi: '#98A2B3',
  metinMarka: '#8AB4F8',
  logoRenkGecisi:
    'linear-gradient(135deg, #57E0FF 0%, #00A8E6 50%, #0D55A8 100%)',
  logoZemin: '#1D2939',
  marka: '#00D4FF',
  markaYazi: '#0B1220',
  butonZemin: '#00D4FF',
  butonYazi: '#0B1220',
  ters: '#FFFFFF',
  karartma: '#00000066',
  kenar: '#475467',
  kartKenari: '#475467',
  oynaticiKenari: '#475467',
  oynaticiZemin: '#0D1F3C',
  oynaticiYazi: '#FFFFFF',
  golge: '#00000029',
  yerTutucu: '#98A2B3',
  kapaliZemin: '#1D2939',
  girisBosZemin: '#1D2939',
  kapaliYazi: '#98A2B3',
  bilgi: '#36BFFA',
  bilgiKenari: '#36BFFA',
  bilgiZemin: '#0B2A3D',
  tehlike: '#F97066',
  tehlikeKenari: '#F97066',
  tehlikeZemin: '#3A1512',
  uyari: '#FDB022',
  uyariKenari: '#FDB022',
  uyariZemin: '#3A2606',
};

export const bosluk = {
  enKucuk: 2,
  cokKucuk: 6,
  kucuk: 8,
  ortaKucuk: 10,
  onDort: 14,
  ara: 12,
  orta: 16,
  ortaBuyuk: 20,
  buyuk: 24,
  otuzIki: 32,
  bolumlerArasi: 12,
  kirkSekiz: 48,
};

export const yaricap = { xs: 4, kontrol: 8, orta: 12, kart: 16, modal: 24 };

/** Dokunulan parçaların en küçük kenarı (M-17). */
export const dokunmaAlani = 44;

export const tipografi = {
  baslik: { boyut: 32 },
  sayfaBasligi: { boyut: 18 },
  uygulamaAdi: { boyut: 22.5, satirYuksekligi: 32.5, harfAraligi: -0.1125 },
  girisMetni: { boyut: 17, satirYuksekligi: 22, harfAraligi: -0.085 },
  govde: { boyut: 16 },
  bolumBasligi: { boyut: 28, satirYuksekligi: 34, harfAraligi: -0.42 },
  bolumAciklamasi: { boyut: 18, satirYuksekligi: 22, harfAraligi: -0.085 },
  kutuBasligi: { boyut: 14, satirYuksekligi: 20 },
  bilgiKutusuBasligi: { boyut: 15, satirYuksekligi: 20, harfAraligi: 0 },
  bilgiKutusuAciklamasi: { boyut: 13, satirYuksekligi: 18, harfAraligi: 0 },
  kutuMetni: { boyut: 13, satirYuksekligi: 18 },
  iletisimBasligi: {
    boyut: 17,
    satirYuksekligi: 22,
    harfAraligi: -0.085,
  },
  iletisimMesaji: { boyut: 15, satirYuksekligi: 20, harfAraligi: 0 },
  butonMetni: { boyut: 17, satirYuksekligi: 22, harfAraligi: -0.085 },
  onayEtiketi: { boyut: 16, satirYuksekligi: 21, harfAraligi: 0 },
  metinDugmesi: { boyut: 16, satirYuksekligi: 21, harfAraligi: 0 },
  altbilgi: { boyut: 12, satirYuksekligi: 16 },
};

export function useRenkler() {
  return useColorScheme() === 'dark' ? koyuRenkler : acikRenkler;
}
