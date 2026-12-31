import React from 'react';
import { Text } from 'react-native';
import ReactTestRenderer from 'react-test-renderer';
import { TarihSaatGirisi } from '../../../src/ui/form/TarihSaatGirisi';

async function ciz(giris: React.ReactElement) {
  let agac!: ReactTestRenderer.ReactTestRenderer;
  await ReactTestRenderer.act(() => {
    agac = ReactTestRenderer.create(giris);
  });
  return agac.root;
}

function yazilar(kok: ReactTestRenderer.ReactTestInstance) {
  return kok.findAllByType(Text).map(yazi => yazi.props.children);
}

test('değer yokken yer tutucuyu gösterir, basılınca seçiciyi açar', async () => {
  const basinca = jest.fn();
  const kok = await ciz(
    <TarihSaatGirisi
      zorunlu
      basinca={basinca}
      etiket="Tarih ve saat"
      yerTutucu="Tarih ve saat seç"
    />,
  );

  expect(yazilar(kok)).toEqual(['Tarih ve saat *', 'Tarih ve saat seç']);
  const [dugme] = kok.findAllByProps(
    { accessibilityLabel: 'Tarih ve saat, zorunlu' },
    { deep: false },
  );
  await ReactTestRenderer.act(() => dugme?.props.onPress());
  expect(basinca).toHaveBeenCalledTimes(1);
});

test('seçilen tarihi ve saati Türkçe gösterir', async () => {
  const kok = await ciz(
    <TarihSaatGirisi
      basinca={jest.fn()}
      deger={new Date(2027, 0, 18, 14, 30)}
      etiket="Tarih ve saat"
      yerTutucu="Tarih ve saat seç"
    />,
  );

  expect(yazilar(kok)[1]).toMatch(/18 Ocak 2027.*14:30/);
});
