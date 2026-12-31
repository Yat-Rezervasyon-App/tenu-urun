CREATE TABLE is_kuyrugu (
    id uuid PRIMARY KEY,
    kurum_id uuid NOT NULL,
    kayit_id uuid NOT NULL,
    olusturma timestamptz NOT NULL DEFAULT now(),

    asama text NOT NULL DEFAULT 'YAZIYA_DOKME'
        CHECK (asama IN ('YAZIYA_DOKME', 'BILGI_CIKARIMI')),

    durum text NOT NULL DEFAULT 'BEKLIYOR'
        CHECK (durum IN (
                'BEKLIYOR',
                'ISLENIYOR',
                'TAMAMLANDI',
                'HATALI',
                'IPTAL'
                )),

    asama_deneme_sayisi smallint NOT NULL DEFAULT 0
        CHECK (asama_deneme_sayisi BETWEEN 0 AND 3),

    sahiplik_id uuid,
    sahiplik_bitis timestamptz,

    CONSTRAINT is_kuyrugu_sahiplik CHECK (
        (durum = 'ISLENIYOR'
            AND sahiplik_id IS NOT NULL
            AND sahiplik_bitis IS NOT NULL)
            OR
        (durum <> 'ISLENIYOR'
            AND sahiplik_id IS NULL
            AND sahiplik_bitis IS NULL)
    )
);

CREATE UNIQUE INDEX is_kuyrugu_aktif_kayit
    ON is_kuyrugu (kurum_id, kayit_id)
    WHERE durum IN ('BEKLIYOR', 'ISLENIYOR');

CREATE INDEX is_kuyrugu_bekleyen
    ON is_kuyrugu (kurum_id, olusturma, id)
    WHERE durum = 'BEKLIYOR';

CREATE INDEX is_kuyrugu_sahiplik_bitis
    ON is_kuyrugu (kurum_id, sahiplik_bitis)
    WHERE durum = 'ISLENIYOR';

