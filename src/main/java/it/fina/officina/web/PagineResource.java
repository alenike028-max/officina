package it.fina.officina.web;

import java.net.URI;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.jboss.resteasy.reactive.RestForm;

import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import it.fina.officina.persistence.entity.StatoLavorazione;
import it.fina.officina.service.OfficinaService;
import it.fina.officina.service.OperazioneNonConsentitaException;
import it.fina.officina.service.RisorsaNonTrovataException;
import it.fina.officina.web.model.IngressoResponse;
import it.fina.officina.web.model.NoteRequest;
import it.fina.officina.web.model.NuovoIngressoRequest;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Pagine HTML dell'applicazione, generate con i template Qute.
 * Usano lo stesso service delle API REST.
 */
@Path("/")
@Produces(MediaType.TEXT_HTML)
public class PagineResource {

    // i template stanno in src/main/resources/templates/PagineResource/
    @CheckedTemplate
    static class Templates {
        static native TemplateInstance presenti(List<IngressoResponse> ingressi, String messaggio, String errore);

        static native TemplateInstance nuovo(NuovoIngressoRequest dati, List<String> errori);

        static native TemplateInstance storico(String targa, List<IngressoResponse> ingressi, String errore);

        static native TemplateInstance data(String giorno, List<IngressoResponse> ingressi, String errore);
    }

    @Inject
    OfficinaService officinaService;

    @Inject
    Validator validator;

    @GET
    public TemplateInstance presenti(@QueryParam("esito") String esito) {
        String messaggio = null;
        if ("registrato".equals(esito)) {
            messaggio = "Ingresso registrato correttamente.";
        } else if ("stato".equals(esito)) {
            messaggio = "Stato aggiornato.";
        } else if ("note".equals(esito)) {
            messaggio = "Note salvate.";
        }
        return Templates.presenti(listaPresenti(), messaggio, null);
    }

    @POST
    @Path("ingressi/{id}/stato")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response cambiaStato(@PathParam("id") Long id, @RestForm String stato) {
        StatoLavorazione nuovoStato = leggiStato(stato);
        if (nuovoStato == null) {
            return paginaConErrore(Response.Status.BAD_REQUEST,
                    Templates.presenti(listaPresenti(), null, "Stato non valido."));
        }
        try {
            officinaService.cambiaStato(id, nuovoStato);
            return Response.seeOther(URI.create("/?esito=stato")).build();
        } catch (RisorsaNonTrovataException e) {
            return paginaConErrore(Response.Status.NOT_FOUND,
                    Templates.presenti(listaPresenti(), null, e.getMessage()));
        } catch (OperazioneNonConsentitaException e) {
            return paginaConErrore(Response.Status.CONFLICT,
                    Templates.presenti(listaPresenti(), null, e.getMessage()));
        }
    }

    @POST
    @Path("ingressi/{id}/note")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response aggiornaNote(@PathParam("id") Long id, @RestForm String note) {
        NoteRequest dati = new NoteRequest();
        dati.note = note;
        Set<ConstraintViolation<NoteRequest>> violazioni = validator.validate(dati);
        if (!violazioni.isEmpty()) {
            return paginaConErrore(Response.Status.BAD_REQUEST,
                    Templates.presenti(listaPresenti(), null, violazioni.iterator().next().getMessage()));
        }
        try {
            officinaService.aggiornaNote(id, dati.note);
            return Response.seeOther(URI.create("/?esito=note")).build();
        } catch (RisorsaNonTrovataException e) {
            return paginaConErrore(Response.Status.NOT_FOUND,
                    Templates.presenti(listaPresenti(), null, e.getMessage()));
        }
    }

    @GET
    @Path("nuovo")
    public TemplateInstance nuovo() {
        return Templates.nuovo(new NuovoIngressoRequest(), List.of());
    }

    @POST
    @Path("nuovo")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response registra(@RestForm String targa, @RestForm String nome, @RestForm String cognome,
            @RestForm String telefono, @RestForm String email, @RestForm String note) {
        NuovoIngressoRequest dati = new NuovoIngressoRequest();
        dati.targa = targa;
        dati.nome = nome;
        dati.cognome = cognome;
        dati.telefono = telefono;
        dati.email = email;
        dati.note = note;

        // stessa validazione dell'API, ma gli errori li mostro nella pagina
        List<String> errori = new ArrayList<>();
        Set<ConstraintViolation<NuovoIngressoRequest>> violazioni = validator.validate(dati);
        for (ConstraintViolation<NuovoIngressoRequest> violazione : violazioni) {
            errori.add(violazione.getMessage());
        }
        if (!errori.isEmpty()) {
            return paginaConErrore(Response.Status.BAD_REQUEST, Templates.nuovo(dati, errori));
        }

        try {
            officinaService.registraIngresso(dati.targa, dati.nome, dati.cognome, dati.telefono, dati.email,
                    dati.note);
            return Response.seeOther(URI.create("/?esito=registrato")).build();
        } catch (OperazioneNonConsentitaException e) {
            return paginaConErrore(Response.Status.CONFLICT, Templates.nuovo(dati, List.of(e.getMessage())));
        }
    }

    @GET
    @Path("storico")
    public TemplateInstance storico(@QueryParam("targa") String targa) {
        if (targa == null || targa.isBlank()) {
            return Templates.storico("", List.of(), null);
        }
        try {
            List<IngressoResponse> ingressi = IngressoResponse.daLista(officinaService.storico(targa));
            return Templates.storico(targa, ingressi, null);
        } catch (RisorsaNonTrovataException e) {
            return Templates.storico(targa, List.of(), e.getMessage());
        }
    }

    @GET
    @Path("data")
    public TemplateInstance data(@QueryParam("giorno") String giorno) {
        if (giorno == null || giorno.isBlank()) {
            return Templates.data("", List.of(), null);
        }
        try {
            LocalDate data = LocalDate.parse(giorno);
            List<IngressoResponse> ingressi = IngressoResponse.daLista(officinaService.presentiInData(data));
            return Templates.data(giorno, ingressi, null);
        } catch (DateTimeParseException e) {
            return Templates.data(giorno, List.of(), "Data non valida.");
        }
    }

    private StatoLavorazione leggiStato(String stato) {
        if (stato == null) {
            return null;
        }
        try {
            return StatoLavorazione.valueOf(stato);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private List<IngressoResponse> listaPresenti() {
        return IngressoResponse.daLista(officinaService.veicoliPresenti());
    }

    private Response paginaConErrore(Response.Status stato, TemplateInstance pagina) {
        return Response.status(stato).type(MediaType.TEXT_HTML).entity(pagina.render()).build();
    }
}
