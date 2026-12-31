import React from 'react';
import { Altbilgi } from '../../ui/altbilgi/Altbilgi';
import { AppLogosu } from '../../ui/appLogosu/AppLogosu';
import { Bolum } from '../../ui/bolum/Bolum';
import { Kapsayici } from '../../ui/kapsayici/Kapsayici';
import { Sayfa } from '../../ui/sayfa/Sayfa';
import { Yukleniyor } from '../../ui/yukleniyor/Yukleniyor';

/** Uygulama açılırken görünen ekran. */
export function BaslangicEkrani() {
  return (
    <Sayfa>
      <Kapsayici ortala>
        <Bolum
          ortala
          simge={<AppLogosu />}
          aciklama="Toplantı ve kurumsal hafıza"
        >
          <Yukleniyor />
        </Bolum>
      </Kapsayici>
      <Altbilgi metin="Toplantı ve kurumsal hafıza" />
    </Sayfa>
  );
}
