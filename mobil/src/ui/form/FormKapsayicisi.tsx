import React from 'react';
import { StyleSheet, View } from 'react-native';
import { bosluk } from '../tema';

type Ozellikler = {
  children?: React.ReactNode;
};

/** Form alanlarını dikey dizer ve aralarında ortak boşluk bırakır. */
export function FormKapsayicisi({ children }: Ozellikler) {
  return <View style={stiller.form}>{children}</View>;
}

const stiller = StyleSheet.create({
  form: {
    alignSelf: 'stretch',
    gap: bosluk.ara,
  },
});
