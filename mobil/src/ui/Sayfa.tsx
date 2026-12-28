import React from 'react';
import { StyleSheet } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { bosluk, useRenkler } from './tema';

type Ozellikler = {
  children: React.ReactNode;
};

/** Her ekranın en dış kabı: zemin rengi ve güvenli alan. */
export function Sayfa({ children }: Ozellikler) {
  const renkler = useRenkler();

  return (
    <SafeAreaView style={[stiller.govde, { backgroundColor: renkler.zemin }]}>
      {children}
    </SafeAreaView>
  );
}

const stiller = StyleSheet.create({
  govde: { flex: 1, padding: bosluk.orta },
});
