import React from 'react';
import { Pressable, StyleSheet, View } from 'react-native';
import { Yazi } from '../yazi/Yazi';
import { bosluk, dokunmaAlani, useRenkler } from '../tema';
import { GirisCercevesi } from './GirisCercevesi';
import { TakvimSimgesi } from './TakvimSimgesi';

type Ozellikler = {
  /** Seçiciyi açar. */
  basinca?: () => void;
  deger?: Date;
  durum?: 'etkin' | 'devreDisi';
  etiket?: string;
  yardimMetni?: string;
  yerTutucu?: string;
  zorunlu?: boolean;
};

const bicimleyici = new Intl.DateTimeFormat('tr-TR', {
  day: 'numeric',
  hour: '2-digit',
  minute: '2-digit',
  month: 'long',
  year: 'numeric',
});

/** Dokununca seçici açan, seçilen tarihi ve saati gösteren giriş alanı. */
export function TarihSaatGirisi({
  basinca,
  deger,
  durum = 'etkin',
  etiket = '',
  yardimMetni,
  yerTutucu = '',
  zorunlu = false,
}: Ozellikler) {
  const renkler = useRenkler();
  const devreDisi = durum === 'devreDisi' || !basinca;
  const metin = deger ? bicimleyici.format(deger) : yerTutucu;
  const metinRengi = deger ? renkler.yazi : renkler.yerTutucu;

  return (
    <GirisCercevesi
      devreDisi={devreDisi}
      etiket={etiket}
      yardimMetni={yardimMetni}
      zorunlu={zorunlu}
    >
      <Pressable
        accessibilityLabel={zorunlu ? `${etiket}, zorunlu` : etiket}
        accessibilityRole="button"
        accessibilityState={{ disabled: devreDisi }}
        accessibilityValue={{ text: metin }}
        disabled={devreDisi}
        hitSlop={{ left: bosluk.orta, right: bosluk.orta }}
        onPress={basinca}
        style={stiller.dugme}
      >
        <TakvimSimgesi />
        <View style={stiller.metin}>
          <Yazi
            renk={devreDisi ? renkler.kapaliYazi : metinRengi}
            tur="girisMetni"
          >
            {metin}
          </Yazi>
        </View>
      </Pressable>
    </GirisCercevesi>
  );
}

const stiller = StyleSheet.create({
  dugme: {
    alignItems: 'center',
    flex: 1,
    flexDirection: 'row',
    gap: bosluk.ortaKucuk,
    minHeight: dokunmaAlani,
  },
  metin: { flex: 1 },
});
