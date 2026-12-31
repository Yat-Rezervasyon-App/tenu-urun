import React from 'react';
import { StyleSheet, View } from 'react-native';
import { bosluk } from '../tema';

type Ozellikler = {
  children?: React.ReactNode;
  ortala?: boolean;
};

/** Ekranda kalan alanı kaplar ve içindeki bölümleri dikey olarak dizer. */
export function Kapsayici({ children, ortala = false }: Ozellikler) {
  return (
    <View style={[stiller.kapsayici, ortala ? stiller.ortali : null]}>
      {children}
    </View>
  );
}

const stiller = StyleSheet.create({
  kapsayici: { flex: 1, gap: bosluk.bolumlerArasi },
  ortali: { alignItems: 'center', justifyContent: 'center' },
});
