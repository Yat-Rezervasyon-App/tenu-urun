import React from 'react';
import { Pressable, StyleSheet, View } from 'react-native';
import { Yazi } from '../yazi/Yazi';
import { bosluk, dokunmaAlani, useRenkler } from '../tema';

type Ozellikler = {
  secili?: boolean;
  etiket?: string;
  degistiginde?: () => void;
  durum?: 'etkin' | 'devreDisi';
};

/** İsteğe bağlı metinle birlikte tek seçenekli seçim düğmesi gösterir. */
export function SecimDugmesi({
  secili = false,
  etiket = '',
  degistiginde,
  durum = 'etkin',
}: Ozellikler) {
  const renkler = useRenkler();
  const devreDisi = durum === 'devreDisi' || !degistiginde;

  return (
    <Pressable
      accessibilityLabel={etiket || 'Seçim düğmesi'}
      accessibilityRole="radio"
      accessibilityState={{ checked: secili, disabled: devreDisi }}
      disabled={devreDisi}
      onPress={degistiginde}
      style={stiller.satir}
    >
      <View style={[stiller.disHalka, { borderColor: renkler.kenar }]}>
        {secili ? (
          <View style={[stiller.icHalka, { backgroundColor: renkler.marka }]} />
        ) : null}
      </View>
      {etiket ? <Yazi>{etiket}</Yazi> : null}
    </Pressable>
  );
}

const stiller = StyleSheet.create({
  disHalka: {
    alignItems: 'center',
    borderRadius: 10,
    borderWidth: 1.5,
    height: 20,
    justifyContent: 'center',
    width: 20,
  },
  icHalka: { borderRadius: 5, height: 10, width: 10 },
  satir: {
    alignItems: 'center',
    flexDirection: 'row',
    gap: bosluk.kucuk,
    minHeight: dokunmaAlani,
  },
});
