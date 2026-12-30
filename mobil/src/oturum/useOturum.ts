import { useEffect, useState } from 'react';

export type OturumDurumu = 'DENETLENIYOR' | 'YOK';

/** Oturum açma henüz yazılmadığı için kayıtlı oturum hiçbir zaman bulunmaz. */
async function oturumuDenetle(): Promise<OturumDurumu> {
  return 'YOK';
}

/** Uygulama açılırken kayıtlı oturum olup olmadığını söyler. */
export function useOturum(): OturumDurumu {
  const [durum, setDurum] = useState<OturumDurumu>('DENETLENIYOR');

  useEffect(() => {
    let ekranda = true;
    oturumuDenetle().then(sonuc => {
      if (ekranda) {
        setDurum(sonuc);
      }
    });
    return () => {
      ekranda = false;
    };
  }, []);

  return durum;
}
