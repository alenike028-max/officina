package it.fina.officina.web.model;

import java.time.LocalDateTime;
import java.util.List;

import it.fina.officina.persistence.entity.Ingresso;
import it.fina.officina.persistence.entity.StatoLavorazione;

/**
 * Dati di un ingresso come li restituiscono le API e come li mostrano le pagine.
 * prossimoStato è null quando il veicolo è già stato ritirato.
 */
public record IngressoResponse(
        Long id,
        String targa,
        ProprietarioResponse proprietario,
        StatoLavorazione stato,
        StatoLavorazione prossimoStato,
        LocalDateTime dataIngresso,
        LocalDateTime dataInizioLavorazione,
        LocalDateTime dataFineLavorazione,
        LocalDateTime dataRitiro,
        String note) {

    public static IngressoResponse da(Ingresso ingresso) {
        return new IngressoResponse(
                ingresso.getId(),
                ingresso.getVeicolo().getTarga(),
                ProprietarioResponse.da(ingresso.getVeicolo().getProprietario()),
                ingresso.getStato(),
                ingresso.getStato().getSuccessivo(),
                ingresso.getDataIngresso(),
                ingresso.getDataInizioLavorazione(),
                ingresso.getDataFineLavorazione(),
                ingresso.getDataRitiro(),
                ingresso.getNote());
    }

    public static List<IngressoResponse> daLista(List<Ingresso> ingressi) {
        return ingressi.stream().map(ingresso -> da(ingresso)).toList();
    }
}
