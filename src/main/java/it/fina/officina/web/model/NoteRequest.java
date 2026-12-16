package it.fina.officina.web.model;

import jakarta.validation.constraints.Size;

/**
 * Note sui lavori eseguiti durante un ingresso. Vuote o null cancellano quelle presenti.
 */
public class NoteRequest {

    @Size(max = 1000, message = "Le note possono avere al massimo 1000 caratteri")
    public String note;
}
