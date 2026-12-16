package it.fina.officina.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import it.fina.officina.persistence.entity.Ingresso;
import it.fina.officina.persistence.entity.StatoLavorazione;
import it.fina.officina.persistence.entity.Veicolo;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class IngressoRepository implements PanacheRepository<Ingresso> {

    // carico subito anche veicolo e proprietario, così non servono query in più per ogni riga
    private static final String SELECT_COMPLETA =
            "from Ingresso i join fetch i.veicolo v join fetch v.proprietario ";

    public Optional<Ingresso> trovaPerId(Long id) {
        return find(SELECT_COMPLETA + "where i.id = ?1", id).firstResultOptional();
    }

    /**
     * Ingressi non ancora ritirati, cioè i veicoli che sono adesso in officina.
     */
    public List<Ingresso> trovaNonRitirati() {
        return list(SELECT_COMPLETA + "where i.stato <> ?1 order by i.dataIngresso",
                StatoLavorazione.RITIRATO);
    }

    /**
     * Tutti gli ingressi di un veicolo, dal più recente al più vecchio.
     */
    public List<Ingresso> trovaPerTarga(String targa) {
        return list(SELECT_COMPLETA + "where v.targa = ?1 order by i.dataIngresso desc", targa);
    }

    /**
     * Ingressi presenti in officina in almeno un momento tra inizio (compreso) e fine (escluso):
     * entrati prima della fine e non ancora ritirati all'inizio.
     */
    public List<Ingresso> trovaPresentiTra(LocalDateTime inizio, LocalDateTime fine) {
        return list(SELECT_COMPLETA
                + "where i.dataIngresso < ?1 and (i.dataRitiro is null or i.dataRitiro >= ?2) "
                + "order by i.dataIngresso", fine, inizio);
    }

    public boolean esisteIngressoAperto(Veicolo veicolo) {
        return count("veicolo = ?1 and stato <> ?2", veicolo, StatoLavorazione.RITIRATO) > 0;
    }
}
