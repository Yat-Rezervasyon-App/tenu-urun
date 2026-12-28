import React from 'react';
import { Sayfa } from '../../ui/Sayfa';
import { Yazi } from '../../ui/Yazi';

/** Uygulamanın açıldığını gösteren geçici ekran. İlk gerçek ekran gelince silinir. */
export function BaslangicEkrani() {
  return (
    <Sayfa>
      <Yazi tur="baslik">TENU</Yazi>
      <Yazi>Boş proje çalışıyor.</Yazi>
    </Sayfa>
  );
}
