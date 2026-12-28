import React from 'react';
import { StyleSheet, Text } from 'react-native';
import { useRenkler } from './tema';

type Ozellikler = {
  tur?: 'baslik' | 'govde';
  children: React.ReactNode;
};

/** Uygulamadaki bütün yazılar bu bileşenle gösterilir. */
export function Yazi({ tur = 'govde', children }: Ozellikler) {
  const renkler = useRenkler();

  return (
    <Text style={[stiller[tur], { color: renkler.yazi }]}>{children}</Text>
  );
}

const stiller = StyleSheet.create({
  baslik: { fontSize: 32, fontWeight: '700' },
  govde: { fontSize: 16 },
});
