package it.fina.officina.web.model;

import it.fina.officina.persistence.entity.StatoLavorazione;
import jakarta.validation.constraints.NotNull;

public class CambioStatoRequest {

    @NotNull(message = "Lo stato è obbligatorio")
    public StatoLavorazione stato;
}
