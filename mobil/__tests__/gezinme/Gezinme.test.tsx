import React from 'react';
import ReactTestRenderer from 'react-test-renderer';
import { BaslangicEkrani } from '../../src/ekranlar/baslangic/BaslangicEkrani';
import { GirisEkrani } from '../../src/ekranlar/giris/GirisEkrani';
import { Gezinme } from '../../src/gezinme/Gezinme';
import { useOturum } from '../../src/oturum/useOturum';

jest.mock('../../src/oturum/useOturum');

async function ciz() {
  let agac!: ReactTestRenderer.ReactTestRenderer;
  await ReactTestRenderer.act(() => {
    agac = ReactTestRenderer.create(<Gezinme />);
  });
  return agac;
}

test('oturum denetlenirken açılış ekranı görünür', async () => {
  jest.mocked(useOturum).mockReturnValue('DENETLENIYOR');
  const { root } = await ciz();

  expect(root.findAllByType(BaslangicEkrani)).toHaveLength(1);
  expect(root.findAllByType(GirisEkrani)).toHaveLength(0);
});

test('oturum yoksa açılış ekranının yerine giriş ekranı gelir', async () => {
  jest.mocked(useOturum).mockReturnValue('DENETLENIYOR');
  const agac = await ciz();

  jest.mocked(useOturum).mockReturnValue('YOK');
  await ReactTestRenderer.act(() => agac.update(<Gezinme />));

  expect(agac.root.findAllByType(BaslangicEkrani)).toHaveLength(0);
  expect(agac.root.findAllByType(GirisEkrani)).toHaveLength(1);
});
