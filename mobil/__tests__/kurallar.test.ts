/// <reference types="node" />
import fs from 'fs';
import path from 'path';
import ts from 'typescript';

/** mobil/KURALLAR.md dosyasındaki klasör ve bağımlılık kurallarını denetler. */

const KOK = path.resolve(__dirname, '..');
const KAYNAK = path.join(KOK, 'src');

/** Her klasörün kullanabileceği diğer klasörler (M-02). */
const IZINLER: Record<string, string[]> = {
  ui: [],
  api: [],
  oturum: ['api'],
  kayit: ['api', 'oturum'],
  ekranlar: ['api', 'oturum', 'kayit', 'ui'],
  gezinme: ['ekranlar', 'oturum', 'ui'],
};

/** Yalnızca belirli dosyalarda kullanılabilen kitaplıklar (M-04, M-06). */
const KITAPLIKLAR: { desen: RegExp; yer: RegExp; kural: string }[] = [
  {
    desen: /^@tanstack\/react-query$/,
    yer: /^(App\.tsx|src\/api\/.*|src\/ekranlar\/.*Sorgulari\.ts)$/,
    kural: 'M-04',
  },
  {
    desen: /^(axios|ky|superagent|openapi-fetch)$/,
    yer: /^src\/api\//,
    kural: 'M-04',
  },
  {
    desen: /^react-native-(keychain|app-auth)$/,
    yer: /^src\/oturum\//,
    kural: 'M-06',
  },
  {
    desen: /^react-native-audio-api$/,
    yer: /^src\/kayit\//,
    kural: 'M-06',
  },
];

const EKRAN_DOSYASI =
  /^src\/ekranlar\/[a-z][A-Za-z0-9]*\/([A-Z][A-Za-z0-9]*Ekrani\.tsx|[a-z][A-Za-z0-9]*\.ts|bilesenler\/[A-Z][A-Za-z0-9]*\.tsx)$/;

function dosyalar(klasor: string): string[] {
  return fs.readdirSync(klasor, { withFileTypes: true }).flatMap(girdi => {
    const yol = path.join(klasor, girdi.name);
    if (girdi.isDirectory()) {
      return dosyalar(yol);
    }
    return girdi.name.startsWith('.') ? [] : [yol];
  });
}

function goreli(yol: string) {
  return path.relative(KOK, yol).split(path.sep).join('/');
}

type Baglanti = { kaynak: string; hedef: string; yerel: boolean };

function baglantilar(yol: string): Baglanti[] {
  const { importedFiles } = ts.preProcessFile(fs.readFileSync(yol, 'utf8'));
  return importedFiles.map(({ fileName }) => {
    const yerel = fileName.startsWith('.');
    const hedef = yerel
      ? goreli(path.resolve(path.dirname(yol), fileName))
      : fileName;
    return { kaynak: goreli(yol), hedef, yerel };
  });
}

const kaynakYollari = dosyalar(KAYNAK);
const kaynaklar = kaynakYollari.map(goreli);
const butunBaglantilar = [path.join(KOK, 'App.tsx'), ...kaynakYollari]
  .filter(yol => /\.tsx?$/.test(yol))
  .flatMap(baglantilar);

const klasor = (yol: string) => yol.split('/')[1] ?? '';
const ozellik = (yol: string) => yol.split('/')[2] ?? '';

test('M-01: kod yalnızca tanımlı klasörlerdedir', () => {
  const ihlaller = kaynaklar.filter(
    yol => yol.split('/').length < 3 || !(klasor(yol) in IZINLER),
  );
  expect(ihlaller).toEqual([]);
});

test('M-02: klasörler yalnızca izin verilen klasörleri kullanır', () => {
  const ihlaller = butunBaglantilar.filter(({ kaynak, hedef, yerel }) => {
    if (!yerel || !kaynak.startsWith('src/')) {
      return false;
    }
    if (klasor(kaynak) === klasor(hedef) && hedef.startsWith('src/')) {
      return false;
    }
    if (kaynak.startsWith('src/ekranlar/') && hedef === 'src/gezinme/turler') {
      return false;
    }
    return (
      !hedef.startsWith('src/') ||
      !IZINLER[klasor(kaynak)]?.includes(klasor(hedef))
    );
  });
  expect(ihlaller).toEqual([]);
});

test('M-03: ekran klasörleri aynı düzendedir ve birbirini kullanmaz', () => {
  const duzensiz = kaynaklar.filter(
    yol => yol.startsWith('src/ekranlar/') && !EKRAN_DOSYASI.test(yol),
  );
  const capraz = butunBaglantilar.filter(
    ({ kaynak, hedef, yerel }) =>
      yerel &&
      kaynak.startsWith('src/ekranlar/') &&
      hedef.startsWith('src/ekranlar/') &&
      ozellik(kaynak) !== ozellik(hedef),
  );
  expect({ duzensiz, capraz }).toEqual({ duzensiz: [], capraz: [] });
});

test('M-04: ekranlar sunucuya yalnızca sorgu dosyasından ulaşır', () => {
  const ihlaller = butunBaglantilar.filter(
    ({ kaynak, hedef }) =>
      kaynak.startsWith('src/ekranlar/') &&
      hedef.startsWith('src/api/') &&
      hedef !== 'src/api/turler' &&
      !kaynak.endsWith('Sorgulari.ts'),
  );
  expect(ihlaller).toEqual([]);
});

test('M-04 ve M-06: kitaplıklar yalnızca kendi yerinde kullanılır', () => {
  const ihlaller = butunBaglantilar.flatMap(({ kaynak, hedef }) =>
    KITAPLIKLAR.filter(
      ({ desen, yer }) => desen.test(hedef) && !yer.test(kaynak),
    ).map(({ kural }) => `${kural}: ${kaynak} -> ${hedef}`),
  );
  expect(ihlaller).toEqual([]);
});

test('M-10: bileşen dosyaları PascalCase.tsx, diğerleri camelCase.ts', () => {
  const ihlaller = kaynaklar.filter(
    yol =>
      !/^([A-Z][A-Za-z0-9]*\.tsx|[a-z][A-Za-z0-9]*\.ts)$/.test(
        path.posix.basename(yol),
      ),
  );
  expect(ihlaller).toEqual([]);
});

test('M-14: her ekranın testi vardır', () => {
  const eksikler = kaynaklar
    .filter(yol => yol.endsWith('Ekrani.tsx'))
    .map(yol =>
      yol.replace(/^src\//, '__tests__/').replace(/\.tsx$/, '.test.tsx'),
    )
    .filter(yol => !fs.existsSync(path.join(KOK, yol)));
  expect(eksikler).toEqual([]);
});
