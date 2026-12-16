package it.fina.officina.persistence;

import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class VeicoloRepository implements PanacheRepository<Veicolo> {

    public Optional<Veicolo> trovaPerTarga(String targa) {
        return find("from Veicolo v join fetch v.proprietario where v.targa = ?1", targa)
                .firstResultOptional();
    }
}
