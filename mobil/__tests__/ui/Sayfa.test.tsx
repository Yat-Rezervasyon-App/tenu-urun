import React from 'react';
import { Text } from 'react-native';
import ReactTestRenderer from 'react-test-renderer';
import { Sayfa } from '../../src/ui/sayfa/Sayfa';
import { UstCubuk } from '../../src/ui/sayfa/UstCubuk';
import { Yazi } from '../../src/ui/yazi/Yazi';

function geriDugmeleri(kok: ReactTestRenderer.ReactTestInstance) {
  return kok.findAllByProps({ accessibilityLabel: 'Geri' }, { deep: false });
}

async function ciz(sayfa: React.ReactElement) {
  let agac!: ReactTestRenderer.ReactTestRenderer;
  await ReactTestRenderer.act(() => {
    agac = ReactTestRenderer.create(sayfa);
  });
  return agac.root;
}

test('üst çubuk istenmezse yalnızca içerik görünür', async () => {
  const kok = await ciz(
    <Sayfa>
      <Yazi>İçerik</Yazi>
    </Sayfa>,
  );

  expect(kok.findAllByType(UstCubuk)).toHaveLength(0);
  expect(kok.findByType(Text).props.children).toBe('İçerik');
});

test('başlığı ve simgeyi gösterir, geri verilmezse düğme çıkmaz', async () => {
  const kok = await ciz(
    <Sayfa
      ustCubuk={{
        tur: 'standart',
        baslik: 'Giriş',
        simge: <Yazi>Simge</Yazi>,
      }}
    >
      <Yazi>İçerik</Yazi>
    </Sayfa>,
  );

  const yazilar = kok.findAllByType(Text).map(yazi => yazi.props.children);
  expect(yazilar).toEqual(['Giriş', 'Simge', 'İçerik']);
  expect(geriDugmeleri(kok)).toHaveLength(0);
});

test('geri düğmesine basılınca verilen işlev çalışır', async () => {
  const geri = jest.fn();
  const kok = await ciz(
    <Sayfa ustCubuk={{ tur: 'standart', geri }}>
      <Yazi>İçerik</Yazi>
    </Sayfa>,
  );

  const dugmeler = geriDugmeleri(kok);
  expect(dugmeler).toHaveLength(1);
  await ReactTestRenderer.act(() => dugmeler[0]?.props.onPress());
  expect(geri).toHaveBeenCalledTimes(1);
});
