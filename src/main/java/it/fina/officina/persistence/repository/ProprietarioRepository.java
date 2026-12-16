package it.fina.officina.persistence.repository;

import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import it.fina.officina.persistence.entity.Proprietario;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProprietarioRepository implements PanacheRepository<Proprietario> {

    /**
     * Cerca un proprietario già registrato con gli stessi nome, cognome e telefono.
     */
    public Optional<Proprietario> trovaUguale(String nome, String cognome, String telefono) {
        return find("lower(nome) = lower(?1) and lower(cognome) = lower(?2) and telefono = ?3",
                nome, cognome, telefono)
                .firstResultOptional();
    }
}
