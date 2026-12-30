import React, { useState } from 'react';
import { Pressable, StyleSheet, TextInput, View } from 'react-native';
import { Yazi } from '../yazi/Yazi';
import { dokunmaAlani, tipografi, useRenkler } from '../tema';
import { GirisCercevesi } from './GirisCercevesi';

type Ozellikler = {
  deger?: string;
  degistiginde?: (deger: string) => void;
  durum?: 'etkin' | 'devreDisi' | 'hata';
  etiket?: string;
  hataMetni?: string;
  yardimGoster?: boolean;
  yardimMetni?: string;
  yerTutucu?: string;
  solSimge?: 'kilit' | 'posta';
  solSimgeGoster?: boolean;
  sagSimge?: 'goz';
  sagSimgeGoster?: boolean;
  sifreMi?: boolean;
  zorunlu?: boolean;
};

/** Etiket, metin alanı ve isteğe bağlı simgeler içeren ortak giriş alanı. */
export function YaziGirisi({
  deger,
  degistiginde,
  durum = 'etkin',
  etiket = '',
  hataMetni,
  yardimGoster = false,
  yardimMetni,
  yerTutucu,
  sagSimge,
  solSimge,
  solSimgeGoster = false,
  sagSimgeGoster = false,
  sifreMi = false,
  zorunlu = false,
}: Ozellikler) {
  const renkler = useRenkler();
  const devreDisi = durum === 'devreDisi';
  const hataMi = durum === 'hata' || Boolean(hataMetni);
  const [sifreGorunur, setSifreGorunur] = useState(false);

  return (
    <GirisCercevesi
      bosMu={!deger?.trim()}
      devreDisi={devreDisi}
      etiket={etiket}
      hataMi={hataMi}
      hataMetni={hataMetni}
      yardimMetni={yardimGoster ? yardimMetni : undefined}
      zorunlu={zorunlu}
    >
      {solSimgeGoster && solSimge === 'posta' ? (
        <View accessibilityElementsHidden style={stiller.simge}>
          <Yazi tur="govde">✉</Yazi>
        </View>
      ) : null}
      {solSimgeGoster && solSimge === 'kilit' ? (
        <View accessibilityElementsHidden style={stiller.simge}>
          <Yazi tur="govde">🔒</Yazi>
        </View>
      ) : null}
      <TextInput
        accessibilityLabel={etiket}
        editable={!devreDisi}
        onChangeText={degistiginde}
        placeholder={yerTutucu}
        placeholderTextColor={renkler.yerTutucu}
        secureTextEntry={sifreMi && !sifreGorunur}
        style={[
          stiller.metinAlani,
          { color: devreDisi ? renkler.kapaliYazi : renkler.yazi },
        ]}
        value={deger}
      />
      {sagSimgeGoster && sagSimge === 'goz' ? (
        <Pressable
          accessibilityLabel={sifreGorunur ? 'Şifreyi gizle' : 'Şifreyi göster'}
          accessibilityRole="button"
          disabled={devreDisi}
          onPress={() => setSifreGorunur(!sifreGorunur)}
          style={stiller.simgeDugmesi}
        >
          <Yazi tur="govde">◉</Yazi>
        </Pressable>
      ) : null}
    </GirisCercevesi>
  );
}

const stiller = StyleSheet.create({
  metinAlani: {
    flex: 1,
    fontSize: tipografi.girisMetni.boyut,
    fontWeight: '400',
    letterSpacing: tipografi.girisMetni.harfAraligi,
    lineHeight: tipografi.girisMetni.satirYuksekligi,
    minHeight: dokunmaAlani,
    padding: 0,
  },
  simge: { alignItems: 'center', justifyContent: 'center' },
  simgeDugmesi: {
    alignItems: 'center',
    justifyContent: 'center',
    minHeight: dokunmaAlani,
    minWidth: dokunmaAlani,
  },
});
