package tr.com.tein.tenu.ortak;

import java.util.List;

/** Bütün listelerin gövdesi. {@code sonraki} boşsa liste bitmiştir, doluysa sonraki sayfa onunla istenir. */
public record SayfaYaniti<T>(List<T> icerik, String sonraki) {}
