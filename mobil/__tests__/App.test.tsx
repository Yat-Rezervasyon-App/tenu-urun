import React from 'react';
import ReactTestRenderer from 'react-test-renderer';
import App from '../App';
import { GirisEkrani } from '../src/ekranlar/giris/GirisEkrani';

test('kayıtlı oturum yoksa uygulama giriş ekranını açar', async () => {
  let agac!: ReactTestRenderer.ReactTestRenderer;
  await ReactTestRenderer.act(async () => {
    agac = ReactTestRenderer.create(<App />);
  });

  expect(agac.root.findAllByType(GirisEkrani)).toHaveLength(1);
});
