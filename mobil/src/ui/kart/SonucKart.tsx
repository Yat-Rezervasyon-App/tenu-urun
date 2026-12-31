import React from 'react';
import { Pressable, StyleSheet, View } from 'react-native';
import { Yazi } from '../yazi/Yazi';
import { bosluk, dokunmaAlani, useRenkler, yaricap } from '../tema';
import { AramaSimgesi } from './AramaSimgesi';

type Ozellikler = {
  title?: string;
  description?: string;
  showAction?: boolean;
  icon?: 'Icon/search';
  actionLabel?: string;
  onAction?: () => void;
};

/** Arama veya filtre sonucunda eşleşme bulunamadığını gösteren kart. */
export function SonucKart({
  title = '',
  description = '',
  showAction = false,
  icon = 'Icon/search',
  actionLabel = 'Proje adıyla ara',
  onAction,
}: Ozellikler) {
  const renkler = useRenkler();

  return (
    <View style={[stiller.kart, { backgroundColor: renkler.zemin }]}>
      <AramaSimgesi simge={icon} />
      <View style={stiller.metinler}>
        <Yazi tur="kutuBasligi">{title}</Yazi>
        <Yazi renk={renkler.ikincilYazi} tur="kutuMetni">
          {description}
        </Yazi>
      </View>
      {showAction ? (
        <Pressable
          accessibilityLabel={actionLabel}
          accessibilityRole="button"
          accessibilityState={{ disabled: !onAction }}
          disabled={!onAction}
          onPress={onAction}
          style={[
            stiller.eylem,
            onAction ? null : stiller.devreDisi,
            { backgroundColor: renkler.marka },
          ]}
        >
          <Yazi renk={renkler.markaYazi} tur="kutuBasligi">
            {actionLabel}
          </Yazi>
        </Pressable>
      ) : null}
    </View>
  );
}

const stiller = StyleSheet.create({
  devreDisi: { opacity: 0.7 },
  eylem: {
    alignItems: 'center',
    borderRadius: yaricap.kontrol,
    justifyContent: 'center',
    minHeight: dokunmaAlani,
    paddingHorizontal: bosluk.orta,
  },
  kart: {
    alignItems: 'center',
    alignSelf: 'center',
    borderRadius: yaricap.kart,
    gap: bosluk.ortaBuyuk,
    justifyContent: 'center',
    maxWidth: '100%',
    minHeight: 339,
    width: 358,
    paddingHorizontal: bosluk.otuzIki,
    paddingVertical: bosluk.kirkSekiz,
  },
  metinler: { alignItems: 'center', gap: bosluk.kucuk },
});
