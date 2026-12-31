import React from 'react';
import { Text } from 'react-native';
import ReactTestRenderer from 'react-test-renderer';
import { BaslangicEkrani } from '../../../src/ekranlar/baslangic/BaslangicEkrani';

test('logoyu, açıklamayı ve altbilgiyi gösterir', async () => {
  let agac!: ReactTestRenderer.ReactTestRenderer;
  await ReactTestRenderer.act(() => {
    agac = ReactTestRenderer.create(<BaslangicEkrani />);
  });

  const yazilar = agac.root
    .findAllByType(Text)
    .map(yazi => yazi.props.children);
  expect(yazilar).toEqual([
    'TENU',
    'Toplantı ve kurumsal hafıza',
    'TENU',
    'Toplantı ve kurumsal hafıza',
  ]);
});
