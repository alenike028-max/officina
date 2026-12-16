package it.fina.officina.persistence.entity;

/**
 * Stati di lavorazione di un veicolo in officina, nell'ordine in cui si susseguono.
 */
public enum StatoLavorazione {

    ARRIVATO("Arrivato"),
    ACCETTATO("Accettato"),
    IN_LAVORAZIONE("In lavorazione"),
    PRONTO("Pronto"),
    RITIRATO("Ritirato");

    private final String etichetta;

    StatoLavorazione(String etichetta) {
        this.etichetta = etichetta;
    }

    public String getEtichetta() {
        return etichetta;
    }

    /**
     * Restituisce lo stato che viene dopo questo, oppure null se questo è l'ultimo (RITIRATO).
     */
    public StatoLavorazione getSuccessivo() {
        StatoLavorazione[] stati = values();
        int posizione = ordinal();
        if (posizione == stati.length - 1) {
            return null;
        }
        return stati[posizione + 1];
    }
}
