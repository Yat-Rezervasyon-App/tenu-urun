import React from 'react';
import { StyleSheet, Text } from 'react-native';
import { tipografi, useRenkler } from '../tema';

type Ozellikler = {
  tur?: keyof typeof tipografi;
  children?: React.ReactNode;
  renk?: string;
  ortala?: boolean;
};

/** Uygulamadaki bütün yazılar bu bileşenle gösterilir. */
export function Yazi({
  tur = 'govde',
  children,
  renk,
  ortala = false,
}: Ozellikler) {
  const renkler = useRenkler();

  return (
    <Text
      style={[
        stiller[tur],
        ortala ? stiller.ortali : null,
        { color: renk ?? renkler.yazi },
      ]}
    >
      {children}
    </Text>
  );
}

const stiller = StyleSheet.create({
  // Yatay düzende uzun veya büyütülmüş yazı taşmasın, alt satıra geçsin.
  altbilgi: {
    flexShrink: 1,
    fontSize: tipografi.altbilgi.boyut,
    lineHeight: tipografi.altbilgi.satirYuksekligi,
  },
  baslik: { fontSize: tipografi.baslik.boyut, fontWeight: '700' },
  uygulamaAdi: {
    fontSize: tipografi.uygulamaAdi.boyut,
    fontWeight: '600',
    letterSpacing: tipografi.uygulamaAdi.harfAraligi,
    lineHeight: tipografi.uygulamaAdi.satirYuksekligi,
  },
  bolumBasligi: {
    fontSize: tipografi.bolumBasligi.boyut,
    fontWeight: '700',
    letterSpacing: tipografi.bolumBasligi.harfAraligi,
    lineHeight: tipografi.bolumBasligi.satirYuksekligi,
  },
  bolumAciklamasi: {
    fontSize: tipografi.bolumAciklamasi.boyut,
    fontWeight: '400',
    letterSpacing: tipografi.bolumAciklamasi.harfAraligi,
    lineHeight: tipografi.bolumAciklamasi.satirYuksekligi,
  },
  bilgiKutusuBasligi: {
    fontSize: tipografi.bilgiKutusuBasligi.boyut,
    fontWeight: '600',
    letterSpacing: tipografi.bilgiKutusuBasligi.harfAraligi,
    lineHeight: tipografi.bilgiKutusuBasligi.satirYuksekligi,
  },
  bilgiKutusuAciklamasi: {
    fontSize: tipografi.bilgiKutusuAciklamasi.boyut,
    fontWeight: '400',
    letterSpacing: tipografi.bilgiKutusuAciklamasi.harfAraligi,
    lineHeight: tipografi.bilgiKutusuAciklamasi.satirYuksekligi,
  },
  govde: { fontSize: tipografi.govde.boyut },
  girisMetni: {
    fontSize: tipografi.girisMetni.boyut,
    fontWeight: '400',
    letterSpacing: tipografi.girisMetni.harfAraligi,
    lineHeight: tipografi.girisMetni.satirYuksekligi,
  },
  iletisimBasligi: {
    fontSize: tipografi.iletisimBasligi.boyut,
    fontWeight: '600',
    letterSpacing: tipografi.iletisimBasligi.harfAraligi,
    lineHeight: tipografi.iletisimBasligi.satirYuksekligi,
  },
  iletisimMesaji: {
    fontSize: tipografi.iletisimMesaji.boyut,
    fontWeight: '400',
    letterSpacing: tipografi.iletisimMesaji.harfAraligi,
    lineHeight: tipografi.iletisimMesaji.satirYuksekligi,
  },
  onayEtiketi: {
    fontSize: tipografi.onayEtiketi.boyut,
    fontWeight: '400',
    letterSpacing: tipografi.onayEtiketi.harfAraligi,
    lineHeight: tipografi.onayEtiketi.satirYuksekligi,
  },
  metinDugmesi: {
    fontSize: tipografi.metinDugmesi.boyut,
    fontWeight: '600',
    letterSpacing: tipografi.metinDugmesi.harfAraligi,
    lineHeight: tipografi.metinDugmesi.satirYuksekligi,
  },
  butonMetni: {
    fontSize: tipografi.butonMetni.boyut,
    fontWeight: '600',
    letterSpacing: tipografi.butonMetni.harfAraligi,
    lineHeight: tipografi.butonMetni.satirYuksekligi,
  },
  kutuBasligi: {
    fontSize: tipografi.kutuBasligi.boyut,
    fontWeight: '600',
    lineHeight: tipografi.kutuBasligi.satirYuksekligi,
  },
  kutuMetni: {
    fontSize: tipografi.kutuMetni.boyut,
    lineHeight: tipografi.kutuMetni.satirYuksekligi,
  },
  sayfaBasligi: {
    fontSize: tipografi.sayfaBasligi.boyut,
    fontWeight: '600',
    textAlign: 'center',
  },
  ortali: { textAlign: 'center' },
});
