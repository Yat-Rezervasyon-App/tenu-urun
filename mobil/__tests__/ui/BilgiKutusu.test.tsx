import React from 'react';
import { Text } from 'react-native';
import ReactTestRenderer from 'react-test-renderer';
import { BilgiKutusu } from '../../src/ui/bilgiKutusu/BilgiKutusu';

async function ciz(kutu: React.ReactElement) {
  let agac!: ReactTestRenderer.ReactTestRenderer;
  await ReactTestRenderer.act(() => {
    agac = ReactTestRenderer.create(kutu);
  });
  return agac.root;
}

function yazilar(kok: ReactTestRenderer.ReactTestInstance) {
  return kok.findAllByType(Text).map(yazi => yazi.props.children);
}

function uyarilar(kok: ReactTestRenderer.ReactTestInstance) {
  return kok.findAllByProps({ accessibilityRole: 'alert' }, { deep: false });
}

test('tehlike kutusu başlığı ve açıklamayı uyarı olarak gösterir', async () => {
  const kok = await ciz(
    <BilgiKutusu
      tur="tehlike"
      baslik="Giriş yapılamadı"
      aciklama="E-posta ya da şifre hatalı."
    />,
  );

  expect(yazilar(kok)).toEqual([
    'Giriş yapılamadı',
    'E-posta ya da şifre hatalı.',
  ]);
  expect(uyarilar(kok)).toHaveLength(1);
});

test('açıklama verilmezse yalnızca başlık görünür', async () => {
  const kok = await ciz(<BilgiKutusu baslik="Bilgi" />);

  expect(yazilar(kok)).toEqual(['Bilgi']);
  expect(uyarilar(kok)).toHaveLength(0);
});

test('uyarı kutusu ekran okuyucuya uyarı olarak bildirilir', async () => {
  const kok = await ciz(
    <BilgiKutusu tur="uyari" baslik="Bağlantı zayıf" aciklama="Bekleyin." />,
  );

  expect(yazilar(kok)).toEqual(['Bağlantı zayıf', 'Bekleyin.']);
  expect(uyarilar(kok)).toHaveLength(1);
});
