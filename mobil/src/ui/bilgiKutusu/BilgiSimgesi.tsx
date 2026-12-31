import React from 'react';
import { StyleSheet, View } from 'react-native';
import { bosluk, useRenkler } from '../tema';

type Ozellikler = {
  buyuk?: boolean;
  tur?: 'bilgi' | 'karar' | 'tehlike' | 'uyari';
};

/** Daire içinde "i" veya "!" işareti. Simge kitaplığı seçilene kadar elle çizilir. */
export function BilgiSimgesi({ buyuk = false, tur = 'bilgi' }: Ozellikler) {
  const renkler = useRenkler();
  // Kararın Figma'da ayrı bir rengi belirlenene kadar bilgi görünümü kullanılır.
  const gorunum = tur === 'karar' ? 'bilgi' : tur;
  const dolgu = { backgroundColor: renkler[gorunum] };

  return (
    <View
      style={[
        stiller.daire,
        buyuk ? stiller.buyuk : null,
        { borderColor: renkler[gorunum] },
        gorunum === 'bilgi' ? stiller.ters : null,
      ]}
    >
      <View style={[stiller.cizgi, buyuk ? stiller.buyukCizgi : null, dolgu]} />
      <View style={[stiller.nokta, buyuk ? stiller.buyukNokta : null, dolgu]} />
    </View>
  );
}

const stiller = StyleSheet.create({
  buyuk: {
    borderRadius: 28,
    borderWidth: 2,
    gap: bosluk.cokKucuk,
    height: 56,
    width: 56,
  },
  buyukCizgi: { borderRadius: 2, height: 14, width: 4 },
  buyukNokta: { borderRadius: 2, height: 4, width: 4 },
  cizgi: { borderRadius: 1, height: 6, width: 2 },
  daire: {
    alignItems: 'center',
    borderRadius: 10,
    borderWidth: 1.5,
    gap: 1.5,
    height: 20,
    justifyContent: 'center',
    width: 20,
  },
  nokta: { borderRadius: 1, height: 2, width: 2 },
  ters: { flexDirection: 'column-reverse' },
});
