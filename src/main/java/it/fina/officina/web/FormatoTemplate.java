package it.fina.officina.web;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import io.quarkus.qute.TemplateExtension;

/**
 * Funzioni usabili nei template Qute con il prefisso fmt:, es. {fmt:data(i.dataIngresso)}
 */
@TemplateExtension(namespace = "fmt")
public class FormatoTemplate {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    static String data(LocalDateTime data) {
        if (data == null) {
            return "-";
        }
        return data.format(FORMATO_DATA);
    }
}
