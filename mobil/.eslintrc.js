// Kurallar ve nedenleri: mobil/KURALLAR.md. İletilerdeki numara oradaki kuralı gösterir.

const AG_YASAGI = 'M-04: Sunucuya yalnızca src/api üzerinden gidilir.';

const herYerdeYasak = [
  {
    name: 'react-native',
    importNames: [
      'Button',
      'TouchableOpacity',
      'TouchableHighlight',
      'TouchableWithoutFeedback',
      'TouchableNativeFeedback',
    ],
    message: 'M-08: Dokunulan parçalar src/ui içinde Pressable ile yazılır.',
  },
];

const uiDisindaYasak = [
  {
    name: 'react-native',
    importNames: [
      ...herYerdeYasak[0].importNames,
      'Text',
      'TextInput',
      'Pressable',
      'Switch',
      'Modal',
      'ActivityIndicator',
    ],
    message: 'M-08: Bu parçanın src/ui içindeki karşılığı kullanılır.',
  },
];

const sozDizimi = [
  {
    selector: 'ClassDeclaration[superClass]',
    message: 'M-07: Sınıf bileşeni yazılmaz, fonksiyon bileşeni yazılır.',
  },
  {
    selector: 'TSEnumDeclaration',
    message: "M-09: enum yerine metin birleşimi kullanılır: 'A' | 'B'.",
  },
];

const adliDisaAktarma = {
  selector: 'ExportDefaultDeclaration',
  message: 'M-07: Yalnızca App.tsx varsayılan dışa aktarma kullanır.',
};

module.exports = {
  root: true,
  extends: '@react-native',
  reportUnusedDisableDirectives: true,
  rules: {
    'eslint-comments/no-use': 'error',
    'no-console': 'error',
    'no-alert': 'error',
    'no-var': 'error',
    'prefer-const': 'error',
    eqeqeq: ['error', 'always'],
    'no-shadow': 'off',
    'max-lines': [
      'error',
      { max: 300, skipBlankLines: true, skipComments: true },
    ],
    'id-match': ['error', '^[A-Za-z0-9_$]+$', { properties: true }],
    'react-hooks/rules-of-hooks': 'error',
    'react-hooks/exhaustive-deps': 'error',
    'react-native/no-inline-styles': 'error',
  },
  overrides: [
    {
      files: ['*.ts', '*.tsx'],
      rules: {
        '@typescript-eslint/no-explicit-any': 'error',
        '@typescript-eslint/no-shadow': 'error',
        '@typescript-eslint/no-unused-vars': 'error',
        '@typescript-eslint/ban-ts-comment': [
          'error',
          { 'ts-ignore': true, 'ts-expect-error': true, 'ts-nocheck': true },
        ],
        'react/function-component-definition': [
          'error',
          { namedComponents: 'function-declaration' },
        ],
        'no-restricted-syntax': ['error', ...sozDizimi, adliDisaAktarma],
        'no-restricted-imports': ['error', { paths: herYerdeYasak }],
        'no-restricted-globals': [
          'error',
          { name: 'fetch', message: AG_YASAGI },
          { name: 'XMLHttpRequest', message: AG_YASAGI },
          { name: 'WebSocket', message: AG_YASAGI },
        ],
      },
    },
    {
      files: ['src/**/*.ts', 'src/**/*.tsx'],
      excludedFiles: ['src/ui/**'],
      rules: {
        'react-native/no-color-literals': 'error',
        'no-restricted-imports': ['error', { paths: uiDisindaYasak }],
      },
    },
    {
      files: ['src/**/*.ts', 'src/**/*.tsx'],
      rules: {
        '@typescript-eslint/no-non-null-assertion': 'error',
        'react/no-multi-comp': ['error', { ignoreStateless: false }],
      },
    },
    {
      files: ['src/api/**'],
      rules: { 'no-restricted-globals': 'off' },
    },
    {
      files: ['App.tsx'],
      rules: { 'no-restricted-syntax': ['error', ...sozDizimi] },
    },
    {
      files: ['jest.setup.js'],
      env: { jest: true },
    },
    {
      files: ['__tests__/**'],
      rules: {
        'jest/no-disabled-tests': 'error',
        'jest/no-focused-tests': 'error',
        'jest/expect-expect': 'error',
      },
    },
  ],
};
