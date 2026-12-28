import React from 'react';
import { Text } from 'react-native';
import ReactTestRenderer from 'react-test-renderer';
import App from '../App';

test('uygulama başlangıç ekranını açar', async () => {
  let agac!: ReactTestRenderer.ReactTestRenderer;
  await ReactTestRenderer.act(() => {
    agac = ReactTestRenderer.create(<App />);
  });

  const yazilar = agac.root.findAllByType(Text).map(y => y.props.children);
  expect(yazilar).toContain('TENU');
});
