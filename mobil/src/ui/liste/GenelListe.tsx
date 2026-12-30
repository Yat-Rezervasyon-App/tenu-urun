import React from 'react';
import { StyleSheet, View } from 'react-native';
import { bosluk } from '../tema';

type Ozellikler = {
  children?: React.ReactNode;
};

/** Liste öğelerini belirlenen ölçü ve aralıklarla dizer. */
export function GenelListe({ children }: Ozellikler) {
  return <View style={stiller.liste}>{children}</View>;
}

const stiller = StyleSheet.create({
  liste: {
    gap: bosluk.ara,
    height: 620,
    paddingHorizontal: bosluk.orta,
    width: 390,
  },
});
