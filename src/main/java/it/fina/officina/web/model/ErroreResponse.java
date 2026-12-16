package it.fina.officina.web.model;

/**
 * Corpo JSON restituito dalle API quando qualcosa va storto.
 */
public record ErroreResponse(int stato, String messaggio) {
}
