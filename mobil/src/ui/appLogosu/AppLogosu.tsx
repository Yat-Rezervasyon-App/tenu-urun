import React from 'react';
import { StyleSheet, View } from 'react-native';
import { Yazi } from '../yazi/Yazi';
import { bosluk, useRenkler, yaricap } from '../tema';

type Ozellikler = {
  tur?: 'buyuk' | 'yatay' | 'simge';
};

/** Uygulamanın geçici yazı logosu. */
export function AppLogosu({ tur = 'buyuk' }: Ozellikler) {
  const renkler = useRenkler();

  return (
    <View
      style={[
        stiller.logo,
        stiller[tur],
        tur === 'simge'
          ? {
              backgroundColor: renkler.marka,
              backgroundImage: renkler.logoRenkGecisi,
            }
          : null,
        tur === 'yatay' ? { backgroundColor: renkler.logoZemin } : null,
      ]}
    >
      <Yazi
        renk={tur === 'simge' ? renkler.markaYazi : undefined}
        tur={tur === 'buyuk' ? 'baslik' : 'govde'}
      >
        {tur === 'simge' ? 'T' : 'TENU'}
      </Yazi>
    </View>
  );
}

// Yazı büyütülünce logo kesilmesin diye ölçüler en az değer olarak verilir.
const stiller = StyleSheet.create({
  logo: { alignItems: 'center', justifyContent: 'center' },
  buyuk: { minHeight: 96, minWidth: 96 },
  yatay: {
    borderRadius: yaricap.orta,
    height: 36,
    paddingHorizontal: bosluk.ortaKucuk,
    paddingVertical: bosluk.cokKucuk,
    width: 69.5,
  },
  simge: {
    borderRadius: yaricap.orta,
    height: 40,
    width: 40,
  },
});
