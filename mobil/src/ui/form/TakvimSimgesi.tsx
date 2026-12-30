import React from 'react';
import { StyleSheet, View } from 'react-native';
import { useRenkler } from '../tema';

/** Takvim işareti. Simge kitaplığı seçilene kadar elle çizilir. */
export function TakvimSimgesi() {
  const renkler = useRenkler();
  const dolgu = { backgroundColor: renkler.yerTutucu };

  return (
    <View style={stiller.simge}>
      <View style={[stiller.sayfa, { borderColor: renkler.yerTutucu }]}>
        <View style={[stiller.cizgi, dolgu]} />
      </View>
      <View style={[stiller.halka, stiller.solHalka, dolgu]} />
      <View style={[stiller.halka, stiller.sagHalka, dolgu]} />
    </View>
  );
}

const stiller = StyleSheet.create({
  cizgi: { height: 1.5, marginTop: 4 },
  halka: { height: 5, position: 'absolute', top: 1, width: 1.5 },
  sagHalka: { right: 6 },
  sayfa: {
    borderRadius: 3,
    borderWidth: 1.5,
    height: 15,
    marginHorizontal: 2,
    marginTop: 3,
  },
  simge: { height: 20, width: 20 },
  solHalka: { left: 6 },
});
