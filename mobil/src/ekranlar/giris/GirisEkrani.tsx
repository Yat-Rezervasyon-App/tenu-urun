import React, { useState } from 'react';
import { Bolum } from '../../ui/bolum/Bolum';
import { Kapsayici } from '../../ui/kapsayici/Kapsayici';
import { Sayfa } from '../../ui/sayfa/Sayfa';
import { YaziGirisi } from '../../ui/form/YaziGirisi';
import { FormKapsayicisi } from '../../ui/form/FormKapsayicisi';
import { Buton } from '../../ui/buton/Buton';
import { OnayKutusu } from '../../ui/form/OnayKutusu';
import { Satir } from '../../ui/satir/Satir';
import { MetinDugmesi } from '../../ui/buton/MetinDugmesi';
import { Altbilgi } from '../../ui/altbilgi/Altbilgi';
import { BilgiKutusu } from '../../ui/bilgiKutusu/BilgiKutusu';

type Ozellikler = {
  bilgiKutusuTuru?: 'bilgi' | 'tehlike' | 'uyari';
  sifreyiUnuttugunda?: () => void;
};

export function GirisEkrani({
  bilgiKutusuTuru = 'bilgi',
  sifreyiUnuttugunda,
}: Ozellikler) {
  const [beniHatirla, beniHatirlayiDegistir] = useState(false);
  const bilgiKutusu = (
    <BilgiKutusu
      tur={bilgiKutusuTuru}
      baslik="Demo ortamı"
      aciklama="Yalnızca üyesi olduğun projelerin toplantılarını görürsün. Veriler sentetiktir."
    />
  );

  return (
    <Sayfa simge="icon.png" baslik="TENU">
      <Kapsayici>
        <Bolum
          baslik="Tekrar Hoşgeldin"
          aciklama="Toplantılarını karara, göreve ve riske dönüştür."
        />
        {bilgiKutusuTuru !== 'bilgi' ? bilgiKutusu : null}
        <FormKapsayicisi>
          <YaziGirisi
            etiket="E-posta"
            yerTutucu="ornek@kurum.com"
            solSimge="posta"
            solSimgeGoster={true}
          />
          <YaziGirisi
            etiket="Şifre"
            yerTutucu="Şifren"
            solSimge="kilit"
            solSimgeGoster={true}
            sifreMi
            sagSimge="goz"
            sagSimgeGoster={true}
          />
          <Satir>
            <OnayKutusu
              etiket="Beni hatırla"
              secili={beniHatirla}
              degistiginde={beniHatirlayiDegistir}
            />
            <MetinDugmesi
              etiket="Şifremi unuttum"
              basinca={sifreyiUnuttugunda}
            />
          </Satir>
        </FormKapsayicisi>

        <Buton
          variant="primary"
          size="lg"
          state="default"
          label="Giriş yapılıyor"
          showIconLeft={false}
          showIconRight={false}
          loading={false}
        />

        <Satir
          dagilim="ortala"
          ilkEtiket="Hesabınız yok mu?"
          ikinciEtiket=" Kayıt ol"
        />

        {bilgiKutusuTuru === 'bilgi' ? bilgiKutusu : null}
      </Kapsayici>
      <Altbilgi metin="Tein Teknoloji · MVP Demo" />
    </Sayfa>
  );
}
