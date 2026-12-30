import React from 'react';
import { Text } from 'react-native';
import ReactTestRenderer from 'react-test-renderer';
import { GirisEkrani } from '../../../src/ekranlar/giris/GirisEkrani';

test('giriş başlığını gösterir', async () => {
  let agac!: ReactTestRenderer.ReactTestRenderer;
  await ReactTestRenderer.act(() => {
    agac = ReactTestRenderer.create(<GirisEkrani />);
  });

  const yazilar = agac.root
    .findAllByType(Text)
    .map(yazi => yazi.props.children);
  expect(yazilar).toContain('Tekrar Hoşgeldin');
});
