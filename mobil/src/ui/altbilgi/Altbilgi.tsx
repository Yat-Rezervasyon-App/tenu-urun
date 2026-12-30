import React from 'react';
import { StyleSheet, View } from 'react-native';
import { AppLogosu } from '../appLogosu/AppLogosu';
import { Yazi } from '../yazi/Yazi';
import { bosluk, useRenkler } from '../tema';

type Ozellikler = {
  metin?: string;
};

/** Logo ve kısa metin için yatay altbilgi düzeni. */
export function Altbilgi({ metin = '' }: Ozellikler) {
  const renkler = useRenkler();

  return (
    <View style={stiller.altbilgi}>
      <AppLogosu tur="yatay" />
      <Yazi renk={renkler.ikincilYazi} tur="altbilgi">
        {metin}
      </Yazi>
    </View>
  );
}

const stiller = StyleSheet.create({
  altbilgi: {
    alignItems: 'center',
    flexDirection: 'row',
    gap: bosluk.ortaKucuk,
    justifyContent: 'center',
  },
});
