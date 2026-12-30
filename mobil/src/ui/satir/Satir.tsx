import React from 'react';
import { StyleSheet, View } from 'react-native';
import { Yazi } from '../yazi/Yazi';
import { useRenkler } from '../tema';

type Ozellikler = {
  children?: React.ReactNode;
  dagilim?: 'ortala' | 'ikiUcaYasla';
  ilkEtiket?: string;
  ikinciEtiket?: string;
};

/** İçeriği yatay satırda ortalar veya iki uca yaslayarak dizer. */
export function Satir({
  children,
  dagilim = 'ikiUcaYasla',
  ilkEtiket,
  ikinciEtiket,
}: Ozellikler) {
  const renkler = useRenkler();

  return (
    <View
      style={[
        stiller.satir,
        dagilim === 'ortala' ? stiller.ortali : stiller.ikiUca,
      ]}
    >
      {children}
      {ilkEtiket ? (
        <Yazi renk={renkler.ikincilYazi} tur="onayEtiketi">
          {ilkEtiket}
        </Yazi>
      ) : null}
      {ikinciEtiket ? (
        <Yazi renk={renkler.metinMarka} tur="metinDugmesi">
          {ikinciEtiket}
        </Yazi>
      ) : null}
    </View>
  );
}

const stiller = StyleSheet.create({
  ikiUca: { justifyContent: 'space-between' },
  ortali: { justifyContent: 'center' },
  satir: {
    alignItems: 'center',
    flexDirection: 'row',
    height: 44,
    maxWidth: '100%',
    opacity: 1,
    width: 358,
  },
});
