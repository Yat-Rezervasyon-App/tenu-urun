package tr.com.tein.tenu.isleme;

import java.time.Instant;
import java.util.UUID;

record SahiplenilenIs(UUID id, UUID kurumId, UUID kayitId, Asama asama, UUID sahiplikId, Instant sahiplikBitis) {}
