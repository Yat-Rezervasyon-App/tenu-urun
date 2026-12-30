import React from 'react';
import { Modal, Pressable, StyleSheet, View } from 'react-native';
import { BilgiSimgesi } from '../bilgiKutusu/BilgiSimgesi';
import { Yazi } from '../yazi/Yazi';
import { bosluk, useRenkler, yaricap } from '../tema';

type Tur = 'bilgi' | 'uyari' | 'yikici' | 'karar';

type Ozellikler = {
  goster?: boolean;
  baslik?: string;
  mesaj?: string;
  tur?: Tur;
  simgeGoster?: boolean;
  vazgecMetni?: string;
  eylemMetni?: string;
  vazgec?: () => void;
  eylemiOnayla?: () => void;
};

/** Farklı türlerde başlık, açıklama ve eylemler gösteren ortak iletişim kutusu. */
export function IletisimKutusu({
  goster = false,
  baslik,
  mesaj,
  tur = 'bilgi',
  simgeGoster = false,
  vazgecMetni = 'Vazgeç',
  eylemMetni,
  vazgec,
  eylemiOnayla,
}: Ozellikler) {
  const renkler = useRenkler();
  const simgeTuru = tur === 'yikici' ? 'tehlike' : tur;
  const eylemRengi = tur === 'yikici' ? renkler.tehlike : renkler.marka;
  const eylemMetinRengi = tur === 'yikici' ? renkler.ters : renkler.markaYazi;

  return (
    <Modal
      animationType="fade"
      onRequestClose={vazgec}
      transparent
      visible={goster}
    >
      <View style={[stiller.katman, { backgroundColor: renkler.karartma }]}>
        <View
          accessibilityViewIsModal
          style={[stiller.kutu, { backgroundColor: renkler.zemin }]}
        >
          {simgeGoster ? <BilgiSimgesi buyuk tur={simgeTuru} /> : null}
          <View style={stiller.metinler}>
            <Yazi ortala tur="iletisimBasligi">
              {baslik}
            </Yazi>
            <Yazi renk={renkler.ikincilYazi} ortala tur="iletisimMesaji">
              {mesaj}
            </Yazi>
          </View>
          <View style={stiller.eylemler}>
            <Pressable
              accessibilityRole="button"
              accessibilityState={{ disabled: !vazgec }}
              disabled={!vazgec}
              onPress={vazgec}
              style={[stiller.ikincilEylem, { borderColor: renkler.kenar }]}
            >
              <Yazi tur="kutuBasligi">{vazgecMetni}</Yazi>
            </Pressable>
            <Pressable
              accessibilityRole="button"
              accessibilityState={{ disabled: !eylemiOnayla }}
              disabled={!eylemiOnayla}
              onPress={eylemiOnayla}
              style={[stiller.anaEylem, { backgroundColor: eylemRengi }]}
            >
              <Yazi renk={eylemMetinRengi} tur="kutuBasligi">
                {eylemMetni}
              </Yazi>
            </Pressable>
          </View>
        </View>
      </View>
    </Modal>
  );
}

const stiller = StyleSheet.create({
  anaEylem: {
    alignItems: 'center',
    borderRadius: yaricap.kontrol,
    flex: 1,
    justifyContent: 'center',
    minHeight: 44,
    paddingHorizontal: bosluk.orta,
  },
  eylemler: {
    flexDirection: 'row',
    gap: bosluk.kucuk,
    width: '100%',
  },
  ikincilEylem: {
    alignItems: 'center',
    borderRadius: yaricap.kontrol,
    borderWidth: 1,
    flex: 1,
    justifyContent: 'center',
    minHeight: 44,
    paddingHorizontal: bosluk.orta,
  },
  katman: {
    alignItems: 'center',
    flex: 1,
    justifyContent: 'center',
    padding: bosluk.orta,
  },
  kutu: {
    alignItems: 'center',
    borderRadius: yaricap.modal,
    gap: bosluk.ortaBuyuk,
    maxWidth: '100%',
    minHeight: 272,
    paddingBottom: bosluk.orta,
    paddingHorizontal: bosluk.ortaBuyuk,
    paddingTop: bosluk.buyuk,
    width: 310,
  },
  metinler: {
    alignItems: 'center',
    gap: bosluk.cokKucuk,
    height: 88,
    maxWidth: '100%',
    width: 270,
  },
});
