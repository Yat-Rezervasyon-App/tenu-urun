import React from 'react';
import { StyleSheet, View } from 'react-native';
import { useRenkler } from '../tema';

type Ozellikler = {
  simge?: 'Icon/search';
};

/** Sonuç kartındaki arama simgesini çizer. */
export function AramaSimgesi({ simge = 'Icon/search' }: Ozellikler) {
  const renkler = useRenkler();

  return (
    <View
      accessible
      accessibilityLabel={simge === 'Icon/search' ? 'Arama' : undefined}
      accessibilityRole="image"
      style={stiller.simge}
    >
      <View style={[stiller.merce, { borderColor: renkler.bilgi }]} />
      <View style={[stiller.sap, { backgroundColor: renkler.bilgi }]} />
    </View>
  );
}

const stiller = StyleSheet.create({
  merce: {
    borderRadius: 12,
    borderWidth: 2,
    height: 20,
    width: 20,
  },
  sap: {
    borderRadius: 1,
    height: 9,
    position: 'absolute',
    right: 7,
    top: 20,
    transform: [{ rotate: '45deg' }],
    width: 2,
  },
  simge: {
    alignItems: 'center',
    height: 32,
    justifyContent: 'center',
    width: 32,
  },
});
