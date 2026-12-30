package tr.com.tein.tenu.ortak;

import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Hatayı HTTP yanıtına çeviren tek yer (B-12). */
@RestControllerAdvice
@Profile("api")
class HataCevirici extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(HataCevirici.class);

    @ExceptionHandler
    ResponseEntity<Object> uygulamaHatasi(UygulamaHatasi hata) {
        return yanit(hata, hata.tur().durum(), HttpHeaders.EMPTY, hata.kod(), hata.getMessage());
    }

    @ExceptionHandler
    ResponseEntity<Object> oturumYok(AuthenticationException hata) {
        return yanit(hata, HataTuru.OTURUM_YOK);
    }

    @ExceptionHandler
    ResponseEntity<Object> yetkiYok(AccessDeniedException hata) {
        return yanit(hata, HataTuru.YETKI_YOK);
    }

    /** Kimlik sunucusuna ulaşılamaması kişinin oturumunu geçersiz kılmaz; 401 dönülse uygulama oturumu kapatırdı. */
    @ExceptionHandler({Exception.class, AuthenticationServiceException.class})
    ResponseEntity<Object> beklenmeyenHata(Exception hata) {
        return yanit(hata, HataTuru.BEKLENMEYEN_HATA);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException hata, HttpHeaders basliklar, HttpStatusCode durum, WebRequest istek) {
        String alanlar = hata.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getField)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));
        String mesaj = alanlar.isEmpty() ? HataTuru.GECERSIZ_ISTEK.mesaj() : "Geçersiz alan: " + alanlar;
        return yanit(hata, durum, basliklar, HataTuru.GECERSIZ_ISTEK.name(), mesaj);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception hata, Object govde, HttpHeaders basliklar, HttpStatusCode durum, WebRequest istek) {
        HataTuru tur = HataTuru.durumdan(durum);
        return yanit(hata, durum, basliklar, tur.name(), tur.mesaj());
    }

    private static ResponseEntity<Object> yanit(Exception hata, HataTuru tur) {
        return yanit(hata, tur.durum(), HttpHeaders.EMPTY, tur.name(), tur.mesaj());
    }

    private static ResponseEntity<Object> yanit(
            Exception hata, HttpStatusCode durum, HttpHeaders basliklar, String kod, String mesaj) {
        if (durum.is5xxServerError()) {
            log.error("İstek hatayla bitti: {}\n{}", kod, HataIzi.mesajsiz(hata));
        } else {
            log.info("İstek reddedildi: {} ({})", kod, hata.getClass().getSimpleName());
        }
        // Tür açıkça verilir; yoksa JSON istemeyen istemciye hata gövdesi yazılamaz.
        return ResponseEntity.status(durum)
                .headers(basliklar)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new HataYaniti(kod, mesaj, IzKodu.simdiki()));
    }
}
