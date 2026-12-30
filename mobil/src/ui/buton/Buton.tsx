import React, { useRef } from 'react';
import {
  ActivityIndicator,
  Animated,
  Easing,
  Pressable,
  StyleSheet,
  View,
} from 'react-native';
import { Yazi } from '../yazi/Yazi';
import { bosluk, dokunmaAlani, useRenkler, yaricap } from '../tema';

type Ozellikler = {
  onPress?: () => void;
  variant?: 'primary';
  size?: 'lg';
  state?: 'default' | 'disabled';
  label?: string;
  loading?: boolean;
  iconLeft?: React.ReactNode;
  iconRight?: React.ReactNode;
  showIconLeft?: boolean;
  showIconRight?: boolean;
};

/** Birincil eylemler için ortak, erişilebilir buton. */
export function Buton({
  onPress,
  variant = 'primary',
  size = 'lg',
  state = 'default',
  label = '',
  loading = false,
  iconLeft,
  iconRight,
  showIconLeft = false,
  showIconRight = false,
}: Ozellikler) {
  const renkler = useRenkler();
  const olcek = useRef(new Animated.Value(1)).current;
  const devreDisi = state === 'disabled' || loading || !onPress;
  const yaziRengi =
    state === 'disabled' ? renkler.kapaliYazi : renkler.butonYazi;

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
        accessibilityLabel={label}
        accessibilityRole="button"
        accessibilityState={{ busy: loading, disabled: devreDisi }}
        disabled={devreDisi}
        onPress={onPress}
        onPressIn={() => olcegiAyarla(0.98)}
        onPressOut={() => olcegiAyarla(1)}
        style={[
          stiller.dugme,
          stiller[size],
          stiller[variant],
          {
            backgroundColor:
              state === 'disabled' ? renkler.kapaliZemin : renkler.butonZemin,
          },
        ]}
      >
        {showIconLeft ? <View style={stiller.simge}>{iconLeft}</View> : null}
        {loading ? <ActivityIndicator color={yaziRengi} size="small" /> : null}
        <Yazi renk={yaziRengi} tur="butonMetni">
          {label}
        </Yazi>
        {showIconRight ? <View style={stiller.simge}>{iconRight}</View> : null}
      </Pressable>
    </Animated.View>
  );
}

const stiller = StyleSheet.create({
  lg: { height: 52 },
  dugme: {
    alignItems: 'center',
    borderRadius: yaricap.kontrol,
    flexDirection: 'row',
    gap: bosluk.kucuk,
    justifyContent: 'center',
    minHeight: dokunmaAlani,
    paddingHorizontal: bosluk.buyuk,
    width: 358,
  },
  primary: {},
  simge: { alignItems: 'center', justifyContent: 'center' },
});
