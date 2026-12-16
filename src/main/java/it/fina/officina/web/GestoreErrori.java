package it.fina.officina.web;

import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import it.fina.officina.service.OperazioneNonConsentitaException;
import it.fina.officina.service.RisorsaNonTrovataException;
import it.fina.officina.web.model.ErroreResponse;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Trasforma le eccezioni del service in risposte HTTP con il codice giusto.
 */
public class GestoreErrori {

    @ServerExceptionMapper
    public Response nonTrovato(RisorsaNonTrovataException e) {
        return errore(Response.Status.NOT_FOUND, e.getMessage());
    }

    @ServerExceptionMapper
    public Response nonConsentito(OperazioneNonConsentitaException e) {
        return errore(Response.Status.CONFLICT, e.getMessage());
    }

    @ServerExceptionMapper
    public Response richiestaNonValida(BadRequestException e) {
        return errore(Response.Status.BAD_REQUEST, e.getMessage());
    }

    private Response errore(Response.Status stato, String messaggio) {
        return Response.status(stato)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErroreResponse(stato.getStatusCode(), messaggio))
                .build();
    }
}
