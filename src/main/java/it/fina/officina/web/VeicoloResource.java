package it.fina.officina.web;

import java.util.List;

import it.fina.officina.service.OfficinaService;
import it.fina.officina.web.model.IngressoResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/veicoli")
@Produces(MediaType.APPLICATION_JSON)
public class VeicoloResource {

    @Inject
    OfficinaService officinaService;

    /**
     * Tutti gli ingressi in officina di un veicolo, dal più recente.
     */
    @GET
    @Path("/{targa}/storico")
    public List<IngressoResponse> storico(@PathParam("targa") String targa) {
        return IngressoResponse.daLista(officinaService.storico(targa));
    }
}
