import React from 'react';
import { TextInput } from 'react-native';
import ReactTestRenderer from 'react-test-renderer';
import { YaziGirisi } from '../../../src/ui/form/YaziGirisi';

test('şifre gizli başlar, göster düğmesine basılınca görünür', async () => {
  let agac!: ReactTestRenderer.ReactTestRenderer;
  await ReactTestRenderer.act(() => {
    agac = ReactTestRenderer.create(
      <YaziGirisi etiket="Şifre" sifreMi sagSimge="goz" sagSimgeGoster />,
    );
  });
  const kok = agac.root;
  expect(kok.findByType(TextInput).props.secureTextEntry).toBe(true);

  const [dugme] = kok.findAllByProps(
    { accessibilityLabel: 'Şifreyi göster' },
    { deep: false },
  );
  await ReactTestRenderer.act(() => dugme?.props.onPress());
  expect(kok.findByType(TextInput).props.secureTextEntry).toBe(false);
});
