import React from 'react';
import { StyleSheet, View } from 'react-native';
import { BilgiSimgesi } from './BilgiSimgesi';
import { Yazi } from '../yazi/Yazi';
import { bosluk, useRenkler, yaricap } from '../tema';

type Ozellikler = {
  aciklama?: string;
  baslik?: string;
  tur?: 'bilgi' | 'tehlike' | 'uyari';
};

/** Kullanıcıya bir durumu simge, başlık ve açıklamayla bildiren kutu. */
export function BilgiKutusu({ aciklama, baslik, tur = 'bilgi' }: Ozellikler) {
  const renkler = useRenkler();
  const zeminler = {
    bilgi: renkler.bilgiZemin,
    tehlike: renkler.tehlikeZemin,
    uyari: renkler.uyariZemin,
  };
  const kenarlar = {
    bilgi: renkler.bilgiKenari,
    tehlike: renkler.tehlikeKenari,
    uyari: renkler.uyariKenari,
  };

  return (
    <View
      accessible
      accessibilityLiveRegion="polite"
      accessibilityRole={tur === 'bilgi' ? undefined : 'alert'}
      style={[
        stiller.kutu,
        { backgroundColor: zeminler[tur], borderColor: kenarlar[tur] },
      ]}
    >
      <BilgiSimgesi tur={tur} />
      <View style={stiller.yazilar}>
        {baslik ? <Yazi tur="bilgiKutusuBasligi">{baslik}</Yazi> : null}
        {aciklama ? (
          <Yazi renk={renkler.ikincilYazi} tur="bilgiKutusuAciklamasi">
            {aciklama}
          </Yazi>
        ) : null}
      </View>
    </View>
  );
}

const stiller = StyleSheet.create({
  kutu: {
    alignItems: 'flex-start',
    alignSelf: 'center',
    borderRadius: yaricap.kart,
    borderWidth: 1,
    flexDirection: 'row',
    gap: bosluk.ara,
    maxWidth: '100%',
    minHeight: 92,
    padding: bosluk.orta,
    width: 358,
  },
  yazilar: { flex: 1, gap: bosluk.enKucuk },
});
