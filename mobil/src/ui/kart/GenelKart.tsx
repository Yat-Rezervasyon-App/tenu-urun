import React, { useRef } from 'react';
import { Animated, Easing, Pressable, StyleSheet, View } from 'react-native';
import { Yazi } from '../yazi/Yazi';
import { bosluk, dokunmaAlani, useRenkler, yaricap } from '../tema';

type Ozellikler = {
  state?: 'default' | 'selected';
  title?: string;
  meta?: string;
  decisions?: string;
  tasks?: string;
  risks?: string;
  showCounts?: boolean;
  variant?: 'soft';
  tone?: 'brand';
  label?: string;
  showDot?: boolean;
  onPress?: () => void;
};

/** Toplantı başlığını, özet sayımlarını ve durum etiketini gösteren kart. */
export function GenelKart({
  state = 'default',
  title = '',
  meta = '',
  decisions = '0',
  tasks = '0',
  risks = '0',
  showCounts = true,
  variant = 'soft',
  tone = 'brand',
  label = '',
  showDot = false,
  onPress,
}: Ozellikler) {
  const renkler = useRenkler();
  const olcek = useRef(new Animated.Value(1)).current;

  function olcegiAyarla(deger: number) {
    Animated.timing(olcek, {
      toValue: deger,
      duration: 300,
      easing: Easing.out(Easing.ease),
      useNativeDriver: true,
    }).start();
  }

  return (
    <Animated.View style={{ transform: [{ scale: olcek }] }}>
      <Pressable
        accessibilityLabel={title || 'Kart'}
        accessibilityRole="button"
        accessibilityState={{
          disabled: !onPress,
          selected: state === 'selected',
        }}
        disabled={!onPress}
        onPress={onPress}
        onPressIn={() => olcegiAyarla(0.98)}
        onPressOut={() => olcegiAyarla(1)}
        style={[
          stiller.kart,
          {
            backgroundColor: renkler.zemin,
            borderColor:
              state === 'selected' ? renkler.marka : renkler.kartKenari,
          },
        ]}
      >
        <View style={stiller.metinler}>
          {title ? <Yazi tur="kutuBasligi">{title}</Yazi> : null}
          {meta ? (
            <Yazi renk={renkler.ikincilYazi} tur="kutuMetni">
              {meta}
            </Yazi>
          ) : null}
        </View>
        <View style={stiller.altSatir}>
          {showCounts ? (
            <Yazi renk={renkler.ikincilYazi} tur="altbilgi">
              {decisions} karar · {tasks} görev · {risks} risk
            </Yazi>
          ) : null}
          <View
            style={[
              stiller.etiket,
              {
                backgroundColor:
                  variant === 'soft' && tone === 'brand'
                    ? renkler.bilgiZemin
                    : renkler.zemin,
              },
            ]}
          >
            {showDot ? (
              <View
                style={[stiller.nokta, { backgroundColor: renkler.bilgi }]}
              />
            ) : null}
            {label ? (
              <Yazi renk={renkler.bilgi} tur="altbilgi">
                {label}
              </Yazi>
            ) : null}
          </View>
        </View>
      </Pressable>
    </Animated.View>
  );
}

const stiller = StyleSheet.create({
  altSatir: {
    alignItems: 'center',
    flexDirection: 'row',
    gap: bosluk.kucuk,
    justifyContent: 'space-between',
  },
  etiket: {
    alignItems: 'center',
    borderRadius: yaricap.kontrol,
    flexDirection: 'row',
    gap: bosluk.cokKucuk,
    paddingHorizontal: bosluk.kucuk,
    paddingVertical: bosluk.enKucuk,
  },
  kart: {
    alignSelf: 'stretch',
    borderRadius: yaricap.kart,
    borderWidth: 1,
    gap: bosluk.kucuk,
    height: 124,
    justifyContent: 'center',
    maxWidth: '100%',
    minHeight: dokunmaAlani,
    paddingHorizontal: bosluk.orta,
    paddingVertical: bosluk.onDort,
    width: 358,
  },
  metinler: { gap: bosluk.kucuk },
  nokta: { borderRadius: 3, height: 6, width: 6 },
});
