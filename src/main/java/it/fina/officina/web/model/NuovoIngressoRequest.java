package it.fina.officina.web.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Dati per registrare l'ingresso di un veicolo. Usata sia dall'API sia dal form della pagina.
 */
public class NuovoIngressoRequest {

    // formato delle targhe italiane: due lettere, tre numeri, due lettere (es. AB123CD)
    @NotBlank(message = "La targa è obbligatoria")
    @Pattern(regexp = "^\\s*[A-Za-z]{2}[\\s-]?[0-9]{3}[\\s-]?[A-Za-z]{2}\\s*$",
            message = "La targa deve essere nel formato AB123CD")
    public String targa;

    @NotBlank(message = "Il nome è obbligatorio")
    @Size(max = 100, message = "Il nome può avere al massimo 100 caratteri")
    public String nome;

    @NotBlank(message = "Il cognome è obbligatorio")
    @Size(max = 100, message = "Il cognome può avere al massimo 100 caratteri")
    public String cognome;

    @NotBlank(message = "Il telefono è obbligatorio")
    @Pattern(regexp = "^\\s*\\+?[0-9 ]{6,19}\\s*$", message = "Il telefono può contenere solo numeri, spazi e il + iniziale")
    public String telefono;

    @Email(message = "L'email non è valida")
    @Size(max = 255, message = "L'email può avere al massimo 255 caratteri")
    public String email;

    @Size(max = 1000, message = "Le note possono avere al massimo 1000 caratteri")
    public String note;
}
