import React, { useEffect, useRef } from 'react';
import { Animated, Easing, StyleSheet } from 'react-native';
import { useRenkler } from '../tema';

/** Süresi belirsiz sayfa yüklemeleri için dönen gösterge. */
export function Yukleniyor() {
  const renkler = useRenkler();
  const donus = useRef(new Animated.Value(0)).current;

  useEffect(() => {
    const dongu = Animated.loop(
      Animated.timing(donus, {
        toValue: 1,
        duration: 800,
        easing: Easing.linear,
        useNativeDriver: true,
      }),
    );

    dongu.start();
    return () => dongu.stop();
  }, [donus]);

  const aci = donus.interpolate({
    inputRange: [0, 1],
    outputRange: ['0deg', '360deg'],
  });

  return (
    <Animated.View
      accessible
      accessibilityLabel="Yükleniyor"
      accessibilityRole="progressbar"
      style={[
        stiller.halka,
        {
          borderColor: renkler.marka,
          borderTopColor: renkler.zemin,
          transform: [{ rotate: aci }],
        },
      ]}
    />
  );
}

const stiller = StyleSheet.create({
  halka: {
    borderRadius: 12,
    borderWidth: 3,
    height: 24,
    width: 24,
  },
});
