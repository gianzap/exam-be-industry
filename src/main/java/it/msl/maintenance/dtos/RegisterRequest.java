package it.msl.maintenance.dtos; // package dei DTO

import jakarta.validation.constraints.Email; // controlla il formato email
import jakarta.validation.constraints.NotBlank; // vieta null, vuoto e solo spazi
import jakarta.validation.constraints.Size; // controlla la lunghezza

// record: i campi tra parentesi diventano costruttore e metodi di lettura (email(), password(), ...)
public record RegisterRequest( // dati inviati dal client per registrarsi

                               @NotBlank(message = "L'email è obbligatoria") // non può essere vuota
                               @Email(message = "Formato email non valido") // deve avere formato email
                               String email, // email dell'utente

                               @NotBlank(message = "La password è obbligatoria") // non può essere vuota
                               @Size(min = 8, max = 72, message = "La password deve avere tra 8 e 72 caratteri") // 72 è il limite di BCrypt
                               String password, // password in chiaro (verrà hashata)

                               @NotBlank(message = "Il nome è obbligatorio") // non può essere vuoto
                               @Size(max = 100, message = "Il nome può avere al massimo 100 caratteri") // limite di lunghezza
                               String name, // nome

                               @NotBlank(message = "Il cognome è obbligatorio") // non può essere vuoto
                               @Size(max = 100, message = "Il cognome può avere al massimo 100 caratteri") // limite di lunghezza
                               String surname // cognome
) {
}