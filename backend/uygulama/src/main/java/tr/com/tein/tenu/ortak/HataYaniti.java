package tr.com.tein.tenu.ortak;

/** Bütün hataların gövdesi. Alan adları sözleşmedeki {@code Hata} şemasından gelir. */
record HataYaniti(String code, String message, String traceId) {}
