package it.fina.officina.persistence.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Una singola permanenza di un veicolo in officina, dall'ingresso al ritiro.
 */
@Entity
@Table(name = "ingresso")
public class Ingresso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "veicolo_id", nullable = false)
    private Veicolo veicolo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatoLavorazione stato;

    @Column(name = "data_ingresso", nullable = false)
    private LocalDateTime dataIngresso;

    @Column(name = "data_inizio_lavorazione")
    private LocalDateTime dataInizioLavorazione;

    @Column(name = "data_fine_lavorazione")
    private LocalDateTime dataFineLavorazione;

    @Column(name = "data_ritiro")
    private LocalDateTime dataRitiro;

    // lavori eseguiti sul veicolo durante questo ingresso
    @Column(length = 1000)
    private String note;

    public Long getId() {
        return id;
    }

    public Veicolo getVeicolo() {
        return veicolo;
    }

    public void setVeicolo(Veicolo veicolo) {
        this.veicolo = veicolo;
    }

    public StatoLavorazione getStato() {
        return stato;
    }

    public void setStato(StatoLavorazione stato) {
        this.stato = stato;
    }

    public LocalDateTime getDataIngresso() {
        return dataIngresso;
    }

    public void setDataIngresso(LocalDateTime dataIngresso) {
        this.dataIngresso = dataIngresso;
    }

    public LocalDateTime getDataInizioLavorazione() {
        return dataInizioLavorazione;
    }

    public void setDataInizioLavorazione(LocalDateTime dataInizioLavorazione) {
        this.dataInizioLavorazione = dataInizioLavorazione;
    }

    public LocalDateTime getDataFineLavorazione() {
        return dataFineLavorazione;
    }

    public void setDataFineLavorazione(LocalDateTime dataFineLavorazione) {
        this.dataFineLavorazione = dataFineLavorazione;
    }

    public LocalDateTime getDataRitiro() {
        return dataRitiro;
    }

    public void setDataRitiro(LocalDateTime dataRitiro) {
        this.dataRitiro = dataRitiro;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
