/* eslint-env jest */

// Testte cihaz olmadığı için güvenli alan ölçüleri sabit gelir.
jest.mock(
  'react-native-safe-area-context',
  () => require('react-native-safe-area-context/jest/mock').default,
);
