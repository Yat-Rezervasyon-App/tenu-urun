import React from 'react';
import { StatusBar } from 'react-native';
import { SafeAreaProvider } from 'react-native-safe-area-context';
import { BaslangicEkrani } from './src/ekranlar/baslangic/BaslangicEkrani';

export default function App() {
  return (
    <SafeAreaProvider>
      <StatusBar barStyle="default" />
      <BaslangicEkrani />
    </SafeAreaProvider>
  );
}
