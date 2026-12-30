import React from 'react';
import { Pressable, StyleSheet, View } from 'react-native';
import { Yazi } from '../yazi/Yazi';
import { bosluk, dokunmaAlani, useRenkler, yaricap } from '../tema';

type OynatmaOzellikleri = {
  variant?: 'primary';
  size?: 'md';
  state?: 'default' | 'disabled';
  icon?: 'Icon/play' | 'Icon/pause';
};

type HizOzellikleri = {
  variant?: 'soft';
  tone?: 'neutral';
  label?: string;
  showDot?: boolean;
};

type Ozellikler = {
  state?: 'paused' | 'playing';
  time?: string;
  duration?: string;
  play?: OynatmaOzellikleri;
  speed?: HizOzellikleri;
  onPlayPause?: () => void;
  onSpeedPress?: () => void;
};

/** Ses kaydının oynatma durumunu, süresini ve hızını gösterir. */
export function SesOynatici({
  state = 'paused',
  time = '00:00',
  duration = '00:00',
  play: verilenOynatma = {},
  speed: verilenHiz = {},
  onPlayPause,
  onSpeedPress,
}: Ozellikler) {
  const renkler = useRenkler();
  const play = {
    icon: verilenOynatma.icon ?? 'Icon/play',
    state: verilenOynatma.state ?? 'default',
  };
  const speed = {
    label: verilenHiz.label ?? '1×',
    showDot: verilenHiz.showDot ?? false,
  };
  const devreDisi = play.state === 'disabled' || !onPlayPause;
  const ilerlemeYuzdesi = ilerlemeHesapla(time, duration);

  return (
    <View
      style={[
        stiller.oynatici,
        {
          backgroundColor: renkler.oynaticiZemin,
          borderColor: renkler.oynaticiKenari,
          boxShadow: [
            {
              offsetX: 0,
              offsetY: 1,
              blurRadius: 3,
              spreadDistance: 0,
              color: renkler.golge,
            },
            {
              offsetX: 0,
              offsetY: 1,
              blurRadius: 2,
              spreadDistance: -1,
              color: renkler.golge,
            },
          ],
        },
      ]}
    >
      <Pressable
        accessibilityLabel={state === 'paused' ? 'Oynat' : 'Duraklat'}
        accessibilityRole="button"
        accessibilityState={{ disabled: devreDisi }}
        disabled={devreDisi}
        onPress={onPlayPause}
        style={[
          stiller.oynatDugmesi,
          devreDisi ? stiller.devreDisi : null,
          { backgroundColor: renkler.marka },
        ]}
      >
        {play.icon === 'Icon/play' ? (
          <View
            style={[
              stiller.oynatSimgesi,
              { borderLeftColor: renkler.markaYazi },
            ]}
          />
        ) : (
          <View style={stiller.duraklatSimgesi}>
            <View
              style={[
                stiller.duraklatCizgisi,
                { backgroundColor: renkler.markaYazi },
              ]}
            />
            <View
              style={[
                stiller.duraklatCizgisi,
                { backgroundColor: renkler.markaYazi },
              ]}
            />
          </View>
        )}
      </Pressable>
      <View style={stiller.sureler}>
        <Yazi renk={renkler.oynaticiYazi} tur="altbilgi">
          {time}
        </Yazi>
        <View
          accessibilityLabel={`${time} / ${duration}`}
          accessibilityRole="progressbar"
          accessibilityValue={{ max: 100, min: 0, now: ilerlemeYuzdesi }}
          style={[stiller.iz, { backgroundColor: renkler.oynaticiKenari }]}
        >
          <View
            style={[
              stiller.ilerleme,
              {
                backgroundColor: renkler.marka,
                width: `${ilerlemeYuzdesi}%`,
              },
            ]}
          />
        </View>
        <Yazi renk={renkler.oynaticiYazi} tur="altbilgi">
          {duration}
        </Yazi>
      </View>
      <Pressable
        accessibilityLabel={`Oynatma hızı ${speed.label}`}
        accessibilityRole="button"
        accessibilityState={{ disabled: !onSpeedPress }}
        disabled={!onSpeedPress}
        onPress={onSpeedPress}
        style={[stiller.hiz, { backgroundColor: renkler.oynaticiKenari }]}
      >
        {speed.showDot ? (
          <View style={[stiller.nokta, { backgroundColor: renkler.marka }]} />
        ) : null}
        <Yazi renk={renkler.oynaticiYazi} tur="altbilgi">
          {speed.label}
        </Yazi>
      </Pressable>
    </View>
  );
}

function ilerlemeHesapla(time: string, duration: string) {
  function saniyeyeCevir(sure: string) {
    const dakika = Number(sure.slice(0, 2));
    const saniye = Number(sure.slice(3, 5));
    return dakika * 60 + saniye;
  }

  const toplam = saniyeyeCevir(duration);
  if (toplam <= 0) {
    return 0;
  }

  return Math.max(
    0,
    Math.min(100, Math.round((saniyeyeCevir(time) / toplam) * 100)),
  );
}

const stiller = StyleSheet.create({
  devreDisi: { opacity: 0.7 },
  hiz: {
    alignItems: 'center',
    borderRadius: yaricap.kontrol,
    flexDirection: 'row',
    gap: bosluk.enKucuk,
    justifyContent: 'center',
    minHeight: dokunmaAlani,
    minWidth: dokunmaAlani,
    paddingHorizontal: bosluk.kucuk,
  },
  ilerleme: { borderRadius: 2, height: 4 },
  iz: { borderRadius: 2, flex: 1, height: 4 },
  nokta: { borderRadius: 3, height: 6, width: 6 },
  duraklatCizgisi: { borderRadius: 1, height: 16, width: 4 },
  duraklatSimgesi: { flexDirection: 'row', gap: 4 },
  oynatSimgesi: {
    borderBottomColor: 'transparent',
    borderBottomWidth: 8,
    borderLeftWidth: 12,
    borderTopColor: 'transparent',
    borderTopWidth: 8,
    height: 0,
    marginLeft: 3,
    width: 0,
  },
  oynatDugmesi: {
    alignItems: 'center',
    borderRadius: yaricap.kontrol,
    height: dokunmaAlani,
    justifyContent: 'center',
    width: dokunmaAlani,
  },
  oynatici: {
    alignItems: 'center',
    alignSelf: 'center',
    borderRadius: yaricap.kart,
    borderWidth: 1,
    flexDirection: 'row',
    gap: bosluk.ara,
    height: 70,
    maxWidth: '100%',
    paddingHorizontal: bosluk.onDort,
    paddingVertical: bosluk.ara,
    width: 358,
  },
  sureler: {
    alignItems: 'center',
    flex: 1,
    flexDirection: 'row',
    gap: bosluk.kucuk,
  },
});
