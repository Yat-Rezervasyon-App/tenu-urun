import React from 'react';
import { StyleSheet, View } from 'react-native';
import { Yazi } from '../yazi/Yazi';
import { bosluk, useRenkler } from '../tema';

type Ozellikler = {
  aciklama?: string;
  baslik?: string;
  children?: React.ReactNode;
  ortala?: boolean;
  simge?: React.ReactNode;
};

/** Bir simge, başlık, açıklama ve içerik için ortak bölüm görünümü. */
export function Bolum({
  aciklama,
  baslik,
  children,
  ortala = false,
  simge,
}: Ozellikler) {
  const renkler = useRenkler();

  return (
    <View style={[stiller.bolum, ortala ? stiller.ortali : null]}>
      {simge}
      {baslik ? <Yazi tur="bolumBasligi">{baslik}</Yazi> : null}
      {aciklama ? (
        <Yazi renk={renkler.ikincilYazi} tur="bolumAciklamasi">
          {aciklama}
        </Yazi>
      ) : null}
      {children}
    </View>
  );
}

const stiller = StyleSheet.create({
  bolum: { gap: bosluk.kucuk },
  ortali: { alignItems: 'center' },
});
