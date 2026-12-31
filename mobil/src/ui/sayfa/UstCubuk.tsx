import React from 'react';
import { Pressable, StyleSheet, View } from 'react-native';
import { Yazi } from '../yazi/Yazi';
import { bosluk, dokunmaAlani, useRenkler } from '../tema';

type Ozellikler = {
  baslik?: string;
  geri?: () => void;
  simge?: React.ReactNode;
  tur?: 'standart';
};

/** Sayfanın üstündeki geri düğmesi, başlık ve simge. */
export function UstCubuk({
  baslik,
  geri,
  simge,
  tur = 'standart',
}: Ozellikler) {
  const renkler = useRenkler();

  return (
    <View style={[stiller[tur], { borderBottomColor: renkler.kenar }]}>
      <View style={stiller.kenar}>
        {geri ? (
          <Pressable
            accessibilityLabel="Geri"
            accessibilityRole="button"
            onPress={geri}
            style={({ pressed }) => [
              stiller.geriDugmesi,
              pressed ? stiller.basili : null,
            ]}
          >
            <Yazi tur="baslik">‹</Yazi>
          </Pressable>
        ) : null}
      </View>
      <View style={stiller.orta}>
        {baslik ? (
          <View accessible accessibilityRole="header">
            <Yazi tur="sayfaBasligi">{baslik}</Yazi>
          </View>
        ) : null}
      </View>
      <View style={stiller.kenar}>{simge}</View>
    </View>
  );
}

// İki kenar da yer kapladığı için düğme veya simge olmasa da başlık ortada kalır.
const stiller = StyleSheet.create({
  basili: { opacity: 0.5 },
  standart: {
    alignItems: 'center',
    borderBottomWidth: 1,
    flexDirection: 'row',
    gap: bosluk.kucuk,
    height: 45,
    marginBottom: bosluk.orta,
    marginHorizontal: -bosluk.orta,
    paddingHorizontal: bosluk.orta,
  },
  kenar: {
    alignItems: 'center',
    justifyContent: 'center',
    minWidth: dokunmaAlani,
  },
  geriDugmesi: {
    alignItems: 'center',
    justifyContent: 'center',
    minHeight: dokunmaAlani,
    minWidth: dokunmaAlani,
  },
  orta: { alignItems: 'center', flex: 1 },
});
