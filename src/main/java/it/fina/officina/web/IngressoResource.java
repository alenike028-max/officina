package it.fina.officina.web;

import java.net.URI;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import it.fina.officina.persistence.entity.Ingresso;
import it.fina.officina.service.ExportExcelService;
import it.fina.officina.service.OfficinaService;
import it.fina.officina.web.model.CambioStatoRequest;
import it.fina.officina.web.model.IngressoResponse;
import it.fina.officina.web.model.NoteRequest;
import it.fina.officina.web.model.NuovoIngressoRequest;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/ingressi")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class IngressoResource {

    private static final String TIPO_EXCEL = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    @Inject
    OfficinaService officinaService;

    @Inject
    ExportExcelService exportExcelService;

    /**
     * Veicoli presenti adesso in officina (non ancora ritirati).
     */
    @GET
    @Path("/presenti")
    public List<IngressoResponse> presenti() {
        return IngressoResponse.daLista(officinaService.veicoliPresenti());
    }

    /**
     * Veicoli che erano in officina in un certo giorno, es. /api/ingressi?data=2026-12-16
     */
    @GET
    public List<IngressoResponse> presentiInData(@QueryParam("data") String data) {
        LocalDate giorno = leggiData(data);
        return IngressoResponse.daLista(officinaService.presentiInData(giorno));
    }

    @GET
    @Path("/{id}")
    public IngressoResponse dettaglio(@PathParam("id") Long id) {
        return IngressoResponse.da(officinaService.trovaIngresso(id));
    }

    @POST
    public Response registra(@NotNull(message = "Il corpo della richiesta è obbligatorio") @Valid NuovoIngressoRequest richiesta) {
        Ingresso ingresso = officinaService.registraIngresso(
                richiesta.targa, richiesta.nome, richiesta.cognome, richiesta.telefono, richiesta.email,
                richiesta.note);
        return Response.created(URI.create("/api/ingressi/" + ingresso.getId()))
                .entity(IngressoResponse.da(ingresso))
                .build();
    }

    @PATCH
    @Path("/{id}/stato")
    public IngressoResponse cambiaStato(@PathParam("id") Long id,
            @NotNull(message = "Il corpo della richiesta è obbligatorio") @Valid CambioStatoRequest richiesta) {
        return IngressoResponse.da(officinaService.cambiaStato(id, richiesta.stato));
    }

    /**
     * Sostituisce le note sui lavori eseguiti. Con note vuote le cancella.
     */
    @PUT
    @Path("/{id}/note")
    public IngressoResponse aggiornaNote(@PathParam("id") Long id,
            @NotNull(message = "Il corpo della richiesta è obbligatorio") @Valid NoteRequest richiesta) {
        return IngressoResponse.da(officinaService.aggiornaNote(id, richiesta.note));
    }

    /**
     * File Excel con i veicoli presenti oggi in officina.
     */
    @GET
    @Path("/presenti-oggi/excel")
    @Produces(TIPO_EXCEL)
    public Response excelPresentiOggi() {
        byte[] file = exportExcelService.creaExcelPresentiOggi();
        String nomeFile = "veicoli-presenti-" + LocalDate.now() + ".xlsx";
        return Response.ok(file)
                .header("Content-Disposition", "attachment; filename=\"" + nomeFile + "\"")
                .build();
    }

    private LocalDate leggiData(String data) {
        if (data == null || data.isBlank()) {
            throw new BadRequestException("Il parametro data è obbligatorio (formato AAAA-MM-GG)");
        }
        try {
            return LocalDate.parse(data);
        } catch (DateTimeParseException e) {
            throw new BadRequestException("Data non valida: usa il formato AAAA-MM-GG, es. 2026-12-16");
        }
    }
}
