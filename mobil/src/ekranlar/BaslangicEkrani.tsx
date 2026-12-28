import React from 'react';
import { StyleSheet, Text, useColorScheme } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';

/** Uygulamanın açıldığını gösteren geçici ekran. İlk gerçek ekran gelince silinir. */
export function BaslangicEkrani() {
  const koyu = useColorScheme() === 'dark';

  return (
    <SafeAreaView style={[styles.govde, koyu && styles.govdeKoyu]}>
      <Text style={[styles.baslik, koyu && styles.yaziKoyu]}>TENU</Text>
      <Text style={[styles.aciklama, koyu && styles.yaziKoyu]}>
        Boş proje çalışıyor.
      </Text>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  govde: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#FFFFFF',
  },
  govdeKoyu: { backgroundColor: '#0B1220' },
  baslik: { fontSize: 32, fontWeight: '700', color: '#0B1220' },
  aciklama: { marginTop: 8, fontSize: 16, color: '#0B1220' },
  yaziKoyu: { color: '#FFFFFF' },
});
