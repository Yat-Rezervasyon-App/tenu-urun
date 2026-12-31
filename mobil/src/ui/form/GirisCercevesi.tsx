import React from 'react';
import { StyleSheet, View } from 'react-native';
import { Yazi } from '../yazi/Yazi';
import { bosluk, useRenkler, yaricap } from '../tema';

type Ozellikler = {
  children?: React.ReactNode;
  devreDisi?: boolean;
  bosMu?: boolean;
  hataMi?: boolean;
  hataMetni?: string;
  etiket?: string;
  yardimMetni?: string;
  zorunlu?: boolean;
};

/** Bütün giriş alanlarının etiketi, kenarlıklı kutusu ve yardım metni. */
export function GirisCercevesi({
  children,
  bosMu = false,
  devreDisi = false,
  hataMi = false,
  hataMetni,
  etiket = '',
  yardimMetni,
  zorunlu = false,
}: Ozellikler) {
  const renkler = useRenkler();

  return (
    <View style={stiller.giris}>
      <Yazi tur="kutuBasligi">{zorunlu ? `${etiket} *` : etiket}</Yazi>
      <View
        style={[
          stiller.alan,
          hataMi ? stiller.hatali : null,
          {
            backgroundColor: devreDisi
              ? renkler.kapaliZemin
              : bosMu
              ? renkler.girisBosZemin
              : renkler.yuzey,
            borderColor: hataMi ? renkler.tehlikeKenari : renkler.kenar,
          },
        ]}
      >
        {children}
      </View>
      {hataMetni ? (
        <Yazi renk={renkler.tehlike} tur="kutuMetni">
          {hataMetni}
        </Yazi>
      ) : yardimMetni ? (
        <Yazi renk={renkler.ikincilYazi} tur="kutuMetni">
          {yardimMetni}
        </Yazi>
      ) : null}
    </View>
  );
}

// Genişlik verilmez, yükseklik en az değerdir: dar ekran ve büyük yazı sığsın.
const stiller = StyleSheet.create({
  alan: {
    alignItems: 'center',
    borderRadius: yaricap.kontrol,
    borderWidth: 1,
    flexDirection: 'row',
    gap: bosluk.ortaKucuk,
    minHeight: 52,
    paddingHorizontal: bosluk.orta,
  },
  hatali: { borderWidth: 1.5 },
  giris: { alignSelf: 'stretch', gap: bosluk.cokKucuk },
});
