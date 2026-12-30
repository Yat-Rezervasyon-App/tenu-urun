import React from 'react';
import {
  Image,
  Keyboard,
  Pressable,
  ScrollView,
  StyleSheet,
  View,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { UstCubuk } from './UstCubuk';
import { Yazi } from '../yazi/Yazi';
import { bosluk, useRenkler, yaricap } from '../tema';

type Ozellikler = {
  children?: React.ReactNode;
  baslik?: string;
  simge?: React.ReactNode;
  kaydirilabilir?: boolean;
  ustCubuk?: {
    baslik?: string;
    geri?: () => void;
    simge?: React.ReactNode;
    tur?: 'standart';
  };
};

/** Her ekranın en dış kabı: zemin rengi, güvenli alan ve isteğe bağlı üst çubuk. */
export function Sayfa({
  children,
  baslik,
  simge,
  kaydirilabilir = false,
  ustCubuk,
}: Ozellikler) {
  const renkler = useRenkler();
  const baslikSimgesi =
    typeof simge === 'string' ? (
      <Image
        accessibilityElementsHidden
        source={{ uri: simge }}
        style={stiller.baslikSimgesi}
      />
    ) : (
      simge
    );

  return (
    <SafeAreaView style={[stiller.govde, { backgroundColor: renkler.zemin }]}>
      <Pressable
        accessible={false}
        onPress={Keyboard.dismiss}
        style={stiller.govdeAlani}
      >
        {baslik || simge ? (
          <View accessibilityRole="header" style={stiller.uygulamaBasligi}>
            {baslikSimgesi}
            {baslik ? <Yazi tur="uygulamaAdi">{baslik}</Yazi> : null}
          </View>
        ) : null}
        {ustCubuk ? <UstCubuk {...ustCubuk} /> : null}
        {kaydirilabilir ? (
          <ScrollView
            contentContainerStyle={stiller.kaydirmaIcerigi}
            keyboardShouldPersistTaps="handled"
            style={stiller.kaydirma}
          >
            {children}
          </ScrollView>
        ) : (
          children
        )}
      </Pressable>
    </SafeAreaView>
  );
}

const stiller = StyleSheet.create({
  uygulamaBasligi: {
    alignItems: 'center',
    flexDirection: 'row',
    gap: bosluk.kucuk,
    marginBottom: bosluk.orta,
  },
  baslikSimgesi: { borderRadius: yaricap.kontrol, height: 36, width: 36 },
  govde: { flex: 1, padding: bosluk.orta },
  govdeAlani: { flex: 1 },
  kaydirma: { flex: 1 },
  kaydirmaIcerigi: { flexGrow: 1 },
});
