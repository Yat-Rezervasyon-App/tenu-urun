import React from 'react';
import { Pressable, StyleSheet } from 'react-native';
import { Yazi } from '../yazi/Yazi';
import { dokunmaAlani, useRenkler } from '../tema';

type Ozellikler = {
  etiket?: string;
  basinca?: () => void;
};

/** Arka plansız, metin biçiminde eylem düğmesi. */
export function MetinDugmesi({ etiket = '', basinca }: Ozellikler) {
  const renkler = useRenkler();

  return (
    <Pressable
      accessibilityLabel={etiket}
      accessibilityRole="button"
      accessibilityState={{ disabled: !basinca }}
      disabled={!basinca}
      onPress={basinca}
      style={stiller.dugme}
    >
      <Yazi renk={renkler.metinMarka} tur="metinDugmesi">
        {etiket}
      </Yazi>
    </Pressable>
  );
}

const stiller = StyleSheet.create({
  dugme: {
    alignItems: 'center',
    justifyContent: 'center',
    minHeight: dokunmaAlani,
  },
});
