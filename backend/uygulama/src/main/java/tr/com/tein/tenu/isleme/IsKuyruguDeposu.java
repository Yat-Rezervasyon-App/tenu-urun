package tr.com.tein.tenu.isleme;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

interface IsKuyruguDeposu extends Repository<IsKuyrugu, UUID> {

    IsKuyrugu save(IsKuyrugu is);

    @Modifying
    @Query(value = """
            INSERT INTO is_kuyrugu (id, kurum_id, kayit_id, olusturma)
            VALUES (:id, :kurumId, :kayitId, :olusturma)
            ON CONFLICT (kurum_id, kayit_id)
            WHERE durum IN ('BEKLIYOR', 'ISLENIYOR')
            DO NOTHING
            """, nativeQuery = true)
    int aktifIsYoksaEkle(UUID id, UUID kurumId, UUID kayitId, Instant olusturma);

    @Query(value = """
            SELECT * FROM is_kuyrugu
            WHERE kurum_id = :kurumId
              AND ((durum = 'BEKLIYOR' AND asama_deneme_sayisi < 3)
                   OR (durum = 'ISLENIYOR' AND sahiplik_bitis <= :simdi))
            ORDER BY olusturma, id
            LIMIT 1
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<IsKuyrugu> siradakiniKilitle(UUID kurumId, Instant simdi);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE is_kuyrugu
            SET sahiplik_bitis = :bitis
            WHERE kurum_id = :kurumId AND id = :id AND sahiplik_id = :sahiplikId
              AND durum = 'ISLENIYOR' AND sahiplik_bitis > :simdi
            """, nativeQuery = true)
    int sahipligiUzat(UUID kurumId, UUID id, UUID sahiplikId, Instant simdi, Instant bitis);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE is_kuyrugu
            SET durum = CASE WHEN asama = 'YAZIYA_DOKME' THEN 'BEKLIYOR' ELSE 'TAMAMLANDI' END,
                asama_deneme_sayisi = CASE WHEN asama = 'YAZIYA_DOKME' THEN 0 ELSE asama_deneme_sayisi END,
                asama = 'BILGI_CIKARIMI', sahiplik_id = NULL, sahiplik_bitis = NULL
            WHERE kurum_id = :kurumId AND id = :id AND sahiplik_id = :sahiplikId
              AND durum = 'ISLENIYOR' AND sahiplik_bitis > :simdi
            """, nativeQuery = true)
    int asamayiBitir(UUID kurumId, UUID id, UUID sahiplikId, Instant simdi);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE is_kuyrugu
            SET durum = CASE WHEN :kalici OR asama_deneme_sayisi >= 3 THEN 'HATALI' ELSE 'BEKLIYOR' END,
                sahiplik_id = NULL, sahiplik_bitis = NULL
            WHERE kurum_id = :kurumId AND id = :id AND sahiplik_id = :sahiplikId
              AND durum = 'ISLENIYOR' AND sahiplik_bitis > :simdi
            """, nativeQuery = true)
    int asamaHatasiniKaydet(UUID kurumId, UUID id, UUID sahiplikId, Instant simdi, boolean kalici);
}
