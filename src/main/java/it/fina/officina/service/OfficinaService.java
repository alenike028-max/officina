package it.fina.officina.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import it.fina.officina.persistence.entity.Ingresso;
import it.fina.officina.persistence.entity.Proprietario;
import it.fina.officina.persistence.entity.StatoLavorazione;
import it.fina.officina.persistence.entity.Veicolo;
import it.fina.officina.persistence.repository.IngressoRepository;
import it.fina.officina.persistence.repository.ProprietarioRepository;
import it.fina.officina.persistence.repository.VeicoloRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

/**
 * Regole dell'officina: ingressi, cambi di stato e ricerche sui veicoli.
 */
@ApplicationScoped
public class OfficinaService {

    @Inject
    IngressoRepository ingressoRepository;

    @Inject
    VeicoloRepository veicoloRepository;

    @Inject
    ProprietarioRepository proprietarioRepository;

    public List<Ingresso> veicoliPresenti() {
        return ingressoRepository.trovaNonRitirati();
    }

    public List<Ingresso> presentiInData(LocalDate giorno) {
        LocalDateTime inizioGiorno = giorno.atStartOfDay();
        LocalDateTime inizioGiornoDopo = giorno.plusDays(1).atStartOfDay();
        return ingressoRepository.trovaPresentiTra(inizioGiorno, inizioGiornoDopo);
    }

    public List<Ingresso> storico(String targa) {
        String targaPulita = normalizzaTarga(targa);
        if (veicoloRepository.trovaPerTarga(targaPulita).isEmpty()) {
            throw new RisorsaNonTrovataException("Nessun veicolo trovato con targa " + targaPulita);
        }
        return ingressoRepository.trovaPerTarga(targaPulita);
    }

    public Ingresso trovaIngresso(Long id) {
        return ingressoRepository.trovaPerId(id)
                .orElseThrow(() -> new RisorsaNonTrovataException("Ingresso " + id + " non trovato"));
    }

    /**
     * Registra l'ingresso di un veicolo con stato ARRIVATO.
     * Se la targa è nuova crea il veicolo, se il proprietario non esiste lo crea.
     */
    @Transactional
    public Ingresso registraIngresso(String targa, String nome, String cognome, String telefono, String email,
            String note) {
        String targaPulita = normalizzaTarga(targa);
        Proprietario proprietario = trovaOCreaProprietario(nome.trim(), cognome.trim(), telefono.trim(), email);

        Veicolo veicolo = veicoloRepository.trovaPerTarga(targaPulita).orElse(null);
        if (veicolo == null) {
            veicolo = new Veicolo();
            veicolo.setTarga(targaPulita);
            veicolo.setProprietario(proprietario);
            veicoloRepository.persist(veicolo);
        } else {
            if (ingressoRepository.esisteIngressoAperto(veicolo)) {
                throw new OperazioneNonConsentitaException(
                        "Il veicolo " + targaPulita + " è già presente in officina");
            }
            // il veicolo potrebbe aver cambiato proprietario dall'ultima volta
            veicolo.setProprietario(proprietario);
        }

        Ingresso ingresso = new Ingresso();
        ingresso.setVeicolo(veicolo);
        ingresso.setStato(StatoLavorazione.ARRIVATO);
        ingresso.setDataIngresso(LocalDateTime.now());
        ingresso.setNote(pulisciNote(note));
        ingressoRepository.persist(ingresso);
        return ingresso;
    }

    /**
     * Porta un ingresso allo stato indicato, che deve essere quello subito successivo
     * all'attuale, e imposta la data collegata al nuovo stato.
     */
    @Transactional
    public Ingresso cambiaStato(Long idIngresso, StatoLavorazione nuovoStato) {
        Ingresso ingresso = trovaIngresso(idIngresso);
        StatoLavorazione statoAttuale = ingresso.getStato();

        if (statoAttuale == StatoLavorazione.RITIRATO) {
            throw new OperazioneNonConsentitaException("Il veicolo è già stato ritirato, lo stato non si può più cambiare");
        }
        if (nuovoStato != statoAttuale.getSuccessivo()) {
            throw new OperazioneNonConsentitaException("Da " + statoAttuale.getEtichetta()
                    + " si può passare solo a " + statoAttuale.getSuccessivo().getEtichetta());
        }

        LocalDateTime adesso = LocalDateTime.now();
        switch (nuovoStato) {
            case IN_LAVORAZIONE -> ingresso.setDataInizioLavorazione(adesso);
            case PRONTO -> ingresso.setDataFineLavorazione(adesso);
            case RITIRATO -> ingresso.setDataRitiro(adesso);
            default -> {
                // ACCETTATO non ha una data collegata
            }
        }
        ingresso.setStato(nuovoStato);
        return ingresso;
    }

    /**
     * Sostituisce le note di un ingresso. Note vuote cancellano quelle presenti.
     */
    @Transactional
    public Ingresso aggiornaNote(Long idIngresso, String note) {
        Ingresso ingresso = trovaIngresso(idIngresso);
        ingresso.setNote(pulisciNote(note));
        return ingresso;
    }

    /**
     * Toglie spazi e trattini e mette in maiuscolo: "ab 123 cd" diventa "AB123CD".
     */
    public static String normalizzaTarga(String targa) {
        if (targa == null) {
            return "";
        }
        return targa.replace(" ", "").replace("-", "").toUpperCase();
    }

    private String pulisciNote(String note) {
        if (note == null || note.isBlank()) {
            return null;
        }
        return note.trim();
    }

    private Proprietario trovaOCreaProprietario(String nome, String cognome, String telefono, String email) {
        String emailPulita = (email == null || email.isBlank()) ? null : email.trim();

        Proprietario proprietario = proprietarioRepository.trovaUguale(nome, cognome, telefono).orElse(null);
        if (proprietario == null) {
            proprietario = new Proprietario();
            proprietario.setNome(nome);
            proprietario.setCognome(cognome);
            proprietario.setTelefono(telefono);
            proprietarioRepository.persist(proprietario);
        }
        if (emailPulita != null) {
            proprietario.setEmail(emailPulita);
        }
        return proprietario;
    }
}
