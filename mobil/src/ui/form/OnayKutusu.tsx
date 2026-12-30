import React from 'react';
import { Pressable, StyleSheet, View } from 'react-native';
import { bosluk, dokunmaAlani, useRenkler, yaricap } from '../tema';
import { Yazi } from '../yazi/Yazi';
type Ozellikler = {
  secili?: boolean;
  etiket?: string;
  degistiginde?: (secili: boolean) => void;
  durum?: 'etkin' | 'devreDisi';
};

/** İsteğe bağlı metinle birlikte seçilebilir kutu gösterir. */
export function OnayKutusu({
  secili = false,
  etiket = '',
  degistiginde,
  durum = 'etkin',
}: Ozellikler) {
  const renkler = useRenkler();
  const devreDisi = durum === 'devreDisi' || !degistiginde;

  return (
    <Pressable
      accessibilityLabel={etiket || 'Onay kutusu'}
      accessibilityRole="checkbox"
      accessibilityState={{ checked: secili, disabled: devreDisi }}
      disabled={devreDisi}
      onPress={() => degistiginde?.(!secili)}
      style={stiller.satir}
    >
      <View
        style={[
          stiller.kutu,
          {
            backgroundColor: secili ? renkler.butonZemin : renkler.yuzey,
            borderColor: devreDisi ? renkler.kapaliYazi : renkler.kenar,
          },
        ]}
      >
        {secili ? (
          <View accessibilityElementsHidden style={stiller.tik}>
            <View
              style={[
                stiller.tikKolu,
                stiller.kisaKol,
                { backgroundColor: renkler.ters },
              ]}
            />
            <View
              style={[
                stiller.tikKolu,
                stiller.uzunKol,
                { backgroundColor: renkler.ters },
              ]}
            />
          </View>
        ) : null}
      </View>
      {etiket ? (
        <Yazi renk={renkler.ikincilYazi} tur="onayEtiketi">
          {etiket}
        </Yazi>
      ) : null}
    </Pressable>
  );
}

const stiller = StyleSheet.create({
  kutu: {
    alignItems: 'center',
    borderRadius: yaricap.xs,
    borderWidth: 1.5,
    height: 24,
    justifyContent: 'center',
    width: 24,
  },
  satir: {
    alignItems: 'center',
    flexDirection: 'row',
    gap: bosluk.ara,
    height: 44,
    minHeight: dokunmaAlani,
    width: 123,
  },
  tik: {
    height: 20,
    position: 'relative',
    width: 20,
  },
  tikKolu: {
    borderRadius: 1,
    height: 1.17,
    position: 'absolute',
  },
  kisaKol: {
    left: 3.5,
    top: 10.5,
    transform: [{ rotate: '45deg' }],
    width: 6,
  },
  uzunKol: {
    left: 7.3,
    top: 9.1,
    transform: [{ rotate: '-45deg' }],
    width: 10,
  },
});
