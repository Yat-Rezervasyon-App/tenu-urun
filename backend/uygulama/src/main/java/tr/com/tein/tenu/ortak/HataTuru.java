package tr.com.tein.tenu.ortak;

import java.util.Arrays;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

/** Sözleşmedeki durum kodları. Özel kodu olmayan hatada {@code code} alanı buradaki addır. */
public enum HataTuru {
    GECERSIZ_ISTEK(HttpStatus.BAD_REQUEST, "Gönderilen bilgiler geçersiz."),
    OTURUM_YOK(HttpStatus.UNAUTHORIZED, "Oturumunuz yok veya süresi dolmuş. Yeniden giriş yapın."),
    YETKI_YOK(HttpStatus.FORBIDDEN, "Bu işlem için yetkiniz yok."),
    BULUNAMADI(HttpStatus.NOT_FOUND, "Aradığınız kayıt bulunamadı."),
    METOT_DESTEKLENMIYOR(HttpStatus.METHOD_NOT_ALLOWED, "Bu işlem desteklenmiyor."),
    CAKISMA(HttpStatus.CONFLICT, "Kayıt bu sırada değişti. Yenileyip yeniden deneyin."),
    DOSYA_COK_BUYUK(HttpStatus.CONTENT_TOO_LARGE, "Gönderilen dosya çok büyük."),
    DOSYA_TURU_DESTEKLENMIYOR(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Gönderilen dosyanın türü desteklenmiyor."),
    BEKLENMEYEN_HATA(HttpStatus.INTERNAL_SERVER_ERROR, "Beklenmeyen bir hata oluştu. Daha sonra yeniden deneyin.");

    private final HttpStatus durum;
    private final String mesaj;

    HataTuru(HttpStatus durum, String mesaj) {
        this.durum = durum;
        this.mesaj = mesaj;
    }

    HttpStatus durum() {
        return durum;
    }

    String mesaj() {
        return mesaj;
    }

    static HataTuru durumdan(HttpStatusCode durum) {
        return Arrays.stream(values())
                .filter(tur -> tur.durum.isSameCodeAs(durum))
                .findFirst()
                .orElse(durum.is4xxClientError() ? GECERSIZ_ISTEK : BEKLENMEYEN_HATA);
    }
}
