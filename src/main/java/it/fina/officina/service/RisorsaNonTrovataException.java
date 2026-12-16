package it.fina.officina.service;

/**
 * Lanciata quando si cerca qualcosa che non esiste (un ingresso, una targa...).
 */
public class RisorsaNonTrovataException extends RuntimeException {

    public RisorsaNonTrovataException(String messaggio) {
        super(messaggio);
    }
}
