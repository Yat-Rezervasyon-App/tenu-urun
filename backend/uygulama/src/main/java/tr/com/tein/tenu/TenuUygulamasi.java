package tr.com.tein.tenu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Tek uygulama iki süreç olarak açılır: {@code api} ve {@code isci} profilleri. */
@SpringBootApplication
public class TenuUygulamasi {

    public static void main(String[] args) {
        SpringApplication.run(TenuUygulamasi.class, args);
    }
}
