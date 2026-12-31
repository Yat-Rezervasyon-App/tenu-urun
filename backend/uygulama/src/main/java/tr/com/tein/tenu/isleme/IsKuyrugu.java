package tr.com.tein.tenu.isleme;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "is_kuyrugu")
class IsKuyrugu {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "kurum_id", nullable = false, updatable = false)
    private UUID kurumId;

    @Column(name = "kayit_id", nullable = false, updatable = false)
    private UUID kayitId;

    @Column(nullable = false, updatable = false)
    private Instant olusturma;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Asama asama = Asama.YAZIYA_DOKME;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Durum durum = Durum.BEKLIYOR;

    @Column(name = "asama_deneme_sayisi", nullable = false)
    private short asamaDenemeSayisi;

    @Column(name = "sahiplik_id")
    private UUID sahiplikId;

    @Column(name = "sahiplik_bitis")
    private Instant sahiplikBitis;

    protected IsKuyrugu() {}

    IsKuyrugu(UUID kurumId, UUID kayitId, Instant olusturma) {
        this.kurumId = kurumId;
        this.kayitId = kayitId;
        this.olusturma = olusturma;
    }

    SahiplenilenIs sahiplen(Instant bitis) {
        if (durum == Durum.BEKLIYOR) {
            asamaDenemeSayisi++;
        }
        durum = Durum.ISLENIYOR;
        sahiplikId = UUID.randomUUID();
        sahiplikBitis = bitis;
        return new SahiplenilenIs(id, kurumId, kayitId, asama, sahiplikId, sahiplikBitis);
    }
}
