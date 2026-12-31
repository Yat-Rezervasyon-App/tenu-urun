import React from 'react';
import { StatusBar } from 'react-native';
import { SafeAreaProvider } from 'react-native-safe-area-context';
import { Gezinme } from './src/gezinme/Gezinme';

export default function App() {
  return (
    <SafeAreaProvider>
      <StatusBar barStyle="default" />
      <Gezinme />
    </SafeAreaProvider>
  );
}
