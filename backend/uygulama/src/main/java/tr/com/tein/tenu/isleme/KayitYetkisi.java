package tr.com.tein.tenu.isleme;

import java.util.Optional;
import java.util.UUID;

interface KayitYetkisi {

    Optional<UUID> yetkiliKurumId(UUID kayitId);
}
