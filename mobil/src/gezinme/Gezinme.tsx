import React from 'react';
import { DefaultTheme, NavigationContainer } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { BaslangicEkrani } from '../ekranlar/baslangic/BaslangicEkrani';
import { GirisEkrani } from '../ekranlar/giris/GirisEkrani';
import { useOturum } from '../oturum/useOturum';
import { useRenkler } from '../ui/tema';
import type { EkranListesi } from './turler';

const Yigin = createNativeStackNavigator<EkranListesi>();

/** Oturum denetlenirken açılış ekranını, oturum yoksa giriş ekranını gösterir. */
export function Gezinme() {
  const oturum = useOturum();
  const renkler = useRenkler();
  // Koyu temada ekran geçişinde beyaz zemin görünmesin.
  const tema = {
    ...DefaultTheme,
    colors: { ...DefaultTheme.colors, background: renkler.zemin },
  };

  // Başlığı ve geri düğmesini Sayfa çizdiği için kitaplığın başlığı kapalıdır.
  return (
    <NavigationContainer theme={tema}>
      <Yigin.Navigator screenOptions={{ headerShown: false }}>
        {oturum === 'DENETLENIYOR' ? (
          <Yigin.Screen name="Baslangic" component={BaslangicEkrani} />
        ) : (
          <Yigin.Screen name="Giris" component={GirisEkrani} />
        )}
      </Yigin.Navigator>
    </NavigationContainer>
  );
}
