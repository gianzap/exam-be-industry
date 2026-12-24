package it.msl.maintenance.dtos; // package dei DTO

import jakarta.validation.constraints.NotBlank; // vieta testo nullo o fatto di soli spazi
import jakarta.validation.constraints.Size; // limita la lunghezza

public record CommentRequest( // dati per scrivere un commento
        @NotBlank(message = "Il testo è obbligatorio") // non può essere vuoto
        @Size(max = 2000, message = "Il commento può avere al massimo 2000 caratteri") // limite della colonna
        String body // testo del commento
) {
}
