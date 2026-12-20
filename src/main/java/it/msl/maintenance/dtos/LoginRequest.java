package it.msl.maintenance.dtos; // package dei DTO

import jakarta.validation.constraints.NotBlank; // vieta null, vuoto e solo spazi

public record LoginRequest( // dati inviati dal client per fare login

                            @NotBlank(message = "L'email è obbligatoria") // non può essere vuota
                            String email, // email

                            @NotBlank(message = "La password è obbligatoria") // non può essere vuota
                            String password // password in chiaro
) {
}