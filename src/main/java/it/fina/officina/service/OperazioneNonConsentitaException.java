package it.fina.officina.service;

/**
 * Lanciata quando un'operazione va contro le regole dell'officina,
 * per esempio un veicolo già presente che rientra o un salto di stato.
 */
public class OperazioneNonConsentitaException extends RuntimeException {

    public OperazioneNonConsentitaException(String messaggio) {
        super(messaggio);
    }
}
