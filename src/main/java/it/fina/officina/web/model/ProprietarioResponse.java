package it.fina.officina.web.model;

import it.fina.officina.persistence.Proprietario;

public record ProprietarioResponse(String nome, String cognome, String telefono, String email) {

    public static ProprietarioResponse da(Proprietario proprietario) {
        return new ProprietarioResponse(
                proprietario.getNome(),
                proprietario.getCognome(),
                proprietario.getTelefono(),
                proprietario.getEmail());
    }
}
