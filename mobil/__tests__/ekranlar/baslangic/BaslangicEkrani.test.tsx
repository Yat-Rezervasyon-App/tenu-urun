import React from 'react';
import { Text } from 'react-native';
import ReactTestRenderer from 'react-test-renderer';
import { BaslangicEkrani } from '../../../src/ekranlar/baslangic/BaslangicEkrani';

test('uygulamanın adını gösterir', async () => {
  let agac!: ReactTestRenderer.ReactTestRenderer;
  await ReactTestRenderer.act(() => {
    agac = ReactTestRenderer.create(<BaslangicEkrani />);
  });

  const yazilar = agac.root.findAllByType(Text).map(y => y.props.children);
  expect(yazilar).toContain('TENU');
});
